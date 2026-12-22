package com.example.scapeandrunparasites.entity.tile;

import com.example.scapeandrunparasites.entity.ai.misc.EntityCanHaveBodies;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.item.ItemDislodgementReport;
import com.example.scapeandrunparasites.item.ItemModule;
import com.example.scapeandrunparasites.item.ItemPhaseReport;
import com.example.scapeandrunparasites.item.ItemVectorMapReport;
import com.example.scapeandrunparasites.network.SRPCommandEvolution;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldData;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.tile.ITickableTileEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;

public class TileEntityRelayController extends TileEntity implements ITickableTileEntity {
   public TileEntityRelayController() {
      super(SRPBlocks.RELAY_CONTROLLER_TILE.get());
   }

   public boolean formed = false;
   private long nextScanTick = 0L;
   private static final String NBT_NEXT_SCAN = "NextScanTick";
   private boolean scanPending = false;
   private int scanTicks = 0;
   private UUID scanPlayer = null;
   private ItemModule.Kind scanKind = null;
   private final List<BlockPos> childPositions = new ArrayList();
   private boolean dismantling = false;
   private static final int SCAN_RADIUS = 8;
   private final ItemStackHandler itemHandler = new ItemStackHandler(1) {
      public boolean isItemValid(int slot, ItemStack stack) {
         return stack != null && !stack.isEmpty() && stack.getItem() instanceof ItemModule;
      }

      protected void onContentsChanged(int slot) {
         TileEntityRelayController.this.setChanged();
      }
   };
   private boolean capsInvalidated = false;

   public void setChildPositions(List<BlockPos> positions) {
      this.childPositions.clear();
      if (positions != null) {
         this.childPositions.addAll(positions);
      }

      this.setChanged();
   }

   private int scannerCooldownTicks() {
      return SRPConfigSystems.getScannerCooldownTicks();
   }

   public boolean canScan() {
      return this.level == null || this.level.getGameTime() >= this.nextScanTick;
   }

   public int getCooldownRemainingTicks() {
      if (this.level == null) {
         return 0;
      } else {
         long t = this.nextScanTick - this.level.getGameTime();
         return t > 0L ? (int)t : 0;
      }
   }

   public int getCooldownTotalTicks() {
      return this.scannerCooldownTicks();
   }

   public void startCooldown() {
      if (this.level != null) {
         this.nextScanTick = this.level.getGameTime() + (long)this.scannerCooldownTicks();
         this.setChanged();
         if (!this.level.isClientSide) {
            BlockState s = this.level.getBlockState(this.getBlockPos());
            this.level.sendBlockUpdated(this.getBlockPos(), s, s, 3);
         }

      }
   }

   public void addChild(BlockPos p) {
      if (p != null && !this.childPositions.contains(p)) {
         this.childPositions.add(p);
         this.setChanged();
      }

   }

   public ItemStackHandler getHandler() {
      return this.itemHandler;
   }

   public void dropContents() {
      if (this.level != null && !this.level.isClientSide) {
         ItemStack stack = this.itemHandler.getStackInSlot(0);
         if (!stack.isEmpty()) {
            InventoryHelper.func_180173_a(this.level, (double)this.getBlockPos().getX() + (double)0.5F, (double)this.getBlockPos().getY() + (double)0.5F, (double)this.getBlockPos().getZ() + (double)0.5F, stack.copy());
            this.itemHandler.setStackInSlot(0, ItemStack.EMPTY);
            this.setChanged();
         }

      }
   }

   public void setFormed(boolean val) {
      if (this.formed != val) {
         this.formed = val;
         this.setChanged();
         if (this.level != null && !this.level.isClientSide) {
            BlockState s = this.level.getBlockState(this.worldPosition);
            this.level.sendBlockUpdated(this.worldPosition, s, s, 3);
            this.level.func_175704_b(this.worldPosition, this.worldPosition);
         }

      }
   }

