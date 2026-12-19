package moth.trickroom.compat;

import moth.trickroom.entity.TrickRoomEntity;
import moth.trickroom.item.ModItems;
<<<<<<< Updated upstream
=======
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
>>>>>>> Stashed changes
import moth.trickroom.util.TrickRoomNbt;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import moth.trickroom.effect.ModStatusEffects;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public final class SpiritumCompat {
    public static final int CAPACITY = 256;

    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("spiritum");
    private static final Identifier GEM_ID = Identifier.of("spiritum", "spirit_gem");
    private static final String GEMS_KEY = "SpiritGems";
    private static final String ROOM_UUID_KEY = "TrickRoomUuid";
    private static final Map<UUID, Set<UUID>> GLOWING = new HashMap<>();

    public record Entry(UUID player, String name) {
    }

    private SpiritumCompat() {
    }

    public static boolean loaded() {
        return LOADED;
    }

    public static void register() {
        if (!LOADED) {
            return;
        }
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayerEntity player) {
                onPlayerDeath(player);
<<<<<<< Updated upstream
=======

                ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
                    ServerPlayerEntity joined = handler.player;
                    StatusEffectInstance glow = joined.getStatusEffect(StatusEffects.GLOWING);
                    if (glow != null && glow.isInfinite() && glow.isAmbient()) {
                        joined.removeStatusEffect(StatusEffects.GLOWING);
                    }
                });
