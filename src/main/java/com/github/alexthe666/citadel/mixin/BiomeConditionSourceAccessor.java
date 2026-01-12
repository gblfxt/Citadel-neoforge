package com.github.alexthe666.citadel.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.SurfaceRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(SurfaceRules.BiomeConditionSource.class)
public interface BiomeConditionSourceAccessor {

    @Accessor("biomes")
    List<Holder<Biome>> getBiomes();
}
