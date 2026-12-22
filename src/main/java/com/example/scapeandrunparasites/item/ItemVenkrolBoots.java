package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemVenkrolBoots extends ArmorItem {
   private static final ArmorItem.ArmorMaterial VENKROL_BOOT_MAT;

   public ItemVenkrolBoots(String name) {
      super(VENKROL_BOOT_MAT, 0, EquipmentSlotType.FEET);
      this.setRegistryName("srparasites", name);
      this.stacksTo("srparasites." + name);
      this;
   }

   @Nullable
   public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
      return "srparasites:textures/models/armor/venkrol_boot_layer_1.png";
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      tooltip.add(I18n.get("tooltip.srparasites.item.venkrol_boots.0", new Object[0]));
   }

   static {
      VENKROL_BOOT_MAT = EnumHelper.addArmorMaterial("VENKROL_BOOT", "srparasites:venkrol_boot", 40, new int[]{4, 7, 9, 4}, 20, SoundEvents.field_187716_o, 3.0F);
   }
}
