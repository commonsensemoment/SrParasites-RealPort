package com.example.scapeandrunparasites.block;

import net.minecraftforge.registries.ForgeRegistries;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public final class PurifyMappings {
   private static boolean loaded = false;
   private static final Map<String, String> exact = new HashMap();

   private PurifyMappings() {
   }

   private static void readMappings(File file) {
      try {
         InputStream in = new FileInputStream(file);
         Throwable var2 = null;

         try {
            readMappings(in);
         } catch (Throwable var12) {
            var2 = var12;
            throw var12;
         } finally {
            if (in != null) {
               if (var2 != null) {
                  try {
                     in.close();
                  } catch (Throwable var11) {
                     var2.addSuppressed(var11);
                  }
               } else {
                  in.close();
               }
            }

         }
      } catch (Exception var14) {
      }

   }

   public static void ensureLoaded(World world, String fileName) {
      if (!loaded) {
         loaded = true;
         File devFile = new File("src/main/java/com/dhanantry/scapeandrunparasites/util/config/" + fileName);
         if (devFile.exists()) {
            readMappings(devFile);
         } else {
            String cp = "/com/dhanantry/scapeandrunparasites/util/config/" + fileName;

            try {
               label139: {
                  InputStream in = PurifyMappings.class.getResourceAsStream(cp);
                  Throwable var5 = null;

                  try {
                     if (in == null) {
                        break label139;
                     }

                     readMappings(in);
                  } catch (Throwable var16) {
                     var5 = var16;
                     throw var16;
                  } finally {
                     if (in != null) {
                        if (var5 != null) {
                           try {
                              in.close();
                           } catch (Throwable var15) {
                              var5.addSuppressed(var15);
                           }
                        } else {
                           in.close();
                        }
                     }

                  }

                  return;
               }
            } catch (Exception var18) {
            }

            File cfgDir = Loader.instance().getConfigDir();
            if (!cfgDir.exists()) {
               cfgDir.mkdirs();
            }

            File mappingFile = new File(cfgDir, fileName);
            if (!mappingFile.exists()) {
               writeDefault(mappingFile);
            }

            readMappings(mappingFile);
         }
      }
   }

   public static boolean isSrp(BlockState st) {
      Block b = st.getBlock();
      ResourceLocation rl = b.getRegistryName();
      if (rl == null) {
         return false;
      } else {
         String domain = rl.getNamespace();
         String path = rl.getPath().toLowerCase(Locale.ROOT);
         if (!"srparasites".equals(domain)) {
            return false;
         } else if (!path.equals("infestremain") && !path.contains("infestation_purifier")) {
            return path.contains("inf") || path.contains("infect") || path.contains("parasite");
         } else {
            return false;
         }
      }
   }

   public static BlockState mapToVanillaState(BlockState srpState) {
      Block b = srpState.getBlock();
      ResourceLocation rl = b.getRegistryName();
      if (rl == null) {
         return null;
      } else {
         String key = rl.toString();
         String toId = (String)exact.get(key);
         if (toId != null) {
            Block vb = (Block)ForgeRegistries.BLOCKS.getValue(id(toId));
            return vb == null ? null : vb.defaultBlockState();
         } else {
            String path = rl.getPath();
            if (containsAny(path, "glass_pane")) {
               return def("minecraft:glass_pane");
            } else if (containsAny(path, "glass")) {
               return def("minecraft:glass");
            } else if (containsAny(path, "stone_brick_wall", "stonebrick_wall", "brick_wall", "rubble_wall")) {
               return def("minecraft:cobblestone_wall");
            } else if (containsAny(path, "fence")) {
               return def("minecraft:fence");
            } else if (containsAny(path, "stone_bricks_stairs", "stonebrick_stairs")) {
               return def("minecraft:stone_brick_stairs");
            } else if (containsAny(path, "sandstone_stairs")) {
               return def("minecraft:sandstone_stairs");
            } else if (containsAny(path, "plank_stairs", "planks_stairs", "wood_stairs")) {
               return def("minecraft:oak_stairs");
            } else if (containsAny(path, "ss_chiseled", "chiseled_sandstone")) {
               return def("minecraft:sandstone");
            } else if (containsAny(path, "inf_ss", "sandstone")) {
               return def("minecraft:sandstone");
            } else if (containsAny(path, "infestedsand", "red_sand", "sand_red", "sand")) {
               return def("minecraft:sand");
            } else if (containsAny(path, "pot")) {
               return def("minecraft:flower_pot");
            } else if (containsAny(path, "column", "pillar", "log_axis", "axis")) {
               return def("minecraft:log");
            } else if (containsAny(path, "trunk", "bark", "stem", "wood")) {
               return def("minecraft:log");
            } else if (containsAny(path, "terracotta", "hardened_clay", "stained_clay")) {
               return def("minecraft:stained_hardened_clay");
            } else if (containsAny(path, "stone_polished", "polished")) {
               return def("minecraft:stone");
            } else if (containsAny(path, "stone_bricks", "stonebrick")) {
               return def("minecraft:stonebrick");
            } else if (containsAny(path, "planks", "wood_planks")) {
               return def("minecraft:planks");
            } else if (containsAny(path, "cobblestone")) {
               return def("minecraft:cobblestone");
            } else if (containsAny(path, "rubble", "andesite", "diorite", "granite", "stone")) {
               return def("minecraft:stone");
            } else if (containsAny(path, "leaves")) {
               return def("minecraft:leaves");
            } else {
               return containsAny(path, "stain", "dirt", "grass") ? def("minecraft:dirt") : null;
            }
         }
      }
   }

   private static boolean containsAny(String s, String... keys) {
      s = s.toLowerCase(Locale.ROOT);

      for(String k : keys) {
         if (s.contains(k)) {
            return true;
         }
      }

      return false;
   }

   private static BlockState def(String id) {
      Block b = (Block)ForgeRegistries.BLOCKS.getValue(id(id));
      return b == null ? null : b.defaultBlockState();
   }

   private static ResourceLocation id(String full) {
      String t = full.trim();
      if (!t.contains(":")) {
         return null;
      } else {
         String[] p = t.split(":");
         return p.length != 2 ? null : new ResourceLocation(p[0], p[1]);
      }
   }

   private static void readMappings(InputStream in) {
      try {
         BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
         Throwable var2 = null;

         try {
            String line;
            try {
               while((line = br.readLine()) != null) {
                  String s = line.trim();
                  if (!s.isEmpty() && !s.startsWith("#")) {
                     String[] parts = s.split("\\s*-\\s*");
                     if (parts.length == 2) {
                        ResourceLocation from = id(parts[0]);
                        ResourceLocation to = id(parts[1]);
                        if (from != null && to != null) {
                           Block fb = (Block)ForgeRegistries.BLOCKS.getValue(from);
                           Block vb = (Block)ForgeRegistries.BLOCKS.getValue(to);
                           if (fb != null && vb != null) {
                              exact.put(from.toString(), to.toString());
                           }
                        }
                     }
                  }
               }
            } catch (Throwable var18) {
               var2 = var18;
               throw var18;
            }
         } finally {
            if (br != null) {
               if (var2 != null) {
                  try {
                     br.close();
                  } catch (Throwable var17) {
                     var2.addSuppressed(var17);
                  }
               } else {
                  br.close();
               }
            }

         }
      } catch (Exception var20) {
      }

   }

   private static void writeDefault(File f) {
      List<String> defaults = new ArrayList();
      defaults.add("# SRP -> Vanilla mappings (exact); heuristics handle the rest");
      defaults.add("srparasites:infestedstain - minecraft:dirt");
      defaults.add("srparasites:infested_leaves - minecraft:leaves");
      defaults.add("srparasites:infestedrubble - minecraft:stone");
      defaults.add("srparasites:infested_cobblestone - minecraft:cobblestone");
      defaults.add("srparasites:infested_planks - minecraft:planks");
      defaults.add("srparasites:infested_plank_stairs - minecraft:oak_stairs");
      defaults.add("srparasites:infested_stone_bricks - minecraft:stonebrick");
      defaults.add("srparasites:infested_stone_polished - minecraft:stone");
      defaults.add("srparasites:infested_terracotta - minecraft:stained_hardened_clay");
      defaults.add("srparasites:infested_column - minecraft:log");
      defaults.add("srparasites:infested_pot - minecraft:flower_pot");
      defaults.add("srparasites:infestedsand - minecraft:sand");
      defaults.add("srparasites:inf_ss - minecraft:sandstone");
      defaults.add("srparasites:inf_ss_chiseled - minecraft:sandstone");
      defaults.add("srparasites:infested_sandstone_stairs - minecraft:sandstone_stairs");
      defaults.add("srparasites:infested_stone_bricks_stairs - minecraft:stone_brick_stairs");
      defaults.add("srparasites:infested_fence - minecraft:fence");
      defaults.add("srparasites:infested_stone_brick_wall - minecraft:cobblestone_wall");
      defaults.add("srparasites:infested_glass - minecraft:glass");
      defaults.add("srparasites:infested_glass_pane - minecraft:glass_pane");

      try {
         PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8));
         Throwable var3 = null;

         try {
            for(String d : defaults) {
               pw.println(d);
            }
         } catch (Throwable var14) {
            var3 = var14;
            throw var14;
         } finally {
            if (pw != null) {
               if (var3 != null) {
                  try {
                     pw.close();
                  } catch (Throwable var13) {
                     var3.addSuppressed(var13);
                  }
               } else {
                  pw.close();
               }
            }

         }
      } catch (IOException var16) {
      }

   }
}
