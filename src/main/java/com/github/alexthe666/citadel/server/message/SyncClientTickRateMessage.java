package com.github.alexthe666.citadel.server.message;

import com.github.alexthe666.citadel.Citadel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncClientTickRateMessage(CompoundTag compound) implements CustomPacketPayload {

    public static final Type<SyncClientTickRateMessage> TYPE = new Type<>(Citadel.prefix("sync_tick_rate"));

    public static final StreamCodec<FriendlyByteBuf, SyncClientTickRateMessage> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public SyncClientTickRateMessage decode(FriendlyByteBuf buf) {
            return new SyncClientTickRateMessage(PacketBufferUtils.readTag(buf));
        }

        @Override
        public void encode(FriendlyByteBuf buf, SyncClientTickRateMessage message) {
            PacketBufferUtils.writeTag(buf, message.compound());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncClientTickRateMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Citadel.PROXY.handleClientTickRatePacket(message.compound());
        });
    }
}
