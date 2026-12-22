package com.example.scapeandrunparasites.network;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.ISuggestionProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;

public class SRPCommand {
   public static void register(CommandDispatcher<CommandSource> dispatcher) {
      dispatcher.register(build("conjure"));
      dispatcher.register(build("conj"));
   }

   private static LiteralArgumentBuilder<CommandSource> build(String name) {
      return Commands.literal(name)
              .requires(source -> source.hasPermission(2))
              .then(Commands.argument("entity", StringArgumentType.word())
                      .suggests((ctx, builder) -> ISuggestionProvider.suggest(new String[]{"sentry", "carrier_heavy"}, builder))
                      .executes(ctx -> execute(ctx.getSource(), StringArgumentType.getString(ctx, "entity"))));
   }

   private static int execute(CommandSource source, String entityName) {
      ServerWorld world = source.getLevel();
      source.sendSuccess(new StringTextComponent("Conjuring: [" + entityName + "]"), false);
      ResourceLocation id = new ResourceLocation("srparasites:" + entityName);
      if (ForgeRegistries.ENTITIES.containsKey(id)) {
         EntityType<?> type = ForgeRegistries.ENTITIES.getValue(id);
         Entity conjuredEntity = type != null ? type.create(world) : null;
         if (conjuredEntity != null) {
            Entity senderEntity = source.getEntity();
            if (senderEntity != null) {
               conjuredEntity.copyPosition(senderEntity);
            } else {
               conjuredEntity.setPos(source.getPosition().x, source.getPosition().y, source.getPosition().z);
            }
            world.addFreshEntity(conjuredEntity);
            return 1;
         }
      }
      source.sendFailure(new StringTextComponent("Entity not found"));
      return 0;
   }

   public List<String> func_184883_a(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos) {
      List<String> atm = new ArrayList();
      atm.add("sentry");
      atm.add("carrier_heavy");
      return args.length == 1 ? CommandBase.func_175762_a(args, atm) : atm;
   }
}

