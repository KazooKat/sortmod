package com.lumamc.customitemhighlighter.gametest;

import com.lumamc.customitemhighlighter.client.LoreDebugScreen;
import com.lumamc.customitemhighlighter.client.ModMenuIntegration;
import com.lumamc.customitemhighlighter.config.CustomItemHighlighterConfig;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.clothconfig2.api.TabbedConfigScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;

/**
 * End-to-end smoke test: boots a real client, gives a compact version of the
 * {@code testenv} item set, and checks the highlight on actual screenshots, then walks
 * the config screen's Debug tab into the Lore Debug screen with real mouse clicks.
 *
 * <p>Run with {@code ./gradlew runClientGameTest}. Screenshots land in the game test
 * run directory's {@code screenshots/} folder.
 */
@SuppressWarnings("UnstableApiUsage")
public class HighlightClientGameTest implements FabricClientGameTest {

    private static final int TIER_MAGENTA = 0xFF55FF;   // the single tier-line color below
    private static final int STATIC_FALLBACK = 0xFFEE00; // highlightColor, set explicitly in configure()
    private static final int NAME_YELLOW = 0xFFFF55;    // "yellow" display-name color

    /** Hotbar slots these land in, in order: 0 chestplate, 1 pickaxe, 2 cookie, 3 apple, 4 stick. */
    private static final List<String> SETUP_COMMANDS = List.of(
            "gamemode survival @a",
            "clear @a",
            // 0: single tier color -> static magenta border
            "give @a diamond_chestplate[custom_name={text:\"Solo Chestplate\",color:\"green\",italic:false},"
                    + "custom_data={lumamc:1b},lore=[{text:\"Single static magenta\",color:\"gray\",italic:false},"
                    + "{text:\"Tier - \",color:\"gray\",italic:false,extra:[{text:\"B\",color:\"#FF55FF\",bold:true}]},"
                    + "{text:\"* * *\",color:\"yellow\",italic:false}]]",
            // 1: three tier colors -> animated border (asserted as "present", not as a fixed color)
            "give @a iron_pickaxe[custom_name={text:\"Trio Pickaxe\",color:\"aqua\",italic:false},"
                    + "custom_data={lumamc:1b},lore=[{text:\"Cycles red, yellow, green\",color:\"gray\",italic:false},"
                    + "{text:\"Tier - \",color:\"gray\",italic:false,extra:[{text:\"S\",color:\"red\",bold:true},"
                    + "{text:\"S\",color:\"yellow\",bold:true},{text:\"S\",color:\"green\",bold:true}]},"
                    + "{text:\"* * *\",color:\"yellow\",italic:false}]]",
            // 2: custom_data only -> no lore/name color -> highlightColor fallback
            "give @a cookie[custom_data={lumamc:1b}] 16",
            // 3: custom_name only -> display-name color
            "give @a apple[custom_name={text:\"Plain Custom Apple\",color:\"yellow\",italic:false}] 8",
            // 4: vanilla negative control -> must NOT be highlighted
            "give @a stick 32"
    );

    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(mc -> configure());

        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            singleplayer.getConnection().waitForChunksRender();
            for (String command : SETUP_COMMANDS) {
                singleplayer.getServer().runCommand(command);
            }
            singleplayer.getConnection().waitForClientboundPackets();
            context.waitTicks(20); // let the hotbar "item picked up" pop animation finish

