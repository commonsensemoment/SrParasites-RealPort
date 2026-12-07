package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;

public class ItemEPClock extends ItemBase {
    public ItemEPClock(String name, int maxStack, byte v) {
        super(name, maxStack, v);
    }

    @Override
    public ActionResult<ItemStack> use(World worldIn, PlayerEntity playerIn, Hand handIn) {
        if (!worldIn.isClientSide && SRPConfigSystems.useEvolution) {
            // TODO: Replace 0 with SRPSaveData.get(worldIn).getEvolutionPhase(worldIn.dimension()) once SRPSaveData is ported
            playerIn.displayClientMessage(new StringTextComponent("0"), true);
        }
        return super.use(worldIn, playerIn, handIn);
    }
}
