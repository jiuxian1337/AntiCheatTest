package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.listeners.DamageListener;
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
        if (sender instanceof Player player) {
            if (DamageListener.damageMap.getOrDefault(player, false)) {
                sender.sendMessage("§b受伤已启用");
                DamageListener.damageMap.put(player, false);
            } else {
                sender.sendMessage("§b受伤已禁用");
                DamageListener.damageMap.put(player, true);
            }
        } else {
            sender.sendMessage("§c该命令只能玩家使用");
        }
        return true;
    }
}
