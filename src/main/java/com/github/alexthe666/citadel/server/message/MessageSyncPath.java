package com.github.alexthe666.citadel.server.message;

import com.github.alexthe666.citadel.Citadel;
import com.github.alexthe666.citadel.client.render.pathfinding.PathfindingDebugRenderer;
import com.github.alexthe666.citadel.server.entity.pathfinding.raycoms.MNode;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashSet;
import java.util.Set;

/**
 * Message to sync some path over to the client.
 */
public record MessageSyncPath(
        Set<MNode> lastDebugNodesVisited,
        Set<MNode> lastDebugNodesNotVisited,
        Set<MNode> lastDebugNodesPath
) implements CustomPacketPayload {

    public static final Type<MessageSyncPath> TYPE = new Type<>(Citadel.prefix("sync_path"));

    public static final StreamCodec<FriendlyByteBuf, MessageSyncPath> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public MessageSyncPath decode(FriendlyByteBuf buf) {
            int size = buf.readInt();
            Set<MNode> visited = new HashSet<>();
            for (int i = 0; i < size; i++) {
                visited.add(new MNode(buf));
            }

            size = buf.readInt();
            Set<MNode> notVisited = new HashSet<>();
            for (int i = 0; i < size; i++) {
                notVisited.add(new MNode(buf));
            }

            size = buf.readInt();
            Set<MNode> path = new HashSet<>();
            for (int i = 0; i < size; i++) {
                path.add(new MNode(buf));
            }

            return new MessageSyncPath(visited, notVisited, path);
        }

        @Override
        public void encode(FriendlyByteBuf buf, MessageSyncPath message) {
            buf.writeInt(message.lastDebugNodesVisited().size());
            for (MNode node : message.lastDebugNodesVisited()) {
                node.serializeToBuf(buf);
            }

            buf.writeInt(message.lastDebugNodesNotVisited().size());
            for (MNode node : message.lastDebugNodesNotVisited()) {
                node.serializeToBuf(buf);
            }

            buf.writeInt(message.lastDebugNodesPath().size());
            for (MNode node : message.lastDebugNodesPath()) {
                node.serializeToBuf(buf);
            }
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MessageSyncPath message, IPayloadContext context) {
        context.enqueueWork(() -> {
            PathfindingDebugRenderer.lastDebugNodesVisited = message.lastDebugNodesVisited();
            PathfindingDebugRenderer.lastDebugNodesNotVisited = message.lastDebugNodesNotVisited();
            PathfindingDebugRenderer.lastDebugNodesPath = message.lastDebugNodesPath();
        });
    }
}
