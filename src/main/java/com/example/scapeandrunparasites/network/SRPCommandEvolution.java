package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.Entity;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;

public class SRPCommandEvolution {
   public static void register(CommandDispatcher<CommandSource> dispatcher) {
      dispatcher.register(Commands.literal("srpevolution")
              .requires(source -> source.hasPermission(2))
              .then(Commands.literal("toggle_evolutionloss").executes(ctx -> toggleEvolutionLoss(ctx.getSource())))
              .then(Commands.literal("toggle_evolutiongaining").executes(ctx -> toggleEvolutionGaining(ctx.getSource())))
              .then(Commands.literal("getphase").executes(ctx -> getPhase(ctx.getSource())))
              .then(Commands.literal("evolutionlock_reset").executes(ctx -> evolutionLockReset(ctx.getSource())))
              .then(Commands.literal("evolutionlock_getlist").executes(ctx -> evolutionLockGetList(ctx.getSource())))
              .then(Commands.literal("addpoints")
                      .then(Commands.argument("points", IntegerArgumentType.integer())
                              .executes(ctx -> addPoints(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "points")))))
              .then(Commands.literal("setcooldown")
                      .then(Commands.argument("seconds", IntegerArgumentType.integer())
                              .executes(ctx -> setCooldown(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "seconds")))))
              .then(Commands.literal("setphase")
                      .then(Commands.argument("phase", IntegerArgumentType.integer())
                              .executes(ctx -> setPhase(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "phase"))))));
   }

   private static boolean checkActive(CommandSource source) {
      if (!SRPConfigSystems.useEvolution) {
         source.sendFailure(new StringTextComponent("Evolution phases is not active"));
         return false;
      }
      return true;
   }

   private static int toggleEvolutionLoss(CommandSource source) {
      if (!checkActive(source)) return 0;
      ServerWorld world = source.getLevel();
      SRPSaveData data = SRPSaveData.get(world);
      int dim = SRPSaveData.getDimId(world);
      boolean current = !data.getCanLoss(dim);
      data.setLoss(current, dim);
      source.sendSuccess(new StringTextComponent("Current srpevolutionloss is now " + current), false);
      return 1;
   }

   private static int toggleEvolutionGaining(CommandSource source) {
      if (!checkActive(source)) return 0;
      ServerWorld world = source.getLevel();
      SRPSaveData data = SRPSaveData.get(world);
      int dim = SRPSaveData.getDimId(world);
      boolean current = !data.getCanGain(dim);
      data.setGaining(current, dim);
      source.sendSuccess(new StringTextComponent("Current srpevolutiongaining is now " + current), false);
      return 1;
   }

   private static int getPhase(CommandSource source) {
      if (!checkActive(source)) return 0;
      ServerWorld world = source.getLevel();
      int count = 0;
      for (Entity entity : world.getAllEntities()) {
         if (entity instanceof EntityParasiteBase) {
            ++count;
         }
      }
      SRPSaveData data = SRPSaveData.get(world);
      int players = world.players().size() * SRPConfig.worldMobCapPlusPlayer;
      int id = SRPSaveData.getDimId(world);
      int needed = getNeededPoints((byte) (data.getEvolutionPhase(id) + 1));
      double progress = needed != 0 ? ((double) data.getTotalKills(id) / (double) needed * 100.0D) : 0.0D;
      source.sendSuccess(new StringTextComponent(" ======> \n -> Current Dimension: " + id
              + " \n -> Current Evolution Phase: " + data.getEvolutionPhase(id)
              + " \n -> Total points: " + data.getTotalKills(id)
              + " \n -> Points required for the next phase: " + needed
              + " \n -> Progress: " + progress + "%  \n -> Phase cooldown: " + data.getCooldown(world, id)
              + " second(s) remaining \n -> srpevolutiongaining: " + data.getCanGain(id)
              + " (can gain points) \n -> srpevolutionloss: " + data.getCanLoss(id)
              + " (cannot lose points) \n -> Current Parasite Mob Cap: " + (SRPConfig.worldMobCap + players)
              + " \n -> Number of current parasites: " + count), false);
      return 1;
   }

   private static int evolutionLockReset(CommandSource source) {
      if (!checkActive(source)) return 0;
      SRPSaveData.get(source.getLevel()).resetLock();
      source.sendSuccess(new StringTextComponent("The list has been reset"), false);
      return 1;
   }

   private static int evolutionLockGetList(CommandSource source) {
      if (!checkActive(source)) return 0;
      java.util.List<Integer> nodesX = SRPSaveData.get(source.getLevel()).getLockedList();
      StringBuilder out = new StringBuilder("Current list: ");
      for (int i = 0; nodesX.size() > i; ++i) {
         out.append(nodesX.get(i)).append(" ");
      }
      source.sendSuccess(new StringTextComponent(out.toString()), false);
      return 1;
   }

   private static int addPoints(CommandSource source, int option) {
      if (!checkActive(source)) return 0;
      ServerWorld world = source.getLevel();
      SRPSaveData data = SRPSaveData.get(world);
      int id = SRPSaveData.getDimId(world);
      if (data.getEvolutionPhase(id) == -2) {
         source.sendFailure(new StringTextComponent("Current phase -2, cannot add points"));
         return 0;
      }
      if (!data.getCanGain(id)) {
         source.sendFailure(new StringTextComponent("Current dimension cannot gain points"));
         return 0;
      }
      if (data.getCanLoss(id) && 0 > option) {
         source.sendFailure(new StringTextComponent("Current dimension cannot lose points"));
         return 0;
      }
      if (data.getCooldown(world, id) != 0) {
         source.sendFailure(new StringTextComponent("Current phase is in cooldown, cannot add/remove points"));
         return 0;
      }
      data.setTotalKills(id, option, true, world, true);
      String po = Math.abs(option) > 1 ? " points" : " point";
      source.sendSuccess(new StringTextComponent("Added " + option + po), false);
      return 1;
   }

   private static int setCooldown(CommandSource source, int option) {
      if (!checkActive(source)) return 0;
      if (0 > option) {
         source.sendFailure(new StringTextComponent("Cooldown value must be positive or 0"));
         return 0;
      }
      ServerWorld world = source.getLevel();
      SRPSaveData data = SRPSaveData.get(world);
      source.sendSuccess(new StringTextComponent("The cooldown was set to " + option + " second(s)"), false);
      data.setCooldown(option, world, SRPSaveData.getDimId(world));
      return 1;
   }

   private static int setPhase(CommandSource source, int option) {
      if (!checkActive(source)) return 0;
      ServerWorld world = source.getLevel();
      SRPSaveData data = SRPSaveData.get(world);
      int id = SRPSaveData.getDimId(world);
      if (option >= 11) {
         source.sendFailure(new StringTextComponent("Invalid argument: phase too high"));
         return 0;
      }
      if (-3 >= option) {
         source.sendFailure(new StringTextComponent("Invalid argument: phase too low"));
         return 0;
      }
      if (option == -1) {
         data.setEvolutionPhase(id, (byte) option, true, world, true);
         data.setTotalKills(id, 100 * option, false, world, true);
      } else if (option == -2) {
         data.setTotalKills(id, 100 * option, false, world, true);
         data.setEvolutionPhase(id, (byte) option, true, world, true);
      } else {
         data.setEvolutionPhase(id, (byte) option, true, world, true);
      }
      source.sendSuccess(new StringTextComponent("Changed Evolution Phase for Parasites to " + option), false);
      return 1;
   }

   public static int getNeededPoints(byte in) {
      switch (in) {
         case 1:
            return SRPConfigSystems.phaseKillsOne;
         case 2:
            return SRPConfigSystems.phaseKillsTwo;
         case 3:
            return SRPConfigSystems.phaseKillsThree;
         case 4:
            return SRPConfigSystems.phaseKillsFour;
         case 5:
            return SRPConfigSystems.phaseKillsFive;
         case 6:
            return SRPConfigSystems.phaseKillsSix;
         case 7:
            return SRPConfigSystems.phaseKillsSeven;
         case 8:
            return SRPConfigSystems.phaseKillsEight;
         case 9:
            return SRPConfigSystems.phaseKillsNine;
         case 10:
            return SRPConfigSystems.phaseKillsTen;
         default:
            return 0;
      }
   }
}

