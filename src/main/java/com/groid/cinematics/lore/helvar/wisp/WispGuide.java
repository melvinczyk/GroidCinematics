package com.groid.cinematics.lore.helvar.wisp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * "Wisp, help": the Wisp tells you what it does, in its speech bubble, a few short lines at a time: a quick tour first, then a part of it when you ask ("wisp, help fetching",
 * "help places"). Nothing is written to chat: nobody reads a wall of text, and a Wisp that talks is the point.
 */
final class WispGuide {
    private record Section(String title, String[] keys, String... lines) {}

    private static final String[] TOUR = {
            "Hi! I'm your Wisp. Talk to me out loud or in chat, and start with 'wisp'.",
            "I fetch things, sort and deliver them, heal you, find places and your chests, know the game, and remember you.",
            "Say 'wisp, help' and one of: fetching, favours, places, chests, sorting, giving, knowing, remembering, feelings, bosses, timers, habits, tricks.",
            "Or just ask me anything. If I don't know, I'll say so."};

    private static final Section[] ALL = {
            new Section("Sorting", new String[]{"sort", "sorting", "organise", "organize", "tidy", "inventory"},
                    "'Sort my inventory' tidies your backpack (your hotbar stays as it is). 'Sort this chest' tidies the one you look at, if it's yours."),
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
                    "Cruelty, rudeness and hurting the harmless make me sulk, refuse, go silent. Push me far enough and I stop hiding you from him."),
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
                    "'Put my stuff away' stacks your pack into chests that already hold that item, one kind at a time. 'Undo' reverses it.",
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
