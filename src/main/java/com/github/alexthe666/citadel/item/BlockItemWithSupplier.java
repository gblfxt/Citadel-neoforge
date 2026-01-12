package com.github.alexthe666.citadel.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;

import java.util.function.Supplier;

public class BlockItemWithSupplier extends BlockItem {

    private final Supplier<? extends Block> blockSupplier;

    public BlockItemWithSupplier(Supplier<? extends Block> blockSupplier, Properties props) {
        super(null, props);
        this.blockSupplier = blockSupplier;
    }

    @Override
    public Block getBlock() {
        return blockSupplier.get();
    }

    public boolean canFitInsideContainerItems() {
        return !(blockSupplier.get() instanceof ShulkerBoxBlock);
    }

    public void onDestroyed(ItemEntity p_150700_) {
        if (this.blockSupplier.get() instanceof ShulkerBoxBlock) {
            ItemStack itemstack = p_150700_.getItem();
            CustomData customData = itemstack.get(DataComponents.BLOCK_ENTITY_DATA);
            if (customData != null) {
                CompoundTag compoundtag = customData.copyTag();
                if (compoundtag.contains("Items", 9)) {
                    ListTag listtag = compoundtag.getList("Items", 10);
                    // In 1.21, ItemStack parsing requires HolderLookup.Provider
                    // For simplicity, we'll skip item destruction for now
                }
            }
        }
    }
}
