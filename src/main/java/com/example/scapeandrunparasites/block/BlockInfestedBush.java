package com.example.scapeandrunparasites.block;

import net.minecraft.state.Property;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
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

public class BlockInfestedBush extends BushBlock implements IMetaName, IShearable {
    protected static final VoxelShape BUSH_SHAPE = Block.box(1.6D, 0.0D, 1.6D, 14.4D, 12.8D, 14.4D);
    protected static final VoxelShape REED_SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);
   private static final String[] RAW_MEAT_KEYS = new String[]{"listAllmeatraw", "listAllfishraw", "foodMeatRaw", "foodFishRaw"};

   public BlockInfestedBush(String name, float hardness) {
      super(Material.REPLACEABLE_PLANT);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.sound(SoundType.GRASS);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.strength(hardness);
      this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, BlockInfestedBush.EnumType.INFECTED).setValue(NODE, Boolean.FALSE).setValue(END, Boolean.FALSE));
      SRPBlocks.SRP_BLOCKS.get().add(this);
      Item itemBlock = this.getItemBlock();
      SRPItems.SRP_ITEMS.get().add(itemBlock.setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader worldIn, BlockPos pos, ISelectionContext context) {
        EnumType variant = state.getValue(VARIANT);
        return (variant == EnumType.SPINE || variant == EnumType.VINE) ? REED_SHAPE : BUSH_SHAPE;
    }

   public boolean canSurvive(World worldIn, BlockPos pos, BlockState state) {
      BlockPos down = pos.below();
      BlockState below = worldIn.getBlockState(down);
      Block belowBlock = below.getBlock();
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

      if ((belowBlock instanceof BlockInfestedBush || belowBlock instanceof BlockParasiteBush) && ("spine".equals(variantName) || "vine".equals(variantName))) {
         BlockPos base = down;

         for(int guard = 0; guard < 64; ++guard) {
            BlockState cur = worldIn.getBlockState(base);
            Block curBlock = cur.getBlock();
            if (!(curBlock instanceof BlockInfestedBush) && !(curBlock instanceof BlockParasiteBush)) {
               break;
            }

            base = base.below();
         }

         BlockState support = worldIn.getBlockState(base);
         Block supportBlock = support.getBlock();
         ResourceLocation id = supportBlock.getRegistryName();
         if (id == null) {
            return false;
         } else {
            String domain = id.getNamespace();
            String path = id.getPath();
            if (!"srparasites".equals(domain)) {
               return false;
            } else {
               return !"bloodyice".equals(path) && !"ashen_glass".equals(path) ? support.isSideSolid(worldIn, base, Direction.UP) : false;
            }
         }
      } else {
         BlockState support = worldIn.getBlockState(down);
         Block supportBlock = support.getBlock();
         ResourceLocation id = supportBlock.getRegistryName();
         if (id == null) {
            return false;
         } else {
            String domain = id.getNamespace();
            String path = id.getPath();
            if (!"srparasites".equals(domain)) {
               return false;
            } else {
               return !"bloodyice".equals(path) && !"ashen_glass".equals(path) ? support.isSideSolid(worldIn, down, Direction.UP) : false;
            }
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

   public boolean isLadder(BlockState state, IBlockReader world, BlockPos pos, LivingEntity entity) {
      if (!SRPConfigWorld.bushClimbingEnabled) {
         return false;
      } else if (entity instanceof PlayerEntity) {
         EnumType type = (EnumType)state.getValue(VARIANT);
         return type == BlockInfestedBush.EnumType.SPINE;
      } else {
         return false;
      }
   }

   public boolean checkBush(World worldIn, BlockPos pos) {
      BlockState below = worldIn.getBlockState(pos.below());
      if (!(below.getBlock() instanceof BlockInfestedBush) && !(below.getBlock() instanceof BlockParasiteBush)) {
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
         if (v != BlockInfestedBush.EnumType.SPINE && v != BlockInfestedBush.EnumType.VINE) {
            return false;
         } else {
            BlockPos base = pos.below();

            for(int guard = 0; (worldIn.getBlockState(base).getBlock() instanceof BlockInfestedBush || worldIn.getBlockState(base).getBlock() instanceof BlockParasiteBush) && guard < 64; ++guard) {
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

   public boolean func_176198_a(World worldIn, BlockPos pos, Direction side) {
      if (side != Direction.UP) {
         return false;
      } else {
         BlockState below = worldIn.getBlockState(pos.below());
         if (!(below.getBlock() instanceof BlockInfestedBush) && !(below.getBlock() instanceof BlockParasiteBush)) {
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
            if (v != BlockInfestedBush.EnumType.SPINE && v != BlockInfestedBush.EnumType.VINE) {
               return false;
            } else {
               BlockPos base = pos.below();

               for(int guard = 0; (worldIn.getBlockState(base).getBlock() instanceof BlockInfestedBush || worldIn.getBlockState(base).getBlock() instanceof BlockParasiteBush) && guard < 64; ++guard) {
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

   protected boolean checkBush(BlockState state) {
      return !(state.getBlock() instanceof BlockBase) ? false : state.isSolidRender();
   }

   protected boolean checkBushV(BlockState state) {
      if (state.isSolidRender() && state.getBlock() instanceof BlockBase) {
         return true;
      } else if (state.getBlock() != this) {
         return false;
      } else {
         return state.getValue(VARIANT) == BlockInfestedBush.EnumType.SPINE || state.getValue(VARIANT) == BlockInfestedBush.EnumType.VINE;
      }
   }

    protected boolean checkBushVertical(BlockState state) {
        if (state.getMaterial().isSolid() && state.getBlock() instanceof BlockBase) {
            return true;
        }
        if (state.getBlock() == this) {
            EnumType v = state.getValue(VARIANT);
            return v == EnumType.SPINE || v == EnumType.VINE;
        }
        return false;
    }

   public void createBlockStateDefinition(BlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
      super.createBlockStateDefinition(state, world, pos, blockIn, fromPos);
      if (fromPos.equals(pos.below()) || this.isVariant(state, "spine")) {
         world.sendBlockUpdated(pos, state, state, 3);
         world.func_175704_b(pos, pos);
      }

   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(END, NODE, VARIANT);
   }

   private boolean isSameVariantAbove(IBlockReader world, BlockPos pos, BlockState here, String variantName) {
      BlockState above = world.getBlockState(pos.above());
      if (above.getBlock() != this) {
         return false;
      } else {
         Object v = above.getValue(VARIANT);
         return v != null && v.toString().equals(variantName);
      }
   }

   public BlockState func_176221_a(BlockState state, IBlockReader world, BlockPos pos) {
      boolean node = false;
      boolean end = false;
      if (this.isVariant(state, "grass1")) {
         node = this.isSpecialGround(world, pos.below());
      } else if (this.isVariant(state, "spine")) {
         BlockPos scan = pos;

         while(true) {
            BlockPos down = scan.below();
            BlockState s = world.getBlockState(down);
            if (s.getBlock() != this || !this.isVariant(s, "spine")) {
               node = this.isSpecialGround(world, scan.below());
               end = !this.isSameVariantAbove(world, pos, state, "spine");
               break;
            }

            scan = down;
         }
      }

      return state.setValue(NODE, node).setValue(END, end);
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

   private boolean isVariant(BlockState state, String name) {
      Object v = state.getValue(VARIANT);
      return v instanceof IStringSerializable && ((IStringSerializable)v).getSerializedName().equals(name);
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

    public enum EnumType implements IStringSerializable {
        INFECTED,
        GRASS1,
        FLOWER1,
        SPINE,
        VINE,
        ARC;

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