   public void tick() {
      if (this.level != null && !this.level.isClientSide) {
         if (this.scanPending) {
            if (--this.scanTicks <= 0) {
               this.scanPending = false;
               ServerPlayerEntity player = this.level.getServer().getPlayerList().func_177451_a(this.scanPlayer);
               if (player == null) {
                  this.setChanged();
               } else {
                  if (SRPConfigSystems.relayScannerDebugGlow) {
                     this.debugGlowParasites();
                  }

                  if (this.scanKind == ItemModule.Kind.VECTORS) {
                     this.giveVectorPaper(player);
                  } else if (this.scanKind == ItemModule.Kind.PHASE) {
                     this.givePhasePaper(player);
                  } else if (this.scanKind == ItemModule.Kind.DISLODGEMENT) {
                     this.giveDislodgementPaper(player);
                  } else {
                     this.giveScanPaper(player, this.scanKind);
                  }

                  this.level.playSound((PlayerEntity)null, this.worldPosition, SRPSounds.RELAY_PAPER.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
                  this.setChanged();
               }
            }
         }
      }
   }

   private void debugGlowParasites() {
      if (this.level != null && !this.level.isClientSide) {
         for(LivingEntity e : this.level.func_175644_a(LivingEntity.class, (ex) -> true)) {
            ResourceLocation key = EntityList.getType(e);
            if (key != null && "srparasites".equals(key.getNamespace())) {
               e.addEffect(new EffectInstance(Effects.LEVITATION, 200, 0, false, false));
            }
         }

      }
   }

   private void giveScanPaper(ServerPlayerEntity player, ItemModule.Kind kind) {
      if (this.level != null && !this.level.isClientSide) {
         ScanRegistry.ModuleProfile profile = TileEntityRelayController.ScanRegistry.getProfileFor(kind);
         if (profile != null) {
            List<LivingEntity> all = this.level.func_175644_a(LivingEntity.class, (ex) -> true);
            Map<ScanRegistry.Tier, Integer> tierCounts = new LinkedHashMap();
            int parasitesTotal = 0;

            for(ScanRegistry.Tier t : profile.tiers) {
               int c = 0;

               for(LivingEntity e : all) {
                  if (e instanceof MobEntity && t.matches(e)) {
                     ++c;
                  }
               }

               tierCounts.put(t, c);
               parasitesTotal += c;
            }

            int mobTotal = 0;

            for(LivingEntity e : all) {
               if (e instanceof MobEntity) {
                  ++mobTotal;
               }
            }

            int nonParasites = Math.max(0, mobTotal - parasitesTotal);
            String percent = mobTotal == 0 ? "0.0%" : String.format(Locale.ROOT, "%.1f%%", (double)100.0F * (double)parasitesTotal / (double)Math.max(1, mobTotal));
            String ratio;
            if (parasitesTotal == 0 && nonParasites == 0) {
               ratio = "0:0";
            } else {
               int g = gcd(parasitesTotal, nonParasites);
               if (g == 0) {
                  g = 1;
               }

               ratio = parasitesTotal / g + ":" + nonParasites / g;
            }

            int dim = SRPSaveData.getDimId(this.level);
            ItemStack paper = new ItemStack(Items.field_151121_aF);
            paper.func_151001_c(new net.minecraft.util.text.TranslationTextComponent("item.srparasites.scan_report.name").getString());
            List<String> lore = new ArrayList();
            lore.add(TextFormatting.DARK_PURPLE.toString() + new net.minecraft.util.text.TranslationTextComponent("item.srparasites.scan_report.header").getString());
            lore.add(" ");
            lore.add(TextFormatting.GRAY.toString() + I18n.func_74837_a("item.srparasites.scan_report.dimension", new Object[]{TextFormatting.GOLD.toString() + dim + TextFormatting.GRAY.toString()}));
            lore.add(TextFormatting.GRAY.toString() + I18n.func_74837_a("item.srparasites.scan_report.total_mobs", new Object[]{TextFormatting.WHITE.toString() + mobTotal + TextFormatting.GRAY.toString()}));
            lore.add(TextFormatting.GRAY.toString() + I18n.func_74837_a("item.srparasites.scan_report.total_parasites", new Object[]{TextFormatting.RED.toString() + parasitesTotal + TextFormatting.GRAY.toString()}));
            lore.add(TextFormatting.GRAY.toString() + I18n.func_74837_a("item.srparasites.scan_report.percent", new Object[]{TextFormatting.YELLOW.toString() + percent + TextFormatting.GRAY.toString()}));
            lore.add(TextFormatting.GRAY.toString() + I18n.func_74837_a("item.srparasites.scan_report.ratio", new Object[]{TextFormatting.AQUA.toString() + ratio + TextFormatting.GRAY.toString()}));
            lore.add(" ");
            lore.add(TextFormatting.DARK_GRAY.toString() + new net.minecraft.util.text.TranslationTextComponent("item.srparasites.scan_report.tiers").getString());

            for(Map.Entry<ScanRegistry.Tier, Integer> e : tierCounts.entrySet()) {
               ScanRegistry.Tier t = (ScanRegistry.Tier)e.getKey();
               int c = (Integer)e.getValue();
               String tierId = t.id == null ? "" : t.id.toLowerCase(Locale.ROOT);
               TextFormatting color = TextFormatting.WHITE;
               switch (tierId) {
                  case "inborn":
                     color = TextFormatting.GREEN;
                     break;
                  case "assimilated":
                     color = TextFormatting.AQUA;
                     break;
                  case "assimara":
                     color = TextFormatting.DARK_AQUA;
                     break;
                  case "hijacked":
                     color = TextFormatting.DARK_RED;
                     break;
                  case "feral":
                     color = TextFormatting.RED;
                     break;
                  case "crude":
                     color = TextFormatting.DARK_GRAY;
                     break;
                  case "primitive":
                     color = TextFormatting.GRAY;
                     break;
                  case "adapted":
                     color = TextFormatting.GOLD;
                     break;
                  case "nexus":
                     color = TextFormatting.LIGHT_PURPLE;
                     break;
                  case "deterrent":
                     color = TextFormatting.DARK_PURPLE;
                     break;
                  case "pure":
                     color = TextFormatting.BLUE;
                     break;
                  case "preeminent":
                     color = TextFormatting.DARK_GREEN;
                     break;
                  case "ancient":
                     color = TextFormatting.DARK_PURPLE;
                     break;
                  case "derived":
                     color = TextFormatting.DARK_BLUE;
                     break;
                  default:
                     color = TextFormatting.WHITE;
               }

               String tierDisplay = t.getDisplayName();
               String line = color.toString() + tierDisplay + TextFormatting.GRAY.toString() + " : " + TextFormatting.WHITE.toString() + c;
               lore.add(line);
            }

            CompoundNBT tag = paper.getTag();
            if (tag == null) {
               tag = new CompoundNBT();
            }

            CompoundNBT display = tag.getCompound("display");
            ListNBT loreTag = new ListNBT();

            for(String line : lore) {
               loreTag.add(new NBTTagString(line));
            }

            display.put("Lore", loreTag);
            tag.put("display", display);
            paper.setTag(tag);
            if (!player.inventory.add(paper)) {
               player.drop(paper, false);
            }

         }
      }
   }

   public boolean hasCapability(Capability<?> capability, @Nullable Direction facing) {
      return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY ? true : super.hasCapability(capability, facing);
   }

   @Nullable
   public <T> T getCapability(Capability<T> capability, @Nullable Direction facing) {
      return (T)(capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY ? CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(this.itemHandler) : super.getCapability(capability, facing));
   }

   public void func_145843_s() {
      super.func_145843_s();
      this.capsInvalidated = true;
   }

   public void onChunkUnload() {
      super.onChunkUnload();
      this.capsInvalidated = true;
   }

   public void func_145829_t() {
      super.func_145829_t();
   }

   public CompoundNBT save(CompoundNBT nbt) {
      super.save(nbt);
      nbt.putBoolean("Formed", this.formed);
      nbt.putLong("NextScanTick", this.nextScanTick);
      ListNBT list = new ListNBT();

      for(BlockPos p : this.childPositions) {
         if (p != null) {
            list.add(NBTUtil.func_186859_a(p));
         }
      }

      nbt.put("Children", list);
      nbt.put("Inv", this.itemHandler.serializeNBT());
      return nbt;
   }

   public void load(CompoundNBT nbt) {
      super.load(nbt);
      this.nextScanTick = nbt.getLong("NextScanTick");
      this.formed = nbt.getBoolean("Formed");
      this.childPositions.clear();
      if (nbt.contains("Children", 9)) {
         ListNBT list = nbt.getList("Children", 10);

         for(int i = 0; i < list.size(); ++i) {
            this.childPositions.add(NBTUtil.func_186861_c(list.getCompound(i)));
         }
      }

      if (nbt.contains("Inv", 10)) {
         this.itemHandler.deserializeNBT(nbt.getCompound("Inv"));
      }

   }

   public void onLoad() {
      if (this.level != null) {
         if (!this.level.isClientSide) {
            this.relinkChildrenToMe();
            if (this.nextScanTick < 0L) {
               this.nextScanTick = 0L;
               this.setChanged();
            }

            BlockState s = this.level.getBlockState(this.worldPosition);
            this.level.sendBlockUpdated(this.worldPosition, s, s, 3);
         }

      }
   }

   public CompoundNBT func_189517_E_() {
      return this.save(new CompoundNBT());
   }

   public SPacketUpdateTileEntity func_189518_D_() {
      CompoundNBT tag = new CompoundNBT();
      this.save(tag);
      return new SPacketUpdateTileEntity(this.getBlockPos(), 0, tag);
   }

   public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
      this.load(pkt.func_148857_g());
      if (this.level != null) {
         this.level.func_175704_b(this.worldPosition, this.worldPosition);
      }

   }

