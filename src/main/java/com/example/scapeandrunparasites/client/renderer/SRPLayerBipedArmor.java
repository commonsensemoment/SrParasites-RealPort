package com.example.scapeandrunparasites.client.renderer;

import com.example.scapeandrunparasites.client.model.entity.SRPModelBiped;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfPlayer;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.BipedArmorLayer;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.IDyeableArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SRPLayerBipedArmor<T extends LivingEntity, M extends BipedModel<T>, A extends BipedModel<T>> extends BipedArmorLayer<T, M, A> {
   private final A innerModel;
   private final A outerModel;
   private float alpha = 1.0F;
   private float colorR = 1.0F;
   private float colorG = 1.0F;
   private float colorB = 1.0F;
   private boolean skipRenderGlint;
   ModelBiped cachedArmorModelHook = null;

   @SuppressWarnings("unchecked")
   public SRPLayerBipedArmor(IEntityRenderer<T, M> rendererIn) {
      this(rendererIn, (A) new SRPModelBiped<T>(0.5F), (A) new SRPModelBiped<T>(1.0F));
   }

   private SRPLayerBipedArmor(IEntityRenderer<T, M> rendererIn, A innerModelIn, A outerModelIn) {
      super(rendererIn, innerModelIn, outerModelIn);
      this.innerModel = innerModelIn;
      this.outerModel = outerModelIn;
   }

   private A getSlotModel(EquipmentSlotType slotIn) {
      return slotIn == EquipmentSlotType.LEGS ? this.innerModel : this.outerModel;
   }

   @Override
   public void render(MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn, T entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
      byte type = 0;
      if (entitylivingbaseIn instanceof EntityInfPlayer) {
         type = 1;
      }

      this.renderArmorPiece(matrixStackIn, bufferIn, entitylivingbaseIn, EquipmentSlotType.LEGS, packedLightIn, this.getSlotModel(EquipmentSlotType.LEGS), type);
      this.renderArmorPiece(matrixStackIn, bufferIn, entitylivingbaseIn, EquipmentSlotType.FEET, packedLightIn, this.getSlotModel(EquipmentSlotType.FEET), type);
      this.renderArmorPiece(matrixStackIn, bufferIn, entitylivingbaseIn, EquipmentSlotType.HEAD, packedLightIn, this.getSlotModel(EquipmentSlotType.HEAD), type);
   }

   private void renderArmorLayer(LivingEntity entityLivingBaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, EquipmentSlotType slotIn, byte in) {
      ItemStack itemstack = entityLivingBaseIn.getItemBySlot(slotIn);
      if (itemstack.getItem() instanceof ArmorItem) {
         ArmorItem itemarmor = (ArmorItem)itemstack.getItem();
         if (itemarmor.getSlot() == slotIn) {
            ModelBase original = this.func_188360_a(slotIn);
            if (!(original instanceof SRPModelBiped)) {
               return;
            }

            SRPModelBiped t = (SRPModelBiped)this.func_188360_a(slotIn);
            ModelBiped hooked = this.getArmorModelHook(entityLivingBaseIn, itemstack, slotIn, (ModelBiped)original);
            if (!(hooked instanceof SRPModelBiped)) {
               return;
            }

            t = (SRPModelBiped)hooked;
            t.setParent(in);
            t.func_178686_a(this.renderer.hasFoil());
            t.prepareMobModel(entityLivingBaseIn, limbSwing, limbSwingAmount, partialTicks);
            this.setModelSlotVisible2(t, slotIn);
            this.renderer.entityTranslucent(this.getArmorResource(entityLivingBaseIn, itemstack, slotIn, (String)null));
            if (itemarmor.hasOverlay(itemstack)) {
               int i = itemarmor.getColor(itemstack);
               float f = (float)(i >> 16 & 255) / 255.0F;
               float f1 = (float)(i >> 8 & 255) / 255.0F;
               float f2 = (float)(i & 255) / 255.0F;
               RenderSystem.color4f(this.colorR * f, this.colorG * f1, this.colorB * f2, this.alpha);
               t.setupAnim(entityLivingBaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
               this.renderer.entityTranslucent(this.getArmorResource(entityLivingBaseIn, itemstack, slotIn, "overlay"));
            }

            RenderSystem.color4f(this.colorR, this.colorG, this.colorB, this.alpha);
            t.setupAnim(entityLivingBaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            if (!this.skipRenderGlint && itemstack.func_77962_s()) {
               func_188364_a(this.renderer, entityLivingBaseIn, t, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch, scale);
            }
         }
      }

   }

   protected ModelBiped getArmorModelHook(LivingEntity entity, ItemStack itemStack, EquipmentSlotType slot, ModelBiped model) {
      if (this.cachedArmorModelHook == null || this.cachedArmorModelHook.getClass() != model.getClass()) {
         this.cachedArmorModelHook = ForgeHooksClient.getArmorModel(entity, itemStack, slot, model);
      }

      return ForgeHooksClient.getArmorModel(entity, itemStack, slot, model);
   }

   private void renderArmorPiece(MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, T entityLivingBaseIn, EquipmentSlotType slotIn, int packedLightIn, A modelIn, byte in) {
      ItemStack itemstack = entityLivingBaseIn.getItemBySlot(slotIn);
      if (itemstack.getItem() instanceof ArmorItem) {
         ArmorItem armoritem = (ArmorItem) itemstack.getItem();
         if (armoritem.getSlot() == slotIn) {
            A hookModel = this.getArmorModelHook(entityLivingBaseIn, itemstack, slotIn, modelIn);
            this.getParentModel().copyPropertiesTo(hookModel);
            this.setPartVisibility(hookModel, slotIn);
            if (hookModel instanceof SRPModelBiped) {
               ((SRPModelBiped<?>) hookModel).setParent(in);
            }

            boolean flag1 = !this.skipRenderGlint && itemstack.hasFoil();
            if (armoritem instanceof IDyeableArmorItem) {
               int i = ((IDyeableArmorItem) armoritem).getColor(itemstack);
               float f = (float) (i >> 16 & 255) / 255.0F;
               float f1 = (float) (i >> 8 & 255) / 255.0F;
               float f2 = (float) (i & 255) / 255.0F;
               this.renderModel(matrixStackIn, bufferIn, packedLightIn, flag1, hookModel, this.colorR * f, this.colorG * f1, this.colorB * f2, this.getArmorResource(entityLivingBaseIn, itemstack, slotIn, null));
               this.renderModel(matrixStackIn, bufferIn, packedLightIn, flag1, hookModel, this.colorR, this.colorG, this.colorB, this.getArmorResource(entityLivingBaseIn, itemstack, slotIn, "overlay"));
            } else {
               this.renderModel(matrixStackIn, bufferIn, packedLightIn, flag1, hookModel, this.colorR, this.colorG, this.colorB, this.getArmorResource(entityLivingBaseIn, itemstack, slotIn, null));
            }
         }
      }
   }

   private void renderModel(MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn, boolean glintIn, A modelIn, float red, float green, float blue, ResourceLocation armorResource) {
      IVertexBuilder ivertexbuilder = ItemRenderer.getArmorFoilBuffer(bufferIn, RenderType.armorCutoutNoCull(armorResource), false, glintIn);
      modelIn.renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, red, green, blue, this.alpha);
   }

   @Override
   protected void setPartVisibility(A modelIn, EquipmentSlotType slotIn) {
      modelIn.setAllVisible(false);
      if (modelIn instanceof SRPModelBiped) {
         SRPModelBiped<?> model = (SRPModelBiped<?>) modelIn;
         switch (slotIn) {
            case HEAD:
               model.jointH.visible = true;
               model.jointHW.visible = true;
               break;
            case CHEST:
               model.body.visible = true;
               model.rightA.visible = true;
               model.leftA.visible = true;
               break;
            case LEGS:
               model.body.visible = true;
               model.rightL.visible = true;
               model.leftL.visible = true;
               break;
            case FEET:
               model.rightL.visible = true;
               model.leftL.visible = true;
               break;
            default:
               break;
         }
      } else {
         super.setPartVisibility(modelIn, slotIn);
      }
   }
}
