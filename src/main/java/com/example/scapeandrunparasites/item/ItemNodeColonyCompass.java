package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.network.SRPPacketCompass;
import com.example.scapeandrunparasites.world.SRPWorldData;
import javax.annotation.Nullable;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ItemFrameEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.Item;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.PacketDistributor;

public class ItemNodeColonyCompass extends Item {
    public static BlockPos orig;

    public ItemNodeColonyCompass(String name, int type) {
        super(new Item.Properties()
                .stacksTo(1)
                .tab(SRPMain.SRP_CREATIVETAB));
    }

    @Override
    public void inventoryTick(ItemStack stack, World worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
        if (!worldIn.isClientSide && entityIn.tickCount % 20 == 0 && entityIn instanceof ServerPlayerEntity) {
            BlockPos nearest = SRPWorldData.get(worldIn).nearestHeartAgePosition(entityIn.blockPosition(), 0);
            BlockPos target = nearest != null ? nearest : BlockPos.ZERO;
            SRPMain.NETWORK.send(
                    PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity) entityIn),
                    new SRPPacketCompass(target.getX(), target.getY(), target.getZ())
            );
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static void registerClientProperties() {
        ItemModelsProperties.register(SRPItems.biomeCompass.get(), new ResourceLocation("angle"), new IItemPropertyGetter() {
            double rotation;
            double rota;
            long lastUpdateTick;

            @Override
            public float call(ItemStack stack, @Nullable ClientWorld worldIn, @Nullable LivingEntity entityIn) {
                if (entityIn == null && !stack.isFramed()) {
                    return 0.0F;
                }
                boolean flag = entityIn != null;
                Entity entity = flag ? entityIn : stack.getFrame();
                if (entity == null) return 0.0F;

                World world = worldIn != null ? worldIn : entity.level;
                double d0;
                if (world.dimensionType().natural()) {
                    double d1 = flag ? (double) entity.yRot : this.getFrameRotation((ItemFrameEntity) entity);
                    d1 = MathHelper.positiveModulo(d1 / 360.0D, 1.0D);
                    double d2 = this.getSpawnToAngle(world, entity) / (Math.PI * 2D);
                    d0 = 0.5D - (d1 - 0.25D - d2);
                } else {
                    d0 = Math.random();
                }

                if (flag) {
                    d0 = this.wobble(world, d0);
                }

                return MathHelper.positiveModulo((float) d0, 1.0F);
            }

            private double wobble(World worldIn, double target) {
                if (worldIn.getGameTime() != this.lastUpdateTick) {
                    this.lastUpdateTick = worldIn.getGameTime();
                    double d0 = target - this.rotation;
                    d0 = MathHelper.positiveModulo(d0 + 0.5D, 1.0D) - 0.5D;
                    this.rota += d0 * 0.1D;
                    this.rota *= 0.8D;
                    this.rotation = MathHelper.positiveModulo(this.rotation + this.rota, 1.0D);
                }
                return this.rotation;
            }

            private double getFrameRotation(ItemFrameEntity frame) {
                return (double) MathHelper.wrapDegrees(180 + frame.getDirection().get2DDataValue() * 90);
            }

            private double getSpawnToAngle(World world, Entity en) {
                return ItemNodeColonyCompass.orig == null
                        ? world.random.nextDouble()
                        : Math.atan2((double) ItemNodeColonyCompass.orig.getZ() - en.getZ(),
                        (double) ItemNodeColonyCompass.orig.getX() - en.getX());
            }
        });
    }
}
