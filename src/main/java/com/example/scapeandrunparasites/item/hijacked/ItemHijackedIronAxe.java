package com.example.scapeandrunparasites.item.hijacked;

import java.util.List;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemHijackedIronAxe extends AxeItem {
   private final String name;
   private static final float ATTACK_DAMAGE = 7.5F;
   private static final float ATTACK_SPEED = -3.05F;

   public ItemHijackedIronAxe(String name, Item.ToolMaterial mat) {
      super(mat, 7.5F, -3.05F);
      this.name = name;
      this.setRegistryName(name);
      this.stacksTo("srparasites." + name);
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      HijackedHitEffects.apply(attacker, target);
      return super.hurtEnemy(stack, target, attacker);
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      String key = "item.srparasites." + this.name + ".desc";
      String s = I18n.get(key, new Object[0]);
      if (!s.equals(key)) {
         tooltip.add(s);
      }

   }
}
