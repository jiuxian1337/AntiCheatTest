package cn.paradisemc.antiCheatTest.listeners;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HungerListener implements Listener {

    public static final Map<UUID, Boolean> allowHungerLossMap = new HashMap<>();

    @EventHandler(ignoreCancelled = true)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        boolean defaultAllow = AntiCheatTest.getInstance().getConfigManager().getConfig().getHunger().isAllowLoss();
        if (!allowHungerLossMap.getOrDefault(player.getUniqueId(), defaultAllow)
                && event.getFoodLevel() < player.getFoodLevel()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        allowHungerLossMap.remove(event.getPlayer().getUniqueId());
    }
}
