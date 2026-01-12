package com.github.alexthe666.citadel.server.message;

import com.github.alexthe666.citadel.Citadel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AnimationMessage(int entityID, int index) implements CustomPacketPayload {

    public static final Type<AnimationMessage> TYPE = new Type<>(Citadel.prefix("animation"));

    public static final StreamCodec<FriendlyByteBuf, AnimationMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, AnimationMessage::entityID,
            ByteBufCodecs.INT, AnimationMessage::index,
            AnimationMessage::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AnimationMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Citadel.PROXY.handleAnimationPacket(message.entityID(), message.index());
        });
    }
}