>>>>>>> Stashed changes
            }
        });
    }

    public static boolean isGem(ItemStack stack) {
        return LOADED && Registries.ITEM.getId(stack.getItem()).equals(GEM_ID);
    }

    public static UUID boundPlayer(ItemStack gem) {
        String id = gem.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT)
                .copyNbt()
                .getString("SpiritumPlayer", "");
        try {
            return id.isEmpty() ? null : UUID.fromString(id);
        } catch (IllegalArgumentException invalid) {
            return null;
        }
    }

    private static String boundName(ItemStack gem) {
        return gem.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT)
                .copyNbt()
                .getString("SpiritumPlayerName", "")
                .replace(";", "_");
    }

    public static List<Entry> read(ItemStack stack) {
        List<Entry> entries = new ArrayList<>();
        NbtCompound nbt = TrickRoomNbt.get(stack);
        if (nbt == null) {
            return entries;
        }
        String raw = nbt.getString(GEMS_KEY, "");
        if (raw.isEmpty()) {
            return entries;
        }
        for (String part : raw.split(";")) {
            int comma = part.indexOf(',');
            if (comma < 0) {
                continue;
            }
            try {
                entries.add(new Entry(UUID.fromString(part.substring(0, comma)), part.substring(comma + 1)));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return entries;
    }

    private static void write(ItemStack stack, List<Entry> entries) {
        NbtCompound nbt = TrickRoomNbt.getOrCreate(stack);
        if (entries.isEmpty()) {
            nbt.remove(GEMS_KEY);
        } else {
            nbt.putString(GEMS_KEY, entries.stream()
                    .map(entry -> entry.player() + "," + entry.name())
                    .collect(Collectors.joining(";")));
        }
        TrickRoomNbt.set(stack, nbt);
    }

    public static boolean store(ItemStack holder, Entry entry) {
        List<Entry> entries = read(holder);
        if (entries.size() >= CAPACITY || entries.stream().anyMatch(existing -> existing.player().equals(entry.player()))) {
            return false;
        }
        entries.add(entry);
        write(holder, entries);
        return true;
    }

    public static boolean storeGem(ItemStack holder, ItemStack gem) {
        UUID owner = boundPlayer(gem);
        return owner != null && store(holder, new Entry(owner, boundName(gem)));
    }

    public static ItemStack takeLast(ItemStack holder) {
        List<Entry> entries = read(holder);
        if (entries.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Entry entry = entries.remove(entries.size() - 1);
        write(holder, entries);
        ItemStack gem = new ItemStack(Registries.ITEM.get(GEM_ID));
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, gem, nbt -> {
            nbt.putString("SpiritumPlayer", entry.player().toString());
            nbt.putString("SpiritumPlayerName", entry.name());
        });
        gem.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        return gem;
    }

    public static void onRoomOpened(TrickRoomEntity room, ItemStack stack) {
        if (!LOADED) {
            return;
        }
        room.spiritOwners.clear();
        for (Entry entry : read(stack)) {
            room.spiritOwners.add(entry.player());
        }
    }

    public static void syncRoom(MinecraftServer server, ItemStack holder) {
        TrickRoomEntity room = boundRoom(server, holder);
        if (room != null) {
            onRoomOpened(room, holder);
        }
    }

    private static UUID roomUuid(ItemStack stack) {
        NbtCompound nbt = TrickRoomNbt.get(stack);
        if (nbt == null || !TrickRoomNbt.containsUuid(nbt, ROOM_UUID_KEY)) {
            return null;
        }
        return TrickRoomNbt.getUuid(nbt, ROOM_UUID_KEY);
    }

    private static TrickRoomEntity boundRoom(MinecraftServer server, ItemStack stack) {
        UUID uuid = roomUuid(stack);
        if (uuid == null) {
            return null;
        }
        for (ServerWorld world : server.getWorlds()) {
            if (world.getEntity(uuid) instanceof TrickRoomEntity room && !room.isFadingOut()) {
                return room;
            }
        }
        return null;
    }

    private static void onPlayerDeath(ServerPlayerEntity player) {
        if (!(player.getEntityWorld() instanceof ServerWorld world)) {
            return;
        }
        List<TrickRoomEntity> rooms = world.getEntitiesByClass(
                TrickRoomEntity.class,
                player.getBoundingBox().expand(128),
                room -> room.isExalted() && !room.isFadingOut() && room.contains(player)
        );
        for (TrickRoomEntity room : rooms) {
            addDeath(room, player);
        }
    }

    public static void onCrunchDeath(TrickRoomEntity room, ServerPlayerEntity player) {
        if (LOADED && room.isExalted()) {
            addDeath(room, player);
        }
    }

    private static void addDeath(TrickRoomEntity room, ServerPlayerEntity player) {
        if (!(player.getEntityWorld() instanceof ServerWorld world)) {
            return;
        }
        Entry entry = new Entry(player.getUuid(), player.getName().getString().replace(";", "_"));
        if (room.spiritOwners.size() < CAPACITY) {
            room.spiritOwners.add(entry.player());
        }
        ItemStack holder = findHolder(world.getServer(), room);
        if (holder != null) {
            store(holder, entry);
        }
    }

    private static ItemStack findHolder(MinecraftServer server, TrickRoomEntity room) {
        for (ServerPlayerEntity candidate : server.getPlayerManager().getPlayerList()) {
            for (int slot = 0; slot < candidate.getInventory().size(); slot++) {
                ItemStack stack = candidate.getInventory().getStack(slot);
                if (stack.isOf(ModItems.EXALTED_TRICK_ROOM) && room.getUuid().equals(roomUuid(stack))) {
                    return stack;
                }
            }
        }
        return null;
    }

<<<<<<< Updated upstream
    public static void tick(TrickRoomEntity room, ServerWorld world) {
        if (!LOADED || room.age % 5 != 0) {
            return;
        }
        Set<UUID> applied = GLOWING.get(room.getUuid());
        if (room.spiritOwners.isEmpty() && applied == null) {
            return;
        }
        if (applied == null) {
            applied = new HashSet<>();
            GLOWING.put(room.getUuid(), applied);
        }
        boolean active = room.hasRoomBounds() && !room.isFadingOut();
        for (ServerPlayerEntity player : world.getPlayers()) {
            boolean target = active && player.isAlive() && !player.isSpectator()
                    && room.spiritOwners.contains(player.getUuid()) && room.contains(player);
            StatusEffectInstance glow = player.getStatusEffect(StatusEffects.GLOWING);
            boolean ours = glow != null && glow.isInfinite() && glow.isAmbient();
            if (target) {
                if (glow == null) {
                    ModStatusEffects.runWithoutRoomReversal(() ->
                            player.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, -1, 0, true, false, true)));
                    applied.add(player.getUuid());
                } else if (ours) {
                    applied.add(player.getUuid());
                }
<<<<<<< Updated upstream
            } else if (applied.remove(player.getUuid()) && ours) {
                player.removeStatusEffect(StatusEffects.GLOWING);
=======
            } else if (ours) {
                player.removeStatusEffect(StatusEffects.GLOWING);
                applied.remove(player.getUuid());
>>>>>>> Stashed changes
            }
        }
        if (applied.isEmpty() && room.spiritOwners.isEmpty()) {
            GLOWING.remove(room.getUuid());
        }
    }

    public static void onRoomRemoved(TrickRoomEntity room) {
        Set<UUID> applied = GLOWING.remove(room.getUuid());
        if (applied == null || !(room.getEntityWorld() instanceof ServerWorld world)) {
            return;
        }
        for (UUID uuid : applied) {
            ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(uuid);
            if (player == null) {
                continue;
            }
            StatusEffectInstance glow = player.getStatusEffect(StatusEffects.GLOWING);
            if (glow != null && glow.isInfinite() && glow.isAmbient()) {
                player.removeStatusEffect(StatusEffects.GLOWING);
            }
        }
    }

=======
>>>>>>> Stashed changes
    public static String saveOwners(Set<UUID> owners) {
        return owners.stream().map(UUID::toString).collect(Collectors.joining(","));
    }

    public static void loadOwners(Set<UUID> owners, String raw) {
        owners.clear();
        if (raw.isEmpty()) {
            return;
        }
        for (String part : raw.split(",")) {
            try {
                owners.add(UUID.fromString(part));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }
}
