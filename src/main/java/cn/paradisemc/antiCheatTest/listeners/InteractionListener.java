package cn.paradisemc.antiCheatTest.listeners;

import cn.paradisemc.antiCheatTest.utils.ScaffoldArea;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27
 */
public class InteractionListener implements Listener {

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getClickedBlock() == null) {
            return;
        }

        ScaffoldArea area = new ScaffoldArea();

        if (!area.isInteractionAllowed(event.getClickedBlock().getLocation())) {
            event.setCancelled(true);
        }
    }
}