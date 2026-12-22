package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemModule extends Item {
   private final Kind kind;

   public ItemModule(String name, Kind kind) {
      this.kind = kind;
      this.setRegistryName(name);
      this.stacksTo("srparasites." + name);
      this;
   }

   public ItemModule() {
      this.kind = ItemModule.Kind.INBORN;
   }

   public Kind getKind() {
      return this.kind;
   }

   public Kind getKind(ItemStack ignored) {
      return this.kind;
   }

   public void func_150895_a(ItemGroup tab, NonNullList<ItemStack> items) {
      if (this.func_194125_a(tab)) {
         items.add(new ItemStack(this));
      }

   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      if (this.getRegistryName() != null) {
         String key = "tooltip." + this.getRegistryName().getPath();
         String translated = I18n.get(key, new Object[0]);
         if (!translated.equals(key) && !translated.isEmpty()) {
            if (translated.contains("\\n")) {
               for(String line : translated.split("\\\\n")) {
                  tooltip.add(line);
               }
            } else {
               tooltip.add(translated);
            }
         }

         tooltip.add(I18n.get("tooltip.module.profile", new Object[]{this.kind.name()}));
      }
   }

   public static enum Kind {
      INBORN,
      ASSIMILATED,
      HIJACKED,
      FERAL,
      CRUDE,
      PRIMITIVE,
      ADAPTED,
      NEXUS,
      DETERRENT,
      PURE,
      PREEMINENT,
      ANCIENT,
      DESMOID,
      ESCHAR,
      RESISTANCE,
      IDEAL,
      ORIGIN,
      ASSIMARA,
      DERIVED,
      VECTORS,
      PHASE,
      DISLODGEMENT;
   }
}
