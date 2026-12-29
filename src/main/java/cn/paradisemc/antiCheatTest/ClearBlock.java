package cn.paradisemc.antiCheatTest;

import cn.paradisemc.antiCheatTest.config.PluginConfig;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27 07:55
 */
public class ClearBlock {

    private static final int ONE_MINUTE_WARNING = 60;
    private static final int TEN_SECONDS_WARNING = 10;
    private static final String MESSAGE_CLEARED = "搭路区域方块已清除";
    private static final String MESSAGE_ONE_MINUTE = "搭路区域将在 &b1 分钟 &f后清除";
    private static final String MESSAGE_TEN_SECONDS = "搭路区域将在 &b10 秒 &f后清除";

    public static void run() {
        new BukkitRunnable() {
            private int lastInterval = intervalSeconds();
            private int secondsLeft = lastInterval;

            @Override
            public void run() {
                PluginConfig cfg = AntiCheatTest.getInstance().getConfigManager().getConfig();
                if (!cfg.getClearBlock().isEnabled()) {
                    return;
                }

                int currentInterval = intervalSeconds();
                if (currentInterval != lastInterval) {
                    lastInterval = currentInterval;
                    secondsLeft = Math.min(secondsLeft, currentInterval);
                }

                if (secondsLeft <= 0) {
                    clearScaffoldArea(cfg.getScaffold());
                    AntiCheatTest.broadcast(MESSAGE_CLEARED);
                    secondsLeft = currentInterval;
                    return;
                }

                if (secondsLeft == ONE_MINUTE_WARNING) {
                    AntiCheatTest.broadcast(MESSAGE_ONE_MINUTE);
                } else if (secondsLeft == TEN_SECONDS_WARNING) {
                    AntiCheatTest.broadcast(MESSAGE_TEN_SECONDS);
                }
                secondsLeft--;
            }

            private int intervalSeconds() {
                return (int) AntiCheatTest.getInstance().getConfigManager().getConfig().getClearBlock().getInterval().getSeconds();
            }

            private void clearScaffoldArea(PluginConfig.ScaffoldSection area) {
                World world = Bukkit.getWorld(area.getWorld());
                if (world == null) {
                    return;
                }
                for (int x = area.minX(); x <= area.maxX(); x++) {
                    for (int y = area.minY(); y <= area.maxY(); y++) {
                        for (int z = area.minZ(); z <= area.maxZ(); z++) {
                            world.getBlockAt(x, y, z).setType(Material.AIR);
                        }
                    }
                }
            }
        }.runTaskTimer(AntiCheatTest.getInstance(), 0L, 20L);
    }
}
