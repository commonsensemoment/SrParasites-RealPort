package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.ISuggestionProvider;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class SRPCommandNode {
   public static void register(CommandDispatcher<CommandSource> dispatcher) {
      dispatcher.register(Commands.literal("srpnodes")
              .requires(source -> source.hasPermission(2))
              .then(Commands.literal("viewall").executes(ctx -> viewAll(ctx.getSource())))
              .then(Commands.literal("clearworld").executes(ctx -> clearWorld(ctx.getSource())))
              .then(Commands.literal("setnode")
                      .then(Commands.argument("x", IntegerArgumentType.integer())
                              .suggests((ctx, builder) -> ISuggestionProvider.suggest(new String[]{String.valueOf(new BlockPos(ctx.getSource().getPosition()).getX())}, builder))
                              .then(Commands.argument("y", IntegerArgumentType.integer())
                                      .suggests((ctx, builder) -> ISuggestionProvider.suggest(new String[]{String.valueOf(new BlockPos(ctx.getSource().getPosition()).getY())}, builder))
                                      .then(Commands.argument("z", IntegerArgumentType.integer())
                                              .suggests((ctx, builder) -> ISuggestionProvider.suggest(new String[]{String.valueOf(new BlockPos(ctx.getSource().getPosition()).getZ())}, builder))
                                              .executes(ctx -> setNode(ctx.getSource(),
                                                      IntegerArgumentType.getInteger(ctx, "x"),
                                                      IntegerArgumentType.getInteger(ctx, "y"),
                                                      IntegerArgumentType.getInteger(ctx, "z")))))))
              .then(Commands.literal("removenode")
                      .then(Commands.argument("x", IntegerArgumentType.integer())
                              .suggests((ctx, builder) -> ISuggestionProvider.suggest(new String[]{String.valueOf(new BlockPos(ctx.getSource().getPosition()).getX())}, builder))
                              .then(Commands.argument("y", IntegerArgumentType.integer())
                                      .suggests((ctx, builder) -> ISuggestionProvider.suggest(new String[]{String.valueOf(new BlockPos(ctx.getSource().getPosition()).getY())}, builder))
                                      .then(Commands.argument("z", IntegerArgumentType.integer())
                                              .suggests((ctx, builder) -> ISuggestionProvider.suggest(new String[]{String.valueOf(new BlockPos(ctx.getSource().getPosition()).getZ())}, builder))
                                              .executes(ctx -> removeNode(ctx.getSource(),
                                                      IntegerArgumentType.getInteger(ctx, "x"),
                                                      IntegerArgumentType.getInteger(ctx, "y"),
                                                      IntegerArgumentType.getInteger(ctx, "z"))))))));
   }

   private static boolean checkActivated(CommandSource source) {
      if (!SRPConfigWorld.nodesActivated) {
         source.sendFailure(new StringTextComponent("Nodes are not activated"));
         return false;
      }
      if (!SRPConfigWorld.biomeRegster) {
         source.sendFailure(new StringTextComponent("Biome is not activated"));
         return false;
      }
      return true;
   }

   private static int viewAll(CommandSource source) {
      if (!checkActivated(source)) return 0;
      SRPWorldData data = SRPWorldData.get(source.getLevel());
      java.util.List<Integer> nodesX = data.getNodes("x");
      java.util.List<Integer> nodesY = data.getNodes("y");
      java.util.List<Integer> nodesZ = data.getNodes("z");
      java.util.List<Integer> nodesA = data.getNodes("a");
      StringBuilder out = new StringBuilder("Current nodes in the world (x, y, z, age): ");
      for (int i = 0; nodesX.size() > i; ++i) {
         out.append("[").append(nodesX.get(i)).append(", ")
                 .append(nodesY.get(i)).append(", ")
                 .append(nodesZ.get(i)).append(", ")
                 .append(nodesA.get(i)).append("] ");
      }
      source.sendSuccess(new StringTextComponent(out.toString()), false);
      return 1;
   }

   private static int clearWorld(CommandSource source) {
      if (!checkActivated(source)) return 0;
      SRPWorldData.get(source.getLevel()).clearNodeList();
      source.sendSuccess(new StringTextComponent("There are no longer nodes in this world"), false);
      return 1;
   }

   private static int setNode(CommandSource source, int x, int y, int z) {
      if (!checkActivated(source)) return 0;
      switch (ParasiteEventWorld.placeHeartInWorld(source.getLevel(), new BlockPos(x, y, z))) {
         case 1:
            source.sendSuccess(new StringTextComponent("Node placed at " + x + " " + y + " " + z), false);
            return 1;
         case 2:
            source.sendFailure(new StringTextComponent("Nodes cannot be placed in this dimension"));
            return 0;
         case 3:
            source.sendFailure(new StringTextComponent("Nodes are not activated"));
            return 0;
         case 4:
            source.sendFailure(new StringTextComponent("Biome is not activated"));
            return 0;
         case 5:
            source.sendFailure(new StringTextComponent("Node is too close to spawn point"));
            return 0;
         case 6:
            source.sendFailure(new StringTextComponent("Evolution Phase is not high enough to place a Node "));
            return 0;
         case 7:
            source.sendFailure(new StringTextComponent("Unable to find a place for the Node"));
            return 0;
         case 8:
            source.sendFailure(new StringTextComponent("Node is too close to another Node"));
            return 0;
         case 9:
            source.sendFailure(new StringTextComponent("Maximum number of Nodes reached"));
            return 0;
         default:
            source.sendFailure(new StringTextComponent("Unknown - Nodes "));
            return 0;
      }
   }

   private static int removeNode(CommandSource source, int x, int y, int z) {
      if (!checkActivated(source)) return 0;
      if (ParasiteEventWorld.removeHeartInWorld(source.getLevel(), new BlockPos(x, y, z))) {
         source.sendSuccess(new StringTextComponent("Node removed at " + x + " " + y + " " + z), false);
         return 1;
      } else {
         source.sendFailure(new StringTextComponent("Node cannot be removed at " + x + " " + y + " " + z));
         return 0;
      }
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] argString) throws CommandException {
      World world = sender.getLevel();
      if (!world.isClientSide) {
         if (!SRPConfigWorld.nodesActivated) {
            sender.sendFailure(new StringTextComponent("Nodes are not activated"));
            return;
         }

         if (!SRPConfigWorld.biomeRegster) {
            sender.sendFailure(new StringTextComponent("Biome is not activated"));
            return;
         }

         if (argString.length == 0) {
            sender.sendFailure(new StringTextComponent("Invalid argument"));
            return;
         }

         if (argString[0].equals("viewall")) {
            ParasiteEventWorld.checkNodeStatus(world);
            SRPWorldData data = SRPWorldData.get(world);
            ArrayList<Integer> nodesX = data.getNodes("x");
            ArrayList<Integer> nodesY = data.getNodes("y");
            ArrayList<Integer> nodesZ = data.getNodes("z");
            ArrayList<Integer> nodesA = data.getNodes("a");
            ArrayList<Integer> nodesT = data.getNodes("t");
            String out = "Current nodes in the world (x, y, z, age, type): \n";

            for(int i = 0; i < nodesX.size(); ++i) {
               out = out + "-> [" + nodesX.get(i) + ", " + nodesY.get(i) + ", " + nodesZ.get(i) + ", " + nodesA.get(i) + ", " + nodesT.get(i) + "] \n";
            }

            sender.sendFailure(new StringTextComponent(out));
            return;
         }

         if (argString[0].equals("clearworld")) {
            SRPWorldData data = SRPWorldData.get(world);
            data.clearNodeList();
            sender.sendFailure(new StringTextComponent("There are no longer nodes in this world"));
            return;
         }

         if (argString.length != 5) {
            sender.sendFailure(new StringTextComponent("Invalid argument"));
            return;
         }

         int x;
         int y;
         int z;
         int t;
         try {
            x = Integer.parseInt(argString[1]);
            y = Integer.parseInt(argString[2]);
            z = Integer.parseInt(argString[3]);
            t = Integer.parseInt(argString[4]);
         } catch (NumberFormatException var13) {
            sender.sendFailure(new StringTextComponent("Invalid argument"));
            return;
         }

         if (argString[0].equals("setnode")) {
            int typeB = 1;
            BlockPos posss = new BlockPos(x, y, z);
            if (world.getBiome(posss).func_76736_e()) {
               if (world.getBiome(posss).func_150561_m() == TempCategory.WARM) {
                  typeB = 1;
               } else {
                  typeB = 3;
               }
            } else if (world.getBiome(posss).func_150561_m() == TempCategory.COLD) {
               typeB = 4;
            } else if (world.getBiome(posss).func_150561_m() == TempCategory.WARM && !world.getBiome(posss).func_76738_d()) {
               typeB = 2;
            }

            int key = ParasiteEventWorld.placeHeartInWorld(world, posss, t != -1 && t <= 4 ? t : typeB);
            switch (key) {
               case 1:
                  sender.sendFailure(new StringTextComponent("Node placed at " + x + " " + y + " " + z));
                  break;
               case 2:
                  sender.sendFailure(new StringTextComponent("Nodes cannot be placed in this dimension"));
                  break;
               case 3:
                  sender.sendFailure(new StringTextComponent("Nodes are not activated"));
                  break;
               case 4:
                  sender.sendFailure(new StringTextComponent("Biome is not activated"));
                  break;
               case 5:
                  sender.sendFailure(new StringTextComponent("Node is too close to spawn point"));
                  break;
               case 6:
                  sender.sendFailure(new StringTextComponent("Evolution Phase or UD level is not high enough to place a Node "));
                  break;
               case 7:
                  sender.sendFailure(new StringTextComponent("Unable to find a place for the Node"));
                  break;
               case 8:
                  sender.sendFailure(new StringTextComponent("Node is too close to another Node"));
                  break;
               case 9:
                  sender.sendFailure(new StringTextComponent("Maximum number of Nodes reached"));
                  break;
               default:
                  sender.sendFailure(new StringTextComponent("Unknown - Nodes " + key));
            }

            return;
         }

         if (argString[0].equals("removenode")) {
            if (ParasiteEventWorld.removeHeartInWorld(world, new BlockPos(x, y, z))) {
               sender.sendFailure(new StringTextComponent("Node removed at " + x + " " + y + " " + z));
            } else {
               sender.sendFailure(new StringTextComponent("Node cannot be removed at " + x + " " + y + " " + z));
            }

            return;
         }
      }

   }

   public List<String> func_184883_a(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos) {
      List<String> atm = new ArrayList();
      if (args.length == 1) {
         atm.add("viewall");
         atm.add("clearworld");
         atm.add("setnode");
         atm.add("removenode");
      }

      if ((args[0].equals("setnode") || args[0].equals("removenode")) && args.length == 2) {
         atm.add("" + sender.blockPosition().getX());
      }

      if (args.length == 3) {
         atm.add("" + sender.blockPosition().getY());
      }

      if (args.length == 4) {
         atm.add("" + sender.blockPosition().getZ());
      }

      return args.length == 1 ? CommandBase.func_175762_a(args, atm) : atm;
   }
}

