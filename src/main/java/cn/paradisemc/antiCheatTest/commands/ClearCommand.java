package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import cn.paradisemc.antiCheatTest.utils.ScaffoldArea;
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
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
                return true;
            }
        }

        AntiCheatTest plugin = AntiCheatTest.getInstance();
        World world = Bukkit.getWorld(plugin.getConfig().getString("scaffold.world"));

        if (world == null) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&c世界不存在"));
            return true;
        }

        ScaffoldArea area = new ScaffoldArea();
        int minX = area.getMinX();
        int maxX = area.getMaxX();
        int minY = area.getMinY();
        int maxY = area.getMaxY();
        int minZ = area.getMinZ();
        int maxZ = area.getMaxZ();

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    Block block = world.getBlockAt(x, y, z);
                    block.setType(Material.AIR);
                }
            }
        }

        Bukkit.broadcastMessage(ChatColor.translateAlternateColorCodes('&', "&b搭路区方块已清除"));
        return true;
    }
}