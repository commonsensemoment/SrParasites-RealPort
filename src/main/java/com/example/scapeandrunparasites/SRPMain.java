package com.example.scapeandrunparasites;

import com.example.scapeandrunparasites.client.renderer.entity.RenderDamage;
import com.example.scapeandrunparasites.client.renderer.entity.RenderProjectileHomming;
import com.example.scapeandrunparasites.client.renderer.entity.RenderScent;
import com.example.scapeandrunparasites.client.renderer.entity.RenderSource;
import com.example.scapeandrunparasites.client.renderer.entity.RenderTCloud;
import com.example.scapeandrunparasites.client.renderer.entity.adapted.*;
import com.example.scapeandrunparasites.client.renderer.entity.ancient.*;
import com.example.scapeandrunparasites.client.renderer.entity.awakened.*;
import com.example.scapeandrunparasites.client.renderer.entity.crude.*;
import com.example.scapeandrunparasites.client.renderer.entity.derived.*;
import com.example.scapeandrunparasites.client.renderer.entity.deterrent.*;
import com.example.scapeandrunparasites.client.renderer.entity.deterrent.nexus.*;
import com.example.scapeandrunparasites.client.renderer.entity.feral.*;
import com.example.scapeandrunparasites.client.renderer.entity.hijacked.*;
import com.example.scapeandrunparasites.client.renderer.entity.inborn.*;
import com.example.scapeandrunparasites.client.renderer.entity.infected.*;
import com.example.scapeandrunparasites.client.renderer.entity.infected.head.*;
import com.example.scapeandrunparasites.client.renderer.entity.misc.*;
import com.example.scapeandrunparasites.client.renderer.entity.primitive.*;
import com.example.scapeandrunparasites.client.renderer.entity.pure.*;
import com.example.scapeandrunparasites.client.renderer.entity.pure.preeminent.*;
import com.example.scapeandrunparasites.compatibility.ModCompatibility;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPFluids;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.init.SRPSpawning;
import com.example.scapeandrunparasites.network.*;
import com.example.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.example.scapeandrunparasites.util.handlers.SRPEventHandlerTerrainGen;
import com.example.scapeandrunparasites.world.biome.BiomeParasiteDecorator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.SpriteRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(SRPMain.MOD_ID)
public class SRPMain {
    public static final String MOD_ID = "srparasites";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel NETWORK = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static final ItemGroup SRP_CREATIVETAB = new ItemGroup(MOD_ID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(SRPItems.itembase.get());
        }
    };

    private void registerCommands(final RegisterCommandsEvent event) {
        SRPCommand.register(event.getDispatcher());
        SRPCommandColony.register(event.getDispatcher());
        SRPCommandEvolution.register(event.getDispatcher());
        SRPCommandNode.register(event.getDispatcher());
        SRPCommandRoot.register(event.getDispatcher());
    }

    public SRPMain() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        SRPSounds.SOUND_EVENTS.register(modEventBus);

        SRPFluids.FLUIDS.register(modEventBus);
        SRPFluids.FLUID_BLOCKS.register(modEventBus);
        SRPFluids.FLUID_ITEMS.register(modEventBus);

        SRPPotions.EFFECTS.register(modEventBus);
        SRPPotions.POTIONS.register(modEventBus);

        SRPItems.ITEMS.register(modEventBus);

        SRPBlocks.BLOCKS.register(modEventBus);
        SRPBlocks.BLOCK_ITEMS.register(modEventBus);
        SRPBlocks.TILE_ENTITIES.register(modEventBus);

        BiomeParasiteDecorator.FEATURES.register(modEventBus);

        SRPBiomes.BIOMES.register(modEventBus);

        SRPEntities.ENTITIES.register(modEventBus);
        modEventBus.addListener(SRPEntities::registerAttributes);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::clientSetup);

        MinecraftForge.EVENT_BUS.addListener(this::serverStarting);
        MinecraftForge.EVENT_BUS.addListener(this::registerCommands);

        MinecraftForge.EVENT_BUS.register(new SRPEventHandlerBus());
        MinecraftForge.EVENT_BUS.register(new SRPEventHandlerTerrainGen());
        MinecraftForge.EVENT_BUS.addListener(BiomeParasiteDecorator::onBiomeLoading);
        MinecraftForge.EVENT_BUS.addListener(SRPSpawning::onBiomeLoading);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Scape and Run: Parasites common setup initialized.");
        ModCompatibility.preInit();
        event.enqueueWork(() -> {
            SRPBlocks.init();
            SRPBiomes.init();
            SRPSpawning.init();
            ModCompatibility.postInit();
        });

        int packetId = 0;
        NETWORK.registerMessage(packetId++, SRPPacketBiomeChange.class, SRPPacketBiomeChange::encode, SRPPacketBiomeChange::decode, SRPPacketBiomeChange::handle);
        NETWORK.registerMessage(packetId++, SRPPacketCompass.class, SRPPacketCompass::encode, SRPPacketCompass::decode, SRPPacketCompass::handle);
        NETWORK.registerMessage(packetId++, SRPPacketEntityBodyDead.class, SRPPacketEntityBodyDead::encode, SRPPacketEntityBodyDead::decode, SRPPacketEntityBodyDead::handle);
        NETWORK.registerMessage(packetId++, SRPPacketEntityBodyHit.class, SRPPacketEntityBodyHit::encode, SRPPacketEntityBodyHit::decode, SRPPacketEntityBodyHit::handle);
        NETWORK.registerMessage(packetId++, SRPPacketFog.class, SRPPacketFog::encode, SRPPacketFog::decode, SRPPacketFog::handle);
        NETWORK.registerMessage(packetId++, SRPPacketMeleeRange.class, SRPPacketMeleeRange::encode, SRPPacketMeleeRange::decode, SRPPacketMeleeRange::handle);
        NETWORK.registerMessage(packetId++, SRPPacketMovingSound.class, SRPPacketMovingSound::encode, SRPPacketMovingSound::decode, SRPPacketMovingSound::handle);
        NETWORK.registerMessage(packetId++, SRPPacketParticle.class, SRPPacketParticle::encode, SRPPacketParticle::decode, SRPPacketParticle::handle);
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SRPItems.registerClientProperties();
            SRPBlocks.registerRenderLayers();
        });

        // --- Inborn ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.BUGLIN.get(), RenderLodo::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.RUPTER.get(), RenderMudo::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ATA.get(), RenderAta::new);
        registerEmptyRenderer(SRPEntities.BUTHOL.get()); // PLACEHOLDER, PROB WRONG
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.GOTHOL.get(), RenderGothol::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.KOL.get(), RenderKol::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.MOR.get(), RenderMor::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.NUUH.get(), RenderNuuh::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.RATHOL.get(), RenderRathol::new);

        // --- Infected ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DORPA.get(), RenderDorpa::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_BEAR.get(), RenderInfBear::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_COW.get(), RenderInfCow::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_DRAGONE.get(), RenderInfDragonE::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_ENDERMAN.get(), RenderInfEnderman::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_HORSE.get(), RenderInfHorse::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_HUMAN.get(), RenderInfHuman::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_PIG.get(), RenderInfPig::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_PLAYER.get(), RenderInfPlayer::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_SHEEP.get(), RenderInfSheep::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_SQUID.get(), RenderInfSquid::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_VILLAGER.get(), RenderInfVillager::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_WOLF.get(), RenderInfWolf::new);
