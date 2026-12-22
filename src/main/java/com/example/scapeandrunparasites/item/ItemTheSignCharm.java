package com.example.scapeandrunparasites.item;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemTheSignCharm extends ItemBase {
   public ItemTheSignCharm(String name) {
      super(name, 1, (byte)0);
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
      tooltip.add(TextFormatting.RED + I18n.get("tooltip.srparasites.the_sign_charm.red", new Object[0]));
      tooltip.add(TextFormatting.WHITE + I18n.get("tooltip.srparasites.the_sign_charm.white", new Object[0]));
      tooltip.add(TextFormatting.GRAY.toString() + TextFormatting.ITALIC + I18n.get("tooltip.srparasites.the_sign_charm.gray", new Object[0]));
   }
}
