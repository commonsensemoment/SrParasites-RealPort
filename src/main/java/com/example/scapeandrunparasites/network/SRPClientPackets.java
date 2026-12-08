package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.item.ItemNodeColonyCompass;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.util.handlers.SRPEventHandlerBus;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.entity.Entity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class SRPClientPackets {
    public static void handleBiomeChange(SRPPacketBiomeChange msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            BlockPos pos = msg.getBlockPos();
            if (msg.isConvertToParasite()) {
                ParasiteEventWorld.positionToParasiteBiome(mc.level, pos);
            } else {
                ParasiteEventWorld.positionToBiome(mc.level, pos);
            }
            mc.levelRenderer.setBlocksDirty(
                    pos.getX() - 8, 0, pos.getZ() - 8,
                    pos.getX() + 8, 255, pos.getZ() + 8
            );
        }
    }

    public static void handleCompass(SRPPacketCompass msg) {
        ItemNodeColonyCompass.orig = new BlockPos(msg.getPosX(), msg.getPosY(), msg.getPosZ());
    }

    public static void handleEntityBodyDead(SRPPacketEntityBodyDead msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            Entity target = mc.level.getEntity(msg.getTargetId());
            if (target instanceof EntityBodyParts) {
                ((EntityBodyParts) target).setBodyPartDead(msg.getPartId());
            }
        }
    }

    public static void handleFog(SRPPacketFog msg) {
        SRPEventHandlerBus.fog = msg.getTargetId();
    }

    public static void handleMovingSound(SRPPacketMovingSound msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        SoundEvent sound = null;
        float volume = msg.getVolume();
        switch (msg.getEvPhase()) {
            case -1:
                sound = SRPSounds.BHEART.get();
                volume = msg.getVolume() * SRPConfigWorld.biomeHeartVol;
                break;
            case 1: sound = SRPSounds.EVPHASE_1.get(); break;
            case 2: sound = SRPSounds.EVPHASE_2.get(); break;
            case 3: sound = SRPSounds.EVPHASE_3.get(); break;
            case 4: sound = SRPSounds.EVPHASE_4.get(); break;
            case 5: sound = SRPSounds.EVPHASE_5.get(); break;
            case 6: sound = SRPSounds.EVPHASE_6.get(); break;
            case 7: sound = SRPSounds.EVPHASE_7.get(); break;
            case 8: sound = SRPSounds.EVPHASE_8.get(); break;
            case 9: sound = SRPSounds.EVPHASE_9.get(); break;
            case 10: sound = SRPSounds.EVPHASE_10.get(); break;
            case 100: sound = SRPSounds.NODE_1.get(); break;
            case 101: sound = SRPSounds.COLONY_1.get(); break;
            default: break;
        }

        if (sound != null) {
            mc.getSoundManager().play(new SimpleSound(
                    sound.getLocation(),
                    SoundCategory.AMBIENT,
                    volume,
                    1.0F,
                    false,
                    0,
                    ISound.AttenuationType.NONE,
                    0.0D, 0.0D, 0.0D,
                    true
            ));
        }
    }

    public static void handleParticle(SRPPacketParticle msg) {
        Random rand = new Random();
        switch (msg.getParticleType()) {
            case 1:
                spawnParticles(1, rand, msg, 0, 0, 0);
                break;
            case 2:
                for (int i = 0; 3 >= i; ++i) {
                    spawnParticles(2, rand, msg, 0, 0, 0);
                }
                break;
            case 3:
                for (int i = 0; 5 >= i; ++i) {
                    spawnParticles(3, rand, msg, 0, 0, 0);
                }
                break;
            case 4:
                for (int i = 0; 23 >= i; ++i) {
                    spawnParticles(2, rand, msg, 125, 227, 118);
                }
                break;
            case 10:
                spawnParticles(1, rand, msg, 0, 0, 0);
                spawnParticles(1, rand, msg, 0, 0, 0);
                spawnParticles(1, rand, msg, 0, 0, 0);
                for (int i = 0; 20 >= i; ++i) {
                    if (i % 5 == 0) {
                        spawnParticlesGore(msg, rand, 1, 0, -1, -1);
                    }
                }
                for (int i = 0; 20 >= i; ++i) {
                    if (i % 5 == 0) {
                        spawnParticles(2, rand, msg, 127, 0, 0);
                    }
                }
                break;
            case 11:
                for (int i = 0; 160 >= i; ++i) {
                    if (i % 5 == 0) {
                        spawnParticlesGore(msg, rand, 1, 0, -1, -1);
                    }
                }
                for (int i = 0; 60 >= i; ++i) {
                    if (i % 5 == 0) {
                        spawnParticles(2, rand, msg, 127, 0, 0);
                    }
                }
                break;
            default:
                break;
        }
    }

    private static void spawnParticles(int particleId, Random rand, SRPPacketParticle msg, int r, int g, int b) {
        double d0 = rand.nextGaussian() * 0.02D;
        double d1 = rand.nextGaussian() * 0.02D;
        double d2 = rand.nextGaussian() * 0.02D;
        double px = msg.getX() + (double) (rand.nextFloat() * msg.getWidth() * 2.0F) - (double) msg.getWidth();
        double py = msg.getY() + 0.5D + (double) (rand.nextFloat() * msg.getHeight());
        double pz = msg.getZ() + (double) (rand.nextFloat() * msg.getWidth() * 2.0F) - (double) msg.getWidth();
        SRPEnumParticle pType = SRPEnumParticle.getParticleFromId(particleId);
        if (pType != null) {
            ParticleSpawner.spawnParticle(pType, px, py, pz, d0, d1, d2, r, g, b);
        }
    }

    private static void spawnParticlesGore(SRPPacketParticle msg, Random ran, int particleId, int r, int g, int b) {
        spawnParticlesGore(msg, ran, particleId, r, g, b, 1.0D, 4.0D);
    }

    private static void spawnParticlesGore(SRPPacketParticle msg, Random ran, int particleId, int r, int g, int b, double xF, double yF) {
        Random rand = new Random();
        double d0 = (double) ((float) msg.getX() + rand.nextFloat());
        double d1 = (double) ((float) msg.getY() + rand.nextFloat());
        double d2 = (double) ((float) msg.getZ() + rand.nextFloat());
        double d3 = d0 - msg.getX();
        double d4 = d1 - msg.getY();
        double d5 = d2 - msg.getZ();
        double d6 = (double) MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
        d3 /= d6;
        d4 /= d6;
        d5 /= d6;
        double d7 = 0.5D / (d6 / 4.0D + 0.1D);
        d7 *= (double) (rand.nextFloat() * rand.nextFloat() + 0.3F);
        d3 = d3 * d7 * xF;
        d4 = d4 * d7 * yF;
        d5 = d5 * d7 * xF;
        d3 = Math.min(d3, 0.2D) * (Math.random() * 2.0D - 1.0D);
        d4 = Math.min(d4, 0.6D) * (Math.random() * 2.0D - 1.0D);
        d5 = Math.min(d5, 0.2D) * (Math.random() * 2.0D - 1.0D);
        SRPEnumParticle pType = SRPEnumParticle.getParticleFromId(particleId);
        if (pType != null) {
            ParticleSpawner.spawnParticle(pType, msg.getX(), msg.getY() + 1.2D, msg.getZ(), d3, d4, d5, r, g, b);
        }
    }
}
