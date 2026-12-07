package com.example.scapeandrunparasites.init;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.block.BlockBiomeCore;
import com.example.scapeandrunparasites.block.BlockBiomePurifier;
import com.example.scapeandrunparasites.block.BlockBloodyIce;
import com.example.scapeandrunparasites.block.BlockBuglin;
import com.example.scapeandrunparasites.block.BlockColonyCore;
import com.example.scapeandrunparasites.block.BlockColonyStructure;
import com.example.scapeandrunparasites.block.BlockDod;
import com.example.scapeandrunparasites.block.BlockEvolutionLure;
import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.block.BlockInfestedBush;
import com.example.scapeandrunparasites.block.BlockInfestedOre;
import com.example.scapeandrunparasites.block.BlockInfestedRemain;
import com.example.scapeandrunparasites.block.BlockInfestedRubble;
import com.example.scapeandrunparasites.block.BlockInfestedStain;
import com.example.scapeandrunparasites.block.BlockInfestedTrunk;
import com.example.scapeandrunparasites.block.BlockParasiteBush;
import com.example.scapeandrunparasites.block.BlockParasiteCanister;
import com.example.scapeandrunparasites.block.BlockParasiteCanisterC;
import com.example.scapeandrunparasites.block.BlockParasiteFog;
import com.example.scapeandrunparasites.block.BlockParasiteMouth;
import com.example.scapeandrunparasites.block.BlockParasiteRubble;
import com.example.scapeandrunparasites.block.BlockParasiteRubbleDense;
import com.example.scapeandrunparasites.block.BlockParasiteSapling;
import com.example.scapeandrunparasites.block.BlockParasiteStain;
import com.example.scapeandrunparasites.block.BlockParasiteThin;
import com.example.scapeandrunparasites.block.BlockParasiteTrunk;
import com.example.scapeandrunparasites.block.BlockSlabDouble;
import com.example.scapeandrunparasites.block.BlockSlabHalf;
import com.example.scapeandrunparasites.block.BlockStairBase;
import com.example.scapeandrunparasites.block.BlockVineBase;
import com.example.scapeandrunparasites.block.BlockWebBase;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.function.Supplier;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import com.example.scapeandrunparasites.entity.tile.TileEntityCanister;
import com.example.scapeandrunparasites.entity.tile.TileEntityDod;
import net.minecraft.tileentity.TileEntityType;

