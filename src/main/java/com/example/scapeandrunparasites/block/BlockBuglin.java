package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;

public class BlockBuglin extends BlockBase {
    protected static final VoxelShape TUNNEL_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D);

   public BlockBuglin(String name, float hardness, boolean creative, boolean tickRandom, float resistance) {
      super(Material.field_151583_m, name, hardness, creative, tickRandom, resistance);
      this.sound(SRPSoundTypes.TUNNEL);
      this.registerDefaultState(this.stateDefinition.any());
   }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
        if (worldIn.getDifficulty() == Difficulty.PEACEFUL || !SRPConfigMobs.lodoEnabled) return;

        EntityType<?> buglinType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(SRPMain.MOD_ID, "buglin"));
        if (buglinType == null) return;

        AxisAlignedBB immediateBox = new AxisAlignedBB(pos).inflate(1.0D);
        List<Entity> nearbyBuglins = worldIn.getEntities((Entity) null, immediateBox, e -> e.getType() == buglinType);
        if (nearbyBuglins.isEmpty()) {
            AxisAlignedBB areaBox = new AxisAlignedBB(pos).inflate(16.0D);
            List<Entity> areaParasites = worldIn.getEntities((Entity) null, areaBox,
                    e -> e.getType().getRegistryName() != null && SRPMain.MOD_ID.equals(e.getType().getRegistryName().getNamespace()));
            if (areaParasites.size() <= 10) {
                buglinType.spawn(worldIn, null, null, pos, SpawnReason.NATURAL, false, false);
            }
        }
    }

    @Override
    public boolean dropFromExplosion(Explosion explosionIn) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader worldIn, BlockPos pos, ISelectionContext context) {
        return TUNNEL_SHAPE;
    }

   protected boolean canBlockStay(World worldIn, BlockPos pos) {
      BlockPos down = pos.below();
      BlockState below = worldIn.getBlockState(down);
      return below.isSideSolid(worldIn, down, Direction.UP);
   }

   public boolean checkBush(World worldIn, BlockPos pos) {
      return super.checkBush(worldIn, pos) && this.canBlockStay(worldIn, pos);
   }

   public void onPlace(BlockState state, World worldIn, BlockPos pos, BlockState oldState, boolean isMoving) {
      super.onPlace(state, worldIn, pos, oldState, isMoving);
      if (!worldIn.isClientSide && !this.canBlockStay(worldIn, pos)) {
         worldIn.destroyBlock(pos, false);
      }

   }

   public void createBlockStateDefinition(BlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos) {
      super.createBlockStateDefinition(state, worldIn, pos, blockIn, fromPos);
      if (!worldIn.isClientSide && !this.canBlockStay(worldIn, pos)) {
         worldIn.destroyBlock(pos, false);
      }

   }

   public void onRemove(World worldIn, BlockPos pos, BlockState state) {
      if (!worldIn.isClientSide && worldIn.isAreaLoaded(pos, 1) && worldIn.getDifficulty() != Difficulty.PEACEFUL) {
         Entity ent = EntityList.create(new ResourceLocation("srparasites", "buglin"), worldIn);
         if (ent != null) {
            ent.setPos((double)pos.getX() + (double)0.5F, (double)pos.getY(), (double)pos.getZ() + (double)0.5F);
            worldIn.addFreshEntity(ent);
         }
      }

      super.onRemove(worldIn, pos, state);
   }
}
