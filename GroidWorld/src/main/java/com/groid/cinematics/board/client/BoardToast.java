package com.groid.cinematics.board.client;

import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;

import static com.groid.cinematics.board.client.SpaceFx.*;

/** A rivalry note in the corner, in the projector's space theme: the boss turning on the left, a gold (pace) or red (behind, lost) title; as wide as its words. */
public class BoardToast implements Toast {
    private static final int H = 32;
    private static final long SHOW = 5000;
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
        int col = note.kind() == CineNetwork.BoardNote.PACE ? 0xFFC21E : note.kind() == CineNetwork.BoardNote.BEHIND ? 0xFF9A4A : 0xFF6E8A;
        fill(g, 0, 0, w, H, 0x120D29, .96f);
        frame(g, 0, 0, w, H, 1, col, 1);
        if (!note.boss().isEmpty()) BossModels.draw(g, note.boss(), 2, 2, 28, 28, t / 20f % 360, false);
        text(g, note.title(), 34, 6, col, 1);
        text(g, note.line(), 34, 18, 0xDDDDDD, 1);
        return t >= SHOW ? Visibility.HIDE : Visibility.SHOW;
    }
}
