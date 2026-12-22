package com.example.scapeandrunparasites.entity.tile;

import com.example.scapeandrunparasites.entity.ai.misc.EntityPDispatcher;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDod;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSIII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSIV;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.registries.ForgeRegistries;

public class TileEntityDod extends TileEntity implements ITickableTileEntity {
    private int ticksSinceSync;
    private int killC;

    public TileEntityDod(TileEntityType<?> tileEntityTypeIn) {
        super(tileEntityTypeIn);
    }

    public TileEntityDod() {
        this(SRPBlocks.DOD_TILE.get());
    }

    @Override
    public void load(BlockState state, CompoundNBT compound) {
        super.load(state, compound);
        if (compound.contains("parasitekillc", 3)) {
            this.killC = compound.getInt("parasitekillc");
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT compound) {
        super.save(compound);
        compound.putInt("parasitekillc", this.killC);
        return compound;
    }

   public void tick() {
      if (!this.level.isClientSide) {
         if (this.level.getBlockState(this.worldPosition).getBlock() == Blocks.AIR) {
            this.killSelfTile();
            return;
         }

         ++this.ticksSinceSync;
         if (this.ticksSinceSync % 20 != 0) {
            return;
         }

         double coll = (double)0.0F;
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB((double)this.worldPosition.getX(), (double)this.worldPosition.getY(), (double)this.worldPosition.getZ(), (double)(this.worldPosition.getX() + 1), (double)(this.worldPosition.getY() + 1), (double)(this.worldPosition.getZ() + 1))).inflate((double)16.0F);

         for(EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
            if (mob.getKillC() > (double)1.0F) {
               coll += mob.getKillC();
               mob.setKillC((double)0.0F);
            }
         }

         if (coll != (double)0.0F) {
            this.killC += (int)coll;
         }

         if (this.killC > SRPConfig.reinforcerNidusValue) {
            assert Blocks.AIR != null;

            int ccc = 0;
            axisalignedbb = (new AxisAlignedBB((double)this.worldPosition.getX(), (double)this.worldPosition.getY(), (double)this.worldPosition.getZ(), (double)(this.worldPosition.getX() + 1), (double)(this.worldPosition.getY() + 1), (double)(this.worldPosition.getZ() + 1))).inflate(SRPConfig.turretFollow);

            for(EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityPStationaryArchitect.class, axisalignedbb)) {
               if (mob instanceof EntityDod || mob instanceof EntityDodSII || mob instanceof EntityDodSIII || mob instanceof EntityDodSIV) {
                  ++ccc;
               }
            }

            if (ccc == 0) {
               List<Entity> serverList = this.level.field_72996_f;
               int count = 0;

               for(int x = 0; x < serverList.size(); ++x) {
                  if (serverList.get(x) instanceof EntityPDispatcher) {
                     ++count;
                     if (count > SRPConfig.nexusDodCap || this.getDistanceSq((Entity)serverList.get(x)) < (double)(SRPConfig.nexusDodDis * SRPConfig.nexusDodDis)) {
                        if (SRPConfigSystems.useEvolution) {
                           SRPSaveData data = SRPSaveData.get(this.level);
                           data.setTotalKills(SRPSaveData.getDimId(this.level), this.killC * SRPConfig.reinforcerNidusMult, true, this.level, true, 45);
                        }

                        return;
                     }
                  }
               }

               if (SRPConfigSystems.useEvolution) {
                  SRPSaveData data = SRPSaveData.get(this.level);
                  if (ParasiteEventEntity.getRSchance(this.level) == (double)0.0F) {
                     data.setTotalKills(SRPSaveData.getDimId(this.level), this.killC * SRPConfig.reinforcerNidusMult, true, this.level, true, 46);
                     this.level.setBlock(this.getBlockPos(), Blocks.AIR.defaultBlockState());
                     this.killSelfTile();
                     return;
                  }
               }

               EntityDod dod = new EntityDod(this.level);
               dod.setPos((double)this.worldPosition.getX() + (double)0.5F, (double)(this.worldPosition.getY() + 1), (double)this.worldPosition.getZ() + (double)0.5F);
               if (!dod.level.noCollision(dod, dod.getBoundingBox()).isEmpty()) {
                  dod.remove();
               } else {
                  this.level.addFreshEntity(dod);
                  dod.particleStatus((byte)7);
                  if (SRPConfigSystems.rsSounds) {
                     if (SRPConfigSystems.disloGrowlNoise) {
                        if (SRPSaveData.get(this.level).getCurrentCode(SRPSaveData.getDimId(this.level), 15) == 0) {
                           dod.playSound(SRPSounds.DODSI.get(), 4.0F, 1.0F);
                        }
                     } else {
                        dod.playSound(SRPSounds.DODSI.get(), 4.0F, 1.0F);
                     }
                  }
               }
            }

            this.level.setBlock(this.getBlockPos(), Blocks.AIR.defaultBlockState());
            this.killSelfTile();
            return;
         }
      }

   }

   private void killSelfTile() {
      if (this.level != null) {
         this.func_145843_s();
         this.level.func_175713_t(this.worldPosition);
      }
   }

   public double getDistanceSq(Entity entityIn) {
      double d0 = (double)this.worldPosition.getX() - entityIn.getX();
      double d1 = (double)this.worldPosition.getY() - entityIn.getY();
      double d2 = (double)this.worldPosition.getZ() - entityIn.getZ();
      return d0 * d0 + d1 * d1 + d2 * d2;
   }
}