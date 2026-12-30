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
        var msg = AntiCheatTest.messages();
        if (!(sender instanceof Player player)) {
            AntiCheatTest.send(sender, msg.getOnlyPlayer());
            return true;
        }
        if (!player.hasPermission("anticheattest.hunger")) {
            AntiCheatTest.send(player, msg.getNoPermission());
            return true;
        }

        boolean defaultAllow = AntiCheatTest.getInstance().getConfigManager().getConfig().getHunger().isAllowLoss();
        boolean next = !HungerListener.allowHungerLossMap.getOrDefault(player.getUniqueId(), defaultAllow);
        HungerListener.allowHungerLossMap.put(player.getUniqueId(), next);
        AntiCheatTest.send(player, msg.getHungerToggle(), "status", next ? msg.getStatusOn() : msg.getStatusOff());
        return true;
    }
}
