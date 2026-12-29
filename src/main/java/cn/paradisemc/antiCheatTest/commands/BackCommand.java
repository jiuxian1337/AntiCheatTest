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
        if (!(sender instanceof Player player)) {
            AntiCheatTest.error(sender, "只有玩家可以使用此命令");
            return true;
        }

        if (!player.hasPermission("anticheattest.back")) {
            AntiCheatTest.error(player, "你没有权限这样做");
            return true;
        }

        Location deathLocation = DeathListener.deathLocations.get(player.getUniqueId());
        if (deathLocation == null) {
            AntiCheatTest.error(player, "你没有死亡位置记录");
            return true;
        }

        player.teleport(deathLocation);
        AntiCheatTest.send(player, "已返回到上次死亡位置");
        return true;
    }
}
