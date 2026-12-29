package cn.paradisemc.antiCheatTest.listeners;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27 08:55
 */
public class DamageListener implements Listener {

    public static Map<Player, Boolean> damageMap = new HashMap<>();

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        boolean defaultDisabled = AntiCheatTest.getInstance().getConfigManager().getConfig().getDamage().isDefaultDisabled();
        if (event.getEntity() instanceof Player player && damageMap.getOrDefault(player, defaultDisabled)) {
            event.setDamage(0);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        damageMap.remove(event.getPlayer());
    }
}
