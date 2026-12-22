package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.init.SRPBiomes;
import java.lang.reflect.Method;
import java.util.Arrays;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.server.ServerWorld;

public class CommandHarlequinHere extends CommandBase {
   public String getName() {
      return "harlequin_here";
   }

   public String getUsage(ICommandSender sender) {
      return "/harlequin_here [radiusChunks=1]";
   }

   public int func_82362_a() {
      return 2;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
      ServerPlayerEntity p = func_71521_c(sender);
      ServerWorld world = p.func_71121_q();
      if (SRPBiomes.biomeHarlequin == null) {
         throw new CommandException("Harlequin biome is not registered (SRPBiomes.biomeHarlequin is null).", new Object[0]);
      } else {
         int r = args.length >= 1 ? Math.max(0, Integer.parseInt(args[0])) : 1;
         int baseChunkX = p.blockPosition().getX() >> 4;
         int baseChunkZ = p.blockPosition().getZ() >> 4;
         byte id = (byte)Biome.get(SRPBiomes.biomeHarlequin);
         int changed = 0;

         for(int dx = -r; dx <= r; ++dx) {
            for(int dz = -r; dz <= r; ++dz) {
               Chunk c = world.getChunk(baseChunkX + dx, baseChunkZ + dz);
               Arrays.fill(c.registryOrThrow(), id);
               c.func_76630_e();
               sendChunkBiomeUpdate(world, c);
               c.func_76613_n();
               ++changed;
            }
         }

         sender.sendFailure(new StringTextComponent("Applied Harlequin to " + changed + " chunk(s) in a " + (2 * r + 1) + "x" + (2 * r + 1) + " square."));
         Biome bNow = world.getBiome(p.blockPosition());
         String bName = bNow.getRegistryName() != null ? bNow.getRegistryName().toString() : bNow.func_185359_l();
         sender.sendFailure(new StringTextComponent("Server biome at your position now: " + bName));
      }
   }

   private static void sendChunkBiomeUpdate(ServerWorld world, Chunk c) {
      PlayerChunkMap pcm = world.func_184164_w();

      try {
         Method m = pcm.getClass().getMethod("markBlockRangeForSend", Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE);
         m.invoke(pcm, c.field_76635_g << 4, 0, c.field_76647_h << 4, (c.field_76635_g << 4) + 15, 255, (c.field_76647_h << 4) + 15);
         return;
      } catch (NoSuchMethodException var5) {
      } catch (Throwable var6) {
      }

      PlayerChunkMapEntry entry = pcm.func_187301_b(c.field_76635_g, c.field_76647_h);
      if (entry != null) {
         SPacketChunkData pkt = new SPacketChunkData(c, 65535);
         entry.func_187267_a(pkt);
      }

   }
}
