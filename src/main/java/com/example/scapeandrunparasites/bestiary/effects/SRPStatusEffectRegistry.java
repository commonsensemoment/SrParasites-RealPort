package com.example.scapeandrunparasites.bestiary.effects;

import com.example.scapeandrunparasites.init.SRPPotions;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.potion.Effect;
import net.minecraft.util.ResourceLocation;

public final class SRPStatusEffectRegistry {
   private static final List<Entry> ENTRIES = new ArrayList();
   private static boolean built = false;

   private SRPStatusEffectRegistry() {
   }

   public static List<Entry> all() {
      if (!built) {
         build();
      }

      return ENTRIES;
   }

   private static void build() {
      built = true;
      ENTRIES.clear();

      try {
         for(Field f : SRPPotions.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Effect.class.isAssignableFrom(f.getType())) {
               f.setAccessible(true);
               Object o = f.get((Object)null);
               if (o instanceof Effect) {
                  Effect p = (Effect)o;
                  ResourceLocation rl = p.getRegistryName();
                  if (rl != null && "srparasites".equals(rl.getNamespace())) {
                     ENTRIES.add(new Entry(rl.getPath(), p));
                  }
               }
            }
         }
      } catch (Throwable var7) {
      }

      ENTRIES.sort(Comparator.comparing((a) -> a.id));
   }

   public static final class Entry {
      public final String id;
      public final Effect potion;

      public Entry(String id, Effect potion) {
         this.id = id;
         this.potion = potion;
      }
   }
}