            checkHotbar(context);
            checkInventoryScreen(context);
            checkConfigAndLoreDebugScreens(context);
        }
    }

    /** Pins every config value the assertions depend on. Never saved to disk. */
    private static void configure() {
        CustomItemHighlighterConfig cfg =
                AutoConfig.getConfigHolder(CustomItemHighlighterConfig.class).getConfig();
        cfg.enabled = true;
        cfg.borderThickness = 2;
        cfg.highlightColor = STATIC_FALLBACK;
        cfg.borderAlpha = 100; // opaque, so border pixels are exact colors
        cfg.loreColorHighlight = true;
        cfg.detectByCustomName = true;
        cfg.detectByCustomData = true;
    }

    // ── HUD hotbar ───────────────────────────────────────────────────────────

    private static void checkHotbar(ClientGameTestContext context) {
        Shot shot = Shot.take(context, "cih-hotbar");
        // Vanilla hotbar item origin: x = w/2 - 90 + slot*20 + 2, y = h - 16 - 3
        int y = shot.guiHeight - 19;
        int[] corner = new int[6];
        for (int slot = 0; slot < corner.length; slot++) {
            corner[slot] = shot.guiPixel(shot.guiWidth / 2 - 88 + slot * 20, y);
        }

        assertColor("hotbar: tier-line color (chestplate)", TIER_MAGENTA, corner[0]);
        assertColor("hotbar: highlightColor fallback (cookie, custom_data only)", STATIC_FALLBACK, corner[2]);
        assertColor("hotbar: display-name color (apple, custom_name only)", NAME_YELLOW, corner[3]);
        assertSame("hotbar: stick must not be highlighted (negative control vs empty slot)", corner[5], corner[4]);
        assertDifferent("hotbar: multi-color tier item must be highlighted (pickaxe)", corner[5], corner[1]);
    }

    // ── Container screen ─────────────────────────────────────────────────────

    private static void checkInventoryScreen(ClientGameTestContext context) {
        context.getInput().pressKey(options -> options.keyInventory);
        context.waitFor(mc -> mc.gui.screen() instanceof AbstractContainerScreen);
        context.waitTicks(5);
        // A hovered slot gets an overlay that would change the sampled pixels. Park the cursor
        // right before the screenshot: the real OS cursor still feeds events into the window,
        // so parking it any earlier leaves time for it to wander back over a slot.
        context.getInput().setCursorPos(0, 0);
        context.waitTick();

        Shot shot = Shot.take(context, "cih-inventory");
        // Survival inventory is 176x166, centered; hotbar row slots sit at (8 + slot*18, 142).
        int left = (shot.guiWidth - 176) / 2 + 8;
        int top = (shot.guiHeight - 166) / 2 + 142;
        assertColor("inventory: tier-line color (chestplate)", TIER_MAGENTA, shot.guiPixel(left, top));
        assertColor("inventory: highlightColor fallback (cookie)", STATIC_FALLBACK, shot.guiPixel(left + 2 * 18, top));
        assertSame("inventory: stick must not be highlighted",
                shot.guiPixel(left + 5 * 18, top), shot.guiPixel(left + 4 * 18, top));

        context.setScreen(() -> null);
        context.waitTicks(2);
    }

    // ── Config screen -> Debug tab -> Lore Debug screen ──────────────────────

    private static void checkConfigAndLoreDebugScreens(ClientGameTestContext context) {
        context.setScreen(() -> new ModMenuIntegration().getModConfigScreenFactory().create(null));
        context.waitTicks(5);
        context.takeScreenshot("cih-config-general");

        click(context, "Debug"); // category tab
        context.waitTicks(5);    // the entry positions its button while rendering
        String category = context.computeOnClient(mc ->
                ((TabbedConfigScreen) mc.gui.screen()).getSelectedCategory().getString());
        if (!"Debug".equals(category)) {
            throw new AssertionError("config: expected the Debug category to be selected, got: " + category);
        }
        context.takeScreenshot("cih-config-debug");

        click(context, "Open Lore Debug"); // the hand-built ActionButtonEntry row
        context.waitForScreen(LoreDebugScreen.class);
        context.waitTicks(5);
        // Nothing crashes if this screen draws no text (a text color with alpha 0 is silently
        // skipped), so look for the white glyph pixels themselves.
        Shot lore = Shot.take(context, "cih-lore-debug");
        int centerX = lore.guiWidth / 2;
        int titlePixels = lore.countWhite(centerX - 40, 10, centerX + 40, 22);
        if (titlePixels < 10) {
            throw new AssertionError("lore debug: title text is not visible (" + titlePixels + " white pixels)");
        }
        // Rows are 220 wide and centered; stop short of the scrollbar and the toast column.
        int rowPixels = lore.countWhite(centerX - 110, 34, centerX + 40, lore.guiHeight - 34);
        if (rowPixels < 50) {
            throw new AssertionError("lore debug: lore lines are not visible (" + rowPixels + " white pixels)");
        }

        click(context, "Back");
        context.waitFor(mc -> mc.gui.screen() instanceof TabbedConfigScreen);

        context.setScreen(() -> null);
        context.waitTicks(2);
    }

    // ── Input helpers ────────────────────────────────────────────────────────

    /** Left-clicks the centre of the widget labelled {@code label} through the real mouse path. */
    private static void click(ClientGameTestContext context, String label) {
        double[] windowPos = context.computeOnClient(mc -> {
            Screen screen = mc.gui.screen();
            AbstractWidget widget = screen == null ? null : findWidget(screen, label);
            if (widget == null) {
                throw new AssertionError("No widget labelled \"" + label + "\" on "
                        + (screen == null ? "<no screen>" : screen.getClass().getName()));
            }
            Window window = mc.getWindow();
            double scaleX = (double) window.getScreenWidth() / window.getGuiScaledWidth();
            double scaleY = (double) window.getScreenHeight() / window.getGuiScaledHeight();
            return new double[] {
                    (widget.getX() + widget.getWidth() / 2.0) * scaleX,
                    (widget.getY() + widget.getHeight() / 2.0) * scaleY
            };
        });
        context.getInput().setCursorPos(windowPos[0], windowPos[1]);
        context.waitTick();
        // Not 0: since 26.x the left button is InputConstants.MOUSE_BUTTON_LEFT (= 1), and a
        // click with any other button is silently ignored by every widget.
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTick();
    }

    private static AbstractWidget findWidget(GuiEventListener node, String label) {
        if (node instanceof AbstractWidget widget && label.equals(widget.getMessage().getString())) {
            return widget;
        }
        if (node instanceof ContainerEventHandler container) {
            for (GuiEventListener child : container.children()) {
                AbstractWidget found = findWidget(child, label);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    // ── Pixel assertions ─────────────────────────────────────────────────────

    private static void assertColor(String what, int expectedRgb, int actualRgb) {
        if (!closeTo(expectedRgb, actualRgb)) {
            throw new AssertionError(String.format("%s: expected #%06X, got #%06X", what, expectedRgb, actualRgb));
        }
    }

    private static void assertSame(String what, int referenceRgb, int actualRgb) {
        if (!closeTo(referenceRgb, actualRgb)) {
            throw new AssertionError(String.format(
                    "%s: expected the un-highlighted reference #%06X, got #%06X", what, referenceRgb, actualRgb));
        }
    }

    private static void assertDifferent(String what, int referenceRgb, int actualRgb) {
        if (closeTo(referenceRgb, actualRgb)) {
            throw new AssertionError(String.format(
                    "%s: pixel is still the un-highlighted reference #%06X", what, referenceRgb));
        }
    }

    private static boolean closeTo(int a, int b) {
        return Math.abs(((a >> 16) & 0xFF) - ((b >> 16) & 0xFF)) <= 2
                && Math.abs(((a >> 8) & 0xFF) - ((b >> 8) & 0xFF)) <= 2
                && Math.abs((a & 0xFF) - (b & 0xFF)) <= 2;
    }

    /** A screenshot plus the GUI-scaled size it was taken at, for sampling in GUI pixels. */
    private record Shot(BufferedImage image, int guiWidth, int guiHeight) {

        static Shot take(ClientGameTestContext context, String name) {
            Path path = context.takeScreenshot(name);
            int[] guiSize = context.computeOnClient(Shot::guiSize);
            try {
                return new Shot(ImageIO.read(path.toFile()), guiSize[0], guiSize[1]);
            } catch (IOException e) {
                throw new UncheckedIOException("Could not read screenshot " + path, e);
            }
        }

        private static int[] guiSize(Minecraft mc) {
            return new int[] {mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight()};
        }

        /** Number of near-white GUI pixels (text glyphs) in the GUI-space box [x0, x1) x [y0, y1). */
        int countWhite(int x0, int y0, int x1, int y1) {
            int count = 0;
            for (int y = y0; y < y1; y++) {
                for (int x = x0; x < x1; x++) {
                    int rgb = guiPixel(x, y);
                    if (((rgb >> 16) & 0xFF) >= 0xF0 && ((rgb >> 8) & 0xFF) >= 0xF0 && (rgb & 0xFF) >= 0xF0) {
                        count++;
                    }
                }
            }
            return count;
        }

        /** RGB at the centre of GUI pixel (x, y). */
        int guiPixel(int x, int y) {
            int px = (int) ((x + 0.5) * image.getWidth() / guiWidth);
            int py = (int) ((y + 0.5) * image.getHeight() / guiHeight);
            return image.getRGB(px, py) & 0x00FFFFFF;
        }
    }
}
