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
        if (!(sender instanceof Player player)) {
            AntiCheatTest.error(sender, "只有玩家可以使用此命令");
            return true;
        }

        if (!player.hasPermission("anticheattest.spawn")) {
            AntiCheatTest.error(player, "你没有权限这样做");
            return true;
        }

        Location spawnLocation = AntiCheatTest.getInstance().getConfigManager().getConfig().getSpawn().toLocation();
        if (spawnLocation == null) {
            AntiCheatTest.error(sender, "配置中的 spawn 世界不存在");
            return true;
        }

        player.teleport(spawnLocation);
        AntiCheatTest.send(player, "传送完成");
        return true;
    }
}
