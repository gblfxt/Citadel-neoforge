package com.github.alexthe666.citadel.server.message;

import com.github.alexthe666.citadel.Citadel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

@EventBusSubscriber(modid = Citadel.MODID, bus = EventBusSubscriber.Bus.MOD)
public class CitadelNetwork {

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(Citadel.MODID);

        // Client-bound packets
        registrar.playToClient(AnimationMessage.TYPE, AnimationMessage.STREAM_CODEC, AnimationMessage::handle);
        registrar.playToClient(SyncClientTickRateMessage.TYPE, SyncClientTickRateMessage.STREAM_CODEC, SyncClientTickRateMessage::handle);
        registrar.playToClient(DanceJukeboxMessage.TYPE, DanceJukeboxMessage.STREAM_CODEC, DanceJukeboxMessage::handle);
        registrar.playToClient(MessageSyncPath.TYPE, MessageSyncPath.STREAM_CODEC, MessageSyncPath::handle);
        registrar.playToClient(MessageSyncPathReached.TYPE, MessageSyncPathReached.STREAM_CODEC, MessageSyncPathReached::handle);

        // Bidirectional packets
        registrar.playBidirectional(PropertiesMessage.TYPE, PropertiesMessage.STREAM_CODEC,
                (message, context) -> {
                    if (context.flow().isClientbound()) {
                        PropertiesMessage.handleClient(message, context);
                    } else {
                        PropertiesMessage.handleServer(message, context);
                    }
                });
    }

    public static <MSG> void sendMSGToServer(MSG message) {
        if (message instanceof net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) {
            PacketDistributor.sendToServer(payload);
        }
    }

    public static <MSG> void sendMSGToAll(MSG message) {
        if (message instanceof net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) {
            for (ServerPlayer player : ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayers()) {
                sendNonLocal(message, player);
            }
        }
    }

    public static <MSG> void sendNonLocal(MSG msg, ServerPlayer player) {
        if (msg instanceof net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }
}
