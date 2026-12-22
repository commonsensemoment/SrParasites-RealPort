package com.example.scapeandrunparasites;

import com.example.scapeandrunparasites.client.AssimilatedPumpkinOverlayHandler;
import com.example.scapeandrunparasites.client.DeadBloodOverlayHandler;
import com.example.scapeandrunparasites.client.DeadBloodSwimHandler;
import com.example.scapeandrunparasites.bestiary.PotionDiscoveryHandler;
import com.example.scapeandrunparasites.feature.EscapeRespawnHandler;
import com.example.scapeandrunparasites.feature.EscapeOnDeathHandler;
import com.example.scapeandrunparasites.world.celestial.CelestialEffectHooks;
import com.example.scapeandrunparasites.network.CelestialPhaseSyncHandler;
import com.example.scapeandrunparasites.util.handlers.ShrimpDropHandler;
import com.example.scapeandrunparasites.bestiary.blocks.BlockDiscoveryHandler;
import com.example.scapeandrunparasites.bestiary.event.BestiaryEvents;
import com.example.scapeandrunparasites.util.handlers.InfestedBonemealHandler;
import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapEvents;
import com.example.scapeandrunparasites.events.DeadBloodBottleHandler;
import com.example.scapeandrunparasites.bestiary.BestiaryCombatStatsHandler;
import com.example.scapeandrunparasites.world.star.SRPStarWorldEvents;
import com.example.scapeandrunparasites.world.star.SRPFracturedTerrainHandler;
import com.example.scapeandrunparasites.util.handlers.FogBottleCollectHandler;
import com.example.scapeandrunparasites.network.CelestialNightJoinSync;
import com.example.scapeandrunparasites.advancements.DispatcherStage4DetectedAdvancement;
import com.example.scapeandrunparasites.advancements.HuntSeasonAdvancement;
import com.example.scapeandrunparasites.advancements.EnemyOfMyEnemyAdvancement;
import com.example.scapeandrunparasites.advancements.RupterKillMilestoneAdvancement;
import com.example.scapeandrunparasites.advancements.BeckonStage4DetectedAdvancement;
import com.example.scapeandrunparasites.events.FishingHooksSRP;
import com.example.scapeandrunparasites.client.celestial.CelestialObjectRegistry;
import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.net.BestiaryNetwork;
import com.example.scapeandrunparasites.network.ExtremeSnowNetwork;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.compatibility.ModCompatibility;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPFluids;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.item.SRPSpawning;
import com.example.scapeandrunparasites.network.*;
import com.example.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.example.scapeandrunparasites.util.handlers.SRPEventHandlerTerrainGen;
import com.example.scapeandrunparasites.world.biome.BiomeParasiteDecorator;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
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
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new CelestialNightJoinSync());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new FogBottleCollectHandler());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new SRPFracturedTerrainHandler());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new SRPStarWorldEvents());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new BestiaryCombatStatsHandler());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new DeadBloodBottleHandler());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new BestiaryCapEvents());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new InfestedBonemealHandler());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new BestiaryEvents());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new BlockDiscoveryHandler());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new ShrimpDropHandler());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new CelestialPhaseSyncHandler());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new CelestialEffectHooks());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new EscapeOnDeathHandler());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new EscapeRespawnHandler());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new PotionDiscoveryHandler());
        net.minecraftforge.fml.DistExecutor.safeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new DeadBloodSwimHandler()));
        net.minecraftforge.fml.DistExecutor.safeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new DeadBloodOverlayHandler()));
        net.minecraftforge.fml.DistExecutor.safeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new AssimilatedPumpkinOverlayHandler()));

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
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            modEventBus.addListener(SRPClientInit::clientSetup);
            modEventBus.addListener(SRPEventHandlerBus::stitchEventPre);
        });
        // DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modEventBus.addListener(SRPClientInit::clientSetup));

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
            SRPNetwork.register();
            ExtremeSnowNetwork.init();
            BestiaryNetwork.register();
            BestiaryCapability.register();
            CelestialObjectRegistry.init();
            FishingHooksSRP.register();
            BeckonStage4DetectedAdvancement.register();
            RupterKillMilestoneAdvancement.register();
            EnemyOfMyEnemyAdvancement.register();
            HuntSeasonAdvancement.register();
            DispatcherStage4DetectedAdvancement.register();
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

    private void serverStarting(final FMLServerStartingEvent event) {
    }
}
