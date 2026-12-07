package com.example.scapeandrunparasites.block;

import net.minecraft.block.material.Material;

public class BlockParasiteMouth extends BlockBase {
    public BlockParasiteMouth(Material material, float hardness, boolean tickRandom) {
        super(createProps(material, hardness, hardness, tickRandom).noOcclusion());
    }
}

