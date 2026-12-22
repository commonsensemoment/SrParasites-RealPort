package com.example.scapeandrunparasites.util.handlers;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public class ThornshadeThornsHandler {
   private static final String TAG_ROOT = "srp_thornshade_thorns";
   private static final String TAG_USES = "Uses";
   private static final String TAG_COOLDOWN_UNTIL = "CooldownUntil";
   private static final String TAG_EXPLODE_DELAY = "ExplodeDelay";
   private static final float MAX_HP_ALLOWED = 120.0F;
   private static final String TAG_HAS_EXPLODED = "HasExplodedOnce";

   @SubscribeEvent
   public static void onPotionApplicable(PotionEvent.PotionApplicableEvent event) {
      LivingEntity living = event.getEntityLiving();
      if (living != null && !living.level.isClientSide) {
         EffectInstance incoming = event.getPotionEffect();
         if (incoming != null && incoming.getEffect() == SRPPotions.THORNSHADE_THORNS_E) {
            if (living instanceof EntityParasiteBase) {
               event.setResult(Result.DENY);
            } else if (living.getMaxHealth() > 120.0F) {
               event.setResult(Result.DENY);
            } else if (living.hasEffect(SRPPotions.THORNSHADE_THORNS_E)) {
               event.setResult(Result.DENY);
            } else if (isInfiniteDuration(incoming)) {
               event.setResult(Result.DENY);
            } else {
               World world = living.level;
               long now = world.getGameTime();
               CompoundNBT data = getThornshadeData(living);
               int uses = data.getInt("Uses");
               if (uses >= 2) {
                  event.setResult(Result.DENY);
                  if (!data.contains("ExplodeDelay")) {
                     scheduleExplosion(living, data);
                  }

                  setThornshadeData(living, data);
               } else {
                  long cooldownUntil = data.getLong("CooldownUntil");
                  if (cooldownUntil > now) {
                     event.setResult(Result.DENY);
                  } else {
                     ++uses;
                     data.putInt("Uses", uses);
                     int durationTicks = incoming.getDuration();
                     long extraCooldownTicks = (long)durationTicks / 2L;
                     data.putLong("CooldownUntil", now + extraCooldownTicks);
                     setThornshadeData(living, data);
                     event.setResult(Result.DEFAULT);
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
      LivingEntity living = event.getEntityLiving();
      if (living != null && !living.level.isClientSide) {
         CompoundNBT data = getThornshadeData(living);
         if (data.contains("ExplodeDelay")) {
            int delay = data.getInt("ExplodeDelay");
            if (delay > 0) {
               spawnBloodParticles(living.level, living, 15);
               --delay;
               data.putInt("ExplodeDelay", delay);
               setThornshadeData(living, data);
            } else {
               data.remove("ExplodeDelay");
               setThornshadeData(living, data);
               doExplosion(living);
            }
         }
      }
   }

   private static void spawnBloodParticles(World world, LivingEntity entity, int count) {
      if (world instanceof ServerWorld) {
         ServerWorld ws = (ServerWorld)world;
         double x = entity.getX();
         double y = entity.getY() + (double)entity.height * (double)0.5F;
         double z = entity.getZ();
         int redDustId = Block.getId(Blocks.REDSTONE_BLOCK.defaultBlockState());

         for(int i = 0; i < count; ++i) {
            double offsetX = (world.random.nextDouble() - (double)0.5F) * 0.6;
            double offsetY = world.random.nextDouble() * 0.8;
            double offsetZ = (world.random.nextDouble() - (double)0.5F) * 0.6;
            double motionX = (world.random.nextDouble() - (double)0.5F) * 0.3;
            double motionY = world.random.nextDouble() * 0.4 + 0.1;
            double motionZ = (world.random.nextDouble() - (double)0.5F) * 0.3;
            ws.sendParticles(ParticleTypes.BLOCK_DUST, x + offsetX, y + offsetY, z + offsetZ, 0, motionX, motionY, motionZ, (double)0.0F, new int[]{redDustId});
         }

      }
   }

   @SubscribeEvent
   public static void onLivingHurt(LivingHurtEvent event) {
      LivingEntity target = event.getEntityLiving();
      if (target != null && !target.level.isClientSide) {
         EffectInstance eff = target.getEffect(SRPPotions.THORNSHADE_THORNS_E);
         if (eff != null) {
            if (!isInfiniteDuration(eff)) {
               Entity trueSourceEntity = event.getSource().getEntity();
               if (trueSourceEntity instanceof LivingEntity) {
                  LivingEntity attacker = (LivingEntity)trueSourceEntity;
                  float incoming = event.getAmount();
                  if (!(incoming <= 0.0F)) {
                     CompoundNBT data = getThornshadeData(target);
                     int uses = data.getInt("Uses");
                     float reflectFactor;
                     if (uses <= 1) {
                        reflectFactor = 0.25F;
                     } else {
                        reflectFactor = 0.5F;
                     }

                     float reflected = incoming * reflectFactor;
                     if (!(reflected <= 0.0F)) {
                        attacker.hurt(DamageSource.func_92087_a(target), reflected);
                     }
                  }
               }
            }
         }
      }
   }

   private static void scheduleExplosion(LivingEntity living, CompoundNBT data) {
      if (!data.getBoolean("HasExplodedOnce")) {
         data.putInt("ExplodeDelay", 20);
         World world = living.level;
         world.playSound((PlayerEntity)null, living.getX(), living.getY(), living.getZ(), SRPSounds.ADAPTATION_P.get(), SoundCategory.PLAYERS, 1.5F, 0.8F + world.random.nextFloat() * 0.4F);
      }
   }

   private static void doExplosion(LivingEntity center) {
      World world = center.level;
      if (!world.isClientSide) {
         CompoundNBT centerData = getThornshadeData(center);
         centerData.putBoolean("HasExplodedOnce", true);
         if (center instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity)center;
            Advancement adv = player.func_71121_q().getServer().getAdvancements().getAdvancement(new ResourceLocation("srparasites", "thornshade_self_destruct"));
            if (adv != null) {
               player.getAdvancements().award(adv, "exploded");
            }
         }

         setThornshadeData(center, centerData);
         double x = center.getX();
         double y = center.getY();
         double z = center.getZ();
         float innerRadius = 3.0F;
         float outerRadius = 10.0F;
         AxisAlignedBB outerBox = new AxisAlignedBB(x - (double)outerRadius, y - (double)outerRadius, z - (double)outerRadius, x + (double)outerRadius, y + (double)outerRadius, z + (double)outerRadius);
         Explosion explosion = new Explosion(world, (Entity)null, x, y, z, 3.0F, false, false);
         explosion.explode();
         world.playSound((PlayerEntity)null, x, y, z, SRPSounds.BUTHOL_BOOM.get(), SoundCategory.PLAYERS, 2.0F, 1.0F);
         spawnRadialParticles(world, x, y + (double)center.height * (double)0.5F, z, innerRadius, 50, ParticleTypes.CLOUD);
         spawnRadialParticles(world, x, y + (double)center.height * (double)0.5F, z, outerRadius, 120, ParticleTypes.SPELL_WITCH);
         center.hurt(DamageSource.MAGIC.bypassArmor().bypassMagic(), Float.MAX_VALUE);
         AxisAlignedBB innerBox = new AxisAlignedBB(x - (double)innerRadius, y - (double)innerRadius, z - (double)innerRadius, x + (double)innerRadius, y + (double)innerRadius, z + (double)innerRadius);

         for(LivingEntity other : world.getEntitiesOfClass(LivingEntity.class, innerBox)) {
            if (other != center && other.isAlive() && !(other instanceof EntityParasiteBase)) {
               double distSq = other.distanceToSqr(x, y, z);
               if (!(distSq > (double)(innerRadius * innerRadius)) && other.hasEffect(SRPPotions.THORNSHADE_THORNS_E) && !(other.getMaxHealth() > 120.0F)) {
                  CompoundNBT data = getThornshadeData(other);
                  if (!data.getBoolean("HasExplodedOnce") && !data.contains("ExplodeDelay")) {
                     data.putInt("Uses", Math.max(2, data.getInt("Uses")));
                     scheduleExplosion(other, data);
                     setThornshadeData(other, data);
                  }
               }
            }
         }

         for(LivingEntity other : world.getEntitiesOfClass(LivingEntity.class, outerBox)) {
            if (other != center && other.isAlive() && !(other instanceof EntityParasiteBase)) {
               double distSq = other.distanceToSqr(x, y, z);
               if (!(distSq <= (double)(innerRadius * innerRadius)) && !(other.getMaxHealth() > 120.0F) && !other.hasEffect(SRPPotions.THORNSHADE_THORNS_E)) {
                  other.addEffect(new EffectInstance(SRPPotions.THORNSHADE_THORNS_E, 600, 0, false, true));
                  spawnRadialParticles(world, other.getX(), other.getY() + (double)other.height * (double)0.5F, other.getZ(), 1.0F, 20, ParticleTypes.SPELL_WITCH);
               }
            }
         }

      }
   }

   private static void spawnRadialParticles(World world, double x, double y, double z, float radius, int count, ParticleTypes type) {
      if (world instanceof ServerWorld) {
         ServerWorld ws = (ServerWorld)world;
         int bloodStateId = Block.getId(Blocks.REDSTONE_BLOCK.defaultBlockState());

         for(int i = 0; i < count; ++i) {
            double angle = world.random.nextDouble() * (double)2.0F * Math.PI;
            double ringRadius = (double)radius * (0.7 + world.random.nextDouble() * 0.3);
            double px = x + ringRadius * Math.cos(angle);
            double pz = z + ringRadius * Math.sin(angle);
            double py = y + (world.random.nextDouble() - (double)0.5F) * (double)radius * 0.2;
            double dirX = px - x;
            double dirZ = pz - z;
            double len = Math.sqrt(dirX * dirX + dirZ * dirZ);
            if (len == (double)0.0F) {
               dirX = (double)1.0F;
               dirZ = (double)0.0F;
               len = (double)1.0F;
            }

            dirX /= len;
            dirZ /= len;
            double baseOut = 0.4 + world.random.nextDouble() * (double)0.5F;
            double mistVy = 0.05 + world.random.nextDouble() * 0.15;
            if (type == ParticleTypes.SPELL_WITCH) {
               ws.sendParticles(ParticleTypes.BLOCK_DUST, px, py, pz, 0, dirX * baseOut * 0.6, mistVy, dirZ * baseOut * 0.6, (double)0.0F, new int[]{bloodStateId});
            } else {
               ws.sendParticles(type, px, py, pz, 1, dirX * baseOut * 0.3, mistVy, dirZ * baseOut * 0.3, 0.1, new int[0]);
            }

            double chunkScale = 0.6 + world.random.nextDouble() * 0.8;
            double gx = dirX * chunkScale;
            double gz = dirZ * chunkScale;
            double gy = (double)0.25F + world.random.nextDouble() * 0.6;
            ws.sendParticles(ParticleTypes.BLOCK_DUST, px, py, pz, 0, gx, gy, gz, (double)0.0F, new int[]{bloodStateId});
         }

      }
   }

   private static CompoundNBT getThornshadeData(LivingEntity entity) {
      CompoundNBT root = entity.getEntityData();
      if (!root.contains("srp_thornshade_thorns", 10)) {
         CompoundNBT data = new CompoundNBT();
         root.put("srp_thornshade_thorns", data);
         return data;
      } else {
         return root.getCompound("srp_thornshade_thorns");
      }
   }

   private static void setThornshadeData(LivingEntity entity, CompoundNBT data) {
      entity.getEntityData().put("srp_thornshade_thorns", data);
   }

   private static boolean isInfiniteDuration(EffectInstance effect) {
      return effect.func_100011_g() || effect.getDuration() >= 72000 || effect.getDuration() == Integer.MAX_VALUE;
   }
}
