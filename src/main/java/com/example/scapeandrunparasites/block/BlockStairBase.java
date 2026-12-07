package com.example.scapeandrunparasites.block;

import java.util.function.Supplier;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.StairsBlock;

public class BlockStairBase extends StairsBlock {
    public BlockStairBase(Supplier<BlockState> stateSupplier) {
        super(stateSupplier, AbstractBlock.Properties.copy(stateSupplier.get().getBlock()));
    }
}
