package com.example.scapeandrunparasites;

import com.example.scapeandrunparasites.client.renderer.entity.inborn.RenderLodo;
import com.example.scapeandrunparasites.client.renderer.entity.inborn.RenderMudo;
import com.example.scapeandrunparasites.compatibility.ModCompatibility;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPFluids;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.SRPPacketBiomeChange;
import com.example.scapeandrunparasites.network.SRPPacketCompass;
import com.example.scapeandrunparasites.network.SRPPacketEntityBodyDead;
import com.example.scapeandrunparasites.network.SRPPacketEntityBodyHit;
import com.example.scapeandrunparasites.network.SRPPacketFog;
import com.example.scapeandrunparasites.network.SRPPacketMeleeRange;
import com.example.scapeandrunparasites.network.SRPPacketMovingSound;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.network.SRPCommand;
import com.example.scapeandrunparasites.network.SRPCommandColony;
import com.example.scapeandrunparasites.network.SRPCommandEvolution;
import com.example.scapeandrunparasites.network.SRPCommandNode;
import com.example.scapeandrunparasites.network.SRPCommandRoot;
import net.minecraftforge.event.RegisterCommandsEvent;
import com.example.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import com.example.scapeandrunparasites.util.handlers.SRPEventHandlerTerrainGen;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.world.biome.BiomeParasiteDecorator;
import com.example.scapeandrunparasites.init.SRPSpawning;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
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

    // Automatically maps to "itemGroup.srparasites" in en_us.json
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

        // Register server & gameplay event listeners on the Forge bus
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

        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.BUGLIN.get(), RenderLodo::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.RUPTER.get(), RenderMudo::new);
    }

    private void serverStarting(final FMLServerStartingEvent event) {
        // Server startup setup (commands, evolution phase world data)
    }
}
