package com.example.scapeandrunparasites.init;

import com.example.scapeandrunparasites.entity.tile.TileEntityInfuserFurnace;
import com.example.scapeandrunparasites.block.TileEntityFogNullifier;
import com.example.scapeandrunparasites.block.TileEntityParasiteBarrier;
import com.example.scapeandrunparasites.block.TileEntityInfestationPurifier;
import com.example.scapeandrunparasites.entity.tile.TileEntityRelayController;
import com.example.scapeandrunparasites.entity.tile.TileEntityInfestedFurnace;
import com.example.scapeandrunparasites.block.TileEntityDermoidCyst;
import com.example.scapeandrunparasites.entity.tile.TileEntityTrophy;
import com.example.scapeandrunparasites.entity.tile.TileEntityNodeRelay;
import com.example.scapeandrunparasites.entity.tile.TileEntityParasiteLoot;
import com.example.scapeandrunparasites.block.BlockAlveoli;
import com.example.scapeandrunparasites.block.BlockAlveoliGrowth;
import com.example.scapeandrunparasites.block.BlockAshenGlass;
import com.example.scapeandrunparasites.block.BlockAssimilatedPumpkin;
import com.example.scapeandrunparasites.block.BlockAssimilatedReed;
import com.example.scapeandrunparasites.block.BlockBase;
import com.example.scapeandrunparasites.block.BlockBiomassBlock;
import com.example.scapeandrunparasites.block.BlockDeadheadLeaves;
import com.example.scapeandrunparasites.block.BlockDermoidCyst;
import com.example.scapeandrunparasites.block.BlockDiseasedSponge;
import com.example.scapeandrunparasites.block.BlockEntityTrophy;
import com.example.scapeandrunparasites.block.BlockEpitomeInfestationWarpDiffuser;
import com.example.scapeandrunparasites.block.BlockEscaBulb;
import com.example.scapeandrunparasites.block.BlockFallingInfestedStain;
import com.example.scapeandrunparasites.block.BlockFluid;
import com.example.scapeandrunparasites.block.BlockFogNullifier;
import com.example.scapeandrunparasites.block.BlockHairFolliclePillar;
import com.example.scapeandrunparasites.block.BlockHarleskinnFence;
import com.example.scapeandrunparasites.block.BlockHarleskinnSlab;
import com.example.scapeandrunparasites.block.BlockHarleskinnStairs;
import com.example.scapeandrunparasites.block.BlockHirsuteHair;
import com.example.scapeandrunparasites.block.BlockInfestationPurifier;
import com.example.scapeandrunparasites.block.BlockInfestedColumn;
import com.example.scapeandrunparasites.block.BlockInfestedFurnace;
import com.example.scapeandrunparasites.block.BlockInfuserFurnace;
import com.example.scapeandrunparasites.block.BlockLeafLike;
import com.example.scapeandrunparasites.block.BlockLipomaMass;
import com.example.scapeandrunparasites.block.BlockLocs;
import com.example.scapeandrunparasites.block.BlockNodeLamp;
import com.example.scapeandrunparasites.block.BlockNodeRelay;
import com.example.scapeandrunparasites.block.BlockParasiteBarrier;
import com.example.scapeandrunparasites.block.BlockParasiteCactus;
import com.example.scapeandrunparasites.block.BlockParasiteLoot;
import com.example.scapeandrunparasites.block.BlockParasitePlank;
import com.example.scapeandrunparasites.block.BlockParasiteSpreading;
import com.example.scapeandrunparasites.block.BlockPottedSRPFlower;
import com.example.scapeandrunparasites.block.BlockRelay;
import com.example.scapeandrunparasites.block.BlockRelayController;
import com.example.scapeandrunparasites.block.BlockResidue;
import com.example.scapeandrunparasites.block.BlockResiduePlants;
import com.example.scapeandrunparasites.block.BlockSRPBookshelf;
import com.example.scapeandrunparasites.block.BlockSRPButton;
import com.example.scapeandrunparasites.block.BlockSRPFlower;
import com.example.scapeandrunparasites.block.BlockSRPLadder;
import com.example.scapeandrunparasites.block.BlockSRPPressurePlate;
import com.example.scapeandrunparasites.block.BlockSRPWorkbench;
import com.example.scapeandrunparasites.block.BlockSickAlveoli;
import com.example.scapeandrunparasites.block.BlockSnowCoveredGrass;
import com.example.scapeandrunparasites.block.BlockSnowGrass;
import com.example.scapeandrunparasites.block.BlockSolidAlveoli;
import com.example.scapeandrunparasites.block.BlockThornshade;
import com.example.scapeandrunparasites.block.BlockTressesHair;
import com.example.scapeandrunparasites.block.BlockWallBase;
import com.example.scapeandrunparasites.block.SRPDoor;
import com.example.scapeandrunparasites.block.SRPGlassPane;
import com.example.scapeandrunparasites.block.SRPTrapDoor;
import net.minecraft.block.SoundType;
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

    // --- Added in SRP 1.10.9 ---
    public static final RegistryObject<Block> RELAY_CONTROLLER = registerWithItem("relaycontroller",
            () -> new BlockRelayController("relaycontroller"), true);
    public static final RegistryObject<Block> PARASITE_BARRIER = registerWithItem("parasite_barrier",
            () -> new BlockParasiteBarrier(), true);
    public static final RegistryObject<Block> DermoidCyst = registerWithItem("dermoid_cyst",
            () -> new BlockDermoidCyst(), true);
    public static final RegistryObject<Block> NODE_LAMP = registerWithItem("node_redstone_lamp",
            () -> new BlockNodeLamp(), true);
    public static final RegistryObject<Block> BiomassBlock = registerWithItem("biomass_block",
            () -> new BlockBiomassBlock("biomass_block"), true);
    public static final RegistryObject<Block> ResidueBlock = registerWithItem("residue_block",
            () -> new BlockResidue("residue_block"), true);
    public static final RegistryObject<Block> NODE_RELAY = registerWithItem("noderelay",
            () -> new BlockNodeRelay("noderelay"), true);
    public static final RegistryObject<Block> RelayBase = registerWithItem("relay_base",
            () -> new BlockRelay("relay_base"), true);
    public static final RegistryObject<Block> RelayMiddle = registerWithItem("relay_middle",
            () -> new BlockRelay("relay_middle"), true);
    public static final RegistryObject<Block> RelayRoof = registerWithItem("relay_roof",
            () -> new BlockRelay("relay_roof"), true);
    public static final RegistryObject<Block> FogNullifier = registerWithItem("fog_nullifier",
            () -> new BlockFogNullifier("fog_nullifier"), true);
    public static final RegistryObject<Block> ResiduePlants = registerWithItem("residue_plants",
            () -> new BlockResiduePlants("residue_plants"), true);
    public static final RegistryObject<Block> InfuserFurnace = registerWithItem("infuser_furnace",
            () -> new BlockInfuserFurnace("infuser_furnace"), true);
    public static final RegistryObject<Block> relaycontroller_dummy = registerWithItem("relay_controller_dummy",
            () -> new BlockRelay("relay_controller_dummy"), true);
    public static final RegistryObject<Block> SnowTallGrass = registerWithItem("snow_tall_grass",
            () -> new BlockSnowGrass("snow_tall_grass", true), true);
    public static final RegistryObject<Block> SnowShortGrass = registerWithItem("snow_short_grass",
            () -> new BlockSnowGrass("snow_short_grass", false), true);
    public static final RegistryObject<Block> SnowCoveredGrass = registerWithItem("snow_covered_grass",
            () -> new BlockSnowCoveredGrass("snow_covered_grass"), true);
    public static final RegistryObject<Block> TrophyVoidOrb = registerWithItem("trophy_void_orb",
            () -> new BlockEntityTrophy(Material.STONE, "trophy_void_orb", "srparasites:orbvoid", true, BlockEntityTrophy.TrophyTextureMode.DEFAULT, true, 3.0F, 5.0F), true);
    public static final RegistryObject<Block> TrophyBoomOrb = registerWithItem("trophy_boom_orb",
            () -> new BlockEntityTrophy(Material.STONE, "trophy_boom_orb", "srparasites:orbboom", true, BlockEntityTrophy.TrophyTextureMode.DEFAULT, true, 3.0F, 5.0F), true);
    public static final RegistryObject<Block> ASSIMILATED_BLOSSOM = registerWithItem("assimilated_blossom",
            () -> new BlockSRPFlower("assimilated_blossom"), true);
    public static final RegistryObject<Block> POTTED_ASSIMILATED_BLOSSOM = registerWithItem("potted_assimilated_blossom",
            () -> new BlockPottedSRPFlower("potted_assimilated_blossom", Item.byBlock(SRPBlocks.ASSIMILATED_BLOSSOM.get())), true);
    public static final RegistryObject<Block> POTTED_CONSUMED_ASSIMILATED_BLOSSOM = registerWithItem("potted_consumed_assimilated_blossom",
            () -> new BlockPottedSRPFlower("potted_consumed_assimilated_blossom", Item.byBlock(SRPBlocks.ASSIMILATED_BLOSSOM.get())), true);
    public static final RegistryObject<Block> INFESTED_FURNACE = registerWithItem("infested_furnace",
            () -> new BlockInfestedFurnace(), true);
    public static final RegistryObject<Block> INFESTED_POT = registerWithItem("infested_pot",
            () -> new BlockPottedSRPFlower("infested_pot", (Item)null), true);
    public static final RegistryObject<Block> CONSUMED_POT = registerWithItem("consumed_pot",
            () -> new BlockPottedSRPFlower("consumed_pot", (Item)null), true);
    public static final RegistryObject<Block> Alveoli = registerWithItem("alveoli",
            () -> new BlockAlveoli(), true);
    public static final RegistryObject<Block> SickAlveoli = registerWithItem("sick_alveoli",
            () -> new BlockSickAlveoli(), true);
    public static final RegistryObject<Block> AlveoliGrowth = registerWithItem("alveoli_growth",
            () -> new BlockAlveoliGrowth(), true);
    public static final RegistryObject<Block> SolidAlveoliBlock = registerWithItem("solid_alveoli_block",
            () -> new BlockSolidAlveoli(), true);
    public static final RegistryObject<Block> InfestedCobblestone = registerWithItem("infested_cobblestone",
            () -> new BlockInfestedStain(Material.STONE, "infested_cobblestone", 2.0F, true, true), true);
    public static final RegistryObject<Block> InfestPurify = registerWithItem("infestation_purifier",
            () -> new BlockInfestationPurifier("infestation_purifier"), true);
    public static final RegistryObject<Block> EscaBulbWhite = registerWithItem("esca_bulb_white",
            () -> new BlockEscaBulb("esca_bulb_white"), true);
    public static final RegistryObject<Block> EscaBulbOrange = registerWithItem("esca_bulb_orange",
            () -> new BlockEscaBulb("esca_bulb_orange"), true);
    public static final RegistryObject<Block> EscaBulbMagenta = registerWithItem("esca_bulb_magenta",
            () -> new BlockEscaBulb("esca_bulb_magenta"), true);
    public static final RegistryObject<Block> EscaBulbLightBlue = registerWithItem("esca_bulb_light_blue",
            () -> new BlockEscaBulb("esca_bulb_light_blue"), true);
    public static final RegistryObject<Block> EscaBulbYellow = registerWithItem("esca_bulb_yellow",
            () -> new BlockEscaBulb("esca_bulb_yellow"), true);
    public static final RegistryObject<Block> EscaBulbLime = registerWithItem("esca_bulb_lime",
            () -> new BlockEscaBulb("esca_bulb_lime"), true);
    public static final RegistryObject<Block> EscaBulbPink = registerWithItem("esca_bulb_pink",
            () -> new BlockEscaBulb("esca_bulb_pink"), true);
    public static final RegistryObject<Block> EscaBulbGray = registerWithItem("esca_bulb_gray",
            () -> new BlockEscaBulb("esca_bulb_gray"), true);
    public static final RegistryObject<Block> EscaBulbLightGray = registerWithItem("esca_bulb_light_gray",
            () -> new BlockEscaBulb("esca_bulb_light_gray"), true);
    public static final RegistryObject<Block> EscaBulbCyan = registerWithItem("esca_bulb_cyan",
            () -> new BlockEscaBulb("esca_bulb_cyan"), true);
    public static final RegistryObject<Block> EscaBulbPurple = registerWithItem("esca_bulb_purple",
            () -> new BlockEscaBulb("esca_bulb_purple"), true);
    public static final RegistryObject<Block> EscaBulbBlue = registerWithItem("esca_bulb_blue",
            () -> new BlockEscaBulb("esca_bulb_blue"), true);
    public static final RegistryObject<Block> EscaBulbBrown = registerWithItem("esca_bulb_brown",
            () -> new BlockEscaBulb("esca_bulb_brown"), true);
    public static final RegistryObject<Block> EscaBulbGreen = registerWithItem("esca_bulb_green",
            () -> new BlockEscaBulb("esca_bulb_green"), true);
    public static final RegistryObject<Block> EscaBulbRed = registerWithItem("esca_bulb_red",
            () -> new BlockEscaBulb("esca_bulb_red"), true);
    public static final RegistryObject<Block> EscaBulbBlack = registerWithItem("esca_bulb_black",
            () -> new BlockEscaBulb("esca_bulb_black"), true);
    public static final RegistryObject<Block> EscaBulb = registerWithItem("esca_bulb",
            () -> new BlockEscaBulb("esca_bulb"), true);
    public static final RegistryObject<Block> ParasitePlank = registerWithItem("parasiteplank",
            () -> new BlockParasitePlank(Material.WOOD, "parasiteplank", 2.2F, true, true), true);
    public static final RegistryObject<Block> ParasiteLoot = registerWithItem("parasiteloot",
            () -> new BlockParasiteLoot(Material.DIRT, "parasiteloot", 3.5F, true, true), true);
    public static final RegistryObject<Block> ParasiteRubbleFleshWall = registerWithItem("parasiterubble_flesh_wall",
            () -> new BlockWallBase("parasiterubble_flesh_wall", true, SRPBlocks.ParasiteRubble.get()), true);
    public static final RegistryObject<Block> InfestedPlanks = registerWithItem("infested_planks",
            () -> new BlockInfestedRubble(Material.WOOD, "infested_planks", 2.0F, true, true, 5.0F), true);
    public static final RegistryObject<Block> InfestedStoneBricks = registerWithItem("infested_stone_bricks",
            () -> new BlockInfestedRubble(Material.STONE, "infested_stone_bricks", 1.5F, true, true, 10.0F), true);
    public static final RegistryObject<Block> InfestedTerracotta = registerWithItem("infested_terracotta",
            () -> new BlockInfestedRubble(Material.STONE, "infested_terracotta", 1.25F, true, true, 4.2F), true);
    public static final RegistryObject<Block> PolishedInfestedStone = registerWithItem("infested_stone_polished",
            () -> new BlockInfestedRubble(Material.STONE, "infested_stone_polished", 1.5F, true, true, 10.0F), true);
    public static final RegistryObject<Block> ResidueBricks = registerWithItem("residue_bricks",
            () -> new BlockInfestedRubble(Material.STONE, "residue_bricks", 1.5F, true, true, 10.0F), true);
    public static final RegistryObject<Block> InfestedColumn = registerWithItem("infested_column",
            () -> new BlockInfestedColumn("infested_column"), true);
    public static final RegistryObject<Block> InfestedSandstone = registerWithItem("inf_ss",
            () -> new BlockInfestedRubble(Material.STONE, "inf_ss", 0.8F, true, true, 4.0F), true);
    public static final RegistryObject<Block> InfestedSandstoneChiseled = registerWithItem("inf_ss_chiseled",
            () -> new BlockInfestedRubble(Material.STONE, "inf_ss_chiseled", 0.8F, true, true, 4.0F), true);
    public static final RegistryObject<Block> InfestedSandstoneCut = registerWithItem("inf_ss_cut",
            () -> new BlockInfestedRubble(Material.STONE, "inf_ss_cut", 0.8F, true, true, 4.0F), true);
    public static final RegistryObject<Block> AshenGlass = registerWithItem("ashen_glass",
            () -> new BlockAshenGlass("ashen_glass"), true);
    public static final RegistryObject<Block> ShroudedGlass = registerWithItem("shrouded_glass",
            () -> new BlockAshenGlass("shrouded_glass"), true);
    public static final RegistryObject<Block> HarlequinnGlass = registerWithItem("harlequinn_glass",
            () -> new BlockAshenGlass("harlequinn_glass"), true);
    public static final RegistryObject<Block> BloodyGlass = registerWithItem("bloody_glass",
            () -> new BlockAshenGlass("bloody_glass"), true);
    public static final RegistryObject<Block> InfestedGlass = registerWithItem("infested_glass",
            () -> new BlockAshenGlass("infested_glass"), true);
    public static final RegistryObject<Block> ShadeGlass = registerWithItem("shade_glass",
            () -> new BlockAshenGlass("shade_glass"), true);
    public static final RegistryObject<Block> SepiaGlass = registerWithItem("sepia_glass",
            () -> new BlockAshenGlass("sepia_glass"), true);
    public static final RegistryObject<Block> MoodyGlass = registerWithItem("moody_glass",
            () -> new BlockAshenGlass("moody_glass"), true);
    public static final RegistryObject<Block> ASHEN_GLASS_PANE = registerWithItem("ashen_glass_pane",
            () -> new SRPGlassPane("ashen_glass_pane"), true);
    public static final RegistryObject<Block> INFESTED_GLASS_PANE = registerWithItem("infested_glass_pane",
            () -> new SRPGlassPane("infested_glass_pane"), true);
    public static final RegistryObject<Block> BLOODY_GLASS_PANE = registerWithItem("bloody_glass_pane",
            () -> new SRPGlassPane("bloody_glass_pane"), true);
    public static final RegistryObject<Block> HARLEQUINN_GLASS_PANE = registerWithItem("harlequinn_glass_pane",
            () -> new SRPGlassPane("harlequinn_glass_pane"), true);
    public static final RegistryObject<Block> SHROUDED_GLASS_PANE = registerWithItem("shrouded_glass_pane",
            () -> new SRPGlassPane("shrouded_glass_pane"), true);
    public static final RegistryObject<Block> SHADE_GLASS_PANE = registerWithItem("shade_glass_pane",
            () -> new SRPGlassPane("shade_glass_pane"), true);
    public static final RegistryObject<Block> SEPIA_GLASS_PANE = registerWithItem("sepia_glass_pane",
            () -> new SRPGlassPane("sepia_glass_pane"), true);
    public static final RegistryObject<Block> MOODY_GLASS_PANE = registerWithItem("moody_glass_pane",
            () -> new SRPGlassPane("moody_glass_pane"), true);
    public static final RegistryObject<Block> EpitomeInfestationWarpDiffuser = registerWithItem("epitome_infestation_warp_diffuser",
            () -> new BlockEpitomeInfestationWarpDiffuser(), true);
    public static final RegistryObject<Block> GothStem = registerWithItem("goth_stem",
            () -> new BlockInfestedColumn("goth_stem"), true);
    public static final RegistryObject<Block> AssimilatedPumpkin = registerWithItem("assimilated_pumpkin",
            () -> new BlockAssimilatedPumpkin("assimilated_pumpkin", false), true);
    public static final RegistryObject<Block> AssimilatedJackOLantern = registerWithItem("assimilated_jack_o_lantern",
            () -> new BlockAssimilatedPumpkin("assimilated_jack_o_lantern", true), true);
    public static final RegistryObject<Block> AssimilatedSugarCane = registerWithItem("assimilatedsugarcane",
            () -> new BlockAssimilatedReed(), true);
    public static final RegistryObject<Block> CookedFlesh = registerWithItem("cooked_flesh",
            () -> new BlockInfestedRubble(Material.WOOD, "cooked_flesh", 2.0F, true, false, 5.0F), true);
    public static final RegistryObject<Block> CookedFleshPlanks = registerWithItem("cooked_flesh_planks",
            () -> new BlockInfestedRubble(Material.WOOD, "cooked_flesh_planks", 2.0F, true, false, 5.0F), true);
    public static final RegistryObject<Block> FleshPlanks = registerWithItem("flesh_planks",
            () -> new BlockInfestedRubble(Material.WOOD, "flesh_planks", 2.0F, true, false, 5.0F), true);
    public static final RegistryObject<Block> GothPlanks = registerWithItem("goth_planks",
            () -> new BlockInfestedRubble(Material.WOOD, "goth_planks", 2.0F, true, false, 5.0F), true);
    public static final RegistryObject<Block> BrusewoodPlanks = registerWithItem("brusewood_planks",
            () -> new BlockInfestedRubble(Material.WOOD, "brusewood_planks", 2.0F, true, false, 5.0F), true);
    public static final RegistryObject<Block> ConsumedPlanks = registerWithItem("consumed_planks",
            () -> new BlockInfestedRubble(Material.WOOD, "consumed_planks", 2.0F, true, false, 5.0F), true);
    public static final RegistryObject<Block> SemiorganicBlock = registerWithItem("semiorganic_block",
            () -> new BlockBase(Material.METAL, "semiorganic_block", 2.0F, true, false, 5.0F), true);
    public static final RegistryObject<Block> InfestedButton = registerWithItem("infested_button",
            () -> new BlockSRPButton("infested_button"), true);
    public static final RegistryObject<Block> CookedFleshButton = registerWithItem("cooked_flesh_button",
            () -> new BlockSRPButton("cooked_flesh_button"), true);
    public static final RegistryObject<Block> FleshButton = registerWithItem("flesh_button",
            () -> new BlockSRPButton("flesh_button"), true);
    public static final RegistryObject<Block> GothButton = registerWithItem("goth_button",
            () -> new BlockSRPButton("goth_button"), true);
    public static final RegistryObject<Block> BrucewoodButton = registerWithItem("brucewood_button",
            () -> new BlockSRPButton("brucewood_button"), true);
    public static final RegistryObject<Block> ConsumedButton = registerWithItem("consumed_button",
            () -> new BlockSRPButton("consumed_button"), true);
    public static final RegistryObject<Block> DeadheadButton = registerWithItem("deadhead_button",
            () -> new BlockSRPButton("deadhead_button"), true);
    public static final RegistryObject<Block> GothLadder = registerWithItem("goth_ladder",
            () -> new BlockSRPLadder("goth_ladder"), true);
    public static final RegistryObject<Block> FleshLadder = registerWithItem("flesh_ladder",
            () -> new BlockSRPLadder("flesh_ladder"), true);
    public static final RegistryObject<Block> BruisewoodLadder = registerWithItem("bruisewood_ladder",
            () -> new BlockSRPLadder("bruisewood_ladder"), true);
    public static final RegistryObject<Block> InfestedLadder = registerWithItem("infested_ladder",
            () -> new BlockSRPLadder("infested_ladder"), true);
    public static final RegistryObject<Block> DeadheadLadder = registerWithItem("deadhead_ladder",
            () -> new BlockSRPLadder("deadhead_ladder"), true);
    public static final RegistryObject<Block> CookedFleshLadder = registerWithItem("cooked_flesh_ladder",
            () -> new BlockSRPLadder("cooked_flesh_ladder"), true);
    public static final RegistryObject<Block> ConsumedLadder = registerWithItem("consumed_ladder",
            () -> new BlockSRPLadder("consumed_ladder"), true);
    public static final RegistryObject<Block> DeadheadBookshelf = registerWithItem("deadhead_bookshelf",
            () -> new BlockSRPBookshelf("deadhead_bookshelf"), true);
    public static final RegistryObject<Block> CookedFleshBookshelf = registerWithItem("cooked_flesh_bookshelf",
            () -> new BlockSRPBookshelf("cooked_flesh_bookshelf"), true);
    public static final RegistryObject<Block> ConsumedBookshelf = registerWithItem("consumed_bookshelf",
            () -> new BlockSRPBookshelf("consumed_bookshelf"), true);
    public static final RegistryObject<Block> InfestedBookshelf = registerWithItem("infested_bookshelf",
            () -> new BlockSRPBookshelf("infested_bookshelf"), true);
    public static final RegistryObject<Block> BruisewoodBookshelf = registerWithItem("bruisewood_bookshelf",
            () -> new BlockSRPBookshelf("bruisewood_bookshelf"), true);
    public static final RegistryObject<Block> FleshBookshelf = registerWithItem("flesh_bookshelf",
            () -> new BlockSRPBookshelf("flesh_bookshelf"), true);
    public static final RegistryObject<Block> GothBookshelf = registerWithItem("goth_bookshelf",
            () -> new BlockSRPBookshelf("goth_bookshelf"), true);
    public static final RegistryObject<Block> DeadheadPressurePlate = registerWithItem("deadhead_pressure_plate",
            () -> new BlockSRPPressurePlate("deadhead_pressure_plate"), true);
    public static final RegistryObject<Block> InfestedPressurePlate = registerWithItem("infested_pressure_plate",
            () -> new BlockSRPPressurePlate("infested_pressure_plate"), true);
    public static final RegistryObject<Block> CookedFleshPressurePlate = registerWithItem("cooked_flesh_pressure_plate",
            () -> new BlockSRPPressurePlate("cooked_flesh_pressure_plate"), true);
    public static final RegistryObject<Block> FleshPressurePlate = registerWithItem("flesh_pressure_plate",
            () -> new BlockSRPPressurePlate("flesh_pressure_plate"), true);
    public static final RegistryObject<Block> GothPressurePlate = registerWithItem("goth_pressure_plate",
            () -> new BlockSRPPressurePlate("goth_pressure_plate"), true);
    public static final RegistryObject<Block> BrusewoodPressurePlate = registerWithItem("brusewood_pressure_plate",
            () -> new BlockSRPPressurePlate("brusewood_pressure_plate"), true);
    public static final RegistryObject<Block> ConsumedPressurePlate = registerWithItem("consumed_pressure_plate",
            () -> new BlockSRPPressurePlate("consumed_pressure_plate"), true);
    public static final RegistryObject<Block> HarlequinnGrass = registerWithItem("harlequinn_grass",
            () -> new BlockParasiteSpreading(Material.DIRT, "harlequinn_grass", 0.6F, true, false), true);
    public static final RegistryObject<Block> HairFollicleBlock = registerWithItem("hair_follicle_block",
            () -> new BlockHairFolliclePillar("hair_follicle_block", Material.WOOD), true);
    public static final RegistryObject<Block> LocsBlock = registerWithItem("locs_block",
            () -> new BlockLocs(Material.WOOL, "locs_block", 0.8F, true, true), true);
    public static final RegistryObject<Block> InfestedLeaves = registerWithItem("infested_leaves",
            () -> new BlockLeafLike("infested_leaves"), true);
    public static final RegistryObject<Block> InfestedLeavesFast = registerWithItem("infested_leaves_fast",
            () -> new BlockLeafLike("infested_leaves_fast"), true);
    public static final RegistryObject<Block> DeadheadLeaves = registerWithItem("deadhead_leaves",
            () -> new BlockDeadheadLeaves("deadhead_leaves"), true);
    public static final RegistryObject<Block> HirsuteHair = registerWithItem("hirsute_hair",
            () -> new BlockHirsuteHair("hirsute_hair"), true);
    public static final RegistryObject<Block> TressesHair = registerWithItem("tresses_hair",
            () -> new BlockTressesHair("tresses_hair"), true);
    public static final RegistryObject<Block> LipomaMass = registerWithItem("lipoma_mass",
            () -> new BlockLipomaMass("lipoma_mass"), true);
    public static final RegistryObject<Block> HarleskinnFence = registerWithItem("harleskinn_fence",
            () -> new BlockHarleskinnFence("harleskinn_fence"), true);
    public static final RegistryObject<Block> InfestedFence = registerWithItem("infested_fence",
            () -> new BlockHarleskinnFence("infested_fence"), true);
    public static final RegistryObject<Block> DeadheadFence = registerWithItem("deadhead_fence",
            () -> new BlockHarleskinnFence("deadhead_fence"), true);
    public static final RegistryObject<Block> GothFence = registerWithItem("goth_fence",
            () -> new BlockHarleskinnFence("goth_fence"), true);
    public static final RegistryObject<Block> ConsumedFence = registerWithItem("consumed_fence",
            () -> new BlockHarleskinnFence("consumed_fence"), true);
    public static final RegistryObject<Block> BrusewoodFence = registerWithItem("bruisewood_fence",
            () -> new BlockHarleskinnFence("bruisewood_fence"), true);
    public static final RegistryObject<Block> CookedFleshFence = registerWithItem("cooked_flesh_fence",
            () -> new BlockHarleskinnFence("cooked_flesh_fence"), true);
    public static final RegistryObject<Block> FleshFence = registerWithItem("flesh_fence",
            () -> new BlockHarleskinnFence("flesh_fence"), true);
    public static final RegistryObject<Block> ConsumedWorkbench = registerWithItem("consumed_workbench",
            () -> new BlockSRPWorkbench("consumed_workbench", 2.5F, true, 12.5F), true);
    public static final RegistryObject<Block> InfestedWorkbench = registerWithItem("infested_workbench",
            () -> new BlockSRPWorkbench("infested_workbench", 2.5F, true, 12.5F), true);
    public static final RegistryObject<Block> ParasiteCactus = registerWithItem("infested_cactus",
            () -> new BlockParasiteCactus("infested_cactus", 0.4F, true, 0.4F), true);
    public static final RegistryObject<Block> HarleskinnSlab = registerWithItem("harleskinn_slab",
            () -> new BlockHarleskinnSlab(false, "harleskinn_slab", "axe", 1, SRPSoundTypes.FLESH, 2.0F, 3.0F, true), true);
    public static final RegistryObject<Block> InfestedCobblestoneSlab = registerWithItem("infested_cobblestone_slab",
            () -> new BlockHarleskinnSlab(false, "infested_cobblestone_slab", "pickaxe", 1, SoundType.STONE, 2.0F, 3.0F, true), true);
    public static final RegistryObject<Block> InfestedStoneSlab = registerWithItem("infested_stone_slab",
            () -> new BlockHarleskinnSlab(false, "infested_stone_slab", "pickaxe", 1, SoundType.STONE, 2.0F, 3.0F, true), true);
    public static final RegistryObject<Block> InfestedDirtSlab = registerWithItem("infested_dirt_slab",
            () -> new BlockHarleskinnSlab(false, "infested_dirt_slab", "shovel", 0, SRPSoundTypes.FLESH, 0.5F, 0.5F, true), true);
    public static final RegistryObject<Block> ReinforcedHivestoneSlab = registerWithItem("reinforced_hivestone_slab",
            () -> new BlockHarleskinnSlab(false, "reinforced_hivestone_slab", "pickaxe", 1, SoundType.STONE, 3.0F, 9.0F, true), true);
    public static final RegistryObject<Block> ParasiticColonyCoreSlab = registerWithItem("parasitic_colony_core_slab",
            () -> new BlockHarleskinnSlab(false, "parasitic_colony_core_slab", "pickaxe", 1, SRPSoundTypes.FLESH, 2.0F, 6.0F, true), true);
    public static final RegistryObject<Block> SacOfFleshSlab = registerWithItem("sac_of_flesh_slab",
            () -> new BlockHarleskinnSlab(false, "sac_of_flesh_slab", "axe", 1, SRPSoundTypes.FLESH, 1.0F, 2.0F, true), true);
    public static final RegistryObject<Block> DeadHeadPlankSlab = registerWithItem("dead_head_plank_slab",
            () -> new BlockHarleskinnSlab(false, "dead_head_plank_slab", "axe", 1, SoundType.STONE, 2.0F, 3.0F, true), true);
    public static final RegistryObject<Block> WeatheredBricksSlab = registerWithItem("weathered_bricks_slab",
            () -> new BlockHarleskinnSlab(false, "weathered_bricks_slab", "pickaxe", 1, SoundType.STONE, 2.0F, 6.0F, true), true);
    public static final RegistryObject<Block> ParasiticCompressedColonyStoneSlab = registerWithItem("parasitic_compressed_colony_stone_slab",
            () -> new BlockHarleskinnSlab(false, "parasitic_compressed_colony_stone_slab", "pickaxe", 1, SoundType.STONE, 3.0F, 9.0F, true), true);
    public static final RegistryObject<Block> WeatheredCobblestoneSlab = registerWithItem("weathered_cobblestone_slab",
            () -> new BlockHarleskinnSlab(false, "weathered_cobblestone_slab", "pickaxe", 1, SoundType.STONE, 2.0F, 6.0F, true), true);
    public static final RegistryObject<Block> FrostWeatheredStoneSlab = registerWithItem("frost_weathered_stone_slab",
            () -> new BlockHarleskinnSlab(false, "frost_weathered_stone_slab", "pickaxe", 1, SoundType.STONE, 2.0F, 6.0F, true), true);
    public static final RegistryObject<Block> InfestedStoneBrickSlab = registerWithItem("infested_stone_brick_slab",
            () -> new BlockHarleskinnSlab(false, "infested_stone_brick_slab", "pickaxe", 1, SoundType.STONE, 2.0F, 6.0F, true), true);
    public static final RegistryObject<Block> InfestedTerracottaSlab = registerWithItem("infested_terracotta_slab",
            () -> new BlockHarleskinnSlab(false, "infested_terracotta_slab", "pickaxe", 1, SoundType.STONE, 1.25F, 4.2F, true), true);
    public static final RegistryObject<Block> PolishedInfestedStoneSlab = registerWithItem("polished_infested_stone_slab",
            () -> new BlockHarleskinnSlab(false, "polished_infested_stone_slab", "pickaxe", 1, SoundType.STONE, 2.0F, 6.0F, true), true);
    public static final RegistryObject<Block> ResidueBrickSlab = registerWithItem("residue_brick_slab",
            () -> new BlockHarleskinnSlab(false, "residue_brick_slab", "pickaxe", 1, SoundType.STONE, 2.0F, 6.0F, true), true);
    public static final RegistryObject<Block> InfestedSandstoneSlab = registerWithItem("infested_sandstone_slab",
            () -> new BlockHarleskinnSlab(false, "infested_sandstone_slab", "pickaxe", 1, SoundType.STONE, 0.8F, 4.0F, true), true);
    public static final RegistryObject<Block> GothPlankSlab = registerWithItem("goth_plank_slab",
            () -> new BlockHarleskinnSlab(false, "goth_plank_slab", "axe", 1, SoundType.STONE, 2.0F, 3.0F, true), true);
    public static final RegistryObject<Block> BruisewoodPlankSlab = registerWithItem("bruisewood_plank_slab",
            () -> new BlockHarleskinnSlab(false, "bruisewood_plank_slab", "axe", 1, SoundType.STONE, 2.0F, 3.0F, true), true);
    public static final RegistryObject<Block> ConsumedPlankSlab = registerWithItem("consumed_plank_slab",
            () -> new BlockHarleskinnSlab(false, "consumed_plank_slab", "axe", 1, SoundType.STONE, 2.0F, 3.0F, true), true);
    public static final RegistryObject<Block> InfestedPlankSlab = registerWithItem("infested_plank_slab",
            () -> new BlockHarleskinnSlab(false, "infested_plank_slab", "axe", 1, SoundType.STONE, 2.0F, 3.0F, true), true);
    public static final RegistryObject<Block> PolandSkinSlab = registerWithItem("poland_skin_slab",
            () -> new BlockHarleskinnSlab(false, "poland_skin_slab", "axe", 1, SRPSoundTypes.FLESH, 1.0F, 2.0F, true), true);
    public static final RegistryObject<Block> LocsBlockSlab = registerWithItem("locs_block_slab",
            () -> new BlockHarleskinnSlab(false, "locs_block_slab", "axe", 1, SoundType.STONE, 1.5F, 3.0F, true), true);
    public static final RegistryObject<Block> CookedFleshSlab = registerWithItem("cooked_flesh_slab",
            () -> new BlockHarleskinnSlab(false, "cooked_flesh_slab", "axe", 1, SRPSoundTypes.FLESH, 1.5F, 3.0F, true), true);
    public static final RegistryObject<Block> FleshSlab = registerWithItem("flesh_slab",
            () -> new BlockHarleskinnSlab(false, "flesh_slab", "axe", 1, SRPSoundTypes.FLESH, 1.5F, 3.0F, true), true);
    public static final RegistryObject<Block> HarleskinnStairs = registerWithItem("harleskinn_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "harleskinn_stairs"), true);
    public static final RegistryObject<Block> BruisewoodPlankStairs = registerWithItem("bruisewood_plank_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "bruisewood_plank_stairs"), true);
    public static final RegistryObject<Block> InfestedSandstoneStairs = registerWithItem("infested_sandstone_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "infested_sandstone_stairs"), true);
    public static final RegistryObject<Block> GothPlanksStairs = registerWithItem("goth_planks_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "goth_planks_stairs"), true);
    public static final RegistryObject<Block> DeadheadPlankStairs = registerWithItem("deadhead_plank_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "deadhead_plank_stairs"), true);
    public static final RegistryObject<Block> ResidueStairs = registerWithItem("residue_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "residue_stairs"), true);
    public static final RegistryObject<Block> InfestedPlanksStairs = registerWithItem("infested_planks_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "infested_planks_stairs"), true);
    public static final RegistryObject<Block> ConsumedPlanksStairs = registerWithItem("consumed_planks_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "consumed_planks_stairs"), true);
    public static final RegistryObject<Block> InfestedStoneBricksStairs = registerWithItem("infested_stone_bricks_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "infested_stone_bricks_stairs"), true);
    public static final RegistryObject<Block> InfestedPolishedStoneBricksStairs = registerWithItem("infested_polished_stone_bricks_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "infested_polished_stone_bricks_stairs"), true);
    public static final RegistryObject<Block> WheatheredBricksStairs = registerWithItem("wheathered_bricks_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "wheathered_bricks_stairs"), true);
    public static final RegistryObject<Block> WheatheredCobblestoneStairs = registerWithItem("wheathered_cobblestone_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "wheathered_cobblestone_stairs"), true);
    public static final RegistryObject<Block> FrostWeatheredStoneStairs = registerWithItem("frost_weathered_stone_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "frost_weathered_stone_stairs"), true);
    public static final RegistryObject<Block> FleshStairs = registerWithItem("flesh_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "flesh_stairs"), true);
    public static final RegistryObject<Block> CookedFleshStairs = registerWithItem("cooked_flesh_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "cooked_flesh_stairs"), true);
    public static final RegistryObject<Block> InfestedStoneStairs = registerWithItem("infested_stone_stairs",
            () -> new BlockHarleskinnStairs(SRPBlocks.HarleskinnBlock.get().defaultBlockState(), "infested_stone_stairs"), true);
    public static final RegistryObject<Block> GothDoor = registerWithItem("goth_door",
            () -> new SRPDoor(Material.WOOD, "goth_door"), true);
    public static final RegistryObject<Block> BrusewoodDoor = registerWithItem("brusewood_door",
            () -> new SRPDoor(Material.WOOD, "brusewood_door"), true);
    public static final RegistryObject<Block> ConsumedDoor = registerWithItem("consumed_door",
            () -> new SRPDoor(Material.WOOD, "consumed_door"), true);
    public static final RegistryObject<Block> Thornshade = registerWithItem("thornshade",
            () -> new BlockThornshade(), true);
    public static final RegistryObject<Block> diseasedSponge = registerWithItem("diseased_sponge",
            () -> new BlockDiseasedSponge(), true);
    public static final RegistryObject<Block> BrusewoodTrapdoor = registerWithItem("brusewood_trapdoor",
            () -> new SRPTrapDoor("brusewood_trapdoor"), true);
    public static final RegistryObject<Block> ConsumedTrapdoor = registerWithItem("consumed_trapdoor",
            () -> new SRPTrapDoor(Material.METAL, "consumed_trapdoor"), true);
    public static final RegistryObject<Block> ResidueBrickWall = registerWithItem("residue_wall",
            () -> new BlockWallBase("residue_wall", true, SRPBlocks.ParasitePlank.get()), true);
    public static final RegistryObject<Block> InfestedPlankWall = registerWithItem("infested_plank_wall",
            () -> new BlockWallBase("infested_plank_wall", true, SRPBlocks.ParasitePlank.get()), true);
    public static final RegistryObject<Block> BruisewoodPlankWall = registerWithItem("bruisewood_plank_wall",
            () -> new BlockWallBase("bruisewood_plank_wall", true, SRPBlocks.ParasitePlank.get()), true);
    public static final RegistryObject<Block> PolishedInfestedStoneWall = registerWithItem("polished_infested_stone_wall",
            () -> new BlockWallBase("polished_infested_stone_wall", true, SRPBlocks.ParasiteRubble.get()), true);
    public static final RegistryObject<Block> InfestedStoneBrickWall = registerWithItem("infested_stone_brick_wall",
            () -> new BlockWallBase("infested_stone_brick_wall", true, SRPBlocks.ParasiteRubble.get()), true);
    public static final RegistryObject<Block> GothPlankWall = registerWithItem("goth_plank_wall",
            () -> new BlockWallBase("goth_plank_wall", true, SRPBlocks.ParasitePlank.get()), true);
    public static final RegistryObject<Block> InfestedSandstoneWall = registerWithItem("infested_sandstone_wall",
            () -> new BlockWallBase("infested_sandstone_wall", true, SRPBlocks.ParasiteRubble.get()), true);
    public static final RegistryObject<Block> ConsumedPlankWall = registerWithItem("consumed_plank_wall",
            () -> new BlockWallBase("consumed_plank_wall", true, SRPBlocks.ParasitePlank.get()), true);
    public static final RegistryObject<Block> ParasitePlankDeadheadWall = registerWithItem("parasiteplank_deadhead_wall",
            () -> new BlockWallBase("parasiteplank_deadhead_wall", true, SRPBlocks.ParasitePlank.get()), true);
    public static final RegistryObject<Block> ParasiteRubbleWeathbWall = registerWithItem("parasiterubble_weathb_wall",
            () -> new BlockWallBase("parasiterubble_weathb_wall", true, SRPBlocks.ParasiteRubble.get()), true);
    public static final RegistryObject<Block> ParasiteRubbleDenseColonyWall = registerWithItem("parasiterubbledense_colony_wall",
            () -> new BlockWallBase("parasiterubbledense_colony_wall", true, SRPBlocks.ParasiteRubbleDense.get()), true);
    public static final RegistryObject<Block> ParasiteRubbleWeathfsWall = registerWithItem("parasiterubble_weathfs_wall",
            () -> new BlockWallBase("parasiterubble_weathfs_wall", true, SRPBlocks.ParasiteRubble.get()), true);
    public static final RegistryObject<Block> ParasiteRubbleDenseBiomeWall = registerWithItem("parasiterubbledense_biome_wall",
            () -> new BlockWallBase("parasiterubbledense_biome_wall", true, SRPBlocks.ParasiteRubbleDense.get()), true);
    public static final RegistryObject<Block> ParasiteRubbleWeathbcWall = registerWithItem("parasiterubble_weathbc_wall",
            () -> new BlockWallBase("parasiterubble_weathbc_wall", true, SRPBlocks.ParasiteRubble.get()), true);
    public static final RegistryObject<Block> ParasiteRubbleBricksWall = registerWithItem("parasiterubble_bricks_wall",
            () -> new BlockWallBase("parasiterubble_bricks_wall", true, SRPBlocks.ParasiteRubble.get()), true);
    public static final RegistryObject<Block> ParasiteCanisterBagWall = registerWithItem("parasitecanister_bag_wall",
            () -> new BlockWallBase("parasitecanister_bag_wall", true, SRPBlocks.ParasiteCanister.get()), true);
    public static final RegistryObject<Block> InfestedRubbleWall = registerWithItem("infestedrubble_wall",
            () -> new BlockWallBase("infestedrubble_wall", true, SRPBlocks.ParasiteRubble.get()), true);
    public static final RegistryObject<Block> InfestedStainWall = registerWithItem("infestedstain_wall",
            () -> new BlockWallBase("infestedstain_wall", true, SRPBlocks.ParasiteStain.get()), true);
    public static final RegistryObject<Block> ParasiteStainFleshWall = registerWithItem("parasitestain_flesh_wall",
            () -> new BlockWallBase("parasitestain_flesh_wall", true, SRPBlocks.ParasiteStain.get()), true);
    public static final RegistryObject<Block> ParasiteRubbleMetalWall = registerWithItem("parasiterubble_metal_wall",
            () -> new BlockWallBase("parasiterubble_metal_wall", true, SRPBlocks.ParasiteRubble.get()), true);
    public static final RegistryObject<Block> ParasiteRubbleFleshStair = registerWithItem("parasiterubble_flesh",
            () -> new BlockStairBase("parasiterubble_flesh", true, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.FLESH)), true);
    public static final RegistryObject<Block> ParasiteRubbleStoneStair = registerWithItem("parasiterubble_stone",
            () -> new BlockStairBase("parasiterubble_stone", true, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.STONE)), true);
    public static final RegistryObject<Block> ParasiteRubbleStoneDebrisStair = registerWithItem("parasiterubble_stonedebris",
            () -> new BlockStairBase("parasiterubble_stonedebris", true, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.STONEDEBRIS)), true);
    public static final RegistryObject<Block> ParasiteRubbleWoodStair = registerWithItem("parasiterubble_wood",
            () -> new BlockStairBase("parasiterubble_wood", true, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.WOOD)), true);
    public static final RegistryObject<Block> ParasiteRubbleBrickStair = registerWithItem("parasiterubble_bricks",
            () -> new BlockStairBase("parasiterubble_bricks", true, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BRICKS)), true);
    public static final RegistryObject<Block> ParasiteRubbleMetalStair = registerWithItem("parasiterubble_metal",
            () -> new BlockStairBase("parasiterubble_metal", true, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.METAL)), true);
    public static final RegistryObject<Block> ParasiteRubbleObsidianStair = registerWithItem("parasiterubble_obsidian",
            () -> new BlockStairBase("parasiterubble_obsidian", true, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.OBSIDIAN)), true);
    public static final RegistryObject<Block> ParasiteRubbleFungusStair = registerWithItem("parasiterubble_fungus",
            () -> new BlockStairBase("parasiterubble_fungus", true, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.FUNGUS)), true);
    public static final RegistryObject<Block> ParasiteStainDirtStair = registerWithItem("parasitestain_dirt",
            () -> new BlockStairBase("parasitestain_dirt", true, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.DIRT)), true);
    public static final RegistryObject<Block> ParasiteStainMudStair = registerWithItem("parasitestain_mud",
            () -> new BlockStairBase("parasitestain_mud", true, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.MUD)), true);
    public static final RegistryObject<Block> ParasiteStainFeelerStair = registerWithItem("parasitestain_feeler",
            () -> new BlockStairBase("parasitestain_feeler", true, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER)), true);
    public static final RegistryObject<Block> ParasiteRubbleDenseWallStair = registerWithItem("parasiterubbledense_wall",
            () -> new BlockStairBase("parasiterubbledense_wall", true, SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL)), true);
    public static final RegistryObject<Block> ParasiteRubbleDenseNodeStair = registerWithItem("parasiterubbledense_biome",
            () -> new BlockStairBase("parasiterubbledense_biome", true, SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.BIOME)), true);
    public static final RegistryObject<Block> ParasiteRubbleDenseColonyStair = registerWithItem("parasiterubbledense_colony",
            () -> new BlockStairBase("parasiterubbledense_colony", true, SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.COLONY)), true);
    public static final RegistryObject<Block> ParasiteTrunkBallStair = registerWithItem("parasitetrunk_ball",
            () -> new BlockStairBase("parasitetrunk_ball", true, SRPBlocks.ParasiteTrunk.get().defaultBlockState().setValue(BlockParasiteTrunk.VARIANT, BlockParasiteTrunk.EnumType.BALL)), true);
    public static final RegistryObject<Block> ParasiteTrunkTreeStair = registerWithItem("parasitetrunk_tree",
            () -> new BlockStairBase("parasitetrunk_tree", true, SRPBlocks.ParasiteTrunk.get().defaultBlockState().setValue(BlockParasiteTrunk.VARIANT, BlockParasiteTrunk.EnumType.TREE)), true);
    public static final RegistryObject<Block> ParasiteTrunkPlantStair = registerWithItem("parasitetrunk_plant",
            () -> new BlockStairBase("parasitetrunk_plant", true, SRPBlocks.ParasiteTrunk.get().defaultBlockState().setValue(BlockParasiteTrunk.VARIANT, BlockParasiteTrunk.EnumType.PLANT)), true);
    public static final RegistryObject<Block> DeadBlood = registerWithItem("deadblood",
            () -> new BlockFluid("deadblood", SRPFluids.DEADBLOOD_FLUID, SRPBlocks.PARASITEBLOOD.get(), true), true);
    public static final RegistryObject<Block> InfestedSand = registerWithItem("infestedsand",
            () -> new BlockFallingInfestedStain(Material.DIRT, "infestedsand", 1.0F, true, true), true);
    public static final RegistryObject<Block> goreSim = registerWithItem("goresim",
            () -> new BlockGore("goresim"), true);
    public static final RegistryObject<Block> gorePri = registerWithItem("gorepri",
            () -> new BlockGore("gorepri"), true);
    public static final RegistryObject<Block> goreAda = registerWithItem("goreada",
            () -> new BlockGore("goreada"), true);
    public static final RegistryObject<Block> gorePur = registerWithItem("gorepur",
            () -> new BlockGore("gorepur"), true);
    public static final RegistryObject<Block> goreFer = registerWithItem("gorefer",
            () -> new BlockGore("gorefer"), true);
    public static final RegistryObject<Block> goreMar = registerWithItem("goremar",
            () -> new BlockGore("goremar"), true);

    public static final RegistryObject<TileEntityType<TileEntityParasiteLoot>> PARASITE_LOOT_TILE =
            TILE_ENTITIES.register("parasite_loot", () -> TileEntityType.Builder.of(TileEntityParasiteLoot::new, ParasiteLoot.get()).build(null));
    public static final RegistryObject<TileEntityType<TileEntityNodeRelay>> NODE_RELAY_TILE =
            TILE_ENTITIES.register("node_relay", () -> TileEntityType.Builder.of(TileEntityNodeRelay::new, NODE_RELAY.get()).build(null));
    public static final RegistryObject<TileEntityType<TileEntityTrophy>> TROPHY_TILE =
            TILE_ENTITIES.register("trophy_te", () -> TileEntityType.Builder.of(TileEntityTrophy::new, TrophyVoidOrb.get(), TrophyBoomOrb.get()).build(null));
    public static final RegistryObject<TileEntityType<TileEntityDermoidCyst>> DERMOID_CYST_TILE =
            TILE_ENTITIES.register("dermoid_cyst", () -> TileEntityType.Builder.of(TileEntityDermoidCyst::new, DermoidCyst.get()).build(null));
    public static final RegistryObject<TileEntityType<TileEntityInfestedFurnace>> INFESTED_FURNACE_TILE =
            TILE_ENTITIES.register("infested_furnace", () -> TileEntityType.Builder.of(TileEntityInfestedFurnace::new, INFESTED_FURNACE.get()).build(null));
    public static final RegistryObject<TileEntityType<TileEntityRelayController>> RELAY_CONTROLLER_TILE =
            TILE_ENTITIES.register("relaycontroller", () -> TileEntityType.Builder.of(TileEntityRelayController::new, RELAY_CONTROLLER.get()).build(null));
    public static final RegistryObject<TileEntityType<TileEntityInfestationPurifier>> INFESTATION_PURIFIER_TILE =
            TILE_ENTITIES.register("infestation_purifier_te", () -> TileEntityType.Builder.of(TileEntityInfestationPurifier::new, InfestPurify.get()).build(null));
    public static final RegistryObject<TileEntityType<TileEntityParasiteBarrier>> PARASITE_BARRIER_TILE =
            TILE_ENTITIES.register("parasite_barrier_te", () -> TileEntityType.Builder.of(TileEntityParasiteBarrier::new, PARASITE_BARRIER.get()).build(null));
    public static final RegistryObject<TileEntityType<TileEntityFogNullifier>> FOG_NULLIFIER_TILE =
            TILE_ENTITIES.register("fog_nullifier_te", () -> TileEntityType.Builder.of(TileEntityFogNullifier::new, FogNullifier.get()).build(null));
    public static final RegistryObject<TileEntityType<TileEntityInfuserFurnace>> INFUSER_FURNACE_TILE =
            TILE_ENTITIES.register("infuser_furnace", () -> TileEntityType.Builder.of(TileEntityInfuserFurnace::new, InfuserFurnace.get()).build(null));
}