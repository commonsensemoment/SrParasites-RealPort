package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.ISuggestionProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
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
}

