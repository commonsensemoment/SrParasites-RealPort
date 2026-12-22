package com.example.scapeandrunparasites.world.celestial;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.client.celestial.CelestialObjectDefinition;
import com.example.scapeandrunparasites.client.celestial.CelestialObjectRegistry;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.CelestialNightData;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.Random;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public class CelestialEventManager {
   private static final Random RAND = new Random();
   public static final int DARK_DAYS_DURATION_TICKS = 6000;
   public static final int DARK_DAYS_END_WARNING_TICKS = 200;
   public static final int DARK_DAYS_INTRO_DELAY_TICKS = 160;
   public static final int DARK_DAYS_OUTRO_DELAY_TICKS = 200;
   public static final long DARK_DAYS_ROLL_TIME = 800L;
   public static final long DARK_DAYS_ACTIVATION_TIME = 1000L;

   public static boolean isActive(World world, String id) {
      if (world != null && !world.isClientSide) {
         int dim = SRPSaveData.getDimId(world);
         CelestialNightData.DimState s = CelestialNightData.get(world).getState(dim);
         if (s == null) {
            return false;
         } else {
            return s.forced.contains(id) || s.active.contains(id);
         }
      } else {
         return false;
      }
   }

   public static void force(World world, String id, boolean enabled) {
      if (world != null && !world.isClientSide) {
         int dim = SRPSaveData.getDimId(world);
         CelestialNightData data = CelestialNightData.get(world);
         CelestialNightData.DimState s = data.getOrCreate(dim);
         if (enabled) {
            s.forced.add(id);
         } else {
            s.forced.remove(id);
            s.active.remove(id);
            if ("dark_days".equals(id)) {
               s.darkDaysStartTime = -1L;
               s.darkDaysEndTime = -1L;
               s.darkDaysEndingSoundPlayed = false;
            }
         }

         if (s.forced.contains("dark_days")) {
            s.active.clear();
            s.forced.clear();
            s.forced.add("dark_days");
         }

         data.setDirty();
         syncDim(world, dim);
      }
   }

   private static void clearWeatherForDarkDays(World world) {
      if (world != null) {
         world.isFlat().func_76084_b(false);
         world.isFlat().func_76069_a(false);
         world.isFlat().func_76080_g(0);
         world.isFlat().func_76090_f(0);
         world.isFlat().func_176142_i(6400);
      }
   }

   public static void clearForced(World world) {
      if (world != null && !world.isClientSide) {
         int dim = SRPSaveData.getDimId(world);
         CelestialNightData data = CelestialNightData.get(world);
         CelestialNightData.DimState s = data.getOrCreate(dim);
         s.forced.clear();
         s.active.remove("dark_days");
         s.darkDaysStartTime = -1L;
         s.darkDaysEndTime = -1L;
         s.darkDaysEndingSoundPlayed = false;
         data.setDirty();
         syncDim(world, dim);
      }
   }

   public static void startDarkDays(World world) {
      if (world != null && !world.isClientSide) {
         if (world.dimensionType().natural()) {
            clearWeatherForDarkDays(world);
            int dim = SRPSaveData.getDimId(world);
            CelestialNightData data = CelestialNightData.get(world);
            CelestialNightData.DimState s = data.getOrCreate(dim);
            s.active.clear();
            s.forced.clear();
            s.darkDaysStartTime = world.getGameTime() + 160L;
            s.darkDaysEndTime = -1L;
            s.darkDaysEndingSoundPlayed = false;
            data.setDirty();
            syncDim(world, dim);
            playToDimension(world, SRPSounds.DARK_DAYS_START.get(), 1.0F);
         }
      }
   }

   public static void stopDarkDays(World world) {
      if (world != null && !world.isClientSide) {
         if (world.dimensionType().natural()) {
            int dim = SRPSaveData.getDimId(world);
            CelestialNightData data = CelestialNightData.get(world);
            CelestialNightData.DimState s = data.getOrCreate(dim);
            boolean active = s.forced.contains("dark_days") || s.active.contains("dark_days");
            if (!active) {
               s.darkDaysStartTime = -1L;
               s.darkDaysEndTime = -1L;
               s.darkDaysEndingSoundPlayed = false;
               data.setDirty();
               syncDim(world, dim);
            } else {
               s.darkDaysStartTime = -1L;
               s.darkDaysEndTime = world.getGameTime() + 200L;
               s.darkDaysEndingSoundPlayed = true;
               data.setDirty();
               syncDim(world, dim);
               playToDimension(world, SRPSounds.DARK_DAYS_ENDING.get(), 1.0F);
            }
         }
      }
   }

   public static void syncDim(World world, int dim) {
      if (world != null && !world.isClientSide) {
         CelestialNightData.DimState s = CelestialNightData.get(world).getState(dim);
         if (s != null) {
            PacketCelestialNightState pkt = new PacketCelestialNightState(dim, s.phase, s.nightIndex, s.active, s.forced);

            for(ServerPlayerEntity p : world.getServer().getPlayerList().getPlayers()) {
               if (SRPSaveData.getDimId(p.level) == dim) {
                  SRPNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity)p), pkt);
               }
            }

         }
      }
   }

   private static void rollIfNeeded(World world) {
      if (world != null && !world.isClientSide) {
         if (world.dimensionType().natural()) {
            int dim = SRPSaveData.getDimId(world);
            long nightIndex = world.getGameTime() / 24000L;
            CelestialNightData data = CelestialNightData.get(world);
            CelestialNightData.DimState s = data.getOrCreate(dim);
            if (!s.forced.contains("dark_days")) {
               if (s.nightIndex != nightIndex) {
                  s.nightIndex = nightIndex;
                  s.active.clear();
                  long baseSeed = world.func_72905_C() ^ nightIndex * 918273L;

                  for(CelestialObjectDefinition def : CelestialObjectRegistry.getObjects()) {
                     if (!"dark_days".equals(def.id) && !SRPConfigWorld.isCelestialEventBlacklisted(def.id) && def.isPhaseAllowed(s.phase)) {
                        long seed = baseSeed + (long)def.id.hashCode() * 31L;
                        RAND.setSeed(seed);
                        if (RAND.nextFloat() <= def.chancePerNight) {
                           s.active.add(def.id);
                        }
                     }
                  }

                  if (s.active.contains("dark_days")) {
                     s.active.clear();
                     s.active.add("dark_days");
                  }

                  data.setDirty();
                  syncDim(world, dim);
               }
            }
         }
      }
   }

   private static void tickDarkDays(World world) {
      if (world != null && !world.isClientSide) {
         if (world.dimensionType().natural()) {
            int dim = SRPSaveData.getDimId(world);
            CelestialNightData data = CelestialNightData.get(world);
            CelestialNightData.DimState s = data.getOrCreate(dim);
            long now = world.getGameTime();
            if (s.darkDaysStartTime > 0L && now >= s.darkDaysStartTime) {
               s.darkDaysStartTime = -1L;
               s.active.clear();
               s.forced.clear();
               s.forced.add("dark_days");
               s.darkDaysEndTime = now + 6000L;
               s.darkDaysEndingSoundPlayed = false;
               data.setDirty();
               syncDim(world, dim);
            }

            boolean active = s.forced.contains("dark_days") || s.active.contains("dark_days");
            if (active) {
               if (s.darkDaysEndTime <= 0L) {
                  s.darkDaysEndTime = now + 6000L;
                  s.darkDaysEndingSoundPlayed = false;
                  data.setDirty();
                  syncDim(world, dim);
               } else {
                  if (!s.darkDaysEndingSoundPlayed && now >= s.darkDaysEndTime - 200L) {
                     s.darkDaysEndingSoundPlayed = true;
                     data.setDirty();
                     playToDimension(world, SRPSounds.DARK_DAYS_ENDING.get(), 1.0F);
                  }

                  if (now >= s.darkDaysEndTime) {
                     grantDarkDaysAdvancement(world);
                     s.forced.remove("dark_days");
                     s.active.remove("dark_days");
                     s.darkDaysStartTime = -1L;
                     s.darkDaysEndTime = -1L;
                     s.darkDaysEndingSoundPlayed = false;
                     data.setDirty();
                     syncDim(world, dim);
                  }

               }
            }
         }
      }
   }

   private static void playToDimension(World world, SoundEvent sound, float pitch) {
      if (world != null && sound != null && world.getServer() != null) {
         int dim = SRPSaveData.getDimId(world);

         for(ServerPlayerEntity p : world.getServer().getPlayerList().getPlayers()) {
            if (SRPSaveData.getDimId(p.level) == dim) {
               p.level.playSound((PlayerEntity)null, p.getX(), p.getY(), p.getZ(), sound, SoundCategory.AMBIENT, 10000.0F, pitch);
            }
         }

      }
   }

   private static void rollDarkDaysIfNeeded(World world) {
      if (world != null && !world.isClientSide) {
         if (world.dimensionType().natural()) {
            int dim = SRPSaveData.getDimId(world);
            CelestialNightData data = CelestialNightData.get(world);
            CelestialNightData.DimState s = data.getOrCreate(dim);
            boolean activeOrQueued = s.forced.contains("dark_days") || s.active.contains("dark_days") || s.darkDaysStartTime > 0L || s.darkDaysEndTime > 0L;
            if (!activeOrQueued) {
               long worldTime = world.getGameTime();
               long dayStart = worldTime - worldTime % 24000L;
               long day = dayStart / 24000L;
               long dayTime = worldTime % 24000L;
               if (s.darkDaysLastRollDay != day) {
                  if (dayTime >= 800L && dayTime < 1000L) {
                     s.darkDaysLastRollDay = day;
                     CelestialObjectDefinition def = CelestialObjectRegistry.getById("dark_days");
                     if (def == null) {
                        data.setDirty();
                     } else {
                        long seed = world.func_72905_C() ^ day * 918273L ^ (long)"dark_days".hashCode() * 31L;
                        RAND.setSeed(seed);
                        if (RAND.nextFloat() <= def.chancePerNight) {
                           s.active.clear();
                           s.forced.clear();
                           clearWeatherForDarkDays(world);
                           s.darkDaysStartTime = dayStart + 1000L;
                           s.darkDaysEndTime = -1L;
                           s.darkDaysEndingSoundPlayed = false;
                           playToDimension(world, SRPSounds.DARK_DAYS_START.get(), 1.0F);
                        }

                        data.setDirty();
                        syncDim(world, dim);
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onWorldTick(TickEvent.WorldTickEvent e) {
      if (e.phase == Phase.END) {
         World w = e.world;
         if (w != null && !w.isClientSide) {
            rollIfNeeded(w);
            rollDarkDaysIfNeeded(w);
            tickDarkDays(w);
         }
      }
   }

   private static void grantDarkDaysAdvancement(World world) {
      if (world != null && world.getServer() != null) {
         Advancement adv = world.getServer().getAdvancements().getAdvancement(new ResourceLocation("srparasites", "dark_days"));
         if (adv != null) {
            int dim = SRPSaveData.getDimId(world);

            for(ServerPlayerEntity p : world.getServer().getPlayerList().getPlayers()) {
               if (SRPSaveData.getDimId(p.level) == dim) {
                  AdvancementProgress progress = p.getAdvancements().getOrStartProgress(adv);
                  if (!progress.func_192105_a()) {
                     for(String criterion : progress.func_192107_d()) {
                        p.getAdvancements().award(adv, criterion);
                     }
                  }
               }
            }

         }
      }
   }
}
