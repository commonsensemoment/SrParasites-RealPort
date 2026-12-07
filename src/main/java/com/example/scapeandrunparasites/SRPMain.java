package com.example.scapeandrunparasites;

import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.example.scapeandrunparasites.init.SRPFluids;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.init.SRPItems;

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
            // Temporary placeholder icon until SRPItems is registered
            return new ItemStack(SRPItems.itembase.get());
        }
    };

    public SRPMain() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Register DeferredRegisters here as you port them:
        SRPSounds.SOUND_EVENTS.register(modEventBus);

        SRPFluids.FLUIDS.register(modEventBus);
        SRPFluids.FLUID_BLOCKS.register(modEventBus);
        SRPFluids.FLUID_ITEMS.register(modEventBus);

        SRPPotions.EFFECTS.register(modEventBus);
        SRPPotions.POTIONS.register(modEventBus);

        SRPItems.ITEMS.register(modEventBus);
        // SRPBlocks.BLOCKS.register(modEventBus);
        // SRPItems.ITEMS.register(modEventBus);
        // SRPEntities.ENTITY_TYPES.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::clientSetup);

        // Register server & gameplay event listeners on the Forge bus
        MinecraftForge.EVENT_BUS.addListener(this::serverStarting);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Scape and Run: Parasites common setup initialized.");
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        // Client-only setup (entity renderers, block render layers, keybinds)
        event.enqueueWork(SRPItems::registerClientProperties);
    }

    private void serverStarting(final FMLServerStartingEvent event) {
        // Server startup setup (commands, evolution phase world data)
    }
}
