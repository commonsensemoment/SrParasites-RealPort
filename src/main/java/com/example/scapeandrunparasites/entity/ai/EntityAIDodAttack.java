package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityCanHaveBodies;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPCosmical;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPDispatcher;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPreeminent;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityDodT;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityNak;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityUnvo;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IServerWorld;

public class EntityAIDodAttack extends Goal {
    private static final EntityPredicate PLAYER_TARGET_PREDICATE = (new EntityPredicate()).allowUnseeable();
    private final EntityPDispatcher parent;
    private byte stage;
    private double tickss;
    private byte maxID;
    private int maxDodT;
    private ArrayList<Integer> resistanceI = new ArrayList<Integer>();
    float maxHardness;
    private int cooldownNak;

    public EntityAIDodAttack(EntityPDispatcher dod, int CURRENTstage, byte limit, float hardness) {
        this.parent = dod;
        this.tickss = 20.0D;
        this.stage = (byte) CURRENTstage;
        this.maxID = limit;
        this.maxDodT = CURRENTstage * 3;
        this.maxHardness = hardness;
        this.cooldownNak = 0;
    }

    @Override
    public boolean canUse() {
        --this.tickss;
        --this.cooldownNak;
        if (0.0D > this.tickss) {
            this.tickss = 80.0D;
            if (this.parent.getTarget() != null) {
                this.tickss = 10.0D;
            }
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void stop() {
    }

    @Override
    public void tick() {
        double follow = 0.0D;
        ModifiableAttributeInstance followAttr = this.parent.getAttribute(Attributes.FOLLOW_RANGE);
        double range = followAttr != null ? followAttr.getValue() : 32.0D;
        AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.parent.getX(), this.parent.getY(), this.parent.getZ(), this.parent.getX() + 1.0D, this.parent.getY() + 1.0D, this.parent.getZ() + 1.0D)).inflate(range);
        LivingEntity target = this.parent.getTarget();
        this.unhide(axisalignedbb);
        this.storePara(axisalignedbb);
        if (target == null) {
            this.findT(follow, axisalignedbb);
        } else {
            if (!this.parent.getMobList().isEmpty() && this.parent.level.random.nextInt(3) != 0) {
                int sel = this.parent.level.random.nextInt(this.stage * 2);
                if (this.parent.getMobList().size() > sel) {
                    for (int i = 0; sel >= i; ++i) {
                        this.summonTentacles(target, follow, axisalignedbb, true);
                    }
                }
            } else {
                switch (this.stage) {
                    case 1:
                    case 2:
                        this.parent.checkID();
                        if (this.parent.getTotalParasites() > this.parent.getActualParasites() && this.checkNak() && this.spawnDet(target, new EntityNak(this.parent.level), 3, 1, true)) {
                        }
                        break;
                    case 3:
                    case 4:
                        if (this.parent.level.random.nextBoolean()) {
                            this.parent.checkID();
                            if (this.parent.getTotalParasites() > this.parent.getActualParasites() && this.spawnDet(target, new EntityUnvo(this.parent.level), 6, 4, true)) {
                            }
                        } else {
                            this.parent.checkID();
                            if (this.parent.getTotalParasites() > this.parent.getActualParasites() && this.checkNak() && this.spawnDet(target, new EntityNak(this.parent.level), 3, 1, true)) {
                            }
                        }
                        break;
                }
            }

            if (!target.isAlive()) {
                this.parent.setTarget((LivingEntity) null);
            }
        }
    }

    private void findT(double follow, AxisAlignedBB axisalignedbb) {
        for (LivingEntity mob : this.parent.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
            if (mob != null) {
                if (mob instanceof PlayerEntity) {
                    if (this.canAttackPlayer((PlayerEntity) mob)) {
                        this.parent.setTarget(mob);
                        return;
                    }
                } else if (mob instanceof MobEntity
                        && !ParasiteEventEntity.checkEntity((MobEntity) mob, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite)
                        && mob != this.parent
                        && this.canTargetEntity(mob)
                        && 1024.0D > mob.distanceToSqr(this.parent)
                        && mob.isAlive()
                        && this.parent.canAttackType(mob.getType())) {
                    this.parent.setTarget(mob);
                    return;
                }
            }
        }
    }

