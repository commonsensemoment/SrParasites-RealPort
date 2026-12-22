package com.example.scapeandrunparasites.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorldReader;

public class BlockSRPBookshelf extends Block {
    public BlockSRPBookshelf(String name) {
        super(AbstractBlock.Properties.of(Material.WOOD).strength(1.5F, 7.5F).sound(SoundType.WOOD));
    }

    @Override
    public float getEnchantPowerBonus(BlockState state, IWorldReader world, BlockPos pos) {
        return 1.0F;
    }
}
