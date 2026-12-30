package cn.paradisemc.antiCheatTest.commands;

import cc.configurateneko.ConfigManager;
import cn.paradisemc.antiCheatTest.AntiCheatTest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27 08:11
 */
public class CommandReload implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        var msg = AntiCheatTest.messages();
        if (!sender.hasPermission("anticheattest.reload")) {
            AntiCheatTest.send(sender, msg.getNoPermission());
            return true;
        }

        ConfigManager.ReloadResult result = AntiCheatTest.getInstance().getConfigManager().reload();
        if (!result.success()) {
            AntiCheatTest.send(sender, msg.getReloadFailed(), "ms", result.elapsedMs(), "errors", String.join("; ", result.errors()));
            return true;
        }

        if (result.changes().isEmpty()) {
            AntiCheatTest.send(sender, msg.getReloadNoChanges(), "ms", result.elapsedMs());
        } else {
            AntiCheatTest.syncMessagesLocale();
            AntiCheatTest.send(sender, msg.getReloadSuccess(), "ms", result.elapsedMs(), "changes", String.join(", ", result.changes()));
        }
        return true;
    }
}
