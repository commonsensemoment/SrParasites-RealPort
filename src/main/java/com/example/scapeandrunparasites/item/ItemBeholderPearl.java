package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemBeholderPearl extends Item {
   private static final ResourceLocation ID_SIM = new ResourceLocation("srparasites", "sim_enderman");
   private static final ResourceLocation ID_SIM_HEAD = new ResourceLocation("srparasites", "sim_endermanhead");
   private static final ResourceLocation ID_FERAL = new ResourceLocation("srparasites", "fer_enderman");
   private static final ResourceLocation ID_ASSIMARA = new ResourceLocation("srparasites", "mar_enderman");
   private static final ResourceLocation KEY_PEARL_STATE = new ResourceLocation("srparasites", "pearl_state");
   private static final double SCAN_RADIUS = (double)100.0F;
   private static final int UPDATE_INTERVAL = 6;
   private static final Map<Integer, Cache> CACHE = new HashMap();

   public ItemBeholderPearl() {
      this.setRegistryName("srparasites", "pearl");
      this.stacksTo("srparasites.pearl");
      this;
      this.func_185043_a(KEY_PEARL_STATE, (stack, worldIn, entityIn) -> {
         if (worldIn != null && entityIn != null) {
            boolean holding = !entityIn.getMainHandItem().isEmpty() && entityIn.getMainHandItem().getItem() == this || !entityIn.getOffhandItem().isEmpty() && entityIn.getOffhandItem().getItem() == this;
            if (!holding) {
               CACHE.remove(entityIn.getId());
               return 0.0F;
            } else {
               long now = worldIn.getGameTime();
               Cache c = (Cache)CACHE.get(entityIn.getId());
               if (c == null) {
                  c = new Cache();
                  CACHE.put(entityIn.getId(), c);
               }

               c.lastAccessTick = now;
               if (now < c.nextScanTick) {
                  return c.lastVal;
               } else {
                  c.nextScanTick = now + 6L;
                  if ((now & 255L) == 0L) {
                     long cutoff = now - 600L;
                     CACHE.entrySet().removeIf((ex) -> ((Cache)ex.getValue()).lastAccessTick < cutoff);
                  }

                  double R = (double)100.0F;
                  AxisAlignedBB box = new AxisAlignedBB(entityIn.getX() - (double)100.0F, entityIn.getY() - (double)100.0F, entityIn.getZ() - (double)100.0F, entityIn.getX() + (double)100.0F, entityIn.getY() + (double)100.0F, entityIn.getZ() + (double)100.0F);
                  List<Entity> matches = worldIn.getEntitiesOfClass(Entity.class, box, (ex) -> {
                     if (ex != null && !ex.removed && ex != entityIn) {
                        ResourceLocation id = EntityList.getType(ex);
                        return id != null && (id.equals(ID_ASSIMARA) || id.equals(ID_FERAL) || id.equals(ID_SIM) || id.equals(ID_SIM_HEAD));
                     } else {
                        return false;
                     }
                  });
                  int tier = 0;
                  double nearestSq = Double.POSITIVE_INFINITY;

                  for(Entity e : matches) {
                     ResourceLocation id = EntityList.getType(e);
                     if (id != null) {
                        int candidate = id.equals(ID_ASSIMARA) ? 3 : (id.equals(ID_FERAL) ? 2 : (!id.equals(ID_SIM) && !id.equals(ID_SIM_HEAD) ? 0 : 1));
                        if (candidate != 0) {
                           double d2 = e.distanceToSqr(entityIn);
                           if (candidate > tier || candidate == tier && d2 < nearestSq) {
                              tier = candidate;
                              nearestSq = d2;
                              if (candidate == 3) {
                                 break;
                              }
                           }
                        }
                     }
                  }

                  float out;
                  if (tier == 0) {
                     out = 0.0F;
                  } else {
                     double dist = Math.sqrt(nearestSq);
                     float proximity = (float)Math.max((double)0.0F, Math.min((double)1.0F, ((double)100.0F - dist) / (double)100.0F));
                     long t = now + (long)entityIn.tickCount;
                     float freq = 1.5F + 1.0F * (float)tier + 4.0F * proximity;
                     float omega = (float)((double)freq * (double)2.0F * Math.PI / (double)20.0F);
                     float osc = (float)Math.sin((double)((float)t * omega));
                     float amp = 0.12F + 0.15F * (float)tier + 0.25F * proximity;
                     float base = (float)tier;
                     float val = base + 0.1F + amp * osc;
                     val = Math.max(base + 0.05F, Math.min(base + 0.45F, val));
                     out = val;
                  }

                  c.lastVal = out;
                  return out;
               }
            }
         } else {
            return 0.0F;
         }
      });
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      tooltip.add(TextFormatting.GRAY + I18n.get("tooltip.srparasites.pearl.desc", new Object[0]));
      tooltip.add("");
      tooltip.add(TextFormatting.LIGHT_PURPLE + I18n.get("tooltip.srparasites.pearl.assimilated", new Object[0]));
      tooltip.add(TextFormatting.RED + I18n.get("tooltip.srparasites.pearl.feral", new Object[0]));
      tooltip.add(TextFormatting.BLUE + I18n.get("tooltip.srparasites.pearl.assimara", new Object[0]));
   }

   private static final class Cache {
      long nextScanTick;
      long lastAccessTick;
      float lastVal;

      private Cache() {
      }
   }
}
