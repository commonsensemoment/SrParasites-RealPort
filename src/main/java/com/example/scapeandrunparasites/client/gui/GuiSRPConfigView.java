package com.example.scapeandrunparasites.client.gui;

import net.minecraft.state.Property;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;

public class GuiSRPConfigView extends Screen {
   private GuiTextField searchField;
   private String lastSearch = "";
   private List<SRPConfigList.Entry> allEntries;
   private final Screen parent;
   private final SRPConfigFile which;
   private static final int BTN_BACK = 0;
   private Configuration cfg;
   private SRPConfigList list;
   private List<String> hoverTooltip;

   public GuiSRPConfigView(Screen parent, SRPConfigFile which) {
      this.parent = parent;
      this.which = which;
   }

   public void init() {
      this.buttons.clear();
      this.hoverTooltip = null;
      this.buttons.add(new Button(0, this.width / 2 - 100, this.height - 28, 200, 20, I18n.get("gui.back", new Object[0])));
      File cfgFile = new File(new File(Minecraft.getInstance().field_71412_D, "config"), this.which.relativePath);
      this.cfg = new Configuration(cfgFile);

      try {
         this.cfg.load();
      } catch (Exception var3) {
      }

      this.allEntries = this.buildEntries(this.cfg);
      this.searchField = new GuiTextField(9001, this.font, this.width / 2 - 140, 44, 280, 18);
      this.searchField.func_146203_f(64);
      this.searchField.func_146195_b(true);
      List<SRPConfigList.Entry> filtered = this.filterEntries(this.allEntries, "");
      this.list = new SRPConfigList(this, this.minecraft, this.width, this.height, 66, this.height - 36, 18, filtered);
   }

   private List<SRPConfigList.Entry> buildEntries(Configuration cfg) {
      List<SRPConfigList.Entry> out = new ArrayList();
      if (cfg == null) {
         out.add(SRPConfigList.Entry.header("Config is null"));
         return out;
      } else {
         for(String catName : cfg.getCategoryNames()) {
            ConfigCategory cat = cfg.getCategory(catName);
            if (cat != null) {
               out.add(SRPConfigList.Entry.header(catName));

               for(Map.Entry<String, Property> kv : cat.entrySet()) {
                  Property p = (Property)kv.getValue();
                  if (p != null) {
                     String key = p.getName();
                     String value = prettyValue(p);
                     String comment = p.getComment();
                     out.add(SRPConfigList.Entry.prop(catName, key, value, comment));
                  }
               }
            }
         }

         if (out.isEmpty()) {
            out.add(SRPConfigList.Entry.header("(No entries found)"));
         }

         return out;
      }
   }

   private static String prettyValue(Property p) {
      try {
         switch (p.getType()) {
            case BOOLEAN:
               return String.valueOf(p.getBoolean());
            case INTEGER:
               if (p.isList()) {
                  return intListToString(p.getIntList());
               }

               return String.valueOf(p.getInt());
            case DOUBLE:
               if (p.isList()) {
                  return doubleListToString(p.getDoubleList());
               }

               return String.valueOf(p.getDouble());
            case STRING:
            default:
               return p.isList() ? stringListToString(p.getStringList()) : p.getString();
         }
      } catch (Exception var2) {
         return p.getString();
      }
   }

   private List<SRPConfigList.Entry> filterEntries(List<SRPConfigList.Entry> src, String query) {
      List<SRPConfigList.Entry> out = new ArrayList();
      if (src == null) {
         return out;
      } else {
         String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
         if (q.isEmpty()) {
            return new ArrayList(src);
         } else {
            String pendingHeader = null;
            boolean headerAdded = false;

            for(SRPConfigList.Entry e : src) {
               if (e.header) {
                  pendingHeader = e.headerText;
                  headerAdded = false;
               } else {
                  String hay = (e.category == null ? "" : e.category) + " " + (e.key == null ? "" : e.key) + " " + (e.value == null ? "" : e.value) + " " + (e.comment == null ? "" : e.comment);
                  if (hay.toLowerCase(Locale.ROOT).contains(q)) {
                     if (pendingHeader != null && !headerAdded) {
                        out.add(SRPConfigList.Entry.header(pendingHeader));
                        headerAdded = true;
                     }

                     out.add(e);
                  }
               }
            }

            if (out.isEmpty()) {
               out.add(SRPConfigList.Entry.header("(No matches)"));
            }

            return out;
         }
      }
   }

