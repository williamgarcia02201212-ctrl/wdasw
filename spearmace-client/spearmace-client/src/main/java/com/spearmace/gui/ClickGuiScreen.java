package com.spearmace.gui;

import com.spearmace.SpearMaceClient;
import com.spearmace.module.Category;
import com.spearmace.module.Module;
import com.spearmace.setting.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import java.util.*;
import java.util.function.IntConsumer;

/** Searchable ClickGUI: left=toggle, right=expand settings; sliders drag; bind button listens for a key. */
public class ClickGuiScreen extends Screen {
    private static final int W = 460, H = 310, ROW = 18, SROW = 16;
    private static final int ACCENT = 0xFF4F8CFF, BG = 0xE0121218, PANEL = 0xFF1C1C26, ROWBG = 0xFF23232F;

    private record Hit(int x, int y, int w, int h, boolean clipped, IntConsumer click) {}

    private final List<Hit> hits = new ArrayList<>();
    private final Set<Module> expanded = new HashSet<>();
    private String search = "";
    private Category cat = null;
    private int scroll, contentH, listX, listY, listW, listH;
    private Module bindTarget;
    private NumberSetting dragging; private int dragX, dragW;

    public ClickGuiScreen() { super(Text.literal("SpearMace")); }

    @Override public boolean shouldPause() { return false; }

