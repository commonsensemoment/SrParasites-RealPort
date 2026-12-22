package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

public class SRPCommandUDevelopment implements ICommand {
   private final List aliases = new ArrayList();

   private static void msg(ICommandSender sender, String key, Object... args) {
      sender.sendFailure(new TranslationTextComponent(key, args));
   }

   public SRPCommandUDevelopment() {
      this.aliases.add("srpudevelopment");
   }

   public int compareTo(ICommand arg0) {
      return 0;
   }

   public String getName() {
      return "srpudevelopment";
   }

   public String getUsage(ICommandSender sender) {
      return "srpudevelopment <text>";
   }

   public List<String> func_71514_a() {
      return this.aliases;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] argString) throws CommandException {
      World world = sender.getLevel();
      if (!world.isClientSide) {
         if (!SRPConfigSystems.useEvolution) {
            sender.sendFailure(new StringTextComponent("Evolution levels are not active"));
            return;
         }

         if (argString.length == 0) {
            sender.sendFailure(new StringTextComponent("Invalid argument"));
            return;
         }

         if (argString[0].equals("getlevel")) {
            SRPSaveData data = SRPSaveData.get(world);
            int id = SRPSaveData.getDimId(world);
            sender.sendFailure(new StringTextComponent(" ======> \n -> Current Ubiquitous Development Level: " + data.getDeveLevel()));
            return;
         }

         if (argString[0].equals("setlevel")) {
            try {
               String nani = argString[1];
               int nani2 = Integer.parseInt(nani);
            } catch (NumberFormatException var12) {
               sender.sendFailure(new StringTextComponent("Invalid arg"));
               return;
            }

            String nani = argString[1];
            int option = Integer.parseInt(nani);
            SRPSaveData data = SRPSaveData.get(world);
            if (option >= 5) {
               sender.sendFailure(new StringTextComponent("Invalid argument: level too high"));
               return;
            }

            if (option <= -1) {
               sender.sendFailure(new StringTextComponent("Invalid argument: level too low"));
               return;
            }

            SRPSaveData.falseLevel = option;
            sender.sendFailure(new StringTextComponent("Changed Ubiquitous Development Level to " + argString[1]));
            sender.sendFailure(new StringTextComponent("Set this value to 0 to remove fake level"));
            return;
         }

         if (argString[0].equals("viewalldims")) {
            SRPSaveData data = SRPSaveData.get(world, -1);
            ArrayList<Integer> phases = data.getColonies("p");
            ArrayList<Integer> dims = data.getColonies("d");
            ArrayList<Integer> kills = data.getColonies("k");
            ArrayList<Integer> gen = data.getColonies("g");
            String out = "Current Parasite progress in dimensions \n (id, phase, points, generation): \n";

            for(int i = 0; i < dims.size(); ++i) {
               out = out + "-> [" + dims.get(i) + ", " + phases.get(i) + ", " + kills.get(i) + ", " + gen.get(i) + "] \n";
            }

            sender.sendFailure(new StringTextComponent(out));
            return;
         }

         if (argString[0].equals("setdimevolution")) {
            try {
               String nani = argString[1];
               String nani2 = argString[2];
               int option = Integer.parseInt(nani);
               int kills = Integer.parseInt(nani2);
            } catch (NumberFormatException var14) {
               msg(sender, "command.srpevolution.error.invalid_arg");
               return;
            }

            String nani = argString[1];
            String nani2 = argString[2];
            int id = Integer.parseInt(nani);
            int phase = Integer.parseInt(nani2);
            SRPSaveData data = SRPSaveData.get(world);
            if (phase >= 11) {
               msg(sender, "command.srpevolution.setphase.error.phase_too_high");
               return;
            }

            if (phase <= -3) {
               msg(sender, "command.srpevolution.setphase.error.phase_too_low");
               return;
            }

            if (phase == -1) {
               data.setEvolutionPhase(id, (byte)phase, true, world);
               data.setTotalKills(id, 100 * phase, false, world, true, 50);
            } else if (phase == -2) {
               data.setTotalKills(id, 100 * phase, false, world, true, 51);
               data.setEvolutionPhase(id, (byte)phase, true, world);
            } else {
               data.setEvolutionPhase(id, (byte)phase, true, world);
            }

            if (argString.length == 3) {
               msg(sender, "command.srpevolution.getphase.dimension", argString[1]);
               msg(sender, "command.srpevolution.setphase.changed_phase", argString[2]);
               return;
            }

            try {
               nani = argString[3];
               int out = Integer.parseInt(nani);
            } catch (NumberFormatException var13) {
               msg(sender, "command.srpevolution.setphase.error.invalid_arg_evo");
               return;
            }

            nani = argString[3];
            int option = Integer.parseInt(nani);
            if (option >= 6) {
               msg(sender, "command.srpevolution.setphase.changed_phase", argString[3]);
               msg(sender, "command.srpevolution.setphase.error.generation_too_high");
               return;
            }

            if (option <= -1) {
               msg(sender, "command.srpevolution.setphase.changed_phase", argString[3]);
               msg(sender, "command.srpevolution.setphase.error.generation_too_low");
               return;
            }

            data.setGeneration((byte)option, id);
            data.setGenerationTime(0, id);
            msg(sender, "command.srpevolution.getphase.dimension", argString[1]);
            msg(sender, "command.srpevolution.setphase.changed_phase", argString[2]);
            msg(sender, "command.srpevolution.setphase.changed_generation", argString[3]);
            return;
         }

         sender.sendFailure(new StringTextComponent("Invalid command"));
      }

   }

   public boolean func_184882_a(MinecraftServer server, ICommandSender sender) {
      return sender.hasPermission(2, this.getName());
   }

   public List<String> func_184883_a(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos) {
      for(int i = 0; i < args.length; ++i) {
      }

      List<String> atm = new ArrayList();
      atm.add("getlevel");
      atm.add("setlevel");
      atm.add("viewalldims");
      atm.add("setdimevolution");
      return args.length == 1 ? CommandBase.func_175762_a(args, atm) : atm;
   }

   public boolean func_82358_a(String[] args, int index) {
      return false;
   }
}
