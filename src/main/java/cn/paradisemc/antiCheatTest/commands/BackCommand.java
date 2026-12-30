package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import cn.paradisemc.antiCheatTest.listeners.DeathListener;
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
        var msg = AntiCheatTest.messages();
        if (!(sender instanceof Player player)) {
            AntiCheatTest.send(sender, msg.getOnlyPlayer());
            return true;
        }
        if (!player.hasPermission("anticheattest.back")) {
            AntiCheatTest.send(player, msg.getNoPermission());
            return true;
        }

        Location deathLocation = DeathListener.deathLocations.get(player.getUniqueId());
        if (deathLocation == null) {
            AntiCheatTest.send(player, msg.getBackNoLocation());
            return true;
        }

        player.teleport(deathLocation);
        AntiCheatTest.send(player, msg.getBackSuccess());
        return true;
    }
}
