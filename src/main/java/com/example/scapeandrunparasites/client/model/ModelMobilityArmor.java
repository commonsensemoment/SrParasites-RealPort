package com.example.scapeandrunparasites.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelMobilityArmor extends ModelBiped {
    private static final ResourceLocation TEXTURE = new ResourceLocation("srparasites", "textures/models/armor/mobility_armor.png");
    private boolean renderingSneakingEntity;
    public final FloatModelPart head;
    public final FloatModelPart body;
    public final FloatModelPart rightArm;
    public final FloatModelPart leftArm;
    public final FloatModelPart rightLeg;
    public final FloatModelPart leftLeg;
    private float renderAgeInTicks;
    private final FloatModelPart H4_r1;
    private final FloatModelPart H3_r1;
    private final FloatModelPart H5_r1;
    private final FloatModelPart H3_r2;
    private final FloatModelPart TENDRIL1;
    private final FloatModelPart TDR1;
    private final FloatModelPart TDR2;
    private final FloatModelPart TENDRIL2;
    private final FloatModelPart TDR3;
    private final FloatModelPart TDR4;
    private final FloatModelPart Teeth;
    private final FloatModelPart H4_r2;
    private final FloatModelPart H5_r2;
    private final FloatModelPart H6_r1;
    private final FloatModelPart B5_r1;
    private final FloatModelPart B5_r2;
    private final FloatModelPart TENDRIL3;
    private final FloatModelPart TDR5;
    private final FloatModelPart TDR6;
    private final FloatModelPart TENDRIL4;
    private final FloatModelPart TDR7;
    private final FloatModelPart TDR8;
    private final FloatModelPart B6_r1;
    private final FloatModelPart B5_r3;
    private final FloatModelPart B7_r1;
    private final FloatModelPart B6_r2;
    private static boolean lastCullState;
    private static boolean lastAlphaState;

    public ModelMobilityArmor() {
        this.texWidth = 124;
        this.texHeight = 55;
        this.head = new FloatModelPart(this.texWidth, this.texHeight, "head");
        this.head.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.head.setLocalOffset(0.0F, -6.0F, 0.0F);
        this.head.addBox(0, 0, -4.2F, -2.2F, -4.2F, 8.4F, 8.4F, 8.4F, 0.0F, false);
        this.head.addBox(24, 0, -4.0F, -1.5F, -6.1F, 8.0F, 2.0F, 2.0F, 0.0F, false);
        this.H4_r1 = new FloatModelPart(this.texWidth, this.texHeight, "H4_r1");
        this.H4_r1.setRotationPoint(-4.0F, 0.5F, 0.5F);
        this.H4_r1.setRotationAngle(0.0F, 0.3491F, 0.0F);
        this.H4_r1.addBox(44, 0, -1.2F, -1.7F, -1.7F, 2.4F, 3.4F, 3.4F, 0.0F, true);
        this.H3_r1 = new FloatModelPart(this.texWidth, this.texHeight, "H3_r1");
        this.H3_r1.setRotationPoint(4.0F, 0.5F, 0.5F);
        this.H3_r1.setRotationAngle(0.0F, -0.3491F, 0.0F);
        this.H3_r1.addBox(32, 8, -1.2F, -1.7F, -1.7F, 2.4F, 3.4F, 3.4F, 0.0F, false);
        this.H5_r1 = new FloatModelPart(this.texWidth, this.texHeight, "H5_r1");
        this.H5_r1.setRotationPoint(-0.1F, 4.9183F, -4.7977F);
        this.H5_r1.setRotationAngle(-0.3491F, 0.0F, 0.0F);
        this.H5_r1.addBox(0, 0, 2.4F, -1.0F, 0.0F, 2.2F, 2.0F, 2.0F, 0.0F, true);
        this.H5_r1.addBox(0, 4, -4.4F, -1.0F, 0.0F, 2.2F, 2.0F, 2.0F, 0.0F, false);
        this.H3_r2 = new FloatModelPart(this.texWidth, this.texHeight, "H3_r2");
        this.H3_r2.setRotationPoint(0.0F, -0.9183F, -4.7977F);
        this.H3_r2.setRotationAngle(0.3491F, 0.0F, 0.0F);
        this.H3_r2.addBox(24, 4, -4.1F, -1.0F, -1.0F, 8.2F, 2.0F, 2.0F, 0.0F, false);
        this.TENDRIL1 = new FloatModelPart(this.texWidth, this.texHeight, "TENDRIL1");
        this.TENDRIL1.setRotationPoint(5.25F, 0.75F, 1.5F);
        this.TENDRIL1.setRotationAngle(-0.3927F, 0.1745F, 0.0F);
        this.TENDRIL1.addBox(76, 0, -1.45F, -1.45F, 0.3F, 2.9F, 2.9F, 6.4F, 0.0F, false);
        this.TENDRIL1.addBox(86, 0, -0.95F, -1.05F, -1.8F, 2.2F, 2.2F, 2.1F, 0.0F, false);
        this.TDR1 = new FloatModelPart(this.texWidth, this.texHeight, "TDR1");
        this.TDR1.setRotationPoint(0.05F, 0.05F, 6.5F);
        this.TDR1.setRotationAngle(-0.3054F, 0.0F, 0.0F);
        this.TDR1.addBox(92, 0, -1.2F, -1.2F, 0.1F, 2.4F, 2.4F, 6.4F, 0.0F, false);
        this.TDR2 = new FloatModelPart(this.texWidth, this.texHeight, "TDR2");
        this.TDR2.setRotationPoint(0.0F, 0.0F, 6.3F);
        this.TDR2.setRotationAngle(0.3927F, 0.0F, 0.0F);
        this.TDR2.addBox(108, 0, -0.8F, -0.8F, 0.1F, 1.6F, 1.6F, 7.4F, 0.0F, false);
        this.TENDRIL2 = new FloatModelPart(this.texWidth, this.texHeight, "TENDRIL2");
        this.TENDRIL2.setRotationPoint(-5.25F, 0.75F, 1.5F);
        this.TENDRIL2.setRotationAngle(-0.3927F, -0.2618F, 0.0F);
        this.TENDRIL2.addBox(76, 8, -1.45F, -1.45F, 0.3F, 2.9F, 2.9F, 6.4F, 0.0F, true);
        this.TENDRIL2.addBox(86, 8, -1.25F, -1.05F, -1.8F, 2.2F, 2.2F, 2.1F, 0.0F, true);
        this.TDR3 = new FloatModelPart(this.texWidth, this.texHeight, "TDR3");
        this.TDR3.setRotationPoint(-0.05F, 0.05F, 6.5F);
        this.TDR3.setRotationAngle(-0.3054F, 0.0F, 0.0F);
        this.TDR3.addBox(92, 8, -1.2F, -1.2F, 0.1F, 2.4F, 2.4F, 6.4F, 0.0F, true);
        this.TDR4 = new FloatModelPart(this.texWidth, this.texHeight, "TDR4");
        this.TDR4.setRotationPoint(0.0F, 0.0F, 6.3F);
        this.TDR4.setRotationAngle(0.3927F, 0.0F, 0.0F);
        this.TDR4.addBox(108, 8, -0.8F, -0.8F, 0.1F, 1.6F, 1.6F, 7.4F, 0.0F, true);
        this.Teeth = new FloatModelPart(this.texWidth, this.texHeight, "Teeth");
        this.Teeth.setRotationPoint(0.0F, 1.4F, 0.3F);
        this.H4_r2 = new FloatModelPart(this.texWidth, this.texHeight, "H4_r2");
        this.H4_r2.setRotationPoint(0.0F, 1.1F, -5.8F);
        this.H4_r2.setRotationAngle(-0.0873F, 0.0F, 0.0F);
        this.H4_r2.addBox(76, 0, 1.8F, -2.1F, -0.6F, 2.0F, 4.0F, 1.0F, 0.0F, true);
        this.H4_r2.addBox(54, 0, -3.8F, -2.1F, -0.6F, 2.0F, 4.0F, 1.0F, 0.0F, false);
        this.H5_r2 = new FloatModelPart(this.texWidth, this.texHeight, "H5_r2");
        this.H5_r2.setRotationPoint(0.0F, 0.6F, -5.8F);
        this.H5_r2.setRotationAngle(0.0873F, 0.0F, 0.0F);
        this.H5_r2.addBox(72, 0, 0.3F, -1.6F, -0.4F, 1.0F, 3.0F, 1.0F, 0.0F, true);
        this.H5_r2.addBox(60, 0, -1.3F, -1.6F, -0.4F, 1.0F, 3.0F, 1.0F, 0.0F, false);
        this.H6_r1 = new FloatModelPart(this.texWidth, this.texHeight, "H6_r1");
        this.H6_r1.setRotationPoint(0.0F, 2.6F, -5.5F);
        this.H6_r1.setRotationAngle(-0.0873F, 0.0F, 0.0F);
        this.H6_r1.addBox(68, 0, 3.3F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, true);
        this.H6_r1.addBox(64, 0, -4.3F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);
        this.leftArm = new FloatModelPart(this.texWidth, this.texHeight, "leftArm");
        this.leftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
        this.leftArm.addBox(108, 16, -1.2F, -2.1F, -2.2F, 4.4F, 12.2F, 4.4F, 0.0F, false);
        this.leftArm.addBox(0, 29, 2.6F, 3.1F, -2.5F, 1.5F, 8.0F, 5.0F, 0.0F, false);
        this.leftArm.addBox(87, 19, -0.9F, -2.3F, -2.5F, 5.0F, 5.0F, 5.0F, 0.0F, false);
        this.leftArm.addBox(24, 16, -1.4F, 8.1F, -2.3F, 2.0F, 2.2F, 2.0F, 0.0F, false);
        this.leftArm.addBox(0, 19, 0.9F, 8.1F, -2.3F, 2.5F, 2.2F, 1.2F, 0.0F, false);
        this.leftArm.addBox(0, 16, 0.9F, 8.1F, -0.8F, 2.5F, 2.2F, 1.2F, 0.0F, false);
        this.leftArm.addBox(54, 23, 0.9F, 8.1F, 0.7F, 2.5F, 2.2F, 1.2F, 0.0F, false);
        this.rightArm = new FloatModelPart(this.texWidth, this.texHeight, "rightArm");
        this.rightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
        this.rightArm.addBox(28, 28, -3.2F, -2.1F, -2.2F, 4.4F, 12.2F, 4.4F, 0.0F, true);
        this.rightArm.addBox(44, 28, -4.1F, 3.1F, -2.5F, 1.5F, 8.0F, 5.0F, 0.0F, true);
        this.rightArm.addBox(56, 27, -4.1F, -2.3F, -2.5F, 5.0F, 5.0F, 5.0F, 0.0F, true);
        this.rightArm.addBox(12, 16, -0.6F, 8.1F, -2.3F, 2.0F, 2.2F, 2.0F, 0.0F, true);
        this.rightArm.addBox(44, 6, -3.4F, 8.1F, -2.3F, 2.5F, 2.2F, 1.2F, 0.0F, true);
        this.rightArm.addBox(76, 8, -3.4F, 8.1F, -0.8F, 2.5F, 2.2F, 1.2F, 0.0F, true);
        this.rightArm.addBox(76, 11, -3.4F, 8.1F, 0.7F, 2.5F, 2.2F, 1.2F, 0.0F, true);
        this.leftArm.setRenderScale(1.1F, 1.02F, 1.1F);
        this.rightArm.setRenderScale(1.1F, 1.02F, 1.1F);
        this.body = new FloatModelPart(this.texWidth, this.texHeight, "body");
        this.body.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.body.setLocalOffset(0.0F, 24.0F, 0.0F);
        this.body.addBox(0, 16, 4.0F, -25.0F, -3.0F, 2.0F, 7.0F, 6.0F, 0.0F, false);
        this.body.addBox(12, 26, -6.0F, -25.0F, -3.0F, 2.0F, 7.0F, 6.0F, 0.0F, false);
        this.body.addBox(32, 14, -4.0F, -24.0F, -3.0F, 8.0F, 8.0F, 1.0F, 0.0F, false);
        this.body.addBox(16, 16, 3.5F, -18.0F, -2.0F, 1.0F, 6.0F, 4.0F, 0.0F, false);
        this.body.addBox(22, 22, -4.5F, -18.0F, -2.0F, 1.0F, 6.0F, 4.0F, 0.0F, false);
        this.body.addBox(58, 5, -4.0F, -24.0F, 2.0F, 8.0F, 10.0F, 1.0F, 0.0F, false);
        this.body.addBox(50, 16, 0.5F, -24.0F, 3.0F, 4.0F, 4.0F, 2.0F, 0.0F, false);
        this.body.addBox(62, 16, -4.5F, -24.0F, 3.0F, 4.0F, 4.0F, 2.0F, 0.0F, false);
        this.body.addBox(32, 23, -4.0F, -24.5F, -2.0F, 8.0F, 1.0F, 4.0F, 0.0F, false);
        this.body.addBox(56, 22, -4.0F, -12.9F, -2.0F, 8.0F, 1.0F, 4.0F, 0.0F, false);
        this.body.addBox(74, 19, -4.0F, -16.0F, -2.7F, 8.0F, 2.0F, 1.0F, 0.0F, false);
        this.body.addBox(92, 16, -4.0F, -14.0F, -2.3F, 8.0F, 2.0F, 1.0F, 0.0F, false);
        this.body.addBox(74, 16, -4.0F, -14.0F, 1.7F, 8.0F, 2.0F, 1.0F, 0.0F, false);
        this.body.addBox(42, 9, -1.7F, -22.0F, -3.9F, 3.5F, 4.0F, 1.0F, 0.0F, false);
        this.B5_r1 = new FloatModelPart(this.texWidth, this.texHeight, "B5_r1");
        this.B5_r1.setRotationPoint(2.5F, -22.5F, -3.5F);
        this.B5_r1.setRotationAngle(0.0F, 0.3927F, 0.0F);
        this.B5_r1.addBox(50, 8, -1.5F, 1.0F, 0.1F, 3.0F, 1.0F, 1.0F, 0.0F, true);
        this.B5_r1.addBox(50, 10, -1.5F, 3.0F, 0.1F, 3.0F, 1.0F, 1.0F, 0.0F, true);
        this.B5_r2 = new FloatModelPart(this.texWidth, this.texHeight, "B5_r2");
        this.B5_r2.setRotationPoint(-2.5F, -22.5F, -3.5F);
        this.B5_r2.setRotationAngle(0.0F, -0.3927F, 0.0F);
        this.B5_r2.addBox(50, 12, -1.5F, 3.0F, 0.1F, 3.0F, 1.0F, 1.0F, 0.0F, false);
        this.B5_r2.addBox(50, 14, -1.5F, 1.0F, 0.1F, 3.0F, 1.0F, 1.0F, 0.0F, false);
        this.TENDRIL3 = new FloatModelPart(this.texWidth, this.texHeight, "TENDRIL3");
        this.TENDRIL3.setRotationPoint(-2.25F, -22.25F, 3.5F);
        this.TENDRIL3.setRotationAngle(-0.6981F, -0.5236F, 0.0F);
        this.TENDRIL3.addBox(87, 29, -1.45F, -1.45F, 0.3F, 2.9F, 2.9F, 7.4F, 0.0F, true);
        this.TDR5 = new FloatModelPart(this.texWidth, this.texHeight, "TDR5");
        this.TDR5.setRotationPoint(-0.05F, 0.05F, 7.5F);
        this.TDR5.setRotationAngle(-0.3054F, 0.0F, 0.0F);
        this.TDR5.addBox(70, 36, -1.2F, -1.2F, 0.1F, 2.4F, 2.4F, 7.4F, 0.0F, true);
        this.TDR6 = new FloatModelPart(this.texWidth, this.texHeight, "TDR6");
        this.TDR6.setRotationPoint(0.0F, 0.0F, 7.3F);
        this.TDR6.setRotationAngle(-0.2182F, 0.0F, 0.0F);
        this.TDR6.addBox(96, 29, -0.8F, -0.8F, 0.1F, 1.6F, 1.6F, 9.4F, 0.0F, true);
        this.TENDRIL4 = new FloatModelPart(this.texWidth, this.texHeight, "TENDRIL4");
        this.TENDRIL4.setRotationPoint(2.25F, -22.25F, 3.5F);
        this.TENDRIL4.setRotationAngle(-0.6981F, 0.5236F, 0.0F);
        this.TENDRIL4.addBox(81, 44, -1.45F, -1.45F, 0.3F, 2.9F, 2.9F, 7.4F, 0.0F, false);
        this.TDR7 = new FloatModelPart(this.texWidth, this.texHeight, "TDR7");
        this.TDR7.setRotationPoint(0.05F, 0.05F, 7.5F);
        this.TDR7.setRotationAngle(-0.3054F, 0.0F, 0.0F);
        this.TDR7.addBox(59, 38, -1.2F, -1.2F, 0.1F, 2.4F, 2.4F, 7.4F, 0.0F, false);
        this.TDR8 = new FloatModelPart(this.texWidth, this.texHeight, "TDR8");
        this.TDR8.setRotationPoint(0.0F, 0.0F, 7.3F);
        this.TDR8.setRotationAngle(-0.2182F, 0.0F, 0.0F);
        this.TDR8.addBox(48, 42, -0.8F, -0.8F, 0.1F, 1.6F, 1.6F, 9.4F, 0.0F, false);
        this.leftLeg = new FloatModelPart(this.texWidth, this.texHeight, "leftLeg");
        this.leftLeg.setRotationPoint(2.0F, 12.0F, 0.0F);
        this.leftLeg.addBox(16, 40, -2.1F, -0.1F, -2.1F, 4.2F, 11.1F, 4.2F, 0.0F, false);
        this.leftLeg.addBox(76, 29, -2.2F, 10.0785F, -3.0892F, 4.4F, 2.0F, 5.3F, 0.0F, false);
        this.leftLeg.addBox(14, 29, 0.2F, 10.3785F, -4.2892F, 1.7F, 2.0F, 1.2F, 0.0F, false);
        this.leftLeg.addBox(28, 20, -1.9F, 10.1785F, -4.4892F, 1.7F, 2.2F, 1.4F, 0.0F, false);
        this.leftLeg.addBox(28, 23, -2.9F, 10.1785F, 0.2108F, 1.7F, 2.2F, 1.4F, 0.0F, false);
        this.B6_r1 = new FloatModelPart(this.texWidth, this.texHeight, "B6_r1");
        this.B6_r1.setRotationPoint(0.0F, 5.0419F, 4.9088F);
        this.B6_r1.setRotationAngle(-0.2618F, 0.0F, 0.0F);
        this.B6_r1.addBox(55, 27, -1.2F, 2.7F, -2.4F, 2.4F, 4.0F, 1.4F, 0.0F, false);
        this.B5_r3 = new FloatModelPart(this.texWidth, this.texHeight, "B5_r3");
        this.B5_r3.setRotationPoint(0.0F, 4.0F, -1.0F);
        this.B5_r3.setRotationAngle(-0.1745F, 0.0F, 0.0F);
        this.B5_r3.addBox(0, 42, -2.2F, -4.0F, -2.0F, 4.4F, 8.0F, 4.0F, 0.0F, false);
        this.rightLeg = new FloatModelPart(this.texWidth, this.texHeight, "rightLeg");
        this.rightLeg.setRotationPoint(-2.0F, 12.0F, 0.0F);
        this.rightLeg.addBox(108, 39, -2.1F, -0.1F, -2.1F, 4.2F, 11.1F, 4.2F, 0.0F, true);
        this.rightLeg.addBox(39, 41, -2.2F, 10.0785F, -3.0892F, 4.4F, 2.0F, 5.3F, 0.0F, true);
        this.rightLeg.addBox(62, 42, -1.9F, 10.3785F, -4.2892F, 1.7F, 2.0F, 1.2F, 0.0F, true);
        this.rightLeg.addBox(62, 39, 0.2F, 10.1785F, -4.4892F, 1.7F, 2.2F, 1.4F, 0.0F, true);
        this.rightLeg.addBox(56, 37, 1.2F, 10.1785F, 0.2108F, 1.7F, 2.2F, 1.4F, 0.0F, true);
        this.B7_r1 = new FloatModelPart(this.texWidth, this.texHeight, "B7_r1");
        this.B7_r1.setRotationPoint(0.0F, 5.0419F, 4.9088F);
        this.B7_r1.setRotationAngle(-0.2618F, 0.0F, 0.0F);
        this.B7_r1.addBox(71, 38, -1.2F, 2.7F, -2.4F, 2.4F, 4.0F, 1.4F, 0.0F, true);
        this.B6_r2 = new FloatModelPart(this.texWidth, this.texHeight, "B6_r2");
        this.B6_r2.setRotationPoint(0.0F, 4.0F, -1.0F);
        this.B6_r2.setRotationAngle(-0.1745F, 0.0F, 0.0F);
        this.B6_r2.addBox(92, 39, -2.2F, -4.0F, -2.0F, 4.4F, 8.0F, 4.0F, 0.0F, true);
        this.head.addChild(this.H4_r1);
        this.head.addChild(this.H3_r1);
        this.head.addChild(this.H5_r1);
        this.head.addChild(this.H3_r2);
        this.head.addChild(this.TENDRIL1);
        this.TENDRIL1.addChild(this.TDR1);
        this.TDR1.addChild(this.TDR2);
        this.head.addChild(this.TENDRIL2);
        this.TENDRIL2.addChild(this.TDR3);
        this.TDR3.addChild(this.TDR4);
        this.head.addChild(this.Teeth);
        this.Teeth.addChild(this.H4_r2);
        this.Teeth.addChild(this.H5_r2);
        this.Teeth.addChild(this.H6_r1);
        this.body.addChild(this.B5_r1);
        this.body.addChild(this.B5_r2);
        this.body.addChild(this.TENDRIL3);
        this.TENDRIL3.addChild(this.TDR5);
        this.TDR5.addChild(this.TDR6);
        this.body.addChild(this.TENDRIL4);
        this.TENDRIL4.addChild(this.TDR7);
        this.TDR7.addChild(this.TDR8);
        this.leftLeg.addChild(this.B6_r1);
        this.leftLeg.addChild(this.B5_r3);
        this.rightLeg.addChild(this.B7_r1);
        this.rightLeg.addChild(this.B6_r2);
        this.setVisibleForSlot((EntityEquipmentSlot)null);
    }

    public ModelMobilityArmor setVisibleForSlot(EntityEquipmentSlot slot) {
        this.head.showModel = slot == null || slot == EntityEquipmentSlot.HEAD;
        this.body.showModel = slot == null || slot == EntityEquipmentSlot.CHEST || slot == EntityEquipmentSlot.LEGS;
        this.rightArm.showModel = slot == null || slot == EntityEquipmentSlot.CHEST;
        this.leftArm.showModel = slot == null || slot == EntityEquipmentSlot.CHEST;
        this.rightLeg.showModel = slot == null || slot == EntityEquipmentSlot.LEGS || slot == EntityEquipmentSlot.FEET;
        this.leftLeg.showModel = slot == null || slot == EntityEquipmentSlot.LEGS || slot == EntityEquipmentSlot.FEET;
        return this;
    }

     @Override
     public void renderToBuffer(MatrixStack matrixStackIn, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
          if (!entityIn.func_82150_aj()) {
          this.renderingSneakingEntity = entityIn.func_70093_af();
          this.renderAgeInTicks = ageInTicks;
          this.syncBipedPose();
          this.beginMobilityRenderState();
          GL11.glPushMatrix();
          if (this.field_78117_n) {
          GL11.glTranslatef(0.0F, 0.2F, 0.0F);
          }
          this.head.render(scale);
          this.body.render(scale);
          this.rightArm.render(scale);
          this.leftArm.render(scale);
          this.rightLeg.render(scale);
          this.leftLeg.render(scale);
          GL11.glPopMatrix();
          this.endMobilityRenderState();
          }
     }

    public void renderFirstPersonArm(Entity entityIn, EnumHandSide side, float scale) {
        if (!entityIn.func_82150_aj()) {
            this.beginMobilityRenderState();
            FloatModelPart arm = side == EnumHandSide.RIGHT ? this.rightArm : this.leftArm;
            boolean oldShow = arm.showModel;
            float oldRotationPointX = arm.rotationPointX;
            float oldRotationPointY = arm.rotationPointY;
            float oldRotationPointZ = arm.rotationPointZ;
            float oldRotationX = arm.rotationX;
            float oldRotationY = arm.rotationY;
            float oldRotationZ = arm.rotationZ;
            float oldOffsetX = arm.offsetX;
            float oldOffsetY = arm.offsetY;
            float oldOffsetZ = arm.offsetZ;
            arm.showModel = true;
            arm.rotationPointX = side == EnumHandSide.RIGHT ? -5.0F : 5.0F;
            arm.rotationPointY = 2.0F;
            arm.rotationPointZ = 0.0F;
            arm.rotationX = 0.0F;
            arm.rotationY = 0.0F;
            arm.rotationZ = 0.0F;
            arm.offsetX = 0.0F;
            arm.offsetY = 0.0F;
            arm.offsetZ = 0.0F;
            arm.render(scale);
            arm.showModel = oldShow;
            arm.rotationPointX = oldRotationPointX;
            arm.rotationPointY = oldRotationPointY;
            arm.rotationPointZ = oldRotationPointZ;
            arm.rotationX = oldRotationX;
            arm.rotationY = oldRotationY;
            arm.rotationZ = oldRotationZ;
            arm.offsetX = oldOffsetX;
            arm.offsetY = oldOffsetY;
            arm.offsetZ = oldOffsetZ;
            this.endMobilityRenderState();
        }
    }

    private void beginMobilityRenderState() {
        Minecraft.func_71410_x().func_110434_K().func_110577_a(TEXTURE);
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        lastCullState = GL11.glIsEnabled(2884);
        lastAlphaState = GL11.glIsEnabled(3008);
        GL11.glDisable(2884);
        GL11.glEnable(3008);
        GL11.glAlphaFunc(516, 0.001F);
    }

    private void endMobilityRenderState() {
        if (lastCullState) {
            GL11.glEnable(2884);
        } else {
            GL11.glDisable(2884);
        }

        if (lastAlphaState) {
            GL11.glEnable(3008);
        } else {
            GL11.glDisable(3008);
        }

        GL11.glAlphaFunc(516, 0.1F);
    }

     @Override
     public void setupAnim(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
         this.animateTentacles(ageInTicks, limbSwing, limbSwingAmount);
     }

    private void animateTentacles(float ageInTicks, float limbSwing, float limbSwingAmount) {
        float move = MathHelper.clamp(limbSwingAmount, 0.0F, 1.0F);
        float idleSpeed = ageInTicks * 0.095F;
        float walkSpeed = limbSwing * 0.38F;
        float strength = 0.045F + move * 0.09F;
        float walkStrength = move * 0.075F;
        this.swayChain(this.TENDRIL1, this.TDR1, this.TDR2, idleSpeed, walkSpeed, strength, walkStrength, 0.0F, 1.0F);
        this.swayChain(this.TENDRIL2, this.TDR3, this.TDR4, idleSpeed, walkSpeed, strength, walkStrength, 1.6F, -1.0F);
        this.swayChain(this.TENDRIL3, this.TDR5, this.TDR6, idleSpeed, walkSpeed, strength * 1.25F, walkStrength * 1.15F, 3.1F, -1.0F);
        this.swayChain(this.TENDRIL4, this.TDR7, this.TDR8, idleSpeed, walkSpeed, strength * 1.25F, walkStrength * 1.15F, 4.7F, 1.0F);
    }

    private void swayChain(FloatModelPart base, FloatModelPart mid, FloatModelPart tip, float idleSpeed, float walkSpeed, float strength, float walkStrength, float phase, float side) {
        float idleA = MathHelper.sin(idleSpeed + phase);
        float idleB = MathHelper.sin(idleSpeed * 1.23F + phase + 0.85F);
        float idleC = MathHelper.sin(idleSpeed * 1.47F + phase + 1.7F);
        float walkA = MathHelper.sin(walkSpeed + phase) * walkStrength;
        base.rotationX = base.baseRotationX + idleB * strength * 0.55F + walkA * 0.45F;
        base.rotationY = base.baseRotationY + side * (idleA * strength * 0.95F + walkA * 0.65F);
        base.rotationZ = base.baseRotationZ + side * idleC * strength * 0.35F;
        mid.rotationX = mid.baseRotationX + idleB * strength * 1.05F + walkA * 0.75F;
        mid.rotationY = mid.baseRotationY + side * (idleC * strength * 1.15F + walkA * 0.85F);
        mid.rotationZ = mid.baseRotationZ + side * idleA * strength * 0.55F;
        tip.rotationX = tip.baseRotationX + idleC * strength * 1.65F + walkA;
        tip.rotationY = tip.baseRotationY + side * (idleB * strength * 1.45F + walkA);
        tip.rotationZ = tip.baseRotationZ + side * idleA * strength * 0.75F;
    }

    private void syncBipedPose() {
        this.copyPose(this.field_78116_c, this.head);
        this.copyPose(this.field_78115_e, this.body);
        this.copyPose(this.field_178723_h, this.rightArm);
        this.copyPose(this.field_178724_i, this.leftArm);
        this.copyPose(this.field_178721_j, this.rightLeg);
        this.copyPose(this.field_178722_k, this.leftLeg);
        this.head.showModel = this.field_78116_c.visible && this.head.showModel;
        this.body.showModel = this.field_78115_e.visible && this.body.showModel;
        this.rightArm.showModel = this.field_178723_h.visible && this.rightArm.showModel;
        this.leftArm.showModel = this.field_178724_i.visible && this.leftArm.showModel;
        this.rightLeg.showModel = this.field_178721_j.visible && this.rightLeg.showModel;
        this.leftLeg.showModel = this.field_178722_k.visible && this.leftLeg.showModel;
    }

    private void copyPose(ModelRenderer vanilla, FloatModelPart custom) {
        custom.rotationPointX = vanilla.x;
        custom.rotationPointY = vanilla.y;
        custom.rotationPointZ = vanilla.z;
        custom.rotationX = custom.baseRotationX + vanilla.xRot;
        custom.rotationY = custom.baseRotationY + vanilla.yRot;
        custom.rotationZ = custom.baseRotationZ + vanilla.zRot;
        custom.offsetX = vanilla.field_82906_o;
        custom.offsetY = vanilla.field_82908_p;
        custom.offsetZ = vanilla.field_82907_q;
    }

    private static final class FloatModelPart {
        private final int textureWidth;
        private final int textureHeight;
        private final String name;
        private final List<FloatBox> boxes;
        private final List<FloatModelPart> children;
        private float rotationPointX;
        private float rotationPointY;
        private float rotationPointZ;
        private float renderScaleX;
        private float renderScaleY;
        private float renderScaleZ;
        private float localOffsetX;
        private float localOffsetY;
        private float localOffsetZ;
        private float baseRotationX;
        private float baseRotationY;
        private float baseRotationZ;
        private float rotationX;
        private float rotationY;
        private float rotationZ;
        private float offsetX;
        private float offsetY;
        private float offsetZ;
        private boolean showModel;

        private void setRenderScale(float x, float y, float z) {
            this.renderScaleX = x;
            this.renderScaleY = y;
            this.renderScaleZ = z;
        }

        private FloatModelPart(int textureWidth, int textureHeight, String name) {
            this.boxes = new ArrayList();
            this.children = new ArrayList();
            this.renderScaleX = 1.0F;
            this.renderScaleY = 1.0F;
            this.renderScaleZ = 1.0F;
            this.showModel = true;
            this.textureWidth = textureWidth;
            this.textureHeight = textureHeight;
            this.name = name;
        }

        private void setRotationPoint(float x, float y, float z) {
            this.rotationPointX = x;
            this.rotationPointY = y;
            this.rotationPointZ = z;
        }

        private void setLocalOffset(float x, float y, float z) {
            this.localOffsetX = x;
            this.localOffsetY = y;
            this.localOffsetZ = z;
        }

        private void setRotationAngle(float x, float y, float z) {
            this.baseRotationX = x;
            this.baseRotationY = y;
            this.baseRotationZ = z;
            this.rotationX = x;
            this.rotationY = y;
            this.rotationZ = z;
        }

        private void addChild(FloatModelPart child) {
            this.children.add(child);
        }

        private void addBox(int texU, int texV, float x, float y, float z, float width, float height, float depth, float inflate, boolean mirror) {
            this.boxes.add(new FloatBox(texU, texV, x, y, z, width, height, depth, inflate, mirror, this.textureWidth, this.textureHeight));
        }

        private void render(float scale) {
            if (this.showModel) {
                GL11.glPushMatrix();
                if (this.offsetX != 0.0F || this.offsetY != 0.0F || this.offsetZ != 0.0F) {
                    GL11.glTranslatef(this.offsetX, this.offsetY, this.offsetZ);
                }

                GL11.glTranslatef(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
                if (this.rotationZ != 0.0F) {
                    GL11.glRotatef(this.rotationZ * (180F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                }

                if (this.rotationY != 0.0F) {
                    GL11.glRotatef(this.rotationY * (180F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                }

                if (this.rotationX != 0.0F) {
                    GL11.glRotatef(this.rotationX * (180F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                }

                if (this.renderScaleX != 1.0F || this.renderScaleY != 1.0F || this.renderScaleZ != 1.0F) {
                    GL11.glScalef(this.renderScaleX, this.renderScaleY, this.renderScaleZ);
                }

                if (this.localOffsetX != 0.0F || this.localOffsetY != 0.0F || this.localOffsetZ != 0.0F) {
                    GL11.glTranslatef(this.localOffsetX * scale, this.localOffsetY * scale, this.localOffsetZ * scale);
                }

                for(int i = 0; i < this.boxes.size(); ++i) {
                    ((FloatBox)this.boxes.get(i)).render(scale);
                }

                for(int i = 0; i < this.children.size(); ++i) {
                    ((FloatModelPart)this.children.get(i)).render(scale);
                }

                GL11.glPopMatrix();
            }
        }
    }

    private static final class FloatBox {
        private final int texU;
        private final int texV;
        private final float x1;
        private final float y1;
        private final float z1;
        private final float x2;
        private final float y2;
        private final float z2;
        private final float uvW;
        private final float uvH;
        private final float uvD;
        private final float textureWidth;
        private final float textureHeight;
        private final boolean mirror;

        private FloatBox(int texU, int texV, float x, float y, float z, float width, float height, float depth, float inflate, boolean mirror, int textureWidth, int textureHeight) {
            this.texU = texU;
            this.texV = texV;
            this.uvW = width + inflate * 2.0F;
            this.uvH = height + inflate * 2.0F;
            this.uvD = depth + inflate * 2.0F;
            this.textureWidth = (float)textureWidth;
            this.textureHeight = (float)textureHeight;
            this.mirror = mirror;
            float minX = x - inflate;
            float minY = y - inflate;
            float minZ = z - inflate;
            float maxX = x + width + inflate;
            float maxY = y + height + inflate;
            float maxZ = z + depth + inflate;
            if (mirror) {
                float oldMinX = minX;
                minX = maxX;
                maxX = oldMinX;
            }

            this.x1 = minX;
            this.y1 = minY;
            this.z1 = minZ;
            this.x2 = maxX;
            this.y2 = maxY;
            this.z2 = maxZ;
        }

        private void render(float scale) {
            float x1 = this.x1 * scale;
            float y1 = this.y1 * scale;
            float z1 = this.z1 * scale;
            float x2 = this.x2 * scale;
            float y2 = this.y2 * scale;
            float z2 = this.z2 * scale;
            GL11.glBegin(7);
            this.drawNorth(x1, y1, z1, x2, y2, z2);
            this.drawSouth(x1, y1, z1, x2, y2, z2);
            this.drawWest(x1, y1, z1, x2, y2, z2);
            this.drawEast(x1, y1, z1, x2, y2, z2);
            this.drawUp(x1, y1, z1, x2, y2, z2);
            this.drawDown(x1, y1, z1, x2, y2, z2);
            GL11.glEnd();
        }

        private void vertex(float x, float y, float z, float u, float v) {
            GL11.glTexCoord2f(u / this.textureWidth, v / this.textureHeight);
            GL11.glVertex3f(x, y, z);
        }

        private void drawNorth(float x1, float y1, float z1, float x2, float y2, float z2) {
            float u1 = (float)this.texU + this.uvD;
            float v1 = (float)this.texV + this.uvD;
            float u2 = u1 + this.uvW;
            float v2 = v1 + this.uvH;
            this.normal(0.0F, 0.0F, -1.0F);
            this.vertex(x2, y1, z1, u1, v1);
            this.vertex(x1, y1, z1, u2, v1);
            this.vertex(x1, y2, z1, u2, v2);
            this.vertex(x2, y2, z1, u1, v2);
        }

        private void drawSouth(float x1, float y1, float z1, float x2, float y2, float z2) {
            float u1 = (float)this.texU + this.uvD + this.uvW + this.uvD;
            float v1 = (float)this.texV + this.uvD;
            float u2 = u1 + this.uvW;
            float v2 = v1 + this.uvH;
            this.normal(0.0F, 0.0F, 1.0F);
            this.vertex(x1, y1, z2, u1, v1);
            this.vertex(x2, y1, z2, u2, v1);
            this.vertex(x2, y2, z2, u2, v2);
            this.vertex(x1, y2, z2, u1, v2);
        }

        private void drawWest(float x1, float y1, float z1, float x2, float y2, float z2) {
            float u1 = (float)this.texU;
            float v1 = (float)this.texV + this.uvD;
            float u2 = u1 + this.uvD;
            float v2 = v1 + this.uvH;
            this.normal(-1.0F, 0.0F, 0.0F);
            this.vertex(x1, y1, z1, u1, v1);
            this.vertex(x1, y1, z2, u2, v1);
            this.vertex(x1, y2, z2, u2, v2);
            this.vertex(x1, y2, z1, u1, v2);
        }

        private void drawEast(float x1, float y1, float z1, float x2, float y2, float z2) {
            float u1 = (float)this.texU + this.uvD + this.uvW;
            float v1 = (float)this.texV + this.uvD;
            float u2 = u1 + this.uvD;
            float v2 = v1 + this.uvH;
            this.normal(1.0F, 0.0F, 0.0F);
            this.vertex(x2, y1, z2, u1, v1);
            this.vertex(x2, y1, z1, u2, v1);
            this.vertex(x2, y2, z1, u2, v2);
            this.vertex(x2, y2, z2, u1, v2);
        }

        private void drawUp(float x1, float y1, float z1, float x2, float y2, float z2) {
            float u1 = (float)this.texU + this.uvD;
            float v1 = (float)this.texV;
            float u2 = u1 + this.uvW;
            float v2 = v1 + this.uvD;
            this.normal(0.0F, -1.0F, 0.0F);
            this.vertex(x1, y1, z2, u1, v1);
            this.vertex(x2, y1, z2, u2, v1);
            this.vertex(x2, y1, z1, u2, v2);
            this.vertex(x1, y1, z1, u1, v2);
        }

        private void drawDown(float x1, float y1, float z1, float x2, float y2, float z2) {
            float u1 = (float)this.texU + this.uvD + this.uvW;
            float v1 = (float)this.texV;
            float u2 = u1 + this.uvW;
            float v2 = v1 + this.uvD;
            this.normal(0.0F, 1.0F, 0.0F);
            this.vertex(x1, y2, z1, u1, v2);
            this.vertex(x2, y2, z1, u2, v2);
            this.vertex(x2, y2, z2, u2, v1);
            this.vertex(x1, y2, z2, u1, v1);
        }

        private void normal(float x, float y, float z) {
            if (this.mirror) {
                GL11.glNormal3f(-x, y, z);
            } else {
                GL11.glNormal3f(x, y, z);
            }

        }
    }
}
