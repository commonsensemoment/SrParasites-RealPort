package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityEmanaAdapted;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityNak;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityEmana;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.ArrayList;
import java.util.Collections;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntityProjectileSpineball extends EntitySRPProjectile {
    private float damage;
    private int duration;
    private int amp;
    private double item;

    public EntityProjectileSpineball(EntityType<? extends EntityProjectileSpineball> type, World worldIn) {
        super(type, worldIn);
    }

    public EntityProjectileSpineball(World worldIn) {
        this(SRPEntities.SPINE_BALL.get(), worldIn);
    }

    public EntityProjectileSpineball(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ, float projDamage) {
        super(SRPEntities.SPINE_BALL.get(), worldIn, shooter, accelX, accelY, accelZ);
        this.damage = projDamage;
    }

    @Override
    protected IParticleData getTrailParticle() {
        return ParticleTypes.ITEM_SLIME;
    }

    public void setDurationAmplifier(int duration, int amplifier) {
        this.duration = duration * 20;
        this.amp = amplifier - 1;
    }

    public void setGearDamage(double in) {
        this.item = in;
    }

    @Override
    protected void onHit(RayTraceResult result) {
        if (!this.level.isClientSide) {
            Entity owner = this.getOwner();
            if (result.getType() == RayTraceResult.Type.ENTITY) {
                Entity hit = ((EntityRayTraceResult) result).getEntity();
                if (hit instanceof LivingEntity) {
                    LivingEntity target = (LivingEntity) hit;
                    if (target instanceof EntityParasiteBase && !(target instanceof EntityNak)) {
                        this.remove();
                        return;
                    }

                    boolean primitive = false;
                    EntityParasiteBase shooter = owner instanceof EntityParasiteBase ? (EntityParasiteBase) owner : null;
                    if (shooter instanceof EntityEmana) {
                        primitive = true;
                    }

                    DamageSource damagesource = owner == null ? DamageSource.indirectMagic(this, this) : DamageSource.indirectMagic(this, owner);
                    target.hurt(damagesource, this.damage);
                    target.addEffect(new EffectInstance(Effects.POISON, this.duration, this.amp));
                    this.attackEntityAsMobMinimum(target, shooter);
                    this.damageArmor(target, this.item);
                    if (0.0F >= target.getHealth() && primitive && shooter != null && shooter.isAlive()) {
                        double k = shooter.getKillC();
                        ++k;
                        shooter.setKillC(k);
                        shooter.particleStatus((byte) 5);
                        if (k > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
                            ParasiteEventEntity.spawnNext(shooter, new EntityEmanaAdapted(this.level), true, true);
                        }
                    }
                }
            }

            this.remove();
        }
    }

    private void damageArmor(LivingEntity target, double percen) {
        ArrayList<ItemStack> off = new ArrayList<ItemStack>();
        Iterable<ItemStack> gear = target.getArmorSlots();
        if (gear != null && !gear.equals(Collections.emptyList())) {
            for (ItemStack part : gear) {
                if (!part.isEmpty() && part.isDamageableItem()) {
                    off.add(part);
                }
            }

            if (!off.isEmpty()) {
                for (ItemStack part : off) {
               if ((double)part.getMaxDamage() * SRPConfigSystems.corrNot < (double)(part.getMaxDamage() - part.func_77952_i())) {
                    part.hurtAndBreak((int) ((double) part.getMaxDamage() * percen), target, (p) -> p.broadcastBreakEvent(EquipmentSlotType.CHEST));
                }
            }
        }
    }
   }
}

