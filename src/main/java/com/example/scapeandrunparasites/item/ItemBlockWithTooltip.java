package com.example.scapeandrunparasites.item;

import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemBlockWithTooltip extends BlockItem {
   public ItemBlockWithTooltip(Block block) {
      super(block);
      this.setRegistryName(block.getRegistryName());
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      if (this.field_150939_a != null && this.field_150939_a.getRegistryName() != null) {
         String key = "tooltip." + this.field_150939_a.getRegistryName().getPath();
         String translated = I18n.get(key, new Object[0]);
         if (!translated.equals(key) && !translated.isEmpty()) {
            if (translated.contains("\\n")) {
               Arrays.stream(translated.split("\\\\n")).forEach(tooltip::add);
            } else {
               tooltip.add(translated);
            }
         }

      }
   }
}
