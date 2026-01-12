package com.github.alexthe666.citadel.server.message;

import com.github.alexthe666.citadel.Citadel;
import com.github.alexthe666.citadel.server.entity.CitadelEntityData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PropertiesMessage(String propertyID, CompoundTag compound, int entityID) implements CustomPacketPayload {

    public static final Type<PropertiesMessage> TYPE = new Type<>(Citadel.prefix("properties"));

    public static final StreamCodec<FriendlyByteBuf, PropertiesMessage> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public PropertiesMessage decode(FriendlyByteBuf buf) {
            return new PropertiesMessage(
                    PacketBufferUtils.readUTF8String(buf),
                    PacketBufferUtils.readTag(buf),
                    buf.readInt()
            );
        }

        @Override
        public void encode(FriendlyByteBuf buf, PropertiesMessage message) {
            PacketBufferUtils.writeUTF8String(buf, message.propertyID());
            PacketBufferUtils.writeTag(buf, message.compound());
            buf.writeInt(message.entityID());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleClient(PropertiesMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Citadel.PROXY.handlePropertiesPacket(message.propertyID(), message.compound(), message.entityID());
        });
    }

    public static void handleServer(PropertiesMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() != null) {
                Entity e = context.player().level().getEntity(message.entityID());
                if (e instanceof LivingEntity && (message.propertyID().equals("CitadelPatreonConfig") || message.propertyID().equals("CitadelTagUpdate"))) {
                    CitadelEntityData.setCitadelTag((LivingEntity) e, message.compound());
                }
            }
        });
    }
}
