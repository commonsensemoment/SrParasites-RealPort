package com.example.scapeandrunparasites.network;

import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;
import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;

public class SRPPacketParticle {
    private final double x;
    private final double y;
    private final double z;
    private final float width;
    private final float height;
    private final byte type;

    public SRPPacketParticle(double xx, double yy, double zz, float width, float height, byte particleType) {
        this.x = xx;
        this.y = yy;
        this.z = zz;
        this.width = width;
        this.height = height;
        this.type = particleType;
    }

    public static void encode(SRPPacketParticle msg, PacketBuffer buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeFloat(msg.width);
        buf.writeFloat(msg.height);
        buf.writeByte(msg.type);
    }

    public static SRPPacketParticle decode(PacketBuffer buf) {
        return new SRPPacketParticle(
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readByte()
        );
    }

    public static void handle(SRPPacketParticle msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClient(msg))
        );
        ctx.get().setPacketHandled(true);
    }

    private static void handleClient(SRPPacketParticle msg) {
        Random rand = new Random();
        switch (msg.type) {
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
        double px = msg.x + (double) (rand.nextFloat() * msg.width * 2.0F) - (double) msg.width;
        double py = msg.y + 0.5D + (double) (rand.nextFloat() * msg.height);
        double pz = msg.z + (double) (rand.nextFloat() * msg.width * 2.0F) - (double) msg.width;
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
        double d0 = (double) ((float) msg.x + rand.nextFloat());
        double d1 = (double) ((float) msg.y + rand.nextFloat());
        double d2 = (double) ((float) msg.z + rand.nextFloat());
        double d3 = d0 - msg.x;
        double d4 = d1 - msg.y;
        double d5 = d2 - msg.z;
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
            ParticleSpawner.spawnParticle(pType, msg.x, msg.y + 1.2D, msg.z, d3, d4, d5, r, g, b);
        }
    }
}
