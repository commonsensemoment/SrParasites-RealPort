package com.example.scapeandrunparasites.entity;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.network.SRPPacketEntityBodyHit;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.NetworkHooks;

public class EntityBody extends Entity {
    protected EntityParasiteBase parent;
    protected float damageMultiplier;
    private float eye;
    private float offx;
    private float offy;
    private float offz;
    private int inverted;
    private int partId;
    private boolean logicSide;
    private EntitySize partSize = EntitySize.scalable(1.0F, 1.0F);

    public EntityBody(EntityType<? extends EntityBody> type, World worldIn) {
        super(type, worldIn);
    }

    public EntityBody(EntityParasiteBase parent, float width, float height, float damageMultiplier, float offset, float offheight, int inv, int id, boolean side) {
        this(SRPEntities.ENTITY_BODY.get(), parent.level);
        this.setPartSize(width, height);
        this.parent = parent;
        this.damageMultiplier = damageMultiplier;
        this.eye = height * 0.8F;
        this.offx = offset;
        this.offy = offheight;
        this.offz = offset;
        this.inverted = inv;
        this.partId = id;
        this.logicSide = side;
    }

    public EntityBody(EntityParasiteBase parent, float width, float height, float damageMultiplier, float offset, float offheight, int inv, int id, boolean side, float eyes) {
        this(parent, width, height, damageMultiplier, offset, offheight, inv, id, side);
        this.eye = eyes;
    }

    protected void setPartSize(float width, float height) {
        this.partSize = EntitySize.scalable(width, height);
        this.refreshDimensions();
    }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        return this.partSize;
    }

    @Override
    public void tick() {
        if (this.parent == null) {
            this.remove();
        } else if (!this.parent.isAlive()) {
            this.remove();
        } else {
            if (this.logicSide) {
                this.updatePositionWithParentSides();
            } else {
                this.updatePositionWithParentFront();
            }
            super.tick();
        }
    }

    private void updatePositionWithParentSides() {
        float f17 = this.parent.yRot * ((float) Math.PI / 180.0F);
        float f3 = MathHelper.sin(f17);
        float f18 = MathHelper.cos(f17);
        this.yRot = this.parent.yRot;
        this.setPos(
                this.parent.getX() + (double) this.inverted * (double) (f18 * this.offx),
                this.parent.getY() + (double) this.offy,
                this.parent.getZ() + (double) this.inverted * (double) (f3 * this.offz)
        );
    }

    private void updatePositionWithParentFront() {
        float f19 = MathHelper.sin(this.parent.yRot * ((float) Math.PI / 180.0F) - this.parent.yBodyRot * 0.01F);
        float f14 = 0.17453292F;
        float f16 = MathHelper.cos(f14);
        float f4 = MathHelper.cos(this.parent.yRot * ((float) Math.PI / 180.0F) - this.parent.yBodyRot * 0.01F);
        this.yRot = this.parent.yRot;
        this.setPos(
                this.parent.getX() + (double) this.inverted * (double) (f19 * this.offx * f16),
                this.parent.getY() + (double) this.offy,
                this.parent.getZ() - (double) this.inverted * (double) (f4 * this.offx * f16)
        );
    }

   public boolean hurt(DamageSource source, float amount) {
      if (this.level.isClientSide && source.getEntity() instanceof PlayerEntity) {
         SRPMain.network.sendToServer(new SRPPacketEntityBodyHit(this.parent.getId(), this.partId));
         return false;
      } else if (this.parent instanceof EntityBodyParts) {
         EntityBodyParts rTarget = (EntityBodyParts)this.parent;
         return rTarget.attackEntityBodyFrom(source, amount, this.partId, false);
      } else {
         return this.parent != null ? this.parent.hurt(source, amount) : super.hurt(source, amount);
      }
   }

    public void collideWithNearbyEntities() {
        List<Entity> entities = this.level.getEntities(this, this.getBoundingBox().inflate(1.0D, 1.0D, 1.0D));
        double d0 = (this.getBoundingBox().minX + this.getBoundingBox().maxX) / 2.0D;
        double d1 = (this.getBoundingBox().minZ + this.getBoundingBox().maxZ) / 2.0D;

        for (Entity entity : entities) {
            if (entity instanceof LivingEntity && entity != this.parent && !(entity instanceof EntityParasiteBase)) {
                double d2 = entity.getX() - d0;
                double d3 = entity.getZ() - d1;
                double d4 = d2 * d2 + d3 * d3;
                if (d4 > 0.0D) {
                    entity.push(d2 / d4, 0.2D, d3 / d4);
                }
                entity.hurt(DamageSource.mobAttack(this.parent), 5.0F);
            }
        }
    }

    public int getPartId() {
        return this.partId;
    }

    public EntityParasiteBase getFather() {
        return this.parent;
    }

    @Override
    public float getEyeHeight(Pose poseIn) {
        return this.eye;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public AxisAlignedBB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling();
    }

    @Override
    protected void readAdditionalSaveData(CompoundNBT compound) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundNBT compound) {
    }

    @Override
    protected void defineSynchedData() {
    }

   public void setBodySize(float w, float h) {
      this.refreshDimensions(w, h);
   }

    @Override
    public boolean is(Entity entityIn) {
        return this == entityIn || this.parent == entityIn;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int posRotationIncrements, boolean teleport) {
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}

