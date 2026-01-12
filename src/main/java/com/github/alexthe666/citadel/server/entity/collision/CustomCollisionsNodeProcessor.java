package com.github.alexthe666.citadel.server.entity.collision;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

public class CustomCollisionsNodeProcessor extends WalkNodeEvaluator {

    public CustomCollisionsNodeProcessor() {
    }

    public static PathType getBlockPathTypeStatic(BlockGetter level, BlockPos.MutableBlockPos pos) {
        int i = pos.getX();
        int j = pos.getY();
        int k = pos.getZ();
        PathType pathnodetype = getNodesStatic(level, pos);
        if (pathnodetype == PathType.OPEN && j >= 1) {
            PathType pathnodetype1 = getNodesStatic(level, pos.set(i, j - 1, k));
            pathnodetype = pathnodetype1 != PathType.WALKABLE && pathnodetype1 != PathType.OPEN && pathnodetype1 != PathType.WATER && pathnodetype1 != PathType.LAVA ? PathType.WALKABLE : PathType.OPEN;
            if (pathnodetype1 == PathType.DAMAGE_FIRE) {
                pathnodetype = PathType.DAMAGE_FIRE;
            }

            if (pathnodetype1 == PathType.DAMAGE_OTHER) {
                pathnodetype = PathType.DAMAGE_OTHER;
            }

            if (pathnodetype1 == PathType.STICKY_HONEY) {
                pathnodetype = PathType.STICKY_HONEY;
            }
        }

        return pathnodetype;
    }


    protected static PathType getNodesStatic(BlockGetter level, BlockPos pos) {
        BlockState blockstate = level.getBlockState(pos);
        PathType type = blockstate.getBlockPathType(level, pos, null);
        if (type != null) return type;
        if (blockstate.isAir()) {
            return PathType.OPEN;
        } else if (blockstate.getBlock() == Blocks.BAMBOO) {
            return PathType.OPEN;
        } else {
            // In 1.21, getBlockPathTypeRaw is now a static method that takes PathfindingContext
            // For simple block access, we fall back to basic pathfinding type detection
            return getBasicPathType(level, pos, blockstate);
        }
    }

    // Basic path type detection for 1.21
    private static PathType getBasicPathType(BlockGetter level, BlockPos pos, BlockState state) {
        if (state.isAir()) {
            return PathType.OPEN;
        }
        if (!state.isPathfindable(net.minecraft.world.level.pathfinder.PathComputationType.LAND)) {
            return PathType.BLOCKED;
        }
        return PathType.WALKABLE;
    }

    // Note: In 1.21, WalkNodeEvaluator API changed significantly
    // Custom collision logic is applied through canPassThrough checks elsewhere
    public PathType getBlockPathTypeForPosition(BlockGetter blockaccessIn, int x, int y, int z) {
        return getBlockPathTypeStatic(blockaccessIn, new BlockPos.MutableBlockPos(x, y, z));
    }
}
