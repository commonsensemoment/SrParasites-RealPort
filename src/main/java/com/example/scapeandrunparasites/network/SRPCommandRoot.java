package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.item.SRPSpawning;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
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

   public void execute(MinecraftServer server, ICommandSender sender, String[] argString) throws CommandException {
      World world = sender.getLevel();
      if (!world.isClientSide) {
         if (argString[0].equals("setgeneration")) {
            try {
               String nani = argString[1];
               int var23 = Integer.parseInt(nani);
            } catch (NumberFormatException var13) {
               sender.sendFailure(new StringTextComponent("Invalid arg"));
               return;
            }

            SRPSaveData data = SRPSaveData.get(world);
            int id = SRPSaveData.getDimId(world);
            String nani = argString[1];
            int option = Integer.parseInt(nani);
            if (option <= 5 && option >= 0) {
               data.setGeneration((byte)option, id);
               data.setGenerationTime((int)world.field_73011_w.getWorldTime(), id);
               sender.sendFailure(new StringTextComponent("Parasite Generation set to " + option));
               return;
            }

            sender.sendFailure(new StringTextComponent("Number too low or too high, please enter a number between 0 - 5"));
            return;
         }

         if (argString[0].equals("getgeneration")) {
            sender.sendFailure(new StringTextComponent("Current Parasite Generation " + SRPSaveData.get(world).getGeneration(SRPSaveData.getDimId(world))));
            return;
         }

         if (argString[0].equals("spawnmeteor")) {
            int x;
            int y;
            int z;
            int rad;
            try {
               x = Integer.parseInt(argString[1]);
               y = Integer.parseInt(argString[2]);
               z = Integer.parseInt(argString[3]);
               rad = Integer.parseInt(argString[4]);
            } catch (NumberFormatException var15) {
               sender.sendFailure(new StringTextComponent("Invalid/Missing argument"));
               return;
            }

            ParasiteSummon.spawnMeteor(x, y, z, rad, rad, world);
         } else {
            if (argString[0].equals("readconfigurationfile")) {
               try {
                  if (SRPConfig.readConfig() && SRPConfigMobs.readConfig() && SRPConfigSystems.readConfig() && SRPConfigWorld.readConfig()) {
                     SRPAttributes.reset();
                     SRPAttributes.init();
                     SRPBlocks.init();
                     SRPBiomes.clearMobSpawnList();
                     SRPSpawning.initBiome();
                     SRPSpawning.removeInit();
                     SRPSpawning.init();
                     sender.sendFailure(new StringTextComponent("Configutarion files were read successfully \n NOTE: Does not work for all options, such as registry or client-side options"));
                  }
               } catch (Exception e) {
                  SRPMain.logger.log(Level.ERROR, "Problem while reading configuration file", e);
                  sender.sendFailure(new StringTextComponent("There was a problem while reading configuration file, check inputs \n NOTE: Does not work for all options, such as registry or client-side options"));
               }

               return;
            }

            if (argString[0].equals("toggle_dotiledrops")) {
               boolean current = !SRPConfig.doTileDrops;
               SRPConfig.doTileDrops = current;
               sender.sendFailure(new StringTextComponent("Current doTileDrop value is " + current));
               return;
            }

            if (argString[0].equals("toggle_domobevolution")) {
               boolean current = !ParasiteEventEntity.canSpawnNext;
               ParasiteEventEntity.canSpawnNext = current;
               sender.sendFailure(new StringTextComponent("Current doMobEvolution value is " + current));
               return;
            }

            if (argString[0].equals("resetdatafile")) {
               SRPWorldData data = SRPWorldData.get(world);
               data.resetInstance(world);
               sender.sendFailure(new StringTextComponent("Data file of this dimension has been reset"));
               return;
            }

            if (argString[0].equals("parasites")) {
               List<Entity> serverList = world.field_72996_f;
               int count = 0;

               for(int x = 0; x < serverList.size(); ++x) {
                  if (serverList.get(x) instanceof EntityParasiteBase) {
                     ++count;
                  }
               }

               int players = world.players.size();
               players *= SRPConfig.worldMobCapPlusPlayer;
               SRPSaveData data = SRPSaveData.get(world);
               int id = SRPSaveData.getDimId(world);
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

               sender.sendFailure(new StringTextComponent(" ====== \n -> Dislodgment code: \n" + atm + " \n -> Current Parasite Mob Cap: " + (SRPConfig.worldMobCap + players) + " \n -> Number of current parasites: " + count));
               return;
            }
         }
      }

   }

   public List<String> func_184883_a(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos) {
      List<String> atm = new ArrayList();
      if (args.length == 1) {
         atm.add("parasites");
         atm.add("spawnmeteor");
         atm.add("readconfigurationfile");
         atm.add("resetdatafile");
         atm.add("toggle_dotiledrops");
         atm.add("toggle_domobevolution");
         atm.add("setgeneration");
         atm.add("getgeneration");
      }

      if (args[0].equals("spawnmeteor") && args.length == 2) {
         atm.add("" + sender.blockPosition().getX());
      }

      if (args.length == 3) {
         atm.add("" + sender.blockPosition().getY());
      }

      if (args.length == 4) {
         atm.add("" + sender.blockPosition().getZ());
      }

      if (args.length == 5) {
         atm.add("" + (new Random()).nextInt(130));
      }

      return args.length == 1 ? CommandBase.func_175762_a(args, atm) : atm;
   }
}

