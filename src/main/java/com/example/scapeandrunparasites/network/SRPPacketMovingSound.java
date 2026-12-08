package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;

import com.example.scapeandrunparasites.init.SRPSounds;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

public class SRPPacketMovingSound {
    private final int evPhase;
    private final float v;

    public SRPPacketMovingSound(int phase) {
        this(phase, 1.0F);
    }

    public SRPPacketMovingSound(int phase, float volum) {
        this.evPhase = phase;
        this.v = volum;
    }

    public static void encode(SRPPacketMovingSound msg, PacketBuffer buf) {
        buf.writeInt(msg.evPhase);
        buf.writeFloat(msg.v);
    }

    public static SRPPacketMovingSound decode(PacketBuffer buf) {
        return new SRPPacketMovingSound(buf.readInt(), buf.readFloat());
    }

    public static void handle(SRPPacketMovingSound msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClient(msg))
        );
        ctx.get().setPacketHandled(true);
    }

    private static void handleClient(SRPPacketMovingSound msg) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        net.minecraft.util.SoundEvent sound = null;
        float volume = msg.v;
        switch (msg.evPhase) {
            case -1:
                sound = SRPSounds.BHEART.get();
                volume = msg.v * com.example.scapeandrunparasites.util.config.SRPConfigWorld.biomeHeartVol;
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
            mc.getSoundManager().play(new net.minecraft.client.audio.SimpleSound(
                    sound.getLocation(),
                    net.minecraft.util.SoundCategory.AMBIENT,
                    volume,
                    1.0F,
                    false,
                    0,
                    net.minecraft.client.audio.ISound.AttenuationType.NONE,
                    0.0D, 0.0D, 0.0D,
                    true
            ));
        }
    }
}
