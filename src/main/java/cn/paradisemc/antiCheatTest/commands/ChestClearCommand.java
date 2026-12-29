package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import cn.paradisemc.antiCheatTest.listeners.ChestListener;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class ChestClearCommand implements TabExecutor {

    private static final List<String> STATES = Arrays.asList("true", "false", "on", "off");

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("anticheattest.chestclear")) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
            return true;
        }

        Player target;
        Boolean desiredState = null;

        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b用法: /chestclear <玩家> [true|false]"));
                return true;
            }
            target = player;
        } else if (args.length == 1 && parseState(args[0]) != null) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b用法: /chestclear <玩家> [true|false]"));
                return true;
            }
            target = player;
            desiredState = parseState(args[0]);
        } else {
            boolean targetingSelf = sender instanceof Player player && args[0].equalsIgnoreCase(player.getName());
            if (!targetingSelf && !sender.hasPermission("anticheattest.chestclear.others")) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
                return true;
            }
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b找不到玩家: " + args[0]));
                return true;
            }
            if (args.length >= 2) {
                desiredState = parseState(args[1]);
                if (desiredState == null) {
                    sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b用法: /chestclear [玩家] [true|false]"));
                    return true;
                }
            }
        }

        UUID uuid = target.getUniqueId();
        boolean defaultEnabled = AntiCheatTest.getInstance().getConfigManager().getConfig().getChestClear().isDefaultEnabled();
        boolean currentState = ChestListener.clearOnCloseMap.getOrDefault(uuid, defaultEnabled);
        boolean newState = desiredState != null ? desiredState : !currentState;
        ChestListener.clearOnCloseMap.put(uuid, newState);

        String statusText = newState ? "&a已开启" : "&c已关闭";
        if (target.equals(sender)) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b关闭箱子后自动清除取出物品: " + statusText));
        } else {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b已将 " + target.getName() + " 关闭箱子后自动清除取出物品设为: " + statusText));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("anticheattest.chestclear")) {
            return Collections.emptyList();
        }

        boolean canTargetOthers = sender.hasPermission("anticheattest.chestclear.others");
        if (args.length == 1) {
            List<String> candidates = new ArrayList<>(STATES);
            if (canTargetOthers) {
                for (Player online : Bukkit.getOnlinePlayers()) {
                    candidates.add(online.getName());
                }
            }
            return StringUtil.copyPartialMatches(args[0], candidates, new ArrayList<>());
        }

        if (args.length == 2 && parseState(args[0]) == null
                && (canTargetOthers || (sender instanceof Player player && args[0].equalsIgnoreCase(player.getName())))) {
            return StringUtil.copyPartialMatches(args[1], STATES, new ArrayList<>());
        }
        return Collections.emptyList();
    }

    private static Boolean parseState(String arg) {
        if (arg.equalsIgnoreCase("true") || arg.equalsIgnoreCase("on")) {
            return Boolean.TRUE;
        }
        if (arg.equalsIgnoreCase("false") || arg.equalsIgnoreCase("off")) {
            return Boolean.FALSE;
        }
        return null;
    }
}
