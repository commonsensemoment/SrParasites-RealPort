package com.example.scapeandrunparasites.bestiary.client.gui;

import net.minecraftforge.registries.ForgeRegistries;
import com.example.scapeandrunparasites.bestiary.BestiaryEntry;
import com.example.scapeandrunparasites.bestiary.ParasiteTier;
import com.example.scapeandrunparasites.bestiary.SRPBestiaryRegistry;
import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import com.example.scapeandrunparasites.bestiary.net.BestiaryNetwork;
import com.example.scapeandrunparasites.bestiary.net.PacketBestiaryRequest;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;

public class ParasitesPage extends Screen {
   private static final ResourceLocation TEX_BG = new ResourceLocation("srparasites", "textures/gui/bestiary/background.png");
   private static final ResourceLocation TEX_LABEL_BG = new ResourceLocation("srparasites", "textures/gui/bestiary/label_background.png");
   private static final ResourceLocation TEX_MODEL_BG = new ResourceLocation("srparasites", "textures/gui/bestiary/model_background.png");
   private static final ResourceLocation TEX_STATS_BG = new ResourceLocation("srparasites", "textures/gui/bestiary/stats_background.png");
   private static final ResourceLocation TEX_NAME_BG = new ResourceLocation("srparasites", "textures/gui/bestiary/name_background.png");
   private static final ResourceLocation TEX_LORE_BG = new ResourceLocation("srparasites", "textures/gui/bestiary/lore_background.png");
   private static final ResourceLocation TEX_DROP_BG = new ResourceLocation("srparasites", "textures/gui/bestiary/drop_background.png");
   private static final ResourceLocation TEX_WARNING_SHEET = new ResourceLocation("srparasites", "textures/gui/bestiary/warning_sheet.png");
   private static final int LIST_HEADER_H = 18;
   private boolean isJumbled;
   private final PlayerEntity player;
   private BestiaryPage page;
   private ParasiteTier selectedTier;
   private BestiaryEntry selectedMob;
   private boolean suppressPoseFieldUpdates;
   private final List<ParasiteTier> visibleTiers;
   private final List<BestiaryEntry> visibleMobs;
   private final Map<String, LivingEntity> entityCache;
   private float spinDeg;
   private int scrollTiers;
   private int scrollMobs;
   private boolean listScrollDrag;
   private boolean listScrollIsTiers;
   private int listScrollDragStartMouseY;
   private int listScrollDragStartScrollPx;
   private int listScrollTrackX;
   private int listScrollTrackY;
   private int listScrollTrackW;
   private int listScrollTrackH;
   private int listScrollThumbY;
   private int listScrollThumbH;
   private static final int BTN_RUN = 1003;
   private boolean modelRun;
   private boolean renderRunThisCall;
   private boolean syncRequested;
   private static final boolean DEBUG_SYNC = false;
   private static final int THUMB = 28;
   private static final int BTN_H = 20;
   private static final int V_PAD = 8;
   private static final int ROW_H = 36;
   private static final int LIST_X = 30;
   private static final int LIST_W = 140;
   private static final int LIST_TOP = 50;
   private static final int UI_ICON_MARGIN_PX = 3;
   private static final float UI_ICON_SHRINK = 0.92F;
   private static final int UI_DARK_GRAY = 3026478;
   private static final int BTN_HOME = 1000;
   private static final int BTN_TIERS = 1001;
   private static final int BTN_MOBLIST = 1002;
   private static final int BTN_LORE = 1012;
   private boolean lorePopupOpen;
   private final Screen parent;
   private float tierListAnim;
   private float tierListAnimTarget;
   private long tierListAnimLastMs;
   private BestiaryPage pendingPage3;
   private ParasiteTier pendingTier3;
   private BestiaryEntry pendingMob3;
   private int loreScrollPx;
   private boolean loreScrollDrag;
   private int loreScrollDragStartMouseY;
   private int loreScrollDragStartScrollPx;
   private int loreTextX;
   private int loreTextY;
   private int loreTextW;
   private int loreTextH;
   private int loreContentH;
   private int loreScrollTrackX;
   private int loreScrollTrackY;
   private int loreScrollTrackW;
   private int loreScrollTrackH;
   private int loreScrollThumbY;
   private int loreScrollThumbH;
   private boolean modelDragActive;
   private float manualYawDeg;
   private int dragStartMouseX;
   private float dragStartYawDeg;
   private boolean autoRotateModel;
   private float manualPitchDeg;
   private int dragStartMouseY;
   private float dragStartPitchDeg;
   private static final int BTN_ROTATE = 1004;
   private int modelRectX;
   private int modelRectY;
   private int modelRectW;
   private int modelRectH;
   private float modelZoom;
   private static final float MODEL_ZOOM_MIN = 0.35F;
   private static final float MODEL_ZOOM_MAX = 2.75F;
   private static final int BTN_GREENSCREEN = 1005;
   private static final int BGSCREEN_OFF = 0;
   private static final int BGSCREEN_GREEN = 1;
   private static final int BGSCREEN_BLUE = 2;
   private int modelBgScreen;
   private static final int BTN_APPLY_POSE = 1010;
   private static final int BTN_RESET_POSE = 1011;
   private float loreAnim;
   private float loreAnimTarget;
   private boolean lorePopupClosingRefresh;
   private long loreAnimLastMs;
   private int lorePopupX;
   private int lorePopupY;
   private int lorePopupW;
   private int lorePopupH;
   private int loreBackX;
   private int loreBackY;
   private int loreBackW;
   private int loreBackH;
   private GuiTextField tfYaw;
   private GuiTextField tfPitch;
   private GuiTextField tfZoom;
   private GuiTextField tfPanX;
   private GuiTextField tfPanY;
   private float mobDetailAnim;
   private float mobDetailAnimTarget;
   private long mobDetailAnimLastMs;
   private float mobListAnim;
   private float mobListAnimTarget;
   private long mobListAnimLastMs;
   private boolean tierListEnterFromRight;
   private BestiaryPage pendingPage2;
   private ParasiteTier pendingTier2;
   private BestiaryEntry pendingMob2;
   private int dropsScrollPx;
   private boolean dropsScrollDrag;
   private int dropsScrollDragStartMouseY;
   private int dropsScrollDragStartScrollPx;
   private int dropsViewX;
   private int dropsViewY;
   private int dropsViewW;
   private int dropsViewH;
   private int dropsContentH;
   private int dropsScrollTrackX;
   private int dropsScrollTrackY;
   private int dropsScrollTrackW;
   private int dropsScrollTrackH;
   private int dropsScrollThumbY;
   private int dropsScrollThumbH;
   private ItemStack hoveredDropStack;
   private int hoveredDropMouseX;
   private int hoveredDropMouseY;
   private BestiaryPage pendingPage;
   private ParasiteTier pendingTier;
   private BestiaryEntry pendingMob;
   private int lastW;
   private int lastH;
   private boolean poseControlsInit;
   private static final boolean DEBUG_DROPS = false;
   private static final Map<String, String> CFG_CATEGORY_TO_FAMILY = new HashMap();
   private boolean dropsLoaded;
   private long dropsLastModified;
   private final Map<String, List<DropEntry>> dropsByCategory;
   private final Set<String> knownCategories;
   private boolean modelPanActive;
   private int panStartMouseX;
   private int panStartMouseY;
   private int modelPanX;
   private int modelPanY;
   private int panStartX;
   private int panStartY;
   private static final Map<ParasiteTier, ItemStack> TIER_ICONS = new HashMap();
   private static final ItemStack DEFAULT_TIER_ICON;

   private int LIST_VIEW_TOP() {
      return 68;
   }

   private int LIST_BOTTOM() {
      return this.height - 40;
   }

   private void startMobListExit(BestiaryPage nextPage, ParasiteTier nextTier, BestiaryEntry nextMob) {
      this.pendingPage2 = nextPage;
      this.pendingTier2 = nextTier;
      this.pendingMob2 = nextMob;
      this.mobListAnimTarget = 0.0F;
      this.mobListAnimLastMs = 0L;
      if (nextPage == ParasitesPage.BestiaryPage.MOB_DETAIL) {
         this.mobDetailAnim = 0.0F;
         this.mobDetailAnimTarget = 1.0F;
         this.mobDetailAnimLastMs = 0L;
      }

   }

   private void startTierListExit(BestiaryPage nextPage, ParasiteTier nextTier, BestiaryEntry nextMob) {
      this.pendingPage3 = nextPage;
      this.pendingTier3 = nextTier;
      this.pendingMob3 = nextMob;
      this.tierListAnimTarget = 0.0F;
      this.tierListAnimLastMs = 0L;
   }

   public ParasitesPage(PlayerEntity player, Screen parent) {
      this.page = ParasitesPage.BestiaryPage.HOME;
      this.selectedTier = null;
      this.selectedMob = null;
      this.suppressPoseFieldUpdates = false;
      this.visibleTiers = new ArrayList();
      this.visibleMobs = new ArrayList();
      this.entityCache = new HashMap();
      this.spinDeg = 0.0F;
      this.scrollTiers = 0;
      this.scrollMobs = 0;
      this.listScrollDrag = false;
      this.listScrollIsTiers = false;
      this.listScrollDragStartMouseY = 0;
      this.listScrollDragStartScrollPx = 0;
      this.listScrollTrackX = 0;
      this.listScrollTrackY = 0;
      this.listScrollTrackW = 0;
      this.listScrollTrackH = 0;
      this.listScrollThumbY = 0;
      this.listScrollThumbH = 0;
      this.modelRun = false;
      this.renderRunThisCall = false;
      this.syncRequested = false;
      this.lorePopupOpen = false;
      this.tierListAnim = 1.0F;
      this.tierListAnimTarget = 1.0F;
      this.tierListAnimLastMs = 0L;
      this.pendingPage3 = null;
      this.pendingTier3 = null;
      this.pendingMob3 = null;
      this.loreScrollPx = 0;
      this.loreScrollDrag = false;
      this.loreScrollDragStartMouseY = 0;
      this.loreScrollDragStartScrollPx = 0;
      this.loreTextX = 0;
      this.loreTextY = 0;
      this.loreTextW = 0;
      this.loreTextH = 0;
      this.loreContentH = 0;
      this.loreScrollTrackX = 0;
      this.loreScrollTrackY = 0;
      this.loreScrollTrackW = 0;
      this.loreScrollTrackH = 0;
      this.loreScrollThumbY = 0;
      this.loreScrollThumbH = 0;
      this.modelDragActive = false;
      this.manualYawDeg = 0.0F;
      this.dragStartMouseX = 0;
      this.dragStartYawDeg = 0.0F;
      this.autoRotateModel = true;
      this.manualPitchDeg = 0.0F;
      this.dragStartMouseY = 0;
      this.dragStartPitchDeg = 0.0F;
      this.modelZoom = 1.0F;
      this.modelBgScreen = 0;
      this.loreAnim = 0.0F;
      this.loreAnimTarget = 0.0F;
      this.lorePopupClosingRefresh = false;
      this.loreAnimLastMs = 0L;
      this.lorePopupX = 0;
      this.lorePopupY = 0;
      this.lorePopupW = 0;
      this.lorePopupH = 0;
      this.loreBackX = 0;
      this.loreBackY = 0;
      this.loreBackW = 80;
      this.loreBackH = 20;
      this.mobDetailAnim = 1.0F;
      this.mobDetailAnimTarget = 1.0F;
      this.mobDetailAnimLastMs = 0L;
      this.mobListAnim = 1.0F;
      this.mobListAnimTarget = 1.0F;
      this.mobListAnimLastMs = 0L;
      this.tierListEnterFromRight = false;
      this.pendingPage2 = null;
      this.pendingTier2 = null;
      this.pendingMob2 = null;
      this.dropsScrollPx = 0;
      this.dropsScrollDrag = false;
      this.dropsScrollDragStartMouseY = 0;
      this.dropsScrollDragStartScrollPx = 0;
      this.dropsViewX = 0;
      this.dropsViewY = 0;
      this.dropsViewW = 0;
      this.dropsViewH = 0;
      this.dropsContentH = 0;
      this.dropsScrollTrackX = 0;
      this.dropsScrollTrackY = 0;
      this.dropsScrollTrackW = 0;
      this.dropsScrollTrackH = 0;
      this.dropsScrollThumbY = 0;
      this.dropsScrollThumbH = 0;
      this.hoveredDropStack = ItemStack.EMPTY;
      this.hoveredDropMouseX = 0;
      this.hoveredDropMouseY = 0;
      this.pendingPage = null;
      this.pendingTier = null;
      this.pendingMob = null;
      this.lastW = -1;
      this.lastH = -1;
      this.poseControlsInit = false;
      this.dropsLoaded = false;
      this.dropsLastModified = -1L;
      this.dropsByCategory = new HashMap();
      this.knownCategories = new HashSet();
      this.modelPanActive = false;
      this.panStartMouseX = 0;
      this.panStartMouseY = 0;
      this.modelPanX = 0;
      this.modelPanY = 0;
      this.panStartX = 0;
      this.panStartY = 0;
      this.player = player;
      this.parent = parent;
   }

   public void openParasitesRoot() {
      this.page = ParasitesPage.BestiaryPage.PARASITES;
      this.selectedTier = null;
      this.selectedMob = null;
      this.visibleTiers.clear();
      this.visibleMobs.clear();
      this.tierListEnterFromRight = false;
      this.tierListAnim = 0.0F;
      this.tierListAnimTarget = 1.0F;
      this.tierListAnimLastMs = 0L;
   }

   private static float clamp01(float v) {
      return Math.max(0.0F, Math.min(1.0F, v));
   }

   private static float smoothstep(float a) {
      a = clamp01(a);
      return a * a * (3.0F - 2.0F * a);
   }

