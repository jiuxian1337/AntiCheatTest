package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnchantCommand implements CommandExecutor, Listener {

    private static final int SIZE = 54;
    private static final int SLOT_ITEM = 19;
    private static final int[] ENCHANT_SLOTS = buildEnchantSlots();

    private static final class EnchantHolder implements InventoryHolder {
        final Map<Integer, Enchantment> slotMap = new HashMap<>();

        @Override
        public Inventory getInventory() {
            return null;
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(color("&b只有玩家可以使用此命令"));
            return true;
        }
        if (!player.hasPermission("anticheattest.enchant")) {
            player.sendMessage(color("&b你没有权限这样做!"));
            return true;
        }

        Inventory inv = Bukkit.createInventory(new EnchantHolder(), SIZE, color("&8附魔菜单"));
        ItemStack pane = createFiller();
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 3; col++) {
                int slot = row * 9 + col;
                if (slot != SLOT_ITEM) {
                    inv.setItem(slot, pane);
                }
            }
        }
        renderEnchants(inv);
        player.openInventory(inv);
        return true;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof EnchantHolder holder)) {
            return;
        }
        int rawSlot = event.getRawSlot();
        if (rawSlot < 0) {
            return;
        }

        if (rawSlot >= SIZE) {
            if (event.isShiftClick()) {
                event.setCancelled(true);
                ItemStack clicked = event.getCurrentItem();
                if (clicked != null && clicked.getType() != Material.AIR
                        && isAir(event.getInventory().getItem(SLOT_ITEM))) {
                    event.getInventory().setItem(SLOT_ITEM, clicked.clone());
                    event.setCurrentItem(null);
                    renderEnchants(event.getInventory());
                }
            }
            return;
        }

        if (rawSlot == SLOT_ITEM) {
            Bukkit.getScheduler().runTask(AntiCheatTest.getInstance(), () -> renderEnchants(event.getInventory()));
            return;
        }

        event.setCancelled(true);
        Enchantment ench = holder.slotMap.get(rawSlot);
        ItemStack target = event.getInventory().getItem(SLOT_ITEM);
        if (ench == null || isAir(target)) {
            return;
        }

        int current = target.getEnchantmentLevel(ench);
        if (event.isLeftClick()) {
            target.addUnsafeEnchantment(ench, current + 1);
        } else if (event.isRightClick()) {
            if (current <= 1) {
                target.removeEnchantment(ench);
            } else {
                target.addUnsafeEnchantment(ench, current - 1);
            }
        } else {
            return;
        }
        renderEnchants(event.getInventory());
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getInventory().getHolder() instanceof EnchantHolder)) {
            return;
        }
        for (int slot : event.getRawSlots()) {
            if (slot < SIZE) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof EnchantHolder)) {
            return;
        }
        ItemStack item = event.getInventory().getItem(SLOT_ITEM);
        if (isAir(item)) {
            return;
        }
        event.getInventory().setItem(SLOT_ITEM, null);
        Player player = (Player) event.getPlayer();
        Map<Integer, ItemStack> overflow = player.getInventory().addItem(item);
        for (ItemStack leftover : overflow.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }
    }

    @SuppressWarnings("deprecation")
    private static void renderEnchants(Inventory inv) {
        if (!(inv.getHolder() instanceof EnchantHolder holder)) {
            return;
        }
        holder.slotMap.clear();
        for (int slot : ENCHANT_SLOTS) {
            inv.setItem(slot, null);
        }

        ItemStack target = inv.getItem(SLOT_ITEM);
        if (isAir(target)) {
            return;
        }

        int idx = 0;
        for (Enchantment ench : Enchantment.values()) {
            if (ench == null || !ench.canEnchantItem(target)) {
                continue;
            }
            if (idx >= ENCHANT_SLOTS.length) {
                break;
            }
            int slot = ENCHANT_SLOTS[idx++];
            holder.slotMap.put(slot, ench);
            inv.setItem(slot, createEnchantIcon(ench, target.getEnchantmentLevel(ench)));
        }
    }

    @SuppressWarnings("deprecation")
    private static ItemStack createEnchantIcon(Enchantment ench, int level) {
        ItemStack icon = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = icon.getItemMeta();
        if (meta != null) {
            String title = level > 0
                    ? "&a" + ench.getName() + " &fLv." + level
                    : "&7" + ench.getName() + " &8(未附魔)";
            meta.setDisplayName(color(title));
            meta.setLore(List.of(
                    color("&7当前等级: &f" + level + " &8(原版上限: " + ench.getMaxLevel() + ")"),
                    color("&a左键: +1 等级"),
                    color("&c右键: -1 等级")
            ));
            icon.setItemMeta(meta);
        }
        return icon;
    }

    private static ItemStack createFiller() {
        Material pane = Material.matchMaterial("GRAY_STAINED_GLASS_PANE");
        if (pane == null) {
            pane = Material.matchMaterial("STAINED_GLASS_PANE");
        }
        if (pane == null) {
            pane = Material.GLASS;
        }
        ItemStack item = new ItemStack(pane);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(" ");
            item.setItemMeta(meta);
        }
        return item;
    }

    private static int[] buildEnchantSlots() {
        List<Integer> list = new ArrayList<>(36);
        for (int row = 0; row < 6; row++) {
            for (int col = 3; col < 9; col++) {
                list.add(row * 9 + col);
            }
        }
        return list.stream().mapToInt(Integer::intValue).toArray();
    }

    private static boolean isAir(ItemStack item) {
        return item == null || item.getType() == Material.AIR;
    }

    private static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
