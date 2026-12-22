package com.example.scapeandrunparasites.init;

import net.minecraft.client.audio.BackgroundMusicSelector;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SRPMusic {
    public static final BackgroundMusicSelector EVPHASE_1_MUSIC = create(SRPSounds.EVPHASE_1_M.get());
    public static final BackgroundMusicSelector EVPHASE_2_MUSIC = create(SRPSounds.EVPHASE_2_M.get());
    public static final BackgroundMusicSelector EVPHASE_3_MUSIC = create(SRPSounds.EVPHASE_3_M.get());
    public static final BackgroundMusicSelector EVPHASE_4_MUSIC = create(SRPSounds.EVPHASE_4_M.get());
    public static final BackgroundMusicSelector EVPHASE_5_MUSIC = create(SRPSounds.EVPHASE_5_M.get());
    public static final BackgroundMusicSelector EVPHASE_6_MUSIC = create(SRPSounds.EVPHASE_6_M.get());
    public static final BackgroundMusicSelector EVPHASE_7_MUSIC = create(SRPSounds.EVPHASE_7_M.get());
    public static final BackgroundMusicSelector EVPHASE_8_MUSIC = create(SRPSounds.EVPHASE_8_M.get());
    public static final BackgroundMusicSelector EVPHASE_9_MUSIC = create(SRPSounds.EVPHASE_9_M.get());
    public static final BackgroundMusicSelector EVPHASE_10_MUSIC = create(SRPSounds.EVPHASE_10_M.get());
    public static final BackgroundMusicSelector BIOME_MUSIC = create(SRPSounds.BIOME_M.get());
    public static final BackgroundMusicSelector SCENT_MUSIC = create(SRPSounds.SCENT_M.get());
    public static final BackgroundMusicSelector DISC1 = create(SRPSounds.DISC1.get());
    public static final BackgroundMusicSelector DISC2 = create(SRPSounds.DISC2.get());
    public static final BackgroundMusicSelector DISC3 = create(SRPSounds.DISC3.get());

    private static BackgroundMusicSelector create(SoundEvent sound) {
        return new BackgroundMusicSelector(sound, 20, 200, false);
    }
}
