package cn.paradisemc.antiCheatTest.commands;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import cn.paradisemc.antiCheatTest.listeners.HungerListener;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HungerCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            AntiCheatTest.error(sender, "只有玩家可以使用此命令");
            return true;
        }
        if (!player.hasPermission("anticheattest.hunger")) {
            AntiCheatTest.error(player, "你没有权限这样做");
            return true;
        }

        boolean defaultAllow = AntiCheatTest.getInstance().getConfigManager().getConfig().getHunger().isAllowLoss();
        boolean next = !HungerListener.allowHungerLossMap.getOrDefault(player.getUniqueId(), defaultAllow);
        HungerListener.allowHungerLossMap.put(player.getUniqueId(), next);
        AntiCheatTest.send(player, "允许掉饱食度: " + (next ? "&a已开启" : "&c已关闭"));
        return true;
    }
}