    private boolean canTargetEntity(LivingEntity in) {
        return !(in instanceof EntityParasiteBase) && !(in instanceof AnimalEntity) && !(in instanceof CreeperEntity) && !(in instanceof WaterMobEntity);
    }

    private boolean canAttackPlayer(PlayerEntity in) {
        return in.abilities.invulnerable ? false : PLAYER_TARGET_PREDICATE.test(this.parent, in);
    }

    private void summonTentacles(LivingEntity in, double follow, AxisAlignedBB axisalignedbb, boolean dod) {
        if (this.parent.level.random.nextInt(2) == 0) {
            this.parent.checkID();
            this.checkdodts();
            if (this.maxDodT > this.resistanceI.size() || !dod) {
                if ((this.parent.getTotalParasites() > this.parent.getActualParasites() || this.parent.getMobList().size() > 0) && this.spawnDet(in, new EntityDodT(this.parent.level), 5, 3, dod)) {
                }
            }
        }
    }

    private void checkdodts() {
        for (int i = 0; this.resistanceI.size() > i; ++i) {
            Entity flag = this.parent.level.getEntity(this.resistanceI.get(i));
            if (flag == null) {
                this.resistanceI.remove(i);
                i = 0;
            } else if (flag instanceof EntityDodT) {
                EntityDodT flagg = (EntityDodT) flag;
                if (!flagg.isAlive()) {
                    this.resistanceI.remove(i);
                    i = 0;
                }
            } else {
                this.resistanceI.remove(i);
                i = 0;
            }
        }
    }

