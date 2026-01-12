package com.github.alexthe666.citadel.server.world;

import com.github.alexthe666.citadel.server.tick.ServerTickRateTracker;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

import java.util.HashMap;
import java.util.Map;

public class CitadelServerData extends SavedData {
    private static final Map<MinecraftServer, CitadelServerData> dataMap = new HashMap<>();

    private static final String IDENTIFIER = "citadel_world_data";

    private final MinecraftServer server;

    private ServerTickRateTracker tickRateTracker = null;

    public CitadelServerData(MinecraftServer server) {
        super();
        this.server = server;
    }

    public CitadelServerData(MinecraftServer server, CompoundTag tag, HolderLookup.Provider registries) {
        this(server);
        if (tag.contains("TickRateTracker")) {
            tickRateTracker = new ServerTickRateTracker(server, tag.getCompound("TickRateTracker"));
        } else {
            tickRateTracker = new ServerTickRateTracker(server);
        }
    }


    public static CitadelServerData get(MinecraftServer server) {
        CitadelServerData fromMap = dataMap.get(server);
        if (fromMap == null) {
            DimensionDataStorage storage = server.getLevel(Level.OVERWORLD).getDataStorage();
            CitadelServerData data = storage.computeIfAbsent(
                    new SavedData.Factory<>(
                            () -> new CitadelServerData(server),
                            (tag, registries) -> new CitadelServerData(server, tag, registries)
                    ),
                    IDENTIFIER
            );
            if (data != null) {
                data.setDirty();
            }
            dataMap.put(server, data);
            return data;
        }
        return fromMap;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        if (tickRateTracker != null) {
            tag.put("TickRateTracker", tickRateTracker.toTag());
        }
        return tag;
    }


    public ServerTickRateTracker getOrCreateTickRateTracker() {
        if (tickRateTracker == null) {
            tickRateTracker = new ServerTickRateTracker(server);
        }
        return tickRateTracker;
    }
}
