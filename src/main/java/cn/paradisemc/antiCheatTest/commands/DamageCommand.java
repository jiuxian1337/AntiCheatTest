package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import cn.paradisemc.antiCheatTest.listeners.DamageListener;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27 08:53
 */
public class DamageCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b只有玩家可以使用此命令"));
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("anticheattest.damage")) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
            return true;
        }

        boolean defaultDisabled = AntiCheatTest.getInstance().getConfigManager().getConfig().getDamage().isDefaultDisabled();
        boolean currentStatus = DamageListener.damageMap.getOrDefault(player, defaultDisabled);
        boolean newStatus = !currentStatus;
        DamageListener.damageMap.put(player, newStatus);

        if (newStatus) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b受伤已禁用"));
        } else {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b受伤已启用"));
        }

        return true;
    }
}
