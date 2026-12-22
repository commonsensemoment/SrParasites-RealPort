package com.example.scapeandrunparasites.entity.monster.inborn;

import com.example.scapeandrunparasites.block.BlockColonyStructure;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanColony;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPWorldData;
import java.util.EnumSet;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;

public class EntityKol extends EntityParasiteBase implements EntityCanColony {
    EntityAIFindingSpotBlock build;
    public EntityKol(EntityType<? extends EntityKol> type, World worldIn) {
        super(type, worldIn);
        this.xpReward = SRPAttributes.XP_LiTTLE;
        this.goalSelector.removeGoal(this.folow);
        this.type = 7;
        this.killcount = -10.0D;
    }
    public EntityKol(World worldIn) {
        this(SRPEntities.KOL.get(), worldIn);
    }
    @Override
    public int getParasiteIDRegister() {
        return 36;
    }
    public EntityKol(World worldIn, BlockPos origin, int distanceBuilding) {
        this(worldIn);
        this.setTask(origin, distanceBuilding);
    }
    public void setTask(BlockPos origin, int distanceBuilding) {
        this.build = new EntityAIFindingSpotBlock(this, distanceBuilding);
        this.goalSelector.addGoal(3, this.build);
        this.setOrigin(origin);
    }
    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
    }
    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.LODO_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.LODO_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.LODO_ATTACK_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.LODO_KD_RESISTANCE)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide && this.srpTicks == 10 && this.random.nextInt(7) == 0) {
         if (!SRPConfigWorld.coloniesActivated) {
            return;
         }

         SRPWorldData data = SRPWorldData.get(this.level);
         if (data == null) {
            return;
         }

         BlockPos origin = data.nearestColonyPosition(this.blockPosition(), false);
         if (origin != null) {
            this.setTask(origin, data.getColonyDistanceSpreadByPosition(origin, false));
         }
      }

   }
    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        if (distance > 50.0F) {
            return super.causeFallDamage(distance, damageMultiplier);
        }
        return false;
    }
    @Override
    protected float getStandingEyeHeight(Pose poseIn, net.minecraft.entity.EntitySize sizeIn) {
      return 0.5F;
    }
    public void setOrigin(BlockPos pos) {
        this.build.setOrigin(pos.getX(), pos.getY(), pos.getZ());
    }
    public void setOrigin(int x, int y, int z) {
        this.build.setOrigin(x, y, z);
    }
    @Override
    public boolean checkSpawnRules(IWorld worldIn, SpawnReason spawnReasonIn) {
        BlockState iblockstate = worldIn.getBlockState(this.blockPosition().below());
        return iblockstate.isValidSpawn(worldIn, this.blockPosition().below(), this.getType()) && worldIn.getDifficulty() != Difficulty.PEACEFUL && this.isValidLightLevelTwo() && this.level.getDayTime() >= (long) SRPConfig.spawnDays;
    }
    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        if (this.build != null) {
            compound.putInt("parasiteoriginx", this.build.getOrigin(1));
            compound.putInt("parasiteoriginy", this.build.getOrigin(2));
            compound.putInt("parasiteoriginz", this.build.getOrigin(3));
        }
    }
    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        int x = 0;
        int y = 0;
        int z = 0;
        if (compound.contains("parasiteoriginx", 99)) {
            x = compound.getInt("parasiteoriginx");
        }
        if (compound.contains("parasiteoriginy", 99)) {
            y = compound.getInt("parasiteoriginy");
        }
        if (compound.contains("parasiteoriginz", 99)) {
            z = compound.getInt("parasiteoriginz");
        }
        this.build = new EntityAIFindingSpotBlock(this, 10);
        this.goalSelector.addGoal(3, this.build);
        this.setOrigin(x, y, z);
    }

   public boolean onlySpawnInside() {
      return true;
   }

   public class EntityAIFindingSpotBlock extends Goal {
      protected final EntityParasiteBase entity;
      private int building;
      private int defence;
      private int tiick;
      private int originX;
      private int originY;
      private int originZ;
      private int maxDistance;

      public EntityAIFindingSpotBlock(EntityKol creatureIn, int maxDistance) {
         this.entity = creatureIn;
         this.building = 26;
         this.defence = this.building / 2;
         this.tiick = 0;
         this.maxDistance = maxDistance * maxDistance;
         this.setFlags(1);
      }

      public boolean canUse() {
         ++this.tiick;
         return this.tiick >= 200 && this.entity.getParasiteStatus() == 0;
      }

      public boolean canContinueToUse() {
         return this.entity.getNavigation().isDone() && this.entity.getParasiteStatus() == 0 && this.tiick != 0;
      }

      public void stop() {
         this.tiick = 0;
      }

      public void tick() {
         BlockPos flag = this.entity.blockPosition();
         int range = 25;

         for(int x = flag.getX() - range; x <= flag.getX() + range; ++x) {
            for(int z = flag.getZ() - range; z <= flag.getZ() + range; ++z) {
               if (this.checkPosition(x, z) == this.defence) {
                  BlockPos spot = this.checkBlock(EntityKol.this.level, new BlockPos(x, flag.getY(), z));
                  if (spot != null) {
                     this.entity.level.setBlock(spot.below(), SRPBlocks.ParasiteStructure.get().defaultBlockState().setValue(BlockColonyStructure.ACTIVE, 2));
                     this.stop();
                     return;
                  }
               } else if (this.checkPosition(x, z) == this.building) {
                  BlockPos spot = this.checkBlock(EntityKol.this.level, new BlockPos(x, flag.getY(), z));
                  if (spot != null) {
                     this.entity.level.setBlock(spot.below(), SRPBlocks.ParasiteStructure.get().defaultBlockState().setValue(BlockColonyStructure.ACTIVE, 1));
                     this.stop();
                     return;
                  }
               }
            }
         }

         this.stop();
      }

      private BlockPos checkBlock(World world, BlockPos pos) {
         if (pos.getY() <= 2) {
            return null;
         } else if (this.getDistanceSqFromOrigin(pos)) {
            return null;
         } else {
            pos = ParasiteEventEntity.getFloor(world, pos, 5);
            if (pos != null) {
               return this.checkArea(world, pos) ? null : pos;
            } else {
               return null;
            }
         }
      }

      private boolean checkArea(World world, BlockPos pos) {
         int a = 30;
         int yy = pos.getY();

         for(int i = yy - a; i <= yy + a; ++i) {
            Block block = world.getBlockState(new BlockPos(pos.getX(), i, pos.getZ())).getBlock();
            if (block == SRPBlocks.ParasiteStructure.get() || block == SRPBlocks.ColonyHeart.get() || block == SRPBlocks.BiomeHeart.get()) {
               return true;
            }
         }

         return false;
      }

      private int checkPosition(int posX, int posZ) {
         if (posX % this.defence == 0 && posX % this.building != 0 && posZ % this.defence == 0 && posZ % this.building != 0) {
            return this.defence;
         } else {
            return posX % this.building == 0 && posZ % this.building == 0 ? this.building : 0;
         }
      }

      private boolean getDistanceSqFromOrigin(BlockPos pos) {
         double d0 = (double)(this.originX - pos.getX());
         double d1 = (double)(this.originY - pos.getY());
         double d2 = (double)(this.originZ - pos.getZ());
         return d0 * d0 + d1 * d1 + d2 * d2 > (double)this.maxDistance;
      }

      public void setOrigin(int x, int y, int z) {
         this.originX = x;
         this.originY = y;
         this.originZ = z;
      }

      public int getOrigin(int in) {
         switch (in) {
            case 1:
               return this.originX;
            case 2:
               return this.originY;
            case 3:
               return this.originZ;
            default:
               return 0;
         }
      }
   }
}