package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import net.minecraft.block.Block;
import net.minecraftforge.fml.network.PacketDistributor;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class BlockBiomePurifier extends BlockBase {
    public BlockBiomePurifier(float hardness, boolean tickRandom, float resistance) {
        super(Material.PLANT, hardness, tickRandom, resistance);
    }

    @Override
    public ActionResultType use(BlockState state, World worldIn, BlockPos pos, PlayerEntity playerIn, Hand hand, BlockRayTraceResult hit) {
        if (worldIn.isClientSide) {
            return ActionResultType.SUCCESS;
        }
        ItemStack held = playerIn.getMainHandItem();
        if (!held.isEmpty()) {
            return ActionResultType.PASS;
        }

        ParasiteEventWorld.killBiome(worldIn, pos, 16);
        worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        for (int i = 0; 3 >= i; ++i) {
            SRPMain.NETWORK.send(
                    PacketDistributor.ALL.noArg(),
                    new SRPPacketParticle((double) pos.getX() + 0.5D, (double) (pos.getY() + 1), (double) pos.getZ() + 0.5D, 0.5F, 0.5F, (byte) 2)
            );
        }
        return ActionResultType.SUCCESS;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;

        AxisAlignedBB box = new AxisAlignedBB(pos).inflate(32.0D);
        List<EntityParasiteBase> mobList = worldIn.getEntitiesOfClass(EntityParasiteBase.class, box);
        boolean oneTime = true;
        for (EntityParasiteBase mob : mobList) {
            if (oneTime && mob instanceof EntityPStationaryArchitect) {
                mob.addEffect(new EffectInstance(Effects.GLOWING, 200, 0, false, false));
                oneTime = false;
            }
            mob.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 600, 1, false, false));
        }

        int range = 5;
        for (int dx = -range; range >= dx; ++dx) {
            for (int dz = -range; range >= dz; ++dz) {
                for (int dy = -range; range >= dy; ++dy) {
                    BlockPos targetPos = pos.offset(dx, dy, dz);
                    Block targetBlock = worldIn.getBlockState(targetPos).getBlock();
                    if (targetBlock == SRPBlocks.InfestedStain.get()) {
                        BlockState stage5 = SRPBlocks.InfestedStain.get().defaultBlockState().setValue(BlockInfestedStain.STAGE, 5);
                        worldIn.setBlock(targetPos, stage5, 3);
                        worldIn.getBlockTicks().scheduleTick(targetPos, stage5.getBlock(), 40);
                    } else if (targetBlock == SRPBlocks.InfestedRubble.get()) {
                        BlockState stage5 = SRPBlocks.InfestedRubble.get().defaultBlockState().setValue(BlockInfestedRubble.STAGE, 5);
                        worldIn.setBlock(targetPos, stage5, 3);
                        worldIn.getBlockTicks().scheduleTick(targetPos, stage5.getBlock(), 40);
                    }
                }
            }
        }
    }
}
