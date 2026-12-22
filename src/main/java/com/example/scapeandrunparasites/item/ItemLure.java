package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemLure extends ItemBase {
    public ItemLure(String name, int maxStack, byte version) {
        super(name, maxStack, version);
    }

   public ActionResult<ItemStack> use(World worldIn, PlayerEntity playerIn, Hand handIn) {
      if (!worldIn.isClientSide) {
         MinecraftServer ser = FMLCommonHandler.instance().getMinecraftServerInstance();
         if (ser.field_71305_c.length > 0) {
            SRPSaveData dat = SRPSaveData.get(ser.field_71305_c[0], 89);
            dat.addUpdateNumber(1);
            System.out.println("cccccc  dat ");
         }

         for(int i = 0; i < playerIn.inventory.items.size(); ++i) {
         }

         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(playerIn.getX(), playerIn.getY(), playerIn.getZ(), playerIn.getX() + (double)1.0F, playerIn.getY() + (double)1.0F, playerIn.getZ() + (double)1.0F)).inflate((double)14.0F);

         for(LivingEntity mob : playerIn.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
            if (mob == playerIn) {
            }
         }
      } else {
         System.out.println("client phase " + SRPEventHandlerBus.clientCurrentEvoPhase + " client scent " + SRPEventHandlerBus.clientScent + " client vector " + SRPEventHandlerBus.clientVector + " music " + SRPEventHandlerBus.musicTimer);
      }

      return super.use(worldIn, playerIn, handIn);
   }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<ITextComponent> tooltip, ITooltipFlag flagIn) {
        tooltip.add(new TranslationTextComponent("tootip.srparasites.lurecomp." + this.version)
                .withStyle(TextFormatting.AQUA));
    }
}
