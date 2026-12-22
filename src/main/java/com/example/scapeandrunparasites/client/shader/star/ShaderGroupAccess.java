package com.example.scapeandrunparasites.client.shader.star;

import net.minecraft.client.shader.Shader;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import java.util.List;

/** Replaces the 1.12.2 AccessorShaderGroup mixin. */
public final class ShaderGroupAccess {
    private ShaderGroupAccess() {
    }

    public static List<Shader> getShaders(ShaderGroup group) {
        return ObfuscationReflectionHelper.getPrivateValue(ShaderGroup.class, group, "field_148031_d");
    }
}
