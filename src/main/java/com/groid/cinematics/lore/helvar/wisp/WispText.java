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
 * <p>
 * Things it names are coloured by what they are, and each moves in its own way in the bubble ({@code WispRenderer}): an <b>item</b> hops, a <b>thing</b> or place sways,
 * <b>equipment</b> shimmers, a <b>mob</b> shakes, <b>lore</b> drifts slowly. A line can mark them itself («i:iron», «e:Diamond Sword», «m:Creeper», «t:chest», «l:Helvar»),
 * and any it did not mark is found by its name ({@link #AUTO}), so every old line is coloured without being rewritten.
 */
public final class WispText {
    /** The keyword colour: the bubble draws any text in exactly this colour wiggling. */
    public static final int KEY = 0xFFD54A;
    /** The colour of an item (hops), a thing or place (sways), equipment (shimmers), a mob (shakes), lore (drifts). */
    public static final int ITEM = 0x6BE36B, THING = 0x5FD7FF, EQUIP = 0xFF9A3C, MOB = 0xFF7A8A, LORE = 0xC58BFF;
    private static final Pattern MARK = Pattern.compile("(?<![\\p{L}\\p{N}])'(.+?)'(?![\\p{L}\\p{N}])|«([iteml]):(.+?)»|«(.+?)»");
    private static final Style KEYWORD = Style.EMPTY.withColor(TextColor.fromRgb(KEY));

    private WispText() {}

    private static final String EQUIP_WORDS = "swords?|pickaxes|pickaxe|axes?|shovels?|hoes?|bows?|crossbows?|tridents?|shields?|helmets?|chestplates?|leggings|boots|elytra|armou?r|totems?(?: of undying)?|fishing rods?|flint and steel|shears|spyglass|bucklers?|maces?";
    private static final String MATERIAL = "(?:netherite|diamond|iron|golden|gold|stone|wooden|leather|chainmail|enchanted|epic|mythic|ancient)\\s+";
    private static final String ITEM_WORDS = "iron|diamonds?|gold|coal|emeralds?|redstone|lapis|copper|netherite|ancient debris|obsidian|torch(?:es)?|arrows?|food|bread|steak|apples?|golden apples?|ender pearls?|pearls?|string|bones?|glowstone|quartz|potions?|scrap|ingots?|wheat|carrots?|potatoes|cobblestone|planks|logs?|gunpowder|blaze rods?|books?|tnt|rockets?";
    private static final String THING_WORDS = "chests?|barrels?|furnaces?|anvils?|enchanting tables?|beacons?|portals?|villages?|fortress|bastions?|mansions?|monuments?|strongholds?|ancient cit(?:y|ies)|outposts?|spawners?|graves?|nether|biomes?|caves?|ruins?|temples?|bed";
    private static final String MOB_WORDS = "zombies?|creepers?|skeletons?|spiders?|endermen|enderman|witch(?:es)?|phantoms?|ghasts?|blazes?|piglins?|brutes?|hoglins?|zoglins?|drowned|pillagers?|vindicators?|evokers?|ravagers?|wardens?|withers?|wither skeletons?|slimes?|guardians?|elder guardians?|shulkers?|silverfish|husks?|strays?|vexes|vex|striders?|ender dragon|dragon|soul riders?|riders?|pale riders?|knights?|hounds?|villagers?|golems?|iron golems?|bats?|cows?|sheep|pigs?|wolf|wolves|horses?";
    private static final String LORE_WORDS = "helvar|ignis|azazel|hadean|enforcers?|sanctums?|builders?|titans?|the grown|grown|ledger|undying|warm throne|throne|obliterator|pursuer|treacherous candles?|candles?|aether|twilight|harbinger|leviathan|scylla|maledictus|ur-ghast";
    private static final Pattern AUTO = Pattern.compile("(?<![\\p{L}\\p{N}'_])(?:(?<lore>" + LORE_WORDS + ")|(?<mob>" + MOB_WORDS + ")|(?<equip>(?:" + MATERIAL + ")?(?:" + EQUIP_WORDS + "))|(?<item>" + ITEM_WORDS + ")|(?<thing>" + THING_WORDS + "))(?![\\p{L}\\p{N}_])", Pattern.CASE_INSENSITIVE);

    private static Style of(int rgb) {
        return Style.EMPTY.withColor(TextColor.fromRgb(rgb));
    }

    private static int colorOf(char c) {
        return switch (c) {
            case 'i' -> ITEM;
            case 't' -> THING;
            case 'e' -> EQUIP;
            case 'm' -> MOB;
            default -> LORE;
        };
    }

    /** Plain words: whatever the line did not mark is coloured by what it names. */
    private static void auto(MutableComponent out, String text) {
        Matcher m = AUTO.matcher(text);
        int at = 0;
        while (m.find()) {
            if (m.start() > at) out.append(Component.literal(text.substring(at, m.start())));
            int rgb = m.group("lore") != null ? LORE : m.group("mob") != null ? MOB : m.group("equip") != null ? EQUIP : m.group("item") != null ? ITEM : THING;
            out.append(Component.literal(m.group()).withStyle(of(rgb)));
            at = m.end();
        }
        if (at < text.length()) out.append(Component.literal(text.substring(at)));
    }

    /** The text as a component with its keywords coloured (the quotes stay, the « » go), and what it names coloured by kind. */
    public static MutableComponent style(String text) {
        MutableComponent out = Component.empty();
        Matcher m = MARK.matcher(text);
        int at = 0;
        while (m.find()) {
            if (m.start() > at) auto(out, text.substring(at, m.start()));
            if (m.group(1) != null) out.append(Component.literal("'" + m.group(1) + "'").withStyle(KEYWORD));
            else if (m.group(3) != null) out.append(Component.literal(m.group(3)).withStyle(of(colorOf(m.group(2).charAt(0)))));
            else out.append(Component.literal(m.group(4)).withStyle(KEYWORD));
            at = m.end();
        }
        if (at < text.length()) auto(out, text.substring(at));
        return out;
    }

    /** The text with the « » markers removed, for places that cannot colour it. */
    public static String plain(String text) {
        return text.replaceAll("«[iteml]:(.+?)»", "$1").replace("«", "").replace("»", "");
    }

    /** A keyword for a line: «word». */
    public static String k(String word) {
        return "«" + word + "»";
    }

    /** Marks a name as an item, a thing, equipment, a mob or lore, so it is coloured (and animated) as one. */
    public static String item(String n) {
        return "«i:" + n + "»";
    }

    public static String thing(String n) {
        return "«t:" + n + "»";
    }

    public static String equip(String n) {
        return "«e:" + n + "»";
    }

    public static String mob(String n) {
        return "«m:" + n + "»";
    }

    public static String lore(String n) {
        return "«l:" + n + "»";
    }
}
