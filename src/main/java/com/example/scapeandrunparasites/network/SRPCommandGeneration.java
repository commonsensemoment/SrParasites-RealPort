package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;

public class SRPCommandGeneration implements ICommand {
   private final List aliases = new ArrayList();

   public SRPCommandGeneration() {
      this.aliases.add("srpgeneration");
   }

   public int compareTo(ICommand arg0) {
      return 0;
   }

   public String getName() {
      return "srpgeneration";
   }

   public String getUsage(ICommandSender sender) {
      return "srpgeneration <text>";
   }

   public List<String> func_71514_a() {
      return this.aliases;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] argString) throws CommandException {
      World world = sender.getLevel();
      if (!world.isClientSide) {
         if (!SRPConfigSystems.generationUse) {
            sender.sendFailure(new StringTextComponent("Generation is not active"));
            return;
         }

         if (argString.length == 0) {
            sender.sendFailure(new StringTextComponent("Invalid argument"));
            return;
         }

         if (argString[0].equals("setgeneration")) {
            try {
               String nani = argString[1];
               int var17 = Integer.parseInt(nani);
            } catch (NumberFormatException var10) {
               sender.sendFailure(new StringTextComponent("Invalid arg"));
               return;
            }

            String nani = argString[1];
            int option = Integer.parseInt(nani);
            SRPSaveData data = SRPSaveData.get(world);
            if (option >= 6) {
               sender.sendFailure(new StringTextComponent("Invalid argument: generation too high"));
               return;
            }

            if (option <= -1) {
               sender.sendFailure(new StringTextComponent("Invalid argument: generation too low"));
               return;
            }

            data.setGeneration((byte)option, SRPSaveData.getDimId(world));
            data.setGenerationTime(0, SRPSaveData.getDimId(world));
            sender.sendFailure(new StringTextComponent("Changed Generation of Parasites to " + argString[1]));
            return;
         }

         if (argString[0].equals("getgeneration")) {
            SRPSaveData data = SRPSaveData.get(world);
            sender.sendFailure(new StringTextComponent("Current Generation of Parasites: " + data.getGeneration(SRPSaveData.getDimId(world))));
            return;
         }

         if (argString[0].equals("addticks")) {
            try {
               String nani = argString[1];
               int option = Integer.parseInt(nani);
            } catch (NumberFormatException var11) {
               sender.sendFailure(new StringTextComponent("Invalid arg"));
               return;
            }

            String nani = argString[1];
            int option = Integer.parseInt(nani);
            SRPSaveData data = SRPSaveData.get(world);
            int id = SRPSaveData.getDimId(world);
            int value = data.getGenerationTime(id) + option;
            data.setGenerationTime(value, id);
            sender.sendFailure(new StringTextComponent("Added: " + option + " to the current Time"));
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
      atm.add("setgeneration");
      atm.add("getgeneration");
      atm.add("addticks");
      return args.length == 1 ? CommandBase.func_175762_a(args, atm) : atm;
   }

   public boolean func_82358_a(String[] args, int index) {
      return false;
   }
}
