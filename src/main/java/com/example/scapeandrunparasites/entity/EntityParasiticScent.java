package com.example.scapeandrunparasites.entity;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityBiomass;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityRof;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.SRPPacketMovingSound;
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
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerBossInfo;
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
   private static final String SCENT_HOST_TAG = "SRPScentBuffed";
   private double originalHostMaxHealth;
   private boolean hostBuffApplied;
    private LivingEntity targetScent;
   private LivingEntity hostLiving;

   public void setCustomName(String name) {
      super.setCustomName(name);
      this.bossInfo.setName(this.getDisplayName());
   }

   public void startSeenByPlayer(ServerPlayerEntity player) {
      super.startSeenByPlayer(player);
      this.bossInfo.addPlayer(player);

      for(PlayerEntity entityPlayer : this.level.players) {
         SRPMain.network.sendToDimension(new SRPPacketMovingSound(102), SRPSaveData.getDimId(this.level));
      }

   }

   public void stopSeenByPlayer(ServerPlayerEntity player) {
      super.stopSeenByPlayer(player);
      this.bossInfo.removePlayer(player);

      for(PlayerEntity entityPlayer : this.level.players) {
         SRPMain.network.sendToDimension(new SRPPacketMovingSound(103), SRPSaveData.getDimId(this.level));
      }

   }

   public EntityParasiticScent(EntityType<? extends EntityParasiticScent> type, World worldIn) {
      super(type, worldIn);
      this.bossInfo = (ServerBossInfo)(new ServerBossInfo(this.getDisplayName(), Color.RED, Overlay.PROGRESS)).setDarkenScreen(false);
      this.originalHostMaxHealth = (double)-1.0F;
      this.hostBuffApplied = false;
      this.lifeTicks = 600;
      this.followTargetScent = false;
      this.phaseI = true;
      this.dangerToUs = 100;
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

   public void tick() {
      super.tick();
      if (!this.level.isClientSide) {
         if (this.phaseI) {
            if (this.currentL != 600) {
               ++this.currentL;
            }

            if (this.hostLiving == null) {
               if (this.currentL % 20 == 0 && this.currentL >= 300) {
                  AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)80.0F);
                  List<EntityParasiteBase> moblist = this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb);
                  if (!moblist.isEmpty()) {
                     EntityParasiteBase pickedHost = (EntityParasiteBase)moblist.get(this.level.random.nextInt(moblist.size()));
                     if (pickedHost.getEntityData().getBoolean("SRPScentBuffed")) {
                        return;
                     }

                     this.hostLiving = pickedHost;
                     this.hostLiving.addEffect(new EffectInstance(Effects.LEVITATION, this.currentL, 3, false, true));
                     if (this.hostLiving.getAttribute(Attributes.MAX_HEALTH) != null) {
                        this.originalHostMaxHealth = this.hostLiving.getAttribute(Attributes.MAX_HEALTH).getBaseValue();
                        double newMax = this.originalHostMaxHealth * (double)10.0F;
                        this.hostLiving.getAttribute(Attributes.MAX_HEALTH).setBaseValue(newMax);
                        this.hostLiving.setHealth((float)newMax);
                        this.hostLiving.getEntityData().putBoolean("SRPScentBuffed", true);
                        this.hostBuffApplied = true;
                     }
                  }
               }
            } else if (!this.hostLiving.isAlive()) {
               this.remove();
               return;
            }

            this.bossInfo.setPercent(((float)this.currentL + 1.0F) / (float)this.lifeTicks);
            if (this.currentL == 600) {
               --this.dangerToUs;
               if (this.dangerToUs == 0) {
                  this.phaseI = false;
               }
            }

         } else {
            float hea = ((float)this.currentL + 1.0F) / (float)this.lifeTicks;
            this.bossInfo.setPercent(hea);
            if (this.scentState >= 5) {
               this.currentL -= 20;
            }

            if (this.currentL > 0 && this.level.getDifficulty() != Difficulty.PEACEFUL && this.loopLife >= 0 && this.hostLiving != null) {
               if (!this.hostLiving.isAlive()) {
                  this.remove();
               } else {
                  if (this.getTargetToKill() == null) {
                     if (this.scentState > 1) {
                        this.scentState = 1;
                        return;
                     }
                  } else if (this.getTargetToKill().distanceToSqr(this) > (double)4096.0F) {
                     if (this.dieAfterKilling) {
                        this.remove();
                        return;
                     }

                     this.setTargetToKill((LivingEntity)null, false);
                     this.scentState = 1;
                     return;
                  }

                  if (this.delay > 0) {
                     --this.delay;
                  } else {
                     this.scentFollower();
                     if (this.getTargetToKill() instanceof PlayerEntity) {
                        PlayerEntity pa = (PlayerEntity)this.getTargetToKill();
                        if (pa.isSpectator() || pa.isCreative()) {
                           this.setTargetToKill((LivingEntity)null, false);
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
                        case 2:
                        case 3:
                        default:
                           break;
                        case 4:
                           this.scentTactical();
                           break;
                        case 5:
                           this.scentAttacker();
                           break;
                        case 6:
                           this.scentBuilder();
                     }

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
         this.warnPlayers(new net.minecraft.util.text.TranslationTextComponent("srp.msg.scent.active").getString());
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
                }
            }
        }
    }

   private void scentTactical() {
      if (this.active >= SRPConfigSystems.scentSpawnWaves) {
         this.scentState = 5;
         this.active = (byte)(this.active - 5);
      } else {
         if (this.getTargetToKill() != null) {
            ++this.active;
         } else if (this.tickCount % 80 == 0) {
            --this.active;
            if (this.active <= 0) {
               this.scentState = 1;
               return;
            }
         }

      }
   }

   private void scentAttacker() {
      if (this.checkNearby() <= 6) {
         this.scentState = 6;
      } else {
         this.delay = 100;
         this.scentState = 4;
      }

   }

   private void scentBuilder() {
      this.level.playSound((PlayerEntity)null, this.getX(), this.getY(), this.getZ(), SRPSounds.SCENTWAVE.get(), this.getSoundSource(), 10.0F, 1.0F);
      this.level.playSound((PlayerEntity)null, this.getTargetToKill().getX(), this.getTargetToKill().getY(), this.getTargetToKill().getZ(), SRPSounds.SCENTWAVE.get(), this.getTargetToKill().getSoundSource(), 10.0F, 1.0F);
      --this.loopLife;
      int a = 0;
      int limit = 0;
      int horde = this.maxMinInt(this.minwave, this.maxwave);

      while(limit < 10) {
         a += this.placeWaves(SRPConfigSystems.scentMiniDis, SRPConfigSystems.scentMaxDis);
         ++limit;
         if (a >= horde) {
            this.delay = 100 + a * 20;
            this.scentState = 4;
            return;
         }
      }

      this.delay = 200;
      if (a <= 0) {
         this.delay = 100;
      }

   }

   private void scentFollower() {
      if (this.followTargetScent) {
         if (this.getTargetToKill() == null) {
            this.setTargetToKill((LivingEntity)null, false);
            this.followTargetScent = false;
            return;
         }

         if (this.getTargetToKill().distanceToSqr(this) > (double)144.0F && this.getTargetToKill().hasEffect(SRPPotions.PREY_E.get())) {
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
               ParasiteEventEntity.spawnUnitFromRof(this.level, this.getTargetToKill(), poss, this.getMob(), this.minmob, this.maxmob);
                            return 1;
                    }
                } else {
                    return 0;
                }
            }
        }
    }

   private String[] getMob() {
      String[] mob = new String[]{"minecraft:zombie"};
      switch (this.getareaValue()) {
         case 0:
            mob = SRPConfigSystems.scentLevelZero;
            break;
         case 1:
            mob = SRPConfigSystems.scentLevelOne;
            break;
         case 2:
            mob = SRPConfigSystems.scentLevelTwo;
            break;
         case 3:
            mob = SRPConfigSystems.scentLevelThree;
            break;
         case 4:
            mob = SRPConfigSystems.scentLevelFour;
            break;
         case 5:
            mob = SRPConfigSystems.scentLevelFive;
            break;
         case 6:
            mob = SRPConfigSystems.scentLevelSix;
            break;
         case 7:
            mob = SRPConfigSystems.scentLevelSeven;
            break;
         case 8:
            mob = SRPConfigSystems.scentLevelEight;
      }

      return mob;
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

   public void func_70100_b_(PlayerEntity entityIn) {
      if (this.tickCount % 20 == 0 && !entityIn.level.isClientSide) {
         System.out.println("\n scent state " + this.scentState + "\n active " + this.active + "\n reaction " + this.scentReaction + "\n danger " + this.dangerToUs + "\n delay " + this.delay + "\n total life " + this.lifeTicks + "\n current life " + this.currentL + "\n targetScent is null " + (this.getTargetToKill() == null) + "\n level " + this.scentLevel + "\n targetScent name " + (this.getTargetToKill() != null ? this.getTargetToKill().getClass().toString() : " b ") + "\n min max mob " + this.minmob + " " + this.maxmob + "\n loop " + this.loopLife + "\n fail " + this.failing);
      }

      super.func_70100_b_(entityIn);
   }

   protected void readAdditionalSaveData(CompoundNBT compound) {
      if (compound.contains("parasitehostbuffapplied", 1)) {
         this.hostBuffApplied = compound.getBoolean("parasitehostbuffapplied");
      }

      if (compound.contains("parasitehostoriginalmax", 6)) {
         this.originalHostMaxHealth = compound.getDouble("parasitehostoriginalmax");
      }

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

      if (compound.contains("parasitescentphase", 99)) {
         this.phaseI = compound.getBoolean("parasitescentphase");
      }

      if (compound.contains("parasitehost", 99)) {
         this.hostLiving = (LivingEntity)this.level.getEntity(compound.getInt("parasitehost"));
      }

   }

   protected void addAdditionalSaveData(CompoundNBT compound) {
      compound.putBoolean("parasitehostbuffapplied", this.hostBuffApplied);
      compound.putDouble("parasitehostoriginalmax", this.originalHostMaxHealth);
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
      compound.putBoolean("parasitescentphase", this.phaseI);
      if (this.hostLiving != null) {
         compound.putInt("parasitehost", this.hostLiving.getId());
      }

   }

   private void cleanupHostBuff() {
      if (this.hostBuffApplied && this.hostLiving != null) {
         if (this.hostLiving.getAttribute(Attributes.MAX_HEALTH) != null && this.hostLiving.isAlive()) {
            double restore = this.originalHostMaxHealth > (double)0.0F ? this.originalHostMaxHealth : this.hostLiving.getAttribute(Attributes.MAX_HEALTH).getBaseValue() / (double)10.0F;
            this.hostLiving.getAttribute(Attributes.MAX_HEALTH).setBaseValue(restore);
            if ((double)this.hostLiving.getHealth() > restore) {
               this.hostLiving.setHealth((float)restore);
            }
         }

         this.hostLiving.getEntityData().remove("SRPScentBuffed");
         this.hostBuffApplied = false;
         this.originalHostMaxHealth = (double)-1.0F;
      }
   }

   public void remove() {
      if (!this.level.isClientSide) {
         this.cleanupHostBuff();
      }

      super.remove();
   }
    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
   private final ServerBossInfo bossInfo;
   private boolean phaseI;
}