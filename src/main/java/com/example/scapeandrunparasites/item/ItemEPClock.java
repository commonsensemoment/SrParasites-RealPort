package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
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
            byte phase = SRPSaveData.get(worldIn).getEvolutionPhase(SRPSaveData.getDimId(worldIn));
            playerIn.displayClientMessage(new StringTextComponent(String.valueOf(phase)), true);
        }
        return super.use(worldIn, playerIn, handIn);
    }
}
