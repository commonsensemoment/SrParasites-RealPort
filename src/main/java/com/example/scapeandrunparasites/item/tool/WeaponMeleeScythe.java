package com.example.scapeandrunparasites.item.tool;

import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.Effects;
import net.minecraft.stats.Stats;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.ForgeEventFactory;

public class WeaponMeleeScythe extends WeaponToolMeleeBase {
    public WeaponMeleeScythe(IItemTier tier, String name, double attackSpeed, float range, float attackDamage, boolean fear, byte id) {
        super(tier, name, attackSpeed, range, attackDamage, fear, id);
    }

    @Override
    @Nullable
    public Item getNext() {
        return this == SRPItems.weapon_scythe.get() ? SRPItems.weapon_scytheSentient.get() : null;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean flag = super.hurtEnemy(stack, target, attacker);
        if (flag && attacker instanceof PlayerEntity) {
            int aoe = this.calling ? 8 : 4;
            PlayerEntity player = (PlayerEntity) attacker;
            CompoundNBT compound = stack.getOrCreateTag();

            if (this.calling) {
                AxisAlignedBB playerBox = player.getBoundingBox().inflate(aoe);
                for (LivingEntity mob : target.level.getEntitiesOfClass(LivingEntity.class, playerBox)) {
                    if (mob != target && mob != player) {
                        player.attack(mob);
                        if (mob.getHealth() <= 0.0F) {
                            compound.putInt("srpkills", compound.getInt("srpkills") + (int) target.getMaxHealth());
                        }
                    }
                }
            }

            AxisAlignedBB targetBox = target.getBoundingBox().inflate(aoe);
            for (LivingEntity mob : target.level.getEntitiesOfClass(LivingEntity.class, targetBox)) {
                if (mob != target && mob != player) {
                    player.attack(mob);
                    if (mob.getHealth() <= 0.0F) {
                        compound.putInt("srpkills", compound.getInt("srpkills") + (int) target.getMaxHealth());
                    }
                }
            }
        }
        return flag;
    }

