package cn.paradisemc.antiCheatTest.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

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
        if (event.getEntity() instanceof Player player) {
            if (damageMap.getOrDefault(player, false)) {
                event.setDamage(0);
            }
        }
    }
}
