package cn.paradisemc.antiCheatTest.utils;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import cn.paradisemc.antiCheatTest.config.PluginConfig;
import org.bukkit.Location;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27
 */
public class ScaffoldArea {

    private final PluginConfig.ScaffoldSection section;

    public ScaffoldArea() {
        this.section = AntiCheatTest.getInstance().getConfigManager().getConfig().getScaffold();
    }

    public boolean isInRange(Location location) {
        return section.isInRange(location);
    }

    public String getWorldName() {
        return section.getWorld();
    }

    public int getMinX() { return section.minX(); }
    public int getMaxX() { return section.maxX(); }
    public int getMinY() { return section.minY(); }
    public int getMaxY() { return section.maxY(); }
    public int getMinZ() { return section.minZ(); }
    public int getMaxZ() { return section.maxZ(); }
}
