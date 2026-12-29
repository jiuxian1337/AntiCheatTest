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

    private static final int CLEAR_INTERVAL_SECONDS = 300;
    private static final int ONE_MINUTE_WARNING = 60;
    private static final int TEN_SECONDS_WARNING = 10;
    private static final String WORLD_CONFIG_KEY = "scaffold.world";
    private static final String MESSAGE_CLEARED = "&b搭路区域方块已清除";
    private static final String MESSAGE_ONE_MINUTE = "&b搭路区域将在 1 分钟后被清除!";
    private static final String MESSAGE_TEN_SECONDS = "&b搭路区域将在 10 秒后被清除!";

    public static void run() {
        new BukkitRunnable() {
            private int secondsLeft = CLEAR_INTERVAL_SECONDS;

            @Override
            public void run() {
                if (secondsLeft <= 0) {
                    clearScaffoldArea();
                    Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', MESSAGE_CLEARED));
                    resetTimer();
                    return;
                }

                sendWarningMessages();
                secondsLeft--;
            }

            private void clearScaffoldArea() {
                FileConfiguration config = AntiCheatTest.getInstance().getConfig();
                World world = Bukkit.getWorld(config.getString(WORLD_CONFIG_KEY));

                if (world == null) {
                    return;
                }

                ScaffoldArea area = new ScaffoldArea(config);
                area.clearBlocks(world);
            }

            private void sendWarningMessages() {
                if (secondsLeft == ONE_MINUTE_WARNING) {
                    Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', MESSAGE_ONE_MINUTE));
                } else if (secondsLeft == TEN_SECONDS_WARNING) {
                    Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', MESSAGE_TEN_SECONDS));
                }
            }

            private void resetTimer() {
                secondsLeft = CLEAR_INTERVAL_SECONDS;
            }
        }.runTaskTimer(AntiCheatTest.getInstance(), 0L, 20L);
    }

    private static class ScaffoldArea {
        private final int minX, maxX;
        private final int minY, maxY;
        private final int minZ, maxZ;

        public ScaffoldArea(FileConfiguration config) {
            this.minX = Math.min(config.getInt("scaffold.x1"), config.getInt("scaffold.x2"));
            this.maxX = Math.max(config.getInt("scaffold.x1"), config.getInt("scaffold.x2"));
            this.minY = Math.min(config.getInt("scaffold.y1"), config.getInt("scaffold.y2"));
            this.maxY = Math.max(config.getInt("scaffold.y1"), config.getInt("scaffold.y2"));
            this.minZ = Math.min(config.getInt("scaffold.z1"), config.getInt("scaffold.z2"));
            this.maxZ = Math.max(config.getInt("scaffold.z1"), config.getInt("scaffold.z2"));
        }

        public void clearBlocks(World world) {
            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        Block block = world.getBlockAt(x, y, z);
                        block.setType(Material.AIR);
                    }
                }
            }
        }
    }
}