   protected void charTyped(char typedChar, int keyCode) throws IOException {
      if (this.searchField != null && this.searchField.func_146201_a(typedChar, keyCode)) {
         String now = this.searchField.getValue();
         if (!now.equals(this.lastSearch)) {
            this.lastSearch = now;
            List<SRPConfigList.Entry> filtered = this.filterEntries(this.allEntries, now);
            this.list = new SRPConfigList(this, this.minecraft, this.width, this.height, 66, this.height - 36, 18, filtered);
         }

      } else {
         super.charTyped(typedChar, keyCode);
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      if (this.searchField != null) {
         this.searchField.func_146192_a(mouseX, mouseY, mouseButton);
      }

   }

   protected void func_146286_b(int mouseX, int mouseY, int state) {
      super.func_146286_b(mouseX, mouseY, state);
   }

   private static String intListToString(int[] a) {
      if (a == null) {
         return "[]";
      } else {
         StringBuilder sb = new StringBuilder("[");

         for(int i = 0; i < a.length; ++i) {
            if (i > 0) {
               sb.append(", ");
            }

            sb.append(a[i]);
         }

         return sb.append("]").toString();
      }
   }

   private static String doubleListToString(double[] a) {
      if (a == null) {
         return "[]";
      } else {
         StringBuilder sb = new StringBuilder("[");

         for(int i = 0; i < a.length; ++i) {
            if (i > 0) {
               sb.append(", ");
            }

            sb.append(a[i]);
         }

         return sb.append("]").toString();
      }
   }

   private static String stringListToString(String[] a) {
      if (a == null) {
         return "[]";
      } else {
         StringBuilder sb = new StringBuilder("[");

         for(int i = 0; i < a.length; ++i) {
            if (i > 0) {
               sb.append(", ");
            }

            sb.append(a[i]);
         }

         return sb.append("]").toString();
      }
   }

   protected void func_146284_a(Button button) throws IOException {
      if (button.field_146127_k == 0) {
         this.minecraft.setScreen(this.parent);
      }

   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      this.drawCenteredString(this.font, I18n.get(this.which.titleKey, new Object[0]), this.width / 2, 14, 16777215);
      this.drawCenteredString(this.font, I18n.get("gui.srparasites.config.subtitle.readonly", new Object[0]), this.width / 2, 28, 11184810);
      this.hoverTooltip = null;
      if (this.list != null) {
         this.list.func_148128_a(mouseX, mouseY, partialTicks);
      }

      if (this.searchField != null) {
         this.drawString(this.font, I18n.get("gui.srparasites.config.search", new Object[0]), this.width / 2 - 140, 34, 11184810);
         this.searchField.func_146194_f();
         this.searchField.func_146178_a();
      }

      super.render(mouseX, mouseY, partialTicks);
      if (this.hoverTooltip != null && !this.hoverTooltip.isEmpty()) {
         this.renderTooltip(this.hoverTooltip, mouseX, mouseY);
      }

   }

   public void applyEditedValue(SRPConfigList.Entry target, String newVal) {
      if (target != null) {
         if (this.allEntries != null) {
            for(int i = 0; i < this.allEntries.size(); ++i) {
               SRPConfigList.Entry e = (SRPConfigList.Entry)this.allEntries.get(i);
               if (e != null && !e.header && safeEq(e.category, target.category) && safeEq(e.key, target.key)) {
                  this.allEntries.set(i, SRPConfigList.Entry.prop(e.category, e.key, newVal, e.comment));
                  break;
               }
            }

            List<SRPConfigList.Entry> filtered = this.filterEntries(this.allEntries, this.lastSearch);
            this.list = new SRPConfigList(this, this.minecraft, this.width, this.height, 66, this.height - 36, 18, filtered);
         }
      }
   }

   private static boolean safeEq(String a, String b) {
      return a == null ? b == null : a.equals(b);
   }

   public void func_146274_d() throws IOException {
      super.func_146274_d();
      if (this.list != null) {
         this.list.func_178039_p();
      }

   }

   public void setHoverTooltip(List<String> tooltip) {
      this.hoverTooltip = tooltip;
   }
}
