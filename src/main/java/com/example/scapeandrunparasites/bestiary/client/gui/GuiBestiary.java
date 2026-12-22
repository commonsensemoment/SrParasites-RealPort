package com.example.scapeandrunparasites.bestiary.client.gui;

import com.example.scapeandrunparasites.bestiary.BestiaryEntry;
import com.example.scapeandrunparasites.bestiary.ParasiteTier;
import com.example.scapeandrunparasites.bestiary.SRPBestiaryRegistry;
import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;

public class GuiBestiary extends Screen {
   private final PlayerEntity player;
   private BestiaryPage page;
   private ParasiteTier selectedTier;
   private final ParasitesPage parasitesPage;
   private boolean isJumbled;
   private BestiaryEntry selectedMob;
   private final List<ParasiteTier> visibleTiers;
   private final List<BestiaryEntry> visibleMobs;
   private final Map<String, LivingEntity> entityCache;
   private float spinDeg;
   private int scrollTiers;
   private int scrollMobs;
   private static final int THUMB = 28;
   private static final int BTN_H = 20;
   private static final int V_PAD = 8;
   private static final int ROW_H = 36;
   private static final int LIST_X = 30;
   private static final int LIST_W = 140;
   private static final int LIST_TOP = 50;
   private static final int UI_THUMB_MARGIN_PX = 6;
   private static final int UI_ICON_MARGIN_PX = 3;
   private static final int UI_DETAIL_MARGIN_PX = 12;
   private static final float UI_THUMB_SHRINK = 0.92F;
   private static final float UI_ICON_SHRINK = 0.92F;
   private static final float UI_DETAIL_SHRINK = 0.88F;
   private static final float UI_SCALE_MIN = 6.0F;
   private static final float UI_SCALE_MAX = 110.0F;

   ParasiteTier getSelectedTier() {
      return this.selectedTier;
   }

   private int LIST_BOTTOM() {
      return this.height - 40;
   }

   public GuiBestiary(PlayerEntity player) {
      this.page = GuiBestiary.BestiaryPage.HOME;
      this.selectedTier = null;
      this.selectedMob = null;
      this.visibleTiers = new ArrayList();
      this.visibleMobs = new ArrayList();
      this.entityCache = new HashMap();
      this.spinDeg = 0.0F;
      this.scrollTiers = 0;
      this.scrollMobs = 0;
      this.player = player;
      this.parasitesPage = new ParasitesPage(player, this);
   }

   private String distort(String s) {
      return GuiDistortionHelper.jamTextIfNeeded(s, this.isJumbled);
   }

   public static List<ParasiteTier> getDisplayOrderLocalized() {
      List<ParasiteTier> list = new ArrayList(Arrays.asList(ParasiteTier.values()));
      list.sort(Comparator.comparing((t) -> I18n.get(tierLangKey(t), new Object[0]).toLowerCase(Locale.ROOT)));
      return list;
   }

   private void applyTierScrollLayout() {
      int contentH = this.visibleTiers.size() * 36;
      int maxScroll = Math.max(0, contentH - (this.LIST_BOTTOM() - 50));
      this.scrollTiers = Math.max(0, Math.min(this.scrollTiers, maxScroll));

      for(Button b : this.buttons) {
         if (b instanceof ListButton && b.field_146127_k >= 100 && b.field_146127_k < 200) {
            ListButton lb = (ListButton)b;
            int rowY = lb.rowTopY - this.scrollTiers;
            b.y = rowY + 4;
            boolean inView = rowY + 28 > 50 && rowY < this.LIST_BOTTOM();
            b.visible = inView;
         }
      }

   }

   private void applyMobScrollLayout() {
      int contentH = this.visibleMobs.size() * 36;
      int maxScroll = Math.max(0, contentH - (this.LIST_BOTTOM() - 50));
      this.scrollMobs = Math.max(0, Math.min(this.scrollMobs, maxScroll));

      for(Button b : this.buttons) {
         if (b instanceof ListButton && b.field_146127_k >= 200 && b.field_146127_k < 300) {
            ListButton lb = (ListButton)b;
            int rowY = lb.rowTopY - this.scrollMobs;
            b.y = rowY + 4;
            boolean inView = rowY + 28 > 50 && rowY < this.LIST_BOTTOM();
            b.visible = inView;
         }
      }

   }

