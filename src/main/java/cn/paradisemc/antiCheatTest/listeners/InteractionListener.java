package cn.paradisemc.antiCheatTest.listeners;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27
 */
public class InteractionListener implements Listener {

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getClickedBlock() == null) {
            return;
        }

        FileConfiguration config = AntiCheatTest.getInstance().getConfig();
        World world = Bukkit.getWorld(config.getString("scaffold.world"));

        if (!event.getPlayer().getWorld().equals(world)) {
            return;
        }

        int x1 = Math.min(config.getInt("scaffold.x1"), config.getInt("scaffold.x2"));
        int y1 = Math.min(config.getInt("scaffold.y1"), config.getInt("scaffold.y2"));
        int z1 = Math.min(config.getInt("scaffold.z1"), config.getInt("scaffold.z2"));
        int x2 = Math.max(config.getInt("scaffold.x1"), config.getInt("scaffold.x2"));
        int y2 = Math.max(config.getInt("scaffold.y1"), config.getInt("scaffold.y2"));
        int z2 = Math.max(config.getInt("scaffold.z1"), config.getInt("scaffold.z2"));

        Player player = event.getPlayer();
        Block block = event.getClickedBlock();
        int bx = block.getX();
        int by = block.getY();
        int bz = block.getZ();

        boolean inRange = bx >= x1 && bx <= x2
                && by >= y1 && by <= y2
                && bz >= z1 && bz <= z2;

        if (!inRange) {
            event.setCancelled(true);
        }
    }
}