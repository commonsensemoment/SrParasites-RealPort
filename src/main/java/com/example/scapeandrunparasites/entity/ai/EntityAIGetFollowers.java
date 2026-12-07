package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import java.util.List;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.AxisAlignedBB;

public class EntityAIGetFollowers extends Goal {
    private final EntityParasiteBase parent;
    private int version;
    private int searchRange;

    public EntityAIGetFollowers(EntityParasiteBase in, int mobVersion, int range) {
        this.parent = in;
        this.version = mobVersion;
        this.searchRange = range;
    }

    @Override
    public boolean canUse() {
        return this.parent.tickCount % 20 == 0 && this.parent.getParasiteFollowing() == null && this.parent.getTarget() == null;
    }

    @Override
    public void tick() {
        AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.parent.getX(), this.parent.getY(), this.parent.getZ(), this.parent.getX() + 1.0D, this.parent.getY() + 1.0D, this.parent.getZ() + 1.0D)).inflate((double) this.searchRange, 2.0D, (double) this.searchRange);
        List<EntityParasiteBase> moblist = this.parent.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb);
        switch (this.version) {
            case 1:
                for (EntityParasiteBase mob : moblist) {
                    if (mob != this.parent && this.parent.canSee(mob) && mob.isAlive() && 31 > mob.getParasiteType()) {
                        if (mob.getParasiteFollowing() == null || 10 >= mob.getParasiteFollowing().getParasiteType()) {
                            mob.setParasiteToFollow(this.parent);
                            return;
                        }
                    }
                }
                break;
            case 2:
                for (EntityParasiteBase mob : moblist) {
                    if (mob != this.parent && this.parent.canSee(mob) && mob.isAlive() && 41 > mob.getParasiteType()) {
                        if (mob.getParasiteFollowing() == null || 30 >= mob.getParasiteFollowing().getParasiteType()) {
                            mob.setParasiteToFollow(this.parent);
                            return;
                        }
                    }
                }
                break;
            case 3:
                for (EntityParasiteBase mob : moblist) {
                    if (mob != this.parent && this.parent.canSee(mob) && mob.isAlive() && 41 > mob.getParasiteType()) {
                        if (mob.getParasiteFollowing() == null || 40 >= mob.getParasiteFollowing().getParasiteType()) {
                            mob.setParasiteToFollow(this.parent);
                            return;
                        }
                    }
                }
                break;
            case 4:
                for (EntityParasiteBase mob : moblist) {
                    if (mob != this.parent && this.parent.canSee(mob) && mob.isAlive() && 61 > mob.getParasiteType()) {
                        if (mob.getParasiteFollowing() == null || 60 >= mob.getParasiteFollowing().getParasiteType()) {
                            mob.setParasiteToFollow(this.parent);
                            break;
                        }
                    }
                }
                break;
        }
    }
}
