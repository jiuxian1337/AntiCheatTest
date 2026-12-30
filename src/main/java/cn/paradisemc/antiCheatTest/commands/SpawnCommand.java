package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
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
        var msg = AntiCheatTest.messages();
        if (!(sender instanceof Player player)) {
            AntiCheatTest.send(sender, msg.getOnlyPlayer());
            return true;
        }
        if (!player.hasPermission("anticheattest.spawn")) {
            AntiCheatTest.send(player, msg.getNoPermission());
            return true;
        }

        Location spawnLocation = AntiCheatTest.getInstance().getConfigManager().getConfig().getSpawn().toLocation();
        if (spawnLocation == null) {
            AntiCheatTest.send(sender, msg.getSpawnWorldMissing());
            return true;
        }

        player.teleport(spawnLocation);
        AntiCheatTest.send(player, msg.getSpawnSuccess());
        return true;
    }
}
