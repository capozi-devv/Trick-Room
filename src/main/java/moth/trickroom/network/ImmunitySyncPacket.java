package moth.trickroom.network;

import moth.trickroom.TrickRoomMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public record ImmunitySyncPacket(List<UUID> players) implements CustomPayload {
    private static final Identifier PACKET_ID = TrickRoomMod.id("immunity_sync");
    public static final Id<ImmunitySyncPacket> ID = new Id<>(PACKET_ID);
    public static final PacketCodec<RegistryByteBuf, ImmunitySyncPacket> CODEC = CustomPayload.codecOf(
            (payload, buf) -> {
                buf.writeInt(payload.players().size());
                for (UUID uuid : payload.players()) {
                    buf.writeUuid(uuid);
                }
            },
            buf -> {
                int size = buf.readInt();
                List<UUID> players = new ArrayList<>(size);
                for (int i = 0; i < size; i++) {
                    players.add(buf.readUuid());
                }
                return new ImmunitySyncPacket(players);
            }
    );

    public static ImmunitySyncPacket of(Collection<UUID> players) {
        return new ImmunitySyncPacket(new ArrayList<>(players));
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
