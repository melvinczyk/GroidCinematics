package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * How the Wisp's words are marked up. A command in single quotes ('come back') and anything in « » is a <b>keyword</b>: it is drawn in {@link #KEY}, and in the speech bubble it
 * wiggles. The apostrophes in a word (I'm, what's) are not quotes: an opening quote may not follow a letter, a closing one may not be followed by one.
 */
public final class WispText {
    /** The keyword colour: the bubble draws any text in exactly this colour wiggling. */
    public static final int KEY = 0xFFD54A;
    private static final Pattern MARK = Pattern.compile("(?<![\\p{L}\\p{N}])'(.+?)'(?![\\p{L}\\p{N}])|«(.+?)»");
    private static final Style KEYWORD = Style.EMPTY.withColor(TextColor.fromRgb(KEY));

    private WispText() {}

    /** The text as a component with its keywords coloured (the quotes stay, the « » go). */
    public static MutableComponent style(String text) {
        MutableComponent out = Component.empty();
        Matcher m = MARK.matcher(text);
        int at = 0;
        while (m.find()) {
            if (m.start() > at) out.append(Component.literal(text.substring(at, m.start())));
            out.append(Component.literal(m.group(1) != null ? "'" + m.group(1) + "'" : m.group(2)).withStyle(KEYWORD));
            at = m.end();
        }
        if (at < text.length()) out.append(Component.literal(text.substring(at)));
        return out;
    }

    /** The text with the « » markers removed, for places that cannot colour it. */
    public static String plain(String text) {
        return text.replace("«", "").replace("»", "");
    }

    /** A keyword for a line: «word». */
    public static String k(String word) {
        return "«" + word + "»";
    }
}
