package cn.paradisemc.antiCheatTest.listeners;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27
 */
public class InteractionListener implements Listener {

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.LEFT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) {
            return;
        }

        Block clicked = event.getClickedBlock();
        Block fire = clicked.getType() == Material.FIRE ? clicked : clicked.getRelative(event.getBlockFace());
        if (fire.getType() == Material.FIRE && !AntiCheatTest.getInstance().getConfigManager().getConfig().getScaffold().isInRange(fire.getLocation())) {
            event.setCancelled(true);
        }
    }
}
