package com.example.scapeandrunparasites.block;

import net.minecraft.state.Property;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.Collections;
import java.util.List;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;

public class BlockParasiteBush extends BushBlock implements IMetaName, IShearable {
    protected static final VoxelShape BUSH_SHAPE = Block.box(1.6D, 0.0D, 1.6D, 14.4D, 12.8D, 14.4D);
    protected static final VoxelShape REED_SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);
   private static final String[] RAW_MEAT_KEYS = new String[]{"listAllmeatraw", "listAllfishraw", "foodMeatRaw", "foodFishRaw"};

    public BlockParasiteBush(float hardness) {
        super(AbstractBlock.Properties.of(Material.PLANT)
                .strength(hardness)
                .sound(SoundType.GRASS)
                .noCollission()
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, EnumType.TENDRIL));
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader worldIn, BlockPos pos, ISelectionContext context) {
        EnumType variant = state.getValue(VARIANT);
        return (variant == EnumType.TENDRIL || variant == EnumType.BINE) ? REED_SHAPE : BUSH_SHAPE;
    }

   public boolean canSurvive(World worldIn, BlockPos pos, BlockState state) {
      EnumType selfVariant = (EnumType)state.getValue(VARIANT);
      if ((selfVariant == BlockParasiteBush.EnumType.BINE || selfVariant == BlockParasiteBush.EnumType.TENDRIL) && this.hasSRPCeilingSupport(worldIn, pos)) {
         return true;
      } else {
         BlockPos down = pos.below();
         BlockState below = worldIn.getBlockState(down);
         String variantName = null;

         for(Property<?> p : below.getProperties()) {
            if ("variant".equals(p.func_177701_a())) {
               Object val = below.getValue(p);
               if (val instanceof IStringSerializable) {
                  variantName = ((IStringSerializable)val).getSerializedName();
               } else if (val != null) {
                  variantName = String.valueOf(val);
               }
               break;
            }
         }

         if (below.getBlock() instanceof BlockParasiteBush && ("tendril".equals(variantName) || "bine".equals(variantName) || "vine".equals(variantName) || "spine".equals(variantName))) {
            BlockPos base = down;

            for(int guard = 0; guard < 64; ++guard) {
               BlockState cur = worldIn.getBlockState(base);
               if (!(cur.getBlock() instanceof BlockParasiteBush)) {
                  break;
               }

               base = base.below();
            }

            BlockState sup = worldIn.getBlockState(base);
            Block b = sup.getBlock();
            ResourceLocation id = b.getRegistryName();
            if (id == null) {
               return false;
            } else {
               String domain = id.getNamespace();
               String path = id.getPath();
               if (!"srparasites".equals(domain)) {
                  return false;
               } else {
                  return !"bloodyice".equals(path) && !"ashen_glass".equals(path) ? sup.isSideSolid(worldIn, base, Direction.UP) : false;
               }
            }
         } else {
            BlockState sup = worldIn.getBlockState(down);
            Block b = sup.getBlock();
            ResourceLocation id = b.getRegistryName();
            if (id == null) {
               return false;
            } else {
               String domain = id.getNamespace();
               String path = id.getPath();
               if (!"srparasites".equals(domain)) {
                  return false;
               } else {
                  return !"bloodyice".equals(path) && !"ashen_glass".equals(path) ? sup.isSideSolid(worldIn, down, Direction.UP) : false;
               }
            }
         }
      }
   }

   public boolean use(World world, BlockPos pos, BlockState state, PlayerEntity player, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      ItemStack held = player.getItemInHand(hand);
      if (isRawMeat(held)) {
         if (!world.isClientSide) {
            int meta = this.getValue(state);
            Item itemBlock = Item.byBlock(this);
            if (itemBlock != null) {
               func_180635_a(world, pos.above(), new ItemStack(itemBlock, 1, meta));
            }

            if (!player.abilities.instabuild) {
               held.shrink(1);
            }

            world.func_175718_b(2005, pos, 0);
            player.getCooldowns().addCooldown(held.getItem(), 10);
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean checkBush(World worldIn, BlockPos pos) {
      if (this.hasSRPCeilingSupport(worldIn, pos)) {
         return true;
      } else {
         BlockState below = worldIn.getBlockState(pos.below());
         if (!(below.getBlock() instanceof BlockParasiteBush)) {
            BlockState sup = worldIn.getBlockState(pos.below());
            Block b = sup.getBlock();
            ResourceLocation id = b.getRegistryName();
            if (id == null) {
               return false;
            } else {
               String domain = id.getNamespace();
               String path = id.getPath();
               if (!"srparasites".equals(domain)) {
                  return false;
               } else {
                  return !"bloodyice".equals(path) && !"ashen_glass".equals(path) ? sup.isSideSolid(worldIn, pos.below(), Direction.UP) : false;
               }
            }
         } else {
            EnumType v = (EnumType)below.getValue(VARIANT);
            if (v != BlockParasiteBush.EnumType.TENDRIL && v != BlockParasiteBush.EnumType.BINE) {
               return false;
            } else {
               BlockPos base = pos.below();

               for(int guard = 0; worldIn.getBlockState(base).getBlock() instanceof BlockParasiteBush && guard < 64; ++guard) {
                  base = base.below();
               }

               BlockState sup = worldIn.getBlockState(base);
               Block b = sup.getBlock();
               ResourceLocation id = b.getRegistryName();
               if (id == null) {
                  return false;
               } else {
                  String domain = id.getNamespace();
                  String path = id.getPath();
                  if (!"srparasites".equals(domain)) {
                     return false;
                  } else {
                     return !"bloodyice".equals(path) && !"ashen_glass".equals(path) ? sup.isSideSolid(worldIn, base, Direction.UP) : false;
                  }
               }
            }
         }
      }
   }

   private boolean isValidSRPCeilingSupport(World world, BlockPos supportPosAbove) {
      BlockState sup = world.getBlockState(supportPosAbove);
      Block b = sup.getBlock();
      ResourceLocation id = b.getRegistryName();
      if (id == null) {
         return false;
      } else {
         String domain = id.getNamespace();
         String path = id.getPath();
         if (!"srparasites".equals(domain)) {
            return false;
         } else {
            return !"bloodyice".equals(path) && !"ashen_glass".equals(path) ? sup.isSideSolid(world, supportPosAbove, Direction.DOWN) : false;
         }
      }
   }

   private boolean hasSRPCeilingSupport(World world, BlockPos pos) {
      BlockPos p = pos.above();

      for(int guard = 0; world.getBlockState(p).getBlock() instanceof BlockParasiteBush && guard < 64; ++guard) {
         p = p.above();
      }

      return this.isValidSRPCeilingSupport(world, p);
   }

    protected boolean checkBush(BlockState state) {
        return state.getBlock() instanceof BlockBase && state.getMaterial().isSolid();
    }

    protected boolean checkBushVertical(BlockState state) {
        if (state.getMaterial().isSolid() && state.getBlock() instanceof BlockBase) {
            return true;
        }
        if (state.getBlock() == this) {
            EnumType v = state.getValue(VARIANT);
            return v == EnumType.TENDRIL || v == EnumType.BINE;
        }
        return false;
    }

   public void createBlockStateDefinition(BlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos) {
      super.createBlockStateDefinition(state, worldIn, pos, blockIn, fromPos);
      if (!this.canSurvive(worldIn, pos, state)) {
         worldIn.destroyBlock(pos, true);
      } else {
         if (fromPos != null && (fromPos.equals(pos.below()) || fromPos.equals(pos.above()))) {
            worldIn.sendBlockUpdated(pos, state, state, 3);
            worldIn.func_175704_b(pos, pos);
         }

      }
   }

   public boolean isLadder(BlockState state, IBlockReader world, BlockPos pos, LivingEntity entity) {
      if (!SRPConfigWorld.bushClimbingEnabled) {
         return false;
      } else if (!(entity instanceof PlayerEntity)) {
         return false;
      } else {
         EnumType type = (EnumType)state.getValue(VARIANT);
         return type == BlockParasiteBush.EnumType.TENDRIL || type == BlockParasiteBush.EnumType.BINE;
      }
   }

   public BlockState func_176221_a(BlockState state, IBlockReader world, BlockPos pos) {
      boolean node = false;
      boolean end = false;
      if (this.isVariant(state, "tooh")) {
         node = this.isSpecialGround(world, pos.below());
      }

      if (this.isVariant(state, "tendril")) {
         boolean bottom = world.isEmptyBlock(pos.below());
         boolean top = !bottom && world.isEmptyBlock(pos.above());
         end = top;
         node = bottom;
      }

      if (this.isVariant(state, "bine")) {
         boolean top = world.isEmptyBlock(pos.above());
         boolean bottom = !top && world.isEmptyBlock(pos.below());
         node = top;
         end = bottom;
      }

      return state.setValue(NODE, node).setValue(END, end);
   }

   private boolean isVariant(BlockState state, String name) {
      Object v = state.getValue(VARIANT);
      return v instanceof IStringSerializable && ((IStringSerializable)v).getSerializedName().equals(name);
   }

   private boolean isSpecialGround(IBlockReader world, BlockPos groundPos) {
      BlockState below = world.getBlockState(groundPos);
      Block b = below.getBlock();
      ResourceLocation id = b.getRegistryName();
      if (id != null && "srparasites".equals(id.getNamespace())) {
         String path = id.getPath();
         if ("parasitestain".equals(path)) {
            return true;
         } else if ("parasiterubble".equals(path)) {
            return b.getValue(below) == 2;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(END, NODE, VARIANT);
   }

   public boolean isShearable(ItemStack item, IBlockReader world, BlockPos pos) {
      return true;
   }

   public List<ItemStack> onSheared(ItemStack item, IBlockReader world, BlockPos pos, int fortune) {
      BlockState state = world.getBlockState(pos);
      int meta = this.getValue(state);
      Item itemBlock = Item.byBlock(this);
      return itemBlock == null ? Collections.emptyList() : Collections.singletonList(new ItemStack(itemBlock, 1, meta));
   }

   public boolean isToolEffective(String type, BlockState state) {
      return "axe".equals(type) || "shears".equals(type);
   }

   public String getHarvestTool(BlockState state) {
      return "axe";
   }

   public int getHarvestLevel(BlockState state) {
      return 0;
   }

   public float func_176195_g(BlockState blockState, World worldIn, BlockPos pos) {
      return 0.2F;
   }

   public float func_180647_a(BlockState state, PlayerEntity player, World world, BlockPos pos) {
      ItemStack held = player.getMainHandItem();
      return !held.isEmpty() && held.getItem() instanceof SwordItem ? super.func_180647_a(state, player, world, pos) * 4.0F : super.func_180647_a(state, player, world, pos);
   }

   private boolean isSRPSolidTop(World world, BlockPos supportPos) {
      BlockState sup = world.getBlockState(supportPos);
      Block b = sup.getBlock();
      ResourceLocation id = b.getRegistryName();
      if (id == null) {
         return false;
      } else {
         String domain = id.getNamespace();
         String path = id.getPath();
         if (!"srparasites".equals(domain)) {
            return false;
         } else {
            return !"bloodyice".equals(path) && !"ashen_glass".equals(path) ? sup.isSideSolid(world, supportPos, Direction.UP) : false;
         }
      }
   }

   private static boolean isRawMeat(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         Item it = stack.getItem();
         if (it != Items.field_151082_bd && it != Items.field_151147_al && it != Items.field_151076_bf && it != Items.field_179561_bm && it != Items.field_179558_bo && it != Items.field_151115_aP) {
            int[] ids = OreDictionary.getOreIDs(stack);

            for(int id : ids) {
               String name = OreDictionary.getOreName(id);

               for(String key : RAW_MEAT_KEYS) {
                  if (key.equalsIgnoreCase(name)) {
                     return true;
                  }
               }
            }

            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean func_176198_a(World worldIn, BlockPos pos, Direction side) {
      if (side != Direction.UP) {
         return side == Direction.DOWN ? this.hasSRPCeilingSupport(worldIn, pos) : false;
      } else {
         BlockState below = worldIn.getBlockState(pos.below());
         if (!(below.getBlock() instanceof BlockParasiteBush)) {
            BlockState sup = worldIn.getBlockState(pos.below());
            ResourceLocation id = sup.getBlock().getRegistryName();
            if (id == null) {
               return false;
            } else {
               String domain = id.getNamespace();
               String path = id.getPath();
               if (!"srparasites".equals(domain)) {
                  return false;
               } else {
                  return !"bloodyice".equals(path) && !"ashen_glass".equals(path) ? sup.isSideSolid(worldIn, pos.below(), Direction.UP) : false;
               }
            }
         } else {
            EnumType v = (EnumType)below.getValue(VARIANT);
            if (v != BlockParasiteBush.EnumType.TENDRIL && v != BlockParasiteBush.EnumType.BINE) {
               return false;
            } else {
               BlockPos base = pos.below();

               for(int guard = 0; worldIn.getBlockState(base).getBlock() instanceof BlockParasiteBush && guard < 64; ++guard) {
                  base = base.below();
               }

               BlockState sup = worldIn.getBlockState(base);
               ResourceLocation id = sup.getBlock().getRegistryName();
               if (id == null) {
                  return false;
               } else {
                  String domain = id.getNamespace();
                  String path = id.getPath();
                  if (!"srparasites".equals(domain)) {
                     return false;
                  } else {
                     return !"bloodyice".equals(path) && !"ashen_glass".equals(path) ? sup.isSideSolid(worldIn, base, Direction.UP) : false;
                  }
               }
            }
         }
      }
   }

   protected boolean mayPlaceOn(BlockState state, net.minecraft.world.IBlockReader worldIn, BlockPos pos) {
      ResourceLocation id = state.getBlock().getRegistryName();
      if (id == null) {
         return false;
      } else {
         String domain = id.getNamespace();
         String path = id.getPath();
         if (!"srparasites".equals(domain)) {
            return false;
         } else {
            return !"bloodyice".equals(path) && !"ashen_glass".equals(path) ? state.func_185914_p() : false;
         }
      }
   }

   private boolean isValidSRPSupport(World world, BlockPos supportPos) {
      BlockState sup = world.getBlockState(supportPos);
      Block b = sup.getBlock();
      ResourceLocation id = b.getRegistryName();
      if (id == null) {
         return false;
      } else {
         String domain = id.getNamespace();
         String path = id.getPath();
         if (!"srparasites".equals(domain)) {
            return false;
         } else {
            return !"bloodyice".equals(path) && !"ashen_glass".equals(path) ? sup.isSideSolid(world, supportPos, Direction.UP) : false;
         }
      }
   }

   private boolean hasSRPBaseSupport(World world, BlockPos posAboveSupport) {
      BlockPos p = posAboveSupport.below();

      for(int guard = 0; world.getBlockState(p).getBlock() instanceof BlockParasiteBush && guard < 64; ++guard) {
         p = p.below();
      }

      return this.isValidSRPSupport(world, p);
   }

    public enum EnumType implements IStringSerializable {
        TENDRIL,
        BINE,
        POP,
        EYE,
        TOOH;

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase();
        }

        @Override
        public String toString() {
            return this.getSerializedName();
        }
    }
   public static final BooleanProperty NODE = BooleanProperty.create("node");
   public static final BooleanProperty END = BooleanProperty.create("end");
}
