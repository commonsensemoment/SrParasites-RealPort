package com.example.scapeandrunparasites.entity;

import com.example.scapeandrunparasites.network.HitboxHit;
import com.example.scapeandrunparasites.network.SRPNetwork;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.world.Difficulty;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityHitbox extends MultiPartEntityPart {
   private float radius;
   private float angle;
   private float yPos;
   private float dmgVuln;
   private MobEntity parentEntity;

   public EntityHitbox(MobEntity parent, float angle, float radius, float yOffset, float width, float height, float damageVulnerability) {
      super((IEntityMultiPart)parent, "part", width, height);
      this.parentEntity = parent;
      this.yPos = yOffset;
      this.radius = radius;
      this.angle = angle;
      this.dmgVuln = damageVulnerability;
      this.noCulling = true;
   }

   public void setAngle(float angle) {
      this.angle = angle;
   }

   public void setRadius(float radius) {
      this.radius = radius;
   }

   public float getAngle() {
      return this.angle;
   }

   public float getRadius() {
      return this.radius;
   }

   public boolean isPickable() {
      return this.getParent().isAlive();
   }

   public void resize(float scale) {
      this.refreshDimensions(this.orbHeight * scale, this.height * scale);
   }

   public MobEntity getParent() {
      return this.parentEntity;
   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.level.isClientSide && (source.getEntity() instanceof PlayerEntity || source.getEntity() instanceof PlayerEntity)) {
         SRPNetwork.CHANNEL.sendToServer(new HitboxHit(this.getParent(), amount * this.dmgVuln, true));
      }

      return this.getParent().hurt(source, amount * this.dmgVuln);
   }

   public boolean interact(PlayerEntity player, Hand hand) {
      if (this.level.isClientSide) {
         SRPNetwork.CHANNEL.sendToServer(new HitboxHit(this.getParent(), 0.0F, false));
      }

      return this.getParent().interact(player, hand);
   }

   public boolean isInvulnerableTo(DamageSource source) {
      return this.isInvulnerable() && source != DamageSource.OUT_OF_WORLD;
   }

   public void tick() {
      this.setPos(this.getParent().getX() + (double)this.radius * Math.cos((double)this.getParent().yBodyRot * (Math.PI / 180D) + (double)this.angle), this.getParent().getY() + (double)this.yPos, this.getParent().getZ() + (double)this.radius * Math.sin((double)this.getParent().yBodyRot * (Math.PI / 180D) + (double)this.angle));
      if (!this.level.isClientSide && this.orbHeight >= this.getParent().orbHeight) {
         this.collideWithNearbyEntities();
      }

      if (!this.getParent().isAlive() || this.getParent() == null || this.getLevel().getDifficulty() == Difficulty.PEACEFUL) {
         this.getLevel().remove(this);
      }

      super.tick();
   }

   public void collideWithNearbyEntities() {
      List<Entity> entities = this.level.getEntities(this, this.getBoundingBox().expandTowards((double)0.2F, (double)0.0F, (double)0.2F));
      entities.stream().filter((entity) -> entity != this.field_70259_a && !(entity instanceof EntityHitbox) && entity.func_70104_M()).forEach((entity) -> entity.push(this.getParent()));
   }

   @OnlyIn(Dist.CLIENT)
   public void lerpTo(double x, double y, double z, float yaw, float pitch, int posRotationIncrements, boolean teleport) {
   }
}
