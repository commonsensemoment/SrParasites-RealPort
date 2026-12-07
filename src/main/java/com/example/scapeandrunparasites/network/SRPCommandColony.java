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

public class SRPCommandColony {
   public static void register(CommandDispatcher<CommandSource> dispatcher) {
      dispatcher.register(Commands.literal("srpcolonies")
              .requires(source -> source.hasPermission(2))
              .then(Commands.literal("viewall").executes(ctx -> viewAll(ctx.getSource())))
              .then(Commands.literal("resetglobaladaptation").executes(ctx -> resetGlobalAdaptation(ctx.getSource())))
              .then(Commands.literal("viewallglobaladaptation").executes(ctx -> viewAllGlobalAdaptation(ctx.getSource())))
              .then(Commands.literal("clearworld").executes(ctx -> clearWorld(ctx.getSource())))
              .then(Commands.literal("setcolony")
                      .then(Commands.argument("x", IntegerArgumentType.integer())
                              .suggests((ctx, builder) -> ISuggestionProvider.suggest(new String[]{String.valueOf(new BlockPos(ctx.getSource().getPosition()).getX())}, builder))
                              .then(Commands.argument("y", IntegerArgumentType.integer())
                                      .suggests((ctx, builder) -> ISuggestionProvider.suggest(new String[]{String.valueOf(new BlockPos(ctx.getSource().getPosition()).getY())}, builder))
                                      .then(Commands.argument("z", IntegerArgumentType.integer())
                                              .suggests((ctx, builder) -> ISuggestionProvider.suggest(new String[]{String.valueOf(new BlockPos(ctx.getSource().getPosition()).getZ())}, builder))
                                              .executes(ctx -> setColony(ctx.getSource(),
                                                      IntegerArgumentType.getInteger(ctx, "x"),
                                                      IntegerArgumentType.getInteger(ctx, "y"),
                                                      IntegerArgumentType.getInteger(ctx, "z")))))))
              .then(Commands.literal("removecolony")
                      .then(Commands.argument("x", IntegerArgumentType.integer())
                              .suggests((ctx, builder) -> ISuggestionProvider.suggest(new String[]{String.valueOf(new BlockPos(ctx.getSource().getPosition()).getX())}, builder))
                              .then(Commands.argument("y", IntegerArgumentType.integer())
                                      .suggests((ctx, builder) -> ISuggestionProvider.suggest(new String[]{String.valueOf(new BlockPos(ctx.getSource().getPosition()).getY())}, builder))
                                      .then(Commands.argument("z", IntegerArgumentType.integer())
                                              .suggests((ctx, builder) -> ISuggestionProvider.suggest(new String[]{String.valueOf(new BlockPos(ctx.getSource().getPosition()).getZ())}, builder))
                                              .executes(ctx -> removeColony(ctx.getSource(),
                                                      IntegerArgumentType.getInteger(ctx, "x"),
                                                      IntegerArgumentType.getInteger(ctx, "y"),
                                                      IntegerArgumentType.getInteger(ctx, "z"))))))));
   }

   private static boolean checkActivated(CommandSource source) {
      if (!SRPConfigWorld.coloniesActivated) {
         source.sendFailure(new StringTextComponent("Colonies are not activated"));
         return false;
      }
      return true;
   }

   private static int viewAll(CommandSource source) {
      if (!checkActivated(source)) return 0;
      ServerWorld world = source.getLevel();
      SRPWorldData data = SRPWorldData.get(world);
      java.util.List<Integer> coloniessX = data.getColonies("x");
      java.util.List<Integer> coloniessY = data.getColonies("y");
      java.util.List<Integer> coloniessZ = data.getColonies("z");
      java.util.List<Integer> coloniessA = data.getColonies("a");
      StringBuilder out = new StringBuilder("Current colonies in the world (x, y, z, points): ");
      for (int i = 0; coloniessX.size() > i; ++i) {
         out.append("[").append(coloniessX.get(i)).append(", ")
                 .append(coloniessY.get(i)).append(", ")
                 .append(coloniessZ.get(i)).append(", ")
                 .append(coloniessA.get(i)).append("] ");
      }
      source.sendSuccess(new StringTextComponent(out.toString()), false);
      return 1;
   }

   private static int resetGlobalAdaptation(CommandSource source) {
      if (!checkActivated(source)) return 0;
      SRPWorldData.get(source.getLevel()).resetGlobalAdaptation();
      source.sendSuccess(new StringTextComponent("Global adaptation has been reset"), false);
      return 1;
   }

   private static int viewAllGlobalAdaptation(CommandSource source) {
      if (!checkActivated(source)) return 0;
      SRPWorldData data = SRPWorldData.get(source.getLevel());
      java.util.List<Integer> a = data.getAdaptationI();
      java.util.List<String> b = data.getAdaptationS();
      StringBuilder out = new StringBuilder("Current global adaptation (Damage type, points): ");
      for (int i = 0; a.size() > i; ++i) {
         out.append("[").append(b.get(i)).append(", ").append(a.get(i)).append("] ");
      }
      source.sendSuccess(new StringTextComponent(out.toString()), false);
      return 1;
   }

   private static int clearWorld(CommandSource source) {
      if (!checkActivated(source)) return 0;
      SRPWorldData.get(source.getLevel()).clearColonyList();
      source.sendSuccess(new StringTextComponent("There are no longer colonies in this world"), false);
      return 1;
   }

   private static int setColony(CommandSource source, int x, int y, int z) {
      if (!checkActivated(source)) return 0;
      switch (ParasiteEventWorld.placeColonyInWorld(source.getLevel(), new BlockPos(x, y, z))) {
         case 1:
            source.sendSuccess(new StringTextComponent("Colony placed at " + x + " " + y + " " + z), false);
            return 1;
         case 2:
            source.sendFailure(new StringTextComponent("Colonies cannot be placed in this dimension"));
            return 0;
         case 3:
            source.sendFailure(new StringTextComponent("Colonies are not activated"));
            return 0;
         case 4:
            source.sendFailure(new StringTextComponent("Evolution Phase is not high enough to place a Colony"));
            return 0;
         case 5:
            source.sendFailure(new StringTextComponent("Unable to find a place for the Colony "));
            return 0;
         case 6:
            source.sendFailure(new StringTextComponent("Colony too close to another Colony "));
            return 0;
         case 7:
            source.sendFailure(new StringTextComponent("Maximum number of Colonies reached "));
            return 0;
         default:
            source.sendFailure(new StringTextComponent("Unknown - Colonies "));
            return 0;
      }
   }

   private static int removeColony(CommandSource source, int x, int y, int z) {
      if (!checkActivated(source)) return 0;
      if (ParasiteEventWorld.removeColonyInWorld(source.getLevel(), new BlockPos(x, y, z))) {
         source.sendSuccess(new StringTextComponent("Colony removed at " + x + " " + y + " " + z), false);
         return 1;
      } else {
         source.sendFailure(new StringTextComponent("Colony cannot be removed at " + x + " " + y + " " + z));
         return 0;
      }
   }
}

