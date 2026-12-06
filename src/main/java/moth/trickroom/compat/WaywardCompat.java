package moth.trickroom.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public final class WaywardCompat {
    private static final String MOD = "waywardalchemist";

    private static final Map<String, String> OPPOSITES = Map.ofEntries(
            Map.entry("minecraft:fire_resistance", MOD + ":flammability"),
            Map.entry(MOD + ":flammability", "minecraft:fire_resistance"),
            Map.entry("minecraft:luck", "minecraft:unluck"),
            Map.entry("minecraft:unluck", "minecraft:luck"),
            Map.entry(MOD + ":overshield", MOD + ":overdose"),
            Map.entry(MOD + ":overdose", MOD + ":overshield"),
            Map.entry(MOD + ":bloom", MOD + ":blight"),
            Map.entry(MOD + ":blight", MOD + ":bloom"),
            Map.entry(MOD + ":graceful", MOD + ":crashland"),
            Map.entry(MOD + ":crashland", MOD + ":graceful"),
            Map.entry("minecraft:darkness", "minecraft:night_vision"),
            Map.entry(MOD + ":vulnerability", "minecraft:resistance")
    );

    private WaywardCompat() {
    }

    @Nullable
    public static RegistryEntry<StatusEffect> opposite(RegistryEntry<StatusEffect> type) {
        if (!FabricLoader.getInstance().isModLoaded(MOD)) {
            return null;
        }
        Identifier id = Registries.STATUS_EFFECT.getId(type.value());
        String opposite = id == null ? null : OPPOSITES.get(id.toString());
        return opposite == null ? null : Registries.STATUS_EFFECT.getEntry(Identifier.of(opposite)).orElse(null);
    }
}
