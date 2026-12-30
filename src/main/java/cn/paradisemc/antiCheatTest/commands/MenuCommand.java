package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import cn.paradisemc.antiCheatTest.config.PluginConfig;
import cn.paradisemc.antiCheatTest.listeners.ChestListener;
import cn.paradisemc.antiCheatTest.listeners.DamageListener;
import cn.paradisemc.antiCheatTest.listeners.HungerListener;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

public class MenuCommand implements CommandExecutor, Listener {

    private static final int SLOT_FLY = 1;
    private static final int SLOT_DAMAGE = 3;
    private static final int SLOT_CHEST_CLEAR = 5;
    private static final int SLOT_HUNGER = 7;

    private static final int SLOT_AUTO_RELOAD = 19;
    private static final int SLOT_CLEAR_BLOCK = 20;
    private static final int SLOT_DEFAULT_DAMAGE = 21;
    private static final int SLOT_DEFAULT_CHEST_CLEAR = 22;
    private static final int SLOT_DEFAULT_HUNGER = 23;
    private static final int SLOT_ALWAYS_DAY = 24;
    private static final int SLOT_ALWAYS_CLEAR_WEATHER = 25;

    private record MenuHolder(boolean admin) implements InventoryHolder {
        @Override
        public Inventory getInventory() {
            return null;
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        var msg = AntiCheatTest.messages();
        if (!(sender instanceof Player player)) {
            AntiCheatTest.send(sender, msg.getOnlyPlayer());
            return true;
        }
        if (!player.hasPermission("anticheattest.menu")) {
            AntiCheatTest.send(player, msg.getNoPermission());
            return true;
        }

        boolean admin = player.hasPermission("anticheattest.menu.admin");
        Inventory inv = Bukkit.createInventory(new MenuHolder(admin), admin ? 27 : 9,
                AntiCheatTest.color(admin ? msg.getMenuTitleAdmin() : msg.getMenuTitlePlayer()));
        render(inv, player, admin);
        player.openInventory(inv);
        return true;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MenuHolder holder)) {
            return;
        }
        event.setCancelled(true);

        int slot = event.getRawSlot();
        if (slot < 0 || slot >= event.getInventory().getSize() || !(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        PluginConfig cfg = AntiCheatTest.getInstance().getConfigManager().getConfig();
        boolean changed = switch (slot) {
            case SLOT_FLY -> toggleFly(player);
            case SLOT_DAMAGE -> toggleDamage(player, cfg);
            case SLOT_CHEST_CLEAR -> toggleChestClear(player, cfg);
            case SLOT_HUNGER -> toggleHunger(player, cfg);
            case SLOT_AUTO_RELOAD -> holder.admin() && toggleServerOption("auto-reload", !cfg.isAutoReload(), () -> cfg.setAutoReload(!cfg.isAutoReload()));
            case SLOT_CLEAR_BLOCK -> holder.admin() && toggleServerOption("enabled", !cfg.getClearBlock().isEnabled(), () -> cfg.getClearBlock().setEnabled(!cfg.getClearBlock().isEnabled()));
            case SLOT_DEFAULT_DAMAGE -> holder.admin() && toggleServerOption("default-disabled", !cfg.getDamage().isDefaultDisabled(), () -> cfg.getDamage().setDefaultDisabled(!cfg.getDamage().isDefaultDisabled()));
            case SLOT_DEFAULT_CHEST_CLEAR -> holder.admin() && toggleServerOption("default-enabled", !cfg.getChestClear().isDefaultEnabled(), () -> cfg.getChestClear().setDefaultEnabled(!cfg.getChestClear().isDefaultEnabled()));
            case SLOT_DEFAULT_HUNGER -> holder.admin() && toggleServerOption("allow-loss", !cfg.getHunger().isAllowLoss(), () -> cfg.getHunger().setAllowLoss(!cfg.getHunger().isAllowLoss()));
            case SLOT_ALWAYS_DAY -> holder.admin() && toggleServerOption("always-day", !cfg.getWorld().isAlwaysDay(), () -> cfg.getWorld().setAlwaysDay(!cfg.getWorld().isAlwaysDay()));
            case SLOT_ALWAYS_CLEAR_WEATHER -> holder.admin() && toggleServerOption("always-clear-weather", !cfg.getWorld().isAlwaysClearWeather(), () -> cfg.getWorld().setAlwaysClearWeather(!cfg.getWorld().isAlwaysClearWeather()));
            default -> false;
        };

        if (changed) {
            render(event.getInventory(), player, holder.admin());
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof MenuHolder) {
            event.setCancelled(true);
        }
    }

    private static void render(Inventory inv, Player player, boolean admin) {
        PluginConfig cfg = AntiCheatTest.getInstance().getConfigManager().getConfig();

        boolean fly = player.getAllowFlight();
        boolean damageDisabled = DamageListener.damageMap.getOrDefault(player, cfg.getDamage().isDefaultDisabled());
        boolean chestClear = ChestListener.clearOnCloseMap.getOrDefault(player.getUniqueId(), cfg.getChestClear().isDefaultEnabled());
        boolean allowHungerLoss = HungerListener.allowHungerLossMap.getOrDefault(player.getUniqueId(), cfg.getHunger().isAllowLoss());

        inv.setItem(SLOT_FLY, toggleItem("飞行 (/fly)", fly, "切换个人飞行权限"));
        inv.setItem(SLOT_DAMAGE, toggleItem("禁用伤害 (/damage)", damageDisabled, "开启后免疫所有伤害"));
        inv.setItem(SLOT_CHEST_CLEAR, toggleItem("关箱清物 (/chestclear)", chestClear, "关闭箱子后删除取出物品"));
        inv.setItem(SLOT_HUNGER, toggleItem("允许掉饱食度 (/hunger)", allowHungerLoss, "开启后允许消耗饱食度"));

        if (!admin) {
            return;
        }

        inv.setItem(SLOT_AUTO_RELOAD, toggleItem("配置自动重载", cfg.isAutoReload(), "config: auto-reload"));
        inv.setItem(SLOT_CLEAR_BLOCK, toggleItem("定时清理搭路区", cfg.getClearBlock().isEnabled(), "config: clear-block.enabled"));
        inv.setItem(SLOT_DEFAULT_DAMAGE, toggleItem("默认禁用伤害", cfg.getDamage().isDefaultDisabled(), "config: damage.default-disabled"));
        inv.setItem(SLOT_DEFAULT_CHEST_CLEAR, toggleItem("默认关箱清物", cfg.getChestClear().isDefaultEnabled(), "config: chest-clear.default-enabled"));
        inv.setItem(SLOT_DEFAULT_HUNGER, toggleItem("默认允许掉饱食度", cfg.getHunger().isAllowLoss(), "config: hunger.allow-loss"));
        inv.setItem(SLOT_ALWAYS_DAY, toggleItem("强制白天", cfg.getWorld().isAlwaysDay(), "config: world.always-day"));
        inv.setItem(SLOT_ALWAYS_CLEAR_WEATHER, toggleItem("强制晴天", cfg.getWorld().isAlwaysClearWeather(), "config: world.always-clear-weather"));
    }

    private static ItemStack toggleItem(String name, boolean enabled, String desc) {
        ItemStack item = new ItemStack(enabled ? Material.EMERALD_BLOCK : Material.REDSTONE_BLOCK);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(AntiCheatTest.color((enabled ? "&a" : "&c") + name));
            meta.setLore(List.of(
                    AntiCheatTest.color("&7状态: " + (enabled ? "&a已开启" : "&c已关闭")),
                    AntiCheatTest.color("&8" + desc),
                    AntiCheatTest.color("&e点击切换")
            ));
            item.setItemMeta(meta);
        }
        return item;
    }

