package com.example.scapeandrunparasites.client.particle;

import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.settings.ParticleStatus;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

@OnlyIn(Dist.CLIENT)
public class ParticleSpawner {
    private static AtlasTexture particleAtlas;
    private static boolean checkedAtlas = false;

    public static TextureAtlasSprite getParticleSprite(ResourceLocation location) {
        Minecraft mc = Minecraft.getInstance();
        if (!checkedAtlas && mc != null && mc.particleEngine != null) {
            checkedAtlas = true;
            try {
                Field f = ObfuscationReflectionHelper.findField(ParticleManager.class, "field_178934_h");
                particleAtlas = (AtlasTexture) f.get(mc.particleEngine);
            } catch (Throwable ignored) {
                for (Field f : ParticleManager.class.getDeclaredFields()) {
                    if (AtlasTexture.class.isAssignableFrom(f.getType())) {
                        try {
                            f.setAccessible(true);
                            particleAtlas = (AtlasTexture) f.get(mc.particleEngine);
                            break;
                        } catch (Throwable ignored2) {
                        }
                    }
                }
            }
        }
        if (particleAtlas != null) {
            return particleAtlas.getSprite(location);
        }
        return mc.getTextureAtlas(AtlasTexture.LOCATION_BLOCKS).apply(location);
    }

    public static Particle spawnParticle(SRPEnumParticle type, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn, int r, int g, int b) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.getCameraEntity() != null && mc.particleEngine != null && mc.level != null) {
            if (mc.options.particles != ParticleStatus.ALL) {
                return null;
            }
            Particle part = null;
            if (type == SRPEnumParticle.FOG) {
                part = new ParticleFog(mc.level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn, r, g, b);
            } else if (type == SRPEnumParticle.SPORE) {
                part = new ParticleSpore(mc.level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn);
            } else if (type == SRPEnumParticle.GCLOUD) {
                part = new ParticleRGBSmoke(mc.level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn, r, g, b);
            } else if (type == SRPEnumParticle.GSPLASH) {
                part = new ParticleMultipleGore(mc.level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn, r);
            } else if (type == SRPEnumParticle.RHAPPY) {
                part = new ParticleRHappy(mc.level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn);
            } else if (type == SRPEnumParticle.BIOMASS) {
                part = new ParticleBiomass(mc.level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn);
            } else if (type == SRPEnumParticle.EEN) {
                part = new ParticleEen(mc.level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn);
            } else if (type == SRPEnumParticle.FLASH) {
               part = new ParticleFlash(mc.level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn, r, g, b);
            } else if (type == SRPEnumParticle.DOT) {
               part = new ParticleDot(mc.level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn, (float)r, (float)g, (float)b);
            } else if (type == SRPEnumParticle.WIND) {
               part = new ParticleWind(mc.level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn);
            } else if (type == SRPEnumParticle.COOLER_FOG) {
               part = new ParticleCoolerFog(mc.level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn);
            } else if (type == SRPEnumParticle.RAGE) {
               part = new ParticleRage(mc.level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn);
            }
            if (type == SRPEnumParticle.BLOOD) {
               part = new ParticleBlood(mc.level, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn, r);
            }

            if (part != null) {

            if (part != null) {
                mc.particleEngine.add(part);
            }
            }
            return part;
        }
        return null;
    }
}
