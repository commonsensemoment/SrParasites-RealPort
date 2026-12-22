package com.example.scapeandrunparasites.bestiary.cap;

import com.example.scapeandrunparasites.bestiary.ParasiteTier;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.util.ResourceLocation;

public class BestiaryProgress implements IBestiaryProgress {
   private final Map<String, Integer> kills = new HashMap();
   private final Set<String> seenMobs = new HashSet();
   private final Set<String> seenTiers = new HashSet();
   private float damageToParasites = 0.0F;
   private float damageFromParasites = 0.0F;
   private int deathsByParasites = 0;
   private final Set<String> seenBlocks = new HashSet();
   private final Set<String> seenCelestials = new HashSet();
   private final Set<String> seenEffects = new HashSet();
   private boolean unlockedProgressPhase = false;
   private boolean unlockedProgressUD = false;

   public void clearStatsPageData() {
      this.kills.clear();
      this.damageToParasites = 0.0F;
      this.damageFromParasites = 0.0F;
      this.deathsByParasites = 0;
   }

   public int getKills(String mobId) {
      return (Integer)this.kills.getOrDefault(mobId, 0);
   }

   public void addKill(String mobId, int amount) {
      if (amount > 0) {
         this.kills.merge(mobId, amount, Integer::sum);
         this.seenMobs.add(mobId);
      }
   }

   public void copyCombatStatsFrom(IBestiaryProgress other) {
      if (other != null) {
         this.damageToParasites = other.getDamageToParasites();
         this.damageFromParasites = other.getDamageFromParasites();
         this.deathsByParasites = other.getDeathsByParasites();
      }
   }

   public boolean isMobSeen(String mobId) {
      return this.seenMobs.contains(mobId);
   }

   public void markMobSeen(String mobId) {
      if (mobId != null) {
         this.seenMobs.add(mobId);
      }

   }

   public boolean isTierSeen(ParasiteTier tier) {
      return this.seenTiers.contains(tier.name());
   }

   public void markTierSeen(ParasiteTier tier) {
      if (tier != null) {
         this.seenTiers.add(tier.name());
      }

   }

   public boolean hasSeenCelestial(String id) {
      return id != null && this.seenCelestials.contains(id);
   }

   public void markCelestialSeen(String id) {
      if (id != null) {
         this.seenCelestials.add(id);
      }

   }

   public void unlockAll() {
      for(ParasiteTier t : ParasiteTier.values()) {
         this.seenTiers.add(t.name());
      }

   }

   public boolean hasSeenBlock(ResourceLocation id) {
      return id != null && this.seenBlocks.contains(id.toString());
   }

   public void markBlockSeen(ResourceLocation id) {
      if (id != null) {
         this.seenBlocks.add(id.toString());
      }

   }

   public Set<String> getSeenBlocks() {
      return this.seenBlocks;
   }

   public void setSeenBlocks(Set<String> ids) {
      this.seenBlocks.clear();
      if (ids != null) {
         this.seenBlocks.addAll(ids);
      }

   }

   public Set<String> getSeenCelestials() {
      return this.seenCelestials;
   }

   public boolean hasSeenEffect(String id) {
      return id != null && this.seenEffects.contains(id);
   }

   public void markEffectSeen(String id) {
      if (id != null) {
         this.seenEffects.add(id);
      }

   }

   public Set<String> getSeenEffects() {
      return this.seenEffects;
   }

   public float getDamageToParasites() {
      return this.damageToParasites;
   }

   public float getDamageFromParasites() {
      return this.damageFromParasites;
   }

   public int getDeathsByParasites() {
      return this.deathsByParasites;
   }

   public boolean hasUnlockedProgressPhase() {
      return this.unlockedProgressPhase;
   }

   public boolean hasUnlockedProgressUD() {
      return this.unlockedProgressUD;
   }

   public void setUnlockedProgressPhase(boolean value) {
      this.unlockedProgressPhase = value;
   }

   public void setUnlockedProgressUD(boolean value) {
      this.unlockedProgressUD = value;
   }

   public void addDamageToParasites(float amount) {
      if (amount > 0.0F) {
         this.damageToParasites += amount;
      }

   }