// --- Infected Heads ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_COW_HEAD.get(), RenderInfCowHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_DRAGONE_HEAD.get(), RenderInfDragonEHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_ENDERMAN_HEAD.get(), RenderInfEndermanHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_HORSE_HEAD.get(), RenderInfHorseHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_HUMAN_HEAD.get(), RenderInfHumanHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_PIG_HEAD.get(), RenderInfPigHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_PLAYER_HEAD.get(), RenderInfPlayerHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_SHEEP_HEAD.get(), RenderInfSheepHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_VILLAGER_HEAD.get(), RenderInfVillagerHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_WOLF_HEAD.get(), RenderInfWolfHead::new);
// --- Hijacked ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HI_GOLEM.get(), RenderHiGolem::new);
// TODO: Add RenderHiBlaze and RenderHiSkeleton once ported
        registerEmptyRenderer(SRPEntities.HI_BLAZE.get());
        registerEmptyRenderer(SRPEntities.HI_SKELETON.get());
// --- Feral ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_BEAR.get(), RenderFerBear::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_COW.get(), RenderFerCow::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_ENDERMAN.get(), RenderFerEnderman::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_HORSE.get(), RenderFerHorse::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_HUMAN.get(), RenderFerHuman::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_PIG.get(), RenderFerPig::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_SHEEP.get(), RenderFerSheep::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_VILLAGER.get(), RenderFerVillager::new);
// TODO: Add RenderFerWolf once ported
        registerEmptyRenderer(SRPEntities.FER_WOLF.get());
// --- Crude & Derived ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.CRUXA.get(), RenderCrux::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HEED.get(), RenderHeed::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HOST.get(), RenderHost::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HOST_II.get(), RenderHostII::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INHOO_M.get(), RenderInhooM::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INHOO_S.get(), RenderInhooS::new);
        registerEmptyRenderer(SRPEntities.LESH.get()); // PLACEHOLDER
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.MES.get(), RenderMes::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HEBLU.get(), RenderHeblu::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.KIRIN.get(), RenderKirin::new);
// --- Primitive ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.BANO.get(), RenderBano::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.CANRA.get(), RenderCanra::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.EMANA.get(), RenderEmana::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HULL.get(), RenderHull::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.IKI.get(), RenderIki::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LUM.get(), RenderLum::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.NOGLA.get(), RenderNogla::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.RANRAC.get(), RenderRanrac::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.SHYCO.get(), RenderShyco::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.WYMO.get(), RenderWymo::new);
// --- Adapted & Focused ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.BANO_ADAPTED.get(), RenderBanoAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.CANRA_ADAPTED.get(), RenderCanraAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.EMANA_ADAPTED.get(), RenderEmanaAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HULL_ADAPTED.get(), RenderHullAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.NOGLA_ADAPTED.get(), RenderNoglaAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.RANRAC_ADAPTED.get(), RenderRanracAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.SHYCO_ADAPTED.get(), RenderShycoAdapted::new);
// TODO: Add RenderShycoFocused once ported
        registerEmptyRenderer(SRPEntities.SHYCO_FOCUSED.get());
