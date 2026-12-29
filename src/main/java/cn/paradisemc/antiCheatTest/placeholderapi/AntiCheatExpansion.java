package cn.paradisemc.antiCheatTest.placeholderapi;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27
 */
public class AntiCheatExpansion extends PlaceholderExpansion implements Listener {

    private record BpsSample(double bps, long time) {}

    private static final class TimerState {
        long balance;
        long lastUpdateMs = System.currentTimeMillis();
        boolean hasTickEnd;
    }

    private static final Map<UUID, ConcurrentLinkedDeque<Long>> ppsIn = new ConcurrentHashMap<>();
    private static final Map<UUID, ConcurrentLinkedDeque<Long>> ppsOut = new ConcurrentHashMap<>();
    private static final Map<UUID, ConcurrentLinkedDeque<Long>> cpsLeft = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> lastLeftClick = new ConcurrentHashMap<>();
    private static final Map<UUID, ConcurrentLinkedDeque<Long>> cpsRight = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> lastRightClick = new ConcurrentHashMap<>();
    private static final Map<UUID, BpsSample> bpsMap = new ConcurrentHashMap<>();
    private static final Map<UUID, TimerState> timerMap = new ConcurrentHashMap<>();
    private static PacketListenerCommon packetListener;

    public void register(Plugin plugin) {
        register();
        Bukkit.getPluginManager().registerEvents(this, plugin);
        packetListener = PacketEvents.getAPI().getEventManager().registerListener(
                new PacketListenerAbstract(PacketListenerPriority.MONITOR) {
                    @Override
                    public void onPacketReceive(PacketReceiveEvent event) {
                        UUID uuid = event.getUser() != null ? event.getUser().getUUID() : null;
                        if (uuid == null) {
                            return;
                        }
                        recordTimestamp(ppsIn, uuid);

                        PacketTypeCommon packetType = event.getPacketType();
                        if (packetType == PacketType.Play.Client.CLIENT_TICK_END) {
                            updateTimerBalance(uuid, true);
                        } else if (WrapperPlayClientPlayerFlying.isFlying(packetType)
                                || packetType == PacketType.Play.Client.STEER_VEHICLE) {
                            updateTimerBalance(uuid, false);
                        }

                        if (packetType == PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT
                                || packetType == PacketType.Play.Client.USE_ITEM) {
                            recordClick(cpsRight, lastRightClick, uuid);
                        }
                    }

                    @Override
                    public void onPacketSend(PacketSendEvent event) {
                        UUID uuid = event.getUser() != null ? event.getUser().getUUID() : null;
                        if (uuid != null) {
                            recordTimestamp(ppsOut, uuid);
                        }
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

    @EventHandler
    public void onAnimation(PlayerAnimationEvent event) {
        if (event.getAnimationType() == PlayerAnimationType.ARM_SWING) {
            recordClick(cpsLeft, lastLeftClick, event.getPlayer().getUniqueId());
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null || from.getWorld() != to.getWorld()) {
            return;
        }
        double dist = Math.hypot(to.getX() - from.getX(), to.getZ() - from.getZ());
        bpsMap.put(event.getPlayer().getUniqueId(), new BpsSample(dist * 20.0, System.currentTimeMillis()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        ppsIn.remove(uuid);
        ppsOut.remove(uuid);
        cpsLeft.remove(uuid);
        lastLeftClick.remove(uuid);
        cpsRight.remove(uuid);
        lastRightClick.remove(uuid);
        bpsMap.remove(uuid);
        timerMap.remove(uuid);
    }

    @Override
    public @NotNull String getIdentifier() {
        return "anticheattest";
    }

    @Override
    public @NotNull String getAuthor() {
        return "jiuxian_baka";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public boolean canRegister() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer offlinePlayer, @NotNull String params) {
        if (params.equals("server_version")) {
            return Bukkit.getName() + " " + Bukkit.getBukkitVersion().split("-")[0];
        }

        if (offlinePlayer == null || !offlinePlayer.isOnline()) {
            return "";
        }

        Player player = offlinePlayer.getPlayer();
        if (player == null) {
            return "";
        }

        UUID uuid = player.getUniqueId();
        return switch (params) {
            case "isOnGround" -> String.valueOf(player.isOnGround());
            case "isBlocking" -> String.valueOf(player.isBlocking());
            case "isSneaking" -> String.valueOf(player.isSneaking());
            case "isSprinting" -> String.valueOf(player.isSprinting());
            case "cps_left" -> String.valueOf(countRecent(cpsLeft, uuid));
            case "cps_right" -> String.valueOf(countRecent(cpsRight, uuid));
            case "pps_in" -> String.valueOf(countRecent(ppsIn, uuid));
            case "pps_out" -> String.valueOf(countRecent(ppsOut, uuid));
            case "ping" -> String.valueOf(PacketEvents.getAPI().getPlayerManager().getPing(player));
            case "tb" -> String.valueOf(getTimerBalance(uuid));
            case "bps" -> {
                BpsSample sample = bpsMap.get(uuid);
                double bps = (sample != null && System.currentTimeMillis() - sample.time() <= 150L) ? sample.bps() : 0.0;
                yield String.format(Locale.US, "%.2f", bps);
            }
            default -> null;
        };
    }

    private static void recordClick(Map<UUID, ConcurrentLinkedDeque<Long>> cpsMap,
                                    Map<UUID, Long> lastMap, UUID uuid) {
        long now = System.currentTimeMillis();
        Long prev = lastMap.put(uuid, now);
        if (prev == null || now - prev >= 20L) {
            recordTimestamp(cpsMap, uuid);
        }
    }

    private static void recordTimestamp(Map<UUID, ConcurrentLinkedDeque<Long>> map, UUID uuid) {
        map.computeIfAbsent(uuid, k -> new ConcurrentLinkedDeque<>()).addLast(System.currentTimeMillis());
    }

    private static int countRecent(Map<UUID, ConcurrentLinkedDeque<Long>> map, UUID uuid) {
        ConcurrentLinkedDeque<Long> deque = map.get(uuid);
        if (deque == null) {
            return 0;
        }
        long cutoff = System.currentTimeMillis() - 1000L;
        while (true) {
            Long first = deque.peekFirst();
            if (first == null || first >= cutoff) {
                break;
            }
            deque.pollFirst();
        }
        return deque.size();
    }

    private static void updateTimerBalance(UUID uuid, boolean tickEnd) {
        TimerState state = timerMap.computeIfAbsent(uuid, k -> new TimerState());
        synchronized (state) {
            long now = System.currentTimeMillis();
            state.balance -= (now - state.lastUpdateMs);
            state.lastUpdateMs = now;
            if (tickEnd) {
                if (!state.hasTickEnd) {
                    state.hasTickEnd = true;
                    state.balance = 0L;
                } else {
                    state.balance += 50L;
                }
            } else if (!state.hasTickEnd) {
                state.balance += 50L;
            }
        }
    }

    private static long getTimerBalance(UUID uuid) {
        TimerState state = timerMap.get(uuid);
        if (state == null) {
            return 0L;
        }
        synchronized (state) {
            return state.balance - (System.currentTimeMillis() - state.lastUpdateMs);
        }
    }
}
