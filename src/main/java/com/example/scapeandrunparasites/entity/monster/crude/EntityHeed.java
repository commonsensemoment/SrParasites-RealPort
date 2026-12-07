package com.example.scapeandrunparasites.entity.monster.crude;

import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.EntityParasiticScent;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPCrude;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class EntityHeed extends EntityPCrude implements EntityBodyParts {
    private EntityBody head;
    private int scentCool;
    private int border;
    private boolean skillThrow;

    public EntityHeed(EntityType<? extends EntityHeed> type, World worldIn) {
        super(type, worldIn);
        this.maxUpStep = 1.0F;
        this.noCulling = true;
        this.type = 31;
        this.skillThrow = false;
        if (SRPConfig.mobattacking) {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, !SRPConfigSystems.useOneMind, false, new Predicate<LivingEntity>() {
                @Override
                public boolean test(@Nullable LivingEntity entity) {
                    return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                }
            }, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
        }

        this.head = new EntityBody(this, 1.8F, 1.8F, 1.0F, 2.1F, 0.3F, 1, 1, false, 0.2F);
        this.scentCool = 1000;
    }

    public EntityHeed(World worldIn) {
        this(SRPEntities.HEED.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 63;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.095D));
        this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, 1.5D, 3, 20, 0));
        this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3D, false, 8.0D, 10));
        this.goalSelector.addGoal(2, new EntityAISkill(this, 200, 20, false, 1));
        this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 2, 16));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.HEED_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.HEED_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.HEED_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.HEED_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        --this.scentCool;
        if (0 > this.scentCool && this.srpTicks == 10 && SRPConfigSystems.useScent && this.level instanceof ServerWorld) {
            int count = this.level.getEntitiesOfClass(EntityParasiticScent.class, this.getBoundingBox().inflate(256.0D)).size();
            if (count > SRPConfigSystems.scentCap) {
                return;
            }

            if (this.getTarget() != null) {
                EntityParasiticScent sss = new EntityParasiticScent(this.level);
                sss.copyPosition(this.getTarget());
                sss.setTargetToKill(this.getTarget(), false);
                sss.setDieToE(true);
                sss.setCanFollow(true);
                this.level.addFreshEntity(sss);
                this.scentCool = 1000;
            }
        }

        this.head.tick();
    }

    @Override
    public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
        if (this.random.nextBoolean()) {
            SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), this, 80, 0);
        }
        return this.hurt(source, amount * 3.0F);
    }

    @Override
    public void setBodyPartDead(int id) {
    }

    @Override
    public void remove() {
        if (this.head != null) {
            this.head.remove();
        }
        super.remove();
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 1.5F;
    }

    @Override
    public void killed(ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
        this.particleStatus((byte) 5);
    }

    @Override
    public boolean getFinished(byte attID) {
        if (attID == 1) {
            return this.skillThrow;
        }
        return super.getFinished(attID);
    }

    @Override
    public void setFinished(byte attID, boolean in) {
        if (attID == 1) {
            this.skillThrow = in;
            return;
        }
        super.setFinished(attID, in);
    }

    @Override
    public void doSpecialSkill(byte id) {
        if (id == 1) {
            this.throwBlock();
            return;
        }
        super.doSpecialSkill(id);
    }

    private void throwBlock() {
        AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(1.5D);
        for (EntityParasiteBase entityIn : this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
            if (entityIn != this && SRPConfigSystems.rageEnable) {
                entityIn.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 1200, 0, false, false));
            }
        }
        this.skillThrow = true;
        this.setParasiteStatus(0);
        this.border = 0;
    }
}
