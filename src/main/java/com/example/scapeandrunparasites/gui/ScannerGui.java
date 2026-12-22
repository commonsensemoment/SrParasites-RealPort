package com.example.scapeandrunparasites.gui;

import com.example.scapeandrunparasites.container.ScannerContainer;
import com.example.scapeandrunparasites.entity.tile.TileEntityRelayController;
import com.example.scapeandrunparasites.network.MsgRequestScan;
import com.example.scapeandrunparasites.network.SRPNetwork;
import java.io.IOException;
import net.minecraft.util.ResourceLocation;

public class ScannerGui extends GuiContainer {
   private static final ResourceLocation BG = new ResourceLocation("srparasites", "textures/gui/scanner_gui.png");
   private static final int MODULE_SLOT_INDEX = 0;
   private final TileEntityRelayController te;
   private Button scanBtn;
   private int cdTotalTicks = 0;
   private long cdEndMs = 0L;
   private float cdSlide = 0.0F;

   public ScannerGui(InventoryPlayer playerInv, TileEntityRelayController te) {
      super(new ScannerContainer(playerInv, te));
      this.te = te;
      this.imageWidth = 176;
      this.imageHeight = 166;
   }

   public void init() {
      super.init();
      int x = (this.width - this.imageWidth) / 2;
      int y = (this.height - this.imageHeight) / 2;
      this.scanBtn = new Button(0, x + 120, y + 34, 48, 20, I18n.get("chat.srparasites.relay.scan_text", new Object[0]));
      this.buttons.add(this.scanBtn);

      try {
         int remaining = this.te.getCooldownRemainingTicks();
         int total = this.te.getCooldownTotalTicks();
         if (remaining > 0 && total > 0) {
            this.cdTotalTicks = total;
            this.cdEndMs = System.currentTimeMillis() + (long)remaining * 50L;
            this.cdSlide = 1.0F;
         } else {
            this.cdTotalTicks = total;
            this.cdEndMs = 0L;
            this.cdSlide = 0.0F;
         }
      } catch (Throwable var5) {
      }

      this.updateScanButtonEnabled();
   }

   public void func_73876_c() {
      super.func_73876_c();
      this.animateCooldownBar();
      this.updateScanButtonEnabled();
   }

   private boolean isCooldownVisible() {
      if (this.cdTotalTicks <= 0) {
         return false;
      } else {
         long now = System.currentTimeMillis();
         return now < this.cdEndMs;
      }
   }

   private void updateScanButtonEnabled() {
      if (this.scanBtn != null) {
         boolean hasModule = false;
         if (!this.field_147002_h.field_75151_b.isEmpty()) {
            Slot moduleSlot = this.field_147002_h.func_75139_a(0);
            hasModule = moduleSlot != null && moduleSlot.func_75216_d();
         }

         boolean formed = this.te != null && this.te.formed;
         this.scanBtn.active = hasModule && formed && !this.isCooldownVisible();
      }
   }

   protected void func_146284_a(Button button) throws IOException {
      if (button == this.scanBtn) {
         SRPNetwork.CHANNEL.sendToServer(new MsgRequestScan(this.te.getBlockPos()));
      }

      super.func_146284_a(button);
   }

   public void onCooldownUpdate(int totalTicks, int remainingTicks, boolean started) {
      this.cdTotalTicks = Math.max(0, totalTicks);
      long now = System.currentTimeMillis();
      this.cdEndMs = now + (long)Math.max(0, remainingTicks) * 50L;
      if (this.isCooldownVisible() && this.cdSlide < 0.1F) {
         this.cdSlide = 0.1F;
      }

      this.updateScanButtonEnabled();
   }

   private void animateCooldownBar() {
      boolean visible = this.isCooldownVisible();
      float target = visible ? 1.0F : 0.0F;
      this.cdSlide += (target - this.cdSlide) * 0.25F;
      if (!visible && this.cdSlide < 0.01F) {
         this.cdSlide = 0.0F;
      }

   }

   private void drawCooldownBar(int mouseX, int mouseY, float partialTicks) {
      if (!(this.cdSlide <= 0.0F) && this.cdTotalTicks > 0) {
         int barH = 20;
         int x = this.leftPos;
         int w = this.imageWidth;
         int yHidden = this.topPos + this.imageHeight + barH;
         int yShown = this.topPos + this.imageHeight;
         int y = (int)((float)yHidden + (float)(yShown - yHidden) * this.cdSlide);
         fill(x, y, x + w, y + barH, -1442840576);
         long now = System.currentTimeMillis();
         float remainingMs = (float)Math.max(0L, this.cdEndMs - now);
         float totalMs = (float)this.cdTotalTicks * 50.0F;
         float progress = totalMs > 0.0F ? 1.0F - remainingMs / totalMs : 0.0F;
         if (progress < 0.0F) {
            progress = 0.0F;
         }

         if (progress > 1.0F) {
            progress = 1.0F;
         }

         int pad = 2;
         int filled = (int)((float)(w - pad * 2) * progress);
         fill(x + pad, y + pad, x + pad + filled, y + barH - pad, -11141291);
         int secs = (int)Math.ceil((double)remainingMs / (double)1000.0F);
         String label = I18n.get("gui.srparasites.scanner.cooldown", new Object[]{secs});
         this.font.draw(label, x + 6, y + 6, 16777215);
      }
   }

   protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
      this.minecraft.getInstance().bind(BG);
      int x = (this.width - this.imageWidth) / 2;
      int y = (this.height - this.imageHeight) / 2;
      this.blit(x, y, 0, 0, this.imageWidth, this.imageHeight);
   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      super.render(mouseX, mouseY, partialTicks);
      this.drawCooldownBar(mouseX, mouseY, partialTicks);
      this.func_191948_b(mouseX, mouseY);
   }
}