    private static boolean toggleFly(Player player) {
        if (!player.hasPermission("anticheattest.fly")) {
            AntiCheatTest.send(player, AntiCheatTest.messages().getNoPermission());
            return false;
        }
        boolean next = !player.getAllowFlight();
        player.setAllowFlight(next);
        player.setFlying(next);
        return true;
    }

    private static boolean toggleDamage(Player player, PluginConfig cfg) {
        if (!player.hasPermission("anticheattest.damage")) {
            AntiCheatTest.send(player, AntiCheatTest.messages().getNoPermission());
            return false;
        }
        boolean current = DamageListener.damageMap.getOrDefault(player, cfg.getDamage().isDefaultDisabled());
        DamageListener.damageMap.put(player, !current);
        return true;
    }

    private static boolean toggleChestClear(Player player, PluginConfig cfg) {
        if (!player.hasPermission("anticheattest.chestclear")) {
            AntiCheatTest.send(player, AntiCheatTest.messages().getNoPermission());
            return false;
        }
        boolean current = ChestListener.clearOnCloseMap.getOrDefault(player.getUniqueId(), cfg.getChestClear().isDefaultEnabled());
        ChestListener.clearOnCloseMap.put(player.getUniqueId(), !current);
        return true;
    }

    private static boolean toggleHunger(Player player, PluginConfig cfg) {
        if (!player.hasPermission("anticheattest.hunger")) {
            AntiCheatTest.send(player, AntiCheatTest.messages().getNoPermission());
            return false;
        }
        boolean current = HungerListener.allowHungerLossMap.getOrDefault(player.getUniqueId(), cfg.getHunger().isAllowLoss());
        HungerListener.allowHungerLossMap.put(player.getUniqueId(), !current);
        return true;
    }

    private static boolean toggleServerOption(String yamlKey, boolean nextValue, Runnable applyMemory) {
        applyMemory.run();
        Path configPath = AntiCheatTest.getInstance().getDataFolder().toPath().resolve("config.yml");
        if (Files.exists(configPath)) {
            try {
                String content = Files.readString(configPath, StandardCharsets.UTF_8);
                Pattern pattern = Pattern.compile("^(\\s*" + Pattern.quote(yamlKey) + ":\\s*)(true|false)(\\s*(?:#.*)?)$", Pattern.MULTILINE);
                String updated = pattern.matcher(content).replaceFirst("$1" + nextValue + "$3");
                if (!updated.equals(content)) {
                    Files.writeString(configPath, updated, StandardCharsets.UTF_8);
                }
            } catch (IOException ignored) {
            }
        }
        return true;
    }
}
