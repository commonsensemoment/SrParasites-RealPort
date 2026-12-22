package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraft.client.Minecraft;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.Effects;
import net.minecraft.stats.Stats;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.ForgeEventFactory;

public class HitboxHit {
   protected int eID;
   public float dmg;
   public boolean isAttack;

   public HitboxHit() {
   }

   public HitboxHit(MobEntity entity, float damage, boolean isAttack) {
      this.eID = entity.getId();
      this.dmg = damage;
      this.isAttack = isAttack;
   }

   private void apply(HitboxHit message, PlayerEntity player) {
      if (player.level != null) {
         Entity entity = player.level.getEntity(message.eID);
         if (entity instanceof LivingEntity) {
            double dist = (double)player.distanceTo(entity);
            LivingEntity mob = (LivingEntity)entity;
            if (dist < (double)100.0F) {
               if (message.dmg > 0.0F) {
                  this.attackTargetEntityWithCurrentItem(mob, player, this.dmg);
               } else {
                  mob.interact(player, Hand.MAIN_HAND);
               }
            }
         }
      }

   }


   public static HitboxHit decode(PacketBuffer buf) {
      HitboxHit msg = new HitboxHit();
      msg.eID = buf.readInt();
      msg.dmg = buf.readFloat();
      msg.isAttack = buf.readBoolean();
      return msg;
   }

   public static void encode(HitboxHit msg, PacketBuffer buf) {
      buf.writeInt(msg.eID);
      buf.writeFloat(msg.dmg);
      buf.writeBoolean(msg.isAttack);
   }

   public void attackTargetEntityWithCurrentItem(Entity targetEntity, PlayerEntity player, float dmg) {
      if (ForgeHooks.onPlayerAttackTarget(player, targetEntity)) {
         if (targetEntity.isAttackable() && !targetEntity.skipAttackInteraction(player)) {
            float f = (float)player.getAttribute(Attributes.ATTACK_DAMAGE).getValue() * dmg;
            float f1;
            if (targetEntity instanceof LivingEntity) {
               f1 = EnchantmentHelper.getDamageBonus(player.getMainHandItem(), ((LivingEntity)targetEntity).getMobType());
            } else {
               f1 = EnchantmentHelper.getDamageBonus(player.getMainHandItem(), CreatureAttribute.UNDEFINED);
            }

            float f2 = player.getAttackStrengthScale(0.5F);
            f *= 0.2F + f2 * f2 * 0.8F;
            f1 *= f2;
            player.func_184821_cY();
            if (f > 0.0F || f1 > 0.0F) {
               boolean flag = f2 > 0.9F;
               boolean flag1 = false;
               int i = 0;
               i += EnchantmentHelper.func_77501_a(player);
               if (player.isSprinting() && flag) {
                  player.level.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.field_187721_dT, player.getSoundSource(), 1.0F, 1.0F);
                  ++i;
                  flag1 = true;
               }

               boolean flag2 = flag && player.fallDistance > 0.0F && !player.onGround && !player.onClimbable() && !player.isInWater() && !player.hasEffect(Effects.BLINDNESS) && !player.isPassenger() && targetEntity instanceof LivingEntity;
               flag2 = flag2 && !player.isSprinting();
               CriticalHitEvent hitResult = ForgeHooks.getCriticalHit(player, targetEntity, flag2, flag2 ? 1.5F : 1.0F);
               flag2 = hitResult != null;
               if (flag2) {
                  f *= hitResult.getDamageModifier();
               }

               f += f1;
               boolean flag3 = false;
               double d0 = (double)(player.field_70140_Q - player.field_70141_P);
               if (flag && !flag2 && !flag1 && player.onGround && d0 < (double)player.func_70689_ay()) {
                  ItemStack itemstack = player.getItemInHand(Hand.MAIN_HAND);
                  if (itemstack.getItem() instanceof SwordItem) {
                     flag3 = true;
                  }
               }

               float f4 = 0.0F;
               boolean flag4 = false;
               int j = EnchantmentHelper.func_90036_a(player);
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
               boolean flag5 = targetEntity.hurt(DamageSource.playerAttack(player), f);
               if (flag5) {
                  if (i > 0) {
                     if (targetEntity instanceof LivingEntity) {
                        ((LivingEntity)targetEntity).knockback(player, (float)i * 0.5F, (double)MathHelper.sin(player.yRot * ((float)Math.PI / 180F)), (double)(-MathHelper.cos(player.yRot * ((float)Math.PI / 180F))));
                     } else {
                        targetEntity.push((double)(-MathHelper.sin(player.yRot * ((float)Math.PI / 180F)) * (float)i * 0.5F), 0.1, (double)(MathHelper.cos(player.yRot * ((float)Math.PI / 180F)) * (float)i * 0.5F));
                     }

                     player.xd *= 0.6;
                     player.zd *= 0.6;
                     player.func_70031_b(false);
                  }

                  if (flag3) {
                     float f3 = 1.0F + EnchantmentHelper.func_191527_a(player) * f;

                     for(LivingEntity entitylivingbase : player.level.getEntitiesOfClass(LivingEntity.class, targetEntity.getBoundingBox().inflate((double)1.0F, (double)0.25F, (double)1.0F))) {
                        if (entitylivingbase != player && entitylivingbase != targetEntity && !player.isAlliedTo(entitylivingbase) && player.distanceToSqr(entitylivingbase) < (double)9.0F) {
                           entitylivingbase.knockback(player, 0.4F, (double)MathHelper.sin(player.yRot * ((float)Math.PI / 180F)), (double)(-MathHelper.cos(player.yRot * ((float)Math.PI / 180F))));
                           entitylivingbase.hurt(DamageSource.playerAttack(player), f3);
                        }
                     }

                     player.level.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, player.getSoundSource(), 1.0F, 1.0F);
                     player.resetAttackStrengthTicker();
                  }

                  if (targetEntity instanceof ServerPlayerEntity && targetEntity.hurtMarked) {
                     ((ServerPlayerEntity)targetEntity).connection.send(new SPacketEntityVelocity(targetEntity));
                     targetEntity.hurtMarked = false;
                     targetEntity.xd = d1;
                     targetEntity.yd = d2;
                     targetEntity.zd = d3;
                  }

                  if (flag2) {
                     player.level.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.field_187718_dS, player.getSoundSource(), 1.0F, 1.0F);
                     player.func_71009_b(targetEntity);
                  }

                  if (!flag2 && !flag3) {
                     if (flag) {
                        player.level.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.field_187727_dV, player.getSoundSource(), 1.0F, 1.0F);
                     } else {
                        player.level.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.field_187733_dX, player.getSoundSource(), 1.0F, 1.0F);
                     }
                  }

