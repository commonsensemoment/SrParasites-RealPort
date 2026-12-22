package com.example.scapeandrunparasites.util;

import com.example.scapeandrunparasites.client.celestial.CelestialObjectRegistry;
import com.example.scapeandrunparasites.client.celestial.CelestialPhaseClient;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.celestial.CelestialEventManager;
import com.example.scapeandrunparasites.world.celestial.CelestialNightData;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;

public class CommandForceCelestial extends CommandBase {
   public String getName() {
      return "srp_celestial";
   }

   public String getUsage(ICommandSender sender) {
      return "/srp_celestial <list|debug|clear|all|dark_days|dark_days_end|id>";
   }

   public int func_82362_a() {
      return 2;
   }

   private static long getNightIndex(World world) {
      return world.getGameTime() / 24000L;
   }

   private static long getNextTimeOfDay(World world, long targetDayTime) {
      long current = world.getGameTime();
      long dayStart = current - current % 24000L;
      long target = dayStart + targetDayTime;
      if (target <= current) {
         target += 24000L;
      }

      return target;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
      if (!SRPConfigWorld.enableCelestialObjects) {
         sender.sendFailure(new StringTextComponent("SRP celestial objects are disabled in the config (enableCelestialObjects = false)."));
      } else if (args.length < 1) {
         throw new WrongUsageException("Usage: /srp_celestial <list|debug|clear|all|dark_days|dark_days_end|id>", new Object[0]);
      } else {
         String sub = args[0];
         World world = sender.getLevel();
         int dim = SRPSaveData.getDimId(world);
         if ("list".equalsIgnoreCase(sub)) {
            List<String> ids = CelestialObjectRegistry.getAllIds();
            if (ids.isEmpty()) {
               sender.sendFailure(new StringTextComponent("No celestial events are registered."));
            } else {
               sender.sendFailure(new StringTextComponent("Celestial events: " + String.join(", ", ids)));
            }

            sender.sendFailure(new StringTextComponent("Special commands: dark_days, dark_days_end"));
         } else if ("debug".equalsIgnoreCase(sub)) {
            if (!world.isClientSide) {
               SRPSaveData save = SRPSaveData.get(world, dim);
               int phase = save == null ? -1 : save.getEvolutionPhase(dim);
               CelestialNightData nightData = CelestialNightData.get(world);
               CelestialNightData.DimState state = nightData.getOrCreate(dim);
               sender.sendFailure(new StringTextComponent("[SERVER] dim=" + dim + " phase=" + phase + " day=" + getNightIndex(world) + " dayTime=" + world.getGameTime() % 24000L + " active=" + state.active.size() + " forced=" + state.forced.size() + " darkDaysEndTime=" + state.darkDaysEndTime + " darkDaysEndingSoundPlayed=" + state.darkDaysEndingSoundPlayed));
               sender.sendFailure(new StringTextComponent("[SERVER] active=" + String.join(", ", state.active)));
               sender.sendFailure(new StringTextComponent("[SERVER] forced=" + String.join(", ", state.forced)));
            } else {
               int phase = CelestialPhaseClient.getPhase(dim);
               long night = CelestialPhaseClient.getNightIndex(dim);
               Set<String> a = CelestialPhaseClient.getActiveIds(dim);
               Set<String> f = CelestialPhaseClient.getForcedIds(dim);
               sender.sendFailure(new StringTextComponent("[CLIENT] dim=" + dim + " phase=" + phase + " night=" + night + " active=" + a.size() + " forced=" + f.size()));
               sender.sendFailure(new StringTextComponent("[CLIENT] active=" + String.join(", ", a)));
               sender.sendFailure(new StringTextComponent("[CLIENT] forced=" + String.join(", ", f)));
            }

         } else if (world.isClientSide) {
            sender.sendFailure(new StringTextComponent("This command must be run server-side."));
         } else {
            SRPSaveData save = SRPSaveData.get(world, dim);
            if (save == null) {
               throw new CommandException("SRPSaveData is null for dim " + dim, new Object[0]);
            } else {
               save.getEvolutionPhase(dim);
               CelestialNightData nightData = CelestialNightData.get(world);
               CelestialNightData.DimState state = nightData.getOrCreate(dim);
               long nightIndex = getNightIndex(world);
               if (!"clear".equalsIgnoreCase(sub) && !"none".equalsIgnoreCase(sub) && !"off".equalsIgnoreCase(sub)) {
                  if ("dark_days".equalsIgnoreCase(sub)) {
                     if (!SRPConfigWorld.darkDaysEnabled) {
                        sender.sendFailure(new StringTextComponent("Dark Days is disabled in the config."));
                     } else {
                        world.func_72877_b(getNextTimeOfDay(world, 1000L));
                        state.active.clear();
                        state.forced.clear();
                        state.darkDaysStartTime = world.getGameTime() + 160L;
                        state.darkDaysEndTime = -1L;
                        state.darkDaysEndingSoundPlayed = false;
                        nightData.setDirty();
                        CelestialEventManager.startDarkDays(world);
                        sender.sendFailure(new StringTextComponent("Queued Celestial Displacement. CD DD will activate in 8 seconds in dimension " + dim));
                     }
                  } else if ("dark_days_end".equalsIgnoreCase(sub)) {
                     boolean wasActive = state.forced.contains("dark_days") || state.active.contains("dark_days");
                     if (!wasActive) {
                        sender.sendFailure(new StringTextComponent("Celestial Displacement is not active in dimension " + dim));
                     } else {
                        state.darkDaysStartTime = -1L;
                        state.darkDaysEndTime = world.getGameTime() + 200L;
                        state.darkDaysEndingSoundPlayed = true;
                        nightData.setDirty();
                        CelestialEventManager.stopDarkDays(world);
                        sender.sendFailure(new StringTextComponent("Queued Celestial Realignment. Displacement will end in 10 seconds in dimension " + dim));
                     }
                  } else if ("all".equalsIgnoreCase(sub)) {
                     List<String> ids = CelestialObjectRegistry.getAllIds();
                     if (ids.isEmpty()) {
                        sender.sendFailure(new StringTextComponent("No celestial events are registered."));
                     } else {
                        List<String> toForce = new ArrayList();

                        for(String eventId : ids) {
                           if (!"dark_days".equals(eventId) && !SRPConfigWorld.isCelestialEventBlacklisted(eventId)) {
                              toForce.add(eventId);
                           }
                        }

                        state.active.remove("dark_days");
                        state.darkDaysStartTime = -1L;
                        state.darkDaysEndTime = -1L;
                        state.darkDaysEndingSoundPlayed = false;
                        CelestialEventManager.clearForced(world);
                        state.forced.clear();

                        for(String eventId : toForce) {
                           state.forced.add(eventId);
                           CelestialEventManager.force(world, eventId, true);
                        }

                        nightData.setDirty();
                        CelestialEventManager.syncDim(world, dim);
                        sender.sendFailure(new StringTextComponent("Forced " + toForce.size() + " compatible celestial events in dimension " + dim + ". Celestial Displacement was skipped."));
                     }
                  } else if (!CelestialObjectRegistry.getAllIds().contains(sub)) {
                     throw new CommandException("Unknown celestial id: " + sub, new Object[0]);
                  } else if (!SRPConfigWorld.isCelestialEventBlacklisted(sub) && (!"dark_days".equals(sub) || SRPConfigWorld.darkDaysEnabled)) {
                     boolean nowForced;
                     if (state.forced.contains(sub)) {
                        state.forced.remove(sub);
                        state.active.remove(sub);
                        nowForced = false;
                        CelestialEventManager.force(world, sub, false);
                     } else {
                        state.forced.add(sub);
                        nowForced = true;
                        if ("dark_days".equals(sub)) {
                           state.active.clear();
                           state.forced.clear();
                           state.forced.add("dark_days");
                           state.darkDaysEndTime = world.getGameTime() + 6000L;
                           state.darkDaysEndingSoundPlayed = false;
                           CelestialEventManager.startDarkDays(world);
                        } else {
                           CelestialEventManager.force(world, sub, true);
                        }
                     }

                     if (!SRPConfigWorld.darkDaysEnabled) {
                        state.active.remove("dark_days");
                        state.forced.remove("dark_days");
                        state.darkDaysStartTime = -1L;
                        state.darkDaysEndTime = -1L;
                        state.darkDaysEndingSoundPlayed = false;
                     }

                     nightData.setDirty();
                     CelestialEventManager.syncDim(world, dim);
                     sender.sendFailure(new StringTextComponent((nowForced ? "Forced" : "Unforced") + " celestial event '" + sub + "' in dimension " + dim));
                  } else {
                     sender.sendFailure(new StringTextComponent("Celestial event '" + sub + "' is disabled in the config."));
                  }
               } else {
                  state.forced.clear();
                  state.active.remove("dark_days");
                  state.darkDaysStartTime = -1L;
                  state.darkDaysEndTime = -1L;
                  state.darkDaysEndingSoundPlayed = false;
                  nightData.setDirty();
                  CelestialEventManager.clearForced(world);
                  CelestialEventManager.syncDim(world, dim);
                  sender.sendFailure(new StringTextComponent("Cleared all forced celestial events in dimension " + dim));
               }
            }
         }
      }
   }

   public List<String> func_184883_a(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos targetPos) {
      if (args.length == 1) {
         List<String> options = new ArrayList();
         options.add("list");
         options.add("debug");
         options.add("clear");
         options.add("none");
         options.add("off");
         options.add("all");
         options.add("dark_days");
         options.add("dark_days_end");
         options.addAll(CelestialObjectRegistry.getAllIds());
         return func_175762_a(args, options);
      } else {
         return Collections.emptyList();
      }
   }
}
