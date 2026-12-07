package com.example.scapeandrunparasites.entity.tile;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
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

    @Override
    public void tick() {
        if (this.level != null && !this.level.isClientSide) {
            ++this.ticksSinceSync;
            if (this.ticksSinceSync % 20 != 0) {
                return;
            }

            double coll = 0.0D;
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(
                    (double) this.worldPosition.getX(), (double) this.worldPosition.getY(), (double) this.worldPosition.getZ(),
                    (double) (this.worldPosition.getX() + 1), (double) (this.worldPosition.getY() + 1), (double) (this.worldPosition.getZ() + 1)))
                    .inflate(16.0D);

            for (EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
                if (mob.getKillC() > 1.0D) {
                    coll += mob.getKillC();
                    mob.setKillC(0.0D);
                }
            }

            if (coll != 0.0D) {
                this.killC += (int) coll;
                this.setChanged();
            }

            if (this.killC > SRPConfig.reinforcerNidusValue) {
                int ccc = 0;
                axisalignedbb = (new AxisAlignedBB(
                        (double) this.worldPosition.getX(), (double) this.worldPosition.getY(), (double) this.worldPosition.getZ(),
                        (double) (this.worldPosition.getX() + 1), (double) (this.worldPosition.getY() + 1), (double) (this.worldPosition.getZ() + 1)))
                        .inflate(SRPConfig.turretFollow);

                // TODO: Replace registry name checks with instanceof EntityDod / EntityDodSII / EntityDodSIII / EntityDodSIV / EntityPStationaryArchitect once ported
                int chunkArchitectCount = 0;
                for (EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
                    ResourceLocation regName = mob.getType().getRegistryName();
                    if (regName != null) {
                        String path = regName.getPath();
                        if (path.equals("dod") || path.equals("dodsii") || path.equals("dodsiii") || path.equals("dodsiv")) {
                            ++ccc;
                        }
                        if (path.startsWith("dod") || path.startsWith("beckon") || path.startsWith("dispatcher") || path.startsWith("venkrol")) {
                            ++chunkArchitectCount;
                        }
                    }
                }

                if (ccc == 0) {
                    if (chunkArchitectCount == 0) {
                        if (SRPConfigSystems.useEvolution) {
                            SRPSaveData data = SRPSaveData.get(this.level);
                            if (this.getRSChance(data.getEvolutionPhase(SRPSaveData.getDimId(this.level))) == 0.0D) {
                                data.setTotalKills(SRPSaveData.getDimId(this.level), this.killC * SRPConfig.reinforcerNidusMult, true, this.level, true);
                                this.level.setBlockAndUpdate(this.getBlockPos(), Blocks.AIR.defaultBlockState());
                                return;
                            }
                        }

                        // TODO: Replace ForgeRegistries lookup with new EntityDod(this.level) once EntityDod is ported
                        EntityType<?> dodType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation("srparasites", "dod"));
                        Entity dod = dodType != null ? dodType.create(this.level) : null;
                        if (dod != null) {
                            dod.setPos((double) this.worldPosition.getX() + 0.5D, (double) (this.worldPosition.getY() + 1), (double) this.worldPosition.getZ() + 0.5D);
                            if (!dod.level.noCollision(dod, dod.getBoundingBox())) {
                                dod.remove();
                            } else {
                                this.level.addFreshEntity(dod);
                                if (dod instanceof EntityParasiteBase) {
                                    ((EntityParasiteBase) dod).particleStatus((byte) 7);
                                }
                                if (SRPConfigSystems.rsSounds) {
                                    dod.playSound(SRPSounds.DODSI.get(), 4.0F, 1.0F);
                                }
                            }
                        }
                    } else if (SRPConfigSystems.useEvolution) {
                        SRPSaveData data = SRPSaveData.get(this.level);
                        data.setTotalKills(SRPSaveData.getDimId(this.level), this.killC * SRPConfig.reinforcerNidusMult, true, this.level, true);
                    }
                }

                this.level.setBlockAndUpdate(this.getBlockPos(), Blocks.AIR.defaultBlockState());
            }
        }
    }

    public double getRSChance(byte in) {
        switch (in) {
            case 1:
                return SRPConfigSystems.reinforcementSystemChanceOne;
            case 2:
                return SRPConfigSystems.reinforcementSystemChanceTwo;
            case 3:
                return SRPConfigSystems.reinforcementSystemChanceThree;
            case 4:
                return SRPConfigSystems.reinforcementSystemChanceFour;
            case 5:
                return SRPConfigSystems.reinforcementSystemChanceFive;
            case 6:
                return SRPConfigSystems.reinforcementSystemChanceSix;
            case 7:
                return SRPConfigSystems.reinforcementSystemChanceSeven;
            case 8:
                return SRPConfigSystems.reinforcementSystemChanceEight;
            default:
                return 0.0D;
        }
    }
}