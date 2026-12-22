package com.example.scapeandrunparasites.potion;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.item.ItemInfestedBonemeal;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;

public class PotionCOTH extends SRPEffectBase {
   public PotionCOTH(String name, boolean isBadEffectIn, int liquidColorIn, int IconIndexX, int IconIndexY) {
      super(name, isBadEffectIn, liquidColorIn, IconIndexX, IconIndexY);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level.isClientSide) {
         boolean flagPr = entity instanceof PlayerEntity;
         if (SRPConfigSystems.cothPlayer || !flagPr) {
            CompoundNBT tags = entity.getEntityData();
            if (tags.contains("srpcothimmunity") && tags.getInt("srpcothimmunity") == 0) {
               entity.removeEffect(SRPPotions.COTH_E.get());
            } else {
               boolean flag = !entity.level.isClientSide;
               boolean particle = false;
               int dur = entity.getEffect(SRPPotions.COTH_E.get()).getDuration();
               if (SRPConfigSystems.disloCOTHIgnoreAmp && amplifier <= 1 && entity.tickCount % 20 == 0 && SRPSaveData.get(entity.level).getCurrentCode(SRPSaveData.getDimId(entity.level), 0) > 0) {
                  entity.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 6666, 10));
                  if (tags.contains("srpcothimmunity") && tags.getInt("srpcothimmunity") != 0) {
                     ParasiteEventEntity.convertEntity(entity, tags, false, SRPConfigSystems.COTHVictimParasite);
                  }
               }

               if (SRPConfigSystems.COTHPopping && amplifier >= 2) {
                  if (entity instanceof PlayerEntity) {
                     PlayerEntity player = (PlayerEntity)entity;
                     if (!(player.getHealth() > 0.0F)) {
                        BlockPos pos = new BlockPos(player.getX(), player.getY() - (double)1.0F, player.getZ());
                        if (player.level.isEmptyBlock(pos)) {
                           return;
                        }

                        ItemInfestedBonemeal.boneMealEffect(player.level, pos, Direction.DOWN);
                        player.level.playSound((PlayerEntity)null, pos, SoundEvents.field_187929_hc, SoundCategory.BLOCKS, 1.0F, 1.0F);
                        player.removeEffect(SRPPotions.COTH_E.get());
                     }
                  }

               } else {
                  boolean tickFlag = entity.tickCount % 20 == 0;
                  if (amplifier == 0) {
                     if (flag) {
                        this.effectCOTHextendDuration(dur, 200, entity, amplifier, flagPr, true, true);
                     }
                  } else if (flag) {
                     if (tickFlag) {
                        this.InfectNearby(entity, SRPConfigSystems.cothAura);
                        this.effectCOTHextendDuration(dur, 200, entity, amplifier, flagPr, true, true);
                     }

                     particle = this.effectCOTHTransform(entity, dur, tickFlag, flagPr, amplifier == 1);
                  }

                  if (particle) {
                     SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(entity.getX(), entity.getY(), entity.getZ(), entity.orbHeight, entity.height, (byte)1));
                  }

               }
            }
         }
      }
   }

   private void effectCOTHextendDuration(int duration, int durationCheck, LivingEntity entity, int amplifier, boolean flagPr, boolean origin, boolean evoPoints) {
      if (duration < durationCheck) {
         int cothDur = 3600;
         amplifier = Math.min(amplifier + 1, 2);
         CompoundNBT tags = entity.getEntityData();
         if (flagPr) {
            entity.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), cothDur, amplifier, false, false));
         } else if (tags.contains("srpcothimmunity")) {
            if (tags.getInt("srpcothimmunity") != 0) {
               entity.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), cothDur, amplifier, false, false));
               if (SRPConfigWorld.originActivated && origin) {
                  ParasiteEventWorld.setOriginInHealth(entity.level, entity.blockPosition(), (int)((double)entity.getMaxHealth() * SRPConfigWorld.originCOTHMultiplier), true);
               }

               if (SRPConfigSystems.useEvolution) {
                  SRPSaveData data = SRPSaveData.get(entity.level);
                  if (evoPoints) {
                     data.setTotalKills(SRPSaveData.getDimId(entity.level), SRPConfigSystems.valueCOTH, true, entity.level, true, 52);
                  }

                  if (data.getEvolutionPhase(SRPSaveData.getDimId(entity.level)) >= SRPConfigSystems.evolutionAssimilatedDehiding) {
                     int key = tags.getInt("srpcothimmunity");
                     ++key;
                     tags.putInt("srpcothimmunity", key);
                  }
               }
            } else {
               entity.removeEffect(SRPPotions.COTH_E.get());
            }
         } else {
            entity.removeEffect(SRPPotions.COTH_E.get());
         }
      }

   }

   private boolean effectCOTHTransform(LivingEntity entity, int duration, boolean tickFlag, boolean flagPr, boolean insider) {
      if (flagPr) {
         return false;
      } else {
         boolean flagReturn = false;
         CompoundNBT tags = entity.getEntityData();
         if (tags.contains("srpcothimmunity")) {
            int key = tags.getInt("srpcothimmunity");
            if (entity.getMaxHealth() * SRPConfigSystems.cothUnhide > entity.getHealth() && entity.getHealth() > 0.0F || key > 1) {
               flagReturn = true;
               if (insider && tickFlag) {
                  ParasiteEventEntity.spawnInsider(entity, entity.level, tags);
               } else if (tickFlag) {
                  ParasiteEventEntity.convertEntity(entity, tags, false, SRPConfigSystems.COTHVictimParasite);
               }
            }
         } else {
            entity.removeEffect(SRPPotions.COTH_E.get());
         }

         return flagReturn;
      }
   }
}
