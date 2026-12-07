package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPPotions;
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

        // TODO: Call ParasiteEventWorld.killBiome(worldIn, pos, 16) & send SRPPacketParticle once ported
        worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        return ActionResultType.SUCCESS;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;

        AxisAlignedBB box = new AxisAlignedBB(pos).inflate(32.0D);
        List<LivingEntity> mobList = worldIn.getEntitiesOfClass(LivingEntity.class, box);
        for (LivingEntity mob : mobList) {
            // TODO: Filter to EntityParasiteBase and apply glowing to EntityPStationaryArchitect once ported
            if (mob.getType().getRegistryName() != null && "srparasites".equals(mob.getType().getRegistryName().getNamespace())) {
                mob.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 600, 1, false, false));
                mob.addEffect(new EffectInstance(Effects.GLOWING, 200, 0, false, false));
            }
        }

        // TODO: Revert nearby InfestedStain & InfestedRubble blocks to STAGE 5 once SRPBlocks.InfestedStain & InfestedRubble are registered
    }
}
