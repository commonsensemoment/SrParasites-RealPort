package com.example.scapeandrunparasites.item;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.network.SRPPacketClock;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemClockEvolution extends ItemBase {
   public static int cooldown = 0;
   public static int phase = 0;

   public ItemClockEvolution(String name, int maxStack, byte v) {
      super(name, maxStack, v);
      this.func_185043_a(new ResourceLocation("phase"), new IItemPropertyGetter() {
         @OnlyIn(Dist.CLIENT)
         public float call(ItemStack stack, @Nullable World worldIn, @Nullable LivingEntity entityIn) {
            if (entityIn == null) {
               return 0.0F;
            } else {
               ItemStack main = entityIn.getMainHandItem();
               ItemStack off = entityIn.getOffhandItem();
               return main != stack && off != stack && !ItemStack.func_77989_b(main, stack) && !ItemStack.func_77989_b(off, stack) ? 0.0F : (float)ItemClockEvolution.phase;
            }
         }
      });
   }

   public void inventoryTick(ItemStack stack, World worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
      if (!worldIn.isClientSide && entityIn.tickCount % 20 == 0) {
         SRPSaveData data = SRPSaveData.get(worldIn, -11);
         if (data != null) {
            cooldown = data.getCooldown(worldIn, SRPSaveData.getDimId(worldIn));
            phase = data.getEvolutionPhase(SRPSaveData.getDimId(worldIn));
            SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketClock(cooldown, phase, data.getDeveLevel(), 2));
         }
      }

   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      SRPSaveData data = SRPSaveData.get(worldIn, -11);
      tooltip.add(TextFormatting.AQUA + I18n.get("-> " + cooldown, new Object[0]));
   }
}
