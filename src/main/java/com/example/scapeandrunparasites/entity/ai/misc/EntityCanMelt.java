package com.example.scapeandrunparasites.entity.ai.misc;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface EntityCanMelt {
    void melt();

    boolean isMelting();

    void melting();

    float getTHeigh();

    void setTHeigh(float var1);

    float getaSize();

    void setaSize(float var1);

    @OnlyIn(Dist.CLIENT)
    float getSelfeFlashIntensity2();
}
