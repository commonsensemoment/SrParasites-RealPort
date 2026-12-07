package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.LivingEntity;

public class EntityAIAttackMeleeStatusAOE extends EntityAIAttackMeleeStatus {
    private double attack;
    private boolean ignoreM;

    public EntityAIAttackMeleeStatusAOE(EntityParasiteBase creature, double speedIn, boolean useLongMemory, double runningD, double attackD) {
        super(creature, speedIn, useLongMemory, runningD, 10);
        this.attack = attackD * attackD;
        this.ignoreM = false;
    }

    public EntityAIAttackMeleeStatusAOE(EntityParasiteBase creature, double speedIn, boolean useLongMemory, double runningD, double attackD, boolean IM) {
        super(creature, speedIn, useLongMemory, runningD, 10);
        this.attack = attackD * attackD;
        this.ignoreM = IM;
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target, double distance) {
        if (!this.isTargetParasite(target)) {
            if (this.attack >= distance && this.attacker.canSee(target)) {
                if (!this.ignoreM) {
                    this.attacker.getNavigation().moveTo(target, 0.0D);
                }

                if (0 >= this.attackTick) {
                    this.attackTick = 20;
                    EntityCutomAttack thisA = (EntityCutomAttack) this.attacker;
                    thisA.attackEntityAsMobAOE(target);
                }
            }
        }
    }
}

