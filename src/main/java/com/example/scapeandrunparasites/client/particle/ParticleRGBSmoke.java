package com.example.scapeandrunparasites.client.particle;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ParticleRGBSmoke extends SpriteTexturedParticle {
    private static final ResourceLocation SMOKE_TEXTURE = new ResourceLocation("minecraft", "particle/generic_7");
    float oSize;

    protected ParticleRGBSmoke(ClientWorld worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn, int r, int g, int b) {
        super(worldIn, xCoordIn, yCoordIn, zCoordIn, 0.0D, 0.0D, 0.0D);
        this.setSprite(Minecraft.getInstance().getTextureAtlas(AtlasTexture.LOCATION_PARTICLES).apply(SMOKE_TEXTURE));
        this.xd *= 0.1D;
        this.yd *= 0.1D;
        this.zd *= 0.1D;
        this.xd += xSpeedIn;
        this.yd += ySpeedIn;
        this.zd += zSpeedIn;
        this.rCol = (float) r / 255.0F;
        this.gCol = (float) g / 255.0F;
        this.bCol = (float) b / 255.0F;
        this.quadSize *= 0.75F;
        this.quadSize *= 2.5F;
        this.oSize = this.quadSize * 0.5F;
        this.lifetime = (int) (8.0D / (Math.random() * 0.8D + 0.3D));
        this.lifetime = (int) ((float) this.lifetime * 2.5F);
    }

    @Override
    public void render(IVertexBuilder buffer, ActiveRenderInfo renderInfo, float partialTicks) {
        float f = ((float) this.age + partialTicks) / (float) this.lifetime * 32.0F;
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        this.quadSize = this.oSize * f;
        super.render(buffer, renderInfo, partialTicks);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }

        int spriteIdx = MathHelper.clamp(7 - this.age * 8 / this.lifetime, 0, 7);
        this.setSprite(Minecraft.getInstance().getTextureAtlas(AtlasTexture.LOCATION_PARTICLES).apply(new ResourceLocation("minecraft", "particle/generic_" + spriteIdx)));

        this.move(this.xd, this.yd, this.zd);
        this.xd *= 0.96D;
        this.yd *= 0.96D;
        this.zd *= 0.96D;
        PlayerEntity entityplayer = this.level.getNearestPlayer(this.x, this.y, this.z, 2.0D, false);
        if (entityplayer != null) {
            AxisAlignedBB axisalignedbb = entityplayer.getBoundingBox();
            if (this.y > axisalignedbb.minY) {
                this.y += (axisalignedbb.minY - this.y) * 0.2D;
                this.yd += (entityplayer.getDeltaMovement().y - this.yd) * 0.2D;
                this.setPos(this.x, this.y, this.z);
            }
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

