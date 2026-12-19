package moth.trickroom.effect;

import moth.trickroom.TrickRoomMod;
import moth.trickroom.compat.WaywardCompat;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.List;

public final class ModStatusEffects {
    private static final ThreadLocal<Boolean> ROOM_REVERSAL_DISABLED = ThreadLocal.withInitial(() -> false);

    public static final RegistryEntry<StatusEffect> IMMOBILIZED = register("immobilized", new ImmobilizedEffect());
    public static final RegistryEntry<StatusEffect> RUINOUS = register("ruinous", new RuinousEffect());
    public static final RegistryEntry<StatusEffect> VULNERABILITY = register("vulnerability", new VulnerabilityEffect());

    public static final List<RegistryEntry<StatusEffect>> NEGATIVE_EFFECTS = List.of(
            StatusEffects.SLOWNESS,
            StatusEffects.MINING_FATIGUE,
            StatusEffects.WEAKNESS,
            RUINOUS,
            StatusEffects.HUNGER,
            StatusEffects.BLINDNESS,
            StatusEffects.POISON,
            StatusEffects.WITHER,
            VULNERABILITY,
            StatusEffects.GLOWING,
            StatusEffects.NAUSEA
    );

    public static final List<RegistryEntry<StatusEffect>> POSITIVE_EFFECTS = List.of(
            StatusEffects.SPEED,
            StatusEffects.HASTE,
            StatusEffects.STRENGTH,
            StatusEffects.ABSORPTION,
            StatusEffects.JUMP_BOOST,
            StatusEffects.NIGHT_VISION,
            StatusEffects.REGENERATION,
            StatusEffects.SATURATION,
            StatusEffects.RESISTANCE,
            StatusEffects.INVISIBILITY,
            StatusEffects.FIRE_RESISTANCE
    );

    private ModStatusEffects() {
    }

    public static void register() {
    }

    public static boolean isRoomReversalDisabled() {
        return ROOM_REVERSAL_DISABLED.get();
    }

    public static void runWithoutRoomReversal(Runnable action) {
        boolean wasDisabled = ROOM_REVERSAL_DISABLED.get();
        ROOM_REVERSAL_DISABLED.set(true);
        try {
            action.run();
        } finally {
            ROOM_REVERSAL_DISABLED.set(wasDisabled);
        }
    }

    public static StatusEffectInstance reverse(StatusEffectInstance effect) {
        RegistryEntry<StatusEffect> type = effect.getEffectType();
        RegistryEntry<StatusEffect> wayward = WaywardCompat.opposite(type);
        if (wayward != null) {
            return copyWithType(effect, wayward);
        }
        if (type.value().getCategory() == StatusEffectCategory.NEUTRAL && !type.equals(StatusEffects.GLOWING)) {
            return effect;
        }

        for (int i = 0; i < POSITIVE_EFFECTS.size(); i++) {
            if (type.equals(POSITIVE_EFFECTS.get(i))) {
                return copyWithType(effect, NEGATIVE_EFFECTS.get(i));
            }
            if (type.equals(NEGATIVE_EFFECTS.get(i))) {
                return copyWithType(effect, POSITIVE_EFFECTS.get(i));
            }
        }

        return effect;
    }
    
    private static final List<RegistryEntry<StatusEffect>> SINGLE_LEVEL_EFFECTS = List.of(
            StatusEffects.NIGHT_VISION, StatusEffects.BLINDNESS,
            StatusEffects.INVISIBILITY, StatusEffects.GLOWING,
            StatusEffects.FIRE_RESISTANCE, StatusEffects.NAUSEA,
            StatusEffects.SLOW_FALLING, StatusEffects.DARKNESS
    );

    public static StatusEffectInstance shift(StatusEffectInstance effect) {
        RegistryEntry<StatusEffect> type = effect.getEffectType();
        RegistryEntry<StatusEffect> opposite = exaltedOpposite(type);
        if (opposite == null) {
            return effect;
        }
        int amplifier = effect.getAmplifier(); // 0 is level I
        if (SINGLE_LEVEL_EFFECTS.contains(type) || amplifier >= 2) {
            return copyWithType(effect, opposite);
        }
        if (amplifier == 0) {
            return copy(effect, type, 1);
        }
        return copy(effect, opposite, 0);
    }

