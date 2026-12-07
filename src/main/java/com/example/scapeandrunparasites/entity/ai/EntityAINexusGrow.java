package com.example.scapeandrunparasites.entity.ai;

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
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.Random;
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
        this.tickss = 20.0D;
        this.type = 1;
        this.venkrolCurrentStage = (byte) CURRENTstage;
        this.canGrow = true;
        this.dimLock = -1;

        for (int i = 0; SRPConfigSystems.maximumStageList.length > i; ++i) {
            String[] here = SRPConfigSystems.maximumStageList[i].split(";");
            if (here[0].length() != 0) {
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

    @Override
    public boolean canUse() {
        if (this.parent.canChangeVariant) {
            return true;
        } else {
            --this.tickss;
            if (0.0D > this.tickss) {
                this.tickss = 20.0D;
                this.checkPhase();
                return this.canGrow;
            } else {
                return false;
            }
        }
    }

    @Override
    public void stop() {
    }

    @Override
    public void tick() {
        if (this.venkrolCurrentStage == 3 && SRPBiomes.BIOME_PARASITE_KEY.location().equals(this.parent.level.getBiome(this.parent.blockPosition()).getRegistryName())) {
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
        if (this.dimLock >= this.venkrolCurrentStage + 1) {
            this.canGrow = false;
        } else if (SRPConfigSystems.useEvolution) {
            Random rand = new Random();
            switch (SRPSaveData.get(this.parent.level).getEvolutionPhase(SRPSaveData.getDimId(this.parent.level))) {
                case -1:
                case 0:
                    this.canGrow = false;
                    break;
                case 1:
                    this.canGrow = !this.checkStagePenalty(rand, SRPConfigSystems.beckonStageIGrowPenaltyOne, SRPConfigSystems.beckonStageIIGrowPenaltyOne, SRPConfigSystems.beckonStageIIIGrowPenaltyOne);
                    break;
                case 2:
                    this.canGrow = !this.checkStagePenalty(rand, SRPConfigSystems.beckonStageIGrowPenaltyTwo, SRPConfigSystems.beckonStageIIGrowPenaltyTwo, SRPConfigSystems.beckonStageIIIGrowPenaltyTwo);
                    break;
                case 3:
                    this.canGrow = !this.checkStagePenalty(rand, SRPConfigSystems.beckonStageIGrowPenaltyThree, SRPConfigSystems.beckonStageIIGrowPenaltyThree, SRPConfigSystems.beckonStageIIIGrowPenaltyThree);
                    break;
                case 4:
                    this.canGrow = !this.checkStagePenalty(rand, SRPConfigSystems.beckonStageIGrowPenaltyFour, SRPConfigSystems.beckonStageIIGrowPenaltyFour, SRPConfigSystems.beckonStageIIIGrowPenaltyFour);
                    break;
                case 5:
                    this.canGrow = !this.checkStagePenalty(rand, SRPConfigSystems.beckonStageIGrowPenaltyFive, SRPConfigSystems.beckonStageIIGrowPenaltyFive, SRPConfigSystems.beckonStageIIIGrowPenaltyFive);
                    break;
                case 6:
                    this.canGrow = !this.checkStagePenalty(rand, SRPConfigSystems.beckonStageIGrowPenaltySix, SRPConfigSystems.beckonStageIIGrowPenaltySix, SRPConfigSystems.beckonStageIIIGrowPenaltySix);
                    break;
                case 7:
                    this.canGrow = !this.checkStagePenalty(rand, SRPConfigSystems.beckonStageIGrowPenaltySeven, SRPConfigSystems.beckonStageIIGrowPenaltySeven, SRPConfigSystems.beckonStageIIIGrowPenaltySeven);
                    break;
                case 8:
                    this.canGrow = !this.checkStagePenalty(rand, SRPConfigSystems.beckonStageIGrowPenaltyEight, SRPConfigSystems.beckonStageIIGrowPenaltyEight, SRPConfigSystems.beckonStageIIIGrowPenaltyEight);
                    break;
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
                out.setRSSpawned(this.parent.getRSSpawned());
                out.cannotDespawn(this.parent.isPersistenceRequired());
                ParasiteEventEntity.spawnNext(this.parent, out, true, false);
                if (SRPConfigSystems.rsSounds) {
                    this.parent.playSound(SRPSounds.VENKROLSII.get(), 10.0F, 1.0F);
                }
            } else if (this.venkrolCurrentStage == 2) {
                EntityVenkrolSIII out = new EntityVenkrolSIII(this.parent.level);
                out.setRSSpawned(this.parent.getRSSpawned());
                out.cannotDespawn(this.parent.isPersistenceRequired());
                ParasiteEventEntity.spawnNext(this.parent, out, true, false);
                if (SRPConfigSystems.rsSounds) {
                    this.parent.playSound(SRPSounds.VENKROLSIII.get(), 9.0F, 1.0F);
                }
            } else if (this.venkrolCurrentStage == 3) {
                if (ParasiteEventWorld.canBiomeStillExist(this.parent.level, this.parent.blockPosition(), false) >= 1) {
                    this.tickss = 20000.0D;
                    return;
                }
                EntityVenkrolSIV out = new EntityVenkrolSIV(this.parent.level);
                out.setRSSpawned(this.parent.getRSSpawned());
                out.cannotDespawn(this.parent.isPersistenceRequired());
                ParasiteEventEntity.spawnNext(this.parent, out, true, false);
                if (SRPConfigSystems.rsSounds) {
                    this.parent.playSound(SRPSounds.VENKROLSIV.get(), 10.0F, 1.0F);
                }
            }
        }
    }

    private void upgradeD() {
        if (ParasiteEventEntity.canSpawnNext) {
            if (this.venkrolCurrentStage == 1) {
                EntityDodSII out = new EntityDodSII(this.parent.level);
                out.setRSSpawned(this.parent.getRSSpawned());
                out.cannotDespawn(this.parent.isPersistenceRequired());
                ParasiteEventEntity.spawnNext(this.parent, out, true, false);
                if (SRPConfigSystems.rsSounds) {
                    this.parent.playSound(SRPSounds.DODSII.get(), 10.0F, 1.0F);
                }
            } else if (this.venkrolCurrentStage == 2) {
                EntityDodSIII out = new EntityDodSIII(this.parent.level);
                out.setRSSpawned(this.parent.getRSSpawned());
                out.cannotDespawn(this.parent.isPersistenceRequired());
                ParasiteEventEntity.spawnNext(this.parent, out, true, false);
                if (SRPConfigSystems.rsSounds) {
                    this.parent.playSound(SRPSounds.DODSIII.get(), 9.0F, 1.0F);
                }
            } else if (this.venkrolCurrentStage == 3) {
                if (ParasiteEventWorld.rangeOfColony(this.parent.level, this.parent.blockPosition(), true) != null) {
                    this.tickss = 20000.0D;
                    return;
                }
                EntityDodSIV out = new EntityDodSIV(this.parent.level);
                out.setRSSpawned(this.parent.getRSSpawned());
                out.cannotDespawn(this.parent.isPersistenceRequired());
                ParasiteEventEntity.spawnNext(this.parent, out, true, false);
                if (SRPConfigSystems.rsSounds) {
                    this.parent.playSound(SRPSounds.DODSIV.get(), 10.0F, 1.0F);
                }
            }
        }
    }
    private void upgradeL() {
        if (ParasiteEventEntity.canSpawnNext) {
            if (this.venkrolCurrentStage == 1) {
                EntityLeemSII out = new EntityLeemSII(this.parent.level);
                out.setRSSpawned(this.parent.getRSSpawned());
                out.cannotDespawn(this.parent.isPersistenceRequired());
                ParasiteEventEntity.spawnNext(this.parent, out, true, false);
                if (SRPConfigSystems.rsSounds) {
                    this.parent.playSound(SRPSounds.DODSII.get(), 10.0F, 1.0F);
                }
            } else if (this.venkrolCurrentStage == 2) {
                EntityLeemSIII out = new EntityLeemSIII(this.parent.level);
                out.setRSSpawned(this.parent.getRSSpawned());
                out.cannotDespawn(this.parent.isPersistenceRequired());
                ParasiteEventEntity.spawnNext(this.parent, out, true, false);
                if (SRPConfigSystems.rsSounds) {
                    this.parent.playSound(SRPSounds.DODSIII.get(), 9.0F, 1.0F);
                }
            } else if (this.venkrolCurrentStage == 3) {
                EntityLeemSIV out = new EntityLeemSIV(this.parent.level);
                out.setRSSpawned(this.parent.getRSSpawned());
                out.cannotDespawn(this.parent.isPersistenceRequired());
                ParasiteEventEntity.spawnNext(this.parent, out, true, false);
                if (SRPConfigSystems.rsSounds) {
                    this.parent.playSound(SRPSounds.DODSIV.get(), 10.0F, 1.0F);
                }
            }
        }
    }
}