package cn.paradisemc.antiCheatTest;

import cc.configurateneko.ConfigManager;
import cn.paradisemc.antiCheatTest.commands.*;
import cn.paradisemc.antiCheatTest.config.PluginConfig;
import cn.paradisemc.antiCheatTest.listeners.*;
import cn.paradisemc.antiCheatTest.placeholderapi.AntiCheatExpansion;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class AntiCheatTest extends JavaPlugin {
    @Getter
    private static AntiCheatTest instance;
    @Getter
    private ConfigManager<PluginConfig> configManager;

    public static PluginConfig.MessagesSection messages() {
        return instance.getConfigManager().getConfig().getMessages();
    }

    public static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public static String format(String template, Object... kv) {
        String out = template;
        for (int i = 0; i + 1 < kv.length; i += 2) {
            out = out.replace("{" + kv[i] + "}", String.valueOf(kv[i + 1]));
        }
        return color(out);
    }

    public static void send(CommandSender sender, String template, Object... kv) {
        sender.sendMessage(format(template, kv));
    }

    public static void broadcast(String template, Object... kv) {
        Bukkit.broadcastMessage(format(template, kv));
    }

    @Override
    public void onEnable() {
        if (instance != null) {
            Bukkit.getServer().getLogger().severe("不能重复加载");
            return;
        }
        instance = this;
        this.configManager = ConfigManager.builder(PluginConfig.class, getDataFolder().toPath().resolve("config.yml"))
                .currentVersion(PluginConfig.CURRENT_VERSION)
                .language(PluginConfig::getLanguage)
                .autoReload(PluginConfig::isAutoReload)
                .comments("comments")
                .dispatcher(task -> {
                    if (isEnabled()) {
                        Bukkit.getScheduler().runTask(this, task);
                    }
                })
                .logger(getLogger())
                .build();
        this.configManager.init();

        Bukkit.getPluginManager().registerEvents(new BlockListener(), this);
        Bukkit.getPluginManager().registerEvents(new DamageListener(), this);
        Bukkit.getPluginManager().registerEvents(new InteractionListener(), this);
        Bukkit.getPluginManager().registerEvents(new DeathListener(), this);
        Bukkit.getPluginManager().registerEvents(new ChestListener(), this);
        Bukkit.getPluginManager().registerEvents(new BedListener(), this);
        Bukkit.getPluginManager().registerEvents(new SpawnListener(), this);
        Bukkit.getPluginManager().registerEvents(new HungerListener(), this);
        Bukkit.getPluginManager().registerEvents(new WorldListener(), this);
        BedListener.registerPacketListener(this);

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new AntiCheatExpansion().register(this);
        }

        this.getCommand("damage").setExecutor(new DamageCommand());
        this.getCommand("fly").setExecutor(new FlyCommand());
        this.getCommand("clear").setExecutor(new ClearCommand());
        this.getCommand("spawn").setExecutor(new SpawnCommand());
        this.getCommand("gma").setExecutor(new GmaCommand());
        this.getCommand("gmc").setExecutor(new GmcCommand());
        this.getCommand("gms").setExecutor(new GmsCommand());
        this.getCommand("gmsp").setExecutor(new GmspCommand());
        this.getCommand("back").setExecutor(new BackCommand());
        this.getCommand("kill").setExecutor(new KillCommand());
        this.getCommand("give").setExecutor(new GiveCommand());
        this.getCommand("effect").setExecutor(new EffectCommand());
        MenuCommand menuCommand = new MenuCommand();
        Bukkit.getPluginManager().registerEvents(menuCommand, this);
        EnchantCommand enchantCommand = new EnchantCommand();
        Bukkit.getPluginManager().registerEvents(enchantCommand, this);
        this.getCommand("chestclear").setExecutor(new ChestClearCommand());
        this.getCommand("actreload").setExecutor(new CommandReload());
        this.getCommand("menu").setExecutor(menuCommand);
        this.getCommand("hunger").setExecutor(new HungerCommand());
        this.getCommand("enchant").setExecutor(enchantCommand);

        ClearBlock.run();
        WorldListener.startTask(this);
        Bukkit.getServer().getLogger().info("AntiCheatTest 启动了");

    }

    @Override
    public void onDisable() {
        if (configManager != null) {
            configManager.close();
        }
        BedListener.unregisterPacketListener();
        AntiCheatExpansion.unregisterPacketListener();
        Bukkit.getServer().getLogger().info("AntiCheatTest 被害死了");
    }
}
