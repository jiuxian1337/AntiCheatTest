package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27
 */
public class FlyCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        var msg = AntiCheatTest.messages();
        if (!(sender instanceof Player player)) {
            AntiCheatTest.send(sender, msg.getOnlyPlayer());
            return true;
        }
        if (!player.hasPermission("anticheattest.fly")) {
            AntiCheatTest.send(player, msg.getNoPermission());
            return true;
        }

        boolean next = !player.getAllowFlight();
        player.setAllowFlight(next);
        player.setFlying(next);
        AntiCheatTest.send(player, msg.getFlyToggle(), "status", next ? msg.getStatusOn() : msg.getStatusOff());
        return true;
    }
}
