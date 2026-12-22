package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.List;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemBaseNoTooltip extends Item {
   protected byte version;

   public ItemBaseNoTooltip(String name, int maxStack, byte id) {
      this.setRegistryName(name);
      this.stacksTo("srparasites." + name);
      this;
      this.field_77777_bU = maxStack;
      this.version = id;
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      tooltip.add(TextFormatting.WHITE + I18n.get("tootip.srparasites.item." + this.version, new Object[0]));
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (this == SRPItems.itemAssimilate.get()) {
         ParasiteEventEntity.convertEntity(target, target.getEntityData(), true, SRPConfigSystems.COTHVictimParasite);
      }

      return super.hurtEnemy(stack, target, attacker);
   }
}
