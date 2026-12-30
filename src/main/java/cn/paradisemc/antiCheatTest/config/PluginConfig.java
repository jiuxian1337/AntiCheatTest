package cn.paradisemc.antiCheatTest.config;

import cc.configurateneko.annotation.DurationRange;
import cc.configurateneko.annotation.NotBlank;
import cc.configurateneko.annotation.Range;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import java.time.Duration;

@Getter
@NoArgsConstructor
@ConfigSerializable
public class PluginConfig {

    public static final int CURRENT_VERSION = 1;

    @Setting("config-version")
    @Range(min = 1, max = 100)
    private int version = CURRENT_VERSION;

    @Setting("language")
    @NotBlank
    private String language = "zh_CN";

    @Setter
    @Setting("auto-reload")
    private boolean autoReload = true;

    @Setting("scaffold")
    private ScaffoldSection scaffold = new ScaffoldSection();

    @Setting("clear-block")
    private ClearBlockSection clearBlock = new ClearBlockSection();

    @Setting("spawn")
    private SpawnSection spawn = new SpawnSection();

    @Setting("respawn")
    private RespawnSection respawn = new RespawnSection();

    @Setting("damage")
    private DamageSection damage = new DamageSection();

    @Setting("chest-clear")
    private ChestClearSection chestClear = new ChestClearSection();

    @Setting("hunger")
    private HungerSection hunger = new HungerSection();

    @Setting("world")
    private WorldSection world = new WorldSection();

    @Setting("messages")
    private MessagesSection messages = new MessagesSection();

    @Getter
    @NoArgsConstructor
    @ConfigSerializable
    public static class ScaffoldSection {
        @Setting("world")
        @NotBlank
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
        @Setter
        @Setting("enabled")
        private boolean enabled = true;

        @Setting("interval")
        @DurationRange(min = "15s")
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
    public static class RespawnSection {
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
        @Setter
        @Setting("default-disabled")
        private boolean defaultDisabled = true;
    }

    @Getter
    @NoArgsConstructor
    @ConfigSerializable
    public static class ChestClearSection {
        @Setter
        @Setting("default-enabled")
        private boolean defaultEnabled = true;
    }

    @Getter
    @NoArgsConstructor
    @ConfigSerializable
    public static class HungerSection {
        @Setter
        @Setting("allow-loss")
        private boolean allowLoss = false;
    }

    @Getter
    @NoArgsConstructor
    @ConfigSerializable
    public static class WorldSection {
        @Setter
        @Setting("always-day")
        private boolean alwaysDay = true;

        @Setter
        @Setting("always-clear-weather")
        private boolean alwaysClearWeather = true;
    }

    @Getter
    @NoArgsConstructor
    @ConfigSerializable
    public static class MessagesSection {
        @Setting("only-player")
        private String onlyPlayer = "&c只有玩家可以使用此命令";
        @Setting("no-permission")
        private String noPermission = "&c你没有权限这样做";
        @Setting("player-not-found")
        private String playerNotFound = "&c找不到玩家: &f{player}";
        @Setting("status-on")
        private String statusOn = "&a已开启";
        @Setting("status-off")
        private String statusOff = "&c已关闭";

        @Setting("fly-toggle")
        private String flyToggle = "&f飞行模式: {status}";
        @Setting("damage-toggle")
        private String damageToggle = "&f受伤免疫: {status}";
        @Setting("hunger-toggle")
        private String hungerToggle = "&f允许掉饱食度: {status}";
        @Setting("chest-clear-usage")
        private String chestClearUsage = "&c用法: /chestclear [玩家] [true|false]";
        @Setting("chest-clear-self")
        private String chestClearSelf = "&f关箱清物: {status}";
        @Setting("chest-clear-other")
        private String chestClearOther = "&f已将 &b{player} &f的关箱清物设为: {status}";

        @Setting("back-no-location")
        private String backNoLocation = "&c你没有死亡位置记录";
        @Setting("back-success")
        private String backSuccess = "&f已返回到上次死亡位置";
        @Setting("spawn-world-missing")
        private String spawnWorldMissing = "&c配置中的 spawn 世界不存在";
        @Setting("spawn-success")
        private String spawnSuccess = "&f传送完成";

        @Setting("gamemode-switched")
        private String gamemodeSwitched = "&f游戏模式已切换为 &b{mode}";
        @Setting("gamemode-adventure")
        private String gamemodeAdventure = "冒险模式";
        @Setting("gamemode-creative")
        private String gamemodeCreative = "创造模式";
        @Setting("gamemode-survival")
        private String gamemodeSurvival = "生存模式";
        @Setting("gamemode-spectator")
        private String gamemodeSpectator = "旁观模式";

        @Setting("clear-usage")
        private String clearUsage = "&c用法: /clear <玩家>";
        @Setting("clear-self")
        private String clearSelf = "&f背包已清空";
        @Setting("clear-other")
        private String clearOther = "&f已清空 &b{player} &f的背包";

        @Setting("kill-usage")
        private String killUsage = "&c用法: /kill <玩家>";
        @Setting("kill-self")
        private String killSelf = "&fGoodbye cruel world...";
        @Setting("kill-other")
        private String killOther = "&f已击杀 &b{player}";

