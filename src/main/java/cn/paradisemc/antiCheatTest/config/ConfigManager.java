package cn.paradisemc.antiCheatTest.config;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.TreeSet;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ConfigManager {

    public record ReloadResult(boolean success, List<String> changes, List<String> errors, long elapsedMs) {}

    private final Plugin plugin;
    private final Logger logger;
    private final Path configFile;
    private final YamlConfigurationLoader loader;

    @Getter
    private volatile PluginConfig config;
    private CommentedConfigurationNode lastNode;
    private volatile long ignoreWatchUntil;
    private WatchService watchService;
    private Thread watchThread;
    private ScheduledThreadPoolExecutor debounceExecutor;
    private ScheduledFuture<?> pendingReload;

    public ConfigManager(Plugin plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        this.configFile = plugin.getDataFolder().toPath().resolve("config.yml");

        TypeSerializerCollection serializers = TypeSerializerCollection.defaults().childBuilder()
                .register(Duration.class, new DurationSerializer())
                .build();

        this.loader = YamlConfigurationLoader.builder()
                .path(configFile)
                .nodeStyle(NodeStyle.BLOCK)
                .indent(2)
                .defaultOptions(opts -> opts.serializers(serializers))
                .build();
    }

    public void init() {
        try {
            Files.createDirectories(configFile.getParent());
        } catch (IOException e) {
            logger.log(Level.SEVERE, "无法创建配置目录", e);
        }

        if (!Files.exists(configFile)) {
            this.config = new PluginConfig();
            this.lastNode = saveInternal(this.config);
            logger.info("已生成默认 config.yml");
        } else {
            loadInitial();
        }

        if (this.config.isAutoReload()) {
            startWatcher();
        }
    }

    private void loadInitial() {
        try {
            CommentedConfigurationNode raw = loader.load();
            int oldVersion = raw.node("config-version").getInt(0);
            boolean migrated = false;
            if (oldVersion < PluginConfig.CURRENT_VERSION) {
                backup(oldVersion);
                migrate(raw, oldVersion);
                migrated = true;
            }

            PluginConfig loaded = raw.get(PluginConfig.class, new PluginConfig());
            List<String> errors = new ArrayList<>();
            validateObject(loaded, "", new PluginConfig(), errors);
            loaded.validate(errors);

            if (!errors.isEmpty()) {
                for (String error : errors) {
                    logger.warning("[Config] 校验警告: " + error);
                }
            }

            this.config = loaded;
            if (migrated || !raw.hasChild("clear-block") || !raw.hasChild("spawn") || !raw.hasChild("damage") || !raw.hasChild("chest-clear")) {
                this.lastNode = saveInternal(loaded);
                if (migrated) {
                    logger.info("config.yml 已从 v" + oldVersion + " 迁移至 v" + PluginConfig.CURRENT_VERSION);
                }
            } else {
                this.lastNode = buildAnnotatedNode(loaded);
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "读取 config.yml 失败，已保留原文件并在内存中使用默认配置", e);
            this.config = new PluginConfig();
            this.lastNode = loader.createNode();
        }
    }

    public synchronized ReloadResult reload() {
        long start = System.currentTimeMillis();
        if (!Files.exists(configFile)) {
            this.config = new PluginConfig();
            this.lastNode = saveInternal(this.config);
            return new ReloadResult(true, List.of("<created default>"), Collections.emptyList(), System.currentTimeMillis() - start);
        }

        try {
            CommentedConfigurationNode raw = loader.load();
            int oldVersion = raw.node("config-version").getInt(0);
            boolean migrated = false;
            if (oldVersion < PluginConfig.CURRENT_VERSION) {
                backup(oldVersion);
                migrate(raw, oldVersion);
                migrated = true;
            }

            PluginConfig candidate = raw.get(PluginConfig.class, new PluginConfig());
            List<String> errors = new ArrayList<>();
            validateObject(candidate, "", null, errors);
            candidate.validate(errors);

            if (!errors.isEmpty()) {
                return new ReloadResult(false, Collections.emptyList(), errors, System.currentTimeMillis() - start);
            }

            CommentedConfigurationNode nextNode = buildAnnotatedNode(candidate);
            List<String> changes = new ArrayList<>();
            if (lastNode != null) {
                diffNodes(lastNode, nextNode, "", changes);
            }

            boolean wasAutoReload = this.config != null && this.config.isAutoReload();
            String oldLang = this.config == null ? null : this.config.getLanguage();
            this.config = candidate;
            boolean langChanged = !Objects.equals(oldLang, candidate.getLanguage());
            this.lastNode = (migrated || langChanged) ? saveInternal(candidate) : nextNode;

            if (!wasAutoReload && candidate.isAutoReload()) {
                startWatcher();
            } else if (wasAutoReload && !candidate.isAutoReload()) {
                stopWatcher();
            }

            return new ReloadResult(true, changes, Collections.emptyList(), System.currentTimeMillis() - start);
        } catch (IOException e) {
            return new ReloadResult(false, Collections.emptyList(), List.of("YAML 解析失败: " + e.getMessage()), System.currentTimeMillis() - start);
        }
    }

    public void save() {
        if (config != null) {
            this.lastNode = saveInternal(config);
        }
    }

    public void shutdown() {
        stopWatcher();
    }

    private CommentedConfigurationNode saveInternal(PluginConfig target) {
        try {
            CommentedConfigurationNode root = buildAnnotatedNode(target);
            StringWriter sw = new StringWriter();
            YamlConfigurationLoader stringLoader = YamlConfigurationLoader.builder()
                    .sink(() -> new BufferedWriter(sw))
                    .nodeStyle(NodeStyle.BLOCK)
                    .indent(2)
                    .defaultOptions(opts -> opts.serializers(loader.defaultOptions().serializers()))
                    .build();
            stringLoader.save(root);

            String rendered = renderWithComments(sw.toString(), root);
            Path tmp = configFile.resolveSibling("config.yml.tmp");
            ignoreWatchUntil = System.currentTimeMillis() + 1000L;
            Files.writeString(tmp, rendered, StandardCharsets.UTF_8);
            try {
                Files.move(tmp, configFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, configFile, StandardCopyOption.REPLACE_EXISTING);
            }
            return root;
        } catch (IOException e) {
            logger.log(Level.SEVERE, "保存 config.yml 失败", e);
            return loader.createNode();
        }
    }

    private String renderWithComments(String yaml, CommentedConfigurationNode root) {
        StringBuilder out = new StringBuilder();
        Deque<MapEntry> stack = new ArrayDeque<>();
        for (String line : yaml.split("\r?\n", -1)) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#") && !trimmed.startsWith("- ")) {
                int colon = findKeyColon(trimmed);
                if (colon > 0) {
                    int indent = 0;
                    while (indent < line.length() && line.charAt(indent) == ' ') {
                        indent++;
                    }
                    String key = stripQuotes(trimmed.substring(0, colon).trim());
                    while (!stack.isEmpty() && stack.peek().indent >= indent) {
                        stack.pop();
                    }
                    stack.push(new MapEntry(indent, key));
                    CommentedConfigurationNode node = resolvePath(root, stack);
                    if (!node.virtual() && node.comment() != null) {
                        String pad = line.substring(0, indent);
                        for (String commentLine : node.comment().split("\n")) {
                            out.append(pad).append("# ").append(commentLine).append('\n');
                        }
                    }
                }
            }
            out.append(line).append('\n');
        }
        return out.toString().replaceFirst("\n$", "");
    }

    private static CommentedConfigurationNode resolvePath(CommentedConfigurationNode root, Deque<MapEntry> stack) {
        List<MapEntry> ordered = new ArrayList<>(stack);
        Collections.reverse(ordered);
        CommentedConfigurationNode cur = root;
        for (MapEntry entry : ordered) {
            cur = cur.node(entry.key);
        }
        return cur;
    }

    private static int findKeyColon(String trimmed) {
        int idx = trimmed.indexOf(':');
        if (idx <= 0) {
            return -1;
        }
        return (idx == trimmed.length() - 1 || trimmed.charAt(idx + 1) == ' ') ? idx : -1;
    }

    private static String stripQuotes(String s) {
        if (s.length() >= 2 && ((s.startsWith("'") && s.endsWith("'")) || (s.startsWith("\"") && s.endsWith("\"")))) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    private record MapEntry(int indent, String key) {}

    private CommentedConfigurationNode buildAnnotatedNode(PluginConfig target) throws IOException {
        Properties comments = loadCommentBundle(target.getLanguage());
        CommentedConfigurationNode root = loader.createNode(
                loader.defaultOptions().header(comments.getProperty("header", "AntiCheatTest Configuration"))
        );
        root.set(PluginConfig.class, target);
        injectComments(root, PluginConfig.class, comments);
        return root;
    }

    private Properties loadCommentBundle(String language) {
        Properties props = new Properties();
        String normalized = language == null ? "zh_CN" : language.trim();
        String resource = "comments_" + normalized + ".properties";
        try (InputStream in = plugin.getResource(resource) != null ? plugin.getResource(resource) : plugin.getResource("comments_zh_CN.properties")) {
            if (in != null) {
                props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            logger.log(Level.WARNING, "加载注释资源失败: " + resource, e);
        }
        return props;
    }

    private void injectComments(CommentedConfigurationNode node, Class<?> type, Properties comments) {
        for (Field field : type.getDeclaredFields()) {
            Setting setting = field.getAnnotation(Setting.class);
            if (setting == null) {
                continue;
            }
            CommentedConfigurationNode child = node.node(setting.value());
            CommentKey key = field.getAnnotation(CommentKey.class);
            if (key != null) {
                String text = comments.getProperty(key.value());
                if (text != null) {
                    child.comment(text);
                }
            }
            if (field.getType().isAnnotationPresent(ConfigSerializable.class)) {
                injectComments(child, field.getType(), comments);
            }
        }
    }

    private void backup(int version) {
        Path backupPath = configFile.resolveSibling("config.yml.v" + version + ".bak");
        try {
            if (!Files.exists(backupPath)) {
                Files.copy(configFile, backupPath);
            }
        } catch (IOException e) {
            logger.log(Level.WARNING, "备份旧配置失败: " + backupPath.getFileName(), e);
        }
    }

    private void migrate(CommentedConfigurationNode root, int fromVersion) throws IOException {
        if (fromVersion < 1) {
            // v0 -> v1: preserve existing scaffold.* keys and stamp version
            root.node("config-version").set(1);
        }
    }

    private void validateObject(Object instance, String prefix, Object defaults, List<String> errors) {
        for (Field field : instance.getClass().getDeclaredFields()) {
            Setting setting = field.getAnnotation(Setting.class);
            if (setting == null) {
                continue;
            }
            field.setAccessible(true);
            String path = prefix.isEmpty() ? setting.value() : prefix + "." + setting.value();
            try {
                Object value = field.get(instance);
                Object defaultVal = defaults == null ? null : field.get(defaults);

                if (value instanceof Number num) {
                    Range range = field.getAnnotation(Range.class);
                    if (range != null && (num.doubleValue() < range.min() || num.doubleValue() > range.max())) {
                        errors.add(path + " 超出允许范围 [" + range.min() + ", " + range.max() + "]: " + num);
                        if (defaultVal != null) {
                            field.set(instance, defaultVal);
                        }
                    }
                } else if (field.isAnnotationPresent(NotBlank.class)) {
                    if (!(value instanceof String s) || s.trim().isEmpty()) {
                        errors.add(path + " 不能为空");
                        if (defaultVal != null) {
                            field.set(instance, defaultVal);
                        }
                    }
                } else if (value != null && field.getType().isAnnotationPresent(ConfigSerializable.class)) {
                    validateObject(value, path, defaultVal, errors);
                }
            } catch (IllegalAccessException e) {
                errors.add(path + " 校验读取失败: " + e.getMessage());
            }
        }
    }

    private void diffNodes(ConfigurationNode oldNode, ConfigurationNode newNode, String path, List<String> changes) {
        if (oldNode.isMap() && newNode.isMap()) {
            TreeSet<Object> keys = new TreeSet<>(java.util.Comparator.comparing(String::valueOf));
            keys.addAll(oldNode.childrenMap().keySet());
            keys.addAll(newNode.childrenMap().keySet());
            for (Object key : keys) {
                String childPath = path.isEmpty() ? String.valueOf(key) : path + "." + key;
                diffNodes(oldNode.node(key), newNode.node(key), childPath, changes);
            }
            return;
        }
        if (!Objects.equals(oldNode.raw(), newNode.raw())) {
            changes.add(path + " (" + oldNode.raw() + " -> " + newNode.raw() + ")");
        }
    }

    private void startWatcher() {
        if (watchThread != null && watchThread.isAlive()) {
            return;
        }
        try {
            this.watchService = FileSystems.getDefault().newWatchService();
            configFile.getParent().register(watchService, StandardWatchEventKinds.ENTRY_MODIFY, StandardWatchEventKinds.ENTRY_CREATE);
            this.debounceExecutor = new ScheduledThreadPoolExecutor(1, r -> {
                Thread t = new Thread(r, "AntiCheatTest-ConfigDebounce");
                t.setDaemon(true);
                return t;
            });
            this.watchThread = new Thread(this::watchLoop, "AntiCheatTest-ConfigWatch");
            this.watchThread.setDaemon(true);
            this.watchThread.start();
        } catch (IOException e) {
            logger.log(Level.WARNING, "启动配置热监听失败", e);
        }
    }

    private void stopWatcher() {
        if (pendingReload != null) {
            pendingReload.cancel(false);
            pendingReload = null;
        }
        if (debounceExecutor != null) {
            debounceExecutor.shutdownNow();
            debounceExecutor = null;
        }
        if (watchService != null) {
            try {
                watchService.close();
            } catch (IOException ignored) {
            }
            watchService = null;
        }
        if (watchThread != null) {
            watchThread.interrupt();
            watchThread = null;
        }
    }

    private void watchLoop() {
        while (watchService != null && !Thread.currentThread().isInterrupted()) {
            WatchKey key;
            try {
                key = watchService.take();
            } catch (InterruptedException | java.nio.file.ClosedWatchServiceException e) {
                return;
            }
            boolean matched = false;
            for (WatchEvent<?> event : key.pollEvents()) {
                if (event.context() instanceof Path changed && "config.yml".equals(changed.toString())) {
                    matched = true;
                }
            }
            key.reset();

            if (!matched || System.currentTimeMillis() < ignoreWatchUntil || debounceExecutor == null) {
                continue;
            }
            if (pendingReload != null) {
                pendingReload.cancel(false);
            }
            pendingReload = debounceExecutor.schedule(() -> {
                if (!plugin.isEnabled()) {
                    return;
                }
                Bukkit.getScheduler().runTask(plugin, () -> {
                    ReloadResult result = reload();
                    if (!result.success()) {
                        logger.warning("[Config] 自动热重载被拒绝: " + String.join("; ", result.errors()));
                    } else if (!result.changes().isEmpty()) {
                        logger.info("[Config] 检测到文件变更并已热重载 (" + result.elapsedMs() + "ms): " + String.join(", ", result.changes()));
                    }
                });
            }, 300L, TimeUnit.MILLISECONDS);
        }
    }
}
