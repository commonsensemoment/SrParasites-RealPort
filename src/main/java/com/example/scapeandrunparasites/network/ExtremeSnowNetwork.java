package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.client.fx.ClientExtremeSnow;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class ExtremeSnowNetwork {
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("srparasites", "srp_snow"), () -> "1", "1"::equals, "1"::equals);

    private ExtremeSnowNetwork() {
    }

    public static void init() {
        CHANNEL.registerMessage(0, S2CExtremeSnow.class, S2CExtremeSnow::encode, S2CExtremeSnow::decode, S2CExtremeSnow::handle);
    }

    public static void broadcast(ServerWorld world, boolean en, float inten, boolean any, float windDeg, float windSpeed) {
        for (ServerPlayerEntity p : world.players()) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new S2CExtremeSnow(en, inten, any, windDeg, windSpeed));
        }
    }

    public static class S2CExtremeSnow {
        public final boolean enabled;
        public final float intensity;
        public final boolean anywhere;
        public final float windDeg;
        public final float windSpeed;

        public S2CExtremeSnow(boolean en, float i, boolean any, float deg, float spd) {
            this.enabled = en;
            this.intensity = i;
            this.anywhere = any;
            this.windDeg = deg;
            this.windSpeed = spd;
        }

        public static void encode(S2CExtremeSnow msg, PacketBuffer b) {
            b.writeBoolean(msg.enabled);
            b.writeFloat(msg.intensity);
            b.writeBoolean(msg.anywhere);
            b.writeFloat(msg.windDeg);
            b.writeFloat(msg.windSpeed);
        }

        public static S2CExtremeSnow decode(PacketBuffer b) {
            boolean enabled = b.readBoolean();
            float intensity = b.readFloat();
            boolean anywhere = b.readBoolean();
            float windDeg = b.readFloat();
            float windSpeed = b.readFloat();
            return new S2CExtremeSnow(enabled, intensity, anywhere, windDeg, windSpeed);
        }

        public static void handle(S2CExtremeSnow msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    ClientExtremeSnow.setState(msg.enabled, msg.intensity, msg.anywhere, msg.windDeg, msg.windSpeed)));
            ctx.get().setPacketHandled(true);
        }
    }
}
