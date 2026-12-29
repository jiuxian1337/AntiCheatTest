package cn.paradisemc.antiCheatTest.listeners;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.BlockPosition;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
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

    public static void registerPacketListener(Plugin plugin) {
        ProtocolLibrary.getProtocolManager().addPacketListener(
                new PacketAdapter(plugin, ListenerPriority.MONITOR, PacketType.Play.Client.BLOCK_DIG) {
                    @Override
                    public void onPacketReceiving(PacketEvent event) {
                        EnumWrappers.PlayerDigType digType = event.getPacket().getPlayerDigTypes().read(0);
                        if (digType != EnumWrappers.PlayerDigType.START_DESTROY_BLOCK
                                && digType != EnumWrappers.PlayerDigType.ABORT_DESTROY_BLOCK
                                && digType != EnumWrappers.PlayerDigType.STOP_DESTROY_BLOCK) {
                            return;
                        }

                        Player player = event.getPlayer();
                        BlockPosition pos = event.getPacket().getBlockPositionModifier().read(0);
                        boolean cancelled = event.isCancelled();

                        Bukkit.getScheduler().runTask(plugin, () -> {
                            if (!player.isOnline()) {
                                return;
                            }
                            World world = player.getWorld();
                            boolean isBed = world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)
                                    && world.getBlockAt(pos.getX(), pos.getY(), pos.getZ()).getType() == Material.BED_BLOCK;
                            UUID uuid = player.getUniqueId();
                            long now = System.currentTimeMillis();

                            if (digType == EnumWrappers.PlayerDigType.START_DESTROY_BLOCK) {
                                if (!isBed) {
                                    diggingBeds.remove(uuid);
                                    return;
                                }
                                if (cancelled) {
                                    sendActionBar(player, "&c挖床失败 (被拦截)");
                                    return;
                                }
                                if (now - lastBreakHandled.getOrDefault(uuid, 0L) >= 150L) {
                                    diggingBeds.add(uuid);
                                }
                            } else if (digType == EnumWrappers.PlayerDigType.ABORT_DESTROY_BLOCK) {
                                if (diggingBeds.remove(uuid) && now - lastBreakHandled.getOrDefault(uuid, 0L) >= 150L) {
                                    sendActionBar(player, "&c挖床已取消");
                                }
                            } else {
                                if (cancelled) {
                                    if (isBed || diggingBeds.contains(uuid)) {
                                        diggingBeds.remove(uuid);
                                        sendActionBar(player, "&c挖床失败 (被拦截)");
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
                                        sendActionBar(player, "&c挖床失败 (未挖掉)");
                                    }
                                }, 2L);
                            }
                        });
                    }
                }
        );
    }

    public static void onProtectedBedBreak(Player player) {
        UUID uuid = player.getUniqueId();
        protectedSuccess.add(uuid);
        diggingBeds.remove(uuid);
        lastBreakHandled.put(uuid, System.currentTimeMillis());
        sendActionBar(player, "&a挖床成功!");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.getBlock().getType() != Material.BED_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        if (protectedSuccess.remove(uuid)) {
            return;
        }
        diggingBeds.remove(uuid);
        lastBreakHandled.put(uuid, System.currentTimeMillis());
        sendActionBar(player, event.isCancelled() ? "&c挖床失败 (被取消)" : "&a挖床成功!");
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        if (diggingBeds.remove(event.getPlayer().getUniqueId())) {
            sendActionBar(event.getPlayer(), "&c挖床已取消");
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        if (diggingBeds.remove(event.getEntity().getUniqueId())) {
            sendActionBar(event.getEntity(), "&c挖床失败 (已死亡)");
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
        PacketContainer packet = ProtocolLibrary.getProtocolManager().createPacket(PacketType.Play.Server.CHAT);
        packet.getChatComponents().write(0,
                WrappedChatComponent.fromLegacyText(ChatColor.translateAlternateColorCodes('&', message)));
        packet.getBytes().write(0, (byte) 2);
        ProtocolLibrary.getProtocolManager().sendServerPacket(player, packet);
    }
}
