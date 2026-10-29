package com.groid.cinematics.board.client;

import com.groid.cinematics.boss.BossRules;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;

import static com.groid.cinematics.board.client.ForgeFx.*;

/**
 * A note in the corner, on an iron plate in the forge's theme: the boss turning on the left, its title gold (pace), orange (behind), red
 * (a record lost) or, for a kill told to everyone, the boss's tier colour (Mythic shimmering); as wide as its words. A vanilla toast, so it
 * stacks down from the top right like an advancement's.
 */
public class BoardToast implements Toast {
    private static final int H = 32;
    private static final long SHOW = 5000, SHOW_KILL = 4000;
    private final CineNetwork.BoardNote note;

    private final int w;

    BoardToast(CineNetwork.BoardNote note) {
        this.note = note;
        w = Math.max(160, 42 + Math.max(font().width(note.title()), font().width(note.line())));
    }

    @Override
    public int width() {
        return w;
    }

    @Override
    public int height() {
        return H;
    }

    @Override
    public Visibility render(GuiGraphics g, ToastComponent c, long t) {
        boolean kill = note.kind() == CineNetwork.BoardNote.KILL;
        int tier = kill ? tier(note.boss()) : 0;
        int col = kill ? BossRules.COLOR[tier] : note.kind() == CineNetwork.BoardNote.PACE ? 0xFFC21E : note.kind() == CineNetwork.BoardNote.BEHIND ? 0xFF9A4A : 0xFF6E8A;
        plate(g, 0, 0, w, H, PLATE, .97f);
        heatGlow(g, 1, H / 2f, w - 2, H / 2f - 1, net.minecraft.Util.getMillis(), .9f);
        frame(g, 0, 0, w, H, 1, col, 1);
        fill(g, 1, 1, 32, H - 1, SOOT, .8f);                                                           // the boss in a dark recess of its own
        if (!note.boss().isEmpty()) BossModels.draw(g, note.boss(), 2, 2, 28, 28, t / 20f % 360, false);
        if (kill && tier == 5) shimmer(g, note.title(), 34, 6, col, 0xFFFFFF, t / 50f, 1);
        else text(g, note.title(), 34, 6, col, 1);
        text(g, note.line(), 34, 18, ASH, 1);
        return t >= (kill ? SHOW_KILL : SHOW) ? Visibility.HIDE : Visibility.SHOW;
    }

    /** The boss's tier from the boards' data (every boss of tier 1 to 5 is there; minibosses get no toast). */
    private static int tier(String boss) {
        for (var b : BoardClient.data().bosses()) if (b.boss().equals(boss)) return Math.max(1, Math.min(5, b.tier()));
        return 1;
    }
}
