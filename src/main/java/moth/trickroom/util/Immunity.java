package moth.trickroom.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.arguments.StringArgumentType;
import moth.trickroom.TrickRoomMod;
import moth.trickroom.network.ImmunitySyncPacket;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class Immunity {
    private static final Map<UUID, String> ENTRIES = new ConcurrentHashMap<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Immunity() {
    }

    public static boolean isImmune(Entity entity) {
        return entity instanceof PlayerEntity player && ENTRIES.containsKey(player.getUuid());
    }

    public static void replaceFromServer(Collection<UUID> players) {
        ENTRIES.clear();
        for (UUID uuid : players) {
            ENTRIES.put(uuid, "");
        }
    }

    public static void clearOnClient() {
        ENTRIES.clear();
    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> load());
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (ServerPlayNetworking.canSend(handler.player, ImmunitySyncPacket.ID)) {
                ServerPlayNetworking.send(handler.player, ImmunitySyncPacket.of(ENTRIES.keySet()));
            }
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("trickroom")
                        .requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                        .then(CommandManager.literal("immune")
                                .then(CommandManager.literal("add")
                                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                                .executes(context -> add(context.getSource(), EntityArgumentType.getPlayer(context, "player")))))
                                .then(CommandManager.literal("remove")
                                        .then(CommandManager.argument("name", StringArgumentType.word())
                                                .suggests((context, builder) -> CommandSource.suggestMatching(ENTRIES.values(), builder))
                                                .executes(context -> remove(context.getSource(), StringArgumentType.getString(context, "name")))))
                                .then(CommandManager.literal("list")
                                        .executes(context -> list(context.getSource()))))));
    }

    private static int add(ServerCommandSource source, ServerPlayerEntity player) {
        String name = player.getName().getString();
        if (ENTRIES.put(player.getUuid(), name) != null) {
            source.sendFeedback(() -> Text.literal(name + " is already immune. What are you doing??"), true);
            return 0;
        }
        changed(source.getServer());
        source.sendFeedback(() -> Text.literal(name + " is now ignored by trickroom (i tested and it SHOULD WORK)"), true);
        return 1;
    }

    private static int remove(ServerCommandSource source, String name) {
        UUID found = null;
        for (Map.Entry<UUID, String> entry : ENTRIES.entrySet()) {
            if (entry.getValue().equalsIgnoreCase(name)) {
                found = entry.getKey();
                break;
            }
        }
        if (found == null) {
            source.sendFeedback(() -> Text.literal(name + " is not immune Wtf are you doing"), false);
            return 0;
        }
        ENTRIES.remove(found);
        changed(source.getServer());
        source.sendFeedback(() -> Text.literal(name + " is affected again"), true);
        return 1;
    }

    private static int list(ServerCommandSource source) {
        if (ENTRIES.isEmpty()) {
            source.sendFeedback(() -> Text.literal("Nobody is on the list (ADD SOMEONE IDIOT(meant kindly) (i love adding bullshit like this to my code))"), false);
            return 0;
        }
        String names = String.join(", ", ENTRIES.values());
        source.sendFeedback(() -> Text.literal("Immune to Trick room (" + ENTRIES.size() + "): " + names), false);
        return ENTRIES.size();
    }

    private static void changed(MinecraftServer server) {
        save();
        ImmunitySyncPacket packet = ImmunitySyncPacket.of(ENTRIES.keySet());
        for (ServerPlayerEntity online : server.getPlayerManager().getPlayerList()) {
            if (ServerPlayNetworking.canSend(online, ImmunitySyncPacket.ID)) {
                ServerPlayNetworking.send(online, packet);
            }
        }
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("trickroom_immune.json");
    }

    private static void load() {
        ENTRIES.clear();
        Path file = file();
        if (!Files.exists(file)) {
            return;
        }
        try {
            JsonObject object = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                ENTRIES.put(UUID.fromString(entry.getKey()), entry.getValue().getAsString());
            }
        } catch (IOException | RuntimeException e) {
            TrickRoomMod.LOGGER.warn("Could not read {}", file, e);
        }
    }

    private static void save() {
        JsonObject object = new JsonObject();
        for (Map.Entry<UUID, String> entry : ENTRIES.entrySet()) {
            object.addProperty(entry.getKey().toString(), entry.getValue());
        }
        try {
            Files.writeString(file(), GSON.toJson(object));
        } catch (IOException e) {
            TrickRoomMod.LOGGER.warn("Could not write {}", file(), e);
        }
    }
}
