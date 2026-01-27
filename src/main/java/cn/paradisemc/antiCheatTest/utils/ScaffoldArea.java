package cn.paradisemc.antiCheatTest.utils;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27
 */
public class ScaffoldArea {

    private final int minX, maxX;
    private final int minY, maxY;
    private final int minZ, maxZ;
    private final String worldName;

    public ScaffoldArea() {
        FileConfiguration config = AntiCheatTest.getInstance().getConfig();
        this.worldName = config.getString("scaffold.world");
        this.minX = Math.min(config.getInt("scaffold.x1"), config.getInt("scaffold.x2"));
        this.maxX = Math.max(config.getInt("scaffold.x1"), config.getInt("scaffold.x2"));
        this.minY = Math.min(config.getInt("scaffold.y1"), config.getInt("scaffold.y2"));
        this.maxY = Math.max(config.getInt("scaffold.y1"), config.getInt("scaffold.y2"));
        this.minZ = Math.min(config.getInt("scaffold.z1"), config.getInt("scaffold.z2"));
        this.maxZ = Math.max(config.getInt("scaffold.z1"), config.getInt("scaffold.z2"));
    }

    public boolean isInRange(Location location) {
        if (!location.getWorld().getName().equals(worldName)) {
            return false;
        }

        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();

        return x >= minX && x <= maxX
                && y >= minY && y <= maxY
                && z >= minZ && z <= maxZ;
    }

    public boolean isInteractionAllowed(Location location) {
        if (!location.getWorld().getName().equals(worldName)) {
            return false;
        }

        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();

        return x >= minX && x <= maxX
                && y >= (minY - 1) && y <= maxY
                && z >= minZ && z <= maxZ;
    }

    public String getWorldName() {
        return worldName;
    }

    public int getMinX() { return minX; }
    public int getMaxX() { return maxX; }
    public int getMinY() { return minY; }
    public int getMaxY() { return maxY; }
    public int getMinZ() { return minZ; }
    public int getMaxZ() { return maxZ; }
}