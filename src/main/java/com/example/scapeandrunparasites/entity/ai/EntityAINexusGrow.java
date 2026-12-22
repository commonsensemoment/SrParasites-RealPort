package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityPRooter;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSIII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSIV;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSIII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSIV;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIV;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.biome.BiomeParasiteBase;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;

public class EntityAINexusGrow extends Goal {
    private final EntityPStationaryArchitect parent;
    private byte venkrolCurrentStage;
    private double tickss;
    private byte type;
    private boolean canGrow;
    private int dimLock;

   public EntityAINexusGrow(EntityPStationaryArchitect venkrol, int CURRENTstage) {
      this.parent = venkrol;
      this.tickss = (double)20.0F;
      this.type = 1;
      this.venkrolCurrentStage = (byte)CURRENTstage;
      this.canGrow = true;
      this.dimLock = -1;
      String[] here = new String[2];

      for(int i = 0; i < SRPConfigSystems.maximumStageList.length; ++i) {
         here = SRPConfigSystems.maximumStageList[i].split(";");
         if (!here[0].isEmpty()) {
            int dimension = Integer.parseInt(here[0]);
            if (dimension == SRPSaveData.getDimId(this.parent.level)) {
               this.dimLock = Integer.parseInt(here[1]);
            }
         }
      }

   }

    public EntityAINexusGrow(EntityPStationaryArchitect venkrol, int CURRENTstage, byte in) {
        this(venkrol, CURRENTstage);
        this.type = in;
    }

   public boolean canUse() {
      if (this.parent.canChangeVariant) {
         return true;
      } else {
         --this.tickss;
         if (this.tickss < (double)0.0F) {
            this.tickss = (double)20.0F;
            this.checkPhase();
            this.spawnLeem();
            return this.canGrow;
         } else {
            return false;
         }
      }
   }

    @Override
    public void stop() {
    }

   private void spawnLeem() {
      if (SRPConfigSystems.evolutionNests >= this.parent.getPhaseCreated() || SRPConfigSystems.deveNestsUse >= this.parent.getLevelCreated()) {
         if (!(this.parent.level.random.nextDouble() >= 0.02)) {
            if ((this.venkrolCurrentStage == 3 || this.venkrolCurrentStage == 2) && this.type != 3) {
               List<Entity> serverList = this.parent.level.field_72996_f;
               int count = 0;

               for(int x = 0; x < serverList.size(); ++x) {
                  if (serverList.get(x) instanceof EntityPRooter) {
                     ++count;
                     if (count > SRPConfig.nexusLeemCap || this.parent.distanceToSqr((Entity)serverList.get(x)) < (double)(SRPConfig.nexusLeemDis * SRPConfig.nexusLeemDis)) {
                        return;
                     }
                  }
               }

               if (ParasiteSummon.SummonM(this.parent, new String[]{"srparasites:rooter_si;1;0"}, 12, 20, (LivingEntity)null) && SRPConfigSystems.rsSounds) {
                  if (SRPConfigSystems.disloGrowlNoise) {
                     if (SRPSaveData.get(this.parent.level).getCurrentCode(SRPSaveData.getDimId(this.parent.level), 15) == 0) {
                        this.parent.playSound(SRPSounds.LEEMSI.get(), 4.0F, 1.0F);
                     }
                  } else {
                     this.parent.playSound(SRPSounds.LEEMSI.get(), 4.0F, 1.0F);
                  }
               }
            }

         }
      }
   }

    @Override
    public void tick() {
      if (this.venkrolCurrentStage == 3 && this.parent.level.getBiome(this.parent.blockPosition()) instanceof BiomeParasiteBase) {
            this.tickss = 20000.0D;
        } else {
            int j = this.parent.getActualT();
            ++j;
            this.parent.setActualT(j);
            if (j > this.parent.neededTime) {
                this.parent.setConvert(false);
                switch (this.type) {
                    case 1:
                        this.upgradeV();
                        break;
                    case 2:
                        this.upgradeD();
                        break;
                    case 3:
                        this.upgradeL();
                        break;
                }
            }
        }
    }

