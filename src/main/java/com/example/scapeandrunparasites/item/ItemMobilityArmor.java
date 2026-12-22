package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.client.model.ModelMobilityArmor;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemMobilityArmor extends ArmorItem {
   private static final String VANILLA_ARMOR_FALLBACK = "minecraft:textures/models/armor/leather_layer_1.png";

   public ItemMobilityArmor(String registryName, ArmorItem.ArmorMaterial material, EquipmentSlotType slot) {
      super(material, 1, slot);
      this.setRegistryName(new ResourceLocation("srparasites", registryName));
      this.stacksTo("srparasites." + registryName);
      this;
   }

   public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
      return "minecraft:textures/models/armor/leather_layer_1.png";
   }

   @Nullable
   @OnlyIn(Dist.CLIENT)
   public ModelBiped getArmorModel(LivingEntity entityLiving, ItemStack itemStack, EquipmentSlotType armorSlot, ModelBiped defaultModel) {
      return ItemMobilityArmor.ClientModels.get(armorSlot, defaultModel);
   }

   @OnlyIn(Dist.CLIENT)
   private static final class ClientModels {
      private static final ModelMobilityArmor MODEL = new ModelMobilityArmor();

      private static ModelBiped get(EquipmentSlotType slot, ModelBiped defaultModel) {
         MODEL.func_178686_a(defaultModel);
         return MODEL.setVisibleForSlot(slot);
      }
   }
}
