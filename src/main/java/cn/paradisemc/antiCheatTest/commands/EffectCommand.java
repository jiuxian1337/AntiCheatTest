package cn.paradisemc.antiCheatTest.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EffectCommand implements TabExecutor {

    private static final Map<String, PotionEffectType> EFFECTS = new LinkedHashMap<>();
    private static final List<String> EFFECT_OPTIONS = new ArrayList<>();
    private static final List<String> DURATIONS = Arrays.asList("30", "60", "300", "1000000", "0");
    private static final List<String> AMPLIFIERS = Arrays.asList("0", "1", "2", "3", "4");
    private static final List<String> BOOLEANS = Arrays.asList("false", "true");

    static {
        EFFECTS.put("speed", PotionEffectType.SPEED);
        EFFECTS.put("slowness", PotionEffectType.SLOW);
        EFFECTS.put("haste", PotionEffectType.FAST_DIGGING);
        EFFECTS.put("mining_fatigue", PotionEffectType.SLOW_DIGGING);
        EFFECTS.put("strength", PotionEffectType.INCREASE_DAMAGE);
        EFFECTS.put("instant_health", PotionEffectType.HEAL);
        EFFECTS.put("instant_damage", PotionEffectType.HARM);
        EFFECTS.put("jump_boost", PotionEffectType.JUMP);
        EFFECTS.put("nausea", PotionEffectType.CONFUSION);
        EFFECTS.put("regeneration", PotionEffectType.REGENERATION);
        EFFECTS.put("resistance", PotionEffectType.DAMAGE_RESISTANCE);
        EFFECTS.put("fire_resistance", PotionEffectType.FIRE_RESISTANCE);
        EFFECTS.put("water_breathing", PotionEffectType.WATER_BREATHING);
        EFFECTS.put("invisibility", PotionEffectType.INVISIBILITY);
        EFFECTS.put("blindness", PotionEffectType.BLINDNESS);
        EFFECTS.put("night_vision", PotionEffectType.NIGHT_VISION);
        EFFECTS.put("hunger", PotionEffectType.HUNGER);
        EFFECTS.put("weakness", PotionEffectType.WEAKNESS);
        EFFECTS.put("poison", PotionEffectType.POISON);
        EFFECTS.put("wither", PotionEffectType.WITHER);
        EFFECTS.put("health_boost", PotionEffectType.HEALTH_BOOST);
        EFFECTS.put("absorption", PotionEffectType.ABSORPTION);
        EFFECTS.put("saturation", PotionEffectType.SATURATION);

        EFFECT_OPTIONS.add("clear");
        EFFECT_OPTIONS.addAll(EFFECTS.keySet());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("anticheattest.effect")) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
            return true;
        }

        boolean canTargetOthers = sender.hasPermission("anticheattest.effect.others");
        if (args.length == 0) {
            String usage = canTargetOthers
                    ? "&b用法: /effect [玩家] <效果|clear> [秒数] [等级] [隐藏粒子]"
                    : "&b用法: /effect <效果|clear> [秒数] [等级] [隐藏粒子]";
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', usage));
            return true;
        }

        Player target;
        int offset;
        if (!(sender instanceof Player player)) {
            if (args.length < 2) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b用法: /effect <玩家> <效果|clear> [秒数] [等级] [隐藏粒子]"));
                return true;
            }
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b找不到玩家: " + args[0]));
                return true;
            }
            offset = 1;
        } else {
            Player matched = Bukkit.getPlayerExact(args[0]);
            boolean firstIsPlayer = matched != null && !args[0].equalsIgnoreCase("clear") && parseEffect(args[0]) == null;
            if (firstIsPlayer) {
                if (!matched.equals(player) && !canTargetOthers) {
                    sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b用法: /effect [玩家] <效果|clear> [秒数] [等级] [隐藏粒子]"));
                    return true;
                }
                target = matched;
                offset = 1;
            } else {
                target = player;
                offset = 0;
            }
        }

        String effectArg = args[offset];
        if (effectArg.equalsIgnoreCase("clear")) {
            for (PotionEffect effect : target.getActivePotionEffects()) {
                target.removePotionEffect(effect.getType());
            }
            if (target.equals(sender)) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b已清除所有药水效果"));
            } else {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b已清除 " + target.getName() + " 的所有药水效果"));
            }
            return true;
        }

        PotionEffectType type = parseEffect(effectArg);
        if (type == null) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b未知效果: " + effectArg));
            return true;
        }

        int seconds = 30;
        if (args.length > offset + 1) {
            try {
                seconds = Integer.parseInt(args[offset + 1]);
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b无效的秒数: " + args[offset + 1]));
                return true;
            }
            if (seconds < 0 || seconds > 1000000) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b秒数必须在 0 到 1000000 之间"));
                return true;
            }
        }

        int amplifier = 0;
        if (args.length > offset + 2) {
            try {
                amplifier = Integer.parseInt(args[offset + 2]);
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b无效的等级: " + args[offset + 2]));
                return true;
            }
            if (amplifier < 0 || amplifier > 255) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b等级必须在 0 到 255 之间"));
                return true;
            }
        }

        boolean hideParticles = args.length > offset + 3 && Boolean.parseBoolean(args[offset + 3]);

        if (seconds == 0) {
            target.removePotionEffect(type);
            if (target.equals(sender)) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b已移除效果 " + effectArg.toLowerCase(Locale.ROOT)));
            } else {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b已移除 " + target.getName() + " 的效果 " + effectArg.toLowerCase(Locale.ROOT)));
            }
            return true;
        }

        target.addPotionEffect(new PotionEffect(type, seconds * 20, amplifier, false, !hideParticles), true);
        String name = effectArg.toLowerCase(Locale.ROOT);
        if (target.equals(sender)) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b已获得效果 " + name + " " + (amplifier + 1) + " (" + seconds + "秒)"));
        } else {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b已给予 " + target.getName() + " 效果 " + name + " " + (amplifier + 1) + " (" + seconds + "秒)"));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("anticheattest.effect")) {
            return Collections.emptyList();
        }

        boolean canTargetOthers = sender.hasPermission("anticheattest.effect.others");
        if (args.length == 1) {
            List<String> candidates = new ArrayList<>(EFFECT_OPTIONS);
            if (canTargetOthers) {
                for (Player online : Bukkit.getOnlinePlayers()) {
                    candidates.add(online.getName());
                }
            }
            return StringUtil.copyPartialMatches(args[0], candidates, new ArrayList<>());
        }

        boolean firstIsPlayer = (canTargetOthers || !(sender instanceof Player))
                && Bukkit.getPlayerExact(args[0]) != null
                && !args[0].equalsIgnoreCase("clear")
                && parseEffect(args[0]) == null;
        int offset = firstIsPlayer ? 1 : 0;
        int effectArgPos = args.length - offset;

        if (effectArgPos == 1) {
            return StringUtil.copyPartialMatches(args[args.length - 1], EFFECT_OPTIONS, new ArrayList<>());
        }
        if (args[offset].equalsIgnoreCase("clear")) {
            return Collections.emptyList();
        }
        return switch (effectArgPos) {
            case 2 -> StringUtil.copyPartialMatches(args[args.length - 1], DURATIONS, new ArrayList<>());
            case 3 -> StringUtil.copyPartialMatches(args[args.length - 1], AMPLIFIERS, new ArrayList<>());
            case 4 -> StringUtil.copyPartialMatches(args[args.length - 1], BOOLEANS, new ArrayList<>());
            default -> Collections.emptyList();
        };
    }

    @SuppressWarnings("deprecation")
    private static PotionEffectType parseEffect(String raw) {
        String key = raw.toLowerCase(Locale.ROOT);
        if (key.startsWith("minecraft:")) {
            key = key.substring(10);
        }
        PotionEffectType type = EFFECTS.get(key);
        if (type != null) {
            return type;
        }
        type = PotionEffectType.getByName(key.toUpperCase(Locale.ROOT));
        if (type != null) {
            return type;
        }
        try {
            return PotionEffectType.getById(Integer.parseInt(key));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
