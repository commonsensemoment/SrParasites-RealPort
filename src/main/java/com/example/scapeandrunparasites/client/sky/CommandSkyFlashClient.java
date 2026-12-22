package com.example.scapeandrunparasites.client.sky;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CommandSkyFlashClient extends CommandBase {
   public String getName() {
      return "Apophis";
   }

   public String getUsage(ICommandSender s) {
      return "/Apophis [ticks] [span] [alt] [count] [bank]";
   }

   public int func_82362_a() {
      return 0;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
      int ticks = 15;
      double span = (double)180.0F;
      double alt = (double)120.0F;
      int count = 10;
      float bank = -15.0F;
      if (args.length > 0) {
         ticks = net.minecraft.util.math.MathHelper.clamp(Integer.parseInt(args[0]), 1, 600);
      }

      if (args.length > 1) {
         span = func_175765_c(args[1]);
      }

      if (args.length > 2) {
         alt = func_175765_c(args[2]);
      }

      if (args.length > 3) {
         count = net.minecraft.util.math.MathHelper.clamp(Integer.parseInt(args[3]), 1, 100);
      }

      if (args.length > 4) {
         bank = (float)func_175765_c(args[4]);
      }

      if (Minecraft.getInstance().level != null) {
         Random rng = new Random();

         for(int i = 0; i < count; ++i) {
            double yawOffsetDeg = rng.nextDouble() * (double)120.0F - (double)60.0F;
            double forwardOffset = rng.nextDouble() * (double)200.0F - (double)100.0F;
            double lateralOffset = rng.nextDouble() * (double)300.0F - (double)150.0F;
            double altJitter = alt + rng.nextDouble() * (double)60.0F - (double)30.0F;
            float bankJitter = bank + (float)(rng.nextDouble() * (double)20.0F - (double)10.0F);
            SkyFlashRenderer.triggerOffset(ticks, span, altJitter, bankJitter, yawOffsetDeg, forwardOffset, lateralOffset);
         }

         sender.sendFailure(new StringTextComponent(String.format("%d %dt %.1f %.1f", count, ticks, span, alt)));
      }
   }
}
