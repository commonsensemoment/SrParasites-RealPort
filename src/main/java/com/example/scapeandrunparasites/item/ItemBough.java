package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.client.ClientQlipShake;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

public class ItemBough extends ItemBase {
   private static final int USE_TICKS = 20;
   private static final int COOLDOWN_TICKS = 60;
   private static final float VOL_START = 3.5F;
   private static final float VOL_HURT = 3.0F;
   private static final float VOL_MID = 3.5F;
   private static final float VOL_DEATH = 3.5F;
   private static final String NBT_ACTIVE = "srp_bough_active";
   private static final String NBT_PREV_NODMG = "srp_bough_prev_nodmg";
   private static final String NBT_ADAPT_PLAYED = "srp_bough_adapt_played";
   private static final DamageSource SEPEKU_SRC = (new DamageSource("sepeku")).bypassArmor().bypassMagic().func_76359_i();
   private static final Field F_LAST_DAMAGE = findLastDamageField();

   public ItemBough(String name, int maxStack, byte id) {
      super(name, maxStack, id);
      this.func_185043_a(new ResourceLocation("stab"), new IItemPropertyGetter() {
         public float call(ItemStack stack, World worldIn, LivingEntity entityIn) {
            if (entityIn == null) {
               return 0.0F;
            } else {
               return entityIn.isUsingItem() && entityIn.getUseItem() == stack ? 1.0F : 0.0F;
            }
         }
      });
   }

   public UseAction getUseAnimation(ItemStack stack) {
      return UseAction.BLOCK;
   }

   public int getUseDuration(ItemStack stack) {
      return 20;
   }

   public ActionResult<ItemStack> use(World worldIn, PlayerEntity playerIn, Hand handIn) {
      ItemStack stack = playerIn.getItemInHand(handIn);
      if (playerIn.getCooldowns().isOnCooldown(this)) {
         return new ActionResult(ActionResultType.FAIL, stack);
      } else {
         playerIn.startUsingItem(handIn);
         playerIn.getCooldowns().addCooldown(this, 60);
         playerIn.getEntityData().putBoolean("srp_bough_adapt_played", false);
         playerIn.playSound(SRPSounds.ADAPTED_V.get(), 3.5F, 1.0F);
         worldIn.playSound((PlayerEntity)null, playerIn.getX(), playerIn.getY(), playerIn.getZ(), SoundEvents.field_187800_eb, SoundCategory.PLAYERS, 3.0F, 1.0F);
         if (worldIn.isClientSide && playerIn == Minecraft.getInstance().player) {
            triggerShakeClient();
         }

         if (!worldIn.isClientSide && playerIn instanceof ServerPlayerEntity) {
            setHoldInvuln((ServerPlayerEntity)playerIn, true);
         }

         return new ActionResult(ActionResultType.SUCCESS, stack);
      }
   }

