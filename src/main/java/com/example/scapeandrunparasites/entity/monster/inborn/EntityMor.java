package com.example.scapeandrunparasites.entity.monster.inborn;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.util.SRPAttributes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.World;

public class EntityMor extends EntityParasiteBase {
    public EntityMor(EntityType<? extends EntityMor> type, World worldIn) {
        super(type, worldIn);
        this.xpReward = SRPAttributes.XP_LiTTLE;
        this.goalSelector.removeGoal(this.folow);
        this.type = 7;
        this.killcount = -10.0D;
    }

    public EntityMor(World worldIn) {
        this(SRPEntities.MOR.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 305;
    }

    @Override
    protected void registerGoals() {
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

    @Override
    public void aiStep() {
        super.aiStep();
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, net.minecraft.entity.EntitySize sizeIn) {
        return 0.8F;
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

