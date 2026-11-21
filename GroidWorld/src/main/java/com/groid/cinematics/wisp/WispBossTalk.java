package com.groid.cinematics.wisp;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * What the Wisp says about a boss while it is being fought: when the fight begins, at half health, near the end, and at the death. Only what the lore bible says
 * of that boss. Goes through {@link Wisps#remark}, so it is only said when the Wisp is out and willing. Bosses are matched by registry path, specific before general.
 */
final class WispBossTalk {
    private static final Map<String, String[][]> LORE = new LinkedHashMap<>();            // path fragment -> {begin, half, low, death}
    private static final Set<String> SAID = new HashSet<>();                              // player|boss uuid|stage

    private static void put(String key, String[] begin, String[] half, String[] low, String[] death) {
        LORE.put(key, new String[][]{begin, half, low, death});
    }

    static {
        put("helvar",
                new String[]{"Helvar. A knight of the Builders' age who asked Azazel for corruption, because he wanted the power. There's no redemption in him. Don't hope for one.", "Every undead in the world answers to him. He steals souls and seals them into scrolls. Don't let him have yours."},
                new String[]{"He's still a clerk at heart; he keeps a ledger, and everyone he kills goes into it. Don't be an entry.", "He sealed Ignis, he bargained with Scylla, he locked Maledictus in his own prison. All of it to keep what he took."},
                new String[]{"He's failing. He cheated death once; there's nothing left to cheat with.", "Almost. Nothing that comes to him leaves, he says. Prove him wrong."},
                new String[]{"The villain is dead. All those souls he kept: they're free of him now.", "Helvar, gone. The Kept can rest. Finally."}); 
        put("netherman",
                new String[]{"The Divine Chariot. This is Azazel's mind, moved into the Nether. A farce of his true power; his body sleeps under the Overworld, in the Maze.", "Azazel taught the world to condense its power. That's apotheosis, and it overpowered the gods. Keep your guard up."},
                new String[]{"The mask is cracking. He split himself to rule better, and it shows.", "He wanted the height the Grown hold at the root of the world, so he took it."},
                new String[]{"His mind is breaking. The Chariot is only half of him.", "Nearly through. Remember: the body is still asleep in the Maze."},
                new String[]{"The mind is broken. His body still sleeps beneath the Overworld, though.", "The Chariot falls. The True Azazel is still down in the Maze."});
        put("azazel",
                new String[]{"The True Azazel: his body and his mind together. This is the Teacher. The Underzealots worship him down here.", "He arrives asking to be let in, like Cortés to the Papons. Don't let him."},
                new String[]{"He gave the Builders the power to chain gods, and they built him a cult. Look where that went.", "Half of him, and he's still a god. Stay moving."},
                new String[]{"He's wavering. The Teacher is being taught something, for once.", "Keep at him. The apotheosis is slipping."},
                new String[]{"The Teacher is done. His cult will have nothing to kneel to now.", "Azazel, fallen. I didn't think I'd see it."});
        put("hadean",
                new String[]{"The Hadean Enforcer. Ignis's first sword. He held the Fire King's gate nine nights against Helvar's dead, and none passed.", "Helvar couldn't break him, so he kept him: chained in blue fire under a Treacherous Candle, to guard a door no one would open."},
                new String[]{"The swords in this hall are the graves of his legion. The shadow arms are their souls.", "He says 'my king' and 'the clerk'. He won't say their names."},
                new String[]{"He's tiring. Nine nights at the gate, and an age chained after. Still he stands.", "His fire is Ignis's red. It's dimming."},
                new String[]{"The gate held. If you ever see the King, tell him so.", "His legion is let go. The clerk's last hold on him is broken."});
        put("paladin",
                new String[]{"The Possessed Paladin. A Builder warrior, doomed to wander by Helvar's curse. He was Orion, warden of the Collapsed Kingdom.", "Helvar wrote the kingdom's dead into his ledger, and wrote Orion's name beside them. He refused. That's the curse."},
                new String[]{"Two voices fight in him: the curse, cold, and Orion, pushing back. Listen for the man.", "His knights died in the collapse. The Haunted and the Fractured are what they became."},
                new String[]{"The curse is slipping. I think Orion is nearly free.", "Almost. Let him go with the curse, not before."},
                new String[]{"The curse is gone. Only the man is left. Orion, the last faithful knight.", "He's free of the book now. Rest, warden."});
        put("ignis",
                new String[]{"Ignis. The Nether's true ruler. Papon broke him at the door and Helvar sealed him here, with the Monstrosity as the lock.", "His war with Papon was a clash of titans. The Nether always meant to march on the Overworld's Throne."},
                new String[]{"The Treacherous Candles of the Sanctums kept him down. Whoever lit them, they're out now.", "His loyalists wake when he dies. Be ready."},
                new String[]{"He's faltering. A king scarred by Papon, sealed for ages.", "Close. When he falls, his revenants rise."},
                new String[]{"The Fire King is dead. His revenants and berserkers will wake now. Watch your back.", "Ignis, fallen. The Nether won't be quiet for long."});
        put("ashlord",
                new String[]{"The Ashlord. An escapee from the Nether who took over an ancient building. One of Ignis's loyalists, I think.", "He fled the Nether. He's not going back easily."},
                new String[]{"He's burning through his own ash. Keep the pressure on.", "A Nether lord, far from home. And angry about it."},
                new String[]{"He's almost spent.", "One more push."},
                new String[]{"The Ashlord is dust. The building is yours.", "That's an escapee dealt with."});
        put("warlock",
                new String[]{"The Corpse Warlock. Helvar's apprentice at the Bloody Altar. He folds Azazel's cultic knowledge into Helvar's reanimation.", "He's proof the two villains feed each other: Helvar's craft and Azazel's cult."},
                new String[]{"He's still learning. That makes him dangerous in ways even he doesn't know.", "Reanimation. Watch for what he raises."},
                new String[]{"The apprentice is failing. Finish him before he calls something back.", "Nearly there."},
                new String[]{"The apprentice is down. One bridge between the two villains, burned.", "The Warlock won't be raising anyone else."});
        put("maledictus",
                new String[]{"Maledictus. Sealed in the Frosted Prison. He made a deal with Helvar for immortality, and Helvar kept the letter of it: sealed in his own prison.", "He's forgotten his own name. His name is scratched out of every tablet. All he remembers is Helvar."},
                new String[]{"'So cold, so many winters.' That's all that's left of him, besides Helvar.", "Millennia in the cold. Madness is no surprise."},
                new String[]{"He's weakening. Maybe he gets to rest at last.", "Almost done. Be gentle with him, if you can."},
                new String[]{"Immortal, and sealed, and now free. I hope he finds a name.", "The prison's lock is broken. Helvar's kept dead have lost a home."});
        put("ender_dragon",
                new String[]{"The Ender Dragon. A Titan, and the Obliterator's jailer. Kill it and something starts looking for you.", "If it falls, the Obliterator stirs and sends its hound, the Pursuer."},
                new String[]{"It's holding the door shut with its own life. Mind that.", "Titan of the End. Be ready for what comes after."},
                new String[]{"It's nearly done.", "When it falls, the Pursuer comes."},
                new String[]{"The jailer is dead. The Obliterator will be looking for us now.", "The Dragon's gone. The Obliterator knows."});
        put("pursuer",
                new String[]{"The Annihilation Pursuer. The Obliterator's hound, sent when the Dragon fell.", "It's a construct. It doesn't tire. We do."},
                new String[]{"Half. Don't let it close the distance.", "It hunts for something sealed. Keep moving."},
                new String[]{"Nearly there.", "It's failing."},
                new String[]{"The hound is dead. The master is not.", "The Pursuer is down. That only tells the Obliterator it needs to try again."});
        put("annihilation_alpha",
                new String[]{"The Alpha. The Obliterator's biggest hound, sent for the most marked.", "Its eyes charge before they fire. Don't be in the open when they do."},
                new String[]{"Half. Break its line of sight when the eyes light.", "It sweeps after you. Cover stops it, running doesn't."},
                new String[]{"Nearly there.", "It's failing."},
                new String[]{"The Alpha is dead. The master is not.", "The Alpha is down. Get marked again and it will send another."});
        put("obliterator",
                new String[]{"The Obliterator. Tyrant of the End's sea of nothing. Azazel's influence never reached it.", "It's sealed, and the Space Station's machine called it. It re-forms. Don't think it's the last time."},
                new String[]{"It rules nothing, and calls that a kingdom.", "Half. Stay out of the dark."},
                new String[]{"It's coming apart.", "Nearly. Finish it before it re-forms around you."},
                new String[]{"The Obliterator falls back into its nothing. It'll come again.", "Gone. For now."});
        put("monstrosity",
                new String[]{"The Netherite Monstrosity. The Nether's Great Ward, now Ignis's lock.", "It was built to guard. Helvar made it hold a king."},
                new String[]{"It's a lock. Break it and you open something.", "Half. The Burning Arena is not done with us."},
                new String[]{"It's cracking.", "Nearly. Then there's what it was locking."},
                new String[]{"The lock is broken.", "The Monstrosity is down. Whatever it held is stirring."});
        put("immortal",
                new String[]{"The Immortal. The Great Ward of the Overworld.", "It re-forms. A ward isn't built to die."},
                new String[]{"Half. Wards are patient.", "It guards the whole Overworld. Don't underestimate it."},
                new String[]{"It's failing.", "Nearly done."},
                new String[]{"The Ward is down. It'll re-form.", "The Immortal falls. For a while."});
        put("ender_guardian",
                new String[]{"The Ender Guardian. The Builders' Great Ward of the End.", "A sealed singleton. Once gone, it's gone."},
                new String[]{"Half. It guards what the Dragon holds.", "The Builders built it to last."},
                new String[]{"Almost.", "It's cracking."},
                new String[]{"The Great Ward of the End is gone for good.", "It won't return."});
        put("harbinger",
                new String[]{"The Harbinger. A mechanical Wither: the Builders' unstable prototype.", "They tried to copy the Wither and made this."},
                new String[]{"Half. It was never stable.", "Prototype or not, it hits hard."},
                new String[]{"It's coming apart at the seams.", "Nearly there."},
                new String[]{"The prototype is scrap.", "The Builders' mistake is dead."});
        put("roaring",
                new String[]{"The Roaring Knight. The Overworld's first Ward, gone mad, sealed in the Dark World by a Builder blade.", "He wasn't always like this."},
                new String[]{"Half. Madness doesn't tire.", "He guarded the Overworld once."},
                new String[]{"He's wavering.", "Almost."},
                new String[]{"The first Ward is at rest.", "He's down. I hope it's quiet now."});
        put("leviathan",
                new String[]{"The Leviathan. Titan of the Abyss. Scylla sealed it, with Helvar's help, and paid with her soul.", "Its influence still reaches the surface. Cornelia felt it."},
                new String[]{"Half. It's been sealed so long.", "Its death frees the reef's Coral Golems."},
                new String[]{"It's failing.", "Almost."},
                new String[]{"The Abyss is open. The reef's Coral Golems are free.", "The Titan of the sea is down."});
        put("scylla",
                new String[]{"Scylla. The ocean's neutral guardian. She sealed the Leviathan, and her soul belongs to Helvar for it.", "She's not our enemy. She's owed something."},
                new String[]{"Half. She guards the sea.", "Her soul was the price."},
                new String[]{"She's fading.", "Almost."},
                new String[]{"The guardian of the ocean is gone. Her soul was Helvar's all along.", "Scylla is down."});
        put("cornelia",
                new String[]{"Captain Cornelia. The Leviathan's influence took her. She sailed her crew to take the Acropolis from Scylla, and failed.", "Her logbooks are in the Ice Maze, where the Deep is bound."},
                new String[]{"Half. She was a captain once.", "Her crew's logbooks tell the story."},
                new String[]{"She's done.", "Almost."},
                new String[]{"Cornelia is down, in the Ice Maze where the Deep is bound.", "The captain's last voyage is over."});
        put("chaos_spawner",
                new String[]{"The Chaos Spawner. Once an ordinary Builder spawner for gathering resources. Azazel cursed it so their resources would crumble.", "A tool turned on its makers."},
                new String[]{"Half. It spawns what Azazel taught it to.", "It's cursed."},
                new String[]{"It's cracking.", "Almost."},
                new String[]{"The curse is broken, or near enough.", "The spawner is silent."});
        put("grave_construct",
                new String[]{"The Grave Construct. A bastardized attempt at the Wither.", "Another of the Builders' failures."},
                new String[]{"Half. It was never right.", "Stay clear of its arms."},
                new String[]{"It's falling apart.", "Almost."},
                new String[]{"The failed Wither is down.", "That's one less bad copy."});
        put("pharaoh",
                new String[]{"The Cursed Pharaoh. He took the desert, worships the Remnant, and raised the bone mobs.", "He serves a Titan of the dry earth."},
                new String[]{"Half. Watch for his bone servants.", "Titan worship makes him bold."},
                new String[]{"He's wavering.", "Almost."},
                new String[]{"The Pharaoh is dust. The desert is quieter.", "His bone mobs will follow him."});
        put("remnant",
                new String[]{"The Ancient Remnant. Titan of the dry earth. The Pharaoh worships it.", "A sealed singleton. Once gone, it stays gone."},
                new String[]{"Half. It's older than the desert.", "Titans don't tire."},
                new String[]{"It's cracking.", "Almost."},
                new String[]{"The Remnant is down. The Pharaoh has lost his god.", "A Titan, fallen."});
        put("ur_ghast",
                new String[]{"The Ur-Ghast. The Grown's gatekeeper of the Nether.", "It regrows. This isn't the last of it."},
                new String[]{"Half. It guards the gate.", "Watch the fireballs."},
                new String[]{"It's failing.", "Almost."},
                new String[]{"The gatekeeper falls. It'll grow back.", "Ur-Ghast down."});
        put("urghast", LORE.get("ur_ghast")[0], LORE.get("ur_ghast")[1], LORE.get("ur_ghast")[2], LORE.get("ur_ghast")[3]);
    }

    private WispBossTalk() {}

    /** A player in a fight cannot read a paragraph: each line is cut to its first sentence. */
    private static String[] brief(String[] lines) {
        String[] out = new String[lines.length];
        for (int i = 0; i < lines.length; i++) {
            String s = lines[i];
            int d = s.indexOf(". ");
            out[i] = d > 0 ? s.substring(0, d + 1) : s;
        }
        return out;
    }

    private static String[][] find(LivingEntity e) {
        var key = ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
        if (key == null) return null;
        String path = key.getPath().toLowerCase(Locale.ROOT);
        for (var en : LORE.entrySet()) if (path.contains(en.getKey())) return en.getValue();
        return null;
    }

    private static void say(ServerPlayer p, LivingEntity boss, int stage) {
        String[][] l = find(boss);
        if (l == null || !SAID.add(p.getUUID() + "|" + boss.getUUID() + "|" + stage)) return;
        Wisps.remark(p, 1.0, stage == 0 ? 10 : 20, brief(l[stage]));
    }

    /** The player has hit, or been hit by, this boss: the first time, the fight begins; then half and low health. */
    static void hit(ServerPlayer p, LivingEntity boss) {
        if (boss.getMaxHealth() <= 0) return;
        float f = boss.getHealth() / boss.getMaxHealth();
        say(p, boss, 0);
        if (f <= 0.5F) say(p, boss, 1);
        if (f <= 0.2F) say(p, boss, 2);
        String n = p.getGameProfile().getName();
        if (f <= 0.1F && SAID.add(p.getUUID() + "|" + boss.getUUID() + "|pep"))
            Wisps.remark(p, 1.0, 3, "COME ON " + n + "! ALMOST THERE!", "ONE MORE, " + n + "! FINISH IT!", "YOU'VE GOT IT, " + n + "! GO GO GO!");
        else if (p.getHealth() < p.getMaxHealth() * 0.3F && p.serverLevel().getGameTime() - PEP.getOrDefault(p.getUUID(), -9999L) > 20 * 20) {
            PEP.put(p.getUUID(), p.serverLevel().getGameTime());
            Wisps.remark(p, 1.0, 3, "HANG ON, " + n + "! You can do this!", "DON'T YOU DARE, " + n + "! Heal up!", "COME ON " + n + "! Stay up!");
        }
    }

    private static final Map<UUID, Long> PEP = new java.util.HashMap<>();

    /** It has died. */
    static boolean death(ServerPlayer p, LivingEntity boss) {
        String[][] l = find(boss);
        if (l == null) return false;
        SAID.removeIf(s -> s.contains("|" + boss.getUUID() + "|"));
        Wisps.remark(p, 1.0, 20, brief(l[3]));
        return true;
    }

    static void forget(UUID player) {
        SAID.removeIf(s -> s.startsWith(player + "|"));
    }
}