public class SRPBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, SRPMain.MOD_ID);

    public static final DeferredRegister<Item> BLOCK_ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SRPMain.MOD_ID);

    public static Block optionalDirt;
    public static Block optionalRub;

    // --- Infested Terrain Blocks ---
    public static final RegistryObject<Block> InfestedStain = registerWithItem("infestedstain",
            () -> new BlockInfestedStain(Material.DIRT, 0.7F, true), true);
    public static final RegistryObject<Block> InfestRemain = registerWithItem("infestremain",
            BlockInfestedRemain::new, true);
    public static final RegistryObject<Block> InfestedTrunk = registerWithItem("infestedtrunk",
            () -> new BlockInfestedTrunk(Material.WOOD, 2.1F, true), true);
    public static final RegistryObject<Block> InfestedRubble = registerWithItem("infestedrubble",
            () -> new BlockInfestedRubble(Material.STONE, 2.2F, true, 11.0F), true);
    public static final RegistryObject<Block> InfestedBush = registerWithItem("infestedbush",
            () -> new BlockInfestedBush(0.4F), true);
    public static final RegistryObject<Block> InfestedOre = registerWithItem("infestedore",
            () -> new BlockInfestedOre(Material.DIRT, 3.5F, false), true);
    public static final RegistryObject<Block> BloodyIce = registerWithItem("bloodyice",
            () -> new BlockBloodyIce(Material.ICE, 0.7F, true), true);

    // --- Cores, Colonies & Functional Blocks ---
    public static final RegistryObject<Block> BiomeHeart = registerWithItem("biomeheart",
            () -> new BlockBiomeCore(Material.STONE, 60.0F, true, 2500.0F), true);
    public static final RegistryObject<Block> ColonyHeart = registerWithItem("colonyheart",
            () -> new BlockColonyCore(Material.STONE, 60.0F, true, 2500.0F), true);
    public static final RegistryObject<Block> ColonyOutpost = registerWithItem("colonyoutpost",
            () -> new BlockColonyCore(Material.STONE, 30.0F, true, 1200.0F), true);
    public static final RegistryObject<Block> BiomePurifier = registerWithItem("biomepurifier",
            () -> new BlockBiomePurifier(2.0F, true, 5.0F), true);
    public static final RegistryObject<Block> ParasiteStructure = registerWithItem("parasitestructure",
            () -> new BlockColonyStructure(Material.STONE, 5.0F, true, 20.0F), true);
    public static final RegistryObject<Block> evolutionLure = BLOCKS.register("evolutionlure",
            () -> new BlockEvolutionLure(Material.STONE, 1.0F, true));
    public static final RegistryObject<Block> buglin = registerWithItem("tunnel",
            () -> new BlockBuglin(0.1F, true, 0.1F), true);
    public static final RegistryObject<Block> dodN = registerWithItem("dispatchern",
            () -> new BlockDod(0.1F, true, 0.1F), true);

    // --- Parasite Flora, Rubble, Canisters & Structural Blocks ---
    public static final RegistryObject<Block> ParasiteBush = registerWithItem("parasitebush",
            () -> new BlockParasiteBush(0.5F), true);
    public static final RegistryObject<Block> ParasiteCanister = registerWithItem("parasitecanister",
            () -> new BlockParasiteCanister(Material.SPONGE, 0.7F, true), true);
    public static final RegistryObject<Block> ParasiteCanisterActive = registerWithItem("canisteractive",
            () -> new BlockParasiteCanisterC(Material.STONE, 1.5F, true), true);
    public static final RegistryObject<Block> ParasiteTrunk = registerWithItem("parasitetrunk",
            () -> new BlockParasiteTrunk(Material.WOOD, 2.2F, true), true);
    public static final RegistryObject<Block> ParasiteStain = registerWithItem("parasitestain",
            () -> new BlockParasiteStain(Material.DIRT, 0.8F, true), true);
    public static final RegistryObject<Block> ParasiteRubble = registerWithItem("parasiterubble",
            () -> new BlockParasiteRubble(Material.STONE, 2.3F, true), true);
    public static final RegistryObject<Block> ParasiteRubbleDense = registerWithItem("parasiterubbledense",
            () -> new BlockParasiteRubbleDense(Material.STONE, 3.3F, true), true);
    public static final RegistryObject<Block> ParasiteThin = registerWithItem("parasitethin",
            () -> new BlockParasiteThin(2.2F), true);
    public static final RegistryObject<Block> ParasiteSapling = registerWithItem("parasitesapling",
            BlockParasiteSapling::new, true);
    public static final RegistryObject<Block> ParasiteMouth = registerWithItem("parasitemouth",
            () -> new BlockParasiteMouth(Material.SPONGE, 1.4F, true), true);
    public static final RegistryObject<Block> ParasiteVine = registerWithItem("parasitetendril",
            () -> new BlockVineBase(0.5F, true), true);
    public static final RegistryObject<Block> Gore = registerWithItem("gore",
            BlockGore::new, true);

    // --- Stairs & Slabs ---
    public static final RegistryObject<Block> ParasiteRubbleBoneStair = registerWithItem("parasiterubble_bonestairs",
            () -> new BlockStairBase(() -> ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE)), true);
    public static final RegistryObject<Block> ParasiteStainFleshStair = registerWithItem("parasitestain_fleshstairs",
            () -> new BlockStairBase(() -> ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH)), true);
    public static final RegistryObject<Block> ParasiteRubbleSlabHalf = registerWithItem("parasiterubble_slabhalf",
            () -> new BlockSlabHalf(Material.STONE, 3.3F), true);
    public static final RegistryObject<Block> ParasiteRubbleSlabDouble = BLOCKS.register("parasiterubble_slabdouble",
            () -> new BlockSlabDouble(Material.STONE, 3.3F));

    // --- Non-Item Utility Blocks ---
    public static final RegistryObject<Block> ParasiteFog = BLOCKS.register("parasitefog",
            BlockParasiteFog::new);
    public static final RegistryObject<Block> SRPWeb = BLOCKS.register("srpweb",
            BlockWebBase::new);

    public static final DeferredRegister<TileEntityType<?>> TILE_ENTITIES =
            DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, SRPMain.MOD_ID);

    public static final RegistryObject<TileEntityType<TileEntityCanister>> CANISTER_TILE =
            TILE_ENTITIES.register("canister", () -> TileEntityType.Builder.of(TileEntityCanister::new, ParasiteCanisterActive.get()).build(null));

    public static final RegistryObject<TileEntityType<TileEntityDod>> DOD_TILE =
            TILE_ENTITIES.register("dod", () -> TileEntityType.Builder.of(TileEntityDod::new, dodN.get()).build(null));

    private static RegistryObject<Block> registerWithItem(String name, Supplier<Block> blockSupplier, boolean inCreativeTab) {
        RegistryObject<Block> registered = BLOCKS.register(name, blockSupplier);
        Item.Properties itemProps = new Item.Properties();
        if (inCreativeTab) {
            itemProps.tab(SRPMain.SRP_CREATIVETAB);
        }
        BLOCK_ITEMS.register(name, () -> new BlockItem(registered.get(), itemProps));
        return registered;
    }

    public static void init() {
        optionalDirt = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(SRPConfigSystems.optionalBlock));
        optionalRub = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(SRPConfigSystems.optionalBlockRub));
    }

    @OnlyIn(Dist.CLIENT)
    public static void registerRenderLayers() {
        RenderTypeLookup.setRenderLayer(InfestedBush.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(InfestRemain.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ParasiteBush.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ParasiteSapling.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ParasiteVine.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ParasiteThin.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(Gore.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(buglin.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(SRPWeb.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ParasiteCanister.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ParasiteCanisterActive.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(BloodyIce.get(), RenderType.translucent());
        RenderTypeLookup.setRenderLayer(ParasiteMouth.get(), RenderType.translucent());
        RenderTypeLookup.setRenderLayer(ParasiteFog.get(), RenderType.translucent());
    }
}