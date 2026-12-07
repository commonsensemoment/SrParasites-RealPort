package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.BlockPos;

public class EntityAIFlightLimits extends Goal {
    private final EntityParasiteBase parent;
    private int limit;
    private boolean fLimit;

    public EntityAIFlightLimits(EntityParasiteBase in, int limit, boolean flighLimit) {
        this.parent = in;
        this.limit = limit;
        this.fLimit = flighLimit;
    }

    @Override
    public boolean canUse() {
        return true;
    }

    @Override
    public void tick() {
        if (this.fLimit) {
            if (this.parent.getTarget() != null) {
                if (this.parent.getTarget().getY() + (double) this.limit > this.parent.getY()) {
                    this.parent.setDeltaMovement(this.parent.getDeltaMovement().add(0.0D, -0.04D, 0.0D));
                }
            } else {
                boolean ground = this.howMuchNeg(this.parent.blockPosition().below(1), 1);
                if (ground) {
                    this.parent.setDeltaMovement(this.parent.getDeltaMovement().add(0.0D, -0.04D, 0.0D));
                }
            }
        } else {
            boolean ground = this.howMuchPos(this.parent.blockPosition().below(1), 1);
            if (ground) {
                this.parent.setDeltaMovement(this.parent.getDeltaMovement().add(0.0D, 0.04D, 0.0D));
            }
        }
    }

    private boolean howMuchNeg(BlockPos y, int count) {
        if (1 > y.getY()) {
            return false;
        } else if (this.limit >= count) {
            if (this.parent.level.getBlockState(y).getBlock() == Blocks.AIR) {
                return this.howMuchNeg(y.below(), count + 1);
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    private boolean howMuchPos(BlockPos y, int count) {
        if (1 > y.getY()) {
            return false;
        } else if (this.limit >= count) {
            if (this.parent.level.getBlockState(y).getBlock() == Blocks.AIR) {
                return this.howMuchPos(y.below(), count + 1);
            } else {
                return true;
            }
        } else {
            return false;
        }
    }
}
