package cn.paradisemc.antiCheatTest.listeners;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Chest;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class ChestListener implements Listener {

    private record ChestSession(
            Inventory inventory,
            long openTime,
            List<Long> clicks,
            Map<ItemStack, Integer> chestLoot,
            Map<ItemStack, Integer> playerBefore
    ) {}

    public static final Map<UUID, Boolean> clearOnCloseMap = new HashMap<>();
    private final Map<UUID, ChestSession> sessions = new HashMap<>();

    @EventHandler
    public void onChestOpen(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }
        Material type = event.getClickedBlock().getType();
        if (type != Material.CHEST && type != Material.TRAPPED_CHEST) {
            return;
        }
        Player player = event.getPlayer();
        if (player.isSneaking() && event.getItem() != null && event.getItem().getType() != Material.AIR) {
            return;
        }

        event.setCancelled(true);
        int size = event.getClickedBlock().getState() instanceof Chest chest ? chest.getInventory().getSize() : 27;
        Inventory inv = size == 54
                ? Bukkit.createInventory(null, 54, "Chest")
                : Bukkit.createInventory(null, InventoryType.CHEST);
        fillSkyWarsLoot(inv);

        Map<ItemStack, Integer> chestLoot = countItems(inv.getContents());
        Map<ItemStack, Integer> playerBefore = countItems(player.getInventory().getContents());

        player.openInventory(inv);
        sessions.put(player.getUniqueId(), new ChestSession(inv, System.currentTimeMillis(), new ArrayList<>(), chestLoot, playerBefore));
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        ChestSession session = sessions.get(event.getWhoClicked().getUniqueId());
        if (session == null || !event.getView().getTopInventory().equals(session.inventory()) || event.getRawSlot() < 0) {
            return;
        }
        boolean hasCurrent = event.getCurrentItem() != null && event.getCurrentItem().getType() != Material.AIR;
        boolean hasCursor = event.getCursor() != null && event.getCursor().getType() != Material.AIR;
        if (!hasCurrent && !hasCursor && event.getClick() != ClickType.NUMBER_KEY) {
            return;
        }
        session.clicks().add(System.currentTimeMillis());
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        ChestSession session = sessions.get(event.getWhoClicked().getUniqueId());
        if (session == null || !event.getView().getTopInventory().equals(session.inventory())) {
            return;
        }
        session.clicks().add(System.currentTimeMillis());
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        ChestSession session = sessions.get(uuid);
        if (session == null || !event.getInventory().equals(session.inventory())) {
            return;
        }
        sessions.remove(uuid);

        long closeTime = System.currentTimeMillis();
        long total = closeTime - session.openTime();
        List<Long> clicks = session.clicks();
        Player player = (Player) event.getPlayer();

        boolean defaultEnabled = AntiCheatTest.getInstance().getConfigManager().getConfig().getChestClear().isDefaultEnabled();
        if (clearOnCloseMap.getOrDefault(uuid, defaultEnabled)) {
            removeLootedItems(player, session);
        }

        var msg = AntiCheatTest.messages();
        if (clicks.isEmpty()) {
            AntiCheatTest.send(player, msg.getChestNoClick(), "total", total);
            return;
        }

        long openDelay = clicks.get(0) - session.openTime();
        long closeDelay = closeTime - clicks.get(clicks.size() - 1);
        double avgAll = total / (double) (clicks.size() + 1);

        AntiCheatTest.send(player, msg.getChestSummary(), "clicks", clicks.size(), "total", total);

        if (clicks.size() >= 2) {
            double avgClick = (clicks.get(clicks.size() - 1) - clicks.get(0)) / (double) (clicks.size() - 1);
            AntiCheatTest.send(player, msg.getChestDelayFull(),
                    "open", openDelay,
                    "clickAvg", String.format("%.1f", avgClick),
                    "close", closeDelay,
                    "totalAvg", String.format("%.1f", avgAll));
        } else {
            AntiCheatTest.send(player, msg.getChestDelayShort(),
                    "open", openDelay,
                    "close", closeDelay,
                    "totalAvg", String.format("%.1f", avgAll));
        }

        StringBuilder details = new StringBuilder(msg.getChestClickPrefix());
        long prev = session.openTime();
        for (int i = 0; i < clicks.size(); i++) {
            if (i > 0) {
                details.append(msg.getChestClickSeparator());
            }
            details.append(AntiCheatTest.format(msg.getChestClickItem(), "index", i + 1, "ms", clicks.get(i) - prev));
            prev = clicks.get(i);
        }
        player.sendMessage(AntiCheatTest.color(details.toString()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        sessions.remove(uuid);
        clearOnCloseMap.remove(uuid);
    }

    private static void removeLootedItems(Player player, ChestSession session) {
        PlayerInventory playerInv = player.getInventory();
        Map<ItemStack, Integer> chestAfter = countItems(session.inventory().getContents());
        Map<ItemStack, Integer> playerAfter = countItems(playerInv.getContents());
        boolean changed = false;

        for (Map.Entry<ItemStack, Integer> entry : session.chestLoot().entrySet()) {
            ItemStack template = entry.getKey();
            int taken = entry.getValue() - chestAfter.getOrDefault(template, 0);
            int gained = playerAfter.getOrDefault(template, 0) - session.playerBefore().getOrDefault(template, 0);
            int toRemove = Math.min(taken, gained);
            if (toRemove <= 0) {
                continue;
            }
            changed = true;
            for (int i = 0; i < playerInv.getSize() && toRemove > 0; i++) {
                ItemStack slot = playerInv.getItem(i);
                if (slot == null || !slot.isSimilar(template)) {
                    continue;
                }
                int amt = slot.getAmount();
                if (amt <= toRemove) {
                    playerInv.setItem(i, null);
                    toRemove -= amt;
                } else {
                    slot.setAmount(amt - toRemove);
                    playerInv.setItem(i, slot);
                    toRemove = 0;
                }
            }
        }

        if (changed) {
            player.updateInventory();
        }
    }

    private static Map<ItemStack, Integer> countItems(ItemStack[] items) {
        Map<ItemStack, Integer> counts = new HashMap<>();
        for (ItemStack item : items) {
            if (item == null || item.getType() == Material.AIR) {
                continue;
            }
            ItemStack key = item.clone();
            key.setAmount(1);
            counts.merge(key, item.getAmount(), Integer::sum);
        }
        return counts;
    }

    private static void fillSkyWarsLoot(Inventory inv) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        int size = inv.getSize();
        int count = size == 54 ? rng.nextInt(10, 19) : rng.nextInt(6, 13);
        for (int i = 0; i < count; i++) {
            int slot = rng.nextInt(size);
            while (inv.getItem(slot) != null) {
                slot = (slot + 1) % size;
            }
            inv.setItem(slot, randomLoot(rng));
        }
    }

    private static final Enchantment SHARPNESS = resolveEnchant("SHARPNESS", "DAMAGE_ALL");
    private static final Enchantment PROTECTION = resolveEnchant("PROTECTION", "PROTECTION_ENVIRONMENTAL");
    private static final Material PLANKS = resolveMaterial("OAK_PLANKS", "WOOD");
    private static final Material SNOWBALL = resolveMaterial("SNOWBALL", "SNOW_BALL");

    private static ItemStack randomLoot(ThreadLocalRandom rng) {
        return switch (rng.nextInt(26)) {
            case 0 -> new ItemStack(Material.STONE_SWORD);
            case 1 -> maybeEnchant(new ItemStack(Material.IRON_SWORD), SHARPNESS, rng);
            case 2 -> maybeEnchant(new ItemStack(Material.DIAMOND_SWORD), SHARPNESS, rng);
            case 3 -> new ItemStack(Material.BOW);
            case 4 -> new ItemStack(Material.ARROW, rng.nextInt(8, 17));
            case 5 -> new ItemStack(Material.FISHING_ROD);
            case 6 -> new ItemStack(Material.IRON_PICKAXE);
            case 7 -> new ItemStack(Material.IRON_AXE);
            case 8 -> maybeEnchant(new ItemStack(Material.IRON_HELMET), PROTECTION, rng);
            case 9 -> maybeEnchant(new ItemStack(Material.IRON_CHESTPLATE), PROTECTION, rng);
            case 10 -> maybeEnchant(new ItemStack(Material.IRON_LEGGINGS), PROTECTION, rng);
            case 11 -> maybeEnchant(new ItemStack(Material.IRON_BOOTS), PROTECTION, rng);
            case 12 -> maybeEnchant(new ItemStack(Material.DIAMOND_HELMET), PROTECTION, rng);
            case 13 -> maybeEnchant(new ItemStack(Material.DIAMOND_CHESTPLATE), PROTECTION, rng);
            case 14 -> maybeEnchant(new ItemStack(Material.DIAMOND_LEGGINGS), PROTECTION, rng);
            case 15 -> maybeEnchant(new ItemStack(Material.DIAMOND_BOOTS), PROTECTION, rng);
            case 16 -> new ItemStack(Material.STONE, rng.nextInt(16, 65));
            case 17 -> new ItemStack(PLANKS, rng.nextInt(16, 65));
            case 18 -> new ItemStack(Material.COBBLESTONE, rng.nextInt(16, 65));
            case 19 -> new ItemStack(SNOWBALL, rng.nextInt(8, 17));
            case 20 -> new ItemStack(Material.EGG, rng.nextInt(8, 17));
            case 21 -> new ItemStack(Material.ENDER_PEARL, rng.nextInt(1, 3));
            case 22 -> new ItemStack(Material.GOLDEN_APPLE, rng.nextInt(1, 4));
            case 23 -> new ItemStack(Material.COOKED_BEEF, rng.nextInt(4, 13));
            case 24 -> new ItemStack(rng.nextBoolean() ? Material.WATER_BUCKET : Material.LAVA_BUCKET);
            default -> {
                short[] potions = {8194, 8193, 16421};
                yield new ItemStack(Material.POTION, 1, potions[rng.nextInt(potions.length)]);
            }
        };
    }

    private static ItemStack maybeEnchant(ItemStack item, Enchantment enchantment, ThreadLocalRandom rng) {
        if (enchantment != null && rng.nextInt(3) == 0) {
            item.addEnchantment(enchantment, 1);
        }
        return item;
    }

    private static Material resolveMaterial(String modern, String legacy) {
        Material m = Material.matchMaterial(modern);
        return m != null ? m : Material.matchMaterial(legacy);
    }

    @SuppressWarnings("deprecation")
    private static Enchantment resolveEnchant(String modern, String legacy) {
        Enchantment e = Enchantment.getByName(modern);
        return e != null ? e : Enchantment.getByName(legacy);
    }
}