   private void startMobDetailExit(BestiaryPage nextPage, ParasiteTier nextTier, BestiaryEntry nextMob) {
      this.pendingPage = nextPage;
      this.pendingTier = nextTier;
      this.pendingMob = nextMob;
      this.mobDetailAnimTarget = 0.0F;
      this.mobDetailAnimLastMs = 0L;
      this.loreAnimTarget = 0.0F;
      this.lorePopupClosingRefresh = false;
      if (nextPage == ParasitesPage.BestiaryPage.MOB_LIST) {
         this.mobListAnim = 0.0F;
         this.mobListAnimTarget = 1.0F;
         this.mobListAnimLastMs = 0L;
      }

   }

   private File getMobsCfgFile() {
      return new File(this.minecraft.field_71412_D, "config/srparasites/SRParasitesMobs.cfg");
   }

   private void drawAnimatedStripVertical(ResourceLocation sheet, int frames, int x, int y, int w, int h, int frameW, int frameH, int frameDurationMs) {
      long nowMs = System.nanoTime() / 1000000L;
      long index = nowMs / (long)Math.max(1, frameDurationMs) % (long)Math.max(1, frames);
      int u = 0;
      int v = (int)index * frameH;
      int sheetH = frames * frameH;
      this.minecraft.getInstance().bind(sheet);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      AbstractGui.blit(x, y, (float)u, (float)v, frameW, frameH, w, h, (float)frameW, (float)sheetH);
   }

   private void applyTierScrollLayout() {
      int contentH = this.visibleTiers.size() * 36;
      int maxScroll = Math.max(0, contentH - (this.LIST_BOTTOM() - this.LIST_VIEW_TOP()));
      this.scrollTiers = Math.max(0, Math.min(this.scrollTiers, maxScroll));

      for(Button b : this.buttons) {
         if (b instanceof ListButton && b.field_146127_k >= 100 && b.field_146127_k < 200) {
            ListButton lb = (ListButton)b;
            int rowY = lb.rowTopY - this.scrollTiers;
            b.y = rowY + 4;
            boolean inView = rowY + 28 > this.LIST_VIEW_TOP() && rowY < this.LIST_BOTTOM();
            b.visible = inView;
         }
      }

   }

   private void applyMobScrollLayout() {
      int contentH = this.visibleMobs.size() * 36;
      int maxScroll = Math.max(0, contentH - (this.LIST_BOTTOM() - this.LIST_VIEW_TOP()));
      this.scrollMobs = Math.max(0, Math.min(this.scrollMobs, maxScroll));

      for(Button b : this.buttons) {
         if (b instanceof ListButton && b.field_146127_k >= 200 && b.field_146127_k < 300) {
            ListButton lb = (ListButton)b;
            int rowY = lb.rowTopY - this.scrollMobs;
            b.y = rowY + 4;
            boolean inView = rowY + 28 > this.LIST_VIEW_TOP() && rowY < this.LIST_BOTTOM();
            b.visible = inView;
         }
      }

   }

   private void drawPanel(ResourceLocation tex, int x, int y, int w, int h) {
      this.minecraft.getInstance().bind(tex);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      AbstractGui.blit(x, y, 0.0F, 0.0F, 256, 256, w, h, 256.0F, 256.0F);
   }

