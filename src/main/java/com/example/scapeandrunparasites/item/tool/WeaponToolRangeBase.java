package com.example.scapeandrunparasites.item.tool;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.Item;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.EffectInstance;
import net.minecraft.stats.Stats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.ForgeEventFactory;

public class WeaponToolRangeBase extends BowItem {
    private final int bonus;
    private final int damage;
    private final int damageCap;
    private final boolean calling;
    private final byte idTool;

   public WeaponToolRangeBase(String name, int durability, int bonus, int damageC, int damage, boolean fear, byte id) {
      this.setRegistryName("weapon_" + name);
      this.stacksTo("srparasites.weapon_" + name);
      this.field_77777_bU = 1;
      this.bonus = bonus;
      this.damageCap = damageC;
      this.damage = damage;
      this.calling = fear;
      this.idTool = id;
      this.func_77656_e(durability);
      this;
      this.func_185043_a(new ResourceLocation("pull"), new IItemPropertyGetter() {
         @OnlyIn(Dist.CLIENT)
         public float call(ItemStack stack, @Nullable World worldIn, @Nullable LivingEntity entityIn) {
            if (entityIn == null) {
               return 0.0F;
            } else {
               return !(entityIn.getUseItem().getItem() instanceof WeaponToolRangeBase) ? 0.0F : (float)(stack.func_77988_m() - entityIn.func_184605_cv()) / 50.0F;
            }
         }
      });
      this.func_185043_a(new ResourceLocation("pulling"), new IItemPropertyGetter() {
         @OnlyIn(Dist.CLIENT)
         public float call(ItemStack stack, @Nullable World worldIn, @Nullable LivingEntity entityIn) {
            return entityIn != null && entityIn.isUsingItem() && entityIn.getUseItem() == stack ? 1.0F : 0.0F;
         }
      });
      this.func_185043_a(new ResourceLocation("vinni"), new IItemPropertyGetter() {
         @OnlyIn(Dist.CLIENT)
         public float call(ItemStack stack, @Nullable World worldIn, @Nullable LivingEntity entityIn) {
            return 0.0F;
         }
      });
   }

    @Override
    public void releaseUsing(ItemStack stack, World worldIn, LivingEntity entityLiving, int timeLeft) {
        if (entityLiving instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) entityLiving;
            boolean hasInfinity = player.abilities.instabuild || EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS, stack) > 0;
            ItemStack ammo = player.getProjectile(stack);

            int charge = this.getUseDuration(stack) - timeLeft;
            charge = ForgeEventFactory.onArrowLoose(stack, worldIn, player, charge, !ammo.isEmpty() || hasInfinity);
            if (charge < 0) return;

            double seconds = (double) ((72000 - timeLeft) / 20);
            double bonusD = seconds * (double) this.bonus;

            if (!ammo.isEmpty() || hasInfinity) {
                if (ammo.isEmpty()) {
                    ammo = new ItemStack(Items.ARROW);
                }

                float velocity = getPowerForTime(charge);
                if ((double) velocity >= 0.1D) {
                    boolean isInfiniteArrow = player.abilities.instabuild || (ammo.getItem() instanceof ArrowItem && ((ArrowItem) ammo.getItem()).isInfinite(ammo, stack, player));

                    if (!worldIn.isClientSide) {
                  if (entityarrow instanceof EntityTippedArrow) {
                     EntityTippedArrow tipped = (EntityTippedArrow)entityarrow;
                     tipped.func_184558_a(new EffectInstance(SRPPotions.BLEED_E.get(), 200, 0, false, true));
                     tipped.func_184558_a(new EffectInstance(SRPPotions.DOD_SMOKE_TRAIL_E, 200, 0, false, true));
                  }
                        ArrowItem arrowItem = (ArrowItem) (ammo.getItem() instanceof ArrowItem ? ammo.getItem() : Items.ARROW);
                        AbstractArrowEntity arrow = arrowItem.createArrow(worldIn, ammo, player);
                        arrow.shootFromRotation(player, player.xRot, player.yRot, 0.0F, velocity * 4.4F, 0.0F);
                        if (velocity == 1.0F) {
                            arrow.setCritArrow(true);
                        }

                        int powerLevel = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS, stack);
                        if (powerLevel > 0) {
                            arrow.setBaseDamage(arrow.getBaseDamage() + (double) powerLevel * 0.5D + 0.5D);
                        }

                        int punchLevel = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH_ARROWS, stack);
                        if (punchLevel > 0) {
                            arrow.setKnockback(punchLevel);
                        }

                        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, stack) > 0) {
                            arrow.setSecondsOnFire(100);
                        }

                        stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
                        if (isInfiniteArrow || (player.abilities.instabuild && (ammo.getItem() == Items.SPECTRAL_ARROW || ammo.getItem() == Items.TIPPED_ARROW))) {
                            arrow.pickup = AbstractArrowEntity.PickupStatus.CREATIVE_ONLY;
                        }

                        if (bonusD > (double) (this.damage * this.damageCap)) {
                            bonusD = (double) (this.damage * this.damageCap);
                        }

                        arrow.setBaseDamage(arrow.getBaseDamage() * bonusD + (double) this.damage);
                        worldIn.addFreshEntity(arrow);
                    }

                    worldIn.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.ARROW_SHOOT, SoundCategory.PLAYERS,
                            1.0F, 1.0F / (random.nextFloat() * 0.4F + 1.2F) + velocity * 0.5F);

                    if (!isInfiniteArrow && !player.abilities.instabuild) {
                        ammo.shrink(1);
                        if (ammo.isEmpty()) {
                            player.inventory.removeItem(ammo);
                        }
                    }

                    player.awardStat(Stats.ITEM_USED.get(this));
                }
            }
        }
    }

    @Override
    public int getEnchantmentValue() {
        return 10;
    }

   public void inventoryTick(ItemStack stack, World worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
      super.inventoryTick(stack, worldIn, entityIn, itemSlot, isSelected);
      if (!worldIn.isClientSide && this.calling && SRPConfigSystems.useScent && worldIn.random.nextInt(10) == 0 && entityIn.tickCount % 40 == 0 && SRPSaveData.get(worldIn).getDeveLevel() >= SRPConfigSystems.deveScentUse) {
         ((LivingEntity)entityIn).addEffect(new EffectInstance(SRPPotions.PREY_E.get(), 1200, 0, false, false));
      }

   }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<ITextComponent> tooltip, ITooltipFlag flagIn) {
        tooltip.add(new TranslationTextComponent("tootip.srparasites.weaponr." + this.idTool).withStyle(TextFormatting.YELLOW));
        tooltip.add(new TranslationTextComponent("tootip.srparasites.weaponr." + (this.idTool * 10)).withStyle(TextFormatting.RED));
        if (this.calling && SRPConfigSystems.useScent) {
            tooltip.add(new TranslationTextComponent("tootip.srparasites.weaponr." + (this.idTool * 100)).withStyle(TextFormatting.BLACK));
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static void registerClientProperties(Item bow) {
        ItemModelsProperties.register(bow, new ResourceLocation("pull"), (stack, world, entity) -> {
            if (entity == null) return 0.0F;
            return !(entity.getUseItem().getItem() instanceof WeaponToolRangeBase)
                    ? 0.0F
                    : (float) (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 50.0F;
        });
        ItemModelsProperties.register(bow, new ResourceLocation("pulling"), (stack, world, entity) ->
                entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
        ItemModelsProperties.register(bow, new ResourceLocation("vinni"), (stack, world, entity) ->
                SRPConfig.useVinniT ? 1.0F : 0.0F);
    }
}
