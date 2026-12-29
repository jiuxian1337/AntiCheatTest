package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.listeners.DeathListener;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27
 */
public class BackCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b只有玩家可以使用此命令"));
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("anticheattest.back")) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
            return true;
        }

        if (!DeathListener.deathLocations.containsKey(player.getUniqueId())) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有死亡位置记录"));
            return true;
        }

        Location deathLocation = DeathListener.deathLocations.get(player.getUniqueId());
        player.teleport(deathLocation);
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b已返回到上次死亡位置"));

        return true;
    }
}