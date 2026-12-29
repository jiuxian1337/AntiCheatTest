package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27
 */
public class GmspCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            AntiCheatTest.error(sender, "只有玩家可以使用此命令");
            return true;
        }

        if (!player.hasPermission("anticheattest.gmsp")) {
            AntiCheatTest.error(player, "你没有权限这样做");
            return true;
        }

        player.setGameMode(GameMode.SPECTATOR);
        AntiCheatTest.send(player, "游戏模式已切换为 &b旁观模式");
        return true;
    }
}
