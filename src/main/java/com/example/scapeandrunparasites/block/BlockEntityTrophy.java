package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.tile.TileEntityTrophy;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Objects;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockEntityTrophy extends Block implements ITileEntityProvider {
   private final ResourceLocation mobId;
   private final boolean animate;
   private final TrophyTextureMode textureMode;
   private final boolean hasSounds;
   private final float yOffset;
   private final float scale;

   public BlockEntityTrophy(Material material, String registryName, String mobId, boolean animate, TrophyTextureMode textureMode, boolean hasSounds, float yOffset, float scale) {
      super(material);
      this.mobId = new ResourceLocation(mobId);
      this.animate = animate;
      this.textureMode = textureMode;
      this.hasSounds = hasSounds;
      this.yOffset = yOffset;
      this.scale = scale;
      this.setRegistryName(registryName);
      this.canConnectTo("srparasites." + registryName);
      this.strength(2.0F);
      this.friction(10.0F);
      this.sound(SoundType.STONE);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      SRPBlocks.SRP_BLOCKS.get().add(this);
      Item itemBlock;
      if (this instanceof IMetaName) {
         itemBlock = ((IMetaName)this).getItemBlock();
      } else {
         itemBlock = new BlockItem(this);
      }

      SRPItems.SRP_ITEMS.get().add(itemBlock.setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   public TileEntity newBlockEntity(World worldIn, int meta) {
      return new TileEntityTrophy();
   }

   public ResourceLocation getMobId() {
      return this.mobId;
   }

   public boolean isAnimate() {
      return this.animate;
   }

   public TrophyTextureMode getTextureMode() {
      return this.textureMode;
   }

   public boolean hasSounds() {
      return this.hasSounds;
   }

   public float getYOffset() {
      return this.yOffset;
   }

   public float getScale() {
      return this.scale;
   }

   public boolean use(World worldIn, BlockPos pos, BlockState state, PlayerEntity playerIn, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      if (worldIn.isClientSide) {
         return true;
      } else if (!this.hasSounds) {
         return true;
      } else {
         Entity e = EntityList.create(this.mobId, worldIn);
         if (e instanceof MobEntity) {
            MobEntity living = (MobEntity)e;
            living.func_70642_aH();
         }

         return true;
      }
   }

   public static enum TrophyTextureMode {
      DEFAULT,
      STONE;
   }
}