   public void dismantle() {
      if (this.level != null && !this.level.isClientSide) {
         if (!this.dismantling) {
            this.dismantling = true;

            try {
               List<BlockPos> targets = new ArrayList(this.childPositions);
               if (targets.isEmpty()) {
                  targets = this.findChildrenByScan();
               }

               this.formed = false;
               this.dropContents();

               for(BlockPos p : targets) {
                  if (p != null && this.level.hasChunkAt(p) && this.level.getBlockState(p).getBlock() == SRPBlocks.NODE_RELAY.get()) {
                     this.level.removeBlock(p);
                  }
               }

               this.childPositions.clear();
               this.setChanged();
               if (this.level.hasChunkAt(this.getBlockPos()) && this.level.getBlockState(this.getBlockPos()).getBlock() == SRPBlocks.RELAY_CONTROLLER.get()) {
                  this.level.destroyBlock(this.getBlockPos(), true);
               }
            } finally {
               this.dismantling = false;
            }

         }
      }
   }

   private void relinkChildrenToMe() {
      if (this.level != null && !this.level.isClientSide) {
         for(BlockPos p : this.childPositions) {
            if (p != null && this.level.hasChunkAt(p)) {
               TileEntity te = this.level.getBlockEntity(p);
               if (te instanceof TileEntityNodeRelay) {
                  ((TileEntityNodeRelay)te).setControllerPos(this.getBlockPos());
               }
            }
         }

      }
   }