    private boolean spawnDet(LivingEntity in, EntityPStationary entityout, int max, int mini, boolean addId) {
        boolean flagN = entityout.getParasiteIDRegister() == 72;
      if (flagN) {
         List<Entity> serverList = this.parent.level.field_72996_f;
         int count = 0;

         for(int x = 0; x < serverList.size(); ++x) {
            if (serverList.get(x) instanceof EntityNak) {
               ++count;
            }
         }

         if (count >= 7) {
            entityout.remove();
            return false;
         }

         if (this.cooldownNak > 0) {
            entityout.remove();
            return false;
         }
      }

      if (entityout.getParasiteIDRegister() == 30) {
         List<Entity> serverList = this.parent.level.field_72996_f;
         int count = 0;

         for(int x = 0; x < serverList.size(); ++x) {
            if (serverList.get(x) instanceof EntityUnvo) {
               ++count;
            }
         }

         if (count >= 7) {
            return false;
         }
      }
            boolean tele = entityout.getParasiteIDRegister() == 74;
      if (tele) {
         List<Entity> serverList = this.parent.level.field_72996_f;
         int count = 0;

         for(int x = 0; x < serverList.size(); ++x) {
            if (serverList.get(x) instanceof EntityParasiteBase) {
               ++count;
            }
         }

         if (count >= SRPConfig.worldMobCap) {
            return false;
         }
      }
            if (0 >= this.parent.getMobList().size() && tele) {
                entityout.remove();
                return false;
            } else {
                Random rand = new Random();
                double x = in.getX();
                double y = in.getY();
                double z = in.getZ();
                double randomx = (double) (rand.nextInt(max) + mini);
                double randomz = (double) (rand.nextInt(max) + mini);
                if (rand.nextInt(2) == 0) {
                    randomx *= -1.0D;
                }
                if (rand.nextInt(2) == 0) {
                    randomz *= -1.0D;
                }

                int limit = 0;
                while (5 > limit) {
                    BlockPos pos = new BlockPos(x + randomx, y, z + randomz);
                    pos = ParasiteEventEntity.getFloor(this.parent.level, pos, 5);
                    if (pos != null && this.parent.level.getBlockState(pos.below()).isSolidRender(this.parent.level, pos.below())) {
                        float bHard = 0.0F;
                        boolean validFloor = true;
                        for (int depth = 1; 3 >= depth; ++depth) {
                            BlockPos checkPos = pos.below(depth);
                            BlockState state2 = this.parent.level.getBlockState(checkPos);
                            float atm = state2.getDestroySpeed(this.parent.level, checkPos);
                            if (0.0F >= atm) {
                                validFloor = false;
                                break;
                            }
                            bHard += atm;
                        }
                        if (validFloor && this.maxHardness > bHard) {
                            AxisAlignedBB axisalignedbb = (new AxisAlignedBB((double) pos.getX(), (double) pos.getY(), (double) pos.getZ(), (double) (pos.getX() + 1), (double) (pos.getY() + 1), (double) (pos.getZ() + 1))).inflate(2.0D);
                            List moblist = this.parent.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);
                            if (moblist.isEmpty()) {
                                entityout.moveTo(x + randomx, y, z + randomz, this.parent.yRot, this.parent.xRot);
                                if (this.parent.level.noCollision(entityout, entityout.getBoundingBox())) {
                                    if (this.parent.level instanceof IServerWorld) {
                                        entityout.finalizeSpawn((IServerWorld) this.parent.level, this.parent.level.getCurrentDifficultyAt(entityout.blockPosition()), SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
                                    }
                                    entityout.setTarget(in);
                                    if (tele) {
                                        this.resistanceI.add(entityout.getId());
                                        String name = this.parent.getParasiteStored();
                                        if (name == null) {
                                            entityout.remove();
                                            return false;
                                        }
                                        ((EntityDodT) entityout).setTele(name, this.stage);
                                    } else {
                                        this.parent.setActualParasites(1);
                                        this.parent.addID(entityout.getId(), 1);
                                    }
                                    entityout.setPeek(true);
                                    entityout.setBuried();
                                    if (this.parent.isOnFire()) {
                                        entityout.setSecondsOnFire(8);
                                    }
                                    this.parent.level.addFreshEntity(entityout);
                                    this.tickss = 10.0D;
                                    this.parent.level.broadcastEntityEvent(entityout, (byte) 50);
                                    if (entityout.getParasiteIDRegister() == 74) {
                                        ((EntityDodT) entityout).setFather(this.parent);
                                    } else if (flagN) {
                                        ((EntityNak) entityout).setFather(this.parent);
                                        this.cooldownNak = 40;
                                    }
                                    return true;
                                }
                            }
                        }
                    }
                    randomx = (double) (rand.nextInt(max) + mini);
                    randomz = (double) (rand.nextInt(max) + mini);
                    if (rand.nextInt(2) == 0) {
                        randomx *= -1.0D;
                    }
                    if (rand.nextInt(2) == 0) {
                        randomz *= -1.0D;
                    }
                    ++limit;
                }
                entityout.remove();
                return false;
            }
        }
    private void unhide(AxisAlignedBB axisalignedbb) {
        List<LivingEntity> moblist = this.parent.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);
        for (LivingEntity mob : moblist) {
            if (mob != this.parent && !(mob instanceof EntityParasiteBase) && mob.isOnGround() && !mob.isInWater() && !(mob instanceof PlayerEntity)) {
                if (!(mob instanceof WaterMobEntity) && this.parent.getMobList().size() > moblist.size()) {
                    this.summonTentacles(mob, 0.0D, axisalignedbb, true);
                }
                if (mob.hasEffect(SRPPotions.COTH_E.get())) {
                    CompoundNBT tags = mob.getPersistentData();
                    mob.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 600, 5));
                    if (tags.contains("srpcothimmunity")) {
                        int key = tags.getInt("srpcothimmunity");
                        if (key >= 1) {
                            key += 10;
                            tags.putInt("srpcothimmunity", key);
                        }
                    }
                }
            }
        }
    }

   private void storePara(AxisAlignedBB axisalignedbb) {
      for(EntityParasiteBase mob : this.parent.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
         if (mob.isAlive() && !(mob instanceof EntityPStationary) && !(mob instanceof EntityPPreeminent) && !(mob instanceof EntityPCosmical) && !(mob instanceof EntityCanHaveBodies) && mob.getTarget() == null && mob.onGround && mob.tickCount > 100 && mob.canBeStored() == 0) {
            this.parent.storeParasite(mob);
         }
      }

   }
    private boolean checkNak() {
        AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.parent.getX(), this.parent.getY(), this.parent.getZ(), this.parent.getX() + 1.0D, this.parent.getY() + 1.0D, this.parent.getZ() + 1.0D)).inflate(7.0D, 5.0D, 7.0D);
        List moblist = this.parent.level.getEntitiesOfClass(EntityNak.class, axisalignedbb);
        return moblist.isEmpty();
    }
}