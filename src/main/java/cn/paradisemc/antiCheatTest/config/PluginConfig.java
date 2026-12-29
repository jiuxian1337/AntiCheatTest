package cn.paradisemc.antiCheatTest.config;

import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import java.time.Duration;
import java.util.List;

@Getter
@NoArgsConstructor
@ConfigSerializable
public class PluginConfig {

    public static final int CURRENT_VERSION = 1;

    @Setting("config-version")
    @Range(min = 1, max = 100)
    @CommentKey("config-version")
    private int version = CURRENT_VERSION;

    @Setting("language")
    @NotBlank
    @CommentKey("language")
    private String language = "zh_CN";

    @Setting("auto-reload")
    @CommentKey("auto-reload")
    private boolean autoReload = true;

    @Setting("scaffold")
    @CommentKey("scaffold")
    private ScaffoldSection scaffold = new ScaffoldSection();

    @Setting("clear-block")
    @CommentKey("clear-block")
    private ClearBlockSection clearBlock = new ClearBlockSection();

    @Setting("spawn")
    @CommentKey("spawn")
    private SpawnSection spawn = new SpawnSection();

    @Setting("damage")
    @CommentKey("damage")
    private DamageSection damage = new DamageSection();

    @Setting("chest-clear")
    @CommentKey("chest-clear")
    private ChestClearSection chestClear = new ChestClearSection();

    public void validate(List<String> errors) {
        if (clearBlock.interval == null || clearBlock.interval.getSeconds() < 15) {
            errors.add("clear-block.interval 必须不少于 15s (当前: " + clearBlock.interval + ")");
        }
        if (scaffold.y1 < 0 || scaffold.y1 > 255 || scaffold.y2 < 0 || scaffold.y2 > 255) {
            errors.add("scaffold.y1/y2 必须在 0..255 之间");
        }
    }

    @Getter
    @NoArgsConstructor
    @ConfigSerializable
    public static class ScaffoldSection {
        @Setting("world")
        @NotBlank
        @CommentKey("scaffold.world")
        private String world = "world";

        @Setting("x1")
        private int x1 = 236;

        @Setting("y1")
        @Range(min = 0, max = 255)
        private int y1 = 62;

        @Setting("z1")
        private int z1 = 166;

        @Setting("x2")
        private int x2 = 291;

        @Setting("y2")
        @Range(min = 0, max = 255)
        private int y2 = 255;

        @Setting("z2")
        private int z2 = 206;

        public int minX() { return Math.min(x1, x2); }
        public int maxX() { return Math.max(x1, x2); }
        public int minY() { return Math.min(y1, y2); }
        public int maxY() { return Math.max(y1, y2); }
        public int minZ() { return Math.min(z1, z2); }
        public int maxZ() { return Math.max(z1, z2); }

        public boolean isInRange(Location location) {
            if (location == null || location.getWorld() == null || !location.getWorld().getName().equals(world)) {
                return false;
            }
            int x = location.getBlockX();
            int y = location.getBlockY();
            int z = location.getBlockZ();
            return x >= minX() && x <= maxX()
                    && y >= minY() && y <= maxY()
                    && z >= minZ() && z <= maxZ();
        }
    }

    @Getter
    @NoArgsConstructor
    @ConfigSerializable
    public static class ClearBlockSection {
        @Setting("enabled")
        @CommentKey("clear-block.enabled")
        private boolean enabled = true;

        @Setting("interval")
        @CommentKey("clear-block.interval")
        private Duration interval = Duration.ofSeconds(300);
    }

    @Getter
    @NoArgsConstructor
    @ConfigSerializable
    public static class SpawnSection {
        @Setting("world")
        @NotBlank
        private String world = "world";

        @Setting("x")
        private double x = 211.5;

        @Setting("y")
        @Range(min = -64, max = 320)
        private double y = 61.0;

        @Setting("z")
        private double z = 162.5;

        @Setting("yaw")
        private float yaw = 0.0f;

        @Setting("pitch")
        private float pitch = 0.0f;

        public Location toLocation() {
            World target = Bukkit.getWorld(world);
            return target == null ? null : new Location(target, x, y, z, yaw, pitch);
        }
    }

    @Getter
    @NoArgsConstructor
    @ConfigSerializable
    public static class DamageSection {
        @Setting("default-disabled")
        @CommentKey("damage.default-disabled")
        private boolean defaultDisabled = true;
    }

    @Getter
    @NoArgsConstructor
    @ConfigSerializable
    public static class ChestClearSection {
        @Setting("default-enabled")
        @CommentKey("chest-clear.default-enabled")
        private boolean defaultEnabled = true;
    }
}