// --- Pure & Preeminent ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ALAFHA.get(), RenderAlafha::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ANGED.get(), RenderAnged::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ESOR.get(), RenderEsor::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FLOG.get(), RenderFlog::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.GANRO.get(), RenderGanro::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.OMBOO.get(), RenderOmboo::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ORCH.get(), RenderOrch::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ELVIA.get(), RenderElvia::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FLAM.get(), RenderFlam::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.JINJO.get(), RenderJinjo::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LENCIA.get(), RenderLencia::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.PHEON.get(), RenderPheon::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.VESTA.get(), RenderVesta::new);
// TODO: Add RenderSoo and RenderTenn once ported
        registerEmptyRenderer(SRPEntities.SOO.get());
        registerEmptyRenderer(SRPEntities.TENN.get());
// --- Ancient & Awakened ---
        registerEmptyRenderer(SRPEntities.DHARMA.get()); // PLACEHOLDER
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ORONCO.get(), RenderOronco::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ORONCO_AW.get(), RenderOroncoAW::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ORONCO_TEN.get(), RenderOroncoTen::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.TERLA.get(), RenderTerla::new);
// --- Deterrents & Nexus ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DOD.get(), RenderDod::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DODT.get(), RenderDodT::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DODSII.get(), RenderDodSII::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DODSIII.get(), RenderDodSIII::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DODSIV.get(), RenderDodSIV::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LEEM.get(), RenderLeem::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LEEMB.get(), RenderLeemB::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LEEMSII.get(), RenderLeemSII::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LEEMSIII.get(), RenderLeemSIII::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LEEMSIV.get(), RenderLeemSIV::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.NAK.get(), RenderNak::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ROF.get(), RenderRof::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.TONRO.get(), RenderTonro::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.UNVO.get(), RenderUnvo::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.VENKROL.get(), RenderVenkrol::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.VENKROLSII.get(), RenderVenkrolSII::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.VENKROLSIII.get(), RenderVenkrolSIII::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.VENKROLSIV.get(), RenderVenkrolSIV::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.VENKROLSV.get(), RenderVenkrolSV::new);
// --- Special / Biome / Utility / Non-Living ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.BIOMASS.get(), RenderBiomass::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.TENDRIL.get(), RenderTendril::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.WAVE.get(), RenderWave::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.WAVE_SHOCK.get(), RenderWaveShock::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ENTITY_DAMAGE.get(), RenderDamage::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ENTITY_SCENT.get(), RenderScent::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.SOURCE.get(), RenderSource::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.TOXIC_CLOUD.get(), RenderTCloud::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ENTITY_BODY.get(), RenderEntityBody::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ENTITY_BODY_MODEL.get(), RenderEntityBodyModel::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ENTITY_REMAIN.get(), RenderRemain::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ORB.get(), RenderScaryOrb::new);
// --- Projectiles (Model-based in misc/entity & Sprite-based using 1.16.5 SpriteRenderer) ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HOMMING.get(), RenderProjectileHomming::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.GORE.get(), RenderGore::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.BOMB.get(), RenderBomb::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.NADE.get(), RenderNade::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DROP_POD.get(), RenderAncientPod::new);
        registerEmptyRenderer(SRPEntities.ALAFHA_BALL.get());
        registerEmptyRenderer(SRPEntities.ANCIENT_BALL.get());
        registerEmptyRenderer(SRPEntities.ANGED_BALL.get());
        registerEmptyRenderer(SRPEntities.BIOMASS_PROJ.get());
        registerEmptyRenderer(SRPEntities.DRAGON_E_BALL.get());
        registerEmptyRenderer(SRPEntities.ELVIA_BALL.get());
        registerEmptyRenderer(SRPEntities.LENCIA_BALL.get());
        registerEmptyRenderer(SRPEntities.NADE_BALL.get());
        registerEmptyRenderer(SRPEntities.PULLING_BALL.get());
        registerEmptyRenderer(SRPEntities.SPINE_BALL.get());
        registerEmptyRenderer(SRPEntities.WEB_BALL.get());
        registerEmptyRenderer(SRPEntities.ANTI_INFESTED.get());
    }

    private static <T extends Entity> void registerEmptyRenderer(EntityType<T> type) {
        RenderingRegistry.registerEntityRenderingHandler(type, manager -> new EntityRenderer<T>(manager) {
            @Override
            public ResourceLocation getTextureLocation(T entity) {
                return null;
            }
        });
    }

    private void serverStarting(final FMLServerStartingEvent event) {
        // Server startup setup (commands, evolution phase world data)
    }
}