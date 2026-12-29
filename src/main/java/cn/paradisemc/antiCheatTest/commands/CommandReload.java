package cn.paradisemc.antiCheatTest.commands;

import cc.configurateneko.ConfigManager;
import cn.paradisemc.antiCheatTest.AntiCheatTest;
import cn.paradisemc.antiCheatTest.config.PluginConfig;
import org.bukkit.ChatColor;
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
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&b你没有权限这样做!"));
            return true;
        }

        ConfigManager.ReloadResult<PluginConfig> result = AntiCheatTest.getInstance().getConfigManager().reload();
        if (!result.success()) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    "&c配置重载失败 (" + result.elapsedMs() + "ms): " + String.join("; ", result.errors())));
            return true;
        }

        if (result.changes().isEmpty()) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    "&b配置已重载 (" + result.elapsedMs() + "ms)，无字段变更"));
        } else {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    "&b配置已重载 (" + result.elapsedMs() + "ms)，变更项: &f" + String.join(", ", result.changes())));
        }
        return true;
    }
}