        @Setting("give-usage")
        private String giveUsage = "&c用法: /give [玩家] <物品> [数量] [数据值]";
        @Setting("give-invalid-data")
        private String giveInvalidData = "&c无效的数据值: &f{value}";
        @Setting("give-unknown-item")
        private String giveUnknownItem = "&c未知物品: &f{item}";
        @Setting("give-invalid-amount")
        private String giveInvalidAmount = "&c无效的数量: &f{value}";
        @Setting("give-amount-range")
        private String giveAmountRange = "&c数量必须在 1 到 2304 之间";
        @Setting("give-self")
        private String giveSelf = "&f已获得 &b{amount} &f个 &b{item}";
        @Setting("give-other")
        private String giveOther = "&f已给予 &b{player} {amount} &f个 &b{item}";

        @Setting("effect-usage")
        private String effectUsage = "&c用法: /effect [玩家] <效果|clear> [秒数] [等级] [隐藏粒子]";
        @Setting("effect-clear-self")
        private String effectClearSelf = "&f已清除所有药水效果";
        @Setting("effect-clear-other")
        private String effectClearOther = "&f已清除 &b{player} &f的所有药水效果";
        @Setting("effect-unknown")
        private String effectUnknown = "&c未知效果: &f{effect}";
        @Setting("effect-invalid-seconds")
        private String effectInvalidSeconds = "&c无效的秒数: &f{value}";
        @Setting("effect-seconds-range")
        private String effectSecondsRange = "&c秒数必须在 0 到 1000000 之间";
        @Setting("effect-invalid-amplifier")
        private String effectInvalidAmplifier = "&c无效的等级: &f{value}";
        @Setting("effect-amplifier-range")
        private String effectAmplifierRange = "&c等级必须在 0 到 255 之间";
        @Setting("effect-remove-self")
        private String effectRemoveSelf = "&f已移除效果 &b{effect}";
        @Setting("effect-remove-other")
        private String effectRemoveOther = "&f已移除 &b{player} &f的效果 &b{effect}";
        @Setting("effect-add-self")
        private String effectAddSelf = "&f已获得效果 &b{effect} {level} &7({seconds}秒)";
        @Setting("effect-add-other")
        private String effectAddOther = "&f已给予 &b{player} &f效果 &b{effect} {level} &7({seconds}秒)";

        @Setting("reload-failed")
        private String reloadFailed = "&c配置重载失败 &7({ms}ms)&c: &f{errors}";
        @Setting("reload-no-changes")
        private String reloadNoChanges = "&f配置已重载 &7({ms}ms)&f，无字段变更";
        @Setting("reload-success")
        private String reloadSuccess = "&f配置已重载 &7({ms}ms)&f，变更项: &b{changes}";

        @Setting("clear-block-done")
        private String clearBlockDone = "&f搭路区域方块已清除";
        @Setting("clear-block-one-minute")
        private String clearBlockOneMinute = "&f搭路区域将在 &b1 分钟 &f后清除";
        @Setting("clear-block-ten-seconds")
        private String clearBlockTenSeconds = "&f搭路区域将在 &b10 秒 &f后清除";

        @Setting("chest-no-click")
        private String chestNoClick = "&f箱子统计 &7| &f未点击物品 &7| &f开关延迟: &b{total}ms";
        @Setting("chest-summary")
        private String chestSummary = "&f箱子统计 &7| &f点击: &b{clicks}次 &7| &f总耗时: &b{total}ms";
        @Setting("chest-delay-full")
        private String chestDelayFull = "&f延迟统计 &7| &f开启: &b{open}ms &7| &f点击平均: &b{clickAvg}ms &7| &f关闭: &b{close}ms &7| &f总平均: &b{totalAvg}ms";
        @Setting("chest-delay-short")
        private String chestDelayShort = "&f延迟统计 &7| &f开启: &b{open}ms &7| &f关闭: &b{close}ms &7| &f总平均: &b{totalAvg}ms";
        @Setting("chest-click-prefix")
        private String chestClickPrefix = "&f每次点击 &7| ";
        @Setting("chest-click-item")
        private String chestClickItem = "&f#{index}: &b{ms}ms";
        @Setting("chest-click-separator")
        private String chestClickSeparator = " &7| ";

        @Setting("bed-success")
        private String bedSuccess = "&a✔ 挖床成功";
        @Setting("bed-blocked")
        private String bedBlocked = "&c✘ 挖床失败 &7(被拦截)";
        @Setting("bed-cancelled")
        private String bedCancelled = "&c✘ 挖床失败 &7(被取消)";
        @Setting("bed-not-broken")
        private String bedNotBroken = "&c✘ 挖床失败 &7(未挖掉)";
        @Setting("bed-died")
        private String bedDied = "&c✘ 挖床失败 &7(已死亡)";
        @Setting("bed-aborted")
        private String bedAborted = "&e• 挖床已取消";

        @Setting("menu-title-admin")
        private String menuTitleAdmin = "&8管理菜单";
        @Setting("menu-title-player")
        private String menuTitlePlayer = "&8个人设置";
        @Setting("enchant-title")
        private String enchantTitle = "&8附魔菜单";
    }
}
