package com.example.scapeandrunparasites.item;

import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;

public class ItemBlockVariant extends BlockItem {
    public ItemBlockVariant(Block block, Item.Properties properties) {
        super(block, properties);
    }

    public ItemBlockVariant(Block block) {
        this(block, new Item.Properties());
    }
}
