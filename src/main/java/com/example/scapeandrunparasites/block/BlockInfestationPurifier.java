package com.example.scapeandrunparasites.block;

import net.minecraft.state.Property;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.MsgSpawnPureParticles;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkRegistry;

public class BlockInfestationPurifier extends BlockBase {
   private static final int ENTITY_SEARCH_RADIUS = 200;
   private static final int CONNECT_MAX_NODES = 40000;
   private static final int CONNECT_MAX_DISTANCE = 200;
   private static final String MAPPING_FILE = "srparasites_purify_mappings.txt";
   private static final ResourceLocation[] BECKON_IDS = new ResourceLocation[]{new ResourceLocation("srparasites", "beckon_si"), new ResourceLocation("srparasites", "beckon_sii"), new ResourceLocation("srparasites", "beckon_siii"), new ResourceLocation("srparasites", "beckon_siv")};

   public BlockInfestationPurifier(String name) {
      super(Material.STONE, name, 2.0F, true, false);
      this.noCollission(false);
      this.sound(SRPSoundTypes.PURIFIER);
   }

   public boolean hasTileEntity(BlockState state) {
      return true;
   }

   public TileEntity createTileEntity(World world, BlockState state) {
      return new TileEntityInfestationPurifier();
   }

   public boolean use(World world, BlockPos pos, BlockState state, PlayerEntity player, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      ItemStack held = player.getItemInHand(hand);
      boolean hasDiamond = !held.isEmpty() && held.getItem() == Items.DIAMOND;
      BlockPos below = pos.below();
      BlockState belowState = world.getBlockState(below);
      PurifyMappings.ensureLoaded(world, "srparasites_purify_mappings.txt");
      if (!hasDiamond) {
         if (!world.isClientSide) {
            player.displayClientMessage(new TranslationTextComponent("message.srparasites.purifier_use_diamond", new Object[0]), true);
         }

         return true;
      } else if (!PurifyMappings.isSrp(belowState)) {
         if (!world.isClientSide) {
            player.displayClientMessage(new TranslationTextComponent("message.srparasites.purifier_not_over_srp", new Object[0]), true);
         }

         return true;
      } else if (world.isClientSide) {
         return true;
      } else {
         int connectedCount = this.checkAndGlowConnectedBeckons(world, pos, below);
         if (connectedCount > 0) {
            player.displayClientMessage(new TranslationTextComponent("message.srparasites.purifier_entities_marked", new Object[]{connectedCount}), true);
            return true;
         } else {
            TileEntity te = world.getBlockEntity(pos);
            if (te instanceof TileEntityInfestationPurifier) {
               world.playSound((PlayerEntity)null, pos, SRPSounds.PURIFIER_USE.get(), SoundCategory.BLOCKS, 0.9F, 1.0F);
               double cx = (double)pos.getX() + (double)0.5F;
               double cy = (double)pos.getY() + 0.9;
               double cz = (double)pos.getZ() + (double)0.5F;
               SRPNetwork.CHANNEL.sendToAllAround(new MsgSpawnPureParticles(cx, cy, cz, 24, 1), new NetworkRegistry.TargetPoint(SRPSaveData.getDimId(world), cx, cy, cz, (double)64.0F));
               this.spawnStartPulse(world, pos);
               ((TileEntityInfestationPurifier)te).startAt(below, player.getUUID());
               player.displayClientMessage(new TranslationTextComponent("message.srparasites.purifier_started", new Object[0]), true);
            }

            return true;
         }
      }
   }

