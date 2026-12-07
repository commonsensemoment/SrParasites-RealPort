package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityCanSummon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrol;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIII;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.AxisAlignedBB;

public class EntityAIVenkrolSummon extends Goal {
    private final EntityPStationaryArchitect parentEntity;
    private int attackTimer = 0;
    private int limit = 0;
    private int sLimit;
    private int sCooldown;
    private int sStage;
    private boolean locked;
    private boolean counted;
    private boolean flag;
    private int extraV;
    private double extraM;
    private int totalV;
    private double totalM;

    public EntityAIVenkrolSummon(EntityPStationaryArchitect venkrol, int limit, int cooldown, int stage, int CAV, double CAM) {
        this.parentEntity = venkrol;
        this.sCooldown = cooldown;
        this.sLimit = limit;
        this.sStage = stage;
        this.locked = false;
        this.flag = false;
        this.counted = false;
        if (!SRPConfigSystems.useEvolution && !SRPConfigSystems.rsIgnoreCooldownAtSpawn) {
            this.attackTimer = -this.sCooldown;
        }
        this.totalV = CAV;
        this.totalM = CAM;
    }

    @Override
    public void start() {
        this.parentEntity.setParasiteStatus(1);
    }

    @Override
    public boolean canUse() {
        return this.parentEntity.getTarget() != null;
    }

    @Override
    public void stop() {
        this.limit = 0;
        this.parentEntity.setParasiteStatus(0);
    }

    @Override
    public void tick() {
        if (this.locked) {
            --this.attackTimer;
            if (-200 >= this.attackTimer) {
                this.locked = false;
                this.attackTimer = -this.sCooldown;
            }
        } else if (this.parentEntity.getTarget() == null) {
            if (this.attackTimer > 0) {
                --this.attackTimer;
            }
        } else if (!this.parentEntity.getTarget().isAlive()) {
            if (this.attackTimer > 0) {
                --this.attackTimer;
            }
        } else {
            LivingEntity target = this.parentEntity.getTarget();
            if (this.parentEntity.canSee(target)) {
                ++this.attackTimer;
                this.parentEntity.level.broadcastEntityEvent(this.parentEntity, (byte) 12);
                if (this.attackTimer % 20 == 0 && this.attackTimer > 0) {
                    if (this.attackTimer == 20) {
                        this.extraV = this.countNeraby(this.parentEntity.getId());
                        this.extraM = Math.floor((double) this.extraV * this.totalM);
                        this.flag = this.extraV >= this.totalV;
                        this.setNearbyNonConted(this.parentEntity.getId());
                        EntityCanSummon parent = this.parentEntity;
                        parent.checkID();
                    }

                    EntityCanSummon parent = this.parentEntity;
                    parent.checkID();
                    if (parent.getTotalParasites() > parent.getActualParasites() && this.sLimit > this.limit) {
                        if (this.sStage == 4) {
                            if (ParasiteEventEntity.SummonM(this.parentEntity, SRPAttributes.VENKROLSIV_MOBTABLEG, 7, this.parentEntity.getX(), this.parentEntity.getY(), this.parentEntity.getZ(), this.parentEntity.getTarget(), false)) {
                                if (this.flag) {
                                    this.setNerabyLocked(this.parentEntity.getId());
                                }
                                ++this.limit;
                            }
                        } else {
                            String[] ground = SRPAttributes.VENKROL_MOBTABLEG;
                            String[] air = null;
                            switch (this.sStage) {
                                case 2:
                                    ground = SRPAttributes.VENKROLSII_MOBTABLEG;
                                    air = SRPAttributes.VENKROLSII_MOBTABLEA;
                                    break;
                                case 3:
                                    ground = SRPAttributes.VENKROLSIII_MOBTABLEG;
                                    air = SRPAttributes.VENKROLSIII_MOBTABLEA;
                            }

                            if (ParasiteEventEntity.spawnBiomassFromBeckon(this.parentEntity, this.sStage, target, true, ground, air)) {
                                if (this.flag) {
                                    this.setNerabyLocked(this.parentEntity.getId());
                                }
                                ++this.limit;
                                int j = this.parentEntity.getActualT();
                                ++j;
                                this.parentEntity.setActualT(j);
                            }
                        }
                    }

                    if (this.limit >= this.sLimit) {
                        if (this.flag) {
                            if (this.extraM > 0.0D && this.attackTimer > this.sLimit * 20) {
                                if (this.sStage == 4) {
                                    if (ParasiteEventEntity.SummonM(this.parentEntity, SRPAttributes.VENKROLSIV_MOBTABLEG, 5, this.parentEntity.getX(), this.parentEntity.getY(), this.parentEntity.getZ(), this.parentEntity.getTarget(), false)) {
                                        --this.extraM;
                                    }
                                } else {
                                    String[] ground = SRPAttributes.VENKROL_MOBTABLEG;
                                    String[] air = null;
                                    switch (this.sStage) {
                                        case 2:
                                            ground = SRPAttributes.VENKROLSII_MOBTABLEG;
                                            air = SRPAttributes.VENKROLSII_MOBTABLEA;
                                            break;
                                        case 3:
                                            ground = SRPAttributes.VENKROLSIII_MOBTABLEG;
                                            air = SRPAttributes.VENKROLSIII_MOBTABLEA;
                                    }

                                    if (ParasiteEventEntity.spawnBiomassFromBeckon(this.parentEntity, this.sStage, target, true, ground, air)) {
                                        --this.extraM;
                                    }
                                }
                            } else if (0.0D >= this.extraM) {
                                this.extraM = 0.0D;
                                this.flag = false;
                                this.attackTimer = -this.sCooldown;
                                this.setNearbyFree(this.parentEntity.getId());
                                this.limit = 0;
                            }
                        } else {
                            this.attackTimer = -this.sCooldown;
                            this.setNearbyFree(this.parentEntity.getId());
                            this.limit = 0;
                        }
                    }
                }
            } else if (this.attackTimer > 0) {
                --this.attackTimer;
            }
        }
    }

