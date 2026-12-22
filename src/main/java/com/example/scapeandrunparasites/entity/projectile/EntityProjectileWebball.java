package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.block.BlockWebBase;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import java.util.function.Consumer;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityProjectileWebball extends EntitySRPProjectile {
    private byte type;

    public EntityProjectileWebball(EntityType<? extends EntityProjectileWebball> type, World worldIn) {
        super(type, worldIn);
        this.type = 1;
    }

    public EntityProjectileWebball(World worldIn) {
        this(SRPEntities.WEB_BALL.get(), worldIn);
    }

    public EntityProjectileWebball(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ) {
        super(SRPEntities.WEB_BALL.get(), worldIn, shooter, accelX, accelY, accelZ);
        this.type = 1;
    }

    public EntityProjectileWebball(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ, byte t) {
        super(SRPEntities.WEB_BALL.get(), worldIn, shooter, accelX, accelY, accelZ);
        this.type = t;
    }

    @Override
    protected IParticleData getTrailParticle() {
        return ParticleTypes.POOF;
    }

   protected void onHit(RayTraceResult result) {
      if (!this.level.isClientSide) {
         boolean griefing = ForgeEventFactory.getMobGriefingEvent(this.level, this);
         Consumer<BlockPos> tryPlaceWeb = (pos) -> {
            if (griefing && this.level.isEmptyBlock(pos)) {
               this.level.setBlock(pos, Blocks.COBWEB.defaultBlockState(), 3);
            }

         };
         if (result.Type instanceof LivingEntity) {
            LivingEntity target = (LivingEntity)result.Type;
            if (target instanceof PlayerEntity && !target.hasEffect(Effects.BLINDNESS) && this.random.nextFloat() < 0.3F) {
               target.addEffect(new EffectInstance(Effects.BLINDNESS, 60, 0, false, true));
            }

            BlockPos feet = new BlockPos(target.getX(), Math.floor(target.getBoundingBox().minY), target.getZ());
            tryPlaceWeb.accept(feet);
         } else if (result.getType() == Type.BLOCK) {
            BlockPos placePos = result.getBlockPos().getCollisionShape(result.field_178784_b);
            tryPlaceWeb.accept(placePos);
         }

         this.level.broadcastEntityEvent(this, (byte)3);
         this.remove();
      }
   }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 60) {
            this.setWebsAround();
            this.remove();
        }
    }

    private void setWebsAround() {
        int totalWebs = this.random.nextInt(3) + 1;
        int[] positionss = new int[]{-1, 0, 1};

        for (int i = 1; totalWebs >= i; ++i) {
            int pox = positionss[this.random.nextInt(3)];
            int poy = positionss[this.random.nextInt(3)];
            int poz = positionss[this.random.nextInt(3)];
            BlockPos targetPos = new BlockPos(this.getX() + (double) pox, this.getY() + (double) poy, this.getZ() + (double) poz);
            if (this.level.getBlockState(targetPos).getBlock() == Blocks.AIR) {
                switch (this.type) {
                    case 1:
                        this.level.setBlockAndUpdate(targetPos, SRPBlocks.SRPWeb.get().defaultBlockState());
                        break;
                    case 2:
                        this.level.setBlockAndUpdate(targetPos, SRPBlocks.SRPWeb.get().defaultBlockState().setValue(BlockWebBase.VARIANT, BlockWebBase.EnumType.TWO));
                        break;
                    case 3:
                        this.level.setBlockAndUpdate(targetPos, SRPBlocks.SRPWeb.get().defaultBlockState().setValue(BlockWebBase.VARIANT, BlockWebBase.EnumType.THREE));
                        break;
                }
            }
        }
    }
   private static final float WEB_BLIND_CHANCE = 0.3F;
   private static final int WEB_BLIND_TICKS = 60;
   private static final int WEB_BLIND_AMPLIFIER = 0;
}

