package com.example.scapeandrunparasites.client.model.entity;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.HandSide;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SRPModelBiped<T extends LivingEntity> extends BipedModel<T> {
   private byte parent;
   private final float jointHBaseY;
   private final float jointHBaseZ;
   public ModelRenderer jointH;
   public ModelRenderer jointHW;
   public ModelRenderer body;
   public ModelRenderer rightA;
   public ModelRenderer leftA;
   public ModelRenderer rightL;
   public ModelRenderer leftL;
   public SRPModelBiped.ArmPose leftAP;
   public SRPModelBiped.ArmPose rightAP;
   public boolean isSneak;

   public SRPModelBiped() {
      this(0.0F);
   }

   public SRPModelBiped(float modelSize) {
      this(modelSize, 0.0F, 64, 32);
   }

   public SRPModelBiped(float modelSize, float p_i1149_2_, int textureWidthIn, int textureHeightIn) {
      super(modelSize, p_i1149_2_, textureWidthIn, textureHeightIn);
      this.leftAP = SRPModelBiped.ArmPose.EMPTY;
      this.rightAP = SRPModelBiped.ArmPose.EMPTY;
      this.texWidth = textureWidthIn;
      this.texHeight = textureHeightIn;
      this.jointHBaseY = 0.0F + p_i1149_2_;
      this.jointHBaseZ = 0.0F;
      this.jointH = new ModelRenderer(this, 0, 0);
      this.jointH.addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, modelSize);
      this.jointH.setPos(0.0F, this.jointHBaseY, this.jointHBaseZ);
      this.jointHW = new ModelRenderer(this, 32, 0);
      this.jointHW.addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, modelSize + 0.5F);
      this.jointHW.setPos(0.0F, 0.0F + p_i1149_2_, 0.0F);
      this.body = new ModelRenderer(this, 16, 16);
      this.body.addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, modelSize);
      this.body.setPos(0.0F, 0.0F + p_i1149_2_, 0.0F);
      this.rightA = new ModelRenderer(this, 40, 16);
      this.rightA.addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, modelSize);
      this.rightA.setPos(-5.0F, 2.0F + p_i1149_2_, 0.0F);
      this.leftA = new ModelRenderer(this, 40, 16);
      this.leftA.mirror = true;
      this.leftA.addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, modelSize);
      this.leftA.setPos(5.0F, 2.0F + p_i1149_2_, 0.0F);
      this.rightL = new ModelRenderer(this, 0, 16);
      this.rightL.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, modelSize);
      this.rightL.setPos(-1.9F, 12.0F + p_i1149_2_, 0.0F);
      this.leftL = new ModelRenderer(this, 0, 16);
      this.leftL.mirror = true;
      this.leftL.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, modelSize);
      this.leftL.setPos(1.9F, 12.0F + p_i1149_2_, 0.0F);
   }

   @Override
   public void renderToBuffer(MatrixStack matrixStackIn, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
      matrixStackIn.pushPose();
      if (this.young) {
         matrixStackIn.scale(0.75F, 0.75F, 0.75F);
         matrixStackIn.translate(0.0D, 1.0D, 0.0D);
         this.jointH.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
         matrixStackIn.popPose();
         matrixStackIn.pushPose();
         matrixStackIn.scale(0.5F, 0.5F, 0.5F);
         matrixStackIn.translate(0.0D, 1.5D, 0.0D);
         this.body.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
         this.rightA.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
         this.leftA.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
         this.rightL.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
         this.leftL.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
         this.jointHW.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
      } else {
         if (this.crouching) {
            matrixStackIn.translate(0.0D, 0.2D, 0.0D);
         }

         this.jointH.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
         this.body.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
         this.rightA.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
         this.leftA.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
         this.rightL.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
         this.leftL.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
         this.jointHW.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
      }

      matrixStackIn.popPose();
   }

   @Override
   public void setupAnim(T entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.jointH.y = this.jointHBaseY;
      this.jointH.z = this.jointHBaseZ;
      this.jointH.xRot = 0.0F;
      this.leftL.xRot = 0.0F;
      this.rightL.xRot = 0.0F;
      switch (this.parent) {
         case 1:
            this.jointH.y = this.jointHBaseY - 4.0F;
            this.jointH.z = this.jointHBaseZ + 3.8400002F;
            float f4 = MathHelper.cos(ageInTicks * 0.08F) * 0.07F;
            this.jointH.xRot = 0.45F + f4;
            float GS0 = 1.0F;
            if (entityIn.xo != entityIn.getX() || entityIn.zo != entityIn.getZ()) {
               float GS = 1.75F;
               float GD = 0.55F;
               GS0 += 0.45F;
               this.swingX(this.leftL, 0.3F * GS, 5.0F * GD, -1, limbSwing, limbSwingAmount);
               this.swingX(this.rightL, 0.3F * GS, 5.0F * GD, 1, limbSwing, limbSwingAmount);
            }
            break;
         default:
            break;
      }
   }

   public void setParent(byte in) {
      this.parent = in;
   }

   @Override
   public void copyPropertiesTo(BipedModel<T> model) {
      super.copyPropertiesTo(model);
      if (model instanceof SRPModelBiped) {
         SRPModelBiped<T> modelbiped = (SRPModelBiped<T>) model;
         this.leftAP = modelbiped.leftAP;
         this.rightAP = modelbiped.rightAP;
         this.isSneak = modelbiped.isSneak;
      }
   }

   @Override
   public void setAllVisible(boolean visible) {
      this.jointH.visible = visible;
      this.jointHW.visible = visible;
      this.body.visible = visible;
      this.rightA.visible = visible;
      this.leftA.visible = visible;
      this.rightL.visible = visible;
      this.leftL.visible = visible;
   }

   @Override
   public void translateToHand(HandSide side, MatrixStack matrixStackIn) {
      this.getArm(side).translateAndRotate(matrixStackIn);
   }

   @Override
   protected ModelRenderer getArm(HandSide side) {
      return side == HandSide.LEFT ? this.leftA : this.rightA;
   }

   protected HandSide getMainArm(Entity entityIn) {
      if (entityIn instanceof LivingEntity) {
         LivingEntity entitylivingbase = (LivingEntity) entityIn;
         HandSide enumhandside = entitylivingbase.getMainArm();
         return entitylivingbase.swingingArm == Hand.MAIN_HAND ? enumhandside : enumhandside.getOpposite();
      } else {
         return HandSide.RIGHT;
      }
   }

   public void swingX(ModelRenderer modelRenderer, float speed, float degree, int invert, float limbSwing, float limbSwingAmount) {
      modelRenderer.xRot = (float) ((double) ((float) invert * limbSwingAmount * degree) * Math.cos((double) (limbSwing * speed)) * (double) limbSwingAmount);
   }

   @OnlyIn(Dist.CLIENT)
   public static enum ArmPose {
      EMPTY,
      ITEM,
      BLOCK,
      BOW_AND_ARROW;
   }
}
