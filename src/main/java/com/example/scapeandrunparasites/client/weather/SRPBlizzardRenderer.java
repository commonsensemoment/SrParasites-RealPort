package com.example.scapeandrunparasites.client.weather;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public final class SRPBlizzardRenderer {
   private static final ResourceLocation SNOW_TEXTURE = new ResourceLocation("textures/environment/snow.png");

   private SRPBlizzardRenderer() {
   }

   public static void render(Minecraft mc, float partialTicks, float intensity) {
      if (mc.level != null) {
         Entity camera = mc.getCameraEntity();
         if (camera != null) {
            intensity = MathHelper.clamp(intensity, 0.0F, 1.0F);
            if (!(intensity <= 0.001F)) {
               double cameraX = camera.xOld + (camera.getX() - camera.xOld) * (double)partialTicks;
               double cameraY = camera.yOld + (camera.getY() - camera.yOld) * (double)partialTicks;
               double cameraZ = camera.zOld + (camera.getZ() - camera.zOld) * (double)partialTicks;
               float cameraYaw = camera.yRotO + MathHelper.wrapDegrees(camera.yRot - camera.yRotO) * partialTicks;
               double cameraYawRadians = Math.toRadians((double)cameraYaw);
               double cameraRightX = Math.cos(cameraYawRadians);
               double cameraRightZ = Math.sin(cameraYawRadians);
               float blackBlend = SRPBlizzardDirectionClient.getBlackBlend(partialTicks);
               double time = (double)((float)mc.level.getGameTime() + partialTicks);
               int radius = 8 + MathHelper.floor(intensity * 6.0F);
               int minX = MathHelper.floor(cameraX) - radius;
               int maxX = MathHelper.floor(cameraX) + radius;
               int minZ = MathHelper.floor(cameraZ) - radius;
               int maxZ = MathHelper.floor(cameraZ) + radius;
               double windAngle = time * 0.0012 + Math.sin(time * 3.7E-4) * 0.45;
               double gust = 0.72 + Math.sin(time * 0.065) * 0.18 + Math.sin(time * 0.017) * 0.1;
               double windStrength = (0.8 + (double)intensity * 2.2) * gust;
               double windX = Math.cos(windAngle) * windStrength;
               double windZ = Math.sin(windAngle) * windStrength;
               mc.getInstance().bind(SNOW_TEXTURE);
               RenderSystem.enableDepthTest();
               RenderSystem.depthFunc(515);
               RenderSystem.disableCull();
               RenderSystem.disableLighting();
               RenderSystem.enableBlend();
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
               RenderSystem.alphaFunc(516, 0.05F);
               RenderSystem.depthMask(false);
               Tessellator tessellator = Tessellator.last();
               BufferBuilder buffer = tessellator.getBuilder();
               buffer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
               float daylight = mc.level.func_72971_b(partialTicks);
               float brightness = 0.86F + daylight * 0.14F;
               int minRenderY = MathHelper.floor(cameraY) - 10;
               int maxRenderY = MathHelper.floor(cameraY) + 14;
               double snowTime = SRPBlizzardDirectionClient.getMotionPhase(partialTicks);

               for(int x = minX; x <= maxX; ++x) {
                  for(int z = minZ; z <= maxZ; ++z) {
                     double dx = (double)x + (double)0.5F - cameraX;
                     double dz = (double)z + (double)0.5F - cameraZ;
                     double distance = Math.sqrt(dx * dx + dz * dz);
                     if (!(distance > (double)radius)) {
                        BlockPos precipitationPos = mc.level.func_175725_q(new BlockPos(x, 0, z));
                        int groundY = precipitationPos.getY();
                        int startY = Math.max(groundY, minRenderY);
                        if (startY < maxRenderY) {
                           float distanceFade = 1.0F - MathHelper.clamp((float)(distance / (double)radius), 0.0F, 1.0F);
                           int laneCount = intensity > 0.7F ? 3 : 2;

                           for(int lane = 0; lane < laneCount; ++lane) {
                              float randomA = hash01(x, z, lane * 11);
                              float randomB = hash01(x, z, lane * 11 + 1);
                              float randomC = hash01(x, z, lane * 11 + 2);
                              float randomD = hash01(x, z, lane * 11 + 3);
                              float randomE = hash01(x, z, lane * 11 + 4);
                              float randomF = hash01(x, z, lane * 11 + 5);
                              int baseSpacing = intensity > 0.55F ? 1 : 2;
                              int laneSpacing = baseSpacing + (randomD > 0.82F ? 1 : 0);
                              int phase = MathHelper.floor(randomC * (float)(laneSpacing + 1));

                              for(int y = startY + phase; y < maxRenderY; y += laneSpacing) {
                                 if (!(randomF > 0.84F)) {
                                    double segmentHeight = 1.8 + (double)randomD * 2.1;
                                    double fallValue = snowTime * (0.16 + (double)intensity * 0.18) + (double)randomC * (double)37.0F + (double)lane * 1.73;
                                    double fall = positiveModulo(fallValue, (double)laneSpacing + 0.35);
                                    double yJitter = ((double)randomE - (double)0.5F) * 0.9;
                                    double bottomWorldY = (double)y + yJitter - fall;
                                    double topWorldY = bottomWorldY + segmentHeight;
                                    double windPhase = time * 0.045 + (double)y * 0.13 + (double)randomA * (double)8.0F + (double)lane * 0.91;
                                    double sideways = Math.sin(windPhase) * 0.14 * (double)intensity;
                                    double perpendicularWindX = -windZ;
                                    double perpendicularWindZ = windX;
                                    double perpendicularLength = Math.sqrt(perpendicularWindX * perpendicularWindX + windX * windX);
                                    if (perpendicularLength > 0.001) {
                                       perpendicularWindX /= perpendicularLength;
                                       perpendicularWindZ = windX / perpendicularLength;
                                    }

                                    double jitterX = ((double)randomA - (double)0.5F) * 0.92 + perpendicularWindX * sideways + (double)lane * perpendicularWindX * 0.22;
                                    double jitterZ = ((double)randomB - (double)0.5F) * 0.92 + perpendicularWindZ * sideways + (double)lane * perpendicularWindZ * 0.22;
                                    double baseX = (double)x + (double)0.5F + jitterX;
                                    double baseZ = (double)z + (double)0.5F + jitterZ;
                                    double streakX = -windX * (0.16 + (double)intensity * 0.24);
                                    double streakZ = -windZ * (0.16 + (double)intensity * 0.24);
                                    double endWorldX = baseX + streakX;
                                    double endWorldZ = baseZ + streakZ;
                                    double baseSurfaceY = getPrecipitationSurfaceY(mc, baseX, baseZ);
                                    double endSurfaceY = getPrecipitationSurfaceY(mc, endWorldX, endWorldZ);
                                    double surfaceY = Math.max(baseSurfaceY, endSurfaceY);
                                    if (!(topWorldY <= surfaceY + 0.02)) {
                                       if (bottomWorldY < surfaceY + 0.02) {
                                          bottomWorldY = surfaceY + 0.02;
                                       }

                                       double var10000 = baseX + streakX * (double)0.5F;
                                       double middleY = (bottomWorldY + topWorldY) * (double)0.5F;
                                       var10000 = baseZ + streakZ * (double)0.5F;
                                       double halfWidth = 0.11 + (double)randomB * 0.12 + (double)intensity * 0.03;
                                       double widthX = cameraRightX * halfWidth;
                                       double widthZ = cameraRightZ * halfWidth;
                                       float alpha = intensity * (0.34F + distanceFade * 0.58F) * (0.74F + randomA * 0.26F);
                                       alpha = Math.min(alpha, 0.96F);
                                       if (distance < (double)2.0F) {
                                          alpha *= 0.92F;
                                       }

                                       double x1 = baseX - cameraX;
                                       double z1 = baseZ - cameraZ;
                                       double x2 = endWorldX - cameraX;
                                       double z2 = endWorldZ - cameraZ;
                                       double y1 = bottomWorldY - cameraY;
                                       double y2 = topWorldY - cameraY;
                                       double textureOffset = time * 0.09 + (double)randomC * (double)8.0F + (double)lane * 0.37;
                                       addQuad(buffer, x1, y1, z1, x2, y2, z2, widthX, widthZ, textureOffset, brightness, blackBlend, alpha);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               tessellator.end();
               RenderSystem.depthMask(true);
               RenderSystem.disableBlend();
               RenderSystem.enableLighting();
               RenderSystem.enableCull();
               RenderSystem.alphaFunc(516, 0.1F);
               RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            }
         }
      }
   }

   private static double positiveModulo(double value, double modulus) {
      return value - Math.floor(value / modulus) * modulus;
   }

   private static void addQuad(BufferBuilder buffer, double x1, double y1, double z1, double x2, double y2, double z2, double widthX, double widthZ, double textureOffset, float brightness, float blackBlend, float alpha) {
      float color = brightness * (1.0F - blackBlend);
      buffer.vertex(x1 - widthX, y1, z1 - widthZ).uv((double)0.0F, textureOffset).color(color, color, color, alpha).endVertex();
      buffer.vertex(x1 + widthX, y1, z1 + widthZ).uv((double)1.0F, textureOffset).color(color, color, color, alpha).endVertex();
      buffer.vertex(x2 + widthX, y2, z2 + widthZ).uv((double)1.0F, textureOffset + (double)1.0F).color(color, color, color, alpha).endVertex();
      buffer.vertex(x2 - widthX, y2, z2 - widthZ).uv((double)0.0F, textureOffset + (double)1.0F).color(color, color, color, alpha).endVertex();
   }

   private static double getPrecipitationSurfaceY(Minecraft mc, double x, double z) {
      BlockPos column = new BlockPos(MathHelper.floor(x), 0, MathHelper.floor(z));
      return (double)mc.level.func_175725_q(column).getY();
   }

   private static float hash01(int x, int z, int salt) {
      long value = (long)x * 341873128712L + (long)z * 132897987541L + (long)salt * 42317861L;
      value ^= value >>> 13;
      value *= 1274126177L;
      value ^= value >>> 16;
      return (float)(value & 16777215L) / 1.6777215E7F;
   }
}