    private static RegistryEntry<StatusEffect> exaltedOpposite(RegistryEntry<StatusEffect> type) {
        RegistryEntry<StatusEffect> wayward = WaywardCompat.opposite(type);
        if (wayward != null) {
            return wayward;
        }
        // This pair only exists in exalted rooms.
        if (type.equals(StatusEffects.SLOW_FALLING)) {
            return StatusEffects.LEVITATION;
        }
        if (type.equals(StatusEffects.LEVITATION)) {
            return StatusEffects.SLOW_FALLING;
        }
        int positive = POSITIVE_EFFECTS.indexOf(type);
        if (positive >= 0) {
            return NEGATIVE_EFFECTS.get(positive);
        }
        int negative = NEGATIVE_EFFECTS.indexOf(type);
        return negative >= 0 ? POSITIVE_EFFECTS.get(negative) : null;
    }


    private static final List<RegistryEntry<StatusEffect>> SINGLE_LEVEL_EFFECTS = List.of(
            StatusEffects.NIGHT_VISION, StatusEffects.BLINDNESS,
            StatusEffects.INVISIBILITY, StatusEffects.GLOWING,
            StatusEffects.FIRE_RESISTANCE, StatusEffects.NAUSEA,
            StatusEffects.SLOW_FALLING
    );


    public static StatusEffectInstance shift(StatusEffectInstance effect) {
        RegistryEntry<StatusEffect> type = effect.getEffectType();
        RegistryEntry<StatusEffect> opposite = exaltedOpposite(type);
        if (opposite == null) {
            return effect;
        }
        int amplifier = effect.getAmplifier(); // 0 is level I
        if (SINGLE_LEVEL_EFFECTS.contains(type) || amplifier >= 2) {
            return copyWithType(effect, opposite);
        }
        if (amplifier == 0) {
            return copy(effect, type, 1);
        }
        return copy(effect, opposite, 0);
    }

    private static RegistryEntry<StatusEffect> exaltedOpposite(RegistryEntry<StatusEffect> type) {

        if (type.equals(StatusEffects.SLOW_FALLING)) {
            return StatusEffects.LEVITATION;
        }
        if (type.equals(StatusEffects.LEVITATION)) {
            return StatusEffects.SLOW_FALLING;
        }
        int positive = POSITIVE_EFFECTS.indexOf(type);
        if (positive >= 0) {
            return NEGATIVE_EFFECTS.get(positive);
        }
        int negative = NEGATIVE_EFFECTS.indexOf(type);
        return negative >= 0 ? POSITIVE_EFFECTS.get(negative) : null;
    }

    private static final List<RegistryEntry<StatusEffect>> SINGLE_LEVEL_EFFECTS = List.of(
            StatusEffects.NIGHT_VISION, StatusEffects.BLINDNESS,
            StatusEffects.INVISIBILITY, StatusEffects.GLOWING,
            StatusEffects.FIRE_RESISTANCE, StatusEffects.NAUSEA,
            StatusEffects.SLOW_FALLING, StatusEffects.DARKNESS
    );

    public static StatusEffectInstance shift(StatusEffectInstance effect) {
        RegistryEntry<StatusEffect> type = effect.getEffectType();
        RegistryEntry<StatusEffect> opposite = exaltedOpposite(type);
        if (opposite == null) {
            return effect;
        }
        int amplifier = effect.getAmplifier(); // 0 is level I
        if (SINGLE_LEVEL_EFFECTS.contains(type) || amplifier >= 2) {
            return copyWithType(effect, opposite);
        }
        if (amplifier == 0) {
            return copy(effect, type, 1);
        }
        return copy(effect, opposite, 0);
    }

    private static RegistryEntry<StatusEffect> exaltedOpposite(RegistryEntry<StatusEffect> type) {
        RegistryEntry<StatusEffect> wayward = WaywardCompat.opposite(type);
        if (wayward != null) {
            return wayward;
        }
        // This pair only exists in exalted rooms.
        if (type.equals(StatusEffects.SLOW_FALLING)) {
            return StatusEffects.LEVITATION;
        }
        if (type.equals(StatusEffects.LEVITATION)) {
            return StatusEffects.SLOW_FALLING;
        }
        int positive = POSITIVE_EFFECTS.indexOf(type);
        if (positive >= 0) {
            return NEGATIVE_EFFECTS.get(positive);
        }
        int negative = NEGATIVE_EFFECTS.indexOf(type);
        return negative >= 0 ? POSITIVE_EFFECTS.get(negative) : null;
    }

