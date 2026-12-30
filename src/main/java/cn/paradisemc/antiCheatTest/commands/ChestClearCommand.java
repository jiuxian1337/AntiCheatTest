package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import cn.paradisemc.antiCheatTest.listeners.ChestListener;
import org.bukkit.Bukkit;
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
        var msg = AntiCheatTest.messages();
        if (!sender.hasPermission("anticheattest.chestclear")) {
            AntiCheatTest.send(sender, msg.getNoPermission());
            return true;
        }

        Player target;
        Boolean desiredState = null;

        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                AntiCheatTest.send(sender, msg.getChestClearUsage());
                return true;
            }
            target = player;
        } else if (args.length == 1 && parseState(args[0]) != null) {
            if (!(sender instanceof Player player)) {
                AntiCheatTest.send(sender, msg.getChestClearUsage());
                return true;
            }
            target = player;
            desiredState = parseState(args[0]);
        } else {
            boolean targetingSelf = sender instanceof Player player && args[0].equalsIgnoreCase(player.getName());
            if (!targetingSelf && !sender.hasPermission("anticheattest.chestclear.others")) {
                AntiCheatTest.send(sender, msg.getNoPermission());
                return true;
            }
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                AntiCheatTest.send(sender, msg.getPlayerNotFound(), "player", args[0]);
                return true;
            }
            if (args.length >= 2) {
                desiredState = parseState(args[1]);
                if (desiredState == null) {
                    AntiCheatTest.send(sender, msg.getChestClearUsage());
                    return true;
                }
            }
        }

        UUID uuid = target.getUniqueId();
        boolean defaultEnabled = AntiCheatTest.getInstance().getConfigManager().getConfig().getChestClear().isDefaultEnabled();
        boolean currentState = ChestListener.clearOnCloseMap.getOrDefault(uuid, defaultEnabled);
        boolean newState = desiredState != null ? desiredState : !currentState;
        ChestListener.clearOnCloseMap.put(uuid, newState);

        String statusText = newState ? msg.getStatusOn() : msg.getStatusOff();
        if (target.equals(sender)) {
            AntiCheatTest.send(sender, msg.getChestClearSelf(), "status", statusText);
        } else {
            AntiCheatTest.send(sender, msg.getChestClearOther(), "player", target.getName(), "status", statusText);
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
