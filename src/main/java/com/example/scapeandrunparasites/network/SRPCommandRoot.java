package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.example.scapeandrunparasites.init.SRPSpawning;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.Entity;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;
import org.apache.logging.log4j.Level;

public class SRPCommandRoot {
   public static void register(CommandDispatcher<CommandSource> dispatcher) {
      dispatcher.register(Commands.literal("srparasites")
              .requires(source -> source.hasPermission(2))
              .then(Commands.literal("readconfigurationfile").executes(ctx -> readConfigFile(ctx.getSource())))
              .then(Commands.literal("toggle_dotiledrops").executes(ctx -> toggleDoTileDrops(ctx.getSource())))
              .then(Commands.literal("toggle_domobevolution").executes(ctx -> toggleDoMobEvolution(ctx.getSource())))
              .then(Commands.literal("getbeckonlimit").executes(ctx -> getBeckonLimit(ctx.getSource())))
              .then(Commands.literal("resetdatafile").executes(ctx -> resetDataFile(ctx.getSource())))
              .then(Commands.literal("parasites").executes(ctx -> listParasites(ctx.getSource())))
              .then(Commands.literal("setbeckonlimit")
                      .then(Commands.argument("limit", IntegerArgumentType.integer())
                              .executes(ctx -> setBeckonLimit(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "limit"))))));
   }

   private static int readConfigFile(CommandSource source) {
      try {
         // 1.16.5 ForgeConfigSpec reloads automatically from disk; re-initialize runtime caches
         SRPAttributes.reset();
         SRPAttributes.init();
         SRPBlocks.init();
         SRPSpawning.init();
         source.sendSuccess(new StringTextComponent("Configuration files were reloaded successfully \n NOTE: Does not work for all options, such as registry or client-side options"), false);
         return 1;
      } catch (Exception e) {
         SRPMain.LOGGER.log(Level.ERROR, "Problem while reloading configuration file", e);
         source.sendFailure(new StringTextComponent("There was a problem while reloading configuration file, check inputs \n NOTE: Does not work for all options, such as registry or client-side options"));
      }
      return 0;
   }

   private static int toggleDoTileDrops(CommandSource source) {
      boolean current = !SRPConfig.doTileDrops;
      SRPConfig.doTileDrops = current;
      source.sendSuccess(new StringTextComponent("Current doTileDrop value is " + current), false);
      return 1;
   }

   private static int toggleDoMobEvolution(CommandSource source) {
      boolean current = !ParasiteEventEntity.canSpawnNext;
      ParasiteEventEntity.canSpawnNext = current;
      source.sendSuccess(new StringTextComponent("Current doMobEvolution value is " + current), false);
      return 1;
   }

   private static int getBeckonLimit(CommandSource source) {
      SRPWorldData data = SRPWorldData.get(source.getLevel());
      source.sendSuccess(new StringTextComponent("Current number of Beckons in this dimension spawned by RS: " + data.getCurrentV()), false);
      return 1;
   }

   private static int resetDataFile(CommandSource source) {
      ServerWorld world = source.getLevel();
      SRPWorldData data = SRPWorldData.get(world);
      data.resetInstance(world);
      source.sendSuccess(new StringTextComponent("Data file of this dimension has been reset"), false);
      return 1;
   }

   private static int listParasites(CommandSource source) {
      ServerWorld world = source.getLevel();
      int count = 0;
      for (Entity entity : world.getAllEntities()) {
         if (entity instanceof EntityParasiteBase) {
            ++count;
         }
      }
      int players = world.players().size() * SRPConfig.worldMobCapPlusPlayer;
      source.sendSuccess(new StringTextComponent(" ====== \n -> Current Parasite Mob Cap: " + (SRPConfig.worldMobCap + players) + " \n -> Number of current parasites: " + count), false);
      return 1;
   }

   private static int setBeckonLimit(CommandSource source, int option) {
      SRPWorldData data = SRPWorldData.get(source.getLevel());
      source.sendSuccess(new StringTextComponent("Current number of Beckons in this dimension spawned by RS was set to " + option), false);
      data.setCurrentV(option);
      return 1;
   }
}

