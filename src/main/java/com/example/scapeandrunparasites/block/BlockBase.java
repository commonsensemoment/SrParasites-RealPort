package com.example.scapeandrunparasites.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class BlockBase extends Block {
    public BlockBase(AbstractBlock.Properties properties) {
        super(properties);
    }

    public BlockBase(Material material, float hardness, boolean tickRandom) {
        super(createProps(material, hardness, hardness, tickRandom));
    }

    public BlockBase(Material material, float hardness, boolean tickRandom, float resistance) {
        super(createProps(material, hardness, resistance, tickRandom));
    }

    protected static AbstractBlock.Properties createProps(Material material, float hardness, float resistance, boolean tickRandom) {
        AbstractBlock.Properties props = AbstractBlock.Properties.of(material)
                .strength(hardness, resistance);
        if (tickRandom) {
            props.randomTicks();
        }
        return props;
    }
}
