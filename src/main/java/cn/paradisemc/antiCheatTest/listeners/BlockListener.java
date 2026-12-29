package cn.paradisemc.antiCheatTest.listeners;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import cn.paradisemc.antiCheatTest.config.PluginConfig;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27 08:37
 */
public class BlockListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }

        PluginConfig.ScaffoldSection area = scaffold();

        if (!area.isInRange(event.getBlock().getLocation())) {
            event.setCancelled(true);
            if (BedListener.isBed(event.getBlock().getType())) {
                BedListener.onProtectedBedBreak(player);
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }

        if (!scaffold().isInRange(event.getBlock().getLocation())) {
            event.setCancelled(true);
            return;
        }

        player.updateInventory();
    }

    @EventHandler
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) {
            return;
        }

        if (!scaffold().isInRange(event.getBlockClicked().getRelative(event.getBlockFace()).getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockFlow(BlockFromToEvent event) {
        if (!event.getBlock().isLiquid()) {
            return;
        }

        PluginConfig.ScaffoldSection area = scaffold();
        boolean sourceIn = area.isInRange(event.getBlock().getLocation());
        boolean targetIn = area.isInRange(event.getToBlock().getLocation());
        if (sourceIn != targetIn) {
            event.setCancelled(true);
        }
    }

    private static PluginConfig.ScaffoldSection scaffold() {
        return AntiCheatTest.getInstance().getConfigManager().getConfig().getScaffold();
    }
}
