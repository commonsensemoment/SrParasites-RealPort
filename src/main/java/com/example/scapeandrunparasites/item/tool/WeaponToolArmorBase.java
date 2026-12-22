package com.example.scapeandrunparasites.item.tool;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.Item;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class WeaponToolArmorBase extends ArmorItem {
    protected final boolean calling;
    protected final byte idTool;

   public WeaponToolArmorBase(ArmorItem.ArmorMaterial material, String name, int renderI, boolean fear, byte id, EquipmentSlotType eq) {
      super(material, renderI, eq);
      this.setRegistryName("armor_" + name);
      this.stacksTo("srparasites.armor_" + name);
      this;
      this.calling = fear;
      this.idTool = id;
      this.func_185043_a(new ResourceLocation("vinni"), new IItemPropertyGetter() {
         @OnlyIn(Dist.CLIENT)
         public float call(ItemStack stack, @Nullable World worldIn, @Nullable LivingEntity entityIn) {
            return 0.0F;
         }
      });
   }

   public void inventoryTick(ItemStack stack, World worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
      super.inventoryTick(stack, worldIn, entityIn, itemSlot, isSelected);
      if (!worldIn.isClientSide && this.calling && SRPConfigSystems.useScent && worldIn.random.nextInt(10) == 0 && entityIn.tickCount % 40 == 0 && SRPSaveData.get(worldIn).getDeveLevel() >= SRPConfigSystems.deveScentUse) {
         ((LivingEntity)entityIn).addEffect(new EffectInstance(SRPPotions.PREY_E.get(), 1200, 0, false, false));
      }

      if (entityIn.tickCount % 80 == 0) {
         int key = 0;
         CompoundNBT compound = stack.getTag();
         if (compound != null && this.getNext() != null) {
            if (compound.contains("srphits")) {
               key = compound.getInt("srphits");
            }

            if (key >= SRPConfig.weapon_livingSentient_DAMAGE_needed) {
               compound.putInt("srphits", 0);
               stack.shrink(1);
               ItemStack stackW = new ItemStack(this.getNext(), 1);
               ItemEntity entityitem = new ItemEntity(worldIn, entityIn.getX(), entityIn.getY(), entityIn.getZ(), stackW);
               entityitem.setDefaultPickUpDelay();
               worldIn.addFreshEntity(entityitem);
               if (SRPConfig.thunderEnable) {
                  worldIn.addFreshEntity(new LightningBoltEntity(worldIn, entityIn.getX(), entityIn.getY(), entityIn.getZ(), true));
               }

               return;
            }
         }
      }

   }

    public boolean canCall() {
        return this.calling;
    }

   public Item getNext() {
      if (this == SRPItems.armor_helmet.get()) {
         return SRPItems.armor_helmetSentient.get();
      } else if (this == SRPItems.armor_chest.get()) {
         return SRPItems.armor_chestSentient.get();
      } else if (this == SRPItems.armor_pants.get()) {
         return SRPItems.armor_pantsSentient.get();
      } else {
         return this == SRPItems.armor_boots.get() ? SRPItems.armor_bootsSentient.get() : null;
      }
   }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<ITextComponent> tooltip, ITooltipFlag flagIn) {
        CompoundNBT compound = stack.getTag();
      tooltip.add(TextFormatting.BLUE + "---> " + compound.getInt("srphits"));
      tooltip.add(TextFormatting.BLUE + "  ");
        if (compound != null && compound.contains("sprresistances")) {
            ListNBT allResS = compound.getList("sprresistances", 10);
            ListNBT allResI = compound.getList("sprresistancei", 10);
            if (allResS.size() != allResI.size()) {
                return;
            }

            ArrayList<String> resistanceS = new ArrayList<>();
            ArrayList<Integer> resistanceI = new ArrayList<>();

            for (int i = 0; i < allResS.size(); ++i) {
                CompoundNBT resT = allResS.getCompound(i);
                resistanceS.add(i, resT.getString("resistance" + i));
                CompoundNBT resU = allResI.getCompound(i);
                resistanceI.add(i, resU.getInt("resistance" + i));
            }

            tooltip.add(new StringTextComponent("Current Adaptation:").withStyle(TextFormatting.DARK_PURPLE));

            for (int i = 0; i < resistanceS.size(); ++i) {
                double reduc = (double) Math.min(resistanceI.get(i), this.calling ? SRPConfig.sentientPointCap : SRPConfig.livingPointCap);
                reduc *= this.calling ? (double) SRPConfig.sentientPointReduction : (double) SRPConfig.livingPointReduction;
                DecimalFormat decimalFormat = new DecimalFormat("##.##");
                decimalFormat.setRoundingMode(RoundingMode.DOWN);
                String formatResult = decimalFormat.format(reduc * 100.0D);
                tooltip.add(new StringTextComponent("-> " + resistanceS.get(i)).withStyle(TextFormatting.YELLOW));
                tooltip.add(new StringTextComponent(" reduction: " + formatResult + "%").withStyle(TextFormatting.YELLOW));
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static void registerVinniProperty(Item armor) {
        ItemModelsProperties.register(armor, new ResourceLocation("vinni"),
                (stack, world, entity) -> SRPConfig.useVinniT ? 1.0F : 0.0F);
    }
}
