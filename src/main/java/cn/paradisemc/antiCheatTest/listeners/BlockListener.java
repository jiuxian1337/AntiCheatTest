package cn.paradisemc.antiCheatTest.listeners;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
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
    public void onBlackBreak(BlockBreakEvent event) {
        FileConfiguration config = AntiCheatTest.getInstance().getConfig();
        World world = Bukkit.getWorld(config.getString("scaffold.world"));
        int x1 = Math.min(config.getInt("scaffold.x1"), config.getInt("scaffold.x2"));
        int y1 = Math.min(config.getInt("scaffold.y1"), config.getInt("scaffold.y2"));
        int z1 = Math.min(config.getInt("scaffold.z1"), config.getInt("scaffold.z2"));
        int x2 = Math.max(config.getInt("scaffold.x1"), config.getInt("scaffold.x2"));
        int y2 = Math.max(config.getInt("scaffold.y1"), config.getInt("scaffold.y2"));
        int z2 = Math.max(config.getInt("scaffold.z1"), config.getInt("scaffold.z2"));
        Player player = event.getPlayer();
        Block block = event.getBlock();int bx = block.getX();
        int by = block.getY();
        int bz = block.getZ();

        boolean inRange = bx >= x1 && bx <= x2
                && by >= y1 && by <= y2
                && bz >= z1 && bz <= z2;

        if (!inRange) {
             event.setCancelled(true);
             player.sendMessage("§c你不能破坏搭路测试区外的方块！");
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        FileConfiguration config = AntiCheatTest.getInstance().getConfig();
        World world = Bukkit.getWorld(config.getString("scaffold.world"));
        int x1 = Math.min(config.getInt("scaffold.x1"), config.getInt("scaffold.x2"));
        int y1 = Math.min(config.getInt("scaffold.y1"), config.getInt("scaffold.y2"));
        int z1 = Math.min(config.getInt("scaffold.z1"), config.getInt("scaffold.z2"));
        int x2 = Math.max(config.getInt("scaffold.x1"), config.getInt("scaffold.x2"));
        int y2 = Math.max(config.getInt("scaffold.y1"), config.getInt("scaffold.y2"));
        int z2 = Math.max(config.getInt("scaffold.z1"), config.getInt("scaffold.z2"));
        Player player = event.getPlayer();
        Block block = event.getBlock();int bx = block.getX();
        int by = block.getY();
        int bz = block.getZ();

        boolean inRange = bx >= x1 && bx <= x2
                && by >= y1 && by <= y2
                && bz >= z1 && bz <= z2;

        if (!inRange) {
            event.setCancelled(true);
            player.sendMessage("§c你不能在搭路测试区外放置方块！");
        }
    }
}