   public void onUsingTick(ItemStack stack, LivingEntity living, int count) {
      if (living instanceof PlayerEntity) {
         PlayerEntity player = (PlayerEntity)living;
         if (player.level.isClientSide) {
            if (player == Minecraft.getInstance().player) {
               if ((count & 1) == 0) {
                  triggerShakeClient();
               }

               player.xd = (double)0.0F;
               player.zd = (double)0.0F;
            }

         } else {
            player.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 6, 255, false, false));
            player.xd = (double)0.0F;
            player.yd = (double)0.0F;
            player.zd = (double)0.0F;
            player.hurtMarked = true;
            if (SRPPotions.RAGE_E.get() != null) {
               player.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 6, 0, false, false));
            }

            if (count == 1 && !player.getEntityData().getBoolean("srp_bough_adapt_played")) {
               player.playSound(SRPSounds.ADAPTATION_P.get(), 3.5F, 1.0F);
               player.getEntityData().putBoolean("srp_bough_adapt_played", true);
            }

            if (player.level instanceof ServerWorld && (count & 1) == 0) {
               spawnBloodSpray((ServerWorld)player.level, player);
            }

         }
      }
   }

   public void releaseUsing(ItemStack stack, World worldIn, LivingEntity living, int timeLeft) {
      if (!worldIn.isClientSide && living instanceof ServerPlayerEntity) {
         ServerPlayerEntity p = (ServerPlayerEntity)living;
         setHoldInvuln(p, false);
         p.removeEffect(Effects.MOVEMENT_SLOWDOWN);
         if (SRPPotions.RAGE_E.get() != null) {
            p.removeEffect(SRPPotions.RAGE_E.get());
         }
      }

   }

   public ItemStack finishUsingItem(ItemStack stack, World worldIn, LivingEntity living) {
      if (worldIn.isClientSide) {
         return stack;
      } else if (!(living instanceof ServerPlayerEntity)) {
         return stack;
      } else {
         ServerPlayerEntity p = (ServerPlayerEntity)living;
         p.removeEffect(Effects.MOVEMENT_SLOWDOWN);
         if (SRPPotions.RAGE_E.get() != null) {
            p.removeEffect(SRPPotions.RAGE_E.get());
         }

         p.playSound(SRPSounds.ALAFHA_SHOOTING.get(), 3.5F, 1.0F);
         p.playSound(SRPSounds.ALAFHA_HURT.get(), 3.5F, 1.0F);
         spawnReplacement(worldIn, p);
         if (worldIn instanceof ServerWorld) {
            spawnBloodBurst((ServerWorld)worldIn, p);
         }

         grantSepekuAdvancement(p);
         setHoldInvuln(p, false);
         if (!p.abilities.instabuild) {
            stack.shrink(1);
         }

         killPlayerSepeku(p);
         return stack;
      }
   }

   public void inventoryTick(ItemStack stack, World worldIn, Entity entityIn, int slot, boolean isSelected) {
      if (!worldIn.isClientSide) {
         if (entityIn instanceof ServerPlayerEntity) {
            ServerPlayerEntity p = (ServerPlayerEntity)entityIn;
            if (p.getEntityData().getBoolean("srp_bough_active")) {
               boolean stillUsing = p.isUsingItem() && !p.getUseItem().isEmpty() && p.getUseItem().getItem() == this;
               if (!stillUsing) {
                  setHoldInvuln(p, false);
                  p.removeEffect(Effects.MOVEMENT_SLOWDOWN);
                  if (SRPPotions.RAGE_E.get() != null) {
                     p.removeEffect(SRPPotions.RAGE_E.get());
                  }
               }

            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   private static void triggerShakeClient() {
      ClientQlipShake.INSTANCE.triggerDelayed(20, 0, true, true, 4.0F);
   }

   private static void setHoldInvuln(ServerPlayerEntity p, boolean enable) {
      if (enable) {
         p.getEntityData().putBoolean("srp_bough_active", true);
         p.getEntityData().putBoolean("srp_bough_prev_nodmg", p.abilities.invulnerable);
         p.abilities.invulnerable = true;
         p.func_71016_p();
      } else {
         if (!p.getEntityData().getBoolean("srp_bough_active")) {
            return;
         }

         p.getEntityData().putBoolean("srp_bough_active", false);
         boolean prev = p.getEntityData().getBoolean("srp_bough_prev_nodmg");
         p.abilities.invulnerable = prev;
         p.func_71016_p();
      }

   }

   private static void spawnReplacement(World world, PlayerEntity player) {
      if (!world.isClientSide) {
         if (SRPConfigWorld.boughSpawnReplacement) {
            String raw = SRPConfigWorld.boughReplacementMobId;
            if (raw != null) {
               raw = raw.trim();
               if (!raw.isEmpty() && !"none".equalsIgnoreCase(raw)) {
                  ResourceLocation id;
                  try {
                     if (raw.indexOf(58) >= 0) {
                        id = new ResourceLocation(raw);
                     } else {
                        id = new ResourceLocation("srparasites", raw);
                     }
                  } catch (Exception var5) {
                     id = new ResourceLocation("srparasites", "sim_adventurer");
                  }

                  Entity ent = EntityList.create(id, world);
                  if (ent == null) {
                     id = new ResourceLocation("srparasites", "sim_adventurer");
                     ent = EntityList.create(id, world);
                     if (ent == null) {
                        return;
                     }
                  }

                  ent.moveTo(player.getX(), player.getY(), player.getZ(), player.yRot, player.xRot);
                  world.addFreshEntity(ent);
               }
            }
         }
      }
   }

   private static void grantSepekuAdvancement(ServerPlayerEntity p) {
      MinecraftServer srv = p.getServer();
      if (srv != null) {
         ResourceLocation id = new ResourceLocation("srparasites", "sepeku");
         Advancement adv = srv.getAdvancements().getAdvancement(id);
         if (adv != null) {
            p.getAdvancements().award(adv, "done");
         }
      }
   }

   private static void spawnBloodSpray(ServerWorld world, PlayerEntity player) {
      BlockState red = Blocks.REDSTONE_BLOCK.defaultBlockState();
      int stateId = Block.getId(red);
      world.sendParticles(ParticleTypes.BLOCK_CRACK, player.getX(), player.getY() + (double)player.height * 0.55, player.getZ(), 12, (double)0.25F, 0.2, (double)0.25F, 0.18, new int[]{stateId});
   }

   private static void spawnBloodBurst(ServerWorld world, PlayerEntity player) {
      BlockState red = Blocks.REDSTONE_BLOCK.defaultBlockState();
      int stateId = Block.getId(red);
      world.sendParticles(ParticleTypes.BLOCK_CRACK, player.getX(), player.getY() + (double)player.height * 0.6, player.getZ(), 90, 0.35, 0.35, 0.35, 0.35, new int[]{stateId});
      world.sendParticles(ParticleTypes.DAMAGE_INDICATOR, player.getX(), player.getY() + (double)player.height * 0.7, player.getZ(), 25, (double)0.25F, (double)0.25F, (double)0.25F, 0.1, new int[0]);
   }

   private static void killPlayerSepeku(ServerPlayerEntity p) {
      boolean wasCreative = p.abilities.instabuild;
      boolean wasNoDmg = p.abilities.invulnerable;
      p.abilities.instabuild = false;
      p.abilities.invulnerable = false;
      p.func_71016_p();
      p.field_70172_ad = 0;
      p.hurtTime = 0;
      p.field_70738_aO = 0;
      resetLastDamage(p);
      p.func_110142_aN().func_94549_h();
      boolean applied = p.hurt(SEPEKU_SRC, Float.MAX_VALUE);
      if (!applied || !p.removed && p.getHealth() > 0.0F) {
         try {
            float hpBefore = p.getHealth();
            p.func_110142_aN().func_94547_a(SEPEKU_SRC, Float.MAX_VALUE, hpBefore);
         } catch (Throwable var5) {
         }

         p.setHealth(0.0F);
         p.die(SEPEKU_SRC);
         p.remove();
      }

      if (!p.removed && p.getHealth() > 0.0F) {
         p.abilities.instabuild = wasCreative;
         p.abilities.invulnerable = wasNoDmg;
         p.func_71016_p();
      }

   }

   private static Field findLastDamageField() {
      try {
         Field f = ObfuscationReflectionHelper.findField(LivingEntity.class, "field_110153_bc");
         f.setAccessible(true);
         return f;
      } catch (Exception var2) {
         try {
            Field f = ObfuscationReflectionHelper.findField(LivingEntity.class, "lastDamage");
            f.setAccessible(true);
            return f;
         } catch (Exception var1) {
            return null;
         }
      }
   }

   private static void resetLastDamage(LivingEntity e) {
      if (F_LAST_DAMAGE != null) {
         try {
            F_LAST_DAMAGE.setFloat(e, 0.0F);
         } catch (Exception var2) {
         }

      }
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      tooltip.add(TextFormatting.YELLOW + I18n.get("tooltip.srparasites.bough.line1", new Object[0]));
      tooltip.add(TextFormatting.GOLD + I18n.get("tooltip.srparasites.bough.line2", new Object[0]));
   }
}
