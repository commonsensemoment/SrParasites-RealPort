package com.example.scapeandrunparasites.world;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;

public class ExtremeSnowData extends WorldSavedData {
   private static final String KEY = "srp_extreme_snow";
   private boolean enabled = false;
   private float intensity = 1.0F;
   private boolean forceAnywhere = true;
   private float windDeg = 30.0F;
   private float windSpeed = 0.5F;

   public ExtremeSnowData() {
      super("srp_extreme_snow");
   }

   public ExtremeSnowData(String name) {
      super(name);
   }

   public static ExtremeSnowData get(World world) {
      MapStorage storage = world.getPerWorldStorage();
      String dimKey = "srp_extreme_snow_" + SRPSaveData.getDimId(world);
      ExtremeSnowData data = (ExtremeSnowData)storage.func_75742_a(ExtremeSnowData.class, dimKey);
      if (data == null) {
         data = new ExtremeSnowData(dimKey);
         storage.getDataStorage(dimKey, data);
      }

      return data;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public float getIntensity() {
      return this.intensity;
   }

   public void setEnabled(boolean e) {
      this.enabled = e;
   }

   public void setIntensity(float i) {
      this.intensity = i;
   }

   public boolean isForceAnywhere() {
      return this.forceAnywhere;
   }

   public void setForceAnywhere(boolean b) {
      this.forceAnywhere = b;
   }

   public float getWindDeg() {
      return this.windDeg;
   }

   public void setWindDeg(float d) {
      this.windDeg = d;
   }

   public float getWindSpeed() {
      return this.windSpeed;
   }

   public void setWindSpeed(float s) {
      this.windSpeed = s;
   }

   public void load(CompoundNBT nbt) {
      this.enabled = nbt.getBoolean("enabled");
      this.intensity = nbt.getFloat("intensity");
      this.forceAnywhere = nbt.getBoolean("forceAnywhere");
      this.windDeg = nbt.getFloat("windDeg");
      this.windSpeed = nbt.getFloat("windSpeed");
   }

   public CompoundNBT save(CompoundNBT nbt) {
      nbt.putBoolean("enabled", this.enabled);
      nbt.putFloat("intensity", this.intensity);
      nbt.putBoolean("forceAnywhere", this.forceAnywhere);
      nbt.putFloat("windDeg", this.windDeg);
      nbt.putFloat("windSpeed", this.windSpeed);
      return nbt;
   }
}
