package net.saderlane.pixeltrance.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class ClientSubliminals {

    // Wave variables so I don't kms
    private static final double WAVE_SPEED = 4.0;
    private static final double WAVE_STEP = 0.6;
    private static final double WAVE_AMP = 2.0;
    private static final int WAVE_TRIGGER = 50;

    // Subliminal variables
    private static int TICKS_LEFT = 0;
    private static float TRANSPARENCY = 0;
    private static final String[] SUBLIMINALS = {
            "SLEEP",
            "DROP",
            "DEEPER",
            "FALL"
    };
    private static String CURRENT_SUBLIMINAL = SUBLIMINALS[0];


    // Updates a subliminal from the generic list if passed a tick event
    public static void tick(boolean visible, RandomSource random) {
        // Only re-roll the word while it's invisible, so it stays locked once it starts fading in
            // And when there are still ticks left in current one
        if (TRANSPARENCY == 0f && TICKS_LEFT <= 0) {
            CURRENT_SUBLIMINAL = SUBLIMINALS[random.nextInt(SUBLIMINALS.length)];
        }

        if (TICKS_LEFT > 0) {
            TICKS_LEFT--;
        }

        //intelliJ is bitching about parameter reassignment so fix it later
        boolean shouldShow = (visible || TICKS_LEFT > 0);

        TRANSPARENCY = Mth.approach(TRANSPARENCY, shouldShow ? 1f : 0f, 0.05f);

    }

    // Renders a configured subliminal
    public static void show(String text, int durationTicks) {
        CURRENT_SUBLIMINAL = text;
        TICKS_LEFT = durationTicks;
    }



    public static void renderSubliminalText(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        float trance = ClientHypnoCache.getTrance();

        String subliminal = CURRENT_SUBLIMINAL; // Chosen in the tick, not per frame

        Font font = Minecraft.getInstance().font;

        if (TRANSPARENCY < 0.02f) return;

        int x = guiGraphics.guiWidth() / 2 - font.width(subliminal) / 2; // Start half the text's width left of center
        int y = guiGraphics.guiHeight() / 2;

        double waveStrength = Math.clamp((trance - WAVE_TRIGGER) / 40.0, 0.0, 1.0);

        int color = FastColor.ARGB32.color((int) (TRANSPARENCY * 255), 170, 0, 255);

        double time = System.nanoTime() / 1_000_000_000.0; // Seconds


        for (int i = 0; i < subliminal.length(); i++) {
            String letter = String.valueOf(subliminal.charAt(i));
            int letterY = y; // Fresh copy per letter so offsets don't stack

            if (waveStrength > 0.0) {
                double phase = time * WAVE_SPEED + i * WAVE_STEP;
                letterY += (int) Math.round(Math.sin(phase) * WAVE_AMP * waveStrength);
            }

            guiGraphics.drawString(font, letter, x, letterY, color);

            x += font.width(letter);
        }

    }

    public static void clear() {
        TRANSPARENCY = 0;
        TICKS_LEFT = 0;
    }
}
