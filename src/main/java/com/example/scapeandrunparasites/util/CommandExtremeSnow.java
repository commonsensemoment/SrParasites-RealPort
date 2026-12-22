package com.example.scapeandrunparasites.util;

import com.example.scapeandrunparasites.network.ExtremeSnowNetwork;
import com.example.scapeandrunparasites.world.ExtremeSnowData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class CommandExtremeSnow extends CommandBase {
   public String getName() {
      return "srp_extremesnow";
   }

   public String getUsage(ICommandSender s) {
      return "/srp_extremesnow <on|off|toggle> [intensity 0..1] [anywhere 0|1] [windDeg 0..359] [windSpeed 0..1]";
   }

   public int func_82362_a() {
      return 2;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
      if (args.length < 1) {
         throw new WrongUsageException(this.getUsage(sender), new Object[0]);
      } else {
         World world = sender.getLevel();
         if (!world.isClientSide) {
            ExtremeSnowData data = ExtremeSnowData.get(world);
            boolean enabled;
            if ("on".equalsIgnoreCase(args[0])) {
               enabled = true;
            } else if ("off".equalsIgnoreCase(args[0])) {
               enabled = false;
            } else {
               if (!"toggle".equalsIgnoreCase(args[0])) {
                  throw new WrongUsageException(this.getUsage(sender), new Object[0]);
               }

               enabled = !data.isEnabled();
            }

            float intensity = args.length >= 2 ? (float)func_175756_a(args[1], (double)0.0F, (double)1.0F) : data.getIntensity();
            boolean anywhere = args.length >= 3 ? net.minecraft.util.math.MathHelper.clamp(Integer.parseInt(args[2]), 0, 1) == 1 : data.isForceAnywhere();
            float windDeg = args.length >= 4 ? (float)func_175756_a(args[3], (double)0.0F, (double)359.0F) : data.getWindDeg();
            float windSpeed = args.length >= 5 ? (float)func_175756_a(args[4], (double)0.0F, (double)1.0F) : data.getWindSpeed();
            data.setEnabled(enabled);
            data.setIntensity(intensity);
            data.setForceAnywhere(anywhere);
            data.setWindDeg(windDeg);
            data.setWindSpeed(windSpeed);
            data.setDirty();
            if (world instanceof ServerWorld) {
               ExtremeSnowNetwork.broadcast((ServerWorld)world, enabled, intensity, anywhere, windDeg, windSpeed);
            }

            func_152373_a(sender, this, String.format("Extreme Snow: %s (intensity=%.2f, anywhere=%s, windDeg=%.0f, windSpeed=%.2f)", enabled ? "ON" : "OFF", intensity, anywhere, windDeg, windSpeed), new Object[0]);
         }
      }
   }
}