   public void func_146274_d() throws IOException {
      super.func_146274_d();
      int dWheel = Mouse.getEventDWheel();
      if (dWheel != 0) {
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

   private static String loreKeyFromMobId(String mobId) {
      try {
         ResourceLocation rl = new ResourceLocation(mobId);
         return "lore." + rl.getNamespace() + "." + rl.getPath();
      } catch (Exception var3) {
         int i = mobId.indexOf(58);
         return i > 0 && i < mobId.length() - 1 ? "lore." + mobId.substring(0, i) + "." + mobId.substring(i + 1) : "lore." + mobId;
      }
   }

   public static String tierLangKey(ParasiteTier t) {
      String key = t.name().toLowerCase(Locale.ROOT);
      if ("infected".equals(key)) {
         key = "assimilated";
      }

      return "bestiary.tier." + key;
   }

   public void init() {
      super.init();
      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      this.buttons.clear();
      switch (this.page) {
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

            int rowTop = 50;

            for(int i = 0; i < this.visibleMobs.size(); ++i) {
               BestiaryEntry e = (BestiaryEntry)this.visibleMobs.get(i);
               String name = this.distort(I18n.get(e.nameKey, new Object[0]));
               this.buttons.add(new ListButton(200 + i, 30, rowTop, 140, 20, name));
               rowTop += 36;
            }

            this.applyMobScrollLayout();
            this.buttons.add(new Button(2, 10, 10, 80, 20, this.distort(I18n.get("bestiary.nav.tiers", new Object[0]))));
            break;
         case HOME:
            int cx = this.width / 2;
            int startY = 78;
            int gap = 24;
            int w = 150;
            int x = cx - w / 2;
            this.buttons.add(new Button(10, x, startY + gap * 0, w, 20, this.distort(I18n.get("bestiary.tab.parasites", new Object[0]))));
            this.buttons.add(new Button(11, x, startY + gap * 1, w, 20, this.distort(I18n.get("bestiary.tab.blocks", new Object[0]))));
            this.buttons.add(new Button(12, x, startY + gap * 2, w, 20, this.distort(I18n.get("bestiary.tab.celestial", new Object[0]))));
            this.buttons.add(new Button(13, x, startY + gap * 3, w, 20, this.distort(I18n.get("bestiary.tab.effects", new Object[0]))));
            this.buttons.add(new Button(14, x, startY + gap * 4, w, 20, this.distort(I18n.get("bestiary.tab.systems", new Object[0]))));
            this.buttons.add(new Button(15, x, startY + gap * 5, w, 20, this.distort(I18n.get("bestiary.tab.stats", new Object[0]))));
            this.buttons.add(new Button(16, x, startY + gap * 6, w, 20, this.distort(I18n.get("bestiary.tab.current_progress", new Object[0]))));
            break;
         case MOB_DETAIL:
            this.buttons.add(new Button(3, 10, 10, 100, 20, I18n.get("bestiary.nav.mob_list", new Object[0])));
      }

   }

   private void drawPanel(int x, int y, int w, int h) {
      fill(x - 1, y - 1, x + w + 1, y + h + 1, -1442840576);
      fill(x, y, x + w, y + h, -2013265920);
   }

   private void drawHeaderBar(int x, int y, int w, int h) {
      fill(x, y, x + w, y + h, -1441722095);
      fill(x, y + h - 1, x + w, y + h, -1442840576);
   }

   private static boolean isKnown(IBestiaryProgress prog, BestiaryEntry e) {
      if (prog != null && e != null) {
         return prog.getKills(e.mobId) > 0 ? true : prog.isMobSeen(e.mobId);
      } else {
         return false;
      }
   }

   protected void func_146284_a(Button button) throws IOException {
      if (button.field_146127_k == 1) {
         this.page = GuiBestiary.BestiaryPage.HOME;
         this.selectedTier = null;
         this.selectedMob = null;
         this.init();
      } else {
         switch (this.page) {
            case HOME:
               if (button.field_146127_k == 10) {
                  this.parasitesPage.openParasitesRoot();
                  this.minecraft.setScreen(this.parasitesPage);
                  return;
               } else if (button.field_146127_k == 11) {
                  this.minecraft.setScreen(new BlocksPage(this.player, this));
                  return;
               } else if (button.field_146127_k == 12) {
                  this.minecraft.setScreen(new CelestialEventsPage(this.player, this));
                  return;
               } else if (button.field_146127_k == 13) {
                  this.minecraft.setScreen(new StatusEffectsPage(this.player, this));
                  return;
               } else if (button.field_146127_k == 14) {
                  this.minecraft.setScreen(new SystemsPage(this.player, this));
                  return;
               } else if (button.field_146127_k == 15) {
                  this.minecraft.setScreen(new StatsPage(this.player, this));
                  return;
               } else if (button.field_146127_k == 16) {
                  this.minecraft.setScreen(new GuiCurrentProgress(this.player, this));
                  return;
               }
            default:
         }
      }
   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      String title = this.distort(I18n.get("lore.srparasites.compendium", new Object[0]));
      int titleW = this.font.width(title);
      this.drawString(this.font, title, this.width - titleW - 10, 12, 16777215);
      this.spinDeg += partialTicks * 1.5F;
      switch (this.page) {
         case PARASITES:
            this.drawString(this.font, this.distort(I18n.get("bestiary.parasite_tiers", new Object[0])), 20, 50, 16777215);
            if (this.selectedTier != null) {
               this.drawTierPreview(this.selectedTier, 180, 70);
            }
            break;
         case MOB_LIST:
            int leftX = 22;
            int leftY = 36;
            int leftW = 156;
            int leftH = this.LIST_BOTTOM() - 50 + 22;
            this.drawPanel(leftX, leftY, leftW, leftH);
            this.drawHeaderBar(leftX, leftY, leftW, 16);
            this.drawString(this.font, this.distort(I18n.get("bestiary.mob_list", new Object[0])), leftX + 6, leftY + 4, 13421772);
            int rightX = 182;
            int rightY = 36;
            int rightW = this.width - rightX - 12;
            this.drawPanel(rightX, rightY, rightW, leftH);
            this.drawHeaderBar(rightX, rightY, rightW, 16);
            break;
         case HOME:
            int cardW = 170;
            int cardH = 190;
            int cardX = (this.width - cardW) / 2;
            int cardY = 55;
            this.drawPanel(cardX, cardY, cardW, cardH);
            this.drawHeaderBar(cardX, cardY, cardW, 16);
            this.drawCenteredString(this.font, this.distort(I18n.get("bestiary.select_category", new Object[0])), this.width / 2, cardY + 4, 11184810);
            break;
         case MOB_DETAIL:
            if (this.selectedMob != null) {
               this.drawMobDetail(this.selectedMob, 20, 40);
            }
      }

      super.render(mouseX, mouseY, partialTicks);
   }

   public void drawTierPreview(ParasiteTier tier, int x, int y) {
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
            this.font.draw(this.distort(I18n.get("bestiary.unlock_by_kill", new Object[0])), x, y, 7829367);
         }

      }
   }

