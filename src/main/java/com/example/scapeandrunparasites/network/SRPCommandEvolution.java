package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.entity.ai.misc.EntityCanHaveBodies;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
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

   public static int getVectorPointCap(int in) {
      switch (in) {
         case -1:
            return SRPConfigSystems.phaseVectorPointCapZero / 2;
         case 0:
            return SRPConfigSystems.phaseVectorPointCapZero;
         case 1:
            return SRPConfigSystems.phaseVectorPointCapOne;
         case 2:
            return SRPConfigSystems.phaseVectorPointCapTwo;
         case 3:
            return SRPConfigSystems.phaseVectorPointCapThree;
         case 4:
            return SRPConfigSystems.phaseVectorPointCapFour;
         case 5:
            return SRPConfigSystems.phaseVectorPointCapFive;
         case 6:
            return SRPConfigSystems.phaseVectorPointCapSix;
         case 7:
            return SRPConfigSystems.phaseVectorPointCapSeven;
         case 8:
            return SRPConfigSystems.phaseVectorPointCapEight;
         case 9:
            return SRPConfigSystems.phaseVectorPointCapNine;
         default:
            return Integer.MAX_VALUE;
      }
   }

   public static int getVectorHealthBonus(int in) {
      switch (in) {
         case -1:
            return SRPConfigSystems.phaseVectorMultBonusMinusOne;
         case 0:
            return SRPConfigSystems.phaseVectorMultBonusZero;
         case 1:
            return SRPConfigSystems.phaseVectorMultBonusOne;
         case 2:
            return SRPConfigSystems.phaseVectorMultBonusTwo;
         case 3:
            return SRPConfigSystems.phaseVectorMultBonusThree;
         case 4:
            return SRPConfigSystems.phaseVectorMultBonusFour;
         case 5:
            return SRPConfigSystems.phaseVectorMultBonusFive;
         case 6:
            return SRPConfigSystems.phaseVectorMultBonusSix;
         case 7:
            return SRPConfigSystems.phaseVectorMultBonusSeven;
         case 8:
            return SRPConfigSystems.phaseVectorMultBonusEight;
         case 9:
            return SRPConfigSystems.phaseVectorMultBonusNine;
         default:
            return SRPConfigSystems.phaseVectorMultBonusTen;
      }
   }

   private static void msg(ICommandSender sender, String key, Object... args) {
      sender.sendFailure(new TranslationTextComponent(key, args));
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] argString) throws CommandException {
      World world = sender.getLevel();
      if (!world.isClientSide) {
         if (!SRPConfigSystems.useEvolution) {
            msg(sender, "command.srpevolution.error.evolution_disabled");
            return;
         }

         if (argString.length == 0) {
            msg(sender, "command.srpevolution.error.invalid_argument");
            return;
         }

         if (argString[0].equals("set_evolutionloss")) {
            SRPSaveData data = SRPSaveData.get(world);
            if (argString[1].equals("true")) {
               data.setLoss(true, SRPSaveData.getDimId(world));
               msg(sender, "command.srpevolution.evolutionloss.set.true");
            } else if (argString[1].equals("false")) {
               data.setLoss(false, SRPSaveData.getDimId(world));
               msg(sender, "command.srpevolution.evolutionloss.set.false");
            } else {
               msg(sender, "command.srpevolution.error.invalid_arg");
            }

            return;
         }

         if (argString[0].equals("set_evolutiongaining")) {
            SRPSaveData data = SRPSaveData.get(world);
            if (argString[1].equals("true")) {
               data.setGaining(true, SRPSaveData.getDimId(world));
               msg(sender, "command.srpevolution.evolutiongaining.set.true");
            } else if (argString[1].equals("false")) {
               data.setGaining(false, SRPSaveData.getDimId(world));
               msg(sender, "command.srpevolution.evolutiongaining.set.false");
            } else {
               msg(sender, "command.srpevolution.error.invalid_arg");
            }

            return;
         }

         if (argString[0].equals("getphase")) {
            List<Entity> serverList = world.field_72996_f;
            int count = 0;
            int coth = 0;

            for(int x = 0; x < serverList.size(); ++x) {
               if (serverList.get(x) instanceof EntityParasiteBase) {
                  if (serverList.get(x) instanceof EntityCanHaveBodies) {
                     EntityCanHaveBodies bodies = (EntityCanHaveBodies)serverList.get(x);
                     if (bodies.getBodyNumber() == 0) {
                        ++count;
                     }
                  } else {
                     ++count;
                  }
               }
            }

            for(int x = 0; x < serverList.size(); ++x) {
               if (serverList.get(x) instanceof LivingEntity && ((LivingEntity)serverList.get(x)).hasEffect(SRPPotions.COTH_E.get())) {
                  ++coth;
               }
            }

            SRPSaveData data = SRPSaveData.get(world);
            int players = world.players.size();
            players *= SRPConfig.worldMobCapPlusPlayer;
            int id = SRPSaveData.getDimId(world);
            ArrayList halo = SRPWorldData.get(world).getorigins("x");
            String[] here = new String[20];
            here = data.getCurrentCodeU(id).split(";");
            String atm = "";

            for(int k = 0; k < here.length; ++k) {
               if (k == here.length - 1) {
                  atm = atm + here[k];
               } else {
                  atm = atm + here[k] + " ";
               }
            }

            msg(sender, "command.srpevolution.getphase.header");
            msg(sender, "command.srpevolution.getphase.dimension", SRPSaveData.getDimId(world));
            msg(sender, "command.srpevolution.getphase.phase", data.getEvolutionPhase(id));
            msg(sender, "command.srpevolution.getphase.total_points", data.getTotalKills(id));
            msg(sender, "command.srpevolution.getphase.points_next", getNeededPoints((byte)(data.getEvolutionPhase(id) + 1)));
            double progress = (double)data.getTotalKills(id) / (double)getNeededPoints((byte)(data.getEvolutionPhase(id) + 1)) * (double)100.0F;
            String progStr = String.format(Locale.ROOT, "%.1f", progress);
            msg(sender, "command.srpevolution.getphase.progress", progStr);
            msg(sender, "command.srpevolution.getphase.cooldown", data.getCooldown(world, id));
            msg(sender, "command.srpevolution.getphase.gaining", String.valueOf(data.getCanGain(id)));
            msg(sender, "command.srpevolution.getphase.loss", String.valueOf(data.getCanLoss(id)));
            msg(sender, "command.srpevolution.getphase.dislodgement");
            msg(sender, "command.srpevolution.getphase.dislodgement.value", atm);
            msg(sender, "command.srpevolution.getphase.mobcap", SRPConfig.worldMobCap + players);
            msg(sender, "command.srpevolution.getphase.generation", data.getGeneration(id));
            msg(sender, "command.srpevolution.getphase.gen_ticks", data.getGenerationNeededTime(world, id));
            msg(sender, "command.srpevolution.getphase.udl", data.getDeveLevel());
            msg(sender, "command.srpevolution.getphase.parasite_count", count);
            msg(sender, "command.srpevolution.getphase.coth_count", coth);
            msg(sender, "command.srpevolution.getphase.eivs", halo == null ? 0 : halo.size());
            if (sender instanceof PlayerEntity) {
               PlayerEntity playerIn = (PlayerEntity)sender;
               BlockPos pos = SRPWorldData.get(world).nearestInfectionPosition(false, playerIn.blockPosition());
               boolean flag = pos != null;
               if (flag) {
                  msg(sender, " -> WITHIN VECTOR: " + flag);
               } else if (halo.size() > 0) {
                  pos = SRPWorldData.get(world).nearestInfectionPosition(true, playerIn.blockPosition());
                  int dis = (int)playerIn.distanceToSqr((double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
                  int area = SRPWorldData.get(world).nearestInfectionValueArea(playerIn.blockPosition(), false);
                  msg(sender, " -> WITHIN VECTOR: " + flag);
                  msg(sender, " -> Distance to nearest EIV: " + (dis - area));
               }
            }

            msg(sender, "command.srpevolution.getphase.footer");
            return;
         }

         if (argString[0].equals("evolutionlock_reset")) {
            SRPSaveData data = SRPSaveData.get(world);
            data.resetLock();
            msg(sender, "command.srpevolution.evolutionlock.reset");
            return;
         }

         if (argString[0].equals("evolutionlock_unlockall")) {
            SRPSaveData data = SRPSaveData.get(world);
            data.unlockAllParasite();
            msg(sender, "command.srpevolution.evolutionlock.unlockall");
            return;
         }

         if (argString[0].equals("evolutionlock_getlist")) {
            SRPSaveData data = SRPSaveData.get(world);
            List<Integer> paraIds = data.getLockedList();
            StringBuilder sb = new StringBuilder();

            for(Integer x : paraIds) {
               sb.append(x).append(" ");
            }

            msg(sender, "command.srpevolution.evolutionlock.getlist", sb.toString());
            return;
         }

         if (argString[0].equals("addpoints")) {
            try {
               String nani = argString[1];
               int var49 = Integer.parseInt(nani);
            } catch (NumberFormatException var22) {
               msg(sender, "command.srpevolution.error.invalid_arg");
               return;
            }

            SRPSaveData data = SRPSaveData.get(world);
            int id = SRPSaveData.getDimId(world);
            if (data.getEvolutionPhase(id) == -2) {
               msg(sender, "command.srpevolution.addpoints.error.phase_minus2");
               return;
            }

            if (data.getCooldown(world, id) != 0) {
               msg(sender, "command.srpevolution.addpoints.error.cooldown");
               return;
            }

            String nani = argString[1];
            int option = Integer.parseInt(nani);
            if (!data.getCanGain(id) && option > 0) {
               msg(sender, "command.srpevolution.addpoints.error.cannot_gain");
               return;
            }

            if (!data.getCanLoss(id) && option < 0) {
               msg(sender, "command.srpevolution.addpoints.error.cannot_lose");
               return;
            }

            boolean flagg = data.setTotalKills(SRPSaveData.getDimId(world), option, true, world, true, true, 47);
            if (flagg) {
               if (Math.abs(option) == 1) {
                  msg(sender, "command.srpevolution.addpoints.success.one", option);
               } else {
                  msg(sender, "command.srpevolution.addpoints.success.many", option);
               }

               return;
            }

            msg(sender, "command.srpevolution.error.generic");
            return;
         }

         if (argString[0].equals("setcooldown")) {
            try {
               String nani = argString[1];
               int var47 = Integer.parseInt(nani);
            } catch (NumberFormatException var23) {
               msg(sender, "command.srpevolution.error.invalid_arg");
               return;
            }

            String nani = argString[1];
            int option = Integer.parseInt(nani);
            if (option < 0) {
               msg(sender, "command.srpevolution.cooldown.error.negative");
               return;
            }

            SRPSaveData data = SRPSaveData.get(world);
            msg(sender, "command.srpevolution.cooldown.set", option);
            data.setCooldown(option, world, SRPSaveData.getDimId(world), false);
            return;
         }

         if (argString[0].equals("addcooldown")) {
            try {
               String nani = argString[1];
               int option = Integer.parseInt(nani);
            } catch (NumberFormatException var24) {
               msg(sender, "command.srpevolution.error.invalid_arg");
               return;
            }

            String nani = argString[1];
            int option = Integer.parseInt(nani);
            if (option < 0) {
               msg(sender, "command.srpevolution.cooldown.error.negative");
               return;
            }

            SRPSaveData data = SRPSaveData.get(world);
            msg(sender, "command.srpevolution.cooldown.set", option);
            data.setCooldown(option, world, SRPSaveData.getDimId(world), true);
            return;
         }

         if (argString[0].equals("setphase")) {
            try {
               String nani = argString[1];
               int count = Integer.parseInt(nani);
            } catch (NumberFormatException var26) {
               msg(sender, "command.srpevolution.error.invalid_arg");
               return;
            }

            String nani = argString[1];
            int option = Integer.parseInt(nani);
            SRPSaveData data = SRPSaveData.get(world);
            if (option >= 11) {
               msg(sender, "command.srpevolution.setphase.error.phase_too_high");
               return;
            }

            if (option <= -3) {
               msg(sender, "command.srpevolution.setphase.error.phase_too_low");
               return;
            }

            if (option == -1) {
               data.setEvolutionPhase(SRPSaveData.getDimId(world), (byte)option, true, world);
               data.setTotalKills(SRPSaveData.getDimId(world), 100 * option, false, world, true, 48);
            } else if (option == -2) {
               data.setTotalKills(SRPSaveData.getDimId(world), 100 * option, false, world, true, 49);
               data.setEvolutionPhase(SRPSaveData.getDimId(world), (byte)option, true, world);
            } else {
               data.setEvolutionPhase(SRPSaveData.getDimId(world), (byte)option, true, world);
            }

            if (argString.length == 2) {
               msg(sender, "command.srpevolution.setphase.changed_phase", argString[1]);
               return;
            }

            try {
               nani = argString[2];
               option = Integer.parseInt(nani);
            } catch (NumberFormatException var25) {
               msg(sender, "command.srpevolution.setphase.error.invalid_arg_evo");
               return;
            }

            nani = argString[2];
            option = Integer.parseInt(nani);
            if (option >= 6) {
               msg(sender, "command.srpevolution.setphase.changed_phase", argString[1]);
               msg(sender, "command.srpevolution.setphase.error.generation_too_high");
               return;
            }

            if (option <= -1) {
               msg(sender, "command.srpevolution.setphase.changed_phase", argString[1]);
               msg(sender, "command.srpevolution.setphase.error.generation_too_low");
               return;
            }

            data.setGeneration((byte)option, SRPSaveData.getDimId(world));
            data.setGenerationTime(0, SRPSaveData.getDimId(world));
            msg(sender, "command.srpevolution.setphase.changed_phase", argString[1]);
            msg(sender, "command.srpevolution.setphase.changed_generation", argString[2]);
            return;
         }

         msg(sender, "command.srpevolution.error.invalid_command");
      }

   }

   public List<String> func_184883_a(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos) {
      for(int i = 0; i < args.length; ++i) {
      }

      List<String> atm = new ArrayList();
      atm.add("evolutionlock_reset");
      atm.add("evolutionlock_unlockall");
      atm.add("evolutionlock_getlist");
      atm.add("toggle_evolutiongaining");
      atm.add("toggle_evolutionloss");
      atm.add("addpoints");
      atm.add("setcooldown");
      atm.add("getphase");
      atm.add("setphase");
      atm.add("addcooldown");
      return args.length == 1 ? CommandBase.func_175762_a(args, atm) : atm;
   }
}

