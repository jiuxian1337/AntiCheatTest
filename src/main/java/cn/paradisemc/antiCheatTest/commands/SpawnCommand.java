package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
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
public class SpawnCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b只有玩家可以使用此命令"));
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("anticheattest.spawn")) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
            return true;
        }

        Location spawnLocation = AntiCheatTest.getInstance().getConfigManager().getConfig().getSpawn().toLocation();
        if (spawnLocation == null) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b配置中的 spawn 世界不存在"));
            return true;
        }

        player.teleport(spawnLocation);
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b传送完成!"));

        return true;
    }
}
