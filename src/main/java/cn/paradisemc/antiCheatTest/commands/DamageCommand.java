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
        if (!(sender instanceof Player player)) {
            AntiCheatTest.error(sender, "只有玩家可以使用此命令");
            return true;
        }

        if (!player.hasPermission("anticheattest.damage")) {
            AntiCheatTest.error(player, "你没有权限这样做");
            return true;
        }

        boolean defaultDisabled = AntiCheatTest.getInstance().getConfigManager().getConfig().getDamage().isDefaultDisabled();
        boolean next = !DamageListener.damageMap.getOrDefault(player, defaultDisabled);
        DamageListener.damageMap.put(player, next);
        AntiCheatTest.send(player, "受伤免疫: " + (next ? "&a已开启" : "&c已关闭"));
        return true;
    }
}
