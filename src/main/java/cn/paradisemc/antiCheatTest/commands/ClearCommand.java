package cn.paradisemc.antiCheatTest.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27
 */
public class ClearCommand implements TabExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("anticheattest.clear")) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
            return true;
        }

        Player target;
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b用法: /clear <玩家>"));
                return true;
            }
            target = player;
        } else {
            boolean targetingSelf = sender instanceof Player player && args[0].equalsIgnoreCase(player.getName());
            if (!targetingSelf && !sender.hasPermission("anticheattest.clear.others")) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
                return true;
            }
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b找不到玩家: " + args[0]));
                return true;
            }
        }

        target.getInventory().clear();
        target.getInventory().setArmorContents(new ItemStack[4]);

        if (target.equals(sender)) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b背包已清空"));
        } else {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b已清空 " + target.getName() + " 的背包"));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission("anticheattest.clear.others")) {
            List<String> names = new ArrayList<>();
            for (Player online : Bukkit.getOnlinePlayers()) {
                names.add(online.getName());
            }
            return StringUtil.copyPartialMatches(args[0], names, new ArrayList<>());
        }
        return Collections.emptyList();
    }
}
