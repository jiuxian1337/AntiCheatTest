package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import org.bukkit.Bukkit;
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
            AntiCheatTest.error(sender, "你没有权限这样做");
            return true;
        }

        Player target;
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                AntiCheatTest.error(sender, "用法: /clear <玩家>");
                return true;
            }
            target = player;
        } else {
            boolean targetingSelf = sender instanceof Player player && args[0].equalsIgnoreCase(player.getName());
            if (!targetingSelf && !sender.hasPermission("anticheattest.clear.others")) {
                AntiCheatTest.error(sender, "你没有权限这样做");
                return true;
            }
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                AntiCheatTest.error(sender, "找不到玩家: &f" + args[0]);
                return true;
            }
        }

        target.getInventory().clear();
        target.getInventory().setArmorContents(new ItemStack[4]);

        if (target.equals(sender)) {
            AntiCheatTest.send(sender, "背包已清空");
        } else {
            AntiCheatTest.send(sender, "已清空 &b" + target.getName() + " &f的背包");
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
