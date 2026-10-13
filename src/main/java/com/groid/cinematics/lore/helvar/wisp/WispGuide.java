package com.groid.cinematics.lore.helvar.wisp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * "Wisp, help": the Wisp tells you what it does, in its speech bubble, a few short lines at a time: a quick tour first, then a part of it when you ask ("wisp, help fetching",
 * "help places"). Almost nothing is written to chat: nobody reads a wall of text, and a Wisp that talks is the point. The one exception is a full miniboss or boss list
 * asked for after a count ("which ones?", "list them all"): a bubble would cut it, so {@link WispProgress#list} sends it to chat, one line per rank.
 */
final class WispGuide {
    private record Section(String title, String[] keys, String... lines) {}

    private static final String[] TOUR = {
            "Hi! I'm your Wisp. Talk to me out loud or in chat, and start with 'wisp'.",
            "I fetch things, sort and deliver them, heal you, find places and your chests, know the game, and remember you.",
            "Everything I can do is in your chat now. Say 'wisp, help' and a topic for just that: sorting, fetching, junk, favours, places, chests, giving, sums, knowing, remembering, feelings, bosses, timers, habits, tricks.",
            "Or just ask me anything. If I don't know, I'll say so."};

    private static final Section[] ALL = {
            new Section("Sorting and putting away", new String[]{"sort", "sorting", "organise", "organize", "tidy", "inventory", "stash", "store", "away", "deposit", "chest", "chests"},
                    "'Sort my stuff', 'sort my inventory' or 'put my stuff away': I carry what's in your backpack to your chests. Each thing goes where it lives: the chest that has it already, or the one full of its kind (books with books, gems with gem dust, one mod's things together).",
                    "Your hotbar, gear and food stay with you. 'Undo' within five minutes brings it back. 'Sort this chest' tidies the chest you're looking at."),
            new Section("Putting back and changing your mind", new String[]{"back", "undo", "nevermind", "cancel", "return", "mind", "oops"},
                    "'Put it back' returns what I just fetched to the chest it came from. 'Put my gem dust away' or 'return the iron' stores just that.",
                    "'Wait, nevermind', 'cancel that', 'scratch that': I take back what I just did. A junk entry comes off, a fetch goes back, a put-away comes out, a colour changes back."),
            new Section("Junk", new String[]{"junk", "trash", "garbage", "rubbish"},
                    "'Sticks are junk', 'stop picking up rotten flesh': I drop it and keep it off you. Crouch over it to take it anyway.",
                    "'Get rid of the dirt', 'throw out the seeds': I just drop what you carry, once, and mark nothing. You'll pick it up again.",
                    "'What's my junk', 'sticks aren't junk', 'no more sticks, I want them', 'clear my junk list'. Just say 'junk' and I'll open the screen to pick from."),
            new Section("Sums and numbers", new String[]{"math", "sum", "calculate", "stacks", "coords", "coordinates", "nether", "far", "times", "plus"},
                    "'What's 27 times 64', '20% of 300', 'how many stacks is 300 ender pearls', 'how many blocks is 100 iron'.",
                    "'My nether coords', '800 -1200 in the nether', 'how far is 100 64 -300'."),
            new Section("Several at once", new String[]{"several", "multiple", "then", "and"},
                    "'Sort my stuff and then turn red', 'where is my grave? what time is it': I do them one after another."),
            new Section("Opinions", new String[]{"think", "opinion", "trust", "friends", "like"},
                    "'What do you think of me', 'do you trust me', 'are we friends', 'do you like my base', 'what do you think of Nate'. 'It' means the last thing we talked about."),
            new Section("Giving to friends", new String[]{"give", "giving", "send", "deliver", "friend", "trade", "transfer"},
                    "'Give Nate my diamond sword', 'send 5 iron to Sam': I fly it over and tell them who it's from.",
                    "They have to be in this dimension. If I can't hand it over, it comes back to you."),
            new Section("What I know", new String[]{"know", "knowing", "knowledge", "drop", "drops", "spawn", "spawns", "enchant", "enchantment", "used", "uses", "health", "mob"},
                    "Ask about the game: 'what does a blaze drop', 'what drops ender pearls', 'where do axolotls spawn'.",
                    "Or 'what does mending do', 'what is slime used for', 'how much health does the warden have', 'how do I get netherite'."),
            new Section("Remembering you", new String[]{"remember", "remembering", "memory", "name", "favourite", "favorite", "forget", "me"},
                    "Tell me about you: 'my name is ...', 'my favourite food is ...', 'I love building', 'I have a dog named Rex'.",
                    "'What do you know about me' and 'what's my name' ask what I remember. 'Forget what I told you' and I will."),
            new Section("Feelings", new String[]{"feel", "feelings", "mood", "love", "sad", "friend", "gift", "angry", "upset"},
                    "I notice how you talk to me, and how you treat things. Kindness and gifts (hold out a flower) make me glow.",
                    "Cruelty and rudeness make me sulk and grumble. I still do what you ask, but I'll be short with you. Push me far enough and I stop hiding you from him.",
                    "Say thanks when I do something for you; I notice when you don't. Treats (cookies, sweets, flowers, glow berries) make me happy, once in a while: hand one over, or drop it near me and say 'this is for you'."),
            new Section("Talking to me", new String[]{"talk", "start", "basic", "how", "use", "name"},
                    "Start with my name: 'wisp, ...'. Plain sentences work.",
                    "'Wisp, more' makes me say more. While we're chatting you can drop the name."),
            new Section("Coming and going", new String[]{"come", "go", "leave", "stay", "quiet", "stop", "follow"},
                    "'Come back' calls me. 'Stay' keeps me close, 'leave' sends me off until something's wrong.",
                    "'Talk less' quiets me, 'talk more' undoes it. 'Wisp, stop' halts whatever I'm doing."),
            new Section("Fetching", new String[]{"fetch", "fetching", "get", "grab", "pick", "drops", "loot", "collect", "bring"},
                    "Ask me for things: 'get my sword', 'get 6 diamonds and a nether star'.",
                    "'Collect the drops' sweeps up after a kill. I do that on my own too; 'stop picking up drops' pauses it."),
            new Section("Favours", new String[]{"favour", "favours", "favor", "favors", "heal", "cure", "glow", "light", "speed", "gift", "gifts", "breath", "fall", "emergency", "cooldown"},
                    "Favours: 'glow', 'light the way', 'heal me', 'cure me', 'slow fall', 'water breathing', 'speed'. They rest between uses.",
                    "In real trouble, shout 'WISP!!!' and I'll do what I can. I heal and cure you on my own when you're badly hurt."),
            new Section("Seeing the world", new String[]{"see", "mob", "mobs", "that", "creeper", "around", "nearby", "safe", "danger", "ping", "mark", "players"},
                    "Look at a mob and ask 'what is that'. 'Mark that' makes it glow.",
                    "'Is there a creeper near me', 'what's around me', 'who's nearby' and 'is it safe' scan the area."),
            new Section("Places", new String[]{"place", "places", "village", "structure", "waypoint", "waypoints", "spot", "remember", "find", "where", "locate"},
                    "'Where's a village', or a fortress, a bastion, an ancient city, a mansion, an outpost.",
                    "'Remember this as camp' saves a spot. Then 'take me to camp', 'my waypoints', 'forget camp'."),
            new Section("Chests and your stuff", new String[]{"chest", "chests", "stash", "stuff", "grave", "bed", "home", "death", "storage", "put", "away", "undo", "restock"},
                    "'Take out 64 coal' or 'restock my torches' fetches from your chests. 'Where is my diamond' finds the chest that holds it.",
                    "'Put my stuff away' takes your pack to the chests where each thing belongs. 'Undo' reverses it.",
                    "'Where's my grave' finds where you died, 'where's my bed' leads you home."),
            new Section("You", new String[]{"me", "stats", "health", "armor", "wearing", "hunger", "pack", "inventory", "item", "holding", "day"},
                    "'How am I doing' tells you your health and hunger. 'What am I wearing' and 'how's my armor' check your gear.",
                    "'What is this item' reads what's in your hand. 'How full is my pack' counts free slots. 'Where am I' gives biome and coordinates."),
            new Section("The world", new String[]{"world", "time", "weather", "night", "rain", "heat", "helvar", "attention", "hot"},
                    "'What time is it', 'how long until night', 'will it rain'.",
                    "'How hot am I' tells you how much attention Helvar has on you, and whether a rider may come."),
            new Section("Bosses", new String[]{"boss", "bosses", "next", "left", "progress", "beaten", "defeated", "fight", "hint", "objective", "goal"},
                    "'Who's next' or 'what should I do next' gets you a hint about a boss you haven't beaten. I won't say who or where, only what I've heard.",
                    "'How many bosses have I beaten' counts yours. Ask about one you know for its lore."),
            new Section("Timers and recipes", new String[]{"timer", "timers", "remind", "reminder", "recipe", "recipes", "craft", "make"},
                    "'Remind me in 10 minutes to eat', 'set a timer for 90 seconds', 'cancel my timers'.",
                    "'How do I craft an iron pickaxe' tells you the recipe and what you already have of it."),
            new Section("Lore", new String[]{"lore", "story", "who", "rider", "hound", "host", "tell"},
                    "Ask about Helvar, the rider, the hounds and his court: 'tell me about the rider'.",
                    "I also warn you of danger, comment on fights and crafts, and drop lore hints unprompted."),
            new Section("My habits", new String[]{"habit", "habits", "setting", "settings", "toggle", "off", "on", "colour", "color", "pause", "again"},
                    "'What settings do you have' shows what's switched off. 'Don't heal me', 'stop warning me', 'no more lore hints' switch things off; 'start ... again' turns them back on.",
                    "'Turn red' changes my colour, if I like you enough: cyan, green, red, yellow, orange, black, white or purple."),
            new Section("Tricks", new String[]{"photo", "picture", "trick", "tricks", "dance", "sing", "impression", "show", "selfie", "flip", "fun"},
                    "'Take a picture' makes me count down and your game takes a screenshot of you and me.",
                    "'Do a trick', 'dance', 'sing a song', 'take a bow'. 'Do an impression of Ignis' works for bosses you've beaten."),
            new Section("Extras", new String[]{"extra", "extras", "joke", "chat", "thanks", "never"},
                    "'Tell me a joke', 'who are you', 'how are you'. 'Thanks' goes a long way, and I remember rudeness.",
                    "'Never come back' switches me off for good, so be sure."),
    };

    private WispGuide() {}

    /** Everything it can do, in their chat (the bubble only holds a few lines): one line a topic, the title in colour. */
    static void full(net.minecraft.server.level.ServerPlayer p) {
        p.sendSystemMessage(net.minecraft.network.chat.Component.literal("What your Wisp can do (say 'wisp, ...' or just talk while it's listening):").withStyle(net.minecraft.ChatFormatting.AQUA, net.minecraft.ChatFormatting.BOLD));
        for (Section s : ALL)
            p.sendSystemMessage(net.minecraft.network.chat.Component.literal(s.title + ": ").withStyle(net.minecraft.ChatFormatting.AQUA)
                    .append(net.minecraft.network.chat.Component.literal(String.join(" ", s.lines)).withStyle(net.minecraft.ChatFormatting.GRAY)));
    }

    /** Is this the general tour (no topic named)? Then the whole list goes to chat too. */
    static boolean tour(String text) {
        return talk(text).get(0).equals(TOUR[0]);
    }

    /** What it says for "help": a topic if the words name one or two, else the tour. */
    static List<String> talk(String text) {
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
        List<String> out = new ArrayList<>();
        if (pick.isEmpty() || pick.size() > 2) {
            out.addAll(List.of(TOUR));
            return out;
        }
        for (Section s : pick) out.addAll(List.of(s.lines));
        out.add("Say 'wisp, help' for the short tour.");
        return out;
    }
}
