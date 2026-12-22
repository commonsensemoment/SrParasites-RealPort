package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.entity.tile.TileEntityDod;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import com.example.scapeandrunparasites.init.SRPSounds;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

public class BlockDod extends BlockBase {

   public BlockDod(String name, float hardness, boolean creative, boolean tickRandom, float resistance) {
      super(Material.field_151583_m, name, hardness, creative, tickRandom, resistance);
      this.registerDefaultState(this.stateDefinition.any());
      this.sound(SRPSoundTypes.FLESH);
   }

   public boolean use(World worldIn, BlockPos pos, BlockState state, PlayerEntity playerIn, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      return super.use(worldIn, pos, state, playerIn, hand, facing, hitX, hitY, hitZ);
   }

   public AxisAlignedBB getShape(BlockState state, IBlockReader source, BlockPos pos) {
      return DOD_AABB;
   }

   public AxisAlignedBB func_180646_a(BlockState state, IBlockReader worldIn, BlockPos pos) {
      return DOD_AABB;
   }

   private void pushAndHit(World worldIn, BlockPos hitPos, PlayerEntity player) {
      if (!player.removed) {
         float yawRad = (float)Math.toRadians((double)player.yRot);
         double lookX = (double)(-MathHelper.sin(yawRad));
         double lookZ = (double)MathHelper.cos(yawRad);
         double softStrength = 0.3;
         double softX = -lookX * softStrength;
         double softZ = -lookZ * softStrength;
         player.push(softX, 0.05, softZ);
         player.hurtMarked = true;
         long now = worldIn.getGameTime();
         long lastHit = player.getEntityData().getLong("srp_dod_last_hit");
         if (now - lastHit >= 20L) {
            player.getEntityData().putLong("srp_dod_last_hit", now);
            double hitStrength = 1.2;
            double hitX = -lookX * hitStrength;
            double hitZ = -lookZ * hitStrength;
            player.push(hitX, (double)0.25F, hitZ);
            player.hurtMarked = true;
            float damage = 4.0F;
            player.hurt(DOD_DAMAGE, damage);
            worldIn.playSound((PlayerEntity)null, hitPos, SRPSounds.ADAPTATION_P.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            player.addEffect(new EffectInstance(SRPPotions.DOD_SMOKE_TRAIL_E, 20, 0, false, false));
         }
      }
   }

   public void entityInside(World worldIn, BlockPos pos, BlockState state, Entity entityIn) {
      super.entityInside(worldIn, pos, state, entityIn);
      if (!worldIn.isClientSide) {
         if (entityIn instanceof PlayerEntity) {
            this.pushAndHit(worldIn, pos, (PlayerEntity)entityIn);
         }
      }
   }

   public void stepOn(World worldIn, BlockPos pos, Entity entityIn) {
      super.stepOn(worldIn, pos, entityIn);
      if (!worldIn.isClientSide) {
         if (entityIn instanceof PlayerEntity) {
            this.pushAndHit(worldIn, pos, (PlayerEntity)entityIn);
         }
      }
   }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new TileEntityDod();
    }
   private static final AxisAlignedBB DOD_AABB = new AxisAlignedBB((double)0.0625F, (double)0.0F, (double)0.0625F, (double)0.9375F, (double)1.0F, (double)0.9375F);
   private static final DamageSource DOD_DAMAGE = (new DamageSource("srp_dod_block")).bypassArmor().bypassMagic();
   private static final String NBT_DOD_LAST_HIT = "srp_dod_last_hit";
}