   public void func_146274_d() throws IOException {
      super.func_146274_d();
      int dWheel = Mouse.getEventDWheel();
      if (dWheel != 0) {
         if (this.lorePopupOpen) {
            int wheelDir = (int)Math.signum((float)dWheel);
            int step = 14;
            this.loreScrollPx += (wheelDir < 0 ? step : -step) * 3;
            this.clampLoreScroll();
         } else {
            int wheelDir = (int)Math.signum((float)dWheel);
            if (!this.lorePopupOpen && this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.selectedMob != null && dWheel != 0) {
               int mx = Mouse.getEventX() * this.width / this.minecraft.getWindow().getScreenWidth();
               int my = this.height - Mouse.getEventY() * this.height / this.minecraft.getWindow().getScreenHeight() - 1;
               boolean overDrops = mx >= this.dropsViewX && mx < this.dropsViewX + this.dropsViewW && my >= this.dropsViewY && my < this.dropsViewY + this.dropsViewH;
               if (overDrops && this.dropsContentH > this.dropsViewH) {
                  int step = 14;
                  this.dropsScrollPx += (wheelDir < 0 ? step : -step) * 3;
                  this.clampDropsScroll();
                  return;
               }
            }

            if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.selectedMob != null) {
               int mx = Mouse.getEventX() * this.width / this.minecraft.getWindow().getScreenWidth();
               int my = this.height - Mouse.getEventY() * this.height / this.minecraft.getWindow().getScreenHeight() - 1;
               boolean overModel = mx >= this.modelRectX && mx < this.modelRectX + this.modelRectW && my >= this.modelRectY && my < this.modelRectY + this.modelRectH;
               if (this.isBgScreenActive() || overModel) {
                  float step = 0.1F;
                  if (wheelDir > 0) {
                     this.modelZoom += step;
                  } else {
                     this.modelZoom -= step;
                  }

                  this.modelZoom = Math.max(0.35F, Math.min(2.75F, this.modelZoom));
                  this.syncPoseFieldsFromState();
                  return;
               }
            }

            int delta = (int)Math.signum((float)dWheel) * -18;
            switch (this.page) {
               case PARASITES:
                  this.scrollTiers += delta * 2;
                  this.applyTierScrollLayout();
                  break;
               case MOB_LIST:
                  this.scrollMobs += delta * 2;
                  this.applyMobScrollLayout();
            }

         }
      }
   }

   private static String loreKeyFromMobId(String mobId) {
      ResourceLocation rl = mobId.indexOf(58) >= 0 ? new ResourceLocation(mobId) : new ResourceLocation("srparasites", mobId);
      return "lore." + rl.getNamespace() + "." + rl.getPath();
   }

   private static String tierLangKey(ParasiteTier t) {
      String key = t.name().toLowerCase(Locale.ROOT);
      if ("infected".equals(key)) {
         key = "assimilated";
      }

      return "bestiary.tier." + key;
   }

   private String distort(String s) {
      return GuiDistortionHelper.jamTextIfNeeded(s, this.isJumbled);
   }

   public void init() {
      super.init();
      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      Keyboard.enableRepeatEvents(true);
      this.buttons.clear();
      if (!this.syncRequested) {
         this.syncRequested = true;
         BestiaryNetwork.CH.sendToServer(new PacketBestiaryRequest());
      }

      int navY = 10;
      int navHomeX = 10;
      int navHomeW = 60;
      int navTiersX = 74;
      int navTiersW = 60;
      int navMobListX = 138;
      int navMobListW = 80;
      switch (this.page) {
         case PARASITES:
            this.visibleMobs.clear();
            this.visibleTiers.clear();
            IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
            if (prog != null) {
               for(ParasiteTier t : GuiBestiary.getDisplayOrderLocalized()) {
                  if (prog.isTierSeen(t)) {
                     this.visibleTiers.add(t);
                  }
               }
            }

            int rowTop = this.LIST_VIEW_TOP();

            for(int i = 0; i < this.visibleTiers.size(); ++i) {
               ParasiteTier t = (ParasiteTier)this.visibleTiers.get(i);
               String tierLabel = this.distort(I18n.get(tierLangKey(t), new Object[0]));
               ItemStack icon = (ItemStack)TIER_ICONS.get(t);
               if (icon == null || icon.isEmpty()) {
                  icon = DEFAULT_TIER_ICON;
               }

               this.buttons.add(new TierButton(100 + i, 30, rowTop, 140, 20, tierLabel, t, icon));
               rowTop += 36;
            }

            this.scrollTiers = 0;
            this.applyTierScrollLayout();
            this.buttons.add(new AnimatedButton(1000, 10, 10, 60, 20, this.distort(I18n.get("bestiary.nav.home", new Object[0])), 0));
            break;
         case MOB_LIST:
            this.visibleMobs.clear();
            IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
            if (prog != null && this.selectedTier != null) {
               for(BestiaryEntry e : SRPBestiaryRegistry.all()) {
                  if (e.tier == this.selectedTier && isKnown(prog, e)) {
                     this.visibleMobs.add(e);
                  }
               }
            }

            int rowTop = this.LIST_VIEW_TOP();

            for(int i = 0; i < this.visibleMobs.size(); ++i) {
               BestiaryEntry e = (BestiaryEntry)this.visibleMobs.get(i);
               String name = this.distort(I18n.get(e.nameKey, new Object[0]));
               this.buttons.add(new MobListEntryButton(200 + i, 30, rowTop, 140, 20, name));
               rowTop += 36;
            }

            this.applyMobScrollLayout();
            this.buttons.add(new AnimatedButton(1000, 10, 10, 60, 20, this.distort(I18n.get("bestiary.nav.home", new Object[0])), 0));
            this.buttons.add(new AnimatedButton(1001, 74, 10, 60, 20, this.distort(I18n.get("bestiary.nav.tiers", new Object[0])), 0));
            break;
         case HOME:
            int cx = this.width / 2;
            this.buttons.add(new Button(10, cx - 60, 70, 120, 20, this.distort(I18n.get("bestiary.tab.parasites", new Object[0]))));
            this.buttons.add(new Button(11, cx - 60, 95, 120, 20, this.distort(I18n.get("bestiary.tab.blocks", new Object[0]))));
            this.buttons.add(new Button(12, cx - 60, 120, 120, 20, this.distort(I18n.get("bestiary.tab.celestial", new Object[0]))));
            this.buttons.add(new Button(14, cx - 60, 170, 120, 20, this.distort(I18n.get("bestiary.tab.systems", new Object[0]))));
            this.buttons.add(new Button(13, cx - 60, 145, 120, 20, this.distort(I18n.get("bestiary.tab.effects", new Object[0]))));
            break;
         case MOB_DETAIL:
            if (this.isBgScreenActive()) {
               int bottomY = this.height - 24;
               int gap = 6;
               int gsW = 140;
               int rotW = 130;
               int runW = 90;
               int x = this.width - 10;
               x -= gsW;
               this.buttons.add(new Button(1005, x, bottomY, gsW, 20, this.distort(I18n.get(this.getBgScreenLabelKey(), new Object[0]))));
               x -= gap;
               x -= rotW;
               this.buttons.add(new Button(1004, x, bottomY, rotW, 20, this.autoRotateModel ? this.distort(I18n.get("bestiary.controls.rotation.on", new Object[0])) : this.distort(I18n.get("bestiary.controls.rotation.off", new Object[0]))));
               x -= gap;
               x -= runW;
               this.buttons.add(new Button(1003, x, bottomY, runW, 20, this.modelRun ? this.distort(I18n.get("bestiary.controls.run.on", new Object[0])) : this.distort(I18n.get("bestiary.controls.run.off", new Object[0]))));
            } else {
               this.buttons.add(new AnimatedButton(1000, 10, 10, 60, 20, this.distort(I18n.get("bestiary.nav.home", new Object[0])), 0));
               this.buttons.add(new AnimatedButton(1001, 74, 10, 60, 20, this.distort(I18n.get("bestiary.nav.tiers", new Object[0])), 0));
               this.buttons.add(new AnimatedButton(1002, 138, 10, 80, 20, this.distort(I18n.get("bestiary.nav.mob_list", new Object[0])), 0));
               int runX = 222;
               int runW = 90;
               this.buttons.add(new AnimatedButton(1003, runX, 10, runW, 20, this.modelRun ? this.distort(I18n.get("bestiary.controls.run.on", new Object[0])) : this.distort(I18n.get("bestiary.controls.run.off", new Object[0])), 0));
               int rotX = runX + runW + 4;
               int rotW = 130;
               this.buttons.add(new AnimatedButton(1004, rotX, 10, rotW, 20, this.autoRotateModel ? this.distort(I18n.get("bestiary.controls.rotation.on", new Object[0])) : this.distort(I18n.get("bestiary.controls.rotation.off", new Object[0])), 0));
               int gsW = 140;
               int gsBtnX = this.width - 10 - gsW;
               int gsBtnY = this.height - 18 - 22;
               this.buttons.add(new AnimatedButton(1005, gsBtnX, gsBtnY, gsW, 20, this.distort(I18n.get(this.getBgScreenLabelKey(), new Object[0])), 1));
               int loreW = 110;
               int loreX = gsBtnX - 6 - loreW;
               IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
               int kills = 0;
               if (prog != null && this.selectedMob != null) {
                  kills = prog.getKills(this.selectedMob.mobId);
               }

               int loreMin = 10;
               if (this.selectedMob != null && this.selectedMob.minLoreKill > 0) {
                  loreMin = this.selectedMob.minLoreKill;
               }

               String loreLabel;
               if (kills >= loreMin) {
                  loreLabel = this.distort(I18n.exists("bestiary.lore") ? I18n.get("bestiary.lore", new Object[0]) : I18n.get("bestiary.lore_fallback", new Object[0]));
               } else {
                  loreLabel = this.distort(I18n.get("bestiary.lore_unlocks_at_n", new Object[]{loreMin}));
               }

               this.buttons.add(new AnimatedButton(1012, loreX, gsBtnY, loreW, 20, loreLabel, 1));
            }
      }

   }

   private static boolean isKnown(IBestiaryProgress prog, BestiaryEntry e) {
      if (prog != null && e != null) {
         return prog.getKills(e.mobId) > 0 ? true : prog.isMobSeen(e.mobId);
      } else {
         return false;
      }
   }

   protected void func_146284_a(Button button) throws IOException {
      if (this.lorePopupOpen && button.field_146127_k != 1012) {
         this.loreAnimTarget = 0.0F;
         this.lorePopupClosingRefresh = false;
      }

      if (button.field_146127_k == 1000) {
         if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL) {
            this.startMobDetailExit(ParasitesPage.BestiaryPage.HOME, (ParasiteTier)null, (BestiaryEntry)null);
         } else if (this.page == ParasitesPage.BestiaryPage.MOB_LIST) {
            this.startMobListExit(ParasitesPage.BestiaryPage.HOME, (ParasiteTier)null, (BestiaryEntry)null);
         } else {
            this.lorePopupOpen = false;
            this.resetModelPan();
            if (this.parent != null) {
               this.minecraft.setScreen(this.parent);
            } else {
               this.page = ParasitesPage.BestiaryPage.HOME;
               this.selectedTier = null;
               this.selectedMob = null;
               this.visibleMobs.clear();
               this.visibleTiers.clear();
               this.init();
            }
         }
      } else if (button.field_146127_k == 1001) {
         if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL) {
            this.startMobDetailExit(ParasitesPage.BestiaryPage.PARASITES, (ParasiteTier)null, (BestiaryEntry)null);
         } else if (this.page == ParasitesPage.BestiaryPage.MOB_LIST) {
            this.startMobListExit(ParasitesPage.BestiaryPage.PARASITES, (ParasiteTier)null, (BestiaryEntry)null);
         } else {
            this.resetModelPan();
            this.lorePopupOpen = false;
            this.tierListEnterFromRight = false;
            this.tierListAnim = 0.0F;
            this.tierListAnimTarget = 1.0F;
            this.tierListAnimLastMs = 0L;
            this.page = ParasitesPage.BestiaryPage.PARASITES;
            this.selectedMob = null;
            this.visibleMobs.clear();
            this.selectedTier = null;
            this.init();
         }
      } else if (button.field_146127_k == 1010) {
         this.applyPoseFromFields();
         this.syncPoseFieldsFromState();
      } else if (button.field_146127_k == 1011) {
         this.resetPoseFields();
         this.syncPoseFieldsFromState();
      } else if (button.field_146127_k == 1003) {
         this.modelRun = !this.modelRun;
         this.init();
      } else if (button.field_146127_k == 1004) {
         this.autoRotateModel = !this.autoRotateModel;
         if (this.autoRotateModel) {
            this.modelDragActive = false;
         }

         this.init();
      } else if (button.field_146127_k == 1005) {
         ++this.modelBgScreen;
         if (this.modelBgScreen > 2) {
            this.modelBgScreen = 0;
         }

         if (this.isBgScreenActive()) {
            this.autoRotateModel = false;
            this.modelDragActive = false;
            this.modelPanActive = false;
            this.ensurePoseFields();
            this.syncPoseFieldsFromState();
         } else {
            this.modelPanActive = false;
         }

         this.init();
      } else if (button.field_146127_k == 1012) {
         if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.selectedMob != null) {
            IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
            int kills = prog != null ? prog.getKills(this.selectedMob.mobId) : 0;
            int loreMin = 10;
            if (this.selectedMob.minLoreKill > 0) {
               loreMin = this.selectedMob.minLoreKill;
            }

            if (kills >= loreMin) {
               if (!this.lorePopupOpen) {
                  this.lorePopupOpen = true;
                  this.loreAnim = 0.0F;
                  this.loreAnimTarget = 1.0F;
                  this.loreAnimLastMs = 0L;
                  this.lorePopupClosingRefresh = false;
                  this.init();
               } else {
                  if (this.loreAnimTarget > 0.5F) {
                     this.loreAnimTarget = 0.0F;
                  } else {
                     this.loreAnimTarget = 1.0F;
                  }

                  this.lorePopupClosingRefresh = false;
               }
            }
         }

      } else if (button.field_146127_k == 1002) {
         if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL) {
            this.startMobDetailExit(ParasitesPage.BestiaryPage.MOB_LIST, this.selectedTier, (BestiaryEntry)null);
         } else {
            this.lorePopupOpen = false;
            this.resetModelPan();
            this.resetModelView();
            this.modelRun = false;
            this.modelZoom = 1.0F;
            this.page = ParasitesPage.BestiaryPage.MOB_LIST;
            this.selectedMob = null;
            this.init();
         }
      } else {
         switch (this.page) {
            case PARASITES:
               int idx = button.field_146127_k - 100;
               if (idx >= 0 && idx < this.visibleTiers.size()) {
                  this.lorePopupOpen = false;
                  this.selectedTier = (ParasiteTier)this.visibleTiers.get(idx);
                  this.startTierListExit(ParasitesPage.BestiaryPage.MOB_LIST, this.selectedTier, (BestiaryEntry)null);
                  return;
               }
               break;
            case MOB_LIST:
               int idx = button.field_146127_k - 200;
               if (idx >= 0 && idx < this.visibleMobs.size()) {
                  this.lorePopupOpen = false;
                  BestiaryEntry next = (BestiaryEntry)this.visibleMobs.get(idx);
                  this.resetModelView();
                  this.modelRun = false;
                  this.modelZoom = 1.0F;
                  this.startMobListExit(ParasitesPage.BestiaryPage.MOB_DETAIL, this.selectedTier, next);
                  return;
               }
               break;
            case HOME:
               if (button.field_146127_k == 10) {
                  this.page = ParasitesPage.BestiaryPage.PARASITES;
                  this.selectedTier = null;
                  this.selectedMob = null;
                  this.tierListEnterFromRight = false;
                  this.tierListAnim = 0.0F;
                  this.tierListAnimTarget = 1.0F;
                  this.tierListAnimLastMs = 0L;
                  this.init();
               } else if (button.field_146127_k == 11) {
                  this.minecraft.setScreen(new BlocksPage(this.player, this));
               } else if (button.field_146127_k == 12) {
                  this.minecraft.setScreen(new CelestialEventsPage(this.player, this));
               } else if (button.field_146127_k == 13) {
                  this.minecraft.setScreen(new StatusEffectsPage(this.player, this));
               } else if (button.field_146127_k == 14) {
                  this.minecraft.setScreen(new SystemsPage(this.player, this));
               }
            case MOB_DETAIL:
         }

      }
   }

   private void renderEntityPreviewDetail(String mobId, int cx, int cy, int boxW, int boxH, float yawDeg, float pitchDeg) {
      boolean prev = this.renderRunThisCall;
      this.renderRunThisCall = this.modelRun;
      this.renderEntityPreview(mobId, cx, cy, boxW, boxH, yawDeg, pitchDeg);
      this.renderRunThisCall = prev;
   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      this.hoveredDropStack = ItemStack.EMPTY;
      this.hoveredDropMouseX = mouseX;
      this.hoveredDropMouseY = mouseY;
      float t = ((float)this.player.tickCount + partialTicks) / 10.0F;
      long nowMs = net.minecraft.util.Util.getMillis();
      if (this.loreAnimLastMs == 0L) {
         this.loreAnimLastMs = nowMs;
      }

      float dt = (float)(nowMs - this.loreAnimLastMs) / 1000.0F;
      this.loreAnimLastMs = nowMs;
      float speed = 12.0F;
      float k = 1.0F - (float)Math.exp((double)(-speed * Math.max(0.0F, Math.min(dt, 0.1F))));
      this.loreAnim += (this.loreAnimTarget - this.loreAnim) * k;
      long nowMs2 = net.minecraft.util.Util.getMillis();
      if (this.mobDetailAnimLastMs == 0L) {
         this.mobDetailAnimLastMs = nowMs2;
      }

      float dt2 = (float)(nowMs2 - this.mobDetailAnimLastMs) / 1000.0F;
      this.mobDetailAnimLastMs = nowMs2;
      float speed2 = 12.0F;
      float k2 = 1.0F - (float)Math.exp((double)(-speed2 * Math.max(0.0F, Math.min(dt2, 0.1F))));
      this.mobDetailAnim += (this.mobDetailAnimTarget - this.mobDetailAnim) * k2;
      if (this.pendingPage != null && this.mobDetailAnimTarget == 0.0F && this.mobDetailAnim <= 0.001F) {
         BestiaryPage next = this.pendingPage;
         this.page = this.pendingPage;
         if (this.page == ParasitesPage.BestiaryPage.PARASITES) {
            this.tierListEnterFromRight = false;
            this.tierListAnim = 0.0F;
            this.tierListAnimTarget = 1.0F;
            this.tierListAnimLastMs = 0L;
         }

         this.selectedTier = this.pendingTier;
         this.selectedMob = this.pendingMob;
         this.pendingPage = null;
         this.pendingTier = null;
         this.pendingMob = null;
         if (next == ParasitesPage.BestiaryPage.MOB_LIST) {
            this.mobListAnim = 0.0F;
            this.mobListAnimTarget = 1.0F;
            this.mobListAnimLastMs = net.minecraft.util.Util.getMillis();
         } else if (next == ParasitesPage.BestiaryPage.MOB_DETAIL) {
            this.mobDetailAnim = 0.0F;
            this.mobDetailAnimTarget = 1.0F;
            this.mobDetailAnimLastMs = net.minecraft.util.Util.getMillis();
         } else {
            this.mobDetailAnim = 1.0F;
            this.mobDetailAnimTarget = 1.0F;
            this.mobDetailAnimLastMs = net.minecraft.util.Util.getMillis();
         }

         this.init();
      }

      long nowMs3 = net.minecraft.util.Util.getMillis();
      if (this.mobListAnimLastMs == 0L) {
         this.mobListAnimLastMs = nowMs3;
      }

      float dt3 = (float)(nowMs3 - this.mobListAnimLastMs) / 1000.0F;
      this.mobListAnimLastMs = nowMs3;
      float speed3 = 12.0F;
      float k3 = 1.0F - (float)Math.exp((double)(-speed3 * Math.max(0.0F, Math.min(dt3, 0.1F))));
      this.mobListAnim += (this.mobListAnimTarget - this.mobListAnim) * k3;
      if (this.pendingPage2 != null && this.mobListAnimTarget == 0.0F && this.mobListAnim <= 0.001F) {
         this.page = this.pendingPage2;
         if (this.page == ParasitesPage.BestiaryPage.HOME) {
            this.selectedTier = null;
            this.selectedMob = null;
            this.visibleMobs.clear();
            this.visibleTiers.clear();
         }

         if (this.page == ParasitesPage.BestiaryPage.PARASITES) {
            this.tierListEnterFromRight = false;
            this.tierListAnim = 0.0F;
            this.tierListAnimTarget = 1.0F;
            this.tierListAnimLastMs = 0L;
         }

         this.selectedTier = this.pendingTier2;
         this.selectedMob = this.pendingMob2;
         this.pendingPage2 = null;
         this.pendingTier2 = null;
         this.pendingMob2 = null;
         this.mobListAnim = 1.0F;
         this.mobListAnimTarget = 1.0F;
         this.mobListAnimLastMs = 0L;
         if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL) {
            this.mobDetailAnim = 0.0F;
            this.mobDetailAnimTarget = 1.0F;
            this.mobDetailAnimLastMs = 0L;
         }

         this.init();
      }

      if (this.lorePopupOpen && this.loreAnimTarget == 0.0F && this.loreAnim <= 0.001F) {
         this.loreAnim = 0.0F;
         this.lorePopupOpen = false;
         if (!this.lorePopupClosingRefresh) {
            this.lorePopupClosingRefresh = true;
            this.init();
         }
      } else if (this.loreAnimTarget > 0.0F) {
         this.lorePopupClosingRefresh = false;
      }

      String title = this.distort(I18n.get("item.srparasites.srp_field_guide.name", new Object[0]));
      long nowMs4 = net.minecraft.util.Util.getMillis();
      if (this.tierListAnimLastMs == 0L) {
         this.tierListAnimLastMs = nowMs4;
      }

      float dt4 = (float)(nowMs4 - this.tierListAnimLastMs) / 1000.0F;
      this.tierListAnimLastMs = nowMs4;
      float speed4 = 12.0F;
      float k4 = 1.0F - (float)Math.exp((double)(-speed4 * Math.max(0.0F, Math.min(dt4, 0.1F))));
      this.tierListAnim += (this.tierListAnimTarget - this.tierListAnim) * k4;
      if (this.pendingPage3 != null && this.tierListAnimTarget == 0.0F && this.tierListAnim <= 0.001F) {
         BestiaryPage next = this.pendingPage3;
         this.page = this.pendingPage3;
         this.selectedTier = this.pendingTier3;
         this.selectedMob = this.pendingMob3;
         this.pendingPage3 = null;
         this.pendingTier3 = null;
         this.pendingMob3 = null;
         this.tierListAnim = 1.0F;
         this.tierListAnimTarget = 1.0F;
         this.tierListAnimLastMs = 0L;
         if (next == ParasitesPage.BestiaryPage.MOB_LIST) {
            this.mobListAnim = 0.0F;
            this.mobListAnimTarget = 1.0F;
            this.mobListAnimLastMs = 0L;
         } else if (next == ParasitesPage.BestiaryPage.MOB_DETAIL) {
            this.mobDetailAnim = 0.0F;
            this.mobDetailAnimTarget = 1.0F;
            this.mobDetailAnimLastMs = 0L;
         }

         this.init();
      }

      int titleW = this.font.width(title);
      int titleX = this.width - titleW - 10;
      int titleY = 12;
      boolean hoverTitle = mouseX >= titleX && mouseX <= titleX + titleW && mouseY >= titleY && mouseY <= titleY + this.font.lineHeight;
      float wiggleX = 0.0F;
      float wiggleY = 0.0F;
      if (hoverTitle) {
         wiggleX = (float)Math.sin((double)(t * 2.0F)) * 0.4F;
         wiggleY = (float)Math.sin((double)(t * 3.0F)) * 0.6F;
      }

      RenderSystem.pushMatrix();
      RenderSystem.translatef(wiggleX, wiggleY, 0.0F);
      this.drawString(this.font, title, titleX, titleY, 16777215);
      RenderSystem.popMatrix();
      if (this.page != ParasitesPage.BestiaryPage.MOB_DETAIL || this.autoRotateModel) {
         this.spinDeg += partialTicks * 1.5F;
      }

      switch (this.page) {
         case PARASITES:
            float a = smoothstep(this.tierListAnim);
            int xOff = this.getTierPageXOff();
            RenderSystem.pushMatrix();
            RenderSystem.enableBlend();
            RenderSystem.translatef((float)xOff, 0.0F, 0.0F);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, a);
            this.drawTierPanelBackground(18);
            this.drawString(this.font, this.distort(I18n.get("bestiary.parasite_tiers", new Object[0])), 20, 40, 16777215);
            this.drawListScrollbar(true);
            if (this.selectedTier != null && (this.pendingPage3 != ParasitesPage.BestiaryPage.MOB_LIST || this.tierListAnimTarget != 0.0F)) {
               this.drawTierPreview(this.selectedTier, 180, 70);
            }

            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.popMatrix();
            break;
         case MOB_LIST:
            if (this.selectedTier != null) {
               float a = smoothstep(this.mobListAnim);
               int leftOffX = -230;
               int rightOffX = this.width + 60;
               int leftXOff = (int)((float)leftOffX * (1.0F - a));
               int rightXOff = (int)((float)rightOffX * (1.0F - a));
               RenderSystem.pushMatrix();
               RenderSystem.translatef((float)leftXOff, 0.0F, 0.0F);
               this.drawTierPanelBackground(18);
               String tierLabel = this.distort(I18n.get("bestiary.tier." + this.selectedTier.name().toLowerCase(Locale.ROOT), new Object[0]));
               this.drawString(this.font, this.distort(I18n.get("bestiary.tier_label", new Object[]{tierLabel})), 20, 40, 16777215);
               this.drawListScrollbar(false);
               RenderSystem.popMatrix();
               RenderSystem.pushMatrix();
               RenderSystem.translatef((float)rightXOff, 0.0F, 0.0F);
               this.drawMobListWithRenders(this.visibleMobs, 190);
               RenderSystem.popMatrix();
            }
            break;
         case HOME:
            this.drawCenteredString(this.font, this.distort(I18n.get("bestiary.select_category", new Object[0])), this.width / 2, 35, 11184810);
            break;
         case MOB_DETAIL:
            if (this.selectedMob != null) {
               float a = smoothstep(this.mobDetailAnim);
               int offX = (int)((1.0F - a) * (float)(this.width + 60));
               RenderSystem.pushMatrix();
               RenderSystem.enableBlend();
               RenderSystem.translatef((float)offX, 0.0F, 0.0F);
               RenderSystem.color4f(1.0F, 1.0F, 1.0F, a);
               this.drawMobDetail(this.selectedMob, 20, 40, mouseX - offX, mouseY, partialTicks);
               RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.disableBlend();
               RenderSystem.popMatrix();
            }
      }

      if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.selectedMob != null && this.lorePopupOpen && !this.isBgScreenActive() && this.loreAnim > 0.0F) {
         IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
         int kills = prog != null ? prog.getKills(this.selectedMob.mobId) : 0;
         int loreMin = 10;
         if (this.selectedMob.minLoreKill > 0) {
            loreMin = this.selectedMob.minLoreKill;
         }

         if (kills >= loreMin) {
            int boxW = Math.min(300, this.width - 40);
            int boxH = Math.min(160, this.height - 60);
            int boxX = (this.width - boxW) / 2;
            int boxY = (this.height - boxH) / 2;
            float a = Math.max(0.0F, Math.min(1.0F, this.loreAnim));
            float eased = a * a * (3.0F - 2.0F * a);
            int offY = this.height + 20;
            int animY = (int)((float)offY + (float)(boxY - offY) * eased);
            this.lorePopupX = boxX;
            this.lorePopupY = animY;
            this.lorePopupW = boxW;
            this.lorePopupH = boxH;
            int dimA = (int)(136.0F * eased);
            fill(0, 0, this.width, this.height, dimA << 24);
            RenderSystem.pushMatrix();
            RenderSystem.enableBlend();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, eased);
            this.drawPanel(TEX_LORE_BG, boxX, animY, boxW, boxH);
            String lore = this.distort(I18n.get(loreKeyFromMobId(this.selectedMob.mobId), new Object[0]));
            int tx = boxX + 10;
            int ty = animY + 10;
            int tw = boxW - 20;
            int th = boxH - 40;
            int sbW = 6;
            int sbPad = 2;
            int textW = tw - (sbW + sbPad);
            this.loreTextX = tx;
            this.loreTextY = ty;
            this.loreTextW = textW;
            this.loreTextH = th;
            int textA = (int)(255.0F * eased);
            int loreColor = textA << 24 | 3026478;
            List<String> loreLines = this.font.split(lore, this.loreTextW);
            int lineH = this.font.lineHeight;
            int lineStep = lineH + 1;
            this.loreContentH = Math.max(0, loreLines.size() * lineStep);
            this.clampLoreScroll();
            this.enableScissor(this.loreTextX, this.loreTextY, this.loreTextW, this.loreTextH);
            int drawY = this.loreTextY - this.loreScrollPx;

            for(int i = 0; i < loreLines.size(); ++i) {
               int yLineBot = drawY + lineH;
               if (yLineBot >= this.loreTextY && drawY <= this.loreTextY + this.loreTextH) {
                  this.font.draw((String)loreLines.get(i), this.loreTextX, drawY, loreColor);
               }

               drawY += lineStep;
            }

            this.disableScissor();
            this.loreScrollTrackX = tx + textW + sbPad;
            this.loreScrollTrackY = ty;
            this.loreScrollTrackW = sbW;
            this.loreScrollTrackH = th;
            if (this.loreContentH > this.loreTextH) {
               int trackBgA = (int)(85.0F * eased);
               int thumbA = (int)(170.0F * eased);
               int trackBg = trackBgA << 24 | 0;
               int thumbBg = thumbA << 24 | 0;
               fill(this.loreScrollTrackX, this.loreScrollTrackY, this.loreScrollTrackX + this.loreScrollTrackW, this.loreScrollTrackY + this.loreScrollTrackH, trackBg);
               int maxScroll = this.loreContentH - this.loreTextH;
               int thumbH = (int)((float)this.loreTextH * (float)this.loreTextH / (float)this.loreContentH);
               thumbH = Math.max(10, Math.min(this.loreTextH, thumbH));
               int thumbY = this.loreTextY;
               if (maxScroll > 0) {
                  float frac = (float)this.loreScrollPx / (float)maxScroll;
                  thumbY = this.loreTextY + (int)((float)(this.loreTextH - thumbH) * frac);
               }

               this.loreScrollThumbY = thumbY;
               this.loreScrollThumbH = thumbH;
               fill(this.loreScrollTrackX, thumbY, this.loreScrollTrackX + this.loreScrollTrackW, thumbY + thumbH, thumbBg);
            } else {
               this.loreScrollThumbY = this.loreTextY;
               this.loreScrollThumbH = this.loreTextH;
            }

            this.loreBackW = 80;
            this.loreBackH = 20;
            this.loreBackX = boxX + boxW - this.loreBackW - 10;
            this.loreBackY = animY + boxH - this.loreBackH - 10;
            int btnBgA = (int)(170.0F * eased);
            int btnBg = btnBgA << 24 | 0;
            fill(this.loreBackX, this.loreBackY, this.loreBackX + this.loreBackW, this.loreBackY + this.loreBackH, btnBg);
            String back = this.distort(I18n.get("gui.back", new Object[0]));
            int backW = this.font.width(back);
            int backX = this.loreBackX + (this.loreBackW - backW) / 2;
            int backY = this.loreBackY + (this.loreBackH - this.font.lineHeight) / 2;
            int backColor = textA << 24 | 16777215;
            this.font.draw(back, backX, backY, backColor);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.popMatrix();
         } else {
            this.loreAnimTarget = 0.0F;
            this.lorePopupClosingRefresh = false;
         }
      }

      if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.isBgScreenActive() && this.selectedMob != null) {
         this.ensurePoseFields();
         int panelX = 10;
         int panelY = this.height - 96;
         fill(panelX - 4, panelY - 6, panelX + 170, panelY + 52, -1442840576);
         String yawL = this.distort(I18n.get("bestiary.pose.yaw", new Object[0]));
         String pitchL = this.distort(I18n.get("bestiary.pose.pitch", new Object[0]));
         String zoomL = this.distort(I18n.get("bestiary.pose.zoom", new Object[0]));
         String panXL = this.distort(I18n.get("bestiary.pose.panx", new Object[0]));
         String panYL = this.distort(I18n.get("bestiary.pose.pany", new Object[0]));
         this.font.draw(yawL, panelX, panelY + 2, 16777215);
         this.font.draw(pitchL, panelX, panelY + 16, 16777215);
         this.font.draw(zoomL, panelX, panelY + 30, 16777215);
         this.font.draw(panXL, panelX + 74, panelY + 2, 16777215);
         this.font.draw(panYL, panelX + 74, panelY + 16, 16777215);
         this.tfYaw.func_146194_f();
         this.tfPitch.func_146194_f();
         this.tfZoom.func_146194_f();
         this.tfPanX.func_146194_f();
         this.tfPanY.func_146194_f();
      }

      super.render(mouseX, mouseY, partialTicks);
      this.drawRunTooltipIfHovered(mouseX, mouseY);
      this.drawDropItemTooltipIfHovered(mouseX, mouseY);
   }

   private void drawDropItemTooltipIfHovered(int mouseX, int mouseY) {
      if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL) {
         if (this.selectedMob != null) {
            if (this.hoveredDropStack != null && !this.hoveredDropStack.isEmpty()) {
               if (this.minecraft.player != null) {
                  List<String> tip = this.hoveredDropStack.getMaxStackSize(this.minecraft.player, this.minecraft.options.field_82882_x ? TooltipFlags.ADVANCED : TooltipFlags.NORMAL);
                  if (!tip.isEmpty()) {
                     tip.set(0, this.hoveredDropStack.func_77953_t().field_77937_e + (String)tip.get(0));

                     for(int i = 1; i < tip.size(); ++i) {
                        tip.set(i, TextFormatting.GRAY + (String)tip.get(i));
                     }
                  }

                  RenderSystem.disableLighting();
                  RenderSystem.disableDepthTest();
                  this.renderTooltip(tip, mouseX, mouseY);
                  RenderSystem.enableDepthTest();
                  RenderSystem.enableLighting();
               }
            }
         }
      }
   }

   private void drawRunTooltipIfHovered(int mouseX, int mouseY) {
      Button runBtn = null;

      for(Button b : this.buttons) {
         if (b != null && b.visible && b.field_146127_k == 1003) {
            runBtn = b;
            break;
         }
      }

      if (runBtn != null) {
         if (mouseX >= runBtn.x && mouseX < runBtn.x + runBtn.width && mouseY >= runBtn.y && mouseY < runBtn.y + runBtn.height) {
            List<String> tip = Collections.singletonList(this.distort(I18n.get("bestiary.tooltip.run_inaccurate", new Object[0])));
            RenderSystem.disableLighting();
            RenderSystem.disableDepthTest();
            this.renderTooltip(tip, mouseX, mouseY);
            RenderSystem.enableDepthTest();
            RenderSystem.enableLighting();
         }

      }
   }

   private static int clampInt(int v, int lo, int hi) {
      if (v < lo) {
         return lo;
      } else {
         return v > hi ? hi : v;
      }
   }

   private void clampDropsScroll() {
      int maxScroll = Math.max(0, this.dropsContentH - this.dropsViewH);
      this.dropsScrollPx = clampInt(this.dropsScrollPx, 0, maxScroll);
   }

   private void clampLoreScroll() {
      int maxScroll = Math.max(0, this.loreContentH - this.loreTextH);
      this.loreScrollPx = clampInt(this.loreScrollPx, 0, maxScroll);
   }

   private void enableScissor(int x, int y, int w, int h) {
      MainWindow sr = this.minecraft.getWindow();
      int scale = sr.getGuiScale();
      int sx = x * scale;
      int sy = this.minecraft.getWindow().getScreenHeight() - (y + h) * scale;
      int sw = w * scale;
      int sh = h * scale;
      GL11.glEnable(3089);
      GL11.glScissor(sx, sy, sw, sh);
   }

   private void disableScissor() {
      GL11.glDisable(3089);
   }

   private int getTierPageXOff() {
      float a = smoothstep(this.tierListAnim);
      int off;
      if (this.tierListEnterFromRight) {
         int rightOffX = this.width + 60;
         off = (int)((float)rightOffX * (1.0F - a));
      } else {
         int leftOffX = -230;
         off = (int)((float)leftOffX * (1.0F - a));
      }

      return off;
   }

   protected void charTyped(char typedChar, int keyCode) throws IOException {
      if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.isBgScreenActive() && this.selectedMob != null) {
         this.ensurePoseFields();
         boolean used = this.tfYaw.func_146201_a(typedChar, keyCode) || this.tfPitch.func_146201_a(typedChar, keyCode) || this.tfZoom.func_146201_a(typedChar, keyCode) || this.tfPanX.func_146201_a(typedChar, keyCode) || this.tfPanY.func_146201_a(typedChar, keyCode);
         if (used) {
            this.applyPoseFromFields();
            return;
         }

         if (keyCode == 28 || keyCode == 156) {
            this.applyPoseFromFields();
            this.syncPoseFieldsFromState();
            return;
         }
      }

      super.charTyped(typedChar, keyCode);
   }

   private void drawTierPanelBackground(int extraBottom) {
      int panelX = 18;
      int panelY = this.LIST_VIEW_TOP() - 14;
      int panelW = 164;
      int btnOffset = 4;
      int panelBottom = this.LIST_BOTTOM() + btnOffset + 10 + extraBottom;
      int panelH = panelBottom - panelY;
      fill(panelX - 1, panelY - 1, panelX + panelW + 1, panelY + panelH + 1, -1442840576);
      fill(panelX, panelY, panelX + panelW, panelY + panelH, -2013265920);
   }

   private boolean isMouseOverPoseFields(int mouseX, int mouseY) {
      if (!this.poseControlsInit) {
         return false;
      } else {
         return this.tfYaw != null && this.tfYaw.func_146176_q() && this.tfYaw.func_146206_l() || this.isOver(this.tfYaw, mouseX, mouseY) || this.tfPitch != null && this.tfPitch.func_146176_q() && this.tfPitch.func_146206_l() || this.isOver(this.tfPitch, mouseX, mouseY) || this.tfZoom != null && this.tfZoom.func_146176_q() && this.tfZoom.func_146206_l() || this.isOver(this.tfZoom, mouseX, mouseY) || this.tfPanX != null && this.tfPanX.func_146176_q() && this.tfPanX.func_146206_l() || this.isOver(this.tfPanX, mouseX, mouseY) || this.tfPanY != null && this.tfPanY.func_146176_q() && this.tfPanY.func_146206_l() || this.isOver(this.tfPanY, mouseX, mouseY);
      }
   }

   private boolean isOver(GuiTextField tf, int mx, int my) {
      if (tf == null) {
         return false;
      } else {
         return mx >= tf.field_146209_f && mx < tf.field_146209_f + tf.field_146218_h && my >= tf.field_146210_g && my < tf.field_146210_g + tf.field_146219_i;
      }
   }

   public void func_146281_b() {
      super.func_146281_b();
      Keyboard.enableRepeatEvents(false);
   }

   private void drawTierPreview(ParasiteTier tier, int x, int y) {
      IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
      if (prog != null) {
         int shown = 0;

         for(BestiaryEntry e : SRPBestiaryRegistry.all()) {
            if (e.tier == tier && isKnown(prog, e)) {
               String name = this.distort(I18n.get(e.nameKey, new Object[0]));
               this.font.draw(name, x + 30, y + 4, 14540253);
               float scale = SRPBestiaryRegistry.getRenderScale(e.mobId);
               this.renderEntityPreview(e.mobId, x + 14, y + 14, 28, 28, this.spinDeg, 3, 0.92F);
               y += 32;
               ++shown;
               if (shown >= 5) {
                  break;
               }
            }
         }

         if (shown == 0) {
            this.font.draw(this.distort(I18n.get("bestiary.parasites.unlock_tier_hint", new Object[0])), x, y, 7829367);
         }

      }
   }

   private void syncPoseFieldsFromState() {
      if (this.poseControlsInit) {
         if (!this.suppressPoseFieldUpdates) {
            if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.isBgScreenActive() && this.selectedMob != null) {
               this.suppressPoseFieldUpdates = true;

               try {
                  this.tfYaw.setValue(String.format(Locale.US, "%.1f", this.manualYawDeg));
                  this.tfPitch.setValue(String.format(Locale.US, "%.1f", this.manualPitchDeg));
                  this.tfZoom.setValue(String.format(Locale.US, "%.2f", this.modelZoom));
                  this.tfPanX.setValue(Integer.toString(this.modelPanX));
                  this.tfPanY.setValue(Integer.toString(this.modelPanY));
               } finally {
                  this.suppressPoseFieldUpdates = false;
               }

            }
         }
      }
   }

   private void resetModelView() {
      this.modelDragActive = false;
      this.autoRotateModel = true;
      this.manualYawDeg = 0.0F;
      this.manualPitchDeg = 0.0F;
      this.dragStartMouseX = 0;
      this.dragStartMouseY = 0;
      this.dragStartYawDeg = 0.0F;
      this.dragStartPitchDeg = 0.0F;
      this.modelZoom = 1.0F;
      this.modelRun = false;
   }

   private void drawMobListWithRenders(List<BestiaryEntry> mobs, int xRight) {
      IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
      if (prog != null) {
         int panelPadX = 8;
         int panelPadY = 4;
         int iconBoxW = 28;
         int iconBoxH = 28;
         int textGap = 8;
         int panelX = xRight - 8;
         int panelW = this.width - 8 - panelX;
         int rowY = this.LIST_VIEW_TOP() - this.scrollMobs;

         for(BestiaryEntry e : mobs) {
            int rowBot = rowY + 28;
            if (rowBot > this.LIST_VIEW_TOP() && rowY < this.LIST_BOTTOM()) {
               int centerY = rowY + 14;
               int pY = rowY - 4;
               int pH = 36;
               fill(panelX - 1, pY - 1, panelX + panelW + 1, pY + pH + 1, -1442840576);
               fill(panelX, pY, panelX + panelW, pY + pH, -2013265920);
               int iconCenterX = xRight + 14;
               float rs = SRPBestiaryRegistry.getRenderScale(e.mobId);
               float thumbShrink = 0.8F / Math.max(1.0F, rs);
               int thumbMargin = 10;
               this.renderEntityPreview(e.mobId, iconCenterX, centerY, 28, 28, this.spinDeg, thumbMargin, thumbShrink);
               int kills = prog.getKills(e.mobId);
               String name = this.distort(I18n.get(e.nameKey, new Object[0]));
               String killsLabel = this.distort(I18n.get("bestiary.kills_label", new Object[0]));
               String raw = name + "  (§7" + killsLabel + ": " + kills + "§r)";
               int textX = xRight + 28 + 8;
               int avail = panelX + panelW - textX - 6;
               String shown = this.font.func_78269_a(raw, Math.max(32, avail));
               int textY = centerY - this.font.lineHeight / 2;
               this.font.draw(shown, textX, textY, 14540253);
            }

            rowY += 36;
         }

         if (mobs.isEmpty()) {
            this.font.draw(this.distort(I18n.get("bestiary.no_mobs_unlocked_in_tier", new Object[0])), xRight, this.LIST_VIEW_TOP(), 7829367);
         }

      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      if ((this.page == ParasitesPage.BestiaryPage.PARASITES || this.page == ParasitesPage.BestiaryPage.MOB_LIST) && mouseButton == 0) {
         boolean tiers = this.page == ParasitesPage.BestiaryPage.PARASITES;
         int count = tiers ? this.visibleTiers.size() : this.visibleMobs.size();
         int contentH = count * 36;
         int viewH = this.LIST_BOTTOM() - this.LIST_VIEW_TOP();
         if (contentH > viewH) {
            this.drawListScrollbar(tiers);
            boolean overThumb = mouseX >= this.listScrollTrackX && mouseX < this.listScrollTrackX + this.listScrollTrackW && mouseY >= this.listScrollThumbY && mouseY < this.listScrollThumbY + this.listScrollThumbH;
            if (overThumb) {
               this.listScrollDrag = true;
               this.listScrollIsTiers = tiers;
               this.listScrollDragStartMouseY = mouseY;
               this.listScrollDragStartScrollPx = tiers ? this.scrollTiers : this.scrollMobs;
               return;
            }
         }
      }

      if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.selectedMob != null && this.lorePopupOpen && !this.isBgScreenActive() && this.loreAnim > 0.0F && mouseButton == 0 && mouseX >= this.loreBackX && mouseX < this.loreBackX + this.loreBackW && mouseY >= this.loreBackY && mouseY < this.loreBackY + this.loreBackH) {
         this.loreAnimTarget = 0.0F;
         this.lorePopupClosingRefresh = false;
      } else if (this.lorePopupOpen) {
         if (mouseButton == 0 && this.loreContentH > this.loreTextH) {
            boolean overThumb = mouseX >= this.loreScrollTrackX && mouseX < this.loreScrollTrackX + this.loreScrollTrackW && mouseY >= this.loreScrollThumbY && mouseY < this.loreScrollThumbY + this.loreScrollThumbH;
            if (overThumb) {
               this.loreScrollDrag = true;
               this.loreScrollDragStartMouseY = mouseY;
               this.loreScrollDragStartScrollPx = this.loreScrollPx;
               return;
            }
         }

      } else {
         if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.isBgScreenActive() && this.selectedMob != null) {
            this.ensurePoseFields();
            this.tfYaw.func_146192_a(mouseX, mouseY, mouseButton);
            this.tfPitch.func_146192_a(mouseX, mouseY, mouseButton);
            this.tfZoom.func_146192_a(mouseX, mouseY, mouseButton);
            this.tfPanX.func_146192_a(mouseX, mouseY, mouseButton);
            this.tfPanY.func_146192_a(mouseX, mouseY, mouseButton);
         }

         if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.selectedMob != null && mouseButton == 0) {
            boolean overModel = mouseX >= this.modelRectX && mouseX < this.modelRectX + this.modelRectW && mouseY >= this.modelRectY && mouseY < this.modelRectY + this.modelRectH;
            if ((this.isBgScreenActive() || overModel) && !this.isMouseOverAnyButton(mouseX, mouseY) && !this.isMouseOverPoseFields(mouseX, mouseY)) {
               this.autoRotateModel = false;
               this.modelDragActive = true;
               this.dragStartMouseX = mouseX;
               this.dragStartMouseY = mouseY;
               this.dragStartYawDeg = this.manualYawDeg;
               this.dragStartPitchDeg = this.manualPitchDeg;
               this.init();
            }
         }

         if (!this.lorePopupOpen && this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.selectedMob != null && mouseButton == 0 && this.dropsContentH > this.dropsViewH) {
            boolean overThumb = mouseX >= this.dropsScrollTrackX && mouseX < this.dropsScrollTrackX + this.dropsScrollTrackW && mouseY >= this.dropsScrollThumbY && mouseY < this.dropsScrollThumbY + this.dropsScrollThumbH;
            if (overThumb) {
               this.dropsScrollDrag = true;
               this.dropsScrollDragStartMouseY = mouseY;
               this.dropsScrollDragStartScrollPx = this.dropsScrollPx;
               return;
            }
         }

         if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.selectedMob != null && mouseButton == 1 && this.isBgScreenActive()) {
            this.modelPanActive = true;
            this.panStartMouseX = mouseX;
            this.panStartMouseY = mouseY;
            this.panStartX = this.modelPanX;
            this.panStartY = this.modelPanY;
         }

      }
   }

   protected void func_146286_b(int mouseX, int mouseY, int state) {
      super.func_146286_b(mouseX, mouseY, state);
      this.loreScrollDrag = false;
      this.dropsScrollDrag = false;
      if (state == 0) {
         this.modelDragActive = false;
      }

      if (state == 1) {
         this.modelPanActive = false;
      }

   }

   private static ItemStack stackFromId(String id) {
      if (id != null && !id.isEmpty()) {
         id = id.trim();
         Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
         return it == null ? ItemStack.EMPTY : new ItemStack(it);
      } else {
         return ItemStack.EMPTY;
      }
   }

   private boolean isBgScreenActive() {
      return this.modelBgScreen != 0;
   }

   private int getBgScreenColor() {
      return this.modelBgScreen == 2 ? -16776961 : -16711936;
   }

   private String getBgScreenLabelKey() {
      switch (this.modelBgScreen) {
         case 1:
            return "bestiary.controls.greenscreen.green";
         case 2:
            return "bestiary.controls.greenscreen.blue";
         default:
            return "bestiary.controls.greenscreen.off";
      }
   }

   private void renderItemIconSway(ItemStack stack, int x, int y, float t, int index) {
      if (stack != null && !stack.isEmpty()) {
         float phase = t * 0.9F + (float)index * 0.35F;
         float ang = (float)Math.sin((double)phase) * 6.0F;
         RenderSystem.pushMatrix();
         RenderSystem.translatef((float)(x + 8), (float)(y + 8), 0.0F);
         RenderSystem.rotatef(ang, 0.0F, 0.0F, 1.0F);
         RenderSystem.translatef((float)(-(x + 8)), (float)(-(y + 8)), 0.0F);
         RenderHelper.func_74520_c();
         this.minecraft.func_175599_af().func_180450_b(stack, x, y);
         RenderHelper.func_74518_a();
         RenderSystem.popMatrix();
      }
   }

   private void loadDropCacheIfNeeded() {
      File f = this.getMobsCfgFile();
      if (f != null && f.exists() && f.isFile()) {
         long lm = f.lastModified();
         if (!this.dropsLoaded || lm != this.dropsLastModified) {
            this.dropsLoaded = true;
            this.dropsLastModified = lm;
            this.dropsByCategory.clear();
            this.knownCategories.clear();
            String currentCategory = null;
            boolean readingLoot = false;
            List<DropEntry> currentLoot = null;

            try {
               BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8));
               Throwable var8 = null;

               try {
                  String line;
                  try {
                     while((line = br.readLine()) != null) {
                        String t = line.trim();
                        if (!t.isEmpty() && !t.startsWith("#")) {
                           if (!readingLoot && t.startsWith("\"") && t.endsWith("{")) {
                              int q2 = t.indexOf(34, 1);
                              if (q2 > 1) {
                                 currentCategory = t.substring(1, q2);
                                 this.knownCategories.add(currentCategory);
                              }
                           } else if (!readingLoot && t.startsWith("}")) {
                              currentCategory = null;
                           } else if (!readingLoot && currentCategory != null && t.startsWith("S:\"") && t.contains("Loot Table\" <")) {
                              readingLoot = true;
                              currentLoot = new ArrayList();
                           } else if (readingLoot) {
                              if (t.startsWith(">")) {
                                 readingLoot = false;
                                 if (currentCategory != null && currentLoot != null) {
                                    this.dropsByCategory.put(currentCategory, currentLoot);
                                 }

                                 currentLoot = null;
                              } else if (!t.startsWith("#")) {
                                 String[] parts = t.split(";");
                                 if (parts.length >= 4) {
                                    String itemId = parts[0].trim();
                                    int chance = parseIntSafe(parts[1], 0);
                                    int amount = parseIntSafe(parts[2], 1);
                                    boolean looting = "true".equalsIgnoreCase(parts[3].trim());
                                    if (!itemId.isEmpty()) {
                                       currentLoot.add(new DropEntry(itemId, chance, amount, looting));
                                    }
                                 }
                              }
                           }
                        }
                     }
                  } catch (Throwable var24) {
                     var8 = var24;
                     throw var24;
                  }
               } finally {
                  if (br != null) {
                     if (var8 != null) {
                        try {
                           br.close();
                        } catch (Throwable var23) {
                           var8.addSuppressed(var23);
                        }
                     } else {
                        br.close();
                     }
                  }

               }
            } catch (Throwable ex) {
               System.out.println("[SRP][BESTIARY][DROPS] Failed reading cfg: " + ex);
               this.dropsByCategory.clear();
               this.knownCategories.clear();
            }

         }
      } else {
         this.dropsLoaded = true;
         this.dropsByCategory.clear();
         this.knownCategories.clear();
         this.dropsLastModified = -1L;
      }
   }

   private List<String> buildCategoryCandidates(String mobId) {
      List<String> out = new ArrayList();
      if (mobId != null && !mobId.isEmpty()) {
         ResourceLocation rl = mobId.indexOf(58) >= 0 ? new ResourceLocation(mobId) : new ResourceLocation("srparasites", mobId);
         String domain = rl.getNamespace();
         String path = rl.getPath();
         out.add(domain + ":" + path);
         String[] prefixes = new String[]{"pri_", "ada_", "sim_", "fer_"};

         for(String p : prefixes) {
            if (path.startsWith(p) && path.length() > p.length()) {
               out.add(domain + ":" + path.substring(p.length()));
            }
         }

         int us = path.indexOf(95);
         if (us > 0 && us + 1 < path.length()) {
            out.add(domain + ":" + path.substring(us + 1));
         }

         if (path.startsWith("carrier_") && path.length() > "carrier_".length()) {
            out.add(domain + ":" + path.substring("carrier_".length()));
         }

         LinkedHashSet<String> uniq = new LinkedHashSet(out);
         return new ArrayList(uniq);
      } else {
         return out;
      }
   }

   private String resolveCfgCategoryForMob(String mobId) {
      if (mobId == null) {
         return null;
      } else {
         String override = (String)CFG_CATEGORY_TO_FAMILY.get(mobId);
         if (override != null && !override.isEmpty()) {
            return override;
         } else if (this.knownCategories.contains(mobId)) {
            return mobId;
         } else {
            for(String c : this.buildCategoryCandidates(mobId)) {
               if (this.knownCategories.contains(c)) {
                  return c;
               }
            }

            return null;
         }
      }
   }

   private List<DropEntry> getDropsForMob(String mobId) {
      this.loadDropCacheIfNeeded();
      String cat = this.resolveCfgCategoryForMob(mobId);
      if (cat == null) {
         return Collections.emptyList();
      } else {
         List<DropEntry> drops = (List)this.dropsByCategory.get(cat);
         return drops != null ? drops : Collections.emptyList();
      }
   }

   protected void func_146273_a(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      super.func_146273_a(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
      if (this.listScrollDrag && clickedMouseButton == 0) {
         int count = this.listScrollIsTiers ? this.visibleTiers.size() : this.visibleMobs.size();
         int contentH = count * 36;
         int viewH = this.LIST_BOTTOM() - this.LIST_VIEW_TOP();
         int maxScroll = Math.max(1, contentH - viewH);
         int trackTravel = Math.max(1, viewH - this.listScrollThumbH);
         int dy = mouseY - this.listScrollDragStartMouseY;
         int newScroll = this.listScrollDragStartScrollPx + (int)((float)dy * ((float)maxScroll / (float)trackTravel));
         if (this.listScrollIsTiers) {
            this.scrollTiers = newScroll;
            this.applyTierScrollLayout();
         } else {
            this.scrollMobs = newScroll;
            this.applyMobScrollLayout();
         }

      } else {
         if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.modelDragActive && clickedMouseButton == 0) {
            int dx = mouseX - this.dragStartMouseX;
            int dy = mouseY - this.dragStartMouseY;
            float yawSens = 0.6F;
            float pitchSens = 0.6F;
            this.manualYawDeg = this.dragStartYawDeg - (float)dx * yawSens;
            this.manualPitchDeg = this.dragStartPitchDeg + (float)dy * pitchSens;
            this.manualPitchDeg = Math.max(-60.0F, Math.min(60.0F, this.manualPitchDeg));
            this.syncPoseFieldsFromState();
         }

         if (!this.lorePopupOpen && this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.selectedMob != null && this.dropsScrollDrag && this.dropsContentH > this.dropsViewH) {
            int maxScroll = this.dropsContentH - this.dropsViewH;
            int trackTravel = Math.max(1, this.dropsViewH - this.dropsScrollThumbH);
            int dy = mouseY - this.dropsScrollDragStartMouseY;
            float pixelsPerScroll = (float)maxScroll / (float)trackTravel;
            this.dropsScrollPx = this.dropsScrollDragStartScrollPx + (int)((float)dy * pixelsPerScroll);
            this.clampDropsScroll();
         } else if (this.lorePopupOpen && this.loreScrollDrag && this.loreContentH > this.loreTextH) {
            int maxScroll = this.loreContentH - this.loreTextH;
            int trackTravel = Math.max(1, this.loreTextH - this.loreScrollThumbH);
            int dy = mouseY - this.loreScrollDragStartMouseY;
            float pixelsPerScroll = (float)maxScroll / (float)trackTravel;
            this.loreScrollPx = this.loreScrollDragStartScrollPx + (int)((float)dy * pixelsPerScroll);
            this.clampLoreScroll();
         } else {
            if (this.page == ParasitesPage.BestiaryPage.MOB_DETAIL && this.modelPanActive && clickedMouseButton == 1 && this.isBgScreenActive()) {
               int dx = mouseX - this.panStartMouseX;
               int dy = mouseY - this.panStartMouseY;
               this.modelPanX = this.panStartX + dx;
               this.modelPanY = this.panStartY + dy;
               this.syncPoseFieldsFromState();
            }

         }
      }
   }

   private void ensurePoseFields() {
      if (!this.poseControlsInit || this.lastW != this.width || this.lastH != this.height) {
         String yawTxt = this.tfYaw != null ? this.tfYaw.getValue() : String.format(Locale.US, "%.1f", this.manualYawDeg);
         String pitchTxt = this.tfPitch != null ? this.tfPitch.getValue() : String.format(Locale.US, "%.1f", this.manualPitchDeg);
         String zoomTxt = this.tfZoom != null ? this.tfZoom.getValue() : String.format(Locale.US, "%.2f", this.modelZoom);
         String panXTxt = this.tfPanX != null ? this.tfPanX.getValue() : Integer.toString(this.modelPanX);
         String panYTxt = this.tfPanY != null ? this.tfPanY.getValue() : Integer.toString(this.modelPanY);
         this.lastW = this.width;
         this.lastH = this.height;
         int panelX = 10;
         int panelY = this.height - 96;
         int w = 40;
         int h = 12;
         int gapY = 14;
         int col1X = panelX + 34;
         int col2X = panelX + 108;
         this.tfYaw = new GuiTextField(3001, this.font, col1X, panelY + 0, w, h);
         this.tfPitch = new GuiTextField(3002, this.font, col1X, panelY + gapY, w, h);
         this.tfZoom = new GuiTextField(3003, this.font, col1X, panelY + gapY * 2, w, h);
         this.tfPanX = new GuiTextField(3004, this.font, col2X, panelY + 0, w, h);
         this.tfPanY = new GuiTextField(3005, this.font, col2X, panelY + gapY, w, h);
         this.tfYaw.setValue(yawTxt);
         this.tfPitch.setValue(pitchTxt);
         this.tfZoom.setValue(zoomTxt);
         this.tfPanX.setValue(panXTxt);
         this.tfPanY.setValue(panYTxt);
         this.tfYaw.func_146185_a(true);
         this.tfPitch.func_146185_a(true);
         this.tfZoom.func_146185_a(true);
         this.tfPanX.func_146185_a(true);
         this.tfPanY.func_146185_a(true);
         this.tfYaw.func_146203_f(10);
         this.tfPitch.func_146203_f(10);
         this.tfZoom.func_146203_f(10);
         this.tfPanX.func_146203_f(6);
         this.tfPanY.func_146203_f(6);
         this.poseControlsInit = true;
      }
   }

   private void resetPoseFields() {
      this.manualYawDeg = 0.0F;
      this.manualPitchDeg = 0.0F;
      this.modelZoom = 1.0F;
      this.modelPanX = 0;
      this.modelPanY = 0;
      this.autoRotateModel = false;
      if (this.poseControlsInit) {
         this.tfYaw.setValue("0");
         this.tfPitch.setValue("0");
         this.tfZoom.setValue("1.00");
         this.tfPanX.setValue("0");
         this.tfPanY.setValue("0");
      }

   }

   private static float parseFloatSafe(String s, float def) {
      try {
         return Float.parseFloat(s.trim());
      } catch (Throwable var3) {
         return def;
      }
   }

   private static int parseIntSafe(String s, int def) {
      try {
         return Integer.parseInt(s.trim());
      } catch (Throwable var3) {
         return def;
      }
   }

   private void applyPoseFromFields() {
      if (this.poseControlsInit) {
         float yaw = parseFloatSafe(this.tfYaw.getValue(), this.manualYawDeg);
         float pitch = parseFloatSafe(this.tfPitch.getValue(), this.manualPitchDeg);
         float zoom = parseFloatSafe(this.tfZoom.getValue(), this.modelZoom);
         int panX = parseIntSafe(this.tfPanX.getValue(), this.modelPanX);
         int panY = parseIntSafe(this.tfPanY.getValue(), this.modelPanY);
         pitch = Math.max(-90.0F, Math.min(90.0F, pitch));
         zoom = Math.max(0.35F, Math.min(2.75F, zoom));
         this.manualYawDeg = yaw;
         this.manualPitchDeg = pitch;
         this.modelZoom = zoom;
         this.modelPanX = panX;
         this.modelPanY = panY;
         this.autoRotateModel = false;
         this.modelDragActive = false;
      }
   }

   private void drawListScrollbar(boolean tiers) {
      int count = tiers ? this.visibleTiers.size() : this.visibleMobs.size();
      int contentH = count * 36;
      int viewTop = this.LIST_VIEW_TOP();
      int viewH = this.LIST_BOTTOM() - viewTop;
      if (contentH > viewH) {
         int scroll = tiers ? this.scrollTiers : this.scrollMobs;
         int maxScroll = Math.max(1, contentH - viewH);
         this.listScrollTrackW = 5;
         this.listScrollTrackX = 178;
         this.listScrollTrackY = viewTop;
         this.listScrollTrackH = viewH;
         this.listScrollThumbH = Math.max(12, (int)((float)viewH / (float)contentH * (float)viewH));
         int travel = Math.max(1, viewH - this.listScrollThumbH);
         this.listScrollThumbY = this.listScrollTrackY + (int)((float)scroll / (float)maxScroll * (float)travel);
         fill(this.listScrollTrackX, this.listScrollTrackY, this.listScrollTrackX + this.listScrollTrackW, this.listScrollTrackY + this.listScrollTrackH, 1711276032);
         fill(this.listScrollTrackX, this.listScrollThumbY, this.listScrollTrackX + this.listScrollTrackW, this.listScrollThumbY + this.listScrollThumbH, -1437248171);
      }
   }

   private void drawMobDetail(BestiaryEntry e, int x, int y, int mouseX, int mouseY, float partialTicks) {
      this.hoveredDropStack = ItemStack.EMPTY;
      IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
      if (prog == null) {
         this.font.draw(this.distort(I18n.get("bestiary.capability_missing_client", new Object[0])), x, y, 16733525);
      } else {
         int kills = prog.getKills(e.mobId);
         String name = this.distort(I18n.get(e.nameKey, new Object[0]));
         float t = ((float)this.player.tickCount + partialTicks) / 10.0F;
         int pad = 6;
         int sectionGap = 6;
         int lineH = this.font.lineHeight;
         int pageRight = this.width - 8;
         int pageW = Math.max(140, pageRight - x);
         int loreMinH = lineH * 3 + 8;
         int descW = (int)((float)pageW * 0.55F);
         int modelW = pageW - descW - 6;
         int bgX = x - 6;
         int bgY = y - 6;
         int bgW = pageW + 12;
         int bgH = 200;
         this.drawPanel(TEX_BG, bgX, bgY, bgW, bgH);
         String label = this.distort(I18n.get("lore.srparasites.compendium", new Object[0]));
         int labelAvailW = Math.max(80, this.width - x - 8);
         int curY = this.drawTextPanelLeftWiggle(TEX_LABEL_BG, label, x, y, labelAvailW, 3026478, mouseX, mouseY, t) + 2;
         String killsLabel = this.distort(I18n.get("bestiary.kills_label", new Object[0]));
         String nameText = String.format("%s  (%s: %d)", name, killsLabel, kills);
         int nameAvailW = Math.max(80, this.width - x - 8);
         curY = this.drawTextPanelLeftWiggle(TEX_NAME_BG, nameText, x, curY, nameAvailW, 3026478, mouseX, mouseY, t) + 6;
         int descLeft = x;
         int modelLeft = x + descW + 6;
         String descKey = "bestiary." + e.mobId.replace(':', '.') + ".desc";
         String desc = I18n.exists(descKey) ? this.distort(I18n.get(descKey, new Object[0])) : "";
         List<String> lines = this.font.split(desc, descW);
         int textY = curY;
         if (lines.isEmpty()) {
            textY = curY + lineH;
         } else {
            for(String line : lines) {
               this.font.draw(line, descLeft, textY, 13421772);
               textY += lineH + 2;
            }
         }

         int statsTop = textY + 6;
         int statMin = 3;
         if (this.selectedMob != null && this.selectedMob.minStatKill > 0) {
            statMin = this.selectedMob.minStatKill;
         }

         boolean hasStats = kills >= statMin;
         double hp = (double)0.0F;
         double dmg = (double)0.0F;
         String statsLine;
         if (hasStats) {
            hp = e.baseHp > 0 ? (double)e.baseHp : this.readEntityStat(e.mobId, Attributes.MAX_HEALTH);
            dmg = e.baseDamage > 0.0F ? (double)e.baseDamage : this.readEntityStat(e.mobId, Attributes.ATTACK_DAMAGE);
            statsLine = this.distort(I18n.get("bestiary.stats", new Object[]{String.valueOf((int)Math.round(hp)), String.valueOf((float)dmg)}));
         } else {
            statsLine = this.distort(I18n.get("bestiary.more_info_at_n", new Object[]{statMin}));
         }

         int statsPadX = 12;
         int statsPadY = 6;
         int statsTextW = this.font.width(statsLine);
         int statsW = Math.min(descW, statsTextW + 24);
         int statsPanelH = this.font.lineHeight + 6;
         boolean hoverStats = mouseX >= descLeft && mouseX <= descLeft + statsW && mouseY >= statsTop && mouseY <= statsTop + statsPanelH;
         float statsWiggleX = 0.0F;
         float statsWiggleY = 0.0F;
         if (hoverStats) {
            statsWiggleX = (float)Math.sin((double)(t * 2.0F)) * 0.4F;
            statsWiggleY = (float)Math.sin((double)(t * 3.0F)) * 0.6F;
         }

         RenderSystem.pushMatrix();
         RenderSystem.translatef(statsWiggleX, statsWiggleY, 0.0F);
         this.drawPanel(TEX_STATS_BG, descLeft, statsTop, statsW, statsPanelH);
         int statsTextX = descLeft + (statsW - statsTextW) / 2;
         int statsTextY = statsTop + (statsPanelH - this.font.lineHeight) / 2;
         this.font.draw(statsLine, statsTextX, statsTextY, 3026478);
         RenderSystem.popMatrix();
         int leftBottom = statsTop + statsPanelH;
         if (!this.isBgScreenActive()) {
            int dropTop = leftBottom + 6;
            int dropPadX = 6;
            int dropPadY = 6;
            String dropTitle = this.distort(I18n.exists("bestiary.drops") ? I18n.get("bestiary.drops", new Object[0]) : I18n.get("bestiary.drops_fallback", new Object[0]));
            int dropLineH = this.font.lineHeight;
            int lineStep = Math.max(dropLineH + 4, 18);
            int bottomLimitY = this.height - 18 - 22;
            int maxDropsBottom = bottomLimitY - 6;
            int headerH = dropPadY + lineStep;
            int availableForText = maxDropsBottom - dropTop - (headerH + dropPadY);
            int visibleLines = Math.max(2, availableForText / lineStep);
            int textAreaH = visibleLines * lineStep;
            int dropBoxH = dropPadY + lineStep + textAreaH + dropPadY;
            int iconSize = 16;
            int iconGap = 4;
            int textLeftInset = 20;
            boolean hoverDrops = mouseX >= descLeft && mouseX <= descLeft + descW && mouseY >= dropTop && mouseY <= dropTop + dropBoxH;
            float dropWiggleX = 0.0F;
            float dropWiggleY = 0.0F;
            if (hoverDrops) {
               dropWiggleX = (float)Math.sin((double)(t * 2.0F)) * 0.4F;
               dropWiggleY = (float)Math.sin((double)(t * 3.0F)) * 0.6F;
            }

            int wX = (int)dropWiggleX;
            int wY = (int)dropWiggleY;
            RenderSystem.pushMatrix();
            RenderSystem.translatef(dropWiggleX, dropWiggleY, 0.0F);
            this.drawPanel(TEX_DROP_BG, descLeft, dropTop, descW, dropBoxH);
            int titleX = descLeft + dropPadX;
            int titleY = dropTop + dropPadY;
            this.font.draw(this.distort(dropTitle + ":"), titleX, titleY, 3026478);
            int textX = descLeft + dropPadX;
            int dropTextY = titleY + lineStep;
            int textW = descW - dropPadX * 2;
            this.dropsViewX = textX + wX;
            this.dropsViewY = dropTextY + wY;
            this.dropsViewW = textW;
            this.dropsViewH = textAreaH;
            List<DropEntry> drops = Collections.emptyList();
            if (kills < statMin) {
               String msg = this.distort(I18n.exists("bestiary.loot_unlocks_at_n") ? I18n.get("bestiary.loot_unlocks_at_n", new Object[]{String.valueOf(statMin)}) : I18n.get("bestiary.loot_unlocks_at_n_fallback", new Object[]{String.valueOf(statMin)}));
               this.enableScissor(this.dropsViewX, this.dropsViewY, this.dropsViewW, this.dropsViewH);
               this.font.draw(msg, textX, dropTextY, 5592405);
               this.disableScissor();
               if (this.dropsContentH > this.dropsViewH) {
                  this.dropsScrollTrackW = 5;
                  this.dropsScrollTrackX = this.dropsViewX + this.dropsViewW - this.dropsScrollTrackW;
                  this.dropsScrollTrackY = this.dropsViewY;
                  this.dropsScrollTrackH = this.dropsViewH;
                  this.dropsScrollThumbH = Math.max(12, (int)((float)this.dropsViewH / (float)this.dropsContentH * (float)this.dropsViewH));
                  int maxScroll = Math.max(1, this.dropsContentH - this.dropsViewH);
                  int travel = Math.max(1, this.dropsViewH - this.dropsScrollThumbH);
                  this.dropsScrollThumbY = this.dropsScrollTrackY + (int)((float)this.dropsScrollPx / (float)maxScroll * (float)travel);
                  fill(this.dropsScrollTrackX, this.dropsScrollTrackY, this.dropsScrollTrackX + this.dropsScrollTrackW, this.dropsScrollTrackY + this.dropsScrollTrackH, 1711276032);
                  fill(this.dropsScrollTrackX, this.dropsScrollThumbY, this.dropsScrollTrackX + this.dropsScrollTrackW, this.dropsScrollThumbY + this.dropsScrollThumbH, -1437248171);
               }

               this.dropsContentH = lineStep;
               this.dropsScrollPx = 0;
            } else {
               drops = this.getDropsForMob(e.mobId);
               int contentLines = Math.max(1, drops.size());
               this.dropsContentH = contentLines * lineStep;
               this.clampDropsScroll();
               this.enableScissor(this.dropsViewX, this.dropsViewY, this.dropsViewW, this.dropsViewH);
               int drawY = dropTextY - this.dropsScrollPx;
               if (drops.isEmpty()) {
                  String none = this.distort(I18n.exists("bestiary.drops.none") ? I18n.get("bestiary.drops.none", new Object[0]) : I18n.get("bestiary.drops.none_fallback", new Object[0]));
                  this.font.draw(none, textX, drawY, 5592405);
               } else {
                  for(int i = 0; i < drops.size(); ++i) {
                     DropEntry d0 = (DropEntry)drops.get(i);
                     int yLineBot = drawY + dropLineH;
                     if (yLineBot >= dropTextY && drawY <= dropTextY + this.dropsViewH) {
                        ItemStack st = stackFromId(d0.itemId);
                        if (!st.isEmpty()) {
                           int iconY = drawY + (lineStep - 16) / 2;
                           this.renderItemIconSway(st, textX, iconY, t, i);
                           int realIconX = textX + wX;
                           int realIconY = iconY + wY;
                           if (mouseX >= realIconX && mouseX < realIconX + 16 && mouseY >= realIconY && mouseY < realIconY + 16 && realIconY + 16 >= this.dropsViewY && realIconY <= this.dropsViewY + this.dropsViewH) {
                              this.hoveredDropStack = st.copy();
                              this.hoveredDropMouseX = mouseX;
                              this.hoveredDropMouseY = mouseY;
                           }
                        }

                        String displayName = !st.isEmpty() ? forceBlack(st.func_82833_r()) : d0.itemId;
                        String lootingTag = d0.looting ? " " + I18n.get("bestiary.loot_looting", new Object[0]) : "";
                        String rowPlain = displayName + " x" + d0.amount + " (" + d0.chance + "%)" + lootingTag;
                        int avail = Math.max(40, this.dropsViewW - 20);
                        String rowDraw = this.isJumbled ? GuiDistortionHelper.jamText(rowPlain) : this.font.func_78269_a(rowPlain, avail);
                        int textYRow = drawY + (lineStep - dropLineH) / 2;
                        this.font.draw(rowDraw, textX + 20, textYRow, 3026478);
                     }

                     drawY += lineStep;
                  }
               }

               this.disableScissor();
            }

            if (this.dropsContentH > this.dropsViewH) {
               this.dropsScrollTrackW = 5;
               this.dropsScrollTrackX = this.dropsViewX + this.dropsViewW - this.dropsScrollTrackW;
               this.dropsScrollTrackY = this.dropsViewY;
               this.dropsScrollTrackH = this.dropsViewH;
               this.dropsScrollThumbH = Math.max(12, (int)((float)this.dropsViewH / (float)this.dropsContentH * (float)this.dropsViewH));
               int maxScroll = Math.max(1, this.dropsContentH - this.dropsViewH);
               int travel = Math.max(1, this.dropsViewH - this.dropsScrollThumbH);
               this.dropsScrollThumbY = this.dropsScrollTrackY + (int)((float)this.dropsScrollPx / (float)maxScroll * (float)travel);
               fill(this.dropsScrollTrackX, this.dropsScrollTrackY, this.dropsScrollTrackX + this.dropsScrollTrackW, this.dropsScrollTrackY + this.dropsScrollTrackH, 1711276032);
               fill(this.dropsScrollTrackX, this.dropsScrollThumbY, this.dropsScrollTrackX + this.dropsScrollTrackW, this.dropsScrollThumbY + this.dropsScrollThumbH, -1437248171);
            }

            RenderSystem.popMatrix();
            leftBottom = dropTop + dropBoxH;
         }

         int modelH = Math.max(90, leftBottom - curY);
         this.modelRectX = modelLeft;
         this.modelRectY = curY;
         this.modelRectW = modelW;
         this.modelRectH = modelH;
         int cx = modelLeft + modelW / 2 + (this.isBgScreenActive() ? this.modelPanX : 0);
         int cy = curY + modelH / 2 + (this.isBgScreenActive() ? this.modelPanY : 0);
         int innerMargin = 12;
         int baseW = Math.max(40, modelW - 24);
         int baseH = Math.max(40, modelH - 24);
         float extraShrink = 0.88F;
         int zoomW = Math.max(10, (int)((float)baseW * 0.88F * this.modelZoom));
         int zoomH = Math.max(10, (int)((float)baseH * 0.88F * this.modelZoom));
         if (this.isBgScreenActive()) {
            fill(0, 0, this.width, this.height, this.getBgScreenColor());
         } else {
            this.drawPanel(TEX_MODEL_BG, modelLeft, curY, modelW, modelH);
         }

         float pitch = this.manualPitchDeg;
         float yaw = this.autoRotateModel ? this.spinDeg : this.manualYawDeg;
         if (this.isBgScreenActive() && this.poseControlsInit && !this.tfYaw.func_146206_l()) {
            this.suppressPoseFieldUpdates = true;

            try {
               this.tfYaw.setValue(String.format(Locale.US, "%.1f", yaw));
            } finally {
               this.suppressPoseFieldUpdates = false;
            }
         }

         this.renderEntityPreviewDetail(e.mobId, cx, cy, zoomW, zoomH, yaw, pitch);
         if (!this.isBgScreenActive()) {
            float a2 = this.page == ParasitesPage.BestiaryPage.MOB_DETAIL ? smoothstep(this.mobDetailAnim) : 1.0F;
            int warnH = 18;
            int warnW = this.width;
            int warnX = 0;
            int warnY = this.height - warnH;
            int warnOffDown = this.height + 60;
            int warnAnimY = warnY + (int)((float)warnOffDown * (1.0F - a2));
            RenderSystem.pushMatrix();
            RenderSystem.enableBlend();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, a2);
            this.drawAnimatedStripVertical(TEX_WARNING_SHEET, 80, warnX, warnAnimY, warnW, warnH, 400, 16, 20);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.popMatrix();
         }

      }
   }

   private boolean isMouseOverAnyButton(int mouseX, int mouseY) {
      for(Button b : this.buttons) {
         if (b != null && b.visible && mouseX >= b.x && mouseX < b.x + b.width && mouseY >= b.y && mouseY < b.y + b.height) {
            return true;
         }
      }

      return false;
   }

   private static String forceBlack(String s) {
      if (s != null && !s.isEmpty()) {
         return s.length() >= 2 && s.charAt(0) == 167 ? "§0" + s.substring(2) : "§0" + s;
      } else {
         return "";
      }
   }

   private double readEntityStat(String mobId, Attribute attr) {
      Entity ent = EntityList.create(new ResourceLocation(mobId), this.player.level);
      if (!(ent instanceof LivingEntity)) {
         return (double)-1.0F;
      } else {
         LivingEntity living = (LivingEntity)ent;
         ModifiableAttributeInstance inst = living.getAttribute(attr);
         return inst != null ? inst.getBaseValue() : (double)-1.0F;
      }
   }

   private void resetModelPan() {
      this.modelPanActive = false;
      this.modelPanX = 0;
      this.modelPanY = 0;
      this.panStartMouseX = this.panStartMouseY = 0;
      this.panStartX = this.panStartY = 0;
   }

   private int drawTextPanelLeftWiggle(ResourceLocation tex, String text, int leftX, int topY, int maxWidth, int textColor, int mouseX, int mouseY, float t) {
      int padX = 12;
      int padY = 8;
      int textW = this.font.width(text);
      int panelW = Math.min(Math.max(80, maxWidth), textW + 24);
      int panelH = this.font.lineHeight + 8;
      boolean hovered = mouseX >= leftX && mouseX <= leftX + panelW && mouseY >= topY && mouseY <= topY + panelH;
      float wiggleX = 0.0F;
      float wiggleY = 0.0F;
      if (hovered) {
         wiggleX = (float)Math.sin((double)(t * 2.0F)) * 0.4F;
         wiggleY = (float)Math.sin((double)(t * 3.0F)) * 0.6F;
      }

      RenderSystem.pushMatrix();
      RenderSystem.translatef(wiggleX, wiggleY, 0.0F);
      this.drawPanel(tex, leftX, topY, panelW, panelH);
      this.font.draw(text, leftX + 12, topY + (panelH - this.font.lineHeight) / 2, textColor);
      RenderSystem.popMatrix();
      return topY + panelH;
   }

   private float computeAutoScale(LivingEntity ent, int boxW, int boxH) {
      float padW = (float)Math.max(0, boxW - 4);
      float padH = (float)Math.max(0, boxH - 4);
      float w = Math.max(0.6F, ent.orbHeight);
      float h = Math.max(0.6F, ent.height);
      float scaleW = padW / w;
      float scaleH = padH / h;
      float scale = Math.min(scaleW, scaleH);
      scale = Math.max(8.0F, Math.min(scale, 120.0F));
      return scale;
   }

   private void renderEntityPreview(String mobId, int cx, int cy, int boxW, int boxH, float yawDeg, float pitchDeg) {
      this.renderEntityPreview(mobId, cx, cy, boxW, boxH, yawDeg, pitchDeg, 0, 1.0F);
   }

   private void renderEntityPreview(String mobId, int cx, int cy, int boxW, int boxH, float yawDeg, float pitchDeg, int marginPx, float extraShrink) {
      LivingEntity ent = (LivingEntity)this.entityCache.computeIfAbsent(mobId, (id) -> {
         Entity created = EntityList.create(new ResourceLocation(id), this.player.level);
         return created instanceof LivingEntity ? (LivingEntity)created : null;
      });
      if (ent != null) {
         float oYawOff = ent.yBodyRot;
         float oYawHead = ent.yHeadRot;
         float oYaw = ent.yRot;
         float oPitch = ent.xRot;
         float ppYawOff = ent.yBodyRotO;
         float ppYawHead = ent.yHeadRotO;
         float ppYaw = ent.yRotO;
         float ppPitch = ent.xRotO;
         float oLimb = ent.animationPosition;
         float oLimbAmt = ent.animationSpeed;
         float ppLimbAmt = ent.animationSpeedOld;
         int oTicks = ent.tickCount;
         ent.setPos((double)0.0F, (double)0.0F, (double)0.0F);
         ent.xo = ent.getX();
         ent.yo = ent.getY();
         ent.zo = ent.getZ();
         ent.xOld = ent.getX();
         ent.yOld = ent.getY();
         ent.zOld = ent.getZ();
         ent.tickCount = this.player.tickCount;
         if (this.renderRunThisCall) {
            float age = (float)this.player.tickCount + this.minecraft.func_184121_ak();
            ent.animationPosition = age * 0.9F;
            ent.animationSpeed = 1.2F;
            ent.animationSpeedOld = ent.animationSpeed;
            ent.func_70031_b(true);
         } else {
            ent.animationPosition = 0.0F;
            ent.animationSpeed = 0.0F;
            ent.animationSpeedOld = 0.0F;
            ent.func_70031_b(false);
         }

         ent.xRot = 0.0F;
         ent.xRotO = 0.0F;
         ent.yBodyRot = yawDeg;
         ent.yBodyRotO = yawDeg;
         ent.yHeadRot = yawDeg;
         ent.yHeadRotO = yawDeg;
         ent.yRot = yawDeg;
         ent.yRotO = yawDeg;
         int innerW = Math.max(0, boxW - (marginPx << 1));
         int innerH = Math.max(0, boxH - (marginPx << 1));
         float scale = this.computeAutoScale(ent, innerW, innerH);
         scale *= SRPBestiaryRegistry.getRenderScale(mobId);
         if (extraShrink > 0.0F) {
            scale *= extraShrink;
         }

         RenderSystem.pushMatrix();

         try {
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableTexture();
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.disableLighting();
            RenderHelper.func_74519_b();
            RenderSystem.func_179086_m(256);
            RenderSystem.translatef((float)cx, (float)cy, 150.0F);
            RenderSystem.scalef(-scale, scale, scale);
            RenderSystem.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
            RenderSystem.rotatef(pitchDeg, 1.0F, 0.0F, 0.0F);
            EntityRendererManager rm = this.minecraft.func_175598_ae();
            boolean prevShadow = rm.func_178627_a();
            float prevViewY = rm.field_78735_i;
            rm.func_178631_a(180.0F);
            rm.func_178633_a(false);
            rm.func_188391_a(ent, (double)0.0F, (double)0.0F, (double)0.0F, 0.0F, this.minecraft.func_184121_ak(), true);
            rm.func_178633_a(prevShadow);
            rm.func_178631_a(prevViewY);
            RenderHelper.func_74518_a();
            RenderSystem.itemEntityTranslucentCull();
            RenderSystem.disableDepthTest();
            RenderSystem.disableLighting();
            RenderSystem.disableBlend();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableTexture();
            RenderSystem.activeTexture(33985);
            RenderSystem.disableTexture();
            RenderSystem.activeTexture(33984);
            RenderSystem.enableTexture();
         } finally {
            RenderSystem.popMatrix();
            ent.yBodyRot = oYawOff;
            ent.yBodyRotO = ppYawOff;
            ent.yHeadRot = oYawHead;
            ent.yHeadRotO = ppYawHead;
            ent.yRot = oYaw;
            ent.yRotO = ppYaw;
            ent.xRot = oPitch;
            ent.xRotO = ppPitch;
            ent.animationPosition = oLimb;
            ent.animationSpeed = oLimbAmt;
            ent.animationSpeedOld = ppLimbAmt;
            ent.tickCount = oTicks;
         }

      }
   }

   private void renderEntityPreview(String mobId, int cx, int cy, int boxW, int boxH, float yawDeg, int marginPx, float extraShrink) {
      this.renderEntityPreview(mobId, cx, cy, boxW, boxH, yawDeg, 0.0F, marginPx, extraShrink);
   }

   public boolean isPauseScreen() {
      return false;
   }

   static {
      Function<String, ItemStack> byId = (id) -> {
         Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
         return it != null ? new ItemStack(it) : ItemStack.EMPTY;
      };
      TIER_ICONS.put(ParasiteTier.INBORN, byId.apply("srparasites:lurecomponent1"));
      TIER_ICONS.put(ParasiteTier.ASSIMILATED, byId.apply("srparasites:lurecomponent3"));
      TIER_ICONS.put(ParasiteTier.HIJACKED, byId.apply("srparasites:hijacked_drop"));
      TIER_ICONS.put(ParasiteTier.FERAL, byId.apply("srparasites:lurecomponent2"));
      TIER_ICONS.put(ParasiteTier.CRUDE, byId.apply("srparasites:itemmobspawner_host"));
      TIER_ICONS.put(ParasiteTier.PRIMITIVE, byId.apply("srparasites:ada_reeker_drop"));
      TIER_ICONS.put(ParasiteTier.ADAPTED, byId.apply("srparasites:ada_longarms_drop"));
      TIER_ICONS.put(ParasiteTier.NEXUS, byId.apply("srparasites:beckon_drop"));
      TIER_ICONS.put(ParasiteTier.DETERRENT, byId.apply("srparasites:dispatcher_drop"));
      TIER_ICONS.put(ParasiteTier.PURE, byId.apply("srparasites:living_core"));
      TIER_ICONS.put(ParasiteTier.PREEMINENT, byId.apply("srparasites:itemthrow"));
      TIER_ICONS.put(ParasiteTier.ANCIENT, byId.apply("srparasites:itemmobspawner_oronco"));
      TIER_ICONS.put(ParasiteTier.ABOMINATION, byId.apply("srparasites:ada_vermin_drop"));
      TIER_ICONS.put(ParasiteTier.ASSIMARA, byId.apply("srparasites:ada_viscera_drop"));
      TIER_ICONS.put(ParasiteTier.DERIVED, byId.apply("srparasites:alveoligrowth"));
      TIER_ICONS.put(ParasiteTier.WALKING_HEAD, byId.apply("srparasites:assimilated_flesh"));
      Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation("srparasites:itemtab"));
      DEFAULT_TIER_ICON = it != null ? new ItemStack(it) : ItemStack.EMPTY;
   }

   private static enum BestiaryPage {
      HOME,
      PARASITES,
      MOB_LIST,
      MOB_DETAIL;
   }

   private static class DropEntry {
      final String itemId;
      final int chance;
      final int amount;
      final boolean looting;

      DropEntry(String itemId, int chance, int amount, boolean looting) {
         this.itemId = itemId;
         this.chance = chance;
         this.amount = amount;
         this.looting = looting;
      }
   }

   private static class ListButton extends Button {
      final int rowTopY;

      ListButton(int id, int x, int rowTopY, int w, int h, String txt) {
         super(id, x, rowTopY, w, h, txt);
         this.rowTopY = rowTopY;
      }
   }

   private static class MobListEntryButton extends ListButton {
      MobListEntryButton(int id, int x, int rowTopY, int w, int h, String txt) {
         super(id, x, rowTopY, w, h, txt);
      }

      public void renderButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
         if (this.visible) {
            Screen s = mc.field_71462_r;
            if (!(s instanceof ParasitesPage)) {
               super.renderButton(mc, mouseX, mouseY, partialTicks);
            } else {
               ParasitesPage g = (ParasitesPage)s;
               float a = ParasitesPage.smoothstep(g.mobListAnim);
               int leftOffX = -230;
               int xOff = (int)((float)leftOffX * (1.0F - a));
               int ox = this.x;
               int oy = this.y;
               this.x = ox + xOff;
               RenderSystem.pushMatrix();
               RenderSystem.enableBlend();
               RenderSystem.color4f(1.0F, 1.0F, 1.0F, a);
               super.renderButton(mc, mouseX - xOff, mouseY, partialTicks);
               RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.disableBlend();
               RenderSystem.popMatrix();
               this.x = ox;
               this.y = oy;
            }
         }
      }
   }

   private static class TierButton extends ListButton {
      final ParasiteTier tier;
      final ItemStack icon;

      TierButton(int id, int x, int rowTopY, int w, int h, String text, ParasiteTier tier, ItemStack icon) {
         super(id, x, rowTopY, w, h, text);
         this.tier = tier;
         this.icon = icon == null ? ItemStack.EMPTY : icon;
      }

      public void renderButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
         if (this.visible) {
            Screen s = mc.field_71462_r;
            float a = 1.0F;
            int xOff = 0;
            if (s instanceof ParasitesPage) {
               ParasitesPage g = (ParasitesPage)s;
               if (g.page == ParasitesPage.BestiaryPage.PARASITES) {
                  a = ParasitesPage.smoothstep(g.tierListAnim);
                  xOff = g.getTierPageXOff();
               }
            }

            int ox = this.x;
            int oy = this.y;
            this.x = ox + xOff;
            boolean hover = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
            int oxx = this.x;
            if (hover) {
               this.x = oxx + 2;
            }

            RenderSystem.pushMatrix();
            RenderSystem.enableBlend();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, a);
            super.renderButton(mc, mouseX - xOff, mouseY, partialTicks);
            if (!this.icon.isEmpty()) {
               int iconX = this.x - 5;
               int iconY = this.y - 5;
               RenderHelper.func_74520_c();
               mc.func_175599_af().func_180450_b(this.icon, iconX, iconY);
               RenderHelper.func_74518_a();
            }

            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.popMatrix();
            this.x = ox;
            this.y = oy;
         }
      }
   }

   private class AnimatedButton extends Button {
      final int baseX;
      final int baseY;
      final int group;

      AnimatedButton(int id, int x, int y, int w, int h, String txt, int group) {
         super(id, x, y, w, h, txt);
         this.baseX = x;
         this.baseY = y;
         this.group = group;
      }

      public void renderButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
         if (this.visible) {
            float a;
            if (ParasitesPage.this.page == ParasitesPage.BestiaryPage.MOB_DETAIL) {
               a = ParasitesPage.smoothstep(ParasitesPage.this.mobDetailAnim);
            } else if (ParasitesPage.this.page == ParasitesPage.BestiaryPage.MOB_LIST) {
               a = ParasitesPage.smoothstep(ParasitesPage.this.mobListAnim);
            } else if (ParasitesPage.this.page == ParasitesPage.BestiaryPage.PARASITES) {
               a = ParasitesPage.smoothstep(ParasitesPage.this.tierListAnim);
            } else {
               a = 1.0F;
            }

            int x = this.baseX;
            int y = this.baseY;
            if (ParasitesPage.this.page == ParasitesPage.BestiaryPage.MOB_DETAIL || ParasitesPage.this.page == ParasitesPage.BestiaryPage.MOB_LIST || ParasitesPage.this.page == ParasitesPage.BestiaryPage.PARASITES) {
               if (this.group == 0) {
                  int offUp = -(this.baseY + this.height + 8);
                  y = this.baseY + (int)((float)offUp * (1.0F - a));
               } else if (this.group == 1) {
                  int offDown = mc.getWindow().getScreenHeight() + 60;
                  y = this.baseY + (int)((float)offDown * (1.0F - a));
               }
            }

            int ox = this.x;
            int oy = this.y;
            this.x = x;
            this.y = y;
            RenderSystem.pushMatrix();
            RenderSystem.enableBlend();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, a);
            super.renderButton(mc, mouseX, mouseY, partialTicks);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.popMatrix();
            this.x = ox;
            this.y = oy;
         }
      }
   }
}
