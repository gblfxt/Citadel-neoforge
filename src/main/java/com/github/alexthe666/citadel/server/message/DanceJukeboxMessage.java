package com.github.alexthe666.citadel.server.message;

import com.github.alexthe666.citadel.Citadel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record DanceJukeboxMessage(int entityID, boolean dance, BlockPos jukeBox) implements CustomPacketPayload {

    public static final Type<DanceJukeboxMessage> TYPE = new Type<>(Citadel.prefix("dance_jukebox"));

    public static final StreamCodec<FriendlyByteBuf, DanceJukeboxMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, DanceJukeboxMessage::entityID,
            ByteBufCodecs.BOOL, DanceJukeboxMessage::dance,
            BlockPos.STREAM_CODEC, DanceJukeboxMessage::jukeBox,
            DanceJukeboxMessage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(DanceJukeboxMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player == null) {
                player = Citadel.PROXY.getClientSidePlayer();
            }
            if (player != null) {
                Citadel.PROXY.handleJukeboxPacket(player.level(), message.entityID(), message.jukeBox(), message.dance());
            }
        });
    }
}