    @Override public void render(DrawContext ctx, int mx, int my, float delta) {
        hits.clear();
        int x0 = (width - W) / 2, y0 = (height - H) / 2;
        ctx.fill(x0, y0, x0 + W, y0 + H, BG);
        ctx.fill(x0, y0, x0 + W, y0 + 24, PANEL);
        ctx.drawTextWithShadow(textRenderer, "SpearMace", x0 + 8, y0 + 8, ACCENT);

        // search box
        int sx = x0 + 100, sw = W - 108;
        ctx.fill(sx, y0 + 4, sx + sw, y0 + 20, 0xFF0E0E14);
        String shown = search.isEmpty() ? "Search modules..." : search + ((System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
        ctx.drawTextWithShadow(textRenderer, shown, sx + 5, y0 + 8, search.isEmpty() ? 0xFF777788 : 0xFFFFFFFF);

        // category tabs
        int ty = y0 + 30;
        tab(ctx, "All", null, x0 + 6, ty, mx, my); ty += ROW + 2;
        for (Category c : Category.values()) { tab(ctx, name(c), c, x0 + 6, ty, mx, my); ty += ROW + 2; }

        // module list
        listX = x0 + 100; listY = y0 + 30; listW = W - 108; listH = H - 30 - 30;
        ctx.enableScissor(listX, listY, listX + listW, listY + listH);
        int y = listY - scroll, start = y;
        for (Module m : filtered()) {
            boolean open = expanded.contains(m);
            row(ctx, m.name + (open ? "  v" : "  >"), listX, y, listW, ROW, m.isEnabled() ? ACCENT : ROWBG, mx, my,
                b -> { if (b == 0) m.toggle(); else if (b == 1) { if (!expanded.remove(m)) expanded.add(m); } }, true);
            if (isHover(mx, my, listX, y, listW, ROW))
                ctx.drawTextWithShadow(textRenderer, m.description, listX + listW - 6 - textRenderer.getWidth(m.description), y + 5, 0xFF9999AA);
            y += ROW + 2;
            if (open) {
                // keybind row
                String bind = bindTarget == m ? "Press a key... (ESC = none)" : "Bind: " + keyName(m.key());
                row(ctx, bind, listX + 8, y, listW - 8, SROW, 0xFF2B2B3A, mx, my, b -> bindTarget = m, true);
                y += SROW + 2;
                for (Setting<?> s : m.settings()) { y = settingRow(ctx, s, y, mx, my); }
                y += 4;
            }
        }
        contentH = y - start;
        ctx.disableScissor();
        scroll = MathHelper.clamp(scroll, 0, Math.max(0, contentH - listH));

        footer(ctx, x0, y0 + H - 26, mx, my);
    }

    private int settingRow(DrawContext ctx, Setting<?> s, int y, int mx, int my) {
        int x = listX + 8, w = listW - 8;
        if (s instanceof BoolSetting b) {
            row(ctx, b.name + ": " + (b.get() ? "ON" : "OFF"), x, y, w, SROW, b.get() ? 0xFF2F5FB0 : 0xFF2B2B3A, mx, my, c -> b.toggle(), true);
        } else if (s instanceof ModeSetting m) {
            row(ctx, m.name + ": " + m.get(), x, y, w, SROW, 0xFF2B2B3A, mx, my, c -> m.cycle(), true);
        } else if (s instanceof NumberSetting n) {
            ctx.fill(x, y, x + w, y + SROW, 0xFF2B2B3A);
            float r = (float) ((n.get() - n.min) / (n.max - n.min));
            ctx.fill(x, y, x + (int) (w * r), y + SROW, 0xFF2F5FB0);
            String t = n.name + ": " + (n.step >= 1 ? String.valueOf(n.asInt()) : String.format("%.2f", n.get()));
            ctx.drawTextWithShadow(textRenderer, t, x + 5, y + 4, 0xFFFFFFFF);
            hits.add(new Hit(x, y, w, SROW, true, b -> { dragging = n; dragX = x; dragW = w; setFromMouse(n, x, w, lastMouseX); }));
        }
        return y + SROW + 2;
    }

    private int lastMouseX;
    private void setFromMouse(NumberSetting n, int x, int w, int mx) {
        double r = MathHelper.clamp((mx - x) / (double) w, 0, 1);
        n.set(n.min + r * (n.max - n.min));
    }

    private void footer(DrawContext ctx, int x0, int y, int mx, int my) {
        ctx.fill(x0, y, x0 + W, y + 26, PANEL);
        var pm = SpearMaceClient.profiles;
        int x = x0 + 8;
        x = btn(ctx, "<", x, y + 5, mx, my, b -> step(-1)) + 4;
        String label = "Profile: " + pm.current();
        ctx.drawTextWithShadow(textRenderer, label, x, y + 9, 0xFFFFFFFF); x += textRenderer.getWidth(label) + 8;
        x = btn(ctx, ">", x, y + 5, mx, my, b -> step(1)) + 8;
        x = btn(ctx, "Save", x, y + 5, mx, my, b -> pm.save(pm.current())) + 4;
        btn(ctx, "New", x, y + 5, mx, my, b -> {
            int i = 1; while (pm.list().contains("profile" + i)) i++;
            pm.save("profile" + i);
        });
    }
    private void step(int d) {
        var pm = SpearMaceClient.profiles; var l = pm.list();
        int i = l.indexOf(pm.current());
        pm.load(l.get(Math.floorMod(i + d, l.size())));
    }

    private int btn(DrawContext ctx, String t, int x, int y, int mx, int my, IntConsumer click) {
        int w = textRenderer.getWidth(t) + 10;
        ctx.fill(x, y, x + w, y + 16, isHover(mx, my, x, y, w, 16) ? ACCENT : ROWBG);
        ctx.drawTextWithShadow(textRenderer, t, x + 5, y + 4, 0xFFFFFFFF);
        hits.add(new Hit(x, y, w, 16, false, click));
        return x + w;
    }

    private void tab(DrawContext ctx, String t, Category c, int x, int y, int mx, int my) {
        boolean sel = cat == c;
        ctx.fill(x, y, x + 88, y + ROW, sel ? ACCENT : (isHover(mx, my, x, y, 88, ROW) ? 0xFF2B2B3A : ROWBG));
        ctx.drawTextWithShadow(textRenderer, t, x + 6, y + 5, 0xFFFFFFFF);
        hits.add(new Hit(x, y, 88, ROW, false, b -> { cat = c; scroll = 0; }));
    }

    private void row(DrawContext ctx, String t, int x, int y, int w, int h, int col, int mx, int my, IntConsumer click, boolean clipped) {
        ctx.fill(x, y, x + w, y + h, isHover(mx, my, x, y, w, h) && my >= listY && my <= listY + listH ? lighten(col) : col);
        ctx.drawTextWithShadow(textRenderer, t, x + 5, y + (h - 8) / 2 + 1, 0xFFFFFFFF);
        hits.add(new Hit(x, y, w, h, clipped, click));
    }
    private static int lighten(int c) {
        int r = Math.min(255, ((c >> 16) & 255) + 18), g = Math.min(255, ((c >> 8) & 255) + 18), b = Math.min(255, (c & 255) + 18);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }
    private static boolean isHover(int mx, int my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    private static String name(Category c) { String n = c.name(); return n.charAt(0) + n.substring(1).toLowerCase(); }
    private static String keyName(int k) { return k < 0 ? "None" : InputUtil.fromKeyCode(k, 0).getLocalizedText().getString(); }

    private List<Module> filtered() {
        String q = search.toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : SpearMaceClient.modules.all()) {
            if (cat != null && m.category != cat) continue;
            if (!q.isEmpty() && !m.name.toLowerCase(Locale.ROOT).contains(q) && !m.description.toLowerCase(Locale.ROOT).contains(q)) continue;
            out.add(m);
        }
        return out;
    }

    // ---- input (signatures for 1.21.4; they changed in 1.21.9+) ----
    @Override public boolean mouseClicked(double mx, double my, int button) {
        lastMouseX = (int) mx;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (!isHover((int) mx, (int) my, h.x, h.y, h.w, h.h)) continue;
            if (h.clipped && (my < listY || my > listY + listH)) continue;
            h.click.accept(button);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }
    @Override public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) { setFromMouse(dragging, dragX, dragW, (int) mx); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }
    @Override public boolean mouseReleased(double mx, double my, int button) { dragging = null; return super.mouseReleased(mx, my, button); }
    @Override public boolean mouseScrolled(double mx, double my, double h, double v) { scroll -= (int) (v * 14); return true; }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (bindTarget != null) {
            bindTarget.setKey(key == GLFW.GLFW_KEY_ESCAPE ? -1 : key);
            bindTarget = null; return true;
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) { search = search.substring(0, search.length() - 1); return true; }
        if (SpearMaceClient.guiKey.matchesKey(key, scan)) { close(); return true; }
        return super.keyPressed(key, scan, mods);
    }
    @Override public boolean charTyped(char c, int mods) {
        if (bindTarget == null && c >= 32) { search += c; scroll = 0; return true; }
        return false;
    }
    @Override public void close() { SpearMaceClient.profiles.save(SpearMaceClient.profiles.current()); super.close(); }
}
