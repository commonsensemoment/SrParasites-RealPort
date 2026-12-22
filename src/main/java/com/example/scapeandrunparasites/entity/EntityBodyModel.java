package com.example.scapeandrunparasites.entity;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.World;

public class EntityBodyModel extends EntityBody {
    private static final DataParameter<Byte> SKIN = EntityDataManager.defineId(EntityBodyModel.class, DataSerializers.BYTE);
    public float prevRenderYawOffset;
    public float renderYawOffset;
    public float prevRotationYawHead;
    public float rotationYawHead;
    public float prevLimbSwingAmount;
    public float limbSwingAmount;
    public float limbSwing;
    public int hurtTime;
    public int deathTime;

    public EntityBodyModel(EntityType<? extends EntityBodyModel> type, World worldIn) {
        super(type, worldIn);
    }

    public EntityBodyModel(EntityParasiteBase parent, float width, float height, float damageMultiplier, float offset, float offheight, int inv, int id, boolean side) {
        super(SRPEntities.ENTITY_BODY_MODEL.get(), parent.level);
        this.setPartSize(width, height);
        this.parent = parent;
        this.damageMultiplier = damageMultiplier;
    }

    public EntityBodyModel(EntityParasiteBase parent, float width, float height, float damageMultiplier, float offset, float offheight, int inv, int id, boolean side, float eyes) {
        super(parent, width, height, damageMultiplier, offset, offheight, inv, id, side, eyes);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(SKIN, (byte) 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.parent != null) {
            this.prevRenderYawOffset = this.parent.yBodyRotO;
            this.renderYawOffset = this.parent.yBodyRot;
            this.prevRotationYawHead = this.parent.yHeadRotO;
            this.rotationYawHead = this.parent.yHeadRot;
            this.prevLimbSwingAmount = this.parent.animationSpeedOld;
            this.limbSwingAmount = this.parent.animationSpeed;
            this.limbSwing = this.parent.animationPosition;
            this.hurtTime = this.parent.hurtTime;
            this.deathTime = this.parent.deathTime;
            this.tickCount = this.parent.tickCount;
        }
    }

    public byte getSkin() {
      return (Byte)this.entityData.get(SKIN);
    }

    public void setSkin(int texture) {
        this.entityData.set(SKIN, (byte) texture);
    }

   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      compound.putInt("entityboduskin", this.getSkin());
   }

   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("entityboduskin", 99)) {
         this.setSkin(compound.getInt("beckonlifeleft"));
      }

   }
}

