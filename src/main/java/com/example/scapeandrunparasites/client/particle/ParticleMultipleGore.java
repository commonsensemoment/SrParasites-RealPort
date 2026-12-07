package com.example.scapeandrunparasites.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ParticleMultipleGore extends SpriteTexturedParticle {
    public static final ResourceLocation PARTICLES_TEXTUREINFECTED = new ResourceLocation("srparasites", "particle/splashi");
    public static final ResourceLocation PARTICLES_TEXTURESPIDER = new ResourceLocation("srparasites", "particle/splashd");
    public static final ResourceLocation PARTICLES_TEXTUREPRIMITIVE = new ResourceLocation("srparasites", "particle/splashp");
    public static final ResourceLocation PARTICLES_TEXTUREADAPTED = new ResourceLocation("srparasites", "particle/splasha");
    public static final ResourceLocation PARTICLES_TEXTUREVOMIT = new ResourceLocation("srparasites", "particle/splashv");

    protected ParticleMultipleGore(ClientWorld worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn, int texture) {
        super(worldIn, xCoordIn, yCoordIn, zCoordIn, 0.0D, 0.0D, 0.0D);
        ResourceLocation tex = PARTICLES_TEXTUREINFECTED;
        if (texture == 1) {
            tex = PARTICLES_TEXTURESPIDER;
        } else if (texture == 2) {
            tex = PARTICLES_TEXTUREPRIMITIVE;
        } else if (texture == 3) {
            tex = PARTICLES_TEXTUREADAPTED;
        } else if (texture == 4) {
            tex = PARTICLES_TEXTUREVOMIT;
        }
        this.setSprite(Minecraft.getInstance().getTextureAtlas(AtlasTexture.LOCATION_PARTICLES).apply(tex));

        this.xd = xSpeedIn;
        this.yd = ySpeedIn;
        this.zd = zSpeedIn;
        this.setSize(0.01F, 0.01F);
        this.gravity = 0.04F;
        this.lifetime = 20 * (this.random.nextInt(3) + 1);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.yd -= (double) this.gravity;
        this.move(this.xd, this.yd, this.zd);
        this.xd *= 0.98D;
        this.yd *= 0.98D;
        this.zd *= 0.98D;
        if (this.lifetime-- <= 0) {
            this.remove();
        }

        if (this.onGround) {
            this.xd *= 0.7D;
            this.zd *= 0.7D;
        }
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
}

