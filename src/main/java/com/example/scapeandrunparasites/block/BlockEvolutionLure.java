package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.EntityParasiticScent;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.world.SRPSaveData;
import net.minecraftforge.fml.network.PacketDistributor;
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
import net.minecraft.item.ItemStack;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockEvolutionLure extends BlockBase {
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);

    public BlockEvolutionLure(Material material, float hardness, boolean tickRandom) {
        super(material, hardness, tickRandom);
        this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, EnumType.ONE));
    }

    @Override
    public ActionResultType use(BlockState state, World worldIn, BlockPos pos, PlayerEntity playerIn, Hand hand, BlockRayTraceResult hit) {
        if (!worldIn.isClientSide && SRPConfigSystems.useEvolution) {
            if (!playerIn.getMainHandItem().isEmpty()) {
                return ActionResultType.PASS;
            }

            SRPSaveData data = SRPSaveData.get(worldIn);
            int dim = SRPSaveData.getDimId(worldIn);
            EnumType variant = state.getValue(VARIANT);

            if (this.checkBlocks(worldIn, pos)) {
                BlockPos p1 = pos.north(3).east(3);
                BlockPos p2 = pos.north(3).west(3);
                BlockPos p3 = pos.south(3).east(3);
                BlockPos p4 = pos.south(3).west(3);
                worldIn.setBlock(p1, Blocks.AIR.defaultBlockState(), 3);
                worldIn.setBlock(p2, Blocks.AIR.defaultBlockState(), 3);
                worldIn.setBlock(p3, Blocks.AIR.defaultBlockState(), 3);
                worldIn.setBlock(p4, Blocks.AIR.defaultBlockState(), 3);

                SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle((double) p1.getX() + 0.5D, (double) pos.getY(), (double) p1.getZ() + 0.5D, 0.5F, 0.5F, (byte) 2));
                SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle((double) p2.getX() + 0.5D, (double) pos.getY(), (double) p2.getZ() + 0.5D, 0.5F, 0.5F, (byte) 2));
                SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle((double) p3.getX() + 0.5D, (double) pos.getY(), (double) p3.getZ() + 0.5D, 0.5F, 0.5F, (byte) 2));
                SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle((double) p4.getX() + 0.5D, (double) pos.getY(), (double) p4.getZ() + 0.5D, 0.5F, 0.5F, (byte) 2));

                playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lurec"), true);
                switch (variant) {
                    case ONE: data.setTotalKills(dim, -SRPConfigSystems.luredValueOneCool, true, worldIn, true); break;
                    case TWO: data.setTotalKills(dim, -SRPConfigSystems.luredValueTwoCool, true, worldIn, true); break;
                    case THREE: data.setTotalKills(dim, -SRPConfigSystems.luredValueThreeCool, true, worldIn, true); break;
                    case FOUR: data.setTotalKills(dim, -SRPConfigSystems.luredValueFourCool, true, worldIn, true); break;
                    case FIVE: data.setTotalKills(dim, -SRPConfigSystems.luredValueFiveCool, true, worldIn, true); break;
                    case SIX: data.setTotalKills(dim, -SRPConfigSystems.luredValueSixCool, true, worldIn, true); break;
                    case SEVEN: data.setTotalKills(dim, -SRPConfigSystems.luredValueSevenCool, true, worldIn, true); break;
                    case EIGHT: data.setTotalKills(dim, -SRPConfigSystems.luredValueEightCool, true, worldIn, true); break;
                    case NINE: data.setTotalKills(dim, -SRPConfigSystems.luredValueNineCool, true, worldIn, true); break;
                    case TEN: data.setTotalKills(dim, -SRPConfigSystems.luredValueTenCool, true, worldIn, true); break;
                }

                if (!playerIn.abilities.instabuild && SRPConfigSystems.useScent) {
                    EntityParasiticScent sss = new EntityParasiticScent(worldIn);
                    sss.setScentLevel(this.getLevelByPhase(variant));
                    sss.copyPosition(playerIn);
                    sss.setTargetToKill(playerIn, false);
                    sss.setDieToE(true);
                    sss.setCanFollow(true);
                    worldIn.addFreshEntity(sss);
                }

                LightningBoltEntity bolt = EntityType.LIGHTNING_BOLT.create(worldIn);
                if (bolt != null) {
                    bolt.moveTo((double) pos.getX() + 0.5D, pos.getY(), (double) pos.getZ() + 0.5D);
                    bolt.setVisualOnly(true);
                    worldIn.addFreshEntity(bolt);
                }
            } else {
                if (0 >= data.getEvolutionPhase(dim) + 1) {
                    return ActionResultType.PASS;
                }
                int cooldown = getCooldownByVariant(variant);
                if (variant == EnumType.NINE) cooldown = SRPConfigSystems.luredValueNine;
                if (variant == EnumType.TEN) cooldown = SRPConfigSystems.luredValueTen;
                data.setCooldown(cooldown, worldIn, dim);
                playerIn.displayClientMessage(new TranslationTextComponent("message.srparasites.lureb"), true);
            }

            worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            for (int i = 0; 3 >= i; ++i) {
                SRPMain.NETWORK.send(
                        PacketDistributor.ALL.noArg(),
                        new SRPPacketParticle((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D, 0.5F, 0.5F, (byte) 2)
                );
            }
            return ActionResultType.SUCCESS;
        }
        return ActionResultType.sidedSuccess(worldIn.isClientSide);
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
