package com.github.alexthe666.citadel.mixin;

import com.github.alexthe666.citadel.server.generation.IMultiNoiseBiomeSourceAccessor;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

@Mixin(ChunkStatusTasks.class)
public class ChunkStatusTasksMixin {

    @Inject(
            at = @At("HEAD"),
            method = "generateBiomes"
    )
    private static void citadel_generateBiomes(WorldGenContext context, ChunkStep step,
            StaticCache2D<GenerationChunkHolder> cache, ChunkAccess chunk,
            CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir) {
        ServerLevel serverLevel = context.level();
        ChunkGenerator generator = context.generator();
        BiomeSource biomeSource = generator.getBiomeSource();

        if (biomeSource instanceof IMultiNoiseBiomeSourceAccessor accessor) {
            accessor.setLastSampledSeed(serverLevel.getSeed());
            accessor.setLastSampledDimension(serverLevel.dimension());
        }
    }
}
