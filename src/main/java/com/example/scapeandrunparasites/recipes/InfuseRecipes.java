package com.example.scapeandrunparasites.recipes;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.item.ItemStack;

public class InfuseRecipes {
   private static final InfuseRecipes INSTANCE = new InfuseRecipes();
   private final Map<Key, ItemStack> map = new HashMap();

   public static InfuseRecipes instance() {
      return INSTANCE;
   }

   public void add(ItemStack base, ItemStack reagent, ItemStack result) {
      this.map.put(new Key(base, reagent), result);
   }

   public ItemStack getResult(ItemStack base, ItemStack reagent) {
      for(Map.Entry<Key, ItemStack> e : this.map.entrySet()) {
         Key k = (Key)e.getKey();
         if (ItemStack.isSame(k.a, base) && ItemStack.isSame(k.b, reagent)) {
            return (ItemStack)e.getValue();
         }
      }

      return ItemStack.EMPTY;
   }

   private static class Key {
      private final ItemStack a;
      private final ItemStack b;

      Key(ItemStack a, ItemStack b) {
         this.a = a;
         this.b = b;
      }

      public boolean equals(Object o) {
         if (!(o instanceof Key)) {
            return false;
         } else {
            Key k = (Key)o;
            return ItemStack.isSame(this.a, k.a) && ItemStack.isSame(this.b, k.b);
         }
      }

      public int hashCode() {
         return (this.a.getItem().hashCode() * 31 + this.b.getItem().hashCode()) * 31 + this.a.getDamageValue() * 7 + this.b.getDamageValue();
      }
   }
}
