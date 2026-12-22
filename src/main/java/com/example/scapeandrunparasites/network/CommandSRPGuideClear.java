package com.example.scapeandrunparasites.network;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.StringTextComponent;

public class CommandSRPGuideClear extends CommandBase {
   public String getName() {
      return "srpguideclear";
   }

   public String getUsage(ICommandSender sender) {
      return "/srpguideclear";
   }

   public int func_82362_a() {
      return 2;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
      if (!(sender instanceof ServerPlayerEntity)) {
         sender.sendFailure(new StringTextComponent("Players only."));
      } else {
         server.func_71187_D().func_71556_a(sender, "srpguide clear");
      }
   }
}
