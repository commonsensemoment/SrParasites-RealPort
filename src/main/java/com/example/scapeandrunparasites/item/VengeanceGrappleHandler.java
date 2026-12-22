package com.example.scapeandrunparasites.item;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import com.example.scapeandrunparasites.bestiary.net.BestiaryNetwork;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.PacketVengeanceFX;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class VengeanceGrappleHandler {
   private static final VengeanceGrappleHandler INSTANCE = new VengeanceGrappleHandler();
   private static final Map<UUID, GrappleData> ACTIVE = new HashMap();

   public static VengeanceGrappleHandler get() {
      return INSTANCE;
   }

   private VengeanceGrappleHandler() {
   }

   private static SimpleChannel net() {
      return BestiaryNetwork.CH;
   }

   private static void fxAroundTracking(ServerWorld ws, Vector3d pos, PacketVengeanceFX pkt) {
      for(ServerPlayerEntity p : ws.getServer().getPlayerList().getPlayers()) {
         if (p.field_71093_bK == SRPSaveData.getDimId(ws) && !(p.distanceToSqr(pos.x, pos.y, pos.z) > (double)4096.0F)) {
            net().sendTo(pkt, p);
         }
      }

   }

   public static void start(PlayerEntity player, LivingEntity target) {
      if (player != null && target != null) {
         if (!player.removed && !target.removed) {
            if (player.level instanceof ServerWorld) {
               GrappleData d = new GrappleData(player.getUUID(), target.getUUID(), player.field_71093_bK);
               d.stage = VengeanceGrappleHandler.Stage.WINDUP;
               d.timer = 20;
               ACTIVE.put(player.getUUID(), d);
               ServerWorld ws = (ServerWorld)player.level;
               ws.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SRPSounds.VENGEANCE_PAPER.get(), SoundCategory.PLAYERS, 2.0F, 1.0F);
            }
         }
      }
   }

   @SubscribeEvent
   public void onPlayerAttacked(LivingAttackEvent e) {
      if (e.getEntityLiving() instanceof PlayerEntity) {
         PlayerEntity p = (PlayerEntity)e.getEntityLiving();
         GrappleData d = (GrappleData)ACTIVE.get(p.getUUID());
         if (d != null) {
            Entity src = e.getSource().getEntity();
            if (src != null && src.getUUID().equals(d.targetId)) {
               e.setCanceled(true);
               p.field_70172_ad = 20;
            }

         }
      }
   }

   @SubscribeEvent
   public void onPlayerHurt(LivingHurtEvent e) {
      if (e.getEntityLiving() instanceof PlayerEntity) {
         PlayerEntity p = (PlayerEntity)e.getEntityLiving();
         GrappleData d = (GrappleData)ACTIVE.get(p.getUUID());
         if (d != null) {
            if (e.getSource() == DamageSource.field_180137_b) {
               e.setCanceled(true);
            } else {
               String dt = e.getSource().msgId;
               if ("explosion".equals(dt) || "explosion.player".equals(dt)) {
                  e.setCanceled(true);
               }

            }
         }
      }
   }

   private static void applyVengeanceDebuffs(LivingEntity ent) {
      if (ent != null && !ent.removed) {
         int dur = 100;
         if (SRPPotions.DOD_SMOKE_TRAIL_E != null) {
            ent.addEffect(new EffectInstance(SRPPotions.DOD_SMOKE_TRAIL_E, 100, 0, false, true));
         }

         if (SRPPotions.BLEED_E.get() != null) {
            ent.addEffect(new EffectInstance(SRPPotions.BLEED_E.get(), 100, 0, false, true));
         }

         if (SRPPotions.DEBAR_E.get() != null) {
            ent.addEffect(new EffectInstance(SRPPotions.DEBAR_E.get(), 100, 0, false, true));
         }

      }
   }

   @SubscribeEvent
   public void onServerTick(TickEvent.ServerTickEvent e) {
      if (e.phase == Phase.END) {
         if (!ACTIVE.isEmpty()) {
            Iterator<Map.Entry<UUID, GrappleData>> it = ACTIVE.entrySet().iterator();

            while(it.hasNext()) {
               Map.Entry<UUID, GrappleData> en = (Map.Entry)it.next();
               GrappleData d = (GrappleData)en.getValue();
               PlayerEntity player = d.getPlayer();
               LivingEntity target = d.getTarget();
               if (player != null && target != null) {
                  if (!player.removed && !target.removed) {
                     if (player.field_71093_bK != d.dimension) {
                        it.remove();
                     } else if (!(player.level instanceof ServerWorld)) {
                        it.remove();
                     } else {
                        ServerWorld ws = (ServerWorld)player.level;
                        if (!player.canSee(target)) {
                           ws.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.field_187646_bt, SoundCategory.PLAYERS, 0.6F, 1.4F);
                           it.remove();
                        } else {
                           switch (d.stage) {
                              case WINDUP:
                                 spawnChainParticles(ws, player, target, ParticleTypes.SPELL_WITCH);
                                 if (d.timer % 4 == 0) {
                                    Vector3d c = new Vector3d(player.getX(), player.getY() + 0.2, player.getZ());
                                    fxAroundTracking(ws, c, new PacketVengeanceFX((byte)0, c, 1.2F, 16));
                                 }

                                 if (d.timer % 6 == 0) {
                                    ws.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.field_190021_aL, SoundCategory.PLAYERS, 0.25F, 1.8F);
                                 }

                                 --d.timer;
                                 if (d.timer <= 0) {
                                    ws.playSound((PlayerEntity)null, target.getX(), target.getY() + (double)target.height * (double)0.5F, target.getZ(), SRPSounds.VENGEANCE_CHAIN_IMPACT.get(), SoundCategory.PLAYERS, 1.0F, 1.0F);
                                    d.stage = VengeanceGrappleHandler.Stage.PULL;
                                    d.ticks = 0;
                                 }
                                 break;
                              case PULL:
                                 ++d.ticks;
                                 spawnChainParticles(ws, player, target, ParticleTypes.CRIT_MAGIC);
                                 pullPlayerToward(player, target, 1.8);
                                 double dist = (double)player.distanceTo(target);
                                 if (dist <= 2.2 || d.ticks > 40) {
                                    impact1(ws, player, target, d);
                                 }
                                 break;
                              case BOUNCE:
                                 if (d.timer % 4 == 0) {
                                    for(UUID id : d.affected) {
                                       Entity e2 = ws.getEntity(id);
                                       if (e2 instanceof LivingEntity) {
                                          LivingEntity ent2 = (LivingEntity)e2;
                                          if (!ent2.removed) {
                                             Vector3d c = new Vector3d(ent2.getX(), ent2.getY() + (double)ent2.height * (double)0.5F, ent2.getZ());
                                             fxAroundTracking(ws, c, new PacketVengeanceFX((byte)2, c, 0.0F, 14));
                                          }
                                       }
                                    }
                                 }

                                 int t = d.timer;
                                 if (t >= 12) {
                                    player.yd = Math.max(player.yd, 0.55);
                                    player.xd *= 0.4;
                                    player.zd *= 0.4;
                                    player.hurtMarked = true;
                                 } else if (t >= 6) {
                                    player.yd = Math.max(player.yd, -0.02);
                                    player.xd *= 0.65;
                                    player.zd *= 0.65;
                                    player.hurtMarked = true;
                                 } else {
                                    pullPlayerToward(player, target, 2.35);
                                 }

                                 player.fallDistance = 0.0F;
                                 --d.timer;
                                 if (d.timer <= 0) {
                                    impact2AndLightning(ws, player, target, d);
                                    it.remove();
                                 }
                           }
                        }
                     }
                  } else {
                     it.remove();
                  }
               } else {
                  it.remove();
               }
            }

         }
      }
   }

   private static void pullPlayerToward(PlayerEntity player, LivingEntity target, double speed) {
      Vector3d to = new Vector3d(target.getX() - player.getX(), target.getY() + (double)target.getStandingEyeHeight() * (double)0.5F - (player.getY() + (double)player.getStandingEyeHeight()), target.getZ() - player.getZ());
      double len = to.length();
      if (!(len < 1.0E-4)) {
         Vector3d dir = to.scale((double)1.0F / len);
         double vx = MathHelper.clamp(dir.x * speed, -2.8, 2.8);
         double vy = MathHelper.clamp(dir.y * speed, -2.2, 2.2);
         double vz = MathHelper.clamp(dir.z * speed, -2.8, 2.8);
         player.xd = vx;
         player.yd = vy;
         player.zd = vz;
         player.hurtMarked = true;
         player.fallDistance = 0.0F;
      }
   }

   private static void impact1(ServerWorld ws, PlayerEntity player, LivingEntity target, GrappleData d) {
      ws.playSound((PlayerEntity)null, target.getX(), target.getY(), target.getZ(), SRPSounds.VENGEANCE_IMPACT.get(), SoundCategory.PLAYERS, 1.0F, 1.0F);
      ws.playSound((PlayerEntity)null, target.getX(), target.getY(), target.getZ(), SRPSounds.VENGEANCE_ROCK.get(), SoundCategory.PLAYERS, 0.9F, 0.9F);
      Vector3d hitPos = new Vector3d(target.getX(), target.getY(), target.getZ());
      fxAroundTracking(ws, hitPos, new PacketVengeanceFX((byte)1, hitPos, 0.0F, 28));
      ws.sendParticles(ParticleTypes.EXPLOSION_HUGE, target.getX(), target.getY() + 0.2, target.getZ(), 1, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
      float blastDamage = 14.0F;
      float radius = 5.0F;
      AxisAlignedBB aabb = new AxisAlignedBB(target.getX() - (double)radius, target.getY() - (double)2.0F, target.getZ() - (double)radius, target.getX() + (double)radius, target.getY() + (double)4.0F, target.getZ() + (double)radius);
      List<LivingEntity> list = ws.getEntitiesOfClass(LivingEntity.class, aabb);
      d.affected.clear();

      for(LivingEntity ent : list) {
         if (ent != null && !ent.removed && ent != player) {
            double dist = (double)ent.distanceTo(target);
            if (!(dist > (double)radius)) {
               d.affected.add(ent.getUUID());
               applyVengeanceDebuffs(ent);
               if (SRPSounds.VENGEANCE_WHOOSH.get() != null) {
                  ws.playSound((PlayerEntity)null, ent.getX(), ent.getY(), ent.getZ(), SRPSounds.VENGEANCE_WHOOSH.get(), SoundCategory.PLAYERS, 0.8F, 1.2F);
               }

               ent.hurt(DamageSource.playerAttack(player), blastDamage);
               Vector3d look = player.func_70040_Z();
               double l = look.length();
               if (l > 1.0E-4) {
                  look = look.scale((double)1.0F / l);
               }

               double forward = 1.9;
               double upward = 0.65;
               ent.xd = look.x * forward;
               ent.zd = look.z * forward;
               ent.yd = Math.max(ent.yd, look.y * forward + upward);
               ent.hurtMarked = true;
            }
         }
      }

      player.xd *= 0.15;
      player.zd *= 0.15;
      player.fallDistance = 0.0F;
      player.hurtMarked = true;
      d.stage = VengeanceGrappleHandler.Stage.BOUNCE;
      d.timer = 14;
   }

   private static void impact2AndLightning(ServerWorld ws, PlayerEntity player, LivingEntity target, GrappleData d) {
      ws.playSound((PlayerEntity)null, target.getX(), target.getY(), target.getZ(), SoundEvents.GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.7F, 1.2F);
      Vector3d p = new Vector3d(target.getX(), target.getY() + 0.1, target.getZ());
      fxAroundTracking(ws, p, new PacketVengeanceFX((byte)3, p, 0.0F, 0));
      ws.playSound((PlayerEntity)null, target.getX(), target.getY(), target.getZ(), SRPSounds.VENGEANCE_ROCK.get(), SoundCategory.PLAYERS, 0.9F, 0.9F);
      ws.sendParticles(ParticleTypes.EXPLOSION_LARGE, target.getX(), target.getY() + 0.15, target.getZ(), 3, 0.15, 0.1, 0.15, (double)0.0F, new int[0]);
      if (!target.removed) {
         target.hurt(DamageSource.playerAttack(player), 6.0F);
         target.yd = Math.max(target.yd, 0.35);
         target.hurtMarked = true;
      }

      float radius = 3.5F;
      float maxDmg = 10.0F;
      AxisAlignedBB aabb = new AxisAlignedBB(target.getX() - (double)3.5F, target.getY() - (double)1.5F, target.getZ() - (double)3.5F, target.getX() + (double)3.5F, target.getY() + (double)2.5F, target.getZ() + (double)3.5F);

      for(LivingEntity ent : ws.getEntitiesOfClass(LivingEntity.class, aabb)) {
         if (ent != null && !ent.removed && ent != player) {
            double dist = (double)ent.distanceTo(target);
            if (!(dist > (double)3.5F)) {
               float scale = 1.0F - (float)(dist / (double)3.5F);
               float dmg = 10.0F * scale;
               ent.hurt(DamageSource.func_188405_b(player), dmg);
               Vector3d push = new Vector3d(ent.getX() - target.getX(), (double)0.0F, ent.getZ() - target.getZ());
               double len = push.length();
               if (len > 1.0E-4) {
                  push = push.scale((double)1.0F / len);
                  double kb = 0.85 * (double)scale;
                  ent.xd += push.x * kb;
                  ent.zd += push.z * kb;
                  ent.yd = Math.max(ent.yd, (double)0.25F + 0.2 * (double)scale);
                  ent.hurtMarked = true;
               }
            }
         }
      }

      player.fallDistance = 0.0F;
      lightningStrike(ws, player, d);
   }

   private static void lightningStrike(ServerWorld ws, PlayerEntity player, GrappleData d) {
      ws.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.field_187754_de, SoundCategory.PLAYERS, 0.9F, 1.0F);

      for(UUID id : d.affected) {
         Entity e = ws.getEntity(id);
         if (e instanceof LivingEntity) {
            LivingEntity ent = (LivingEntity)e;
            if (!ent.removed) {
               ws.addFreshEntity(new LightningBoltEntity(ws, ent.getX(), ent.getY(), ent.getZ(), true));
               Vector3d p = new Vector3d(ent.getX(), ent.getY(), ent.getZ());
               fxAroundTracking(ws, p, new PacketVengeanceFX((byte)3, p, 0.0F, 0));
               ent.hurt(DamageSource.field_180137_b, 16.0F);
               ws.playSound((PlayerEntity)null, ent.getX(), ent.getY(), ent.getZ(), SoundEvents.field_187752_dd, SoundCategory.HOSTILE, 0.8F, 1.0F);
            }
         }
      }

   }

   private static void spawnChainParticles(ServerWorld ws, PlayerEntity player, LivingEntity target, ParticleTypes type) {
      Vector3d start = new Vector3d(player.getX(), player.getY() + (double)player.getStandingEyeHeight() - 0.15, player.getZ());
      Vector3d end = new Vector3d(target.getX(), target.getY() + (double)target.getStandingEyeHeight() * (double)0.5F, target.getZ());
      Vector3d delta = end.subtract(start);
      double len = delta.length();
      if (!(len < 1.0E-4)) {
         Vector3d step = delta.scale((double)1.0F / len);
         int count = MathHelper.clamp((int)(len / 0.6), 6, 60);

         for(int i = 0; i < count; ++i) {
            Vector3d p = start.add(step.scale((double)i * (len / (double)count)));
            ws.sendParticles(type, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, (double)0.0F, new int[0]);
         }

      }
   }

   private static enum Stage {
      WINDUP,
      PULL,
      BOUNCE;
   }

   private static final class GrappleData {
      final UUID playerId;
      final UUID targetId;
      final int dimension;
      Stage stage;
      int ticks;
      int timer;
      final List<UUID> affected;

      GrappleData(UUID playerId, UUID targetId, int dimension) {
         this.stage = VengeanceGrappleHandler.Stage.WINDUP;
         this.ticks = 0;
         this.timer = 0;
         this.affected = new ArrayList();
         this.playerId = playerId;
         this.targetId = targetId;
         this.dimension = dimension;
      }

      PlayerEntity getPlayer() {
         return FMLCommonHandler.instance().getMinecraftServerInstance() == null ? null : FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().func_177451_a(this.playerId);
      }

      LivingEntity getTarget() {
         PlayerEntity p = this.getPlayer();
         if (p != null && p.level instanceof ServerWorld) {
            Entity e = ((ServerWorld)p.level).getEntity(this.targetId);
            return e instanceof LivingEntity ? (LivingEntity)e : null;
         } else {
            return null;
         }
      }
   }
}
