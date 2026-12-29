package cn.paradisemc.antiCheatTest.commands;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27
 */
public class GmsCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b只有玩家可以使用此命令"));
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("anticheattest.gms")) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
            return true;
        }

        player.setGameMode(GameMode.SURVIVAL);
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b游戏模式已切换为生存模式"));

        return true;
    }
}