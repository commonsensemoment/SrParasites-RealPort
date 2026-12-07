package com.example.scapeandrunparasites.entity;

import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityBiomass;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityRof;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkHooks;

public class EntityParasiticScent extends Entity {
    private byte scentState;
    private int lifeTicks;
    private int currentL;
    private int dangerToUs;
    private byte active;
    private int delay;
    private byte scentLevel;
    private byte scentReaction;
    private int minwave;
    private int maxwave;
    private int minmob;
    private int maxmob;
    private boolean followTargetScent;
    private boolean dieAfterKilling;
    private boolean hasCheckedForOthers;
    private byte loopLife;
    private byte failing;
    private LivingEntity targetScent;

    public EntityParasiticScent(EntityType<? extends EntityParasiticScent> type, World worldIn) {
        super(type, worldIn);
        this.lifeTicks = 200;
        this.followTargetScent = false;
        this.loopLife = 103;
    }

    public EntityParasiticScent(World worldIn) {
        this(SRPEntities.ENTITY_SCENT.get(), worldIn);
    }

    public EntityParasiticScent(World worldIn, int status) {
        this(worldIn);
        this.scentState = (byte) status;
    }

    public EntityParasiticScent(World worldIn, int status, LivingEntity tar) {
        this(worldIn, status);
        this.setTargetToKill(tar, false);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level.isClientSide) {
            if (!this.hasCheckedForOthers) {
                if (!this.checkIfScentAlone(this)) {
                    this.remove();
                    return;
                }
                this.hasCheckedForOthers = true;
            }

            if (SRPConfigSystems.deleteifnoCC && SRPConfigSystems.evolutionOneMind > SRPSaveData.get(this.level).getEvolutionPhase(SRPSaveData.getDimId(this.level))) {
                this.remove();
            } else {
                ++this.currentL;
                if (this.lifeTicks >= this.currentL && this.level.getDifficulty() != Difficulty.PEACEFUL && this.loopLife >= 0) {
                    if (this.getTargetToKill() == null) {
                        if (this.scentState > 1) {
                            this.scentState = 1;
                            return;
                        }
                    } else if (this.getTargetToKill().distanceToSqr(this) > 4096.0D) {
                        if (this.dieAfterKilling) {
                            this.remove();
                            return;
                        }

                        this.setTargetToKill((LivingEntity) null, false);
                        this.scentState = 1;
                        return;
                    }

                    if (this.delay > 0) {
                        --this.delay;
                    } else {
                        this.scentFollower();
                        if (this.getTargetToKill() instanceof PlayerEntity) {
                            PlayerEntity pa = (PlayerEntity) this.getTargetToKill();
                            if (pa.isSpectator() || pa.isCreative()) {
                                this.setTargetToKill((LivingEntity) null, false);
                                return;
                            }
                        }

                        switch (this.scentState) {
                            case 0:
                                if (this.random.nextInt(3) == 0) {
                                    this.scentObserver();
                                }
                                this.scentListener();
                                break;
                            case 1:
                                this.scentObserver();
                                this.scentListener();
                                break;
                            case 4:
                                this.scentTactical();
                                break;
                            case 5:
                                this.scentAttacker();
                                break;
                            case 6:
                                this.scentBuilder();
                                break;
                        }
                    }
                } else {
                    this.remove();
                }
            }
        }
    }

    private void scentListener() {
        if (this.active >= this.scentReaction && this.getTargetToKill() != null) {
            this.scentState = 4;
            this.active = 2;
            this.warnPlayers("Scent is active");
            this.lifeTicks = 20 * SRPConfigSystems.scentLifeTactical;
            this.currentL = 0;
        }
    }

    private void scentObserver() {
        if (this.tickCount % 20 == 0 && !this.followTargetScent) {
            if (this.getTargetToKill() != null) {
                ++this.active;
                AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(80.0D);

                for (EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
                    if (mob.isAlive() && (mob.getTarget() == null || !mob.getTarget().isAlive())) {
                        ModifiableAttributeInstance followAttr = mob.getAttribute(Attributes.FOLLOW_RANGE);
                        double ra = followAttr != null ? followAttr.getValue() : 32.0D;
                        if (ra * ra > mob.distanceToSqr(this.getTargetToKill())) {
                            mob.setTarget(this.getTargetToKill());
                        }
                    }
                }
            } else if (this.dieAfterKilling) {
                this.remove();
            } else {
                AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(80.0D);
                List<EntityParasiteBase> paraList = this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb);
                int parasites = paraList.size();
                List<LivingEntity> moblist = this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);
                if (moblist.size() > parasites) {
                    LivingEntity target = null;
                    double dis = 40000.0D;

                    for (LivingEntity mob : moblist) {
                        if (!(mob instanceof EntityParasiteBase) && !(mob instanceof WaterMobEntity) && !(mob instanceof CreeperEntity)) {
                            double atm = mob.distanceToSqr(this);
                            if (!(atm > 4096.0D) && this.checkAttri(mob)) {
                                if (mob instanceof PlayerEntity) {
                                    PlayerEntity qqq = (PlayerEntity) mob;
                                    if (qqq.isCreative() || qqq.isSpectator()) {
                                        continue;
                                    }
                                }

                                if (dis > atm) {
                                    dis = atm;
                                    target = mob;
                                }
                            }
                        }
                    }

                    this.setTargetToKill(target, false);
                } else {
                    this.currentL += 100;
                }
            }
        }
    }

    private void scentTactical() {
        if (this.active >= SRPConfigSystems.scentSpawnWaves) {
            this.scentState = 5;
            this.active = (byte) (this.active - 5);
        } else if (this.getTargetToKill() != null) {
            ++this.active;
        } else {
            if (this.tickCount % 80 == 0) {
                --this.active;
                if (0 >= this.active) {
                    this.lifeTicks = 20 * SRPConfigSystems.scentLifeObserver;
                    this.currentL = 0;
                    this.scentState = 1;
                    return;
                }
            }

            if (this.dieAfterKilling) {
                this.remove();
            }
        }
    }

    private void scentAttacker() {
        if (6 >= this.checkNearby()) {
            this.scentState = 6;
        } else {
            this.delay = 100;
            this.lifeTicks += 100;
            this.scentState = 4;
        }
    }
    private void scentBuilder() {
        this.level.playSound((PlayerEntity) null, this.getX(), this.getY(), this.getZ(), SRPSounds.SCENTWAVE.get(), this.getSoundSource(), 10.0F, 1.0F);
        if (this.getTargetToKill() != null) {
            this.level.playSound((PlayerEntity) null, this.getTargetToKill().getX(), this.getTargetToKill().getY(), this.getTargetToKill().getZ(), SRPSounds.SCENTWAVE.get(), this.getTargetToKill().getSoundSource(), 10.0F, 1.0F);
        }
        --this.loopLife;
        int a = 0;
        int limit = 0;
        int horde = this.maxMinInt(this.minwave, this.maxwave);
        while (10 > limit) {
            a += this.placeWaves(SRPConfigSystems.scentMiniDis, SRPConfigSystems.scentMaxDis);
            ++limit;
            if (a >= horde) {
                this.delay = 100 + a * 20;
                this.lifeTicks = 20 * SRPConfigSystems.scentLifeTactical;
                this.currentL = 0;
                this.scentState = 4;
                return;
            }
        }
        this.delay = 200;
        if (0 >= a) {
            this.delay = 100;
        }
    }
    private void scentFollower() {
        if (this.followTargetScent) {
            if (this.getTargetToKill() == null) {
                if (this.dieAfterKilling) {
                    this.remove();
                    return;
                }
                this.setTargetToKill((LivingEntity) null, false);
                this.followTargetScent = false;
                return;
            }
            if (this.getTargetToKill().distanceToSqr(this) > 144.0D && this.getTargetToKill().hasEffect(SRPPotions.PREY_E.get())) {
                this.copyPosition(this.getTargetToKill());
            }
        }
    }
    public boolean getCanFollow() {
        return this.followTargetScent;
    }
    public void setCanFollow(boolean in) {
        this.followTargetScent = in;
    }
    public boolean getDieToE() {
        return this.dieAfterKilling;
    }
    public void setDieToE(boolean in) {
        this.dieAfterKilling = in;
    }
    public void setScentState(int in) {
        this.scentState = (byte) in;
    }
    public byte getScentState() {
        return this.scentState;
    }
    public void setScentLife(int in) {
        this.lifeTicks = in;
    }
    public int getScentLife() {
        return this.lifeTicks;
    }
    public boolean setTargetToKill(LivingEntity in, boolean checkATT) {
        if (this.followTargetScent) {
            return false;
        } else if (in == null) {
            this.targetScent = null;
            return false;
        } else if (!in.isAlive()) {
            return false;
        } else if (checkATT) {
            if (this.checkAttri(in)) {
                this.targetScent = in;
                return true;
            } else {
                return false;
            }
        } else {
            this.targetScent = in;
            return true;
        }
    }
    private boolean checkAttri(LivingEntity in) {
        if (in == null) {
            return false;
        } else {
            int cond = 0;
            ModifiableAttributeInstance health = in.getAttribute(Attributes.MAX_HEALTH);
            if (health != null && health.getValue() >= SRPConfigSystems.minAttriHealth) {
                ++cond;
            }
            ModifiableAttributeInstance armor = in.getAttribute(Attributes.ARMOR);
            if (armor != null && armor.getValue() >= SRPConfigSystems.minAttriArmor) {
                ++cond;
            }
            ModifiableAttributeInstance damage = in.getAttribute(Attributes.ATTACK_DAMAGE);
            if (damage != null && damage.getValue() >= SRPConfigSystems.minAttriDamage) {
                ++cond;
            }
            return cond >= SRPConfigSystems.minAttriFailCount || cond == 0;
        }
    }
    public LivingEntity getTargetToKill() {
        if (this.targetScent == null) {
            return null;
        } else if (!this.targetScent.isAlive()) {
            if (this.dieAfterKilling) {
                this.remove();
            }
            this.targetScent = null;
            return null;
        } else {
            return this.targetScent;
        }
    }
    public void increaseDanger(int in, boolean plus) {
        if (plus) {
            this.dangerToUs += in;
        } else {
            this.dangerToUs = in;
        }
        this.updateScentOLevel();
    }
    private void updateScentOLevel() {
        if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsEight) {
            this.scentLevel = 8;
            this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveEight;
            this.minmob = SRPConfigSystems.scentWaveMinMobWaveEight;
            this.maxwave = SRPConfigSystems.scentWaveMaximumEight;
            this.minwave = SRPConfigSystems.scentWaveMinimumEight;
        } else if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsSeven) {
            this.scentLevel = 7;
            this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveSeven;
            this.minmob = SRPConfigSystems.scentWaveMinMobWaveSeven;
            this.maxwave = SRPConfigSystems.scentWaveMaximumSeven;
            this.minwave = SRPConfigSystems.scentWaveMinimumSeven;
        } else if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsSix) {
            this.scentLevel = 6;
            this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveSix;
            this.minmob = SRPConfigSystems.scentWaveMinMobWaveSix;
            this.maxwave = SRPConfigSystems.scentWaveMaximumSix;
            this.minwave = SRPConfigSystems.scentWaveMinimumSix;
        } else if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsFive) {
            this.scentLevel = 5;
            this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveFive;
            this.minmob = SRPConfigSystems.scentWaveMinMobWaveFive;
            this.maxwave = SRPConfigSystems.scentWaveMaximumFive;
            this.minwave = SRPConfigSystems.scentWaveMinimumFive;
        } else if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsFour) {
            this.scentLevel = 4;
            this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveFour;
            this.minmob = SRPConfigSystems.scentWaveMinMobWaveFour;
            this.maxwave = SRPConfigSystems.scentWaveMaximumFour;
            this.minwave = SRPConfigSystems.scentWaveMinimumFour;
        } else if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsThree) {
            this.scentLevel = 3;
            this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveThree;
            this.minmob = SRPConfigSystems.scentWaveMinMobWaveThree;
            this.maxwave = SRPConfigSystems.scentWaveMaximumThree;
            this.minwave = SRPConfigSystems.scentWaveMinimumThree;
        } else if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsTwo) {
            this.scentLevel = 2;
            this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveTwo;
            this.minmob = SRPConfigSystems.scentWaveMinMobWaveTwo;
            this.maxwave = SRPConfigSystems.scentWaveMaximumTwo;
            this.minwave = SRPConfigSystems.scentWaveMinimumTwo;
        } else if (this.dangerToUs >= SRPConfigSystems.scentLevelPointsOne) {
            this.scentLevel = 1;
            this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveOne;
            this.minmob = SRPConfigSystems.scentWaveMinMobWaveOne;
            this.maxwave = SRPConfigSystems.scentWaveMaximumOne;
            this.minwave = SRPConfigSystems.scentWaveMinimumOne;
        } else {
            this.maxmob = SRPConfigSystems.scentWaveMaxMobWaveZero;
            this.minmob = SRPConfigSystems.scentWaveMinMobWaveZero;
            this.maxwave = SRPConfigSystems.scentWaveMaximumZero;
            this.minwave = SRPConfigSystems.scentWaveMinimumZero;
        }
    }
    public int getDanger() {
        return this.dangerToUs;
    }
    public void increaseActivity(int in, boolean plus) {
        if (100 >= in) {
            if (plus) {
                this.active += (byte) in;
            } else {
                this.active = (byte) in;
            }
        }
    }
    private int checkNearby() {
        int i = 0;
        AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(80.0D);
        for (EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
            if (mob.getDeltaMovement().x != 0.0D && mob.getDeltaMovement().y != 0.0D && mob.getDeltaMovement().z != 0.0D && mob.getTarget() == null && mob.isAlive() && 5 > this.level.getBrightness(LightType.BLOCK, this.blockPosition()) && !(mob instanceof EntityPStationary) && !(mob instanceof EntityBiomass) && 0 >= mob.hurtTime && this.moveMobToLoc(mob)) {
                mob.setTarget(this.getTargetToKill());
                ++i;
            }
        }
        int count = 0;
        if (this.level instanceof ServerWorld) {
            for (Entity entity : ((ServerWorld) this.level).getAllEntities()) {
                if (entity instanceof EntityParasiteBase) {
                    ++count;
                }
            }
        }
        int players = this.level.players().size() * SRPConfig.worldMobCapPlusPlayer;
        if (count > SRPConfig.worldMobCap + players) {
            return 20;
        } else {
            return i;
        }
    }
    private boolean moveMobToLoc(EntityParasiteBase in) {
        int minDist = SRPConfigSystems.scentMiniDis;
        int maxDist = SRPConfigSystems.scentMaxDis;
        int range = maxDist * 2;
        int tryX = (int) Math.floor(this.getTargetToKill().getX() - (double) range / 2.0D + (double) this.random.nextInt(range));
        int tryY = (int) this.getTargetToKill().getY();
        int tryZ = (int) Math.floor(this.getTargetToKill().getZ() - (double) range / 2.0D + (double) this.random.nextInt(range));
        BlockPos poss = new BlockPos(tryX, tryY, tryZ);
        poss = ParasiteEventEntity.getFloor(this.level, poss, 10);
        if (poss == null) {
            return false;
        } else if (this.level.getBrightness(LightType.BLOCK, poss) > 4) {
            return false;
        } else {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB((double) tryX, (double) tryY, (double) tryZ, (double) (tryX + 1), (double) (tryY + 1), (double) (tryZ + 1))).inflate((double) minDist, 5.0D, (double) minDist);
            for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                if (!(mob instanceof EntityParasiteBase)) {
                    return false;
                }
            }
            double dist = Math.sqrt(this.distanceToSqr((double) poss.getX(), (double) poss.getY(), (double) poss.getZ()));
            if (!((double) minDist > dist) && !(dist > (double) maxDist)) {
                in.setPos((double) poss.getX() + 0.5D, (double) poss.getY(), (double) poss.getZ() + 0.5D);
                return true;
            } else {
                return false;
            }
        }
    }
    public int placeWaves(int minDist, int maxDist) {
        if (this.getTargetToKill() == null) {
            return 0;
        } else if (!SRPConfigSystems.useScent) {
            this.remove();
            return 0;
        } else {
            int range = maxDist * 2;
            int tryX = (int) Math.floor(this.getTargetToKill().getX() - (double) range / 2.0D + (double) this.random.nextInt(range));
            int tryY = (int) this.getTargetToKill().getY();
            int tryZ = (int) Math.floor(this.getTargetToKill().getZ() - (double) range / 2.0D + (double) this.random.nextInt(range));
            BlockPos poss = new BlockPos(tryX, tryY, tryZ);
            poss = ParasiteEventEntity.getFloor(this.level, poss, 10);
            if (poss == null) {
                return 0;
            } else {
                double dist = Math.sqrt(this.distanceToSqr((double) poss.getX(), (double) poss.getY(), (double) poss.getZ()));
                if (!((double) minDist > dist) && !(dist > (double) SRPConfigSystems.oneMinRangeCap)) {
                    AxisAlignedBB axisalignedbb = (new AxisAlignedBB((double) poss.getX(), (double) poss.getY(), (double) poss.getZ(), (double) (poss.getX() + 1), (double) (poss.getY() + 1), (double) (poss.getZ() + 1))).inflate((double) maxDist, 16.0D, (double) maxDist);
                    List moblist = this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);
                    int living = moblist.size();
                    List paralist = this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb);
                    int count = 0;
                    if (this.level instanceof ServerWorld) {
                        for (Entity entity : ((ServerWorld) this.level).getAllEntities()) {
                            if (entity instanceof EntityParasiteBase) {
                                ++count;
                            }
                        }
                    }
                    int players = this.level.players().size() * SRPConfig.worldMobCapPlusPlayer;
                    if (count > SRPConfig.worldMobCap + players) {
                        return 0;
                    } else if (living == paralist.size()) {
                        return 0;
                    } else {
                        this.updateScentOLevel();
                        EntityRof samuel = new EntityRof(this.level);
                        samuel.setPos((double) poss.getX() + 0.5D, (double) poss.getY(), (double) poss.getZ() + 0.5D);
                        if (!samuel.level.noCollision(samuel, samuel.getBoundingBox().expandTowards(1.0D, 7.0D, 1.0D))) {
                            samuel.remove();
                            return 0;
                        } else {
                            samuel.dangerArea = this.getareaValue();
                            samuel.maxmob = this.maxmob;
                            samuel.minmob = this.minmob;
                            samuel.setPeek(true);
                            samuel.setBuried();
                            samuel.setTarget(this.getTargetToKill());
                            this.level.addFreshEntity(samuel);
                            this.level.broadcastEntityEvent(samuel, (byte) 50);
                            samuel.targetScent = this.getTargetToKill();
                            return 1;
                        }
                    }
                } else {
                    return 0;
                }
            }
        }
    }
    private byte getareaValue() {
        byte i = this.scentLevel;
        AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(80.0D);
        for (EntityParasiticScent mob : this.level.getEntitiesOfClass(EntityParasiticScent.class, axisalignedbb)) {
            if (mob.getScentLevel() > i) {
                i = mob.getScentLevel();
            }
        }
        return i;
    }
    public void setScentReaction(byte in, boolean override) {
        if (override) {
            this.scentReaction = in;
        } else if (in > this.scentReaction) {
            this.scentReaction = in;
        }
    }
    public byte getScentLevel() {
        return this.scentLevel;
    }
    public void setScentLevel(int in) {
        this.scentLevel = (byte) in;
    }
    public void warnPlayers(String in) {
        AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(80.0D);
        for (PlayerEntity mob : this.level.getEntitiesOfClass(PlayerEntity.class, axisalignedbb)) {
            mob.displayClientMessage(new StringTextComponent(in), true);
        }
    }
    private int maxMinInt(int min, int max) {
        int atm = max - min + 1;
        return atm > 0 ? this.random.nextInt(atm) + min : min;
    }
    public boolean checkIfScentAlone(EntityParasiticScent scent) {
        List scentsLoadedPositions = new ArrayList();
        if (this.level instanceof ServerWorld) {
            for (Entity entity : ((ServerWorld) this.level).getAllEntities()) {
                if (entity instanceof EntityParasiticScent && entity != scent) {
                    scentsLoadedPositions.add(entity.blockPosition());
                }
            }
        }
        for (Object obj : scentsLoadedPositions) {
            BlockPos s = (BlockPos) obj;
            if ((double) SRPConfigSystems.scentSpacing >= Math.sqrt(scent.distanceToSqr((double) s.getX(), (double) s.getY(), (double) s.getZ()))) {
                return false;
            }
        }
        return true;
    }
    @Override
    protected void readAdditionalSaveData(CompoundNBT compound) {
        if (compound.contains("parasitescenttype", 99)) {
            this.scentState = compound.getByte("parasitescenttype");
        }
        if (compound.contains("parasitescentactive", 99)) {
            this.active = compound.getByte("parasitescentactive");
        }
        if (compound.contains("parasitescentlevel", 99)) {
            this.scentLevel = compound.getByte("parasitescentlevel");
        }
        if (compound.contains("parasitelifespan", 99)) {
            this.lifeTicks = compound.getInt("parasitelifespan");
        }
        if (compound.contains("parasitelifecurrent", 99)) {
            this.currentL = compound.getInt("parasitelifecurrent");
        }
        if (compound.contains("parasitedangerous", 99)) {
            this.dangerToUs = compound.getInt("parasitedangerous");
        }
        if (compound.contains("parasitedelay", 99)) {
            this.delay = compound.getInt("parasitedelay");
        }
        if (compound.contains("parasitescentreaction", 99)) {
            this.scentReaction = compound.getByte("parasitescentreaction");
        }
        if (compound.contains("parasitescentloopf", 99)) {
            this.loopLife = compound.getByte("parasitescentloopf");
        }
        if (compound.contains("parasitescentfailing", 99)) {
            this.failing = compound.getByte("parasitescentfailing");
        }
        if (compound.contains("parasitescentdyeing", 99)) {
            this.dieAfterKilling = compound.getBoolean("parasitescentdyeing");
        }
        if (compound.contains("parasitescentfollowing", 99)) {
            this.followTargetScent = compound.getBoolean("parasitescentfollowing");
        }
    }
    @Override
    protected void addAdditionalSaveData(CompoundNBT compound) {
        compound.putByte("parasitescenttype", this.scentState);
        compound.putByte("parasitescentactive", this.active);
        compound.putByte("parasitescentlevel", this.scentLevel);
        compound.putInt("parasitelifespan", this.lifeTicks);
        compound.putInt("parasitelifecurrent", this.currentL);
        compound.putInt("parasitedangerous", this.dangerToUs);
        compound.putInt("parasitedelay", this.delay);
        compound.putByte("parasitescentreaction", this.scentReaction);
        compound.putByte("parasitescentloopf", this.loopLife);
        compound.putByte("parasitescentfailing", this.failing);
        compound.putBoolean("parasitescentdyeing", this.dieAfterKilling);
        compound.putBoolean("parasitescentfollowing", this.followTargetScent);
    }
    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}