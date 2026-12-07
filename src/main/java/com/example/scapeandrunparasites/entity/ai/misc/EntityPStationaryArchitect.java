package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.block.BlockInfestedStain;
import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.projectile.EntityBomb;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPWorldData;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class EntityPStationaryArchitect extends EntityPStationary implements EntityCanSummon {
    protected int totalP;
    protected int actualP;
    protected boolean convert = true;
    protected int[] mobID;
    protected int[] mobPT;
    protected boolean rsSpawned = false;
    protected byte stage;
    protected float body;
    public int neededTime;
    protected int actualTime;
    protected int topParticles;
    private boolean canGrowTo;
    private int bombC;

    public EntityPStationaryArchitect(EntityType<? extends EntityPStationaryArchitect> type, World worldIn) {
        super(type, worldIn);
        this.killcount = -10.0D;
        this.canD = SRPConfig.rsDespawn;
        this.canGrowTo = true;
        this.borderOrb = -1;
    }

    public void setCanGrowTo(boolean in) {
        this.canGrowTo = in;
    }

    public void setConvert(boolean in) {
        this.convert = in;
    }

    public int setGT(int minGrowTime, int maxGrowTime) {
        int atm = maxGrowTime - minGrowTime + 1;
        return atm > 0 && maxGrowTime > minGrowTime ? this.random.nextInt(atm) + minGrowTime : 1;
    }

    public void setActualT(int in) {
        if (this.canGrowTo) {
            this.actualTime = in;
        }
    }

    public int getActualT() {
        return this.actualTime;
    }

    public int getNeededTime() {
        return this.neededTime;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.topParticles > 0) {
            --this.topParticles;
        }

        this.freeDead();
        if (this.bombC > 0) {
            --this.bombC;
        }
    }

    @Override
    protected ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        Item wea = player.getItemBySlot(EquipmentSlotType.MAINHAND).getItem();
        if (wea == SRPItems.itemEvolve.get()) {
            this.canChangeVariant = true;
            this.setActualT(100000000);
        }
        return super.mobInteract(player, hand);
    }

    protected void freeDead() {
        if (!this.level.isClientSide && !this.isAlive()) {
            if (this.convert || this.getRSChance(this.phaseCreated) == 0.0D) {
                World world = this.level;
                BlockPos floor = this.blockPosition().below();
                BlockState floorState = world.getBlockState(floor);
                Block bbb = floorState.getBlock();
                if (bbb == SRPBlocks.InfestedStain.get() || bbb == SRPBlocks.InfestedRubble.get()) {
                    int meta = floorState.hasProperty(BlockInfestedStain.STAGE) ? floorState.getValue(BlockInfestedStain.STAGE) : 0;
                    if (SRPConfigSystems.rsBlockRevertStage >= meta && this.stage >= meta || this.getRSChance(this.phaseCreated) == 0.0D) {
                        BlockState revertState = SRPBlocks.InfestedStain.get().defaultBlockState().setValue(BlockInfestedStain.STAGE, 5);
                        this.level.setBlockAndUpdate(floor, revertState);
                        world.getBlockTicks().scheduleTick(floor, revertState.getBlock(), 40);
                    }
                }
            }

            if (this.rsSpawned) {
                SRPWorldData data = SRPWorldData.get(this.level);
                data.setCurrentV(-1);
            }
        }
    }

    public float getBODY() {
        return this.body;
    }

    public byte getStageV() {
        return this.stage;
    }

    @Override
    public void addID(int id, int points) {
        for (int i = 0; this.mobID.length > i; ++i) {
            if (this.mobID[i] == -777) {
                this.mobID[i] = id;
                this.mobPT[i] = points;
                return;
            }
        }
    }

    @Override
    public int IDable() {
        int flag = 0;
        for (int i = 0; this.mobID.length > i; ++i) {
            if (this.mobID[i] == -777) {
                ++flag;
            }
        }
        if (flag > this.totalP) {
            flag = this.totalP;
        }
        return flag;
    }

    @Override
    public void checkID() {
        for (int i = 0; this.mobID.length > i; ++i) {
            if (this.mobID[i] > 0) {
                Entity flag = this.level.getEntity(this.mobID[i]);
                if (flag == null) {
                    this.mobID[i] = -777;
                    int negative = this.mobPT[i] * -1;
                    this.setActualParasites(negative);
                }
            }
        }
    }

    @Override
    public int[] getIDList() {
        return this.mobID;
    }

    @Override
    public int[] getPointList() {
        return this.mobPT;
    }

    @Override
    public int getTotalParasites() {
        return this.totalP;
    }

    @Override
    public int getActualParasites() {
        return this.actualP;
    }

    @Override
    public void setActualParasites(int i) {
        this.actualP += i;
    }

    public void setRSSpawned(boolean in) {
        this.rsSpawned = in;
    }

    public boolean getRSSpawned() {
        return this.rsSpawned;
    }

    public abstract float getBombDamage();

    @Override
    public boolean isPersistenceRequired() {
        return SRPBiomes.BIOME_PARASITE_KEY.location().equals(this.level.getBiome(this.blockPosition()).getRegistryName()) ? true : super.isPersistenceRequired();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float red = this.getParasiteStatus() == 0 ? 0.4F : 1.0F;
        boolean flag = super.hurt(source, amount * red);
        if (flag && this.bombC == 0 && source != DamageSource.OUT_OF_WORLD) {
            if (!(source.getEntity() instanceof LivingEntity)) {
                return flag;
            }
            if (source.getEntity().distanceToSqr(this) > 36.0D) {
                return flag;
            }

            for (int i = 0; this.stage * 2 > i; ++i) {
                double d0 = (double) ((float) this.getX() + this.level.random.nextFloat());
                double d1 = (double) ((float) this.getY() + this.level.random.nextFloat());
                double d2 = (double) ((float) this.getZ() + this.level.random.nextFloat());
                double d3 = d0 - this.getX();
                double d4 = d1 - this.getY();
                double d5 = d2 - this.getZ();
                double d6 = (double) MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
                d3 /= d6;
                d4 /= d6;
                d5 /= d6;
                double d7 = 0.5D / (d6 / 4.0D + 0.1D);
                d7 *= (double) (this.level.random.nextFloat() * this.level.random.nextFloat() + 0.65F);
                d3 *= d7;
                d4 = d4 * d7 * (double) this.stage * 3.0D;
                d5 *= d7;
                EntityBomb bomb = new EntityBomb(this.level, this, false);
                bomb.setFuse(60);
                bomb.setStren(0.0F);
                bomb.setSkin(1);
                bomb.setDamage(this.getBombDamage(), this.stage);
                bomb.xRot -= -20.0F;
                bomb.copyPosition(this);
                bomb.setMotion(d3, d4, d5, 0.35D, (double) ((float) this.stage / 10.0F * 2.0F));
                this.level.addFreshEntity(bomb);
                bomb.updateSTR();
            }

            this.bombC = 80;
        }
        return flag;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("belongtors", this.getRSSpawned());
        compound.putInt("tickse", this.actualTime);
        compound.putInt("neededtime", this.neededTime);
        compound.putBoolean("cangrowto", this.canGrowTo);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("belongtors", 99)) {
            this.setRSSpawned(compound.getBoolean("belongtors"));
        }
        if (compound.contains("tickse", 99)) {
            this.actualTime = compound.getInt("tickse");
        }
        if (compound.contains("neededtime", 99)) {
            this.neededTime = compound.getInt("neededtime");
        }
        if (compound.contains("cangrowto", 99)) {
            this.canGrowTo = compound.getBoolean("cangrowto");
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 12) {
            this.topParticles = 20;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public void spawnParticlesTop(SRPEnumParticle particleType, int r, int g, int b) {
        double d0 = this.random.nextGaussian() * 0.02D;
        double d1 = this.random.nextGaussian() * 0.02D;
        double d2 = this.random.nextGaussian() * 0.02D;
        ParticleSpawner.spawnParticle(
                particleType,
                this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(),
                this.getY() + (double) this.getBbHeight() + (double) this.random.nextFloat() * ((double) (this.getBbHeight() - this.getEyeHeight()) + 0.5D),
                this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(),
                d0, d1, d2, r, g, b
        );
    }
}