package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import java.util.function.Predicate;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public abstract class EntityPCrude extends EntityParasiteBase {
   public EntityPCrude(EntityType<? extends EntityPCrude> type, World worldIn) {
      super(type, worldIn);
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, false, false, (Predicate)null, (double)1.0F, 1.0F));
      this.setScentHPMultiplier(1.5F);
   }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level.isClientSide && this.random.nextInt(25) == 0) {
            for (int i = 0; 1 >= i; ++i) {
                this.spawnParticlesGoreBox(SRPEnumParticle.GSPLASH, 0, -1, -1, 0.1D, 0.0D);
            }
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        if (distance >= 60.0F) {
            return super.causeFallDamage(distance, damageMultiplier);
        }
        return false;
    }
}

