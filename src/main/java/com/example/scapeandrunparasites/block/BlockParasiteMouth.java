package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockParasiteMouth extends BlockBase {

   public BlockParasiteMouth(Material material, String name, float hardness, boolean creative, boolean tickRandom) {
      super(material, name, hardness, creative, tickRandom);
      this.registerDefaultState(this.stateDefinition.any());
      this.sound(SRPSoundTypes.FLESH);
   }

   public void stepOn(World world, BlockPos pos, Entity entity) {
      if (!world.isClientSide && this.isOnTop(pos, entity)) {
         this.tryAffect(world, pos, entity);
      }

      super.stepOn(world, pos, entity);
   }

   public void entityInside(World world, BlockPos pos, BlockState state, Entity entity) {
      if (!world.isClientSide && this.isOnTop(pos, entity)) {
         this.tryAffect(world, pos, entity);
      }

      super.entityInside(world, pos, state, entity);
   }

   private boolean isOnTop(BlockPos pos, Entity e) {
      return e.getBoundingBox().minY >= (double)pos.getY() + 0.999 && e.getX() >= (double)pos.getX() && e.getX() < (double)(pos.getX() + 1) && e.getZ() >= (double)pos.getZ() && e.getZ() < (double)(pos.getZ() + 1);
   }

   private void tryAffect(World world, BlockPos pos, Entity entity) {
      if (entity instanceof LivingEntity) {
         if (!(entity instanceof EntityParasiteBase)) {
            if (!(entity instanceof PlayerEntity) || !((PlayerEntity)entity).abilities.instabuild) {
               LivingEntity mob = (LivingEntity)entity;
               long now = world.getGameTime();
               long nextAllowed = mob.getEntityData().getLong("srp_mouth_next_apply");
               if (now >= nextAllowed) {
                  mob.getEntityData().putLong("srp_mouth_next_apply", now + 10L);
                  mob.hurt(SRC_PARASITE_MOUTH, 1.0F);
                  mob.addEffect(new EffectInstance(SRPPotions.CORRO_E.get(), 100, 0, false, false));
                  SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), mob, 200, 1);
               }
            }
         }
      }
   }
   private static final float DAMAGE_PER_HIT = 1.0F;
   private static final int APPLY_COOLDOWN_TICKS = 10;
   private static final String NBT_KEY_NEXT_APPLY = "srp_mouth_next_apply";
   private static final DamageSource SRC_PARASITE_MOUTH = (new DamageSource("parasite_mouth")).bypassArmor();
}

