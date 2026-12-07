package com.example.scapeandrunparasites.client.model;

import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class SRPModelArmorBase<T extends Entity> extends ModelSRP<T> {
   public ModelRenderer jointH;
   public ModelRenderer jointLL;
}
