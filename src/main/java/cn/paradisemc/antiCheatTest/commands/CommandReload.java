package cn.paradisemc.antiCheatTest.commands;

import cc.configurateneko.ConfigManager;
import cn.paradisemc.antiCheatTest.AntiCheatTest;
import cn.paradisemc.antiCheatTest.config.PluginConfig;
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
        if (!sender.hasPermission("anticheattest.reload")) {
            AntiCheatTest.error(sender, "你没有权限这样做");
            return true;
        }

        ConfigManager.ReloadResult result = AntiCheatTest.getInstance().getConfigManager().reload();
        if (!result.success()) {
            AntiCheatTest.error(sender, "配置重载失败 &7(" + result.elapsedMs() + "ms)&c: &f" + String.join("; ", result.errors()));
            return true;
        }

        if (result.changes().isEmpty()) {
            AntiCheatTest.send(sender, "配置已重载 &7(" + result.elapsedMs() + "ms)&f，无字段变更");
        } else {
            AntiCheatTest.send(sender, "配置已重载 &7(" + result.elapsedMs() + "ms)&f，变更项: &b" + String.join(", ", result.changes()));
        }
        return true;
    }
}
