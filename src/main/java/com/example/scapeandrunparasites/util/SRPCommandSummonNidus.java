package com.example.scapeandrunparasites.util;

import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteNexusProtection1;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;

public class SRPCommandSummonNidus extends CommandBase {
   public String getName() {
      return "srp_summon_nidus";
   }

   public String getUsage(ICommandSender sender) {
      return "/srp_summon_nidus [x y z] [stage]";
   }

   public int func_82362_a() {
      return 2;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
      World world = sender.getLevel();
      if (world.isClientSide) {
         sender.sendFailure(new StringTextComponent("This command must be run server-side."));
      } else {
         int stage = 1;
         BlockPos pos;
         if (args.length == 0) {
            pos = sender.blockPosition();
         } else {
            if (args.length != 3 && args.length != 4) {
               throw new WrongUsageException(this.getUsage(sender), new Object[0]);
            }

            pos = func_175757_a(sender, args, 0, false);
            if (args.length == 4) {
               stage = func_180528_a(args[3], 1);
            }
         }

         boolean generated = (new WorldGenParasiteNexusProtection1(false, stage)).generate(world, new Random(), pos.below());
         sender.sendFailure(new StringTextComponent(generated ? "Generated Nidus/Nexus protection structure at " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " with stage " + stage : "Nidus/Nexus protection structure generation returned false."));
      }
   }

   public List<String> func_184883_a(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos targetPos) {
      if (args.length >= 1 && args.length <= 3) {
         return func_175771_a(args, 0, targetPos);
      } else {
         return args.length == 4 ? func_71530_a(args, new String[]{"1", "2", "3", "4"}) : Collections.emptyList();
      }
   }
}
