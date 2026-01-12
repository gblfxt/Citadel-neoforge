package com.github.alexthe666.citadel.server.message;

import com.github.alexthe666.citadel.Citadel;
import com.github.alexthe666.citadel.client.render.pathfinding.PathfindingDebugRenderer;
import com.github.alexthe666.citadel.server.entity.pathfinding.raycoms.MNode;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashSet;
import java.util.Set;

/**
 * Message to sync the reached positions over to the client for rendering.
 */
public record MessageSyncPathReached(Set<BlockPos> reached) implements CustomPacketPayload {

    public static final Type<MessageSyncPathReached> TYPE = new Type<>(Citadel.prefix("sync_path_reached"));

    public static final StreamCodec<FriendlyByteBuf, MessageSyncPathReached> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public MessageSyncPathReached decode(FriendlyByteBuf buf) {
            int size = buf.readInt();
            Set<BlockPos> reached = new HashSet<>();
            for (int i = 0; i < size; i++) {
                reached.add(buf.readBlockPos());
            }
            return new MessageSyncPathReached(reached);
        }

        @Override
        public void encode(FriendlyByteBuf buf, MessageSyncPathReached message) {
            buf.writeInt(message.reached().size());
            for (BlockPos node : message.reached()) {
                buf.writeBlockPos(node);
            }
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MessageSyncPathReached message, IPayloadContext context) {
        context.enqueueWork(() -> {
            for (MNode node : PathfindingDebugRenderer.lastDebugNodesPath) {
                if (message.reached().contains(node.pos)) {
                    node.setReachedByWorker(true);
                }
            }
        });
    }
}
