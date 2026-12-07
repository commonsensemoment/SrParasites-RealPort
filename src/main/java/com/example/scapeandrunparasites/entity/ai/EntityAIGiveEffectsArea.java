package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import java.util.List;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.registries.ForgeRegistries;

public class EntityAIGiveEffectsArea extends Goal {
    EntityParasiteBase parent;
    private int attackTimer = 0;
    private int bRange;
    private int bCooldown;
    private String[] effects;

    public EntityAIGiveEffectsArea(EntityParasiteBase parent, int cooldown, int range, String[] in) {
        this.parent = parent;
        this.bRange = range;
        this.bCooldown = cooldown;
        this.effects = in;
    }

    @Override
    public boolean canUse() {
        return true;
    }

    @Override
    public void tick() {
        ++this.attackTimer;
        if (this.attackTimer >= 60) {
            this.BuffParasites();
            this.attackTimer -= this.bCooldown;
        }
    }

    protected void BuffParasites() {
        AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.parent.blockPosition())).inflate((double) this.bRange);
        List<EntityParasiteBase> moblist = this.parent.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb);

        for (String i : this.effects) {
            if (i == null) {
                continue;
            }
            String[] here = i.split(";");
            if (3 > here.length) {
                continue;
            }
            Effect potionE = ForgeRegistries.POTIONS.getValue(new ResourceLocation(here[2]));
            if (potionE != null) {
                int duration = Integer.parseInt(here[0]) * 20;
                int amp = Integer.parseInt(here[1]);

                for (EntityParasiteBase mob : moblist) {
                    if (mob != this.parent) {
                        mob.addEffect(new EffectInstance(potionE, duration, amp, false, false));
                    }
                }
            }
        }
    }
}