    private double getScanRadius() {
        ModifiableAttributeInstance attr = this.parentEntity.getAttribute(Attributes.FOLLOW_RANGE);
        return (attr != null ? attr.getBaseValue() : 32.0D) + 5.0D;
    }

    public void setNerabyLocked(int id) {
        AxisAlignedBB box = (new AxisAlignedBB(this.parentEntity.getX(), this.parentEntity.getY(), this.parentEntity.getZ(), this.parentEntity.getX() + 1.0D, this.parentEntity.getY() + 1.0D, this.parentEntity.getZ() + 1.0D)).inflate(this.getScanRadius());
        switch (this.sStage) {
            case 1:
                for (EntityVenkrol mob : this.parentEntity.level.getEntitiesOfClass(EntityVenkrol.class, box)) {
                    if (mob.getId() != id && mob.isAlive() && !mob.summonV.getLocker() && mob.canSee(this.parentEntity)) {
                        mob.summonV.setlocker(true);
                        mob.summonV.setNerabyLocked(id);
                    }
                }
                break;
            case 2:
                for (EntityVenkrolSII mob : this.parentEntity.level.getEntitiesOfClass(EntityVenkrolSII.class, box)) {
                    if (mob.getId() != id && mob.isAlive() && !mob.summonV.getLocker() && mob.canSee(this.parentEntity)) {
                        mob.summonV.setlocker(true);
                        mob.summonV.setNerabyLocked(id);
                    }
                }
                break;
            case 3:
                for (EntityVenkrolSIII mob : this.parentEntity.level.getEntitiesOfClass(EntityVenkrolSIII.class, box)) {
                    if (mob.getId() != id && mob.isAlive() && !mob.summonV.getLocker() && mob.canSee(this.parentEntity)) {
                        mob.summonV.setlocker(true);
                        mob.summonV.setNerabyLocked(id);
                    }
                }
                break;
        }
    }
    public void setNearbyFree(int id) {
        AxisAlignedBB box = (new AxisAlignedBB(this.parentEntity.getX(), this.parentEntity.getY(), this.parentEntity.getZ(), this.parentEntity.getX() + 1.0D, this.parentEntity.getY() + 1.0D, this.parentEntity.getZ() + 1.0D)).inflate(this.getScanRadius());
        switch (this.sStage) {
            case 1:
                for (EntityVenkrol mob : this.parentEntity.level.getEntitiesOfClass(EntityVenkrol.class, box)) {
                    if (mob.getId() != id && mob.isAlive() && mob.summonV.getLocker() && mob.canSee(this.parentEntity)) {
                        mob.summonV.setlocker(false);
                        mob.summonV.setCooldownZero(-this.sCooldown);
                        mob.summonV.setNearbyFree(id);
                    }
                }
                break;
            case 2:
                for (EntityVenkrolSII mob : this.parentEntity.level.getEntitiesOfClass(EntityVenkrolSII.class, box)) {
                    if (mob.getId() != id && mob.isAlive() && mob.summonV.getLocker() && mob.canSee(this.parentEntity)) {
                        mob.summonV.setlocker(false);
                        mob.summonV.setCooldownZero(-this.sCooldown);
                        mob.summonV.setNearbyFree(id);
                    }
                }
                break;
            case 3:
                for (EntityVenkrolSIII mob : this.parentEntity.level.getEntitiesOfClass(EntityVenkrolSIII.class, box)) {
                    if (mob.getId() != id && mob.isAlive() && mob.summonV.getLocker() && mob.canSee(this.parentEntity)) {
                        mob.summonV.setlocker(false);
                        mob.summonV.setCooldownZero(-this.sCooldown);
                        mob.summonV.setNearbyFree(id);
                    }
                }
                break;
        }
    }
    public void setCooldownZero(int in) {
        this.attackTimer = in;
    }
    public void setlocker(boolean in) {
        if (in) {
            this.attackTimer = -1;
        }
        this.locked = in;
    }
    public boolean getLocker() {
        return this.locked;
    }
    public int countNeraby(int id) {
        int count = 1;
        AxisAlignedBB box = (new AxisAlignedBB(this.parentEntity.getX(), this.parentEntity.getY(), this.parentEntity.getZ(), this.parentEntity.getX() + 1.0D, this.parentEntity.getY() + 1.0D, this.parentEntity.getZ() + 1.0D)).inflate(this.getScanRadius());
        switch (this.sStage) {
            case 1:
                for (EntityVenkrol mob : this.parentEntity.level.getEntitiesOfClass(EntityVenkrol.class, box)) {
                    if (mob.getId() != id && mob.isAlive() && mob.canSee(this.parentEntity) && !mob.summonV.getCounted()) {
                        mob.summonV.setCounted(true);
                        count += mob.summonV.countNeraby(id);
                    }
                }
                break;
            case 2:
                for (EntityVenkrolSII mob : this.parentEntity.level.getEntitiesOfClass(EntityVenkrolSII.class, box)) {
                    if (mob.getId() != id && mob.isAlive() && mob.canSee(this.parentEntity) && !mob.summonV.getCounted()) {
                        mob.summonV.setCounted(true);
                        count += mob.summonV.countNeraby(id);
                    }
                }
                break;
            case 3:
                for (EntityVenkrolSIII mob : this.parentEntity.level.getEntitiesOfClass(EntityVenkrolSIII.class, box)) {
                    if (mob.getId() != id && mob.isAlive() && mob.canSee(this.parentEntity) && !mob.summonV.getCounted()) {
                        mob.summonV.setCounted(true);
                        count += mob.summonV.countNeraby(id);
                    }
                }
                break;
        }
        return count;
    }
    public void setNearbyNonConted(int id) {
        AxisAlignedBB box = (new AxisAlignedBB(this.parentEntity.getX(), this.parentEntity.getY(), this.parentEntity.getZ(), this.parentEntity.getX() + 1.0D, this.parentEntity.getY() + 1.0D, this.parentEntity.getZ() + 1.0D)).inflate(this.getScanRadius());
        switch (this.sStage) {
            case 1:
                for (EntityVenkrol mob : this.parentEntity.level.getEntitiesOfClass(EntityVenkrol.class, box)) {
                    if (mob.getId() != id && mob.isAlive() && mob.summonV.getCounted() && mob.canSee(this.parentEntity)) {
                        mob.summonV.setCounted(false);
                        mob.summonV.setNearbyNonConted(id);
                    }
                }
                break;
            case 2:
                for (EntityVenkrolSII mob : this.parentEntity.level.getEntitiesOfClass(EntityVenkrolSII.class, box)) {
                    if (mob.getId() != id && mob.isAlive() && mob.summonV.getCounted() && mob.canSee(this.parentEntity)) {
                        mob.summonV.setCounted(false);
                        mob.summonV.setNearbyNonConted(id);
                    }
                }
                break;
            case 3:
                for (EntityVenkrolSIII mob : this.parentEntity.level.getEntitiesOfClass(EntityVenkrolSIII.class, box)) {
                    if (mob.getId() != id && mob.isAlive() && mob.summonV.getCounted() && mob.canSee(this.parentEntity)) {
                        mob.summonV.setCounted(false);
                        mob.summonV.setNearbyNonConted(id);
                    }
                }
                break;
        }
    }
    public void setCounted(boolean in) {
        this.counted = in;
    }
    public boolean getCounted() {
        return this.counted;
    }
}