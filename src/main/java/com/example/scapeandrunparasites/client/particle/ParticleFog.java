package com.example.scapeandrunparasites.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ParticleFog extends SpriteTexturedParticle {
    public static final ResourceLocation PARTICLES_TEXTURE = new ResourceLocation("srparasites", "particle/fog");

    public ParticleFog(ClientWorld worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn, int r, int g, int b) {
        super(worldIn, xCoordIn, yCoordIn, zCoordIn, xSpeedIn, ySpeedIn, zSpeedIn);
        this.setSprite(Minecraft.getInstance().getTextureAtlas(AtlasTexture.LOCATION_PARTICLES).apply(PARTICLES_TEXTURE));
        this.xd = xSpeedIn * 0.2D + (Math.random() * 2.0D - 1.0D) * 0.02D;
        this.yd = ySpeedIn * 0.2D + (Math.random() * 2.0D - 1.0D) * 0.02D;
        this.zd = zSpeedIn * 0.2D + (Math.random() * 2.0D - 1.0D) * 0.02D;
        this.rCol = (float) r / 255.0F;
        this.gCol = (float) g / 255.0F;
        this.bCol = (float) b / 255.0F;
        this.quadSize = 0.0F;
        this.setAlpha(0.8F);
        this.lifetime = 200;
        this.gravity = 0.0F;
    }

    @Override
    public Particle setPower(float multiplier) {
        this.xd *= (double) multiplier;
        this.yd *= (double) multiplier;
        this.zd *= (double) multiplier;
        return this;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if ((double) this.quadSize < 0.8D && 175 > this.age) {
            this.quadSize = (float) ((double) this.quadSize + 0.03D);
        }

        if (this.age++ >= this.lifetime) {
            this.remove();
        }

        if (this.age >= 175) {
            this.quadSize = (float) ((double) this.quadSize - 0.03D);
        }

        this.yd -= 0.04D * (double) this.gravity;
        this.move(this.xd, this.yd, this.zd);
        this.xd *= 0.98D;
        this.yd += 1.0E-16D;
        this.zd *= 0.98D;
        if (this.onGround) {
            this.xd *= 0.7D;
            this.zd *= 0.7D;
            this.yd += 1.0E-5D;
        }
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}

