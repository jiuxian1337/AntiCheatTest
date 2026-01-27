package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27
 */
public class ClearCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
            if (!player.hasPermission("anticheattest.clear")) {
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&c你没有权限使用此命令"));
                return true;
            }
        }

        AntiCheatTest plugin = AntiCheatTest.getInstance();
        World world = Bukkit.getWorld(plugin.getConfig().getString("scaffold.world"));
        int x1 = Math.min(plugin.getConfig().getInt("scaffold.x1"), plugin.getConfig().getInt("scaffold.x2"));
        int y1 = Math.min(plugin.getConfig().getInt("scaffold.y1"), plugin.getConfig().getInt("scaffold.y2"));
        int z1 = Math.min(plugin.getConfig().getInt("scaffold.z1"), plugin.getConfig().getInt("scaffold.z2"));
        int x2 = Math.max(plugin.getConfig().getInt("scaffold.x1"), plugin.getConfig().getInt("scaffold.x2"));
        int y2 = Math.max(plugin.getConfig().getInt("scaffold.y1"), plugin.getConfig().getInt("scaffold.y2"));
        int z2 = Math.max(plugin.getConfig().getInt("scaffold.z1"), plugin.getConfig().getInt("scaffold.z2"));

        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) {
                    Block block = world.getBlockAt(x, y, z);
                    block.setType(Material.AIR);
                }
            }
        }

        Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&b搭路区方块已清除"));
        return true;
    }
}