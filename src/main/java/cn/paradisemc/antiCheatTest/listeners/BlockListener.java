package cn.paradisemc.antiCheatTest.listeners;

import cn.paradisemc.antiCheatTest.utils.ScaffoldArea;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27 08:37
 */
public class BlockListener implements Listener {

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        ScaffoldArea area = new ScaffoldArea();

        if (!area.isInRange(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        ScaffoldArea area = new ScaffoldArea();

        if (!area.isInRange(event.getBlock().getLocation())) {
            event.setCancelled(true);
            return;
        }

        Player player = event.getPlayer();
        player.updateInventory();
    }
}