   private void checkPhase() {
      if (!this.parent.level.isClientSide) {
         if (this.dimLock >= this.venkrolCurrentStage + 1) {
            this.canGrow = false;
         } else {
            if (SRPConfigSystems.useEvolution) {
               Random rand = new Random();
               switch (SRPSaveData.get(this.parent.level).getEvolutionPhase(SRPSaveData.getDimId(this.parent.level))) {
                  case -1:
                  case 0:
                     this.canGrow = false;
                     break;
                  case 1:
                     switch (this.venkrolCurrentStage) {
                        case 1:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIGrowPenaltyOne);
                           return;
                        case 2:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIGrowPenaltyOne);
                           return;
                        case 3:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIIGrowPenaltyOne);
                           return;
                        default:
                           return;
                     }
                  case 2:
                     switch (this.venkrolCurrentStage) {
                        case 1:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIGrowPenaltyTwo);
                           return;
                        case 2:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIGrowPenaltyTwo);
                           return;
                        case 3:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIIGrowPenaltyTwo);
                           return;
                        default:
                           return;
                     }
                  case 3:
                     switch (this.venkrolCurrentStage) {
                        case 1:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIGrowPenaltyThree);
                           return;
                        case 2:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIGrowPenaltyThree);
                           return;
                        case 3:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIIGrowPenaltyThree);
                           return;
                        default:
                           return;
                     }
                  case 4:
                     switch (this.venkrolCurrentStage) {
                        case 1:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIGrowPenaltyFour);
                           return;
                        case 2:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIGrowPenaltyFour);
                           return;
                        case 3:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIIGrowPenaltyFour);
                           return;
                        default:
                           return;
                     }
                  case 5:
                     switch (this.venkrolCurrentStage) {
                        case 1:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIGrowPenaltyFive);
                           return;
                        case 2:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIGrowPenaltyFive);
                           return;
                        case 3:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIIGrowPenaltyFive);
                           return;
                        default:
                           return;
                     }
                  case 6:
                     switch (this.venkrolCurrentStage) {
                        case 1:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIGrowPenaltySix);
                           return;
                        case 2:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIGrowPenaltySix);
                           return;
                        case 3:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIIGrowPenaltySix);
                           return;
                        default:
                           return;
                     }
                  case 7:
                     switch (this.venkrolCurrentStage) {
                        case 1:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIGrowPenaltySeven);
                           return;
                        case 2:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIGrowPenaltySeven);
                           return;
                        case 3:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIIGrowPenaltySeven);
                           return;
                        default:
                           return;
                     }
                  case 8:
                     switch (this.venkrolCurrentStage) {
                        case 1:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIGrowPenaltyEight);
                           return;
                        case 2:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIGrowPenaltyEight);
                           return;
                        case 3:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIIGrowPenaltyEight);
                           return;
                        default:
                           return;
                     }
                  case 9:
                     switch (this.venkrolCurrentStage) {
                        case 1:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIGrowPenaltyNine);
                           return;
                        case 2:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIGrowPenaltyNine);
                           return;
                        case 3:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIIGrowPenaltyNine);
                           return;
                        default:
                           return;
                     }
                  case 10:
                     switch (this.venkrolCurrentStage) {
                        case 1:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIGrowPenaltyTen);
                           break;
                        case 2:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIGrowPenaltyTen);
                           break;
                        case 3:
                           this.canGrow = !(rand.nextDouble() < SRPConfigSystems.beckonStageIIIGrowPenaltyTen);
                     }
               }
            }

         }
      }
   }

    private boolean checkStagePenalty(Random rand, double p1, double p2, double p3) {
        switch (this.venkrolCurrentStage) {
            case 1:
                return p1 > rand.nextDouble();
            case 2:
                return p2 > rand.nextDouble();
            case 3:
                return p3 > rand.nextDouble();
            default:
                return false;
        }
    }

   private void upgradeV() {
      if (ParasiteEventEntity.canSpawnNext) {
         if (this.venkrolCurrentStage == 1) {
            EntityVenkrolSII out = new EntityVenkrolSII(this.parent.level);
            out.cannotDespawn(this.parent.isPersistenceRequired());
            ParasiteEventEntity.spawnNext(this.parent, out, true, false);
            if (SRPConfigSystems.rsSounds) {
               if (SRPConfigSystems.disloWalkNoise && SRPSaveData.get(this.parent.level).getCurrentCode(SRPSaveData.getDimId(this.parent.level), 16) >= 1) {
                  return;
               }

               this.parent.playSound(SRPSounds.VENKROLSII.get(), 10.0F, 1.0F);
               if (SRPConfig.nexusStructures && this.parent.level.random.nextDouble() < (double)0.5F) {
                  this.parent.generateStructure();
               }
            }
         } else if (this.venkrolCurrentStage == 2) {
            EntityVenkrolSIII out = new EntityVenkrolSIII(this.parent.level);
            out.cannotDespawn(this.parent.isPersistenceRequired());
            ParasiteEventEntity.spawnNext(this.parent, out, true, false);
            if (SRPConfigSystems.rsSounds) {
               if (SRPConfigSystems.disloWalkNoise && SRPSaveData.get(this.parent.level).getCurrentCode(SRPSaveData.getDimId(this.parent.level), 16) >= 1) {
                  return;
               }

               this.parent.playSound(SRPSounds.VENKROLSIII.get(), 9.0F, 1.0F);
            }
         } else if (this.venkrolCurrentStage == 3) {
            if (SRPConfigSystems.useEvolution) {
               SRPSaveData dataS = SRPSaveData.get(this.parent.level);
               if (dataS.getEvolutionPhase(SRPSaveData.getDimId(this.parent.level)) < SRPConfigSystems.evolutionNodeUnlock && dataS.getDeveLevel() < SRPConfigSystems.deveNodesUse) {
                  this.tickss = (double)20000.0F;
                  return;
               }
            }

            if (ParasiteEventWorld.canBiomeStillExist(this.parent.level, this.parent.blockPosition(), false) >= 1) {
               this.tickss = (double)20000.0F;
               return;
            }

            EntityVenkrolSIV out = new EntityVenkrolSIV(this.parent.level);
            out.cannotDespawn(this.parent.isPersistenceRequired());
            ParasiteEventEntity.spawnNext(this.parent, out, true, false);
            if (SRPConfigSystems.rsSounds) {
               if (SRPConfigSystems.disloWalkNoise && SRPSaveData.get(this.parent.level).getCurrentCode(SRPSaveData.getDimId(this.parent.level), 16) >= 1) {
                  return;
               }

               this.parent.playSound(SRPSounds.VENKROLSIV.get(), 10.0F, 1.0F);
            }
         }

      }
   }

   private void upgradeD() {
      if (ParasiteEventEntity.canSpawnNext) {
         if (this.venkrolCurrentStage == 1) {
            EntityDodSII out = new EntityDodSII(this.parent.level);
            out.cannotDespawn(this.parent.isPersistenceRequired());
            ParasiteEventEntity.spawnNext(this.parent, out, true, false);
            if (SRPConfigSystems.rsSounds) {
               if (SRPConfigSystems.disloWalkNoise && SRPSaveData.get(this.parent.level).getCurrentCode(SRPSaveData.getDimId(this.parent.level), 16) >= 1) {
                  return;
               }

               this.parent.playSound(SRPSounds.DODSII.get(), 10.0F, 1.0F);
               if (SRPConfig.nexusStructures && this.parent.level.random.nextDouble() < 0.3) {
                  this.parent.generateStructure();
               }
            }
         } else if (this.venkrolCurrentStage == 2) {
            EntityDodSIII out = new EntityDodSIII(this.parent.level);
            out.cannotDespawn(this.parent.isPersistenceRequired());
            ParasiteEventEntity.spawnNext(this.parent, out, true, false);
            if (SRPConfigSystems.rsSounds) {
               if (SRPConfigSystems.disloWalkNoise && SRPSaveData.get(this.parent.level).getCurrentCode(SRPSaveData.getDimId(this.parent.level), 16) >= 1) {
                  return;
               }

               this.parent.playSound(SRPSounds.DODSIII.get(), 9.0F, 1.0F);
            }
         } else if (this.venkrolCurrentStage == 3) {
            if (SRPConfigSystems.useEvolution) {
               SRPSaveData dataS = SRPSaveData.get(this.parent.level);
               if (dataS.getEvolutionPhase(SRPSaveData.getDimId(this.parent.level)) < SRPConfigSystems.evolutionColonyUnlock && dataS.getDeveLevel() < SRPConfigSystems.deveColoniesUse) {
                  this.tickss = (double)20000.0F;
                  return;
               }
            }

            if (ParasiteEventWorld.rangeOfColony(this.parent.level, this.parent.blockPosition(), true) != null) {
               this.tickss = (double)20000.0F;
               return;
            }

            EntityDodSIV out = new EntityDodSIV(this.parent.level);
            out.cannotDespawn(this.parent.isPersistenceRequired());
            ParasiteEventEntity.spawnNext(this.parent, out, true, false);
            if (SRPConfigSystems.rsSounds) {
               if (SRPConfigSystems.disloWalkNoise && SRPSaveData.get(this.parent.level).getCurrentCode(SRPSaveData.getDimId(this.parent.level), 16) >= 1) {
                  return;
               }

               this.parent.playSound(SRPSounds.DODSIV.get(), 10.0F, 1.0F);
            }
         }

      }
   }

   private void upgradeL() {
      if (ParasiteEventEntity.canSpawnNext) {
         if (this.venkrolCurrentStage == 1) {
            EntityLeemSII out = new EntityLeemSII(this.parent.level);
            out.cannotDespawn(this.parent.isPersistenceRequired());
            ParasiteEventEntity.spawnNext(this.parent, out, true, false);
            if (SRPConfigSystems.rsSounds) {
               if (SRPConfigSystems.disloWalkNoise && SRPSaveData.get(this.parent.level).getCurrentCode(SRPSaveData.getDimId(this.parent.level), 16) >= 1) {
                  return;
               }

               this.parent.playSound(SRPSounds.LEEMSII.get(), 10.0F, 1.0F);
               if (SRPConfig.nexusStructures && this.parent.level.random.nextDouble() < 0.3) {
                  this.parent.generateStructure();
               }
            }
         } else if (this.venkrolCurrentStage == 2) {
            EntityLeemSIII out = new EntityLeemSIII(this.parent.level);
            out.cannotDespawn(this.parent.isPersistenceRequired());
            ParasiteEventEntity.spawnNext(this.parent, out, true, false);
            if (SRPConfigSystems.rsSounds) {
               if (SRPConfigSystems.disloWalkNoise && SRPSaveData.get(this.parent.level).getCurrentCode(SRPSaveData.getDimId(this.parent.level), 16) >= 1) {
                  return;
               }

               this.parent.playSound(SRPSounds.LEEMSIII.get(), 9.0F, 1.0F);
            }
         } else if (this.venkrolCurrentStage == 3) {
            if (SRPConfigSystems.useEvolution) {
               SRPSaveData dataS = SRPSaveData.get(this.parent.level);
               if (dataS.getEvolutionPhase(SRPSaveData.getDimId(this.parent.level)) < SRPConfigSystems.evolutionHives && dataS.getDeveLevel() < SRPConfigSystems.deveHivesUse) {
                  this.tickss = (double)20000.0F;
                  return;
               }
            }

            EntityLeemSIV out = new EntityLeemSIV(this.parent.level);
            out.cannotDespawn(this.parent.isPersistenceRequired());
            ParasiteEventEntity.spawnNext(this.parent, out, true, false);
            if (SRPConfigSystems.rsSounds) {
               if (SRPConfigSystems.disloWalkNoise && SRPSaveData.get(this.parent.level).getCurrentCode(SRPSaveData.getDimId(this.parent.level), 16) >= 1) {
                  return;
               }

               this.parent.playSound(SRPSounds.LEEMSIV.get(), 10.0F, 1.0F);
            }
         }

      }
   }
}