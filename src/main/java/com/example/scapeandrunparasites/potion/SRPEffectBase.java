package com.example.scapeandrunparasites.potion;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityParasiticScent;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.DisplayEffectsScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.EffectType;
import net.minecraft.potion.Effects;
import net.minecraft.stats.Stats;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.PacketDistributor;

public class SRPEffectBase extends Effect {
    private final ResourceLocation icon;
   private static final boolean SHOW_RAGE_PARTICLES_SELF = true;
   private static final boolean SHOW_BLOOD_PARTICLES_SELF = true;
    public SRPEffectBase(String name, boolean isBad, int color, int iconX, int iconY) {
        this(name, isBad ? EffectType.HARMFUL : EffectType.BENEFICIAL, color);
    }


    public SRPEffectBase(String name, EffectType typeIn, int liquidColorIn) {
        super(typeIn, liquidColorIn);
        this.icon = new ResourceLocation(SRPMain.MOD_ID, "textures/gui/potion_" + name + ".png");
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        return new ArrayList<>();
    }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      if (this != SRPPotions.BLEED_E.get() && this != SRPPotions.EPEL_E.get() && this != SRPPotions.DLER_E.get() && this != SRPPotions.CORRO_E.get() && this != SRPPotions.FOSTER_E.get() && this != SRPPotions.CONTA_E) {
         return true;
      } else {
         int j = 25 >> amplifier;
         if (j > 0) {
            return duration % j == 0;
         } else {
            return true;
         }
      }
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level.isClientSide) {
         if (this == SRPPotions.RAGE_E.get()) {
            for(int i = 0; i <= 3; ++i) {
               if (entity.level.random.nextFloat() < 0.1F) {
                  this.sendParticle(entity, (byte)12, true);
               }
            }

            if (entity.level.random.nextFloat() < 0.8F) {
               this.sendParticle(entity, (byte)2, true);
            }
         }

         if (this == SRPPotions.BLEED_E.get()) {
            for(int i = 0; i <= 3; ++i) {
               if (entity.level.random.nextFloat() < 0.8F) {
                  this.sendParticle(entity, (byte)13, true);
               }
            }
         }

         if (this == SRPPotions.INDEAF_E) {
            entity.xd = (double)0.0F;
            entity.zd = (double)0.0F;
            if (entity instanceof PlayerEntity) {
               PlayerEntity player = (PlayerEntity)entity;
               player.field_191988_bg = 0.0F;
               player.xxa = 0.0F;
            }
         } else if (this == SRPPotions.EFFECTPOS_E) {
            this.effectEffectPos(entity, amplifier);
         } else if (this == SRPPotions.EFFECTNEG_E) {
            this.effectEffectNeg(entity, amplifier);
         }
      }

   }

   private void sendParticle(LivingEntity entity, byte type, boolean showForSelf) {
      SRPPacketParticle packet = new SRPPacketParticle(entity.getX(), entity.getY(), entity.getZ(), entity.orbHeight, entity.height, type);
      SRPMain.network.sendToAllTracking(packet, entity);
      if (showForSelf && entity instanceof ServerPlayerEntity) {
         SRPMain.network.sendTo(packet, (ServerPlayerEntity)entity);
      }

   }

   protected void InfectNearby(LivingEntity entity, int range) {
      if (SRPConfigSystems.cothAura > 0) {
         if (!entity.hasEffect(SRPPotions.EPEL_E.get())) {
            if (entity instanceof PlayerEntity) {
               PlayerEntity player = (PlayerEntity)entity;
               if (player.abilities.instabuild) {
                  return;
               }
            }

            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entity.getX(), entity.getY(), entity.getZ(), entity.getX() + (double)1.0F, entity.getY() + (double)1.0F, entity.getZ() + (double)1.0F)).inflate((double)range);

            for(LivingEntity mob : entity.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
               if (entity.canSee(mob) && mob != entity && !mob.hasEffect(SRPPotions.COTH_E.get()) && !mob.hasEffect(SRPPotions.EPEL_E.get())) {
                  mob.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 4800, 0, false, false));
               }
            }

         }
      }
   }

   protected BlockPos getRandomPosInCircle(Random rand, BlockPos center, double radius) {
      double theta = rand.nextDouble() * (double)2.0F * Math.PI;
      double r = Math.sqrt(rand.nextDouble()) * radius;
      int dx = (int)Math.floor(Math.cos(theta) * r);
      int dz = (int)Math.floor(Math.sin(theta) * r);
      return center.offset(dx, 0, dz);
   }

   protected void effectEffectPos(LivingEntity entity, int amplifier) {
      if (entity.tickCount % 20 == 0) {
         for(EffectInstance pe : entity.func_70651_bq()) {
            Effect p = pe.getEffect();
            if (!p.func_76398_f()) {
               entity.hurt(DamageSource.MAGIC, 0.5F * (float)(pe.getAmplifier() + 1));
            }
         }

      }
   }

   protected void effectEffectNeg(LivingEntity entity, int amplifier) {
      if (entity.tickCount % 20 == 0) {
         for(EffectInstance pe : entity.func_70651_bq()) {
            Effect p = pe.getEffect();
            if (p.func_76398_f()) {
               SRPPotions.applyStackPotion(p, entity, 20, amplifier);
            }
         }

      }
   }

   @OnlyIn(Dist.CLIENT)
   public void renderHUDEffect(int x, int y, EffectInstance effect, Minecraft mc, float alpha) {
      mc.getInstance().bind(this.icon);
      AbstractGui.blit(x + 3, y + 3, 0.0F, 0.0F, 18, 18, 18.0F, 18.0F);
   }

    private void infectNearby(LivingEntity entity, int range) {
        if (SRPConfigSystems.cothAura == 0) return;
        AxisAlignedBB box = entity.getBoundingBox().inflate(range);
        for (LivingEntity mob : entity.level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (mob != entity && !mob.hasEffect(SRPPotions.COTH_E.get())) {
                if (mob.hasEffect(SRPPotions.EPEL_E.get())) {
                    if (mob.getRandom().nextDouble() >= SRPConfigSystems.epelChanceCOTH) {
                        mob.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 4800, 0, false, false));
                    }
                } else if (entity.canSee(mob)) {
                    mob.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 4800, 0, false, false));
                }
            }
        }
    }

    private void effectCOTH(LivingEntity entity) {
        if (entity instanceof PlayerEntity) return;
        EffectInstance inst = entity.getEffect(SRPPotions.COTH_E.get());
        if (inst == null) return;

        boolean particle = false;
        int dur = inst.getDuration();
        int amp = inst.getAmplifier();
        CompoundNBT tags = entity.getPersistentData();

        switch (amp) {
            case 0:
                if (200 > dur && tags.contains("srpcothimmunity")) {
                    if (tags.getInt("srpcothimmunity") != 0) {
                        entity.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 1, false, false));
                    } else {
                        entity.removeEffect(SRPPotions.COTH_E.get());
                    }
                }
                break;
            case 1:
                boolean tickFlag = entity.tickCount % 20 == 0;
                if (tickFlag) {
                    this.infectNearby(entity, SRPConfigSystems.cothAura);
                }

                if (entity.getMaxHealth() * SRPConfigSystems.cothUnhide > entity.getHealth() && entity.getHealth() > 0.0F) {
                    if (tags.contains("srpcothimmunity")) {
                        if (tags.getInt("srpcothimmunity") != 0 && tickFlag) {
                            ParasiteEventEntity.spawnInsider(entity, entity.level, tags);
                        }
                        if (tags.getInt("srpcothimmunity") > 1) {
                            particle = true;
                        }
                    } else {
                        entity.removeEffect(SRPPotions.COTH_E.get());
                    }
                }

                if (200 > dur) {
                    if (tags.contains("srpcothimmunity")) {
                        if (tags.getInt("srpcothimmunity") != 0) {
                            entity.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 2, false, false));
                            if (SRPConfigSystems.useEvolution) {
                                SRPSaveData data = SRPSaveData.get(entity.level);
                                data.setTotalKills(SRPSaveData.getDimId(entity.level), SRPConfigSystems.valueCOTH, true, entity.level, true);
                                if (data.getEvolutionPhase(SRPSaveData.getDimId(entity.level)) >= SRPConfigSystems.evolutionAssimilatedDehiding) {
                                    int key = tags.getInt("srpcothimmunity");
                                    ++key;
                                    tags.putInt("srpcothimmunity", key);
                                }
                            }
                        } else {
                            entity.removeEffect(SRPPotions.COTH_E.get());
                        }
                    }
                }
                break;
            default:
                boolean defaultTick = entity.tickCount % 20 == 0;
                if (tags.contains("srpcothimmunity")) {
                    if (tags.getInt("srpcothimmunity") > 1) {
                        if (defaultTick) {
                            ParasiteEventEntity.convertEntity(entity, tags, false, SRPConfigSystems.COTHVictimParasite);
                        }
                        particle = true;
                    } else {
                        if (defaultTick) {
                            this.infectNearby(entity, SRPConfigSystems.cothAura);
                        }
                        if (entity.getMaxHealth() * SRPConfigSystems.cothUnhide > entity.getHealth() && entity.getHealth() > 0.0F && defaultTick) {
                            if (tags.getInt("srpcothimmunity") != 0) {
                                ParasiteEventEntity.convertEntity(entity, tags, false, SRPConfigSystems.COTHVictimParasite);
                            }
                            if (tags.getInt("srpcothimmunity") > 1) {
                                particle = true;
                            }
                        }
                        if (200 > dur) {
                            entity.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 2, false, false));
                            if (SRPConfigSystems.useEvolution && SRPSaveData.get(entity.level).getEvolutionPhase(SRPSaveData.getDimId(entity.level)) >= SRPConfigSystems.evolutionAssimilatedDehiding) {
                                int key = tags.getInt("srpcothimmunity");
                                ++key;
                                tags.putInt("srpcothimmunity", key);
                            }
                        }
                    }
                } else {
                    entity.removeEffect(SRPPotions.COTH_E.get());
                }
                break;
        }

        if (particle) {
            SRPMain.NETWORK.send(
                    PacketDistributor.ALL.noArg(),
                    new SRPPacketParticle(entity.getX(), entity.getY(), entity.getZ(), entity.getBbWidth(), entity.getBbHeight(), (byte) 1)
            );
        }
    }

    private void effectPrey(LivingEntity entity) {
        if (entity instanceof PlayerEntity) {
            PlayerEntity pa = (PlayerEntity) entity;
            if (pa.isSpectator() || pa.isCreative()) {
                return;
            }
        }

        if (entity.tickCount % 40 == 0 && entity.level instanceof ServerWorld) {
            ServerWorld serverWorld = (ServerWorld) entity.level;
            int count = 0;
            for (Entity e : serverWorld.getAllEntities()) {
                if (e instanceof EntityParasiticScent) {
                    ++count;
                }
            }

            if (count > SRPConfigSystems.scentCap) {
                return;
            }

            AxisAlignedBB axisalignedbb = new AxisAlignedBB(
                    entity.getX(), entity.getY(), entity.getZ(),
                    entity.getX() + 1.0D, entity.getY() + 1.0D, entity.getZ() + 1.0D
            ).inflate(64.0D);

            for (EntityParasiticScent mob : entity.level.getEntitiesOfClass(EntityParasiticScent.class, axisalignedbb)) {
                if (mob.getTargetToKill() == entity && mob.getCanFollow()) {
                    return;
                }
            }

            byte phase = SRPSaveData.get(entity.level).getEvolutionPhase(SRPSaveData.getDimId(entity.level));
            EntityParasiticScent nut = new EntityParasiticScent(entity.level, 1, entity);
            nut.copyPosition(entity);
            nut.setScentLife(SRPConfigSystems.scentLifeObserver * 20);
            nut.increaseDanger(ParasiteEventEntity.getScentBonus(phase), true);
            nut.setScentReaction(ParasiteEventEntity.getScentReactionBonus(phase), false);
            nut.setCanFollow(true);
            entity.level.addFreshEntity(nut);
        }
    }

    private void effectCORRO(LivingEntity entity) {
        for (ItemStack part : entity.getArmorSlots()) {
            if (!part.isEmpty() && part.isDamageableItem()) {
                int maxDamage = part.getMaxDamage();
                int remaining = maxDamage - part.getDamageValue();
                if ((double) maxDamage * SRPConfigSystems.corrNot <= (double) remaining) {
                    part.hurtAndBreak(SRPConfigSystems.corroValue, entity, e -> {});
                }
            }
        }
    }

    private void effectNeedler(LivingEntity entity, int amplifier) {
        if (amplifier < SRPConfigSystems.needlerTerminal) return;

        amplifier -= SRPConfigSystems.needlerTerminal;
        entity.removeEffect(SRPPotions.DLER_E.get());

        ResourceLocation entityId = entity.getType().getRegistryName();
        if (entityId != null && isNeedlerImmune(entityId.toString())) {
            return;
        }

        entity.addEffect(new EffectInstance(SRPPotions.DLER_E.get(), 400, amplifier, false, false));
        float currentHealth = entity.getHealth();
        if (currentHealth <= 0.0F) return;

        float damage = entity.getMaxHealth() * SRPConfigSystems.needlerDamage;
        if (entity instanceof PlayerEntity) {
            damage = Math.max(damage, SRPConfigSystems.needlerMaxDamPlayer);
        } else {
            damage = Math.max(damage, SRPConfigSystems.needlerMaxDamMonster);
        }

        entity.setHealth(currentHealth - damage);
        entity.level.broadcastEntityEvent(entity, (byte) 2);
        entity.level.explode(entity, entity.getX(), entity.getY(), entity.getZ(), 4.0F, Explosion.Mode.NONE);

        if (entity.getHealth() <= 0.0F) {
            ItemStack totem = ItemStack.EMPTY;
            for (Hand hand : Hand.values()) {
                ItemStack held = entity.getItemInHand(hand);
                if (held.getItem() == Items.TOTEM_OF_UNDYING) {
                    totem = held.copy();
                    held.shrink(1);
                    break;
                }
            }

            if (!totem.isEmpty()) {
                if (entity instanceof ServerPlayerEntity) {
                    ServerPlayerEntity serverPlayer = (ServerPlayerEntity) entity;
                    serverPlayer.awardStat(Stats.ITEM_USED.get(Items.TOTEM_OF_UNDYING));
                    CriteriaTriggers.USED_TOTEM.trigger(serverPlayer, totem);
                }
                entity.setHealth(1.0F);
                entity.removeAllEffects();
                entity.addEffect(new EffectInstance(Effects.REGENERATION, 900, 1));
                entity.addEffect(new EffectInstance(Effects.ABSORPTION, 100, 1));
                entity.level.broadcastEntityEvent(entity, (byte) 35);
            } else {
                entity.die(DamageSource.MAGIC);
            }
        }
    }

    private static boolean isNeedlerImmune(String mobName) {
        boolean matched = false;
        for (String entry : SRPConfigSystems.needlerImmuneList) {
            if (mobName.equals(entry) || mobName.startsWith(entry + ":")) {
                matched = true;
                break;
            }
        }
        return SRPConfigSystems.needlerImmuneListWhite != matched;
    }

    private void effectFoster(LivingEntity entity) {
        if (entity instanceof EntityPMalleable) {
            ((EntityPMalleable) entity).increaseAllResistances();
        }
    }

    /*@Override
    @OnlyIn(Dist.CLIENT)
    public void renderInventoryEffect(EffectInstance effect, DisplayEffectsScreen<?> gui, MatrixStack mStack, int x, int y, float z) {
        Minecraft.getInstance().getTextureManager().bind(this.icon);
        AbstractGui.blit(mStack, x + 6, y + 7, 0.0F, 0.0F, 18, 18, 18, 18);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void renderHUDEffect(EffectInstance effect, AbstractGui gui, MatrixStack mStack, int x, int y, float z, float alpha) {
        Minecraft.getInstance().getTextureManager().bind(this.icon);
        AbstractGui.blit(mStack, x + 3, y + 3, 0.0F, 0.0F, 18, 18, 18, 18);
    }*/
}