    private static final List<RegistryEntry<StatusEffect>> SINGLE_LEVEL_EFFECTS = List.of(
            StatusEffects.NIGHT_VISION, StatusEffects.BLINDNESS,
            StatusEffects.INVISIBILITY, StatusEffects.GLOWING,
            StatusEffects.FIRE_RESISTANCE, StatusEffects.NAUSEA,
            StatusEffects.SLOW_FALLING, StatusEffects.DARKNESS
    );

    public static StatusEffectInstance shift(StatusEffectInstance effect) {
        RegistryEntry<StatusEffect> type = effect.getEffectType();
        RegistryEntry<StatusEffect> opposite = exaltedOpposite(type);
        if (opposite == null) {
            return effect;
        }
        int amplifier = effect.getAmplifier(); // 0 is level I
        if (SINGLE_LEVEL_EFFECTS.contains(type) || amplifier >= 2) {
            return copyWithType(effect, opposite);
        }
        if (amplifier == 0) {
            return copy(effect, type, 1);
        }
        return copy(effect, opposite, 0);
    }

    private static RegistryEntry<StatusEffect> exaltedOpposite(RegistryEntry<StatusEffect> type) {
        RegistryEntry<StatusEffect> wayward = WaywardCompat.opposite(type);
        if (wayward != null) {
            return wayward;
        }
        // This pair only exists in exalted rooms.
        if (type.equals(StatusEffects.SLOW_FALLING)) {
            return StatusEffects.LEVITATION;
        }
        if (type.equals(StatusEffects.LEVITATION)) {
            return StatusEffects.SLOW_FALLING;
        }
        int positive = POSITIVE_EFFECTS.indexOf(type);
        if (positive >= 0) {
            return NEGATIVE_EFFECTS.get(positive);
        }
        int negative = NEGATIVE_EFFECTS.indexOf(type);
        return negative >= 0 ? POSITIVE_EFFECTS.get(negative) : null;
    }

    private static final List<RegistryEntry<StatusEffect>> SINGLE_LEVEL_EFFECTS = List.of(
            StatusEffects.NIGHT_VISION, StatusEffects.BLINDNESS,
            StatusEffects.INVISIBILITY, StatusEffects.GLOWING,
            StatusEffects.FIRE_RESISTANCE, StatusEffects.NAUSEA,
            StatusEffects.SLOW_FALLING, StatusEffects.DARKNESS
    );

    public static StatusEffectInstance shift(StatusEffectInstance effect) {
        RegistryEntry<StatusEffect> type = effect.getEffectType();
        RegistryEntry<StatusEffect> opposite = exaltedOpposite(type);
        if (opposite == null) {
            return effect;
        }
        int amplifier = effect.getAmplifier(); // 0 is level I
        if (SINGLE_LEVEL_EFFECTS.contains(type) || amplifier >= 2) {
            return copyWithType(effect, opposite);
        }
        if (amplifier == 0) {
            return copy(effect, type, 1);
        }
        return copy(effect, opposite, 0);
    }

    private static RegistryEntry<StatusEffect> exaltedOpposite(RegistryEntry<StatusEffect> type) {
        RegistryEntry<StatusEffect> wayward = WaywardCompat.opposite(type);
        if (wayward != null) {
            return wayward;
        }
        // This pair only exists in exalted rooms.
        if (type.equals(StatusEffects.SLOW_FALLING)) {
            return StatusEffects.LEVITATION;
        }
        if (type.equals(StatusEffects.LEVITATION)) {
            return StatusEffects.SLOW_FALLING;
        }
        int positive = POSITIVE_EFFECTS.indexOf(type);
        if (positive >= 0) {
            return NEGATIVE_EFFECTS.get(positive);
        }
        int negative = NEGATIVE_EFFECTS.indexOf(type);
        return negative >= 0 ? POSITIVE_EFFECTS.get(negative) : null;
    }

    private static StatusEffectInstance copyWithType(StatusEffectInstance effect, RegistryEntry<StatusEffect> newType) {
        return copy(effect, newType, effect.getAmplifier());
    }

    private static StatusEffectInstance copy(StatusEffectInstance effect, RegistryEntry<StatusEffect> newType, int amplifier) {
        return new StatusEffectInstance(
                newType,
                effect.getDuration(),
                amplifier,
                effect.isAmbient(),
                effect.shouldShowParticles(),
                effect.shouldShowIcon()
        );
    }

    private static RegistryEntry<StatusEffect> register(String path, StatusEffect statusEffect) {
        StatusEffect registered = Registry.register(Registries.STATUS_EFFECT, TrickRoomMod.id(path), statusEffect);
        return Registries.STATUS_EFFECT.getEntry(registered);
    }
}
