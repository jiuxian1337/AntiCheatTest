package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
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
        var msg = AntiCheatTest.messages();
        if (!(sender instanceof Player player)) {
            AntiCheatTest.send(sender, msg.getOnlyPlayer());
            return true;
        }
        if (!player.hasPermission("anticheattest.damage")) {
            AntiCheatTest.send(player, msg.getNoPermission());
            return true;
        }

        boolean defaultDisabled = AntiCheatTest.getInstance().getConfigManager().getConfig().getDamage().isDefaultDisabled();
        boolean next = !DamageListener.damageMap.getOrDefault(player, defaultDisabled);
        DamageListener.damageMap.put(player, next);
        AntiCheatTest.send(player, msg.getDamageToggle(), "status", next ? msg.getStatusOn() : msg.getStatusOff());
        return true;
    }
}
