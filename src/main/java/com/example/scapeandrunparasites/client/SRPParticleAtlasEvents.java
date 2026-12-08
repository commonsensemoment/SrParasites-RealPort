package com.example.scapeandrunparasites.client;

import com.example.scapeandrunparasites.SRPMain;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SRPMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class SRPParticleAtlasEvents {

    @SubscribeEvent
    public static void onTextureStitch(TextureStitchEvent.Pre event) {
        if (event.getMap().location().equals(AtlasTexture.LOCATION_PARTICLES)) {
            event.addSprite(new ResourceLocation(SRPMain.MOD_ID, "particle/biomass"));
            event.addSprite(new ResourceLocation(SRPMain.MOD_ID, "particle/fog"));
            event.addSprite(new ResourceLocation(SRPMain.MOD_ID, "particle/rhappy"));
            event.addSprite(new ResourceLocation(SRPMain.MOD_ID, "particle/splasha"));
            event.addSprite(new ResourceLocation(SRPMain.MOD_ID, "particle/splashd"));
            event.addSprite(new ResourceLocation(SRPMain.MOD_ID, "particle/splashi"));
            event.addSprite(new ResourceLocation(SRPMain.MOD_ID, "particle/splashp"));
            event.addSprite(new ResourceLocation(SRPMain.MOD_ID, "particle/splashv"));
            event.addSprite(new ResourceLocation(SRPMain.MOD_ID, "particle/spore"));
        }
    }
}
