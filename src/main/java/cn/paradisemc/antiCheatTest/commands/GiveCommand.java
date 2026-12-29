package cn.paradisemc.antiCheatTest.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class GiveCommand implements TabExecutor {

    private static final List<String> MATERIAL_NAMES = new ArrayList<>();
    private static final List<String> AMOUNTS = Arrays.asList("1", "16", "32", "64");
    private static final List<String> DATA_VALUES = Collections.singletonList("0");

    static {
        for (Material material : Material.values()) {
            if (material != Material.AIR) {
                MATERIAL_NAMES.add(material.name().toLowerCase(Locale.ROOT));
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("anticheattest.give")) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
            return true;
        }

        boolean canTargetOthers = sender.hasPermission("anticheattest.give.others");
        if (args.length == 0) {
            String usage = canTargetOthers ? "&b用法: /give [玩家] <物品> [数量] [数据值]" : "&b用法: /give <物品> [数量] [数据值]";
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', usage));
            return true;
        }

        Player target;
        int offset;
        if (!(sender instanceof Player player)) {
            if (args.length < 2) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b用法: /give <玩家> <物品> [数量] [数据值]"));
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
            boolean firstIsPlayer = matched != null && (parseMaterial(args[0]) == null
                    || (args.length >= 2 && parseMaterial(args[1]) != null && !isInt(args[1])));
            if (firstIsPlayer) {
                if (!matched.equals(player) && !canTargetOthers) {
                    sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b用法: /give [玩家] <物品> [数量] [数据值]"));
                    return true;
                }
                target = matched;
                offset = 1;
            } else {
                target = player;
                offset = 0;
            }
        }

        String itemArg = stripNamespace(args[offset]);
        short data = 0;
        int colon = itemArg.indexOf(':');
        if (colon != -1) {
            try {
                data = Short.parseShort(itemArg.substring(colon + 1));
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b无效的数据值: " + itemArg.substring(colon + 1)));
                return true;
            }
            itemArg = itemArg.substring(0, colon);
        }

        Material material = Material.matchMaterial(itemArg);
        if (material == null || material == Material.AIR) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b未知物品: " + args[offset]));
            return true;
        }

        int amount = 1;
        if (args.length > offset + 1) {
            try {
                amount = Integer.parseInt(args[offset + 1]);
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b无效的数量: " + args[offset + 1]));
                return true;
            }
            if (amount < 1 || amount > 2304) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b数量必须在 1 到 2304 之间"));
                return true;
            }
        }

        if (args.length > offset + 2) {
            try {
                data = Short.parseShort(args[offset + 2]);
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b无效的数据值: " + args[offset + 2]));
                return true;
            }
        }

        target.getInventory().addItem(new ItemStack(material, amount, data));
        String itemName = material.name().toLowerCase(Locale.ROOT);
        if (target.equals(sender)) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b已获得 " + amount + " 个 " + itemName));
        } else {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b已给予 " + target.getName() + " " + amount + " 个 " + itemName));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("anticheattest.give")) {
            return Collections.emptyList();
        }

        boolean canTargetOthers = sender.hasPermission("anticheattest.give.others");
        if (args.length == 1) {
            List<String> candidates = new ArrayList<>(MATERIAL_NAMES);
            if (canTargetOthers) {
                for (Player online : Bukkit.getOnlinePlayers()) {
                    candidates.add(online.getName());
                }
            }
            return StringUtil.copyPartialMatches(args[0], candidates, new ArrayList<>());
        }

        boolean firstIsPlayer = (canTargetOthers || !(sender instanceof Player))
                && Bukkit.getPlayerExact(args[0]) != null
                && parseMaterial(args[0]) == null;
        int itemArgPos = firstIsPlayer ? args.length - 1 : args.length;

        return switch (itemArgPos) {
            case 1 -> StringUtil.copyPartialMatches(args[args.length - 1], MATERIAL_NAMES, new ArrayList<>());
            case 2 -> StringUtil.copyPartialMatches(args[args.length - 1], AMOUNTS, new ArrayList<>());
            case 3 -> StringUtil.copyPartialMatches(args[args.length - 1], DATA_VALUES, new ArrayList<>());
            default -> Collections.emptyList();
        };
    }

    private static Material parseMaterial(String raw) {
        String s = stripNamespace(raw);
        int colon = s.indexOf(':');
        if (colon != -1) {
            s = s.substring(0, colon);
        }
        Material m = Material.matchMaterial(s);
        return m == Material.AIR ? null : m;
    }

    private static String stripNamespace(String s) {
        return s.toLowerCase(Locale.ROOT).startsWith("minecraft:") ? s.substring(10) : s;
    }

    private static boolean isInt(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
