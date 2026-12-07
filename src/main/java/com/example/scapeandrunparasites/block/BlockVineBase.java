package com.example.scapeandrunparasites.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.VineBlock;
import net.minecraft.block.material.Material;

public class BlockVineBase extends VineBlock {
    public BlockVineBase(float hardness, boolean tickRandom) {
        super(createVineProps(hardness, tickRandom));
    }

    private static AbstractBlock.Properties createVineProps(float hardness, boolean tickRandom) {
        AbstractBlock.Properties props = AbstractBlock.Properties.of(Material.REPLACEABLE_PLANT)
                .strength(hardness)
                .noCollission()
                .noOcclusion()
                .sound(SoundType.VINE);
        if (tickRandom) {
            props.randomTicks();
        }
        return props;
    }
}
