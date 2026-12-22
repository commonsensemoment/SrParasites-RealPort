package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;

public class SRPCommandBestiaryStats implements ICommand {
   private final List<String> aliases = new ArrayList();

   public SRPCommandBestiaryStats() {
      this.aliases.add("srpstats");
      this.aliases.add("srpbestiarystats");
   }

   public int compareTo(ICommand other) {
      return this.getName().compareTo(other.getName());
   }

   public String getName() {
      return "srpbestiarystats";
   }

   public String getUsage(ICommandSender sender) {
      return "/srpbestiarystats clear [player]";
   }

   public List<String> func_71514_a() {
      return this.aliases;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
      if (args.length >= 1 && "clear".equalsIgnoreCase(args[0])) {
         ServerPlayerEntity target;
         if (args.length >= 2) {
            target = server.getPlayerList().func_152612_a(args[1]);
            if (target == null) {
               sender.sendFailure(new TranslationTextComponent("commands.srparasites.bestiary_stats.player_not_found", new Object[]{args[1]}));
               return;
            }
         } else {
            if (!(sender.func_174793_f() instanceof ServerPlayerEntity)) {
               sender.sendFailure(new TranslationTextComponent("commands.srparasites.bestiary_stats.console_requires_player", new Object[0]));
               return;
            }

            target = (ServerPlayerEntity)sender.func_174793_f();
         }

         IBestiaryProgress prog = (IBestiaryProgress)target.getCapability(BestiaryCapability.CAP, (Direction)null);
         if (prog == null) {
            sender.sendFailure(new TranslationTextComponent("commands.srparasites.bestiary_stats.cap_missing", new Object[]{target.getString()}));
         } else {
            prog.clearStatsPageData();
            sender.sendFailure(new TranslationTextComponent("commands.srparasites.bestiary_stats.cleared_other", new Object[]{target.getString()}));
            if (sender.func_174793_f() != target) {
               target.sendFailure(new TranslationTextComponent("commands.srparasites.bestiary_stats.cleared_self", new Object[0]));
            }

         }
      } else {
         sender.sendFailure(new TranslationTextComponent("commands.srparasites.bestiary_stats.usage", new Object[]{this.getUsage(sender)}));
      }
   }

   public boolean func_184882_a(MinecraftServer server, ICommandSender sender) {
      return sender.hasPermission(2, this.getName());
   }

   public List<String> func_184883_a(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos) {
      List<String> out = new ArrayList();
      if (args.length == 1) {
         out.add("clear");
         return CommandBase.func_175762_a(args, out);
      } else {
         return args.length == 2 ? CommandBase.func_71530_a(args, server.func_71213_z()) : out;
      }
   }

   public boolean func_82358_a(String[] args, int index) {
      return index == 1;
   }
}