                  if (f1 > 0.0F) {
                     player.func_71047_c(targetEntity);
                  }

                  player.func_130011_c(targetEntity);
                  if (targetEntity instanceof LivingEntity) {
                     EnchantmentHelper.func_151384_a((LivingEntity)targetEntity, player);
                  }

                  EnchantmentHelper.func_151385_b(player, targetEntity);
                  ItemStack itemstack1 = player.getMainHandItem();
                  Entity entity = targetEntity;
                  if (targetEntity instanceof MultiPartEntityPart) {
                     IEntityMultiPart ientitymultipart = ((MultiPartEntityPart)targetEntity).field_70259_a;
                     if (ientitymultipart instanceof LivingEntity) {
                        entity = (LivingEntity)ientitymultipart;
                     }
                  }

                  if (!itemstack1.isEmpty() && entity instanceof LivingEntity) {
                     ItemStack beforeHitCopy = itemstack1.copy();
                     itemstack1.func_77961_a((LivingEntity)entity, player);
                     if (itemstack1.isEmpty()) {
                        ForgeEventFactory.onPlayerDestroyItem(player, beforeHitCopy, Hand.MAIN_HAND);
                        player.func_184611_a(Hand.MAIN_HAND, ItemStack.EMPTY);
                     }
                  }

                  if (targetEntity instanceof LivingEntity) {
                     float f5 = f4 - ((LivingEntity)targetEntity).getHealth();
                     player.func_71064_a(Stats.field_188111_y, Math.round(f5 * 10.0F));
                     if (j > 0) {
                        targetEntity.setSecondsOnFire(j * 4);
                     }

                     if (player.level instanceof ServerWorld && f5 > 2.0F) {
                        int k = (int)((double)f5 * (double)0.5F);
                        ((ServerWorld)player.level).sendParticles(ParticleTypes.DAMAGE_INDICATOR, targetEntity.getX(), targetEntity.getY() + (double)(targetEntity.height * 0.5F), targetEntity.getZ(), k, 0.1, (double)0.0F, 0.1, 0.2, new int[0]);
                     }
                  }

                  player.causeFoodExhaustion(0.1F);
               } else {
                  player.level.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.field_187724_dU, player.getSoundSource(), 1.0F, 1.0F);
                  if (flag4) {
                     targetEntity.func_70066_B();
                  }
               }
            }
         }

      }
   }

   public static void handle(HitboxHit message, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
         if (ctx.getDirection().getReceptionSide().isServer()) {
            if (ctx.getSender() != null) message.apply(message, ctx.getSender());
         } else {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> message.apply(message, Minecraft.getInstance().player));
         }
      });
      ctx.setPacketHandled(true);
   }
}
