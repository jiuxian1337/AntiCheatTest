package cn.paradisemc.antiCheatTest.config;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;
import java.time.Duration;
import java.util.Locale;

public class DurationSerializer implements TypeSerializer<Duration> {

    @Override
    public Duration deserialize(Type type, ConfigurationNode node) throws SerializationException {
        if (node.virtual() || node.raw() == null) {
            return null;
        }
        String raw = node.getString("").trim().toLowerCase(Locale.ROOT);
        if (raw.isEmpty()) {
            throw new SerializationException(node, Duration.class, "Duration cannot be empty");
        }
        try {
            if (raw.endsWith("ms")) {
                return Duration.ofMillis(Long.parseLong(raw.substring(0, raw.length() - 2).trim()));
            }
            if (raw.endsWith("t")) {
                return Duration.ofMillis(Long.parseLong(raw.substring(0, raw.length() - 1).trim()) * 50L);
            }
            if (raw.endsWith("s")) {
                return Duration.ofSeconds(Long.parseLong(raw.substring(0, raw.length() - 1).trim()));
            }
            if (raw.endsWith("m")) {
                return Duration.ofMinutes(Long.parseLong(raw.substring(0, raw.length() - 1).trim()));
            }
            if (raw.endsWith("h")) {
                return Duration.ofHours(Long.parseLong(raw.substring(0, raw.length() - 1).trim()));
            }
            if (raw.endsWith("d")) {
                return Duration.ofDays(Long.parseLong(raw.substring(0, raw.length() - 1).trim()));
            }
            return Duration.ofSeconds(Long.parseLong(raw));
        } catch (NumberFormatException e) {
            throw new SerializationException(node, Duration.class, "Invalid duration: " + raw, e);
        }
    }

    @Override
    public void serialize(Type type, @Nullable Duration obj, ConfigurationNode node) throws SerializationException {
        if (obj == null) {
            node.raw(null);
            return;
        }
        long millis = obj.toMillis();
        if (millis % 3_600_000L == 0 && millis >= 3_600_000L) {
            node.set((millis / 3_600_000L) + "h");
        } else if (millis % 60_000L == 0 && millis >= 60_000L) {
            node.set((millis / 60_000L) + "m");
        } else if (millis % 1000L == 0) {
            node.set((millis / 1000L) + "s");
        } else {
            node.set(millis + "ms");
        }
    }
}
