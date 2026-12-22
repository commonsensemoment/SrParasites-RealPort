package com.example.scapeandrunparasites.world;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;

public class CelestialNightData extends WorldSavedData {
   public static final String DATA_NAME = "srp_celestial_night";
   public long darkDaysEndTime = -1L;
   public boolean darkDaysEndingSoundPlayed = false;
   private final Map<Integer, DimState> states = new HashMap();

   public CelestialNightData() {
      super("srp_celestial_night");
   }

   public CelestialNightData(String name) {
      super(name);
   }

   public static CelestialNightData get(World world) {
      MapStorage storage = world.func_175693_T();
      CelestialNightData data = (CelestialNightData)storage.func_75742_a(CelestialNightData.class, "srp_celestial_night");
      if (data == null) {
         data = new CelestialNightData("srp_celestial_night");
         storage.getDataStorage("srp_celestial_night", data);
      }

      return data;
   }

   public DimState getOrCreate(int dim) {
      DimState s = (DimState)this.states.get(dim);
      if (s == null) {
         s = new DimState();
         this.states.put(dim, s);
      }

      return s;
   }

   public DimState getState(int dim) {
      return (DimState)this.states.get(dim);
   }

   public void load(CompoundNBT nbt) {
      this.states.clear();
      ListNBT list = nbt.getList("dims", 10);

      for(int i = 0; i < list.size(); ++i) {
         CompoundNBT d = list.getCompound(i);
         int dim = d.getInt("dim");
         DimState s = new DimState();
         s.nightIndex = d.getLong("night");
         ListNBT active = d.getList("active", 8);

         for(int j = 0; j < active.size(); ++j) {
            s.active.add(active.getString(j));
         }

         ListNBT forced = d.getList("forced", 8);

         for(int j = 0; j < forced.size(); ++j) {
            s.forced.add(forced.getString(j));
         }

         this.states.put(dim, s);
      }

   }

   public CompoundNBT save(CompoundNBT nbt) {
      ListNBT list = new ListNBT();

      for(Map.Entry<Integer, DimState> e : this.states.entrySet()) {
         CompoundNBT d = new CompoundNBT();
         d.putInt("dim", (Integer)e.getKey());
         DimState s = (DimState)e.getValue();
         d.putLong("night", s.nightIndex);
         ListNBT active = new ListNBT();

         for(String id : s.active) {
            active.add(new NBTTagString(id));
         }

         d.put("active", active);
         ListNBT forced = new ListNBT();

         for(String id : s.forced) {
            forced.add(new NBTTagString(id));
         }

         d.put("forced", forced);
         list.add(d);
      }

      nbt.put("dims", list);
      return nbt;
   }

   public static class DimState {
      public long nightIndex = -1L;
      public final Set<String> active = new HashSet();
      public final Set<String> forced = new HashSet();
   }
}
