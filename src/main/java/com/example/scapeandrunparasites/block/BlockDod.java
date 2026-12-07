package com.example.scapeandrunparasites.block;

import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockReader;
import com.example.scapeandrunparasites.entity.tile.TileEntityDod;

public class BlockDod extends BlockBase {
    public BlockDod(float hardness, boolean tickRandom, float resistance) {
        super(Material.PLANT, hardness, tickRandom, resistance);
    }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new TileEntityDod();
    }
}
