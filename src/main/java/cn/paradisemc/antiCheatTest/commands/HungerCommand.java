package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import cn.paradisemc.antiCheatTest.listeners.HungerListener;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HungerCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b只有玩家可以使用此命令"));
            return true;
        }
        if (!player.hasPermission("anticheattest.hunger")) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
            return true;
        }

        boolean defaultAllow = AntiCheatTest.getInstance().getConfigManager().getConfig().getHunger().isAllowLoss();
        boolean next = !HungerListener.allowHungerLossMap.getOrDefault(player.getUniqueId(), defaultAllow);
        HungerListener.allowHungerLossMap.put(player.getUniqueId(), next);
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', next ? "&b已允许掉饱食度" : "&b已禁止掉饱食度"));
        return true;
    }
}