   private List<BlockPos> findChildrenByScan() {
      List<BlockPos> found = new ArrayList();
      if (this.level == null) {
         return found;
      } else {
         BlockPos origin = this.getBlockPos();

         for(int dx = -8; dx <= 8; ++dx) {
            for(int dy = -8; dy <= 8; ++dy) {
               for(int dz = -8; dz <= 8; ++dz) {
                  BlockPos p = origin.offset(dx, dy, dz);
                  if (!p.equals(origin) && this.level.hasChunkAt(p) && this.level.getBlockState(p).getBlock() == SRPBlocks.NODE_RELAY.get()) {
                     found.add(p);
                  }
               }
            }
         }

         return found;
      }
   }

   public boolean performScan(ServerPlayerEntity player) {
      if (this.level != null && !this.level.isClientSide) {
         if (!this.formed) {
            player.sendFailure(new TranslationTextComponent("chat.srparasites.relay.not_formed", new Object[0]));
            return false;
         } else {
            ItemStack stack = this.itemHandler.getStackInSlot(0);
            if (!stack.isEmpty() && stack.getItem() instanceof ItemModule) {
               ItemModule.Kind kind = ((ItemModule)stack.getItem()).getKind(stack);
               if (kind == ItemModule.Kind.VECTORS) {
                  if (!SRPConfigWorld.originActivated) {
                     player.sendFailure(new TranslationTextComponent("chat.srparasites.vectors.not_activated", new Object[0]));
                     return false;
                  }
               } else if (kind != ItemModule.Kind.PHASE && kind != ItemModule.Kind.DISLODGEMENT) {
                  ScanRegistry.ModuleProfile profile = TileEntityRelayController.ScanRegistry.getProfileFor(kind);
                  if (profile == null || profile.tiers.isEmpty()) {
                     player.sendFailure(new TranslationTextComponent("chat.srparasites.relay.no_profile", new Object[]{kind.name()}));
                     return false;
                  }
               }

               if (this.scanPending) {
                  player.sendFailure(new TranslationTextComponent("chat.srparasites.relay.scan_busy", new Object[0]));
                  return false;
               } else {
                  this.scanPending = true;
                  this.scanTicks = 110;
                  this.scanPlayer = player.getUUID();
                  this.scanKind = kind;
                  this.level.playSound((PlayerEntity)null, this.worldPosition, SRPSounds.RELAY_ACTIVATE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
                  player.sendFailure(new TranslationTextComponent("chat.srparasites.relay.scan_started", new Object[0]));
                  this.startCooldown();
                  this.setChanged();
                  return true;
               }
            } else {
               player.sendFailure(new TranslationTextComponent("chat.srparasites.relay.insert_module", new Object[0]));
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private void giveVectorPaper(ServerPlayerEntity player) {
      if (this.level != null && !this.level.isClientSide) {
         if (!SRPConfigWorld.originActivated) {
            player.sendFailure(new TranslationTextComponent("chat.srparasites.vectors.disabled", new Object[0]));
         } else {
            SRPWorldData data = SRPWorldData.get(this.level);
            if (data != null) {
               ArrayList<Integer> xs = data.getorigins("x");
               ArrayList<Integer> ys = data.getorigins("y");
               ArrayList<Integer> zs = data.getorigins("z");
               ArrayList<Integer> rs = data.getorigins("a");
               ArrayList<Integer> hs = data.getorigins("h");
               int n = Integer.MAX_VALUE;
               if (xs != null) {
                  n = Math.min(n, xs.size());
               }

               if (ys != null) {
                  n = Math.min(n, ys.size());
               }

               if (zs != null) {
                  n = Math.min(n, zs.size());
               }

               if (rs != null) {
                  n = Math.min(n, rs.size());
               }

               if (hs != null) {
                  n = Math.min(n, hs.size());
               }

               if (n == Integer.MAX_VALUE) {
                  n = 0;
               }

               int day = (int)(this.level.getGameTime() / 24000L);
               int cx = player.blockPosition().getX();
               int cz = player.blockPosition().getZ();
               int total = n <= 0 ? 1 : n;
               if (n <= 0) {
                  ItemStack mapPaper = new ItemStack(SRPItems.VECTOR_MAP);
                  CompoundNBT t = ItemVectorMapReport.getOrCreate(mapPaper);
                  int printDay = (int)(this.level.getGameTime() / 24000L);
                  int printTime = (int)(this.level.getGameTime() % 24000L);
                  t.putInt("PrintDay", printDay);
                  t.putInt("PrintTime", printTime);
                  t.putInt("CenterX", cx);
                  t.putInt("CenterZ", cz);
                  t.putInt("VectorX", cx);
                  t.putInt("VectorZ", cz);
                  t.putInt("Radius", 0);
                  t.putInt("Day", day);
                  t.putInt("Index", 1);
                  t.putInt("Total", total);
                  if (!player.inventory.add(mapPaper)) {
                     player.drop(mapPaper, false);
                  }
               } else {
                  for(int i = 0; i < n; ++i) {
                     ItemStack mapPaper = new ItemStack(SRPItems.VECTOR_MAP);
                     CompoundNBT t = ItemVectorMapReport.getOrCreate(mapPaper);
                     int printDay = (int)(this.level.getGameTime() / 24000L);
                     int printTime = (int)(this.level.getGameTime() % 24000L);
                     t.putInt("PrintDay", printDay);
                     t.putInt("PrintTime", printTime);
                     t.putInt("CenterX", cx);
                     t.putInt("CenterZ", cz);
                     t.putInt("VectorX", (Integer)xs.get(i));
                     t.putInt("VectorZ", (Integer)zs.get(i));
                     t.putInt("Radius", (Integer)rs.get(i));
                     t.putInt("Day", day);
                     t.putInt("Index", i + 1);
                     t.putInt("Total", total);
                     if (!player.inventory.add(mapPaper)) {
                        player.drop(mapPaper, false);
                     }
                  }
               }

            }
         }
      }
   }

   private void givePhasePaper(ServerPlayerEntity player) {
      if (this.level != null && !this.level.isClientSide) {
         List<Entity> serverList = this.level.field_72996_f;
         int parasiteCount = 0;
         int cothCount = 0;
         int totalMobCount = 0;

         for(int i = 0; i < serverList.size(); ++i) {
            Entity ent = (Entity)serverList.get(i);
            if (ent instanceof LivingEntity && !(ent instanceof PlayerEntity)) {
               ++totalMobCount;
            }

            if (ent instanceof EntityParasiteBase) {
               if (ent instanceof EntityCanHaveBodies) {
                  EntityCanHaveBodies bodies = (EntityCanHaveBodies)ent;
                  if (bodies.getBodyNumber() == 0) {
                     ++parasiteCount;
                  }
               } else {
                  ++parasiteCount;
               }
            }
         }

         for(int i = 0; i < serverList.size(); ++i) {
            Entity ent = (Entity)serverList.get(i);
            if (ent instanceof LivingEntity && !(ent instanceof EntityParasiteBase) && ((LivingEntity)ent).hasEffect(SRPPotions.COTH_E.get())) {
               ++cothCount;
            }
         }

         int dim = SRPSaveData.getDimId(this.level);
         SRPSaveData data = SRPSaveData.get(this.level);
         int players = this.level.players.size();
         players *= SRPConfig.worldMobCapPlusPlayer;
         int phase = data.getEvolutionPhase(dim);
         int totalPoints = data.getTotalKills(dim);
         int nextPoints = SRPCommandEvolution.getNeededPoints((byte)(phase + 1));
         double progress = nextPoints <= 0 ? (double)0.0F : (double)totalPoints / (double)nextPoints * (double)100.0F;
         String progStr = String.format(Locale.ROOT, "%.1f", progress);
         ItemStack report = new ItemStack(SRPItems.phase_report.get());
         CompoundNBT tag = ItemPhaseReport.getOrCreate(report);
         long worldTime = this.level.getGameTime();
         int day = (int)(worldTime / 24000L);
         int time = (int)(worldTime % 24000L);
         tag.putInt("PrintDay", day);
         tag.putInt("PrintTime", time);
         tag.putInt("PhaseDimension", dim);
         tag.putInt("PhaseValue", phase);
         tag.putInt("PhaseTotalPoints", totalPoints);
         tag.putInt("PhasePointsNext", nextPoints);
         tag.putString("PhaseProgress", progStr);
         tag.putInt("PhaseCooldown", data.getCooldown(this.level, dim));
         tag.putBoolean("PhaseCanGain", data.getCanGain(dim));
         tag.putBoolean("PhaseCanLoss", data.getCanLoss(dim));
         tag.putInt("PhaseMobcap", SRPConfig.worldMobCap + players);
         tag.putInt("PhaseGeneration", data.getGeneration(dim));
         tag.putInt("PhaseGenTicks", data.getGenerationNeededTime(this.level, dim));
         tag.putInt("PhaseParasiteCount", parasiteCount);
         tag.putInt("PhaseCothCount", cothCount);
         tag.putInt("PhaseTotalMobs", totalMobCount);
         report.setTag(tag);
         if (!player.inventory.add(report)) {
            player.drop(report, false);
         }

      }
   }

   private static int gcd(int a, int b) {
      a = Math.abs(a);

      int t;
      for(int var4 = Math.abs(b); var4 != 0; var4 = t) {
         t = a % var4;
         a = var4;
      }

      return a == 0 ? 1 : a;
   }

   private void giveDislodgementPaper(ServerPlayerEntity player) {
      if (this.level != null && !this.level.isClientSide) {
         int dim = SRPSaveData.getDimId(this.level);
         SRPSaveData data = SRPSaveData.get(this.level);
         String raw = data.getCurrentCodeU(dim);
         String code = "";
         if (raw != null && !raw.trim().isEmpty()) {
            String[] vals = raw.split(";");
            StringBuilder sb = new StringBuilder();

            for(int i = 0; i < vals.length; ++i) {
               int v = 0;

               try {
                  v = Integer.parseInt(vals[i].trim());
               } catch (Throwable var11) {
                  v = 0;
               }

               if (v != 0) {
                  int timeSec = data.getCurrentCodeDuration(dim, i);
                  if (sb.length() > 0) {
                     sb.append(";");
                  }

                  sb.append(dim).append(";").append(i).append(";").append(v).append(";").append(timeSec);
               }
            }

            code = sb.toString();
         }

         ItemStack report = new ItemStack(SRPItems.DISLODGEMENT_REPORT.get());
         CompoundNBT t = ItemDislodgementReport.getOrCreate(report);
         t.putString("DislodgementCode", code);
         int day = (int)(this.level.getGameTime() / 24000L);
         int time = (int)(this.level.getGameTime() % 24000L);
         t.putInt("PrintDay", day);
         t.putInt("PrintTime", time);
         if (!player.inventory.add(report)) {
            player.drop(report, false);
         }

      }
   }

   public static final class ScanRegistry {
      private static boolean INIT = false;
      private static final Map<String, Tier> TIERS = new LinkedHashMap();
      private static final Map<ItemModule.Kind, ModuleProfile> MODULES = new EnumMap(ItemModule.Kind.class);

      static void ensureInit() {
         if (!INIT) {
            INIT = true;
            Tier INBORN = tier("INBORN");
            Tier ASSIMILATED = tier("ASSIMILATED");
            Tier HIJACKED = tier("HIJACKED");
            Tier FERAL = tier("FERAL");
            Tier CRUDE = tier("CRUDE");
            Tier PRIMITIVE = tier("PRIMITIVE");
            Tier ADAPTED = tier("ADAPTED");
            Tier NEXUS = tier("NEXUS");
            Tier DETERRENT = tier("DETERRENT");
            Tier PURE = tier("PURE");
            Tier PREEMINENT = tier("PREEMINENT");
            Tier ANCIENT = tier("ANCIENT");
            Tier ASSIMARA = tier("ASSIMARA");
            Tier DERIVED = tier("DERIVED");
            String MOD = "srparasites";
            Function<String, ResourceLocation> rl = (path) -> new ResourceLocation("srparasites", path);
            ASSIMILATED.addIds((ResourceLocation)rl.apply("sim_bigspider"), (ResourceLocation)rl.apply("sim_squid"), (ResourceLocation)rl.apply("sim_human"), (ResourceLocation)rl.apply("sim_cow"), (ResourceLocation)rl.apply("sim_sheep"), (ResourceLocation)rl.apply("sim_wolf"), (ResourceLocation)rl.apply("sim_pig"), (ResourceLocation)rl.apply("sim_villager"), (ResourceLocation)rl.apply("sim_adventurer"), (ResourceLocation)rl.apply("sim_horse"), (ResourceLocation)rl.apply("sim_bear"), (ResourceLocation)rl.apply("sim_enderman"), (ResourceLocation)rl.apply("sim_dragone"), (ResourceLocation)rl.apply("sim_sheephead"), (ResourceLocation)rl.apply("sim_wolfhead"), (ResourceLocation)rl.apply("sim_cowhead"), (ResourceLocation)rl.apply("sim_pighead"), (ResourceLocation)rl.apply("sim_villagerhead"), (ResourceLocation)rl.apply("sim_horsehead"), (ResourceLocation)rl.apply("sim_humanhead"), (ResourceLocation)rl.apply("sim_endermanhead"), (ResourceLocation)rl.apply("sim_dragonehead"), (ResourceLocation)rl.apply("sim_adventurerhead"));
            ASSIMARA.addIds((ResourceLocation)rl.apply("mar_enderman"), (ResourceLocation)rl.apply("mar_cow"), (ResourceLocation)rl.apply("mar_villager"), (ResourceLocation)rl.apply("mar_human"), (ResourceLocation)rl.apply("mar_sheep"), (ResourceLocation)rl.apply("mar_bear"));
            DERIVED.addIds((ResourceLocation)rl.apply("draconite"), (ResourceLocation)rl.apply("kirin"));
            FERAL.addIds((ResourceLocation)rl.apply("fer_bear"), (ResourceLocation)rl.apply("fer_cow"), (ResourceLocation)rl.apply("fer_enderman"), (ResourceLocation)rl.apply("fer_horse"), (ResourceLocation)rl.apply("fer_human"), (ResourceLocation)rl.apply("fer_pig"), (ResourceLocation)rl.apply("fer_sheep"), (ResourceLocation)rl.apply("fer_villager"), (ResourceLocation)rl.apply("fer_wolf"));
            HIJACKED.addIds((ResourceLocation)rl.apply("hi_blaze"), (ResourceLocation)rl.apply("hi_golem"), (ResourceLocation)rl.apply("hi_skeleton"));
            INBORN.addIds((ResourceLocation)rl.apply("carrier_heavy"), (ResourceLocation)rl.apply("carrier_light"), (ResourceLocation)rl.apply("buglin"), (ResourceLocation)rl.apply("carrier_flying"), (ResourceLocation)rl.apply("rupter"), (ResourceLocation)rl.apply("movingflesh"), (ResourceLocation)rl.apply("worker"), (ResourceLocation)rl.apply("mangler"), (ResourceLocation)rl.apply("gnat"), (ResourceLocation)rl.apply("lice"));
            DETERRENT.addIds((ResourceLocation)rl.apply("kyphosis"), (ResourceLocation)rl.apply("sentry"), (ResourceLocation)rl.apply("seizer"), (ResourceLocation)rl.apply("worm"));
            NEXUS.addIds((ResourceLocation)rl.apply("beckon_si"), (ResourceLocation)rl.apply("beckon_sii"), (ResourceLocation)rl.apply("beckon_siii"), (ResourceLocation)rl.apply("beckon_siv"), (ResourceLocation)rl.apply("dispatcherten"), (ResourceLocation)rl.apply("dispatcher_si"), (ResourceLocation)rl.apply("dispatcher_sii"), (ResourceLocation)rl.apply("dispatcher_siii"), (ResourceLocation)rl.apply("dispatcher_siv"), (ResourceLocation)rl.apply("rooterball"), (ResourceLocation)rl.apply("rooter_si"), (ResourceLocation)rl.apply("rooter_sii"), (ResourceLocation)rl.apply("rooter_siii"), (ResourceLocation)rl.apply("rooter_siv"));
            CRUDE.addIds((ResourceLocation)rl.apply("incompleteform_small"), (ResourceLocation)rl.apply("incompleteform_medium"), (ResourceLocation)rl.apply("host"), (ResourceLocation)rl.apply("hostii"), (ResourceLocation)rl.apply("heed"), (ResourceLocation)rl.apply("crux"), (ResourceLocation)rl.apply("crux_incomplete"), (ResourceLocation)rl.apply("thrall"), (ResourceLocation)rl.apply("dredge"), (ResourceLocation)rl.apply("airscrew"), (ResourceLocation)rl.apply("carrier_worm"));
            PRIMITIVE.addIds((ResourceLocation)rl.apply("pri_longarms"), (ResourceLocation)rl.apply("pri_manducater"), (ResourceLocation)rl.apply("pri_reeker"), (ResourceLocation)rl.apply("pri_yelloweye"), (ResourceLocation)rl.apply("pri_summoner"), (ResourceLocation)rl.apply("pri_bolster"), (ResourceLocation)rl.apply("pri_tozoon"), (ResourceLocation)rl.apply("pri_arachnida"), (ResourceLocation)rl.apply("pri_devourer"), (ResourceLocation)rl.apply("pri_vermin"), (ResourceLocation)rl.apply("pri_viscera"), (ResourceLocation)rl.apply("pri_burrower"));
            ADAPTED.addIds((ResourceLocation)rl.apply("ada_longarms"), (ResourceLocation)rl.apply("ada_manducater"), (ResourceLocation)rl.apply("ada_reeker"), (ResourceLocation)rl.apply("ada_yelloweye"), (ResourceLocation)rl.apply("ada_summoner"), (ResourceLocation)rl.apply("ada_bolster"), (ResourceLocation)rl.apply("ada_tozoon"), (ResourceLocation)rl.apply("ada_arachnida"), (ResourceLocation)rl.apply("ada_devourer"), (ResourceLocation)rl.apply("ada_vermin"), (ResourceLocation)rl.apply("ada_viscera"), (ResourceLocation)rl.apply("ada_burrower"));
            PURE.addIds((ResourceLocation)rl.apply("overseer"), (ResourceLocation)rl.apply("vigilante"), (ResourceLocation)rl.apply("warden"), (ResourceLocation)rl.apply("bomber_light"), (ResourceLocation)rl.apply("marauder"), (ResourceLocation)rl.apply("monarch"), (ResourceLocation)rl.apply("grunt"));
            PREEMINENT.addIds((ResourceLocation)rl.apply("bomber_heavy"), (ResourceLocation)rl.apply("wraith"), (ResourceLocation)rl.apply("bogle"), (ResourceLocation)rl.apply("haunter"), (ResourceLocation)rl.apply("carrier_colony"), (ResourceLocation)rl.apply("succor"), (ResourceLocation)rl.apply("seeker"), (ResourceLocation)rl.apply("architect"));
            ANCIENT.addIds((ResourceLocation)rl.apply("anc_dreadnaut"), (ResourceLocation)rl.apply("anc_overlord"), (ResourceLocation)rl.apply("anc_pod"), (ResourceLocation)rl.apply("anc_dreadnaut_ten"));
            map(ItemModule.Kind.INBORN, profile("Inborn").add(INBORN));
            map(ItemModule.Kind.ASSIMILATED, profile("Assimilated").add(ASSIMILATED));
            map(ItemModule.Kind.HIJACKED, profile("Hijacked").add(HIJACKED));
            map(ItemModule.Kind.FERAL, profile("Feral").add(FERAL));
            map(ItemModule.Kind.CRUDE, profile("Crude").add(CRUDE));
            map(ItemModule.Kind.PRIMITIVE, profile("Primitive").add(PRIMITIVE));
            map(ItemModule.Kind.ADAPTED, profile("Adapted").add(ADAPTED));
            map(ItemModule.Kind.NEXUS, profile("Nexus").add(NEXUS));
            map(ItemModule.Kind.DETERRENT, profile("Deterrent").add(DETERRENT));
            map(ItemModule.Kind.PURE, profile("Pure").add(PURE));
            map(ItemModule.Kind.PREEMINENT, profile("Preeminent").add(PREEMINENT));
            map(ItemModule.Kind.ANCIENT, profile("Ancient").add(ANCIENT));
            map(ItemModule.Kind.ASSIMARA, profile("Assimara").add(ASSIMARA));
            map(ItemModule.Kind.DERIVED, profile("Derived").add(DERIVED));
            map(ItemModule.Kind.DESMOID, profile("Desmoid").add(INBORN, ASSIMARA, ASSIMILATED, HIJACKED));
            map(ItemModule.Kind.ESCHAR, profile("Eschar").add(FERAL, CRUDE, PRIMITIVE));
            map(ItemModule.Kind.RESISTANCE, profile("Resistance").add(ADAPTED, NEXUS, DETERRENT));
            map(ItemModule.Kind.IDEAL, profile("Ideal").add(PURE, PREEMINENT, DERIVED, ANCIENT));
            map(ItemModule.Kind.ORIGIN, profile("Origin").add(INBORN, ASSIMARA, ASSIMILATED, HIJACKED, FERAL, CRUDE, PRIMITIVE, ADAPTED, NEXUS, DETERRENT, PURE, PREEMINENT, DERIVED, ANCIENT));
         }
      }

      private static Tier tier(String id) {
         Tier t = new Tier(id);
         TIERS.put(id, t);
         return t;
      }

      private static ModuleProfile profile(String name) {
         return new ModuleProfile(name);
      }

      private static void map(ItemModule.Kind kind, ModuleProfile mp) {
         MODULES.put(kind, mp);
      }

      @Nullable
      public static ModuleProfile getProfileFor(ItemModule.Kind kind) {
         ensureInit();
         return (ModuleProfile)MODULES.get(kind);
      }

      public static Collection<Tier> getAllTiers() {
         ensureInit();
         return Collections.unmodifiableCollection(TIERS.values());
      }

      public static final class Tier {
         public final String id;
         private final Set<ResourceLocation> entityIds = new LinkedHashSet();
         final String langKey;
         final Set<ResourceLocation> ids = new LinkedHashSet();

         Tier(String id) {
            this.id = id;
            this.langKey = "tier.srparasites." + id.toLowerCase(Locale.ROOT);
         }

         public String getDisplayName() {
            return new net.minecraft.util.text.TranslationTextComponent(this.langKey).getString();
         }

         void addIds(ResourceLocation... rs) {
            Collections.addAll(this.ids, rs);
            Collections.addAll(this.entityIds, rs);
         }

         boolean matches(LivingEntity e) {
            ResourceLocation key = EntityList.getType(e);
            return key != null && this.ids.contains(key);
         }

         public Set<ResourceLocation> getEntityIds() {
            return Collections.unmodifiableSet(this.entityIds);
         }

         public String getIdLower() {
            return this.id == null ? "" : this.id.toLowerCase(Locale.ROOT);
         }
      }

      public static final class ModuleProfile {
         public final String name;
         public final LinkedHashSet<Tier> tiers = new LinkedHashSet();

         ModuleProfile(String name) {
            this.name = name;
         }

         ModuleProfile add(Tier... ts) {
            Collections.addAll(this.tiers, ts);
            return this;
         }
      }
   }
}
