package com.example.scapeandrunparasites.entity.ai.misc;

import net.minecraft.entity.EntityType;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class EntityPCosmical extends EntityPMalleable {
    protected int shakeee;
    protected boolean canAvoidD;
    protected int showC;

    public EntityPCosmical(EntityType<? extends EntityPCosmical> type, World worldIn) {
        super(type, worldIn);
        this.type = 71;
        this.canAvoidD = true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.shakeee > 0) {
            --this.shakeee;
        }

        if (this.showC > -10) {
            --this.showC;
        }

        if (this.random.nextInt(10) == 0 && -10 >= this.showC) {
            this.showC = this.random.nextInt(1) * 60;
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level.isClientSide) {
            return false;
        } else if (this.canAvoidD) {
            this.shakeee = 15;
            this.showC = 15;
            this.level.broadcastEntityEvent(this, (byte) 41);
            return false;
        } else {
            return super.hurt(source, amount);
        }
    }

    public int shakingC() {
        return this.shakeee;
    }

    public int showC() {
        return this.showC;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case 41:
                this.shakeee = 15;
                this.showC = 15;
                break;
            default:
                super.handleEntityEvent(id);
        }
    }
}

