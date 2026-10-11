package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * "Wisp, help": the whole list of what it does, written to the player's chat (the speech bubble holds a few lines; a guide does not fit). Sections can be asked for alone:
 * "wisp, help with chests". Commands in single quotes are coloured as keywords.
 */
final class WispGuide {
    private record Section(String title, String[] keys, String body) {}

    private static final Section[] ALL = {
            new Section("Talking to me", new String[]{"talk", "start", "basic", "how", "use", "name"},
                    "Type in chat and start with my name: 'wisp, ...'. Plain sentences work, no exact wording needed. 'Wisp, more' makes me say more about my last answer. If I'm out and you're already chatting, you can drop the name. 'Wisp, help <topic>' shows just one part of this list (come, fetch, favours, chests, bosses, place, stats, timers, lore, habits, extras)."),
            new Section("Coming and going", new String[]{"come", "go", "leave", "stay", "quiet", "stop", "follow"},
                    "'come back' calls me. 'stay' or 'follow me' keeps me close. 'leave' or 'give me space' sends me off until something is wrong. 'shut up', 'only emergencies' or 'talk less' quiets me; 'talk more' undoes it. 'Wisp, stop' halts whatever I'm doing, even if I'm inside you."),
            new Section("Fetching", new String[]{"fetch", "get", "grab", "pick", "drops", "loot", "collect", "bring"},
                    "'get my sword', 'collect the drops', 'get 6 diamonds, a nether star and a netherite helmet'. I pick up drops after a kill on my own too. 'stop picking up drops' pauses that and 'start picking up again' undoes it. The item I'm carrying floats beside me."),
            new Section("Favours", new String[]{"favour", "favor", "heal", "cure", "glow", "light", "speed", "gift", "breath", "fall", "emergency", "cooldown"},
                    "'glow', 'light the way', 'heal me', 'cure me', 'slow fall', 'water breathing', 'speed'. They rest between uses ('what are your cooldowns'). If you're in real trouble, shout 'WISP!!!' and I'll do what I can. I also heal and cure you on my own when you're badly hurt."),
            new Section("Seeing the world", new String[]{"see", "mob", "that", "creeper", "around", "nearby", "safe", "danger", "ping", "mark", "players"},
                    "Look at a mob and ask 'what is that'. 'Mark that' makes it glow for you. 'Is there a creeper near me', 'what's around me', 'who's nearby' and 'is it safe' scan the area."),
            new Section("Places", new String[]{"place", "village", "structure", "waypoint", "spot", "remember", "find", "where", "locate"},
                    "'where's a village' (also ruined portal, fortress, bastion, ancient city, ocean monument, woodland mansion, pillager outpost). 'remember this as camp' saves a spot; then 'where is camp', 'take me to camp', 'my waypoints', 'forget camp'."),
            new Section("Chests and your stuff", new String[]{"chest", "stash", "stuff", "grave", "bed", "home", "death", "storage", "put", "away", "undo"},
                    "'take out 64 coal' or 'restock my torches' (up to a full stack) fetches it from your chests. 'where is my diamond' leads you to your chest that holds it, 'what's in this chest' looks inside. 'put my stuff away' quick-stacks your pack into your own chests that already hold that item: one kind of item at a time (coal, then wheat, then diamonds...), never your gear or food, and 'undo' reverses it. 'where's my grave' / 'where did I die' finds your death spot, 'where's my bed' leads you home."),
            new Section("You", new String[]{"me", "stats", "health", "armor", "wearing", "hunger", "pack", "inventory", "item", "holding", "day"},
                    "'how am I doing' (health and hunger), 'what am I wearing', 'how's my armor' or any stat by name, 'where am I' (biome, coordinates, dimension, direction). 'how full is my pack' counts your free slots, 'what is this item' reads the one in your hand (its enchantments, durability and stats), and 'what day is it' tells you how long you've been at this."),
            new Section("The world", new String[]{"world", "time", "weather", "night", "rain", "heat", "helvar", "attention", "hot"},
                    "'what time is it', 'how long until night', 'will it rain'. 'how hot am I' tells you how much attention Helvar has on you and whether a rider may come."),
            new Section("Bosses and what's next", new String[]{"boss", "bosses", "next", "left", "progress", "beaten", "defeated", "fight", "hint", "objective", "goal"},
                    "'who's next', 'what should I do next' or 'what's left' get you a hint about a boss you haven't felled yet. I won't say who or where, only what I've heard. 'how many bosses have I beaten' counts yours. Ask about one you know ('tell me about the rider') for lore."),
            new Section("Timers and recipes", new String[]{"timer", "remind", "reminder", "recipe", "craft", "make"},
                    "'remind me in 10 minutes to eat', 'set a timer for 90 seconds', 'what timers do I have', 'cancel my timers'. 'how do I craft an iron pickaxe' tells you the recipe and what you already have of it."),
            new Section("Lore", new String[]{"lore", "story", "who", "rider", "hound", "host", "tell"},
                    "Ask about Helvar, the rider, the hounds, the host and the rest of his court: 'tell me about the rider', 'what do you know about Helvar'. I also warn you of danger, comment on fights and crafts, and drop lore hints unprompted."),
            new Section("My habits", new String[]{"habit", "setting", "settings", "toggle", "off", "on", "colour", "color", "pause", "again"},
                    "'what settings do you have' shows what's switched off. 'don't heal me', 'stop warning me', 'no more lore hints', 'stop commenting', 'no idle chatter' switch things off; say 'start ...' or '... again' to turn them back on. If you leave something off for long, I'll ask whether you want it back. 'turn red' changes my colour (cyan, green, red, yellow, orange, black, white, purple) if I like you enough."),
            new Section("Show-off", new String[]{"photo", "picture", "trick", "dance", "sing", "impression", "show", "selfie", "flip", "fun"},
                    "'take a picture' makes me count down and your game takes a screenshot with you and me in it (HUD hidden, in your screenshots folder). 'do a trick' (or 'do a flip', 'dance', 'sing a song', 'take a bow', 'wave hello', 'do fireworks', 'do a spin'). 'do an impression of Ignis' (Helvar, Scylla, Maledictus, Azazel, the Obliterator) is me quoting them badly, but only the ones you've beaten."),
            new Section("Extras", new String[]{"extra", "joke", "chat", "thanks", "never"},
                    "'tell me a joke', 'who are you', 'how are you', and 'thanks' goes a long way. Be rude and I remember it. 'never come back' switches me off for good, so be sure."),
    };

    private WispGuide() {}

    /** Writes the guide (or the sections the text asks for) to the player's chat. True if it was a single section. */
    static boolean send(ServerPlayer p, String text) {
        List<String> toks = WispTalk.tokens(text);
        List<Section> pick = new ArrayList<>();
        for (Section s : ALL) {
            boolean hit = false;
            for (String t : toks) {
                if (t.equals("help") || t.equals("wisp") || t.length() < 3) continue;
                for (String k : s.keys) hit |= k.equals(t.toLowerCase(Locale.ROOT));
            }
            if (hit && !s.title.equals("Talking to me")) pick.add(s);
        }
        boolean one = !pick.isEmpty() && pick.size() <= 2;
        if (!one) pick = List.of(ALL);
        p.sendSystemMessage(Component.literal("== What your Wisp can do ==").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
        for (Section s : pick) {
            p.sendSystemMessage(Component.literal(s.title).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD).append(Component.literal("  ").withStyle(ChatFormatting.RESET)).append(WispText.style(s.body).withStyle(ChatFormatting.WHITE)));
        }
        if (one) p.sendSystemMessage(Component.literal("('wisp, help' shows everything)").withStyle(ChatFormatting.GRAY));
        return one;
    }
}
