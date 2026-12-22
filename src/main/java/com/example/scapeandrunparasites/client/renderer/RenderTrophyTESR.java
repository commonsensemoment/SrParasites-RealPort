package com.example.scapeandrunparasites.client.renderer;

import com.example.scapeandrunparasites.block.BlockEntityTrophy;
import com.example.scapeandrunparasites.entity.tile.TileEntityTrophy;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class RenderTrophyTESR extends TileEntitySpecialRenderer<TileEntityTrophy> {
   public void render(TileEntityTrophy te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
      World world = te.func_145831_w();
      if (world != null) {
         BlockPos pos = te.getBlockPos();
         BlockState state = world.getBlockState(pos);
         if (state.getBlock() instanceof BlockEntityTrophy) {
            BlockEntityTrophy trophy = (BlockEntityTrophy)state.getBlock();
            Entity entity = this.getOrCreateEntity(te, trophy.getMobId());
            if (entity != null) {
               entity.func_174810_b(true);
               entity.setNoGravity(true);
               if (!trophy.isAnimate()) {
                  entity.tickCount = 0;
               } else {
                  long t = Minecraft.getInstance().level.getGameTime();
                  entity.tickCount = (int)(t % 100000L);
               }

               float yaw = Minecraft.getInstance().player != null ? Minecraft.getInstance().player.yRot : 0.0F;
               entity.yRot = -yaw;
               entity.yRotO = -yaw;
               RenderSystem.pushMatrix();
               RenderSystem.translatef((float)x + 0.5F, (float)y + 1.0F + trophy.getYOffset(), (float)z + 0.5F);
               float s = trophy.getScale();
               RenderSystem.scalef(s, s, s);
               if (trophy.getTextureMode() == BlockEntityTrophy.TrophyTextureMode.STONE) {
                  RenderSystem.color4f(0.75F, 0.75F, 0.75F, 1.0F);
               } else {
                  RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
               }

               Minecraft.getInstance().func_175598_ae().func_188391_a(entity, (double)0.0F, (double)0.0F, (double)0.0F, 0.0F, partialTicks, false);
               RenderSystem.popMatrix();
            }
         }
      }
   }

   private Entity getOrCreateEntity(TileEntityTrophy te, ResourceLocation mobId) {
      if (te.cachedRenderEntity != null) {
         return te.cachedRenderEntity;
      } else {
         World w = Minecraft.getInstance().level;
         if (w == null) {
            return null;
         } else {
            Entity e = EntityList.create(mobId, w);
            if (e == null) {
               return null;
            } else {
               if (e instanceof MobEntity) {
                  ((MobEntity)e).func_94061_f(true);
               }

               te.cachedRenderEntity = e;
               return e;
            }
         }
      }
   }
}
