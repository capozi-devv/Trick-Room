package moth.trickroom.util;

import net.minecraft.util.math.Box;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public final class RoomPersistence {
    private RoomPersistence() {
    }

    public static String boxToString(Box box) {
        return box.minX + "," + box.minY + "," + box.minZ + "," + box.maxX + "," + box.maxY + "," + box.maxZ;
    }

    public static Box boxFromString(String raw) {
        String[] parts = raw.split(",");
        if (parts.length != 6) {
            return null;
        }
        try {
            return new Box(Double.parseDouble(parts[0]), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]),
                    Double.parseDouble(parts[3]), Double.parseDouble(parts[4]), Double.parseDouble(parts[5]));
        } catch (NumberFormatException invalid) {
            return null;
        }
    }

    public static String uuidsToString(Collection<UUID> uuids) {
        return uuids.stream().limit(800).map(UUID::toString).collect(Collectors.joining(","));
    }

    public static void uuidsFromString(Set<UUID> target, String raw) {
        if (raw.isEmpty()) {
            return;
        }
        for (String part : raw.split(",")) {
            try {
                target.add(UUID.fromString(part));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }
}
