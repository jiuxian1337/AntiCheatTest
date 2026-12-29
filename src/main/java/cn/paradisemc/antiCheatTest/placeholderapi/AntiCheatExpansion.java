package cn.paradisemc.antiCheatTest.placeholderapi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * @Author：jiuxian_baka
 * @Date：2026/1/27
 */
public class AntiCheatExpansion extends PlaceholderExpansion {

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
        if (offlinePlayer == null || !offlinePlayer.isOnline()) {
            return "";
        }

        Player player = offlinePlayer.getPlayer();
        if (player == null) {
            return "";
        }

        if (params.equals("isOnGround")) {
            return String.valueOf(player.isOnGround());
        }

        if (params.equals("isBlocking")) {
            return String.valueOf(player.isBlocking());
        }

        if (params.equals("isSneaking")) {
            return String.valueOf(player.isSneaking());
        }

        if (params.equals("isSprinting")) {
            return String.valueOf(player.isSprinting());
        }

        return null;
    }
}