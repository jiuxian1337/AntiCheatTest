package cn.paradisemc.antiCheatTest.listeners;

import cn.paradisemc.antiCheatTest.AntiCheatTest;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.chat.ChatTypes;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.DiggingAction;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BedListener implements Listener {

    private static final Set<UUID> diggingBeds = new HashSet<>();
    private static final Set<UUID> protectedSuccess = new HashSet<>();
    private static final Map<UUID, Long> lastBreakHandled = new HashMap<>();
    private static PacketListenerCommon packetListener;

    public static void registerPacketListener(Plugin plugin) {
        packetListener = PacketEvents.getAPI().getEventManager().registerListener(
                new PacketListenerAbstract(PacketListenerPriority.MONITOR) {
                    @Override
                    public void onPacketReceive(PacketReceiveEvent event) {
                        if (event.getPacketType() != PacketType.Play.Client.PLAYER_DIGGING) {
                            return;
                        }
                        WrapperPlayClientPlayerDigging packet = new WrapperPlayClientPlayerDigging(event);
                        DiggingAction digType = packet.getAction();
                        if (digType != DiggingAction.START_DIGGING
                                && digType != DiggingAction.CANCELLED_DIGGING
                                && digType != DiggingAction.FINISHED_DIGGING) {
                            return;
                        }

                        Player player = event.getPlayer();
                        if (player == null) {
                            return;
                        }
                        Vector3i pos = packet.getBlockPosition();
                        boolean cancelled = event.isCancelled();

                        Bukkit.getScheduler().runTask(plugin, () -> {
                            if (!player.isOnline()) {
                                return;
                            }
                            World world = player.getWorld();
                            boolean isBed = world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)
                                    && isBed(world.getBlockAt(pos.getX(), pos.getY(), pos.getZ()).getType());
                            UUID uuid = player.getUniqueId();
                            long now = System.currentTimeMillis();

                            if (digType == DiggingAction.START_DIGGING) {
                                if (!isBed) {
                                    diggingBeds.remove(uuid);
                                    return;
                                }
                                if (cancelled) {
                                    sendActionBar(player, AntiCheatTest.messages().getBedBlocked());
                                    return;
                                }
                                if (now - lastBreakHandled.getOrDefault(uuid, 0L) >= 150L) {
                                    diggingBeds.add(uuid);
                                }
                            } else if (digType == DiggingAction.CANCELLED_DIGGING) {
                                if (diggingBeds.remove(uuid) && now - lastBreakHandled.getOrDefault(uuid, 0L) >= 150L) {
                                    sendActionBar(player, AntiCheatTest.messages().getBedAborted());
                                }
                            } else {
                                if (cancelled) {
                                    if (isBed || diggingBeds.contains(uuid)) {
                                        diggingBeds.remove(uuid);
                                        sendActionBar(player, AntiCheatTest.messages().getBedBlocked());
                                    }
                                    return;
                                }
                                if (!isBed && !diggingBeds.contains(uuid)) {
                                    return;
                                }
                                if (now - lastBreakHandled.getOrDefault(uuid, 0L) < 150L) {
                                    diggingBeds.remove(uuid);
                                    return;
                                }
                                long stopTime = now;
                                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                                    if (player.isOnline() && lastBreakHandled.getOrDefault(uuid, 0L) < stopTime - 50L) {
                                        diggingBeds.remove(uuid);
                                        sendActionBar(player, AntiCheatTest.messages().getBedNotBroken());
                                    }
                                }, 2L);
                            }
                        });
                    }
                }
        );
    }

    public static void unregisterPacketListener() {
        if (packetListener != null) {
            PacketEvents.getAPI().getEventManager().unregisterListener(packetListener);
            packetListener = null;
        }
    }

    public static boolean isBed(Material type) {
        String name = type.name();
        return name.equals("BED_BLOCK") || name.endsWith("_BED");
    }

    public static void onProtectedBedBreak(Player player) {
        UUID uuid = player.getUniqueId();
        protectedSuccess.add(uuid);
        diggingBeds.remove(uuid);
        lastBreakHandled.put(uuid, System.currentTimeMillis());
        sendActionBar(player, AntiCheatTest.messages().getBedSuccess());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!isBed(event.getBlock().getType())) {
            return;
        }
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        if (protectedSuccess.remove(uuid)) {
            return;
        }
        diggingBeds.remove(uuid);
        lastBreakHandled.put(uuid, System.currentTimeMillis());
        sendActionBar(player, event.isCancelled() ? AntiCheatTest.messages().getBedCancelled() : AntiCheatTest.messages().getBedSuccess());
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        if (diggingBeds.remove(event.getPlayer().getUniqueId())) {
            sendActionBar(event.getPlayer(), AntiCheatTest.messages().getBedAborted());
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        if (diggingBeds.remove(event.getEntity().getUniqueId())) {
            sendActionBar(event.getEntity(), AntiCheatTest.messages().getBedDied());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        diggingBeds.remove(uuid);
        protectedSuccess.remove(uuid);
        lastBreakHandled.remove(uuid);
    }

    private static void sendActionBar(Player player, String message) {
        PacketEvents.getAPI().getPlayerManager().getUser(player).sendMessage(
                Component.text(AntiCheatTest.color(message)),
                ChatTypes.GAME_INFO
        );
    }
}
