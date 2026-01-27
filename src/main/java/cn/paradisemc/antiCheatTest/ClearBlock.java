package cn.paradisemc.antiCheatTest;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27 07:55
 */
public class ClearBlock {
    public static void run() {
        new BukkitRunnable() {
            int secondsLeft = 300;

            @Override
            public void run() {
                if (secondsLeft <= 0) {
                    FileConfiguration config = AntiCheatTest.getInstance().getConfig();
                    World world = Bukkit.getWorld(config.getString("scaffold.world"));
                    int x1 = Math.min(config.getInt("scaffold.x1"), config.getInt("scaffold.x2"));
                    int y1 = Math.min(config.getInt("scaffold.y1"), config.getInt("scaffold.y2"));
                    int z1 = Math.min(config.getInt("scaffold.z1"), config.getInt("scaffold.z2"));
                    int x2 = Math.max(config.getInt("scaffold.x1"), config.getInt("scaffold.x2"));
                    int y2 = Math.max(config.getInt("scaffold.y1"), config.getInt("scaffold.y2"));
                    int z2 = Math.max(config.getInt("scaffold.z1"), config.getInt("scaffold.z2"));

                    for (int x = x1; x <= x2; x++) {
                        for (int y = y1; y <= y2; y++) {
                            for (int z = z1; z <= z2; z++) {
                                Block block = world.getBlockAt(x, y, z);
                                block.setType(Material.AIR);
                            }
                        }
                    }

                    Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&a搭路区方块已清除"));

                    secondsLeft = 300;
                    return;
                }

                if (secondsLeft == 60) {
                    Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&b搭路区域将在 1 分钟后被清除!"));
                } else if (secondsLeft == 10) {
                    Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&b搭路区域将在 10 秒后被清除!"));
                }

                secondsLeft--;
            }
        }.runTaskTimer(AntiCheatTest.getInstance(), 0L, 20L);
    }
}
