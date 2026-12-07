package com.example.scapeandrunparasites.util;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobEntity;
import net.minecraft.pathfinding.GroundPathNavigator;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class PathNavigateClimberStatus extends GroundPathNavigator {
    private BlockPos pathToPosition;

    public PathNavigateClimberStatus(MobEntity entityLivingIn, World worldIn) {
        super(entityLivingIn, worldIn);
    }

    @Override
    public Path createPath(BlockPos pos, int accuracy) {
        this.pathToPosition = pos;
        return super.createPath(pos, accuracy);
    }

    @Override
    public Path createPath(Entity entityIn, int accuracy) {
        this.pathToPosition = entityIn.blockPosition();
        return super.createPath(entityIn, accuracy);
    }

    @Override
    public boolean moveTo(Entity entityIn, double speedIn) {
        Path path = this.createPath(entityIn, 0);
        if (path != null) {
            return this.moveTo(path, speedIn);
        } else {
            this.pathToPosition = entityIn.blockPosition();
            this.speedModifier = speedIn;
            return true;
        }
    }

    @Override
    public void tick() {
        if (!this.isDone()) {
            super.tick();
        } else if (this.pathToPosition != null && 2 >= ((EntityParasiteBase) this.mob).getParasiteStatus()) {
            double d0 = (double) (this.mob.getBbWidth() * this.mob.getBbWidth());
            if (!(this.mob.blockPosition().distSqr(this.pathToPosition) >= d0)
                    || !(this.mob.getY() <= (double) this.pathToPosition.getY())
                    && !(this.mob.blockPosition().distSqr(new BlockPos(this.pathToPosition.getX(), MathHelper.floor(this.mob.getY()), this.pathToPosition.getZ())) >= d0)) {
                this.pathToPosition = null;
            } else {
                this.mob.getMoveControl().setWantedPosition((double) this.pathToPosition.getX(), (double) this.pathToPosition.getY(), (double) this.pathToPosition.getZ(), this.speedModifier);
            }
        }
    }
}

