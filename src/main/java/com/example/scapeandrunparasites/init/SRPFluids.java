package com.example.scapeandrunparasites.init;

import com.example.scapeandrunparasites.SRPMain;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.fluid.FlowingFluid;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.BucketItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidAttributes;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class SRPFluids {
    public static final ResourceLocation DEADBLOOD_STILL_RL =
            new ResourceLocation(SRPMain.MOD_ID, "block/deadblood_still");
    public static final ResourceLocation DEADBLOOD_FLOWING_RL =
            new ResourceLocation(SRPMain.MOD_ID, "block/deadblood_flowing");

    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.FLUIDS, SRPMain.MOD_ID);

    public static final RegistryObject<FlowingFluid> DEADBLOOD_FLUID = FLUIDS.register(
            "deadblood", () -> new ForgeFlowingFluid.Source(SRPFluids.DEADBLOOD_PROPERTIES)
    );

    public static final RegistryObject<FlowingFluid> DEADBLOOD_FLOWING = FLUIDS.register(
            "deadblood_flowing", () -> new ForgeFlowingFluid.Flowing(SRPFluids.DEADBLOOD_PROPERTIES)
    );

    public static final ForgeFlowingFluid.Properties DEADBLOOD_PROPERTIES = new ForgeFlowingFluid.Properties(
            DEADBLOOD_FLUID,
            DEADBLOOD_FLOWING,
            FluidAttributes.builder(DEADBLOOD_STILL_RL, DEADBLOOD_FLOWING_RL)
                    .viscosity(3000)
                    .density(1500)
    )
            .slopeFindDistance(2)
            .levelDecreasePerBlock(2)
            .block(() -> SRPFluids.DEADBLOOD_BLOCK.get())
            .bucket(() -> SRPFluids.DEADBLOOD_BUCKET.get());

    // Note: Once you create SRPBlocks and SRPItems, you can move these two RegistryObjects there if preferred
    public static final DeferredRegister<net.minecraft.block.Block> FLUID_BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, SRPMain.MOD_ID);
    public static final DeferredRegister<Item> FLUID_ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SRPMain.MOD_ID);

    public static final RegistryObject<FlowingFluidBlock> DEADBLOOD_BLOCK = FLUID_BLOCKS.register(
            "deadblood",
            () -> new FlowingFluidBlock(DEADBLOOD_FLUID, AbstractBlock.Properties.of(Material.WATER)
                    .noCollission()
                    .strength(100.0F)
                    .noDrops())
    );

    public static final RegistryObject<Item> DEADBLOOD_BUCKET = FLUID_ITEMS.register(
            "deadblood_bucket",
            () -> new BucketItem(DEADBLOOD_FLUID, new Item.Properties()
                    .craftRemainder(Items.BUCKET)
                    .stacksTo(1)
                    .tab(SRPMain.SRP_CREATIVETAB))
    );
}