   private void drawMobListWithRenders(List<BestiaryEntry> mobs, int xRight) {
      IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
      if (prog != null) {
         int rowY = 50 - this.scrollMobs;

         for(BestiaryEntry e : mobs) {
            int rowBot = rowY + 28;
            if (rowBot > 50 && rowY < this.LIST_BOTTOM()) {
               int centerY = rowY + 14;
               this.renderEntityPreview(e.mobId, xRight + 14, centerY, 28, 28, this.spinDeg, 6, 0.92F);
               int textY = centerY - this.font.lineHeight / 2;
               int kills = prog.getKills(e.mobId);
               String rowPlain = I18n.get(e.nameKey, new Object[0]) + " (" + I18n.get("bestiary.kills_label", new Object[0]) + ": " + kills + ")";
               String rowDraw = this.isJumbled ? GuiDistortionHelper.jamText(rowPlain) : rowPlain;
               this.font.draw(rowDraw, xRight + 28 + 8, textY, 13421772);
            }

            rowY += 36;
         }

         if (mobs.isEmpty()) {
            this.font.draw(this.distort(I18n.get("bestiary.no_mobs_unlocked_in_tier", new Object[0])), xRight, 50, 7829367);
         }

      }
   }

   private void drawMobDetail(BestiaryEntry e, int x, int y) {
      IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
      if (prog == null) {
         this.font.draw(this.distort(I18n.get("bestiary.cap_missing_client", new Object[0])), x, y, 16733525);
      } else {
         int kills = prog.getKills(e.mobId);
         String nameLinePlain = I18n.get(e.nameKey, new Object[0]) + " (" + I18n.get("bestiary.kills", new Object[0]) + ": " + kills + ")";
         String nameLine = this.isJumbled ? GuiDistortionHelper.jamText(nameLinePlain) : nameLinePlain;
         this.font.draw(nameLine, x, y, 16777215);
         y += 6;
         int boxW = 160;
         int boxH = 120;
         int cx = x + 80;
         int cy = y + 10 + 60;
         this.renderEntityPreview(e.mobId, cx, cy, 160, 120, this.spinDeg, 12, 0.88F);
         int infoX = x + 160 + 14;
         int infoY = y + 4;
         if (kills >= 3) {
            double hp = e.baseHp > 0 ? (double)e.baseHp : this.readEntityStat(e.mobId, Attributes.MAX_HEALTH);
            double dmg = e.baseDamage > 0.0F ? (double)e.baseDamage : this.readEntityStat(e.mobId, Attributes.ATTACK_DAMAGE);
            String statsLine = this.distort(I18n.get("bestiary.stats", new Object[]{String.valueOf((int)Math.round(hp)), String.valueOf((float)dmg)}));
            this.font.draw(statsLine, infoX, infoY, 11184810);
            infoY += 12;
         } else {
            String gate3 = this.distort(I18n.get("bestiary.more_info_at_n", new Object[]{3}));
            this.font.draw(gate3, infoX, infoY, 6710886);
            infoY += 12;
         }

         y = y + 10 + 120 + 10;
         if (kills >= 10) {
            String lore = I18n.get(loreKeyFromMobId(e.mobId), new Object[0]);
            this.font.func_78279_b(lore, x, y + 6, this.width - x - 20, 13421772);
         } else {
            String gate10 = this.distort(I18n.get("bestiary.lore_unlocks_at_n", new Object[]{10}));
            this.font.draw(gate10, x, y + 6, 6710886);
         }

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

   private void renderEntityPreview(String mobId, int cx, int cy, int boxW, int boxH, float yawDeg, int marginPx, float extraShrink) {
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
         ent.tickCount = 0;
         ent.animationPosition = ent.animationSpeed = ent.animationSpeedOld = 0.0F;
         ent.xRot = ent.xRotO = 0.0F;
         ent.yBodyRot = ent.yBodyRotO = yawDeg;
         ent.yHeadRot = ent.yHeadRotO = yawDeg;
         ent.yRot = ent.yRotO = yawDeg;
         int innerW = Math.max(0, boxW - (marginPx << 1));
         int innerH = Math.max(0, boxH - (marginPx << 1));
         float scale = this.computeAutoScale(ent, innerW, innerH);
         scale *= SRPBestiaryRegistry.getRenderScale(mobId);
         if (extraShrink > 0.0F) {
            scale *= extraShrink;
         }

         scale = Math.max(6.0F, Math.min(scale, 110.0F));
         RenderSystem.pushMatrix();

         try {
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableTexture();
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.disableLighting();
            RenderHelper.func_74519_b();
            RenderSystem.translatef((float)cx, (float)cy, 50.0F);
            RenderSystem.scalef(-scale, scale, scale);
            RenderSystem.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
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
            OpenGlHelper.func_77475_a(33985, 240.0F, 240.0F);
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

   public boolean isPauseScreen() {
      return false;
   }

   private static enum BestiaryPage {
      HOME,
      PARASITES,
      MOB_LIST,
      MOB_DETAIL,
      STATS;
   }

   private static class ListButton extends Button {
      final int rowTopY;

      ListButton(int id, int x, int rowTopY, int w, int h, String txt) {
         super(id, x, rowTopY, w, h, txt);
         this.rowTopY = rowTopY;
      }

      public void renderButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
         if (this.visible) {
            boolean hover = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
            int bg = hover ? 1713512994 : 1141969169;
            fill(this.x - 2, this.y - 2, this.x + this.width + 2, this.y + this.height + 2, -1442840576);
            fill(this.x - 1, this.y - 1, this.x + this.width + 1, this.y + this.height + 1, bg);
            int color = hover ? 16777215 : 14540253;
            this.drawString(mc.font, this.getMessage(), this.x + 6, this.y + 6, color);
         }
      }
   }

   public static class TierButton extends Button {
      final ParasiteTier tier;
      final ItemStack icon;
      public int rowTopY;

      TierButton(int id, int x, int y, int w, int h, String text, ParasiteTier tier, ItemStack icon) {
         super(id, x, y, w, h, text);
         this.rowTopY = y;
         this.tier = tier;
         this.icon = icon == null ? ItemStack.EMPTY : icon;
      }

      public void renderButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
         super.renderButton(mc, mouseX, mouseY, partialTicks);
         if (this.visible) {
            int iconX = this.x + 4;
            int iconY = this.y + (this.height - 16) / 2;
            RenderHelper.func_74520_c();
            mc.func_175599_af().func_180450_b(this.icon, iconX, iconY);
            RenderHelper.func_74518_a();
         }
      }
   }
}
