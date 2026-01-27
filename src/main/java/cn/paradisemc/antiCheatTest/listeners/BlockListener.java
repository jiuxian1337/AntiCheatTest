package cn.paradisemc.antiCheatTest.listeners;

import cn.paradisemc.antiCheatTest.utils.ScaffoldArea;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockPlaceEvent;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27 08:37
 */
public class BlockListener implements Listener {

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == org.bukkit.GameMode.CREATIVE) {
            return;
        }

        ScaffoldArea area = new ScaffoldArea();

        if (!area.isInRange(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == org.bukkit.GameMode.CREATIVE) {
            return;
        }

        ScaffoldArea area = new ScaffoldArea();

        if (!area.isInRange(event.getBlock().getLocation())) {
            event.setCancelled(true);
            return;
        }

        player.updateInventory();
    }

    @EventHandler
    public void onBlockFlow(BlockFromToEvent event) {
        Material blockType = event.getBlock().getType();

        if (blockType == Material.WATER || blockType == Material.LAVA) {
            ScaffoldArea area = new ScaffoldArea();
            Location sourceLocation = event.getBlock().getLocation();
            Location targetLocation = event.getToBlock().getLocation();

            if (area.isInRange(sourceLocation) || area.isInRange(targetLocation)) {
                event.setCancelled(true);
            }
        }
    }
}
