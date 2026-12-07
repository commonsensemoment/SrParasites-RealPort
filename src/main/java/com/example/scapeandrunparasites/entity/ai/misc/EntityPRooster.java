package com.example.scapeandrunparasites.entity.ai.misc;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityLeemB;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
public abstract class EntityPRooster extends EntityPStationaryArchitect {
    protected int leemRange;
    protected int leemRangeEffect;
    protected int leemBalls;
    protected int leemCooldown;
    protected int leemCooldownReset;
    public EntityPRooster(EntityType<? extends EntityPRooster> type, World worldIn) {
        super(type, worldIn);
    }
    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level.isClientSide) {
            if (this.srpTicks == 5) {
                this.removeEffect(SRPPotions.PIVOT_E.get());
            }
            if (this.srpTicks == 10 && 0 >= this.leemCooldown) {
                this.leemCooldown = this.leemCooldownReset;
                AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate((double) this.leemRangeEffect);
                for (EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
                    if (mob.isAlive() && !(mob instanceof EntityPRooster) && mob.getParasiteIDRegister() != 314) {
                        mob.addEffect(new EffectInstance(SRPPotions.PIVOT_E.get(), 300, this.stage - 1, false, false));
                        mob.SetRooter(this);
                    }
                }
            }
        }
    }
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level.isClientSide) {
            return false;
        } else {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate((double) (this.leemRange + 1), (double) this.leemRange, (double) (this.leemRange + 1));
            List<EntityLeemB> moblist = this.level.getEntitiesOfClass(EntityLeemB.class, axisalignedbb);
            if (moblist.isEmpty()) {
                this.spawnLeemB(this.leemBalls);
                return super.hurt(source, amount);
            } else {
                float part = amount / (float) moblist.size();
                for (EntityLeemB mob : moblist) {
                    mob.hurt(source, part);
                }
                return super.hurt(source, 0.0F);
            }
        }
    }
    protected void spawnLeemB(int in) {
        int cap = this.random.nextInt(this.leemBalls) + 1;
        for (int i = 0; cap > i; ++i) {
            ParasiteEventEntity.SummonM(this, new String[]{"srparasites:rooterball;1;1"}, this.leemRange, (LivingEntity) null);
        }
    }
    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
    }
    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
    }
}