   private int checkAndGlowConnectedBeckons(final World world, BlockPos pos, BlockPos startSrp) {
      AxisAlignedBB box = new AxisAlignedBB((double)(pos.getX() - 200), (double)(pos.getY() - 96), (double)(pos.getZ() - 200), (double)(pos.getX() + 200 + 1), (double)(pos.getY() + 96), (double)(pos.getZ() + 200 + 1));
      final Map<BlockPos, List<LivingEntity>> beckonsByFoot = new HashMap();
      world.getEntitiesOfClass(Entity.class, box, new Predicate<Entity>() {
         public boolean apply(Entity e) {
            if (!(e instanceof LivingEntity)) {
               return false;
            } else {
               ResourceLocation id = EntityList.getType(e);
               if (id == null) {
                  return false;
               } else {
                  boolean isBeckon = id.equals(new ResourceLocation("srparasites", "beckon_si")) || id.equals(new ResourceLocation("srparasites", "beckon_sii")) || id.equals(new ResourceLocation("srparasites", "beckon_siii")) || id.equals(new ResourceLocation("srparasites", "beckon_siv"));
                  if (!isBeckon) {
                     return false;
                  } else {
                     BlockPos under = new BlockPos(MathHelper.floor(e.getX()), MathHelper.floor(e.getY()) - 1, MathHelper.floor(e.getZ()));
                     if (!PurifyMappings.isSrp(world.getBlockState(under))) {
                        return false;
                     } else {
                        ((List)beckonsByFoot.computeIfAbsent(under, (k) -> new ArrayList())).add((LivingEntity)e);
                        return true;
                     }
                  }
               }
            }
         }
      });
      return beckonsByFoot.isEmpty() ? 0 : this.bfsGlowConnected(world, startSrp, beckonsByFoot);
   }

   private int bfsGlowConnected(World world, BlockPos start, Map<BlockPos, List<LivingEntity>> beckonsByFoot) {
      ArrayDeque<BlockPos> q = new ArrayDeque();
      HashSet<Long> seen = new HashSet();
      int maxDistSq = 40000;
      q.add(start);
      seen.add(start.asLong());
      HashSet<Long> targets = new HashSet();

      for(BlockPos bp : beckonsByFoot.keySet()) {
         targets.add(bp.asLong());
      }

      int nodes = 0;
      int connected = 0;

      while(!q.isEmpty() && nodes < 40000 && !targets.isEmpty()) {
         BlockPos cur = (BlockPos)q.poll();
         ++nodes;
         long curKey = cur.asLong();
         if (targets.contains(curKey)) {
            List<LivingEntity> here = (List)beckonsByFoot.get(cur);
            if (here != null) {
               for(LivingEntity elb : here) {
                  elb.addEffect(new EffectInstance(Effects.LEVITATION, 600, 0, false, true));
               }

               connected += here.size();
            }

            targets.remove(curKey);
         }

         for(Direction f : Direction.field_82609_l) {
            BlockPos nxt = cur.getCollisionShape(f);
            long k = nxt.asLong();
            if (seen.add(k) && !(start.func_177951_i(nxt) > (double)maxDistSq) && PurifyMappings.isSrp(world.getBlockState(nxt))) {
               q.add(nxt);
            }
         }
      }

      return connected;
   }

   static BlockState tryCopyCommonProps(BlockState from, BlockState to) {
      BlockState out = to;

      for(Property<?> propTo : to.getProperties()) {
         if (from.getProperties().contains(propTo)) {
            try {
               Object val = from.getValue(propTo);
               if (val != null && propTo.func_177700_c().contains(val)) {
                  out = out.setValue(propTo, (Comparable)val);
               }
            } catch (Exception var7) {
            }
         }
      }

      return out;
   }

   private void spawnStartPulse(World world, BlockPos pos) {
      if (world instanceof ServerWorld) {
         ServerWorld ws = (ServerWorld)world;
         double cx = (double)pos.getX() + (double)0.5F;
         double cy = (double)pos.getY() + 0.8;
         double cz = (double)pos.getZ() + (double)0.5F;

         for(int i = 0; i < 28; ++i) {
            double angle = (Math.PI * 2D) * (double)i / (double)28.0F;
            double radius = 0.9;
            double x = cx + Math.cos(angle) * radius;
            double z = cz + Math.sin(angle) * radius;
            ws.sendParticles(ParticleTypes.REDSTONE, x, cy, z, 0, 0.1, 0.35, (double)1.0F, (double)1.0F, new int[0]);
            ws.sendParticles(ParticleTypes.PORTAL, x, cy + 0.05, z, 1, (double)0.0F, 0.01, (double)0.0F, (double)0.0F, new int[0]);
         }

      }
   }
}