   private void hitTarget(ItemStack stack, Entity targetEntity, PlayerEntity attacker) {
      if (ForgeHooks.onPlayerAttackTarget(attacker, targetEntity)) {
         if (targetEntity.isAttackable() && !targetEntity.skipAttackInteraction(attacker)) {
            float f = (float)attacker.getAttribute(Attributes.ATTACK_DAMAGE).getValue();
            float f1;
            if (targetEntity instanceof LivingEntity) {
               f1 = EnchantmentHelper.getDamageBonus(attacker.getMainHandItem(), ((LivingEntity)targetEntity).getMobType());
            } else {
               f1 = EnchantmentHelper.getDamageBonus(attacker.getMainHandItem(), CreatureAttribute.UNDEFINED);
            }

            float f2 = attacker.getAttackStrengthScale(0.5F);
            f *= 0.2F + f2 * f2 * 0.8F;
            f1 *= f2;
            attacker.func_184821_cY();
            if (f > 0.0F || f1 > 0.0F) {
               boolean flag = f2 > 0.9F;
               boolean flag1 = false;
               int i = 0;
               i += EnchantmentHelper.func_77501_a(attacker);
               if (attacker.isSprinting() && flag) {
                  attacker.level.playSound((PlayerEntity)null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.field_187721_dT, attacker.getSoundSource(), 1.0F, 1.0F);
                  ++i;
                  flag1 = true;
               }

               boolean flag2 = flag && attacker.fallDistance > 0.0F && !attacker.onGround && !attacker.onClimbable() && !attacker.isInWater() && !attacker.hasEffect(Effects.BLINDNESS) && !attacker.isPassenger() && targetEntity instanceof LivingEntity;
               flag2 = flag2 && !attacker.isSprinting();
               CriticalHitEvent hitResult = ForgeHooks.getCriticalHit(attacker, targetEntity, flag2, flag2 ? 1.5F : 1.0F);
               flag2 = hitResult != null;
               if (flag2) {
                  f *= hitResult.getDamageModifier();
               }

               f += f1;
               boolean flag3 = false;
               double d0 = (double)(attacker.field_70140_Q - attacker.field_70141_P);
               if (flag && !flag2 && !flag1 && attacker.onGround && d0 < (double)attacker.func_70689_ay()) {
                  ItemStack itemstack = attacker.getItemInHand(Hand.MAIN_HAND);
                  flag3 = itemstack.getItem() instanceof SwordItem;
               }

               float f4 = 0.0F;
               boolean flag4 = false;
               int j = EnchantmentHelper.func_90036_a(attacker);
               if (targetEntity instanceof LivingEntity) {
                  f4 = ((LivingEntity)targetEntity).getHealth();
                  if (j > 0 && !targetEntity.isOnFire()) {
                     flag4 = true;
                     targetEntity.setSecondsOnFire(1);
                  }
               }

               double d1 = targetEntity.xd;
               double d2 = targetEntity.yd;
               double d3 = targetEntity.zd;
               boolean flag5 = targetEntity.hurt(DamageSource.playerAttack(attacker), f);
               if (flag5) {
                  if (i > 0) {
                     if (targetEntity instanceof LivingEntity) {
                        ((LivingEntity)targetEntity).knockback(attacker, (float)i * 0.5F, (double)MathHelper.sin(attacker.yRot * ((float)Math.PI / 180F)), (double)(-MathHelper.cos(attacker.yRot * ((float)Math.PI / 180F))));
                     } else {
                        targetEntity.push((double)(-MathHelper.sin(attacker.yRot * ((float)Math.PI / 180F)) * (float)i * 0.5F), 0.1, (double)(MathHelper.cos(attacker.yRot * ((float)Math.PI / 180F)) * (float)i * 0.5F));
                     }

                     attacker.xd *= 0.6;
                     attacker.zd *= 0.6;
                     attacker.func_70031_b(false);
                  }

                  if (flag3) {
                     float f3 = 1.0F + EnchantmentHelper.func_191527_a(attacker) * f;

                     for(LivingEntity entitylivingbase : attacker.level.getEntitiesOfClass(LivingEntity.class, targetEntity.getBoundingBox().inflate((double)1.0F, (double)0.25F, (double)1.0F))) {
                        if (entitylivingbase != attacker && entitylivingbase != targetEntity && !attacker.isAlliedTo(entitylivingbase) && attacker.distanceToSqr(entitylivingbase) < (double)9.0F) {
                           entitylivingbase.knockback(attacker, 0.4F, (double)MathHelper.sin(attacker.yRot * ((float)Math.PI / 180F)), (double)(-MathHelper.cos(attacker.yRot * ((float)Math.PI / 180F))));
                           entitylivingbase.hurt(DamageSource.playerAttack(attacker), f3);
                        }
                     }

                     attacker.level.playSound((PlayerEntity)null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, attacker.getSoundSource(), 1.0F, 1.0F);
                     attacker.resetAttackStrengthTicker();
                  }

                  if (targetEntity instanceof ServerPlayerEntity && targetEntity.hurtMarked) {
                     ((ServerPlayerEntity)targetEntity).connection.send(new SPacketEntityVelocity(targetEntity));
                     targetEntity.hurtMarked = false;
                     targetEntity.xd = d1;
                     targetEntity.yd = d2;
                     targetEntity.zd = d3;
                  }

                  if (flag2) {
                     attacker.level.playSound((PlayerEntity)null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.field_187718_dS, attacker.getSoundSource(), 1.0F, 1.0F);
                     attacker.func_71009_b(targetEntity);
                  }

                  if (!flag2 && !flag3) {
                     if (flag) {
                        attacker.level.playSound((PlayerEntity)null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.field_187727_dV, attacker.getSoundSource(), 1.0F, 1.0F);
                     } else {
                        attacker.level.playSound((PlayerEntity)null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.field_187733_dX, attacker.getSoundSource(), 1.0F, 1.0F);
                     }
                  }

                  if (f1 > 0.0F) {
                     attacker.func_71047_c(targetEntity);
                  }

                  attacker.func_130011_c(targetEntity);
                  if (targetEntity instanceof LivingEntity) {
                     EnchantmentHelper.func_151384_a((LivingEntity)targetEntity, attacker);
                  }

                  EnchantmentHelper.func_151385_b(attacker, targetEntity);
                  ItemStack itemstack1 = attacker.getMainHandItem();
                  Entity entity = targetEntity;
                  if (targetEntity instanceof MultiPartEntityPart) {
                     IEntityMultiPart ientitymultipart = ((MultiPartEntityPart)targetEntity).field_70259_a;
                     if (ientitymultipart instanceof LivingEntity) {
                        entity = (LivingEntity)ientitymultipart;
                     }
                  }

                  if (!itemstack1.isEmpty() && entity instanceof LivingEntity) {
                     ItemStack beforeHitCopy = itemstack1.copy();
                     stack.hurtAndBreak(1, attacker);
                     if (itemstack1.isEmpty()) {
                        ForgeEventFactory.onPlayerDestroyItem(attacker, beforeHitCopy, Hand.MAIN_HAND);
                        attacker.func_184611_a(Hand.MAIN_HAND, ItemStack.EMPTY);
                     }
                  }

                  if (targetEntity instanceof LivingEntity) {
                     float f5 = f4 - ((LivingEntity)targetEntity).getHealth();
                     attacker.func_71064_a(Stats.field_188111_y, Math.round(f5 * 10.0F));
                     if (j > 0) {
                        targetEntity.setSecondsOnFire(j * 4);
                     }

                     if (attacker.level instanceof ServerWorld && f5 > 2.0F) {
                        int k = (int)((double)f5 * (double)0.5F);
                        ((ServerWorld)attacker.level).sendParticles(ParticleTypes.DAMAGE_INDICATOR, targetEntity.getX(), targetEntity.getY() + (double)(targetEntity.height * 0.5F), targetEntity.getZ(), k, 0.1, (double)0.0F, 0.1, 0.2, new int[0]);
                     }
                  }

                  attacker.causeFoodExhaustion(0.1F);
               } else {
                  attacker.level.playSound((PlayerEntity)null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.field_187724_dU, attacker.getSoundSource(), 1.0F, 1.0F);
                  if (flag4) {
                     targetEntity.func_70066_B();
                  }
               }
            }
         }

      }
   }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<ITextComponent> tooltip, ITooltipFlag flagIn) {
        super.appendHoverText(stack, worldIn, tooltip, flagIn);
        tooltip.add(new TranslationTextComponent("tootip.srparasites.weaponm." + this.idTool).withStyle(TextFormatting.YELLOW));
        tooltip.add(new TranslationTextComponent("tootip.srparasites.weaponm." + (this.idTool * 10)).withStyle(TextFormatting.RED));
        if (this.calling && SRPConfigSystems.useScent) {
            tooltip.add(new TranslationTextComponent("tootip.srparasites.weaponm." + (this.idTool * 100)).withStyle(TextFormatting.BLACK));
        }
    }
}
