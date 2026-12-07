package com.example.scapeandrunparasites.entity.monster;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.world.World;

public class EntityTendril extends EntityParasiteBase {
   private float tendrilWidth = 1.0F;
   private float tendrilHeight = 1.0F;

   public EntityTendril(EntityType<? extends EntityTendril> type, World worldIn) {
      super(type, worldIn);
      this.goalSelector.removeGoal(this.aiWander);
      this.goalSelector.removeGoal(this.folow);
      this.killcount = -10.0D;
   }

   public EntityTendril(World worldIn) {
      this(SRPEntities.TENDRIL.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 202;
   }

   public EntityTendril(World world, float width, float height) {
      this(world);
      this.tendrilWidth = width;
      this.tendrilHeight = height;
      this.refreshDimensions();
   }

   @Override
   public EntitySize getDimensions(Pose poseIn) {
      return EntitySize.scalable(this.tendrilWidth, this.tendrilHeight);
   }

   @Override
   public void tick() {
      super.tick();
   }

   @Override
   public void setSkin(int texture) {
      super.setSkin(texture);
   }

   @Override
   public int getSkin() {
      return super.getSkin();
   }
}
