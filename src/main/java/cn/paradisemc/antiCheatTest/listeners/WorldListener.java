package cn.paradisemc.antiCheatTest.listeners;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import cn.paradisemc.antiCheatTest.config.PluginConfig;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.weather.ThunderChangeEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.plugin.Plugin;

public class WorldListener implements Listener {

    public static void startTask(Plugin plugin) {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            PluginConfig.WorldSection cfg = AntiCheatTest.getInstance().getConfigManager().getConfig().getWorld();
            if (!cfg.isAlwaysDay() && !cfg.isAlwaysClearWeather()) {
                return;
            }
            for (World world : Bukkit.getWorlds()) {
                if (cfg.isAlwaysDay() && world.getTime() != 1000L) {
                    world.setTime(1000L);
                }
                if (cfg.isAlwaysClearWeather()) {
                    if (world.hasStorm()) {
                        world.setStorm(false);
                    }
                    if (world.isThundering()) {
                        world.setThundering(false);
                    }
                }
            }
        }, 0L, 20L);
    }

    @EventHandler(ignoreCancelled = true)
    public void onWeatherChange(WeatherChangeEvent event) {
        if (event.toWeatherState() && AntiCheatTest.getInstance().getConfigManager().getConfig().getWorld().isAlwaysClearWeather()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onThunderChange(ThunderChangeEvent event) {
        if (event.toThunderState() && AntiCheatTest.getInstance().getConfigManager().getConfig().getWorld().isAlwaysClearWeather()) {
            event.setCancelled(true);
        }
    }
}
