package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.EntityParasiticScent;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.PacketDistributor;

public class BlockEvolutionLure extends BlockBase {
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);

   public BlockEvolutionLure(Material material, String name, float hardness, boolean creative, boolean tickRandom) {
      super(material, name, hardness, creative, tickRandom);
      this.sound(SRPSoundTypes.LURE);
      this.func_149715_a(0.1F);
      this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, BlockEvolutionLure.EnumType.ONE));
   }

   public boolean use(World worldIn, BlockPos pos, BlockState state, PlayerEntity playerIn, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      if (!worldIn.isClientSide && SRPConfigSystems.useEvolution) {
         ItemStack head = new ItemStack(playerIn.getItemBySlot(EquipmentSlotType.MAINHAND).getItem());
         if (head.getItem() != Items.AIR) {
            playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lure_empty_hand", new Object[0]), true);
            return false;
         }

         if (this.checkBlocks(worldIn, pos, (EnumType)state.getValue(VARIANT))) {
            if (SRPSaveData.get(worldIn).getCooldown(worldIn, SRPSaveData.getDimId(worldIn)) > 0) {
               playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lure_cooldown", new Object[0]), true);
               return false;
            }

            worldIn.playSound((PlayerEntity)null, pos, SRPSounds.LURE_USE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            worldIn.setBlock(pos.south(3).west(3), Blocks.AIR.defaultBlockState());
            worldIn.setBlock(pos.south(3).east(3), Blocks.AIR.defaultBlockState());
            worldIn.setBlock(pos.north(3).west(3), Blocks.AIR.defaultBlockState());
            worldIn.setBlock(pos.north(3).east(3), Blocks.AIR.defaultBlockState());
            SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle((double)pos.south(3).west(3).getX() + (double)0.5F, (double)pos.getY(), (double)pos.south(3).west(3).getZ() + (double)0.5F, 0.5F, 0.5F, (byte)2));
            SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle((double)pos.south(3).east(3).getX() + (double)0.5F, (double)pos.getY(), (double)pos.south(3).east(3).getZ() + (double)0.5F, 0.5F, 0.5F, (byte)2));
            SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle((double)pos.north(3).west(3).getX() + (double)0.5F, (double)pos.getY(), (double)pos.north(3).west(3).getZ() + (double)0.5F, 0.5F, 0.5F, (byte)2));
            SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle((double)pos.north(3).east(3).getX() + (double)0.5F, (double)pos.getY(), (double)pos.north(3).east(3).getZ() + (double)0.5F, 0.5F, 0.5F, (byte)2));
            playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lurec", new Object[0]), true);
            SRPSaveData data = SRPSaveData.get(worldIn);
            worldIn.playSound((PlayerEntity)null, pos, SRPSounds.CARCASS_USE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            switch ((EnumType)state.getValue(VARIANT)) {
               case EIGHT:
                  data.setTotalKills(SRPSaveData.getDimId(worldIn), -SRPConfigSystems.luredValueEightCool, true, worldIn, true, 23);
                  break;
               case FIVE:
                  data.setTotalKills(SRPSaveData.getDimId(worldIn), -SRPConfigSystems.luredValueFiveCool, true, worldIn, true, 24);
                  break;
               case FOUR:
                  data.setTotalKills(SRPSaveData.getDimId(worldIn), -SRPConfigSystems.luredValueFourCool, true, worldIn, true, 25);
                  break;
               case ONE:
                  data.setTotalKills(SRPSaveData.getDimId(worldIn), -SRPConfigSystems.luredValueOneCool, true, worldIn, true, 26);
                  break;
               case SEVEN:
                  data.setTotalKills(SRPSaveData.getDimId(worldIn), -SRPConfigSystems.luredValueSevenCool, true, worldIn, true, 27);
                  break;
               case SIX:
                  data.setTotalKills(SRPSaveData.getDimId(worldIn), -SRPConfigSystems.luredValueSixCool, true, worldIn, true, 28);
                  break;
               case THREE:
                  data.setTotalKills(SRPSaveData.getDimId(worldIn), -SRPConfigSystems.luredValueThreeCool, true, worldIn, true, 29);
                  break;
               case TWO:
                  data.setTotalKills(SRPSaveData.getDimId(worldIn), -SRPConfigSystems.luredValueTwoCool, true, worldIn, true, 30);
                  break;
               case NINE:
                  data.setTotalKills(SRPSaveData.getDimId(worldIn), -SRPConfigSystems.luredValueNineCool, true, worldIn, true, 31);
                  break;
               case TEN:
                  data.setTotalKills(SRPSaveData.getDimId(worldIn), -SRPConfigSystems.luredValueTenCool, true, worldIn, true, 32);
            }

            if (!playerIn.abilities.invulnerable && SRPConfigSystems.useScent) {
               EntityParasiticScent sss = new EntityParasiticScent(worldIn);
               sss.setScentLevel(this.getLevelByPhase(state));
               sss.copyPosition(playerIn);
               sss.setTargetToKill(playerIn, false);
               sss.setDieToE(true);
               sss.setCanFollow(true);
               worldIn.addFreshEntity(sss);
            }

            worldIn.addFreshEntity(new LightningBoltEntity(worldIn, (double)pos.getX() + (double)0.5F, (double)pos.getY(), (double)pos.getZ() + (double)0.5F, true));
         } else {
            playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lure_structure_fail", new Object[0]), true);
            SRPSaveData data = SRPSaveData.get(worldIn);
            if (data.getEvolutionPhase(SRPSaveData.getDimId(worldIn)) <= -1) {
               return false;
            }

            switch ((EnumType)state.getValue(VARIANT)) {
               case EIGHT:
                  data.setCooldown(SRPConfigSystems.luredValueEight, worldIn, SRPSaveData.getDimId(worldIn), true);
                  playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lureb", new Object[0]), true);
                  break;
               case FIVE:
                  data.setCooldown(SRPConfigSystems.luredValueFive, worldIn, SRPSaveData.getDimId(worldIn), true);
                  playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lureb", new Object[0]), true);
                  break;
               case FOUR:
                  data.setCooldown(SRPConfigSystems.luredValueFour, worldIn, SRPSaveData.getDimId(worldIn), true);
                  playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lureb", new Object[0]), true);
                  break;
               case ONE:
                  data.setCooldown(SRPConfigSystems.luredValueOne, worldIn, SRPSaveData.getDimId(worldIn), true);
                  playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lureb", new Object[0]), true);
                  break;
               case SEVEN:
                  data.setCooldown(SRPConfigSystems.luredValueSeven, worldIn, SRPSaveData.getDimId(worldIn), true);
                  playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lureb", new Object[0]), true);
                  break;
               case SIX:
                  data.setCooldown(SRPConfigSystems.luredValueSix, worldIn, SRPSaveData.getDimId(worldIn), true);
                  playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lureb", new Object[0]), true);
                  break;
               case THREE:
                  data.setCooldown(SRPConfigSystems.luredValueThree, worldIn, SRPSaveData.getDimId(worldIn), true);
                  playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lureb", new Object[0]), true);
                  break;
               case TWO:
                  data.setCooldown(SRPConfigSystems.luredValueTwo, worldIn, SRPSaveData.getDimId(worldIn), true);
                  playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lureb", new Object[0]), true);
                  break;
               case NINE:
                  data.setCooldown(SRPConfigSystems.luredValueNine, worldIn, SRPSaveData.getDimId(worldIn), true);
                  playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lureb", new Object[0]), true);
                  break;
               case TEN:
                  data.setCooldown(SRPConfigSystems.luredValueTen, worldIn, SRPSaveData.getDimId(worldIn), true);
                  playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lureb", new Object[0]), true);
            }
         }

         worldIn.setBlock(pos, Blocks.AIR.defaultBlockState());

         for(int i = 0; i <= 3; ++i) {
            SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle((double)pos.getX() + (double)0.5F, (double)pos.getY(), (double)pos.getZ() + (double)0.5F, 0.5F, 0.5F, (byte)2));
         }
      }

      return super.use(worldIn, pos, state, playerIn, hand, facing, hitX, hitY, hitZ);
   }

    private int getLevelByPhase(EnumType variant) {
        switch (variant) {
            case ONE: return SRPConfigSystems.oneLevelDeploy;
            case TWO: return SRPConfigSystems.twoLevelDeploy;
            case THREE: return SRPConfigSystems.threeLevelDeploy;
            case FOUR: return SRPConfigSystems.fourLevelDeploy;
            case FIVE: return SRPConfigSystems.fiveLevelDeploy;
            case SIX: return SRPConfigSystems.sixLevelDeploy;
            case SEVEN: return SRPConfigSystems.sevenLevelDeploy;
            case EIGHT: return SRPConfigSystems.eightLevelDeploy;
            case NINE: return SRPConfigSystems.nineLevelDeploy;
            case TEN: return SRPConfigSystems.tenLevelDeploy;
            default: return 0;
        }
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(VARIANT);
    }

   public boolean removedByPlayer(BlockState state, World world, BlockPos pos, PlayerEntity player, boolean willHarvest) {
      this.playerWillDestroy(world, pos, state, player);
      return world.setBlock(pos, Blocks.AIR.defaultBlockState(), world.isClientSide ? 11 : 3);
   }

   public void func_190948_a(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      BlockState data = this.func_176203_a(stack.getDamageValue());
      int i = 0;
      switch ((EnumType)data.getValue(VARIANT)) {
         case EIGHT:
            i = SRPConfigSystems.luredValueEight;
            break;
         case FIVE:
            i = SRPConfigSystems.luredValueFive;
            break;
         case FOUR:
            i = SRPConfigSystems.luredValueFour;
            break;
         case ONE:
            i = SRPConfigSystems.luredValueOne;
            break;
         case SEVEN:
            i = SRPConfigSystems.luredValueSeven;
            break;
         case SIX:
            i = SRPConfigSystems.luredValueSix;
            break;
         case THREE:
            i = SRPConfigSystems.luredValueThree;
            break;
         case TWO:
            i = SRPConfigSystems.luredValueTwo;
            break;
         case NINE:
            i = SRPConfigSystems.luredValueNine;
            break;
         case TEN:
            i = SRPConfigSystems.luredValueTen;
      }

      tooltip.add(I18n.get("tooltip." + this.getDescriptionId(), new Object[]{i}));
   }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable IBlockReader worldIn, List<ITextComponent> tooltip, ITooltipFlag flagIn) {
        EnumType variant = this.defaultBlockState().getValue(VARIANT);
        tooltip.add(new TranslationTextComponent("tooltip." + this.getDescriptionId(), getCooldownByVariant(variant)));
    }

    private int getCooldownByVariant(EnumType variant) {
        switch (variant) {
            case ONE: return SRPConfigSystems.luredValueOne;
            case TWO: return SRPConfigSystems.luredValueTwo;
            case THREE: return SRPConfigSystems.luredValueThree;
            case FOUR: return SRPConfigSystems.luredValueFour;
            case FIVE: return SRPConfigSystems.luredValueFive;
            case SIX: return SRPConfigSystems.luredValueSix;
            case SEVEN: return SRPConfigSystems.luredValueSeven;
            case EIGHT:
            case NINE:
            case TEN: return SRPConfigSystems.luredValueEight;
            default: return 0;
        }
    }

    private boolean checkBlocks(World worldIn, BlockPos pos) {
        return worldIn.getBlockState(pos.north(3).east(3)).getBlock() == this
                && worldIn.getBlockState(pos.north(3).west(3)).getBlock() == this
                && worldIn.getBlockState(pos.south(3).east(3)).getBlock() == this
                && worldIn.getBlockState(pos.south(3).west(3)).getBlock() == this;
    }

    public enum EnumType implements IStringSerializable {
        ONE,
        TWO,
        THREE,
        FOUR,
        FIVE,
        SIX,
        SEVEN,
        EIGHT,
        NINE,
        TEN;

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase();
        }

        @Override
        public String toString() {
            return this.getSerializedName();
        }
    }
}
