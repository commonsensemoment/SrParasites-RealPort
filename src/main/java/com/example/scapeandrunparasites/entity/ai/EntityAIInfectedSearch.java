package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityCanMelt;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import java.util.List;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

public class EntityAIInfectedSearch extends Goal {
    private final EntityParasiteBase parent;
    private World world;
    private double moveSpeed;

   public EntityAIInfectedSearch(EntityParasiteBase animal, double speedIn) {
      this.parent = animal;
      this.world = animal.level;
      this.moveSpeed = speedIn;
      this.parentID = animal.getId();
   }

    public EntityAIInfectedSearch(EntityParasiteBase animal, double speedIn, boolean melt) {
        this.parent = animal;
        this.world = animal.level;
        this.moveSpeed = speedIn;
        this.canmelt = melt;
    }

    @Override
    public boolean canUse() {
        if (this.parent.tickCount % 40 == 0) {
            return false;
        } else {
            return this.parent.getTarget() != null ? false : this.LeshCount();
        }
    }

    @Override
    public void stop() {
    }

    @Override
    public void tick() {
        if (this.parent.tickCount % 20 == 0 && !(0.0D > this.parent.getKillC())) {
            int count = 0;
            ModifiableAttributeInstance followAttr = this.parent.getAttribute(Attributes.FOLLOW_RANGE);
            double range = followAttr != null ? followAttr.getValue() : 32.0D;
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.parent.getX(), this.parent.getY(), this.parent.getZ(), this.parent.getX() + 1.0D, this.parent.getY() + 1.0D, this.parent.getZ() + 1.0D)).inflate(range);
            List<EntityPInfected> moblist = this.parent.level.getEntitiesOfClass(EntityPInfected.class, axisalignedbb);

            for (EntityLesh mob : this.parent.level.getEntitiesOfClass(EntityLesh.class, axisalignedbb)) {
                if (mob != null) {
                    ++count;
                }
            }

         if (count >= 3) {
                EntityCanMelt meh = (EntityCanMelt) this.parent;
                meh.melt();
            } else {
                for (EntityPInfected mob : moblist) {
                    if (mob != null && mob != this.parent && mob instanceof EntityCanMelt && this.parent.canSee(mob) && mob.getTarget() == null) {
                        EntityCanMelt meh = (EntityCanMelt) mob;
                        if (!meh.isMelting()) {
                            ++count;
                            meh.melt();
                     if (count >= 3) {
                                EntityCanMelt moh = (EntityCanMelt) this.parent;
                                moh.melt();
                                return;
                            }
                        }
                    }
                }

                    EntityCanMelt out = (EntityCanMelt) this.parent;
                    out.melt();
                }
            }
        }

    protected boolean LeshCount() {
        int countL = 0;
        int countI = 0;
        ModifiableAttributeInstance followAttr = this.parent.getAttribute(Attributes.FOLLOW_RANGE);
        double range = followAttr != null ? followAttr.getValue() : 32.0D;
        AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.parent.getX(), this.parent.getY(), this.parent.getZ(), this.parent.getX() + 1.0D, this.parent.getY() + 1.0D, this.parent.getZ() + 1.0D)).inflate(range);

        for (EntityParasiteBase mob : this.parent.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
            if (mob != null) {
                if (mob instanceof EntityLesh && this.parent.canSee(mob)) {
                    EntityLesh meh = (EntityLesh) mob;
                    countL += meh.getTimes();
                }

                if (mob != this.parent && this.parent.canSee(mob) && mob instanceof EntityCanMelt && mob.getTarget() == null) {
                    EntityCanMelt meh = (EntityCanMelt) mob;
                    if (!meh.isMelting()) {
                        ++countI;
                    }
                }
            }
        }

      if (countL >= 1 && countL <= 3) {
            EntityCanMelt meh = (EntityCanMelt) this.parent;
            meh.melt();
            return false;
        } else {
            return countI >= 3;
        }
    }
}
