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

public class ItemCompass extends Item {

    public ItemCompass(String name, int type) {
        super(new Item.Properties()
                .stacksTo(1)
                .tab(SRPMain.SRP_CREATIVETAB));
    }

   public void inventoryTick(ItemStack stack, World worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
      if (!worldIn.isClientSide && entityIn.tickCount % 20 == 0) {
         SRPWorldData aaa = SRPWorldData.get(worldIn);
         BlockPos posss = this.getOrigin(entityIn, worldIn);
         if (posss != null) {
            SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketCompass(posss.getX(), posss.getY(), posss.getZ(), this.type));
         } else {
            SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketCompass(worldIn.random.nextInt(), worldIn.random.nextInt(), worldIn.random.nextInt(), this.type));
         }
      }

   }

   public abstract BlockPos getOrigin(Entity var1, World var2);

   public abstract BlockPos getOri();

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
                return ItemCompass.orig == null
                        ? world.random.nextDouble()
                        : Math.atan2((double) ItemCompass.orig.getZ() - en.getZ(),
                        (double) ItemCompass.orig.getX() - en.getX());
            }
        });
    }
   protected byte type;

   public ItemCompass(String n, int t) {
      this.setRegistryName(n);
      this.stacksTo("srparasites." + n);
      this;
      this.type = (byte)t;
      this.func_185043_a(new ResourceLocation("angle"), new IItemPropertyGetter() {
         @OnlyIn(Dist.CLIENT)
         double rotation;
         @OnlyIn(Dist.CLIENT)
         double rota;
         @OnlyIn(Dist.CLIENT)
         long lastUpdateTick;

         @OnlyIn(Dist.CLIENT)
         public float call(ItemStack stack, @Nullable World worldIn, @Nullable LivingEntity entityIn) {
            if (entityIn == null && !stack.isFramed()) {
               return 0.0F;
            } else {
               boolean flag = entityIn != null;
               Entity entity = (Entity)(flag ? entityIn : stack.getFrame());
               if (worldIn == null) {
                  worldIn = entity.level;
               }

               double d0;
               if (worldIn.dimensionType().natural()) {
                  double d1 = flag ? (double)entity.yRot : this.getFrameRotation((ItemFrameEntity)entity);
                  d1 = MathHelper.positiveModulo(d1 / (double)360.0F, (double)1.0F);
                  double d2 = this.getSpawnToAngle(worldIn, entity) / (Math.PI * 2D);
                  d0 = (double)0.5F - (d1 - (double)0.25F - d2);
               } else {
                  d0 = Math.random();
               }

               if (flag) {
                  d0 = this.wobble(worldIn, d0);
               }

               return MathHelper.positiveModulo((float)d0, 1.0F);
            }
         }

         @OnlyIn(Dist.CLIENT)
         private double wobble(World worldIn, double ddd) {
            if (worldIn.getGameTime() != this.lastUpdateTick) {
               this.lastUpdateTick = worldIn.getGameTime();
               double d0 = ddd - this.rotation;
               d0 = MathHelper.positiveModulo(d0 + (double)0.5F, (double)1.0F) - (double)0.5F;
               this.rota += d0 * 0.1;
               this.rota *= 0.8;
               this.rotation = MathHelper.positiveModulo(this.rotation + this.rota, (double)1.0F);
            }

            return this.rotation;
         }

         @OnlyIn(Dist.CLIENT)
         private double getFrameRotation(ItemFrameEntity en) {
            return (double)MathHelper.wrapDegrees(180 + en.field_174860_b.get2DDataValue() * 90);
         }

         @OnlyIn(Dist.CLIENT)
         private double getSpawnToAngle(World world, Entity en) {
            return ItemCompass.this.getOri() == null ? world.random.nextDouble() : Math.atan2((double)ItemCompass.this.getOri().getZ() - en.getZ(), (double)ItemCompass.this.getOri().getX() - en.getX());
         }
      });
   }
}