   public void addDamageFromParasites(float amount) {
      if (amount > 0.0F) {
         this.damageFromParasites += amount;
      }

   }

   public void addDeathsByParasites(int amount) {
      if (amount > 0) {
         this.deathsByParasites += amount;
      }

   }

   public void setDamageToParasites(float amount) {
      this.damageToParasites = Math.max(0.0F, amount);
   }

   public void setDamageFromParasites(float amount) {
      this.damageFromParasites = Math.max(0.0F, amount);
   }

   public void setDeathsByParasites(int amount) {
      this.deathsByParasites = Math.max(0, amount);
   }

   public CompoundNBT serializeNBT() {
      CompoundNBT tag = new CompoundNBT();
      CompoundNBT k = new CompoundNBT();

      for(Map.Entry<String, Integer> e : this.kills.entrySet()) {
         k.putInt((String)e.getKey(), (Integer)e.getValue());
      }

      tag.put("kills", k);
      ListNBT sm = new ListNBT();

      for(String s : this.seenMobs) {
         sm.add(new NBTTagString(s));
      }

      tag.put("seenMobs", sm);
      ListNBT st = new ListNBT();

      for(String s : this.seenTiers) {
         st.add(new NBTTagString(s));
      }

      tag.put("seenTiers", st);
      ListNBT sb = new ListNBT();

      for(String s : this.seenBlocks) {
         sb.add(new NBTTagString(s));
      }

      tag.put("seenBlocks", sb);
      ListNBT sc = new ListNBT();

      for(String s : this.seenCelestials) {
         sc.add(new NBTTagString(s));
      }

      tag.put("seenCelestials", sc);
      ListNBT se = new ListNBT();

      for(String s : this.seenEffects) {
         se.add(new NBTTagString(s));
      }

      tag.put("seenEffects", se);
      tag.putFloat("damageToParasites", this.damageToParasites);
      tag.putFloat("damageFromParasites", this.damageFromParasites);
      tag.putInt("deathsByParasites", this.deathsByParasites);
      tag.putBoolean("unlockedProgressPhase", this.unlockedProgressPhase);
      tag.putBoolean("unlockedProgressUD", this.unlockedProgressUD);
      return tag;
   }

   public void deserializeNBT(CompoundNBT tag) {
      this.kills.clear();
      this.seenMobs.clear();
      this.seenTiers.clear();
      this.seenBlocks.clear();
      this.seenCelestials.clear();
      this.seenEffects.clear();
      this.damageToParasites = 0.0F;
      this.damageFromParasites = 0.0F;
      this.deathsByParasites = 0;
      this.unlockedProgressPhase = false;
      this.unlockedProgressUD = false;
      CompoundNBT k = tag.getCompound("kills");

      for(String key : k.func_150296_c()) {
         this.kills.put(key, k.getInt(key));
      }

      ListNBT sm = tag.getList("seenMobs", 8);

      for(int i = 0; i < sm.size(); ++i) {
         this.seenMobs.add(sm.getString(i));
      }

      ListNBT st = tag.getList("seenTiers", 8);

      for(int i = 0; i < st.size(); ++i) {
         this.seenTiers.add(st.getString(i));
      }

      ListNBT sb = tag.getList("seenBlocks", 8);

      for(int i = 0; i < sb.size(); ++i) {
         this.seenBlocks.add(sb.getString(i));
      }

      ListNBT sc = tag.getList("seenCelestials", 8);

      for(int i = 0; i < sc.size(); ++i) {
         this.seenCelestials.add(sc.getString(i));
      }

      ListNBT se = tag.getList("seenEffects", 8);

      for(int i = 0; i < se.size(); ++i) {
         this.seenEffects.add(se.getString(i));
      }

      this.damageToParasites = tag.getFloat("damageToParasites");
      this.damageFromParasites = tag.getFloat("damageFromParasites");
      this.deathsByParasites = tag.getInt("deathsByParasites");
      this.unlockedProgressPhase = tag.getBoolean("unlockedProgressPhase");
      this.unlockedProgressUD = tag.getBoolean("unlockedProgressUD");
   }
}
