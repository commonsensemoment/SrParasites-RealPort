package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.TargetGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.EntityPredicates;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.common.ForgeHooks;

public class EntityAINearestAttackableTargetStatus<T extends LivingEntity> extends TargetGoal {
    protected final Class<T> targetClass;
    private final int targetChance;
    protected final Sorter sorter;
    protected final Predicate<? super T> targetEntitySelector;
    protected final EntityPredicate targetConditions;
    protected T targetEntity;
    protected double sneakPPP;
    protected float inviPPP;

    public EntityAINearestAttackableTargetStatus(EntityParasiteBase creature, Class<T> classTarget, boolean checkSight) {
        this(creature, classTarget, checkSight, false);
    }

    public EntityAINearestAttackableTargetStatus(EntityParasiteBase creature, Class<T> classTarget, boolean checkSight, boolean onlyNearby) {
        this(creature, classTarget, 10, checkSight, onlyNearby, (Predicate<? super T>) null, 0.8D, 0.7F);
    }

    public EntityAINearestAttackableTargetStatus(EntityParasiteBase creature, Class<T> classTarget, int chance, boolean checkSight, boolean onlyNearby, @Nullable final Predicate<? super T> targetSelector, double sneakP, float inviP) {
        super(creature, checkSight, onlyNearby);
        this.targetClass = classTarget;
        this.targetChance = chance;
        this.sorter = new Sorter(creature);
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
        this.targetConditions = (new EntityPredicate()).range(this.getFollowDistance()).selector(new Predicate<LivingEntity>() {
            @Override
            public boolean test(@Nullable LivingEntity entity) {
                if (entity == null || !classTarget.isInstance(entity)) {
                    return false;
                }
                T cast = classTarget.cast(entity);
                if (targetSelector != null && !targetSelector.test(cast)) {
                    return false;
                }
                return EntityPredicates.NO_CREATIVE_OR_SPECTATOR.test(entity);
            }
        });
        this.targetEntitySelector = new Predicate<T>() {
            @Override
            public boolean test(@Nullable T p_apply_1_) {
                if (p_apply_1_ == null) {
                    return false;
                } else if (targetSelector != null && !targetSelector.test(p_apply_1_)) {
                    return false;
                } else {
                    return !EntityPredicates.NO_CREATIVE_OR_SPECTATOR.test(p_apply_1_) ? false : EntityAINearestAttackableTargetStatus.this.canAttack(p_apply_1_, EntityAINearestAttackableTargetStatus.this.targetConditions);
                }
            }
        };
        this.sneakPPP = sneakP;
        this.inviPPP = inviP;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean canUse() {
        if ((0 >= this.targetChance || this.mob.getRandom().nextInt(this.targetChance) == 0) && ((EntityParasiteBase) this.mob).getParasiteStatus() == 0) {
            if (this.targetClass != PlayerEntity.class && this.targetClass != ServerPlayerEntity.class) {
                List<T> list = this.mob.level.getEntitiesOfClass(this.targetClass, this.getTargetableArea(this.getFollowDistance()), this.targetEntitySelector);
                if (list.isEmpty()) {
                    return false;
                } else {
                    Collections.sort(list, this.sorter);
                    this.targetEntity = list.get(0);
                    return true;
                }
            } else {
                this.targetEntity = (T) this.getNearest(this.mob.getX(), this.mob.getY() + (double) this.mob.getEyeHeight(), this.mob.getZ(), this.getFollowDistance(), this.getFollowDistance(), (Predicate<PlayerEntity>) this.targetEntitySelector);
                return this.targetEntity != null;
            }
        } else {
            return false;
        }
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse();
    }

    @Nullable
    private PlayerEntity getNearest(double posX, double posY, double posZ, double maxXZDistance, double maxYDistance, @Nullable Predicate<PlayerEntity> predicate) {
        double d0 = -1.0D;
        PlayerEntity entityplayer = null;
        List<? extends PlayerEntity> players = this.mob.level.players();

        for (int j2 = 0; players.size() > j2; ++j2) {
            PlayerEntity entityplayer1 = players.get(j2);
            if (!entityplayer1.abilities.invulnerable && entityplayer1.isAlive() && !entityplayer1.isSpectator() && (predicate == null || predicate.test(entityplayer1))) {
                double d1 = entityplayer1.distanceToSqr(posX, entityplayer1.getY(), posZ);
                double d2 = maxXZDistance;
                if (entityplayer1.isShiftKeyDown()) {
                    d2 = maxXZDistance * this.sneakPPP;
                }

                if (entityplayer1.isInvisible()) {
                    float f = entityplayer1.getArmorCoverPercentage();
                    if (0.1F > f && this.inviPPP != 1.0F) {
                        f = 0.1F;
                    }
                    d2 *= (double) (this.inviPPP * f);
                }

                d2 = ForgeHooks.getPlayerVisibilityDistance(entityplayer1, d2, maxYDistance);
                if ((0.0D > maxYDistance || maxYDistance * maxYDistance > Math.abs(entityplayer1.getY() - posY)) && (0.0D > maxXZDistance || d2 * d2 > d1) && (d0 == -1.0D || d0 > d1)) {
                    d0 = d1;
                    entityplayer = entityplayer1;
                }
            }
        }

        return entityplayer;
    }

    protected AxisAlignedBB getTargetableArea(double targetDistance) {
        return this.mob.getBoundingBox().inflate(targetDistance, 4.0D, targetDistance);
    }

    @Override
    public void start() {
        this.mob.setTarget(this.targetEntity);
        if (SRPConfigSystems.useOneMind && ParasiteEventEntity.alertOthers((EntityParasiteBase) this.mob, this.targetEntity, this.mob.level, 4)) {
            this.mob.addEffect(new EffectInstance(SRPPotions.SENS_E.get(), 300, 3, false, false));
        }
        super.start();
    }

    public static class Sorter implements Comparator<Entity> {
        private final Entity entity;

        public Sorter(Entity entityIn) {
            this.entity = entityIn;
        }

        @Override
        public int compare(Entity p_compare_1_, Entity p_compare_2_) {
            double d0 = this.entity.distanceToSqr(p_compare_1_);
            double d1 = this.entity.distanceToSqr(p_compare_2_);
            if (d1 > d0) {
                return -1;
            } else {
                return d0 > d1 ? 1 : 0;
            }
        }
    }
}
