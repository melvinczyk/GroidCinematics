package com.groid.cinematics.wisp;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.helvar.army.Fetching;
import com.groid.cinematics.helvar.army.HostDirector;
import com.groid.cinematics.helvar.army.HostEntities;
import com.groid.cinematics.helvar.army.SoulRiders;
import com.groid.cinematics.helvar.army.Units;
import com.groid.cine.scene.SceneManager;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The Wisp's comings, its help and its voice. A wisp is a small light the ledger never wrote down (it means to stay that way, so it is on the
 * player's side: a little buddy against Helvar, with a dry sense of humour). {@link #warn} raises one beside a player when something of his stirs
 * (a host musters or marches in, a camp, a Soul Rider (and near), an envoy, their own clone, a hunt of hounds, their heat climbing) and says so in a
 * speech bubble. It also <b>helps</b>: it <i>marks</i> the Standard-Bearer, Binder, Clerk, Drummer and Withered Beast when one is near
 * ({@link #scout}), spares a <i>spark</i> of Regeneration when the player is nearly dead in a fight, leads them back to their <i>grave</i>, senses
 * what is around them (creepers behind, drowning, worn gear, hunger, unlooted chests and spawners) and answers questions
 * ({@link WispMind}). It is rationed: each kind has its own cooldown, the small remarks share a global gap, and it speaks idly only now and then.
 *
 * <p><b>It keeps to its player's wishes</b> ({@link Mood}). A player who has said nothing gets it for a short while when something is up and a friendly
 * visit now and then ({@link #visit}); one who clicks it and talks to it gets <i>fond</i>: it stays longer, chats, and visits twice as often; one who
 * sneak-clicks it away gets <i>quiet</i>: from then on it comes only for something urgent ({@link Kind#urgent}), says it and leaves, and the first time it
 * comes it says how to have it stay. "Turn off" stops it altogether; calling it by name brings it back. Players use words in chat, not commands (the {@code /wisp} commands are for admins).
 */
public final class Wisps {
    /** How it behaves toward one player. */
    public enum Mood {
        /** Has not said either way: warns, visits now and then, stays a short while. */
        NORMAL,
        /** Likes it: stays longer, chats, visits more, nudges about small things too. */
        FOND,
        /** Sent it away: only something urgent brings it, and it leaves as soon as it has said so. */
        QUIET,
        /** "Turn off" (or an admin's {@code /wisp off}): it does not come at all until called by name. */
        OFF
    }

    /**
     * What it reacts to. {@code critical}: said whatever else it said lately; {@code summons}: raises a wisp if none is with the player (a player who is
     * fond of it gets it for any kind); {@code cool}: seconds before it says this kind again; {@code urgent}: worth coming for even to a player who sent it away.
     */
    public enum Kind {
        MUSTER(true, true, 45, true), HOST(true, true, 90, true), RIDER(true, true, 60, true), RIDERNEAR(true, true, 150, true), ENVOY(true, true, 60, true), CLONE(true, true, 60, true),
        WARM(false, true, 600, false), HOT(true, true, 300, false), CAMP(true, true, 120, false), HOUNDS(true, true, 90, true), DEATH(true, true, 5, false),
        STANDARD(false, true, 600, false), BINDER(false, true, 600, false), CLERK(false, true, 600, false), DRUMMER(false, true, 600, false), BEAST(false, true, 600, false),
        SPARK(true, true, 360, true), AIR(true, true, 40, true), CREEPER(true, true, 20, true),
        BRAND(true, true, 40, true), WELL(true, true, 25, true), ABSORB(true, true, 240, true), RIDERDOWN(true, true, 60, true),
        GRAVETIME(true, true, 120, true), WARDEN(true, true, 60, true), GHAST(true, true, 45, true),
        PALE(true, true, 20, true), PALENEAR(true, true, 120, true), PALEHEAT(true, true, 600, false),
        EYE(true, true, 150, true), EYESEEN(true, true, 60, true), KING(true, true, 300, false), HERALD(true, true, 60, false), HERALDREAD(true, true, 30, false), HERALDBROKE(true, true, 30, false), HERALDDONE(true, true, 60, false),
        HUNT_WATCHER(true, true, 90, true), HUNT_SCANNED(true, true, 30, true), HUNT_PURSUER(true, true, 60, true), HUNT_CROSSING(true, true, 60, true), HUNT_LANCE(true, true, 90, true), HUNT_DRONE(true, true, 90, true),
        HUNT_ALPHA(true, true, 60, true), HUNT_GONE(true, true, 30, false), HUNT_FELLED(true, true, 30, false), HUNT_EASED(false, false, 20, false);

        final boolean critical, summons, urgent;
        final int cool;

        Kind(boolean critical, boolean summons, int cool, boolean urgent) {
            this.critical = critical;
            this.summons = summons;
            this.cool = cool;
            this.urgent = urgent;
        }
    }

    private static final String MET = "GroidWispMet", CD = "GroidWispCd_", OFF = "GroidWispOff", MOOD = "GroidWispMood", BOND = "GroidWispBond", NEXT = "GroidWispNext",
            TAUGHT = "GroidWispTaught", HINTS = "GroidWispHints", GAP = "GroidWispGap", AWAY = "GroidWispAway", REMARK = "GroidWispRemark";
    private static final int GAP_TICKS = 20 * 25, FOND_AFTER = 3;
    private static final Map<UUID, UUID> LIVE = new HashMap<>();           // player -> their wisp
    /** Where, when (overworld game time) and to what a player last died; kept on the player so it survives restarts. */
    record Grave(ResourceKey<Level> dim, BlockPos at, long time, String cause) {}
    private static final String GRAVE = "GroidWispGrave";
    private static final Map<UUID, Long> GUIDE = new HashMap<>();          // player -> when to point at their grave

    /** For the odd line that has no entity to ask for randomness. */
    static final RandomSource RNG = RandomSource.create();

    private Wisps() {}

    // ---------------------------------------------------------------- lines (short; it is a bubble)

    private static final String[] GREET = {
            "I'm a wisp. Helvar never wrote me down. Click me to talk; say 'wisp, ...' in chat. Sneak-click to send me off."};

    private static String[] pool(Kind k) {
        return switch (k) {
            case MUSTER -> new String[]{
                    "Drums, to the %s. Someone is throwing a war.",
                    "Horns to the %s. His army is up and walking.",
                    "His host musters %s of here. Pack a lunch. And swords.",
                    "Boots on the road, %s of here. A lot of them. Wear something thick.",
                    "Hear that? That's a war, %s of you. Coming this way."};
            case HOST -> new String[]{
                    "Company! Find the one with the big banner.",
                    "Shields in front, archers behind. Classic. Go for the banner.",
                    "That's a lot of dead guys. Ignore the front rank and find the Standard.",
                    "That's a column. Don't fight the whole thing: cut the head off. The banner.",
                    "They march in step. Break the step. Break the Standard."};
            case STANDARD -> new String[]{
                    "There! The Standard-Bearer. Drop him and the host loses heart.",
                    "Banner-boy's right there. I've marked him. You're welcome."};
            case BINDER -> new String[]{
                    "A Binder! Hit it while it reads and the scroll tears.",
                    "Binder. Paper cuts are very effective on those."};
            case CLERK -> new String[]{
                    "The Clerk! Break its line of sight or it writes you in.",
                    "That's the Clerk. Don't let it finish your name."};
            case DRUMMER -> new String[]{
                    "The drummer keeps them brave. Make him stop.",
                    "Drummer. Not a fan of the music, honestly."};
            case BEAST -> new String[]{
                    "That's a big one. Watch for the slam!",
                    "Withered Beast. Stay out of its ring."};
            case RIDER -> new String[]{
                    "Something's riding for you. The ground just went cold.",
                    "A Soul Rider. Fell the horse, then mind the knight.",
                    "It hunts you and only you. I'll try to look supportive.",
                    "Hoofbeats. Far off. Heading for you and nobody else. Keep moving.",
                    "It's got your scent. It will find you, wherever you go. So be ready when it does."};
            case PALE -> new String[]{
                    "THAT'S not a Soul Rider. That's a Pale Rider. Helvar's best. Get ready, and keep moving.",
                    "The sky just went dark. That's him: the Pale Rider. It's coming for you, and only you.",
                    "Pale Rider. Bigger, meaner, and it brings hounds. Find open ground and don't ever stand still.",
                    "The ash is falling and the ground's shaking. Something pale is coming. I'd run, but it rides faster."};
            case PALENEAR -> new String[]{
                    "The Pale Rider's close! Mind the lances, mind the rings, and mind the hounds!",
                    "It's here! Pale Rider! Don't stand still, don't run straight!",
                    "I can see it through the ash. Eyes up! Keep moving!"};
            case PALEHEAT -> new String[]{
                    "You're burning too bright. Past this, he won't send a rider. He'll send the Pale one. Ease off.",
                    "Your heat is very high. The next thing he sends won't be an ordinary Soul Rider. Stop killing his, or get ready."};
            case RIDERNEAR -> new String[]{
                    "It's close! Keep moving, and mind the lances.",
                    "The rider's near. Eyes up!",
                    "Hear the hooves? Closer. Pick your ground.",
                    "Any second now. Find open ground and keep moving."};
            case ENVOY -> new String[]{
                    "Something's climbing out of the ground. Move!",
                    "An envoy! Cut its echoes down and its ward breaks.",
                    "Don't stand on the seal. Seals are bad for you."};
            case CLONE -> new String[]{
                    "That's you. Wearing your stuff. Rude.",
                    "He read your name out. Strike the copy down and it's yours again."};
            case WARM -> new String[]{
                    "You're getting warm. He keeps count, you know.",
                    "Easy on his soldiers. He notices."};
            case HOT -> new String[]{
                    "He's noticed you. Someone's coming.",
                    "You're burning bright to him. Sleep with one eye open."};
            case CAMP -> new String[]{
                    "He's planted a standard. The ground is going wrong.",
                    "A camp! Banners first, then the Standard. Don't fight on his ground."};
            case HUNT_WATCHER -> new String[]{
                    "An Eye, %s of you. It sees you. Break its line, now.",
                    "Watcher %s! Get out of its sight or smash it.",
                    "That Eye is looking at you from the %s. Hide!"};
            case HUNT_SCANNED -> new String[]{
                    "It marked you. They are coming for you now.",
                    "Scanned. Too many and something hunts you. Smash the Eyes to wear it down.",
                    "The Eye saw. Be ready, a Pursuer is on its way."};
            case HUNT_PURSUER -> new String[]{
                    "A Pursuer! Out of a rift, close by. It won't stop.",
                    "Here it comes. It has your trail.",
                    "Pursuer! Fight it or run, it follows."};
            case HUNT_CROSSING -> new String[]{
                    "It knows where you went. Another is coming through.",
                    "Crossing worlds won't lose it. It's following.",
                    "A rift is opening here. It followed you through."};
            case HUNT_LANCE -> new String[]{
                    "A Sky Lance! Keep out of its line when it charges.",
                    "That pylon is aiming at you. Watch the green line, then move.",
                    "Lance %s... it fires after the line shows. Sidestep!"};
            case HUNT_ALPHA -> new String[]{
                    "That one is bigger. The Alpha. It won't stop for anything.",
                    "The Alpha is coming. Kill Eyes, get the Mark down, or fight it on your ground.",
                    "Its biggest hound. Don't let it bite you, it takes you apart."};
            case HUNT_GONE -> new String[]{
                    "It lost your scent. It's gone, for now.",
                    "The hound went back. Keep the Mark down."};
            case HUNT_FELLED -> new String[]{
                    "You killed it! The Hunt is off you. Your Mark is gone.",
                    "It's down, and the Mark with it. Stay out of the Eyes' sight."};
            case HUNT_EASED -> new String[]{
                    "One less Eye on you.",
                    "That's the Mark down a little.",
                    "Good, it sees you less now."};
            case HUNT_DRONE -> new String[]{
                    "A Seeker is tagging you. Smash it or they find you faster.",
                    "Little Eye circling you! Kill it before its scan marks you.",
                    "A Seeker drone. Take it down."};
            case HOUNDS -> new String[]{
                    "Hounds! They have your scent. Put your back to a wall.",
                    "Something's running. Lots of feet. Find a wall."};
            case DEATH -> new String[]{
                    "Welcome back. Your things are %s. I'd hurry.",
                    "Ouch. Your stuff is %s. I kept an eye on it."};
            case SPARK -> new String[]{
                    "Hold still. Have a spark. Don't tell anyone I can do that.",
                    "You look terrible. Here, a spark.",
                    "Whoa, whoa. Take this. Then be careful.",
                    "You're nearly out. Have a bit of me."};
            case BRAND -> new String[]{"A BRAND! Stagger it, hit it from the side, before it bursts!", "It marked you! Break its guard, quick!"};
            case WELL -> new String[]{"The ground's pulling! Get out of the ring, or jump when it bursts!", "A well! Run OUT, don't fight it!"};
            case ABSORB -> new String[]{"Your golden hearts are gone. It burns them off. Don't lean on them, it won't let you.", "No absorption near him. It all goes. Fight with what you've got."};
            case RIDERDOWN -> new String[]{"The horse is down! The knight's up, and he's worse on foot. Watch his feet.", "He's off the horse. Now he's angry. Stay out of the ring."};
            case AIR -> new String[]{};
            case CREEPER -> new String[]{};
            case GRAVETIME -> new String[]{"Your things are about to vanish. They're %s. Run.", "A minute left on your stuff. It's %s. Go!", "Clock's ticking on your gear: %s. Hurry."};
            case WARDEN -> new String[]{"WARDEN. Don't move. Sneak. Don't make a sound.", "Something huge is listening. Sneak, and back away slowly.", "It's a Warden! Quiet! Sneak! Go around!"};
            case EYE -> new String[]{
                    "HE'S WATCHING, HE'S LOOKING FOR YOU!!!",
                    "HE'S WATCHING, HE'S LOOKING FOR YOU!!!",
                    "THE EYE IS OPEN! HE'S WATCHING, HE'S LOOKING FOR YOU!!!"};
            case EYESEEN -> new String[]{
                    "HE SEES YOU! GET UNDER COVER!!!",
                    "HE'S LOOKING AT YOU! HIDE, NOW!!!",
                    "HE FOUND YOU! GET UNDER A ROOF!!!"};
            case KING -> new String[]{
                    "The whole Nether just shook! That's not Ignis, the Sanctums still hold him. I think the Enforcer's last word got somewhere: 'tell the King the gate held.'",
                    "Ash everywhere, the ground trembling, red pulsing in the sky. Ignis isn't awake. It's only a sign that something down here heard the gate held. Don't panic. Panic a little.",
                    "That shaking? The King stirring in his sleep, not waking. The gate held, and someone told him. Stay calm. Watch your footing."};
            case HERALD -> new String[]{
                    "A Herald is walking into the village! It'll read an Edict at the bell. Kill it before it finishes, or the host marches on them tomorrow night.",
                    "That's a Herald. When it finishes reading, the village is on his list. Stop it first!"};
            case HERALDREAD -> new String[]{
                    "It's reading. 'The drums will be beaten at dusk and the column will walk until it finds a village.' Stop it before it finishes!",
                    "Listen: 'What it takes, it keeps. What it loses, I will write again.' That's an Edict. Cut the Herald down, now!"};
            case HERALDBROKE -> new String[]{
                    "You broke the reading! No march, no drums. It dropped the Edict: pick it up, it's worth a read.",
                    "Nice! The Herald's down and the Edict's cancelled. It left the page behind."};
            case HERALDDONE -> new String[]{
                    "It finished the Edict. That village is on the host's list. Tomorrow at dusk, the drums.",
                    "The reading's done. They'll march on that village tomorrow night. Get ready, or get them out."};
            case GHAST -> new String[]{"A ghast has seen you! Get behind something!", "Fireball incoming! Hit it back or hide!", "Ghast! Cover! Now!"};
        };
    }

    static final String[] IDLE = {
            "I don't have hands. It's a lifestyle choice.",
            "Zombies never say sorry. Have you noticed?",
            "I'd tell you a ghost joke, but you'd see right through it.",
            "Stay unwritten.",
            "If a skeleton says it's fine, it isn't.",
            "I tried to count your torches. No fingers, though.",
            "You're doing great. Statistically, someone has to be.",
            "Fun fact: I'm mostly glow.",
            "Is it just me, or is it spooky out here?",
            "I like it better up here than in the Nether. Quieter.",
            "Do you ever wonder who places the first torch in a cave? Me neither. I just float.",
            "I've been thinking. It's mostly 'glow'. Sometimes 'glow, but sideways'.",
            "Sometimes I hum. You can't hear it. It's a very quiet hum.",
            "I tried to pick up a flower once. It went right through me. We don't talk about it.",
            "If you fall, I'll say something comforting. Probably 'whoops'.",
            "I know what the ledger thinks of you. It's mostly doodles.",
            "Somewhere there's a creeper practising its hiss. Be ready.",
            "I counted the stars. Lost track at three.",
            "You walk faster than I float. It's fine. I have all night.",
            "Nobody ever asks the wisp how its day was. ...It was fine, thanks.",
            "Ghosts get a bad rap. We're mostly just misunderstood. And see-through.",
            "I wonder what's in your pockets. No, I mean it. I can't look. Rules.",
            "Be nice to the villagers. They hum at me when I pass.",
            "I'm not scared. I'm... aware of things.",
            "Another day, another soul not written down. Wonderful.",
            "Quiet night. I don't trust it.",
            "I'd wave, but I'd need an arm. And a wave.",
            "They say you should never whistle in the dark. I hum. Different thing.",
            "I once glowed so bright a zombie said 'ow'. A career highlight.",
            "Try not to die. It's a lot of paperwork, and I'd miss you.",
            "I'd offer you a hand but I'd need one. Offering moral support instead.",
            "Do torches ever get lonely? Asking for a friend. Who is a torch.",
            "Sometimes I count your footsteps. We're at... a lot.",
            "If you hear humming, that's me. If you hear groaning, that's not.",
            "I keep telling myself I'm brave. Out loud. In a whisper.",
            "Okay, hypothetically: what if a zombie just wanted a hug?",
            "You know, you smell like adventure. Which is mostly dirt.",
            "I'm not saying I'm your guardian light. I'm saying I'm a light, and I'm near you.",
            "Did you know you can't hear me sigh? It's very freeing.",
            "Is it just me, or are the cows judging us?",
            "I looked at the moon for an hour once. It looked back. Awkward.",
            "A good friend is one who lights your way. A great one lights the zombies up too.",
            "Shall we go somewhere? Anywhere. I'm not picky. I'm a light.",
            "If I had a coin for every time you walked into lava, I'd still have no pockets.",
            "Hey. Hydrate. And eat. And maybe look behind you.",
            "Funny how the quiet ones are always the loudest when they blow up.",
            "I wish I could taste cake. Just once. For science."};

    private static final String[] BYE = {"I'll be around.", "Say 'wisp' if you need me.", "Stay unwritten.", "Don't get entered without me.", "Bye for now.", "Shout if it gets bad.", "Back to the quiet."};

    /** What it said idly to each player lately (line -> when, ms): so it does not say the same thing twice within {@link #FRESH_MS}. */
    private static final Map<UUID, Map<String, Long>> SAID = new HashMap<>();
    private static final long FRESH_MS = 45 * 60 * 1000;

    /** A remark for a quiet moment, one it has not made to them lately: about where they are, who and what is around, what they are doing, else a quip. */
    public static String idle(RandomSource r, Player p) {
        Map<String, Long> said = SAID.computeIfAbsent(p.getUUID(), k -> new HashMap<>());
        long nowMs = System.currentTimeMillis();
        said.values().removeIf(t -> nowMs - t > FRESH_MS);
        String line = null;
        for (int i = 0; i < 10; i++) {
            String c = idleOnce(r, p);
            if (c == null || said.containsKey(c)) continue;
            line = c;
            break;
        }
        if (line == null) {                                                                   // everything it thought of was said lately: a quip it has not used
            java.util.List<String> fresh = new java.util.ArrayList<>();
            for (String q : IDLE) if (!said.containsKey(q)) fresh.add(q);
            line = fresh.isEmpty() ? IDLE[r.nextInt(IDLE.length)] : fresh.get(r.nextInt(fresh.size()));
        }
        said.put(line, nowMs);
        return line;
    }

    private static String idleOnce(RandomSource r, Player p) {
        if (p instanceof ServerPlayer sp) {                                                  // how it feels about them colours what it says
            String m = WispFeelings.idleMood(sp, sp.serverLevel().getGameTime(), r);
            if (m != null) return m;
        }
        if (p instanceof ServerPlayer sp && r.nextInt(7) == 0 && !WispBrain.paused(sp, WispBrain.LORE, sp.serverLevel().getGameTime())) {   // now and then, a little lore it has earned
            String w = WispLoreGate.whisper(sp, r);
            if (w != null) return w;
        }
        if (p.level() instanceof ServerLevel sl && r.nextInt(3) == 0) {                      // where they are: the dimension's own remarks
            String d = WispKnow.idle(sl, r);
            if (d != null) return d;
        }
        String o = r.nextInt(3) != 0 ? observation(r, p) : null;
        if (o == null && r.nextBoolean()) o = company(r, p);
        return o != null ? o : IDLE[r.nextInt(IDLE.length)];
    }

    /** Who and what is about (one cheap look, 20 blocks): other players and their wisps, villagers, pets, animals, the dead. Null if nothing worth a word. */
    static String company(RandomSource r, Player p) {
        if (!(p.level() instanceof ServerLevel l)) return null;
        java.util.List<String> o = new java.util.ArrayList<>();
        int hostile = 0, animals = 0, villagers = 0;
        String pet = null, friend = null;
        boolean golem = false;
        for (var e : l.getEntities(p, p.getBoundingBox().inflate(20), e -> e.isAlive())) {
            if (e instanceof Wisp) continue;
            else if (e instanceof ServerPlayer op) friend = op.getGameProfile().getName();
            else if (e instanceof net.minecraft.world.entity.TamableAnimal t && t.isTame() && p.getUUID().equals(t.getOwnerUUID())) pet = t.hasCustomName() ? t.getCustomName().getString() : t.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT);
            else if (e instanceof net.minecraft.world.entity.npc.AbstractVillager) villagers++;
            else if (e instanceof net.minecraft.world.entity.animal.IronGolem) golem = true;
            else if (e instanceof net.minecraft.world.entity.monster.Enemy) hostile++;
            else if (e instanceof net.minecraft.world.entity.animal.Animal) animals++;
        }
        if (friend != null && p instanceof ServerPlayer sp && r.nextBoolean()) {
            ServerPlayer fp = l.getServer().getPlayerList().getPlayerByName(friend);
            String heard = fp == null ? null : WispHeart.aboutNear(sp, fp);                                       // what their wisp has said of them
            if (heard != null) o.add(heard);
        }
        if (friend != null) o.add(pick(r, "Oh, " + friend + "'s here. Say hi. I'll glow politely.", friend + " is close. Two of you, one of me. I like these odds.", "Is " + friend + " following us, or are we following " + friend + "?",
                "Hi, " + friend + ". I'm the good-looking light."));
        if (pet != null) o.add(pick(r, "Your " + pet + " is here. Best one in the world, don't tell it I said so.", "Hello, " + pet + ". I'd pat you, but, you know. No hands.", "Your " + pet + " keeps an eye on you. Good. Two eyes, plus my glow."));
        if (villagers >= 3) o.add(pick(r, "Villagers. " + villagers + " of them. All humming at once.", "A village. Watch the trades, they drive a hard bargain for people with no arms.", "So many villagers. If one says 'hrm' at me again I'll flicker."));
        if (golem) o.add("An iron golem. I respect anyone that holds flowers and punches zombies into orbit.");
        if (hostile >= 4) o.add(pick(r, hostile + " of the dead about. Want me to light them up? Ask 'what's around'.", "It's crowded with things that want you dead. " + hostile + ", if I'm counting right.",
                "Lot of monsters around. Keep your back to a wall. I'll keep my glow on them."));
        else if (hostile > 0 && r.nextBoolean()) o.add(pick(r, "Something's moving out there. Keep an eye open.", "I can hear one of them shuffling about. Just the one, I think."));
        if (animals >= 6 && hostile == 0) o.add(pick(r, "Lots of animals around. Peaceful. I don't trust peaceful, but I'll allow it.", "Look at all these creatures. None of them want to kill you. Refreshing.", "A whole herd. Dinner, or friends? Your call."));
        BlockPos at = p.blockPosition();
        if (l.getBlockState(at.below()).is(net.minecraft.world.level.block.Blocks.SAND) && l.isDay()) o.add("Sand underfoot. Somewhere a cactus is waiting for you.");
        if (p.isInWater()) o.add(pick(r, "Swimming. I'll stay up here, being dry and smug.", "Mind your air. I'm watching the bubbles."));
        if (p.isInLava() || l.getBlockState(at.below()).is(net.minecraft.world.level.block.Blocks.LAVA)) o.add("LAVA. Out. Now. Please.");
        if (p.experienceLevel >= 30) o.add(pick(r, "Level " + p.experienceLevel + ". Time to enchant something, before a creeper spends it for you.", "You're glowing green with experience. Spend it before you lose it."));
        return o.isEmpty() ? null : o.get(r.nextInt(o.size()));
    }

    static String pick(RandomSource r, String... lines) {
        return lines[r.nextInt(lines.length)];
    }

    /** Something true about the player's surroundings or what they are doing (cheap: no searching), or null. Several things may be true; one is picked at random. */
    static String observation(RandomSource r, Player p) {
        if (p.getHealth() < p.getMaxHealth() * 0.5F) return pick(r, "You look a bit peaky. Eat something?", "That's a lot of red off your health bar. Careful.");
        java.util.List<String> o = new java.util.ArrayList<>();
        Level l = p.level();
        if (p.getFoodData().getFoodLevel() <= 8) o.add(pick(r, "Your stomach is louder than the zombies.", "You could eat. I can hear it from here."));
        net.minecraft.world.item.Item hand = p.getMainHandItem().getItem();
        String held = hand == net.minecraft.world.item.Items.AIR ? "" : net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(hand) == null ? "" : net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(hand).getPath();
        if (held.isEmpty()) o.add(pick(r, "Bare hands. Bold.", "Nothing in your hand. I'd feel safer if there were."));
        else if (held.endsWith("_pickaxe")) o.add(pick(r, "Digging again. Mind the lava.", "I like the sound of a pickaxe. Mostly because it means we're not dead."));
        else if (held.endsWith("_sword") || held.endsWith("_axe")) o.add(pick(r, "Sword out. I'll stay behind you. Glowing.", "A weapon in hand. Very reassuring. For me."));
        else if (held.equals("fishing_rod")) o.add("Fishing. The one hobby where waiting is winning.");
        else if (held.equals("torch") || held.equals("soul_torch") || held.equals("lantern")) o.add("Ah, a rival light. I'm better.");
        else if (held.equals("compass") || held.equals("map") || held.equals("filled_map")) o.add("Lost? I could point. In vague directions.");
        else if (held.equals("bow") || held.equals("crossbow")) o.add("A bow. Good. Skeletons hate being out-ranged.");
        int worn = 0;
        boolean netherite = false;
        for (net.minecraft.world.item.ItemStack st : p.getArmorSlots()) if (!st.isEmpty()) {
            worn++;
            var k = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(st.getItem());
            netherite |= k != null && k.getPath().startsWith("netherite");
        }
        if (worn == 0 && !p.isCreative()) o.add(pick(r, "No armour at all. Bold. Or forgetful.", "You know there's armour for that, right?"));
        else if (netherite) o.add("Netherite. Shiny. I'm shinier.");
        int free = 0;
        for (net.minecraft.world.item.ItemStack st : p.getInventory().items) if (st.isEmpty()) free++;
        if (free <= 2 && !p.isCreative()) o.add(pick(r, "Your pockets are nearly full. I'd carry some, but I have none.", "Inventory's nearly full. Time for a chest?"));
        if (p.isPassenger()) o.add("A mount! I'd join you but I have nothing to sit with.");
        if (p.isCrouching()) o.add("Sneaking. Who from?");
        else if (p.isSprinting()) o.add("Where's the fire? Is there fire? I can't smell.");
        if (l.dimension() == Level.NETHER) {
            o.add(pick(r, "Hot in here. Even for a light.", "The Nether. Everything here is either on fire or about to be.", "Don't dig down. I mean it.", "I'd say it's cosy. It isn't."));
            return o.get(r.nextInt(o.size()));
        }
        if (l.dimension() != Level.OVERWORLD) return o.isEmpty() ? null : o.get(r.nextInt(o.size()));
        if (p.getY() < 0) o.add("Deepslate. Quiet, and a long way from the sun.");
        else if (p.getY() > 150) o.add("Up high. Nice view. A lot of wind for something that can't feel it.");
        if (l.isThundering()) o.add("Thunder. Remember: be less tall.");
        else if (l.isRaining() && l.canSeeSky(p.blockPosition())) o.add("Rain. The torches don't like it, and neither do I.");
        long t = l.getDayTime() % 24000;
        if (t > 12000 && t < 13500) o.add("Dusk. The good light's going.");
        else if (t >= 13500 && t < 22500) o.add(pick(r, "Nice night for it. Any night is, when you're a light.", "The moon's up. So are the dead, usually."));
        else if (t >= 22500 || t < 1000) o.add("Dawn. The dead are getting their coats. I mean, leaving.");
        if (l.getMaxLocalRawBrightness(p.blockPosition()) < 5 && !l.canSeeSky(p.blockPosition())) o.add(pick(r, "It's very dark here. A torch wouldn't kill you.", "Dark. Spawn-friendly dark. Light it up?"));
        var key = l.getBiome(p.blockPosition()).unwrapKey();
        if (key.isPresent()) {
            String b = key.get().location().getPath();
            for (String[] e : BIOME_LINES) if (b.contains(e[0])) {
                o.add(e[1]);
                break;
            }
        }
        int heat = SoulRiders.heatOf(p), need = Math.max(1, CineConfig.RIDER_MIN_HEAT.get());
        if (heat * 2 >= need) o.add("He's keeping count of you. Fewer of his, if you can spare them.");
        return o.isEmpty() ? null : o.get(r.nextInt(o.size()));
    }

    private static final String[][] BIOME_LINES = {
            {"swamp", "Swamps. Everything squelches and half of it watches."}, {"desert", "Sand. Lots of it. I can't feel my glow."}, {"jungle", "Jungle. Loud for a place so full of leaves."},
            {"snow", "Cold out. I'd shiver, if I had anything to shiver with."}, {"frozen", "Everything's frozen. Even the skeletons look chilly."}, {"ocean", "Wide water. I don't swim, I hover. Differently."},
            {"dark_forest", "Dark forest. Mushrooms bigger than your house. Watch the mansions."}, {"mushroom", "Mushroom island. No hostiles, and I do not trust it."}, {"cherry", "Pretty here. Don't tell the zombies."},
            {"mountain", "Mountains. Good view, and very little cover."}, {"peak", "Mountains. Good view, and very little cover."}, {"plains", "Plains. Flat, quiet, and nowhere to hide."}, {"meadow", "Meadow. Nice. Suspiciously nice."}};

    public static String goodbye(RandomSource r) {
        return BYE[r.nextInt(BYE.length)];
    }

    /**
     * What it says as it leaves. A player who has not yet learned how to keep it (a click) or send it off (a sneak-click) hears that, a few times at most.
     * Null for none (a brief visit ends without ceremony).
     */
    static String goodbye(Wisp w, Player p) {
        if (w.brief()) return null;
        CompoundTag d = p.getPersistentData();
        if (!d.getBoolean(TAUGHT) && !w.engaged() && d.getInt(HINTS) < 3) {
            d.putInt(HINTS, d.getInt(HINTS) + 1);
            return "Click me if you want me to stay. Sneak-click and I'll only come when it's urgent.";
        }
        return goodbye(w.getRandom());
    }

    // ---------------------------------------------------------------- how it feels about its player

    public static Mood mood(Player p) {
        CompoundTag d = p.getPersistentData();
        if (d.getBoolean(OFF)) return Mood.OFF;
        int m = d.getInt(MOOD);
        return m == 1 ? Mood.FOND : m == 2 ? Mood.QUIET : Mood.NORMAL;
    }

    public static void setMood(Player p, Mood m) {
        CompoundTag d = p.getPersistentData();
        d.putBoolean(OFF, m == Mood.OFF);
        if (m == Mood.OFF) return;
        d.putInt(MOOD, m == Mood.FOND ? 1 : m == Mood.QUIET ? 2 : 0);
        if (m == Mood.QUIET) d.putInt(BOND, 0);
    }

    /**
     * Sent off ("leave", "go away", "see ya"): it keeps out of their way until something of Helvar's makes it come ({@link #warn}), they give it a command or call it back.
     * {@code until}: game time it may come by on its own again ({@link Long#MAX_VALUE}: not until then). Their mood is left as it was.
     */
    static void setAway(Player p, long until) {
        p.getPersistentData().putLong(AWAY, until);
    }

    static boolean away(Player p, long now) {
        return now < p.getPersistentData().getLong(AWAY);
    }

    static void back(Player p) {
        p.getPersistentData().remove(AWAY);
    }

    /** How long it stays after it last spoke, for a player who feels this way about it. */
    static int stayTicks(Mood m) {
        int base = 20 * CineConfig.WISP_STAY.get();
        return m == Mood.FOND ? base : m == Mood.QUIET ? 20 * 6 : base * 2 / 5;
    }

    /**
     * The player did something to it on purpose (a click, a word). It stays the while, and listens for what they say next. A player who talks to it
     * while it is quiet has changed their mind: it is normal again. The third visit in which they engage it makes it fond.
     * Returns a line to say about that, or null.
     */
    static String engage(Wisp w, ServerPlayer p, boolean spoke) {
        CompoundTag d = p.getPersistentData();
        d.putBoolean(TAUGHT, true);
        Mood m = mood(p);
        w.engage(Math.max(20 * 60, stayTicks(m == Mood.FOND ? Mood.FOND : Mood.NORMAL)));
        String line = null;
        if (m == Mood.QUIET && spoke) {
            setMood(p, Mood.NORMAL);
            d.putInt(BOND, 1);
            w.markEngaged();
            return "Oh. You want me around? Alright. I'll drop in now and then.";
        }
        if (!w.engaged()) {
            w.markEngaged();
            int bond = Math.min(30, d.getInt(BOND) + 1);
            d.putInt(BOND, bond);
            if (m == Mood.NORMAL && bond >= FOND_AFTER) {
                setMood(p, Mood.FOND);
                line = "I like this. I'll stay longer when I come, and I'll come by more. Tell me if that's too much.";
            }
        }
        if (mood(p) == Mood.FOND) w.setChatty(2);
        return line;
    }

    /** Clicked: it shows their heat, and it stays and listens. */
    public static void clicked(Wisp w, ServerPlayer p) {
        if (WispMoods.gift(w, p)) return;                                                  // held out to it: a gift
        back(p);
        String extra = engage(w, p, false);
        readout(w, p);
        if (extra != null) w.tell(extra, false);
    }

    /** Sneak-clicked: it goes, and from then on only comes for something urgent. */
    public static void dismissed(Wisp w, ServerPlayer p) {
        boolean was = mood(p) == Mood.QUIET;
        setMood(p, Mood.QUIET);
        setAway(p, Long.MAX_VALUE);
        w.dismiss(was ? pick(w.getRandom(), "Alright.", "Mm. Okay.", "Going.") : "Understood. I'll only come for real trouble. Click me then and I'll stay.");
    }

    // ---------------------------------------------------------------- comings

    /** Raises (or reuses) {@code p}'s wisp and gives it this warning. {@code fmt}: the words to put in (a compass point, a distance). */
    public static boolean warn(ServerPlayer p, Kind kind, Object... fmt) {
        return warn(p, kind, null, fmt);
    }

    /** As {@link #warn(ServerPlayer, Kind, Object...)}; {@code mark} is the mob it points out (it glows for a few seconds). False if it kept quiet. */
    public static boolean warn(ServerPlayer p, Kind kind, Mob mark, Object... fmt) {
        if (!CineConfig.WISP.get() || p.isSpectator() || !p.isAlive() || !(p.level() instanceof ServerLevel level)) return false;
        if (level.dimension() != Level.OVERWORLD && level.dimension() != Level.NETHER && !(level.dimension() == Level.END && kind.name().startsWith("HUNT_"))) return false;
        CompoundTag data = p.getPersistentData();
        long now = level.getGameTime();
        Mood mood = mood(p);
        if (mood == Mood.OFF || (mood == Mood.QUIET && !kind.urgent) || now < data.getLong(CD + kind.name())) return false;
        if (!kind.urgent && away(p, now)) return false;                     // sent away: only real danger brings it
        if (!kind.critical && now < data.getLong(GAP)) return false;
        boolean away = away(p, now);
        Wisp w = existing(level, p);
        if (w == null) {
            if (!kind.summons && (mood != Mood.FOND || away)) return false;
            w = create(level, p, mood == Mood.QUIET, kind.urgent);
            if (w == null) return false;
        }
        if (!kind.urgent) back(p);                                          // a danger call says its line and goes: they still wanted it away
        data.putLong(CD + kind.name(), now + 20L * kind.cool);
        data.putLong(GAP, now + GAP_TICKS);
        String[] pool = pool(kind);
        String text = pool[level.random.nextInt(pool.length)];
        if (text.contains("%s")) text = String.format(text, fmt.length > 0 ? fmt[0] : "somewhere");
        if (kind == Kind.EYE || kind == Kind.EYESEEN) {                    // the Eye: it hangs back, shaking, so the whole line can be read
            w.alarmScared(brief(text));
        } else if (kind.urgent) w.alarm(brief(text));                              // danger: in front of their face, one short line in red
        else {
            w.tell(text, false);
            String coda = WispFeelings.warnCoda(WispFeelings.tier(p, now), level.random);
            if (coda != null) w.tell(coda, false);
        }
        meet(w, p);
        if (!kind.urgent) w.stay(stayTicks(mood));                         // a danger call says its line and goes
        if (mark != null && mark.isAlive()) WispBosses.highlight(p, mark, 200);
        if (kind == Kind.SPARK) {
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1, true, true));
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1.0, p.getZ(), 5, 0.4, 0.7, 0.4, 0.02);
                    }
        return true;
    }

    /** A warning cut to what must be read at once: its first sentence, and "!" for urgency. */
    static String brief(String text) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("^(.+?[.!?])(?:\\s|$)").matcher(text.trim());
        String first = m.find() ? m.group(1) : text.trim();
        if (first.length() < 14 && text.length() > first.length() + 1) {                // "Creeper!" alone says enough; "Oh." does not
            java.util.regex.Matcher m2 = java.util.regex.Pattern.compile("^(.+?[.!?].+?[.!?])(?:\\s|$)").matcher(text.trim());
            if (m2.find() && m2.group(1).length() <= 60) first = m2.group(1);
        }
        return first.endsWith(".") ? first.substring(0, first.length() - 1) + "!" : first;
    }

    /** The first time they meet it says what it is (after whatever brought it). */
    private static void meet(Wisp w, ServerPlayer p) {
        if (p.getPersistentData().getBoolean(MET)) return;
        p.getPersistentData().putBoolean(MET, true);
        for (String g : GREET) w.tell(g, false);
    }

    /** {@code /wisp}: a wisp beside {@code p}, whatever its mood (they asked for it); a player who had sent it away has changed their mind. */
    public static boolean call(ServerPlayer p) {
        if (!(p.level() instanceof ServerLevel level)) return false;
        Mood was = mood(p);
        back(p);
        if (was == Mood.OFF || was == Mood.QUIET) setMood(p, Mood.NORMAL);
        Wisp w = existing(level, p);
        if (w != null) {
            engage(w, p, true);
            return true;
        }
        w = create(level, p, false, true);
        if (w == null) return false;
        if (!p.getPersistentData().getBoolean(MET)) meet(w, p);
        else w.tell(WispFeelings.back(p, level.getGameTime(), was == Mood.FOND, level.random), false);
        return true;
    }

    /** The wisp with {@code p}, raised if need be (they called it by name, or are talking to it). */
    static Wisp attend(ServerPlayer p) {
        if (!(p.level() instanceof ServerLevel level)) return null;
        back(p);
        Wisp w = existing(level, p);
        if (w != null) return w;
        w = create(level, p, false, true);
        if (w != null) meet(w, p);
        return w;
    }

    /** A wisp in a blink, for a player it is helping or who called it (a reflex, a return): no ceremony. */
    static Wisp summonQuick(ServerLevel level, ServerPlayer p) {
        Wisp w = existing(level, p);
        return w != null ? w : create(level, p, false, true);
    }

    static Wisp existing(ServerLevel level, ServerPlayer p) {
        UUID id = LIVE.get(p.getUUID());
        if (id != null && level.getEntity(id) instanceof Wisp w && w.isAlive() && !w.leaving() && p.getUUID().equals(w.owner())) return w;
        // not the one we kept track of (it was lost over a dimension change or a reload): any that is theirs and out
        for (Wisp w : level.getEntitiesOfClass(Wisp.class, p.getBoundingBox().inflate(96), w -> w.isAlive() && !w.leaving() && !w.isExtra() && p.getUUID().equals(w.owner()))) {
            LIVE.put(p.getUUID(), w.getUUID());
            return w;
        }
        return null;
    }

    /** One wisp to a player: if there are ever two (it was raised twice, or one outlived a trip through a portal), the extra goes. */
    private static void sweep(ServerLevel level, ServerPlayer p) {
        Wisp keep = existing(level, p);
        if (keep == null) return;
        for (Wisp w : level.getEntitiesOfClass(Wisp.class, p.getBoundingBox().inflate(128), w -> w != keep && w.isAlive() && !w.isExtra() && p.getUUID().equals(w.owner()))) w.discard();
    }

    /** Test: another wisp for {@code p}, beside the first (not the one the game keeps for them). */
    static Wisp extra(ServerPlayer p) {
        if (!(p.level() instanceof ServerLevel level)) return null;
        Wisp w = HostEntities.WISP.get().create(level);
        if (w == null) return null;
        var at = Wisp.spot(p, 0).add(0, 0.5, 1.2);
        w.moveTo(at.x, at.y, at.z, p.getYRot(), 0);
        w.setOwner(p, stayTicks(Mood.FOND));
        w.markExtra();
        level.addFreshEntity(w);
        return w;
    }

    /** {@code brief}: it only says its one thing and goes (a player who sent it away). */
    private static Wisp create(ServerLevel level, ServerPlayer p, boolean brief) {
        return create(level, p, brief, false);
    }

    /** {@code rush}: it is called, so it comes in a blink (a visit it makes on its own gathers slowly, as a light would). */
    private static Wisp create(ServerLevel level, ServerPlayer p, boolean brief, boolean rush) {
        if (level.dimension().equals(com.groid.cinematics.memory.MemoryRealm.DIM)) return null;                 // no wisp in a memory
        Wisp w = HostEntities.WISP.get().create(level);
        if (w == null) return null;
        if (rush) w.rush();
        var at = Wisp.spot(p, 0);
        w.moveTo(at.x, at.y, at.z, p.getYRot(), 0);
        Mood mood = mood(p);
        w.setBrief(brief);
        w.setColor(WispColor.of(p));
        w.setOwner(p, stayTicks(brief ? Mood.QUIET : mood == Mood.OFF ? Mood.NORMAL : mood));
        if (mood == Mood.FOND) w.setChatty(2);
        level.addFreshEntity(w);
        LIVE.put(p.getUUID(), w.getUUID());
        return w;
    }

    // ---------------------------------------------------------------- what it notices

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 5 != 2 || !CineConfig.WISP.get() || !CineConfig.ENABLED.get()) return;
        int tc = e.getServer().getTickCount();
        boolean slow = tc % 20 == 7;                                              // the reflexes and returns run four times a second; the rest once
        if (slow) {
                        WispGifts.tick(e.getServer());
            for (ServerLevel l : e.getServer().getAllLevels()) WispSort.tick(l);
            for (ServerPlayer tp : e.getServer().getPlayerList().getPlayers()) if (tp.isAlive() && tp.level() instanceof ServerLevel tl) WispHelp.timers(tl, tp);
        }
        WispBrain.returns(e.getServer());
        WispMoods.catches(e.getServer());
        WispMind.drain(e.getServer());
        for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) {
            if (p.isSpectator() || !p.isAlive() || !(p.level() instanceof ServerLevel level)) continue;
            if (level.dimension().equals(com.groid.cinematics.memory.MemoryRealm.DIM)) {
                if (slow) for (Wisp w : level.getEntitiesOfClass(Wisp.class, p.getBoundingBox().inflate(128), w -> p.getUUID().equals(w.owner()))) w.discard();
                continue;
            }
            Mood mood = mood(p);
            if (mood == Mood.OFF) continue;
            long now = level.getGameTime();
            if (CineConfig.WISP_SENSES.get()) WispBrain.reflex(level, p, now);
            if (!slow) continue;
            Long guide = GUIDE.get(p.getUUID());
            if (guide != null && now >= guide) {
                GUIDE.remove(p.getUUID());
                Grave g = grave(p);
                String where = g == null ? null : where(p, g.dim(), g.at());
                if (where != null) warn(p, Kind.DEATH, where);
            }
            if (tc % 100 == 7) sweep(level, p);
            if (CineConfig.WISP_SENSES.get()) WispBattle.tick(level, p);
            if (CineConfig.WISP_SENSES.get()) WispWounds.buffs(level, p);
            if (CineConfig.WISP_SENSES.get()) urgentSenses(level, p);
            if (CineConfig.WISP_SENSES.get()) {
                WispBrain.chores(level, p, now);
                WispBrain.graveClock(level, p);
            }
            if (tc % 40 == 7) {
                scout(level, p);
                vitals(level, p);
                if (CineConfig.WISP_SENSES.get() && tc % 80 == 7) WispHelp.nudges(level, p);
                WispReactions.tick(level, p);
                WispMoods.tick(level, p);
                WispDirector.tick(level, p);
                if (now % 6000 < 40 && existing(level, p) != null) WispFeelings.company(p, now);
                if (mood != Mood.QUIET) {
                    visit(level, p, mood);
                }
            }
        }
    }

    /** Things that are happening this second: a creeper hissing behind them, no air. */
    private static void urgentSenses(ServerLevel level, ServerPlayer p) {
        if (p.isCreative() || WispBrain.paused(p, WispBrain.WARN, level.getGameTime())) return;
        if (!level.getEntitiesOfClass(net.minecraft.world.entity.monster.warden.Warden.class, p.getBoundingBox().inflate(22), wd -> wd.isAlive() && wd.getTarget() != null).isEmpty()) {
            warn(p, Kind.WARDEN);
            return;
        }
    }

    /** Not in the middle of something: nobody hunting them, no scene, no host, no Fetching, not hurt lately. */
    private static boolean busy(ServerLevel level, ServerPlayer p) {
        if (p.isSleeping() || p.isFallFlying() || p.isUnderWater() || SceneManager.watching(p) || p.tickCount - p.getLastHurtByMobTimestamp() < 200) return true;
        if (Fetching.active(level.getServer()) || HostDirector.active(level.getServer(), p) != null || SoulRiders.active(level, p) != null) return true;
        return !level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(16), m -> m instanceof Enemy && m.isAlive() && m.getTarget() == p).isEmpty();
    }

    /**
     * A friendly visit: now and then (every {@code wispVisitMinutes}, twice as often for a player who likes it) when nothing is wrong, it drops by and says
     * one thing about where they are or what they are doing; a player who likes it gets a couple more. Never for a player who sent it away.
     */
    private static void visit(ServerLevel level, ServerPlayer p, Mood mood) {
        int mins = CineConfig.WISP_VISIT.get();
        if (mins <= 0) return;
        CompoundTag d = p.getPersistentData();
        long now = level.getGameTime();
        if (!d.contains(NEXT)) {
            d.putLong(NEXT, now + 20L * 60 * 4);                                   // the first, a few minutes into their play
            return;
        }
        if (mood != Mood.FOND) return;                                             // only a player who likes it gets visits
        if (now < d.getLong(NEXT) || existing(level, p) != null || away(p, now) || busy(level, p) || WispFeelings.regard(p, now) <= -50) return;      // hurt or worse: no friendly visits
        double every = mins * 60.0 * 20.0 * (mood == Mood.FOND ? 0.5 : 1.0);
        d.putLong(NEXT, now + (long) (every * (0.8 + level.random.nextDouble() * 0.7)));
        Wisp w = create(level, p, false);
        if (w == null) return;
        d.putLong(GAP, now + GAP_TICKS);
        if (!d.getBoolean(MET)) {
            meet(w, p);
            return;
        }
        String o = observation(level.random, p);
        w.tell(o != null ? o : IDLE[level.random.nextInt(IDLE.length)], false);
        w.stay(stayTicks(mood));
    }

    /** It spots the ones that matter and points them out (they glow a few seconds). */
    private static void scout(ServerLevel level, ServerPlayer p) {
        Map<Kind, Mob> seen = new EnumMap<>(Kind.class);
        for (Mob m : level.getEntitiesOfClass(Mob.class, new AABB(p.blockPosition()).inflate(34), m -> m.isAlive() && m.getPersistentData().contains(Units.KIND))) {
            Kind k = switch (m.getPersistentData().getString(Units.KIND)) {
                case "standard" -> Kind.STANDARD;
                case "binder" -> Kind.BINDER;
                case "clerk" -> Kind.CLERK;
                case "drummer" -> Kind.DRUMMER;
                case "beast" -> Kind.BEAST;
                default -> null;
            };
            if (k != null && (!seen.containsKey(k) || m.distanceToSqr(p) < seen.get(k).distanceToSqr(p))) seen.put(k, m);
        }
        for (Kind k : new Kind[]{Kind.CLERK, Kind.STANDARD, Kind.BINDER, Kind.BEAST, Kind.DRUMMER})
            if (seen.containsKey(k) && warn(p, k, seen.get(k))) return;
        Mob rider = SoulRiders.active(level, p);
        if (rider != null && rider.distanceTo(p) < 48) {
            warn(p, rider instanceof com.groid.cinematics.helvar.host.RiderBoss rb && rb.isPale() ? Kind.PALENEAR : Kind.RIDERNEAR, rider);
            if (!rider.hasEffect(MobEffects.GLOWING)) rider.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 6, 0, false, false));          // it keeps the rider lit through walls
        }
    }

    /** Nearly dead in a fight: it spares a spark. */
    private static void vitals(ServerLevel level, ServerPlayer p) {
        if (p.getHealth() > Math.min(6F, p.getMaxHealth() * 0.3F) || p.isCreative()) return;
        warn(p, Kind.SPARK);                                                // nearly dead: it wakes for that, fight or no fight
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (e.getSource().getEntity() instanceof ServerPlayer k && e.getEntity() instanceof Enemy && !(e.getEntity() instanceof ServerPlayer)) {
            long now = k.serverLevel().getGameTime();
            long[] st = STREAK.computeIfAbsent(k.getUUID(), u -> new long[2]);
            st[0] = now - st[1] > 20 * 25 ? 1 : st[0] + 1;
            st[1] = now;
            WispBrain.killed(k, now);
            WispCare.streak(k, (int) st[0]);
            if (st[0] == 6) remark(k, 0.4, 90, "Six! You're on a roll. Please don't make it seven by tripping.", "That's a lot of dead things. In a row. I'm impressed. And a little worried.", "Busy day for the undead. I mean, short.");
        }
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        CompoundTag g = new CompoundTag();
        g.putString("Dim", p.level().dimension().location().toString());
        g.putInt("X", p.getBlockX());
        g.putInt("Y", p.getBlockY());
        g.putInt("Z", p.getBlockZ());
        g.putLong("T", p.getServer().overworld().getGameTime());
        g.putString("Cause", causeOf(e.getSource()));
        p.getPersistentData().put(GRAVE, g);
    }

    // ---------------------------------------------------------------- remarks on what just happened

    /**
     * Says something about what just happened, if it is out and has not spoken of anything lately (a player who likes it may get it raised for the purpose:
     * {@code summon} is the chance). Never for one who sent it away or asked it to be quiet.
     */
    static boolean remark(ServerPlayer p, double summon, int coolSeconds, String... lines) {
        return remarkAs(WispBrain.QUIPS, p, summon, coolSeconds, lines);
    }

    /** As {@link #remark}, for a kind of comment the player can switch off ({@code habit}: "quips", "lore"). */
    static boolean remarkAs(String habit, ServerPlayer p, double summon, int coolSeconds, String... lines) {
        if (WispBrain.paused(p, habit, p.serverLevel().getGameTime()) || WispMoods.silent(p) && !habit.equals("offer")) return false;      // the silent treatment: nothing volunteered
        if (!CineConfig.WISP.get() || p.isSpectator() || !p.isAlive() || !(p.level() instanceof ServerLevel level)) return false;
        Mood mood = mood(p);
        if (mood == Mood.OFF || mood == Mood.QUIET) return false;
        CompoundTag d = p.getPersistentData();
        long now = level.getGameTime();
        if (away(p, now) || now < d.getLong(REMARK)) return false;
        Wisp w = existing(level, p);
        if (w == null) {
            if (mood != Mood.FOND || level.random.nextDouble() >= summon || busy(level, p) || (level.dimension() != Level.OVERWORLD && level.dimension() != Level.NETHER)) return false;
            w = create(level, p, false);
            if (w == null) return false;
            meet(w, p);
            w.stay(stayTicks(mood));
        } else if (w.busy() || w.brief()) return false;
        d.putLong(REMARK, now + 20L * coolSeconds);
        w.tell(lines[level.random.nextInt(lines.length)], false);
        return true;
    }

    private static final Map<UUID, long[]> STREAK = new HashMap<>();                  // player -> {kills in a run, game tick of the last}

    @SubscribeEvent
    public static void mined(net.minecraftforge.event.level.BlockEvent.BreakEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayer p) || p.isCreative()) return;
        var key = ForgeRegistries.BLOCKS.getKey(e.getState().getBlock());
        if (key == null) return;
        String b = key.getPath();
        if (b.contains("diamond_ore")) {
            WispNews.add(p, "find", "diamonds");
            WispDeeds.record(p, "find", "diamonds", e.getPos());
        } else if (b.equals("ancient_debris")) {
            WispNews.add(p, "find", "ancient debris");
            WispDeeds.record(p, "find", "ancient debris", e.getPos());
        }
        if (b.contains("diamond_ore")) remark(p, 0.5, 120, "Diamonds! I'm not jealous. I'm shiny too.", "Oh, a diamond. Now I'm the second shiniest thing here.", "Shiny! Keep it. No, really. It's yours.");
        else if (b.equals("ancient_debris")) remark(p, 0.5, 120, "Ancient debris. Now THAT'S a find.", "Netherite, eventually. Someone's been lucky.");
    }

    @SubscribeEvent
    public static void fell(net.minecraftforge.event.entity.living.LivingFallEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && e.getDistance() >= 12 && e.getDamageMultiplier() > 0 && !p.isCreative())
            remark(p, 0.0, 60, "Ooh. I felt that. And I'm a light.", "Gravity: still undefeated.", "Next time, land on something that isn't the ground.");
    }

    @SubscribeEvent
    public static void woke(net.minecraftforge.event.entity.player.PlayerWakeUpEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && !e.wakeImmediately() && e.updateLevel()) {
            remark(p, 0.8, 300, "Morning. I kept watch. Well, I hovered.", "Rise and shine. I'm already shining.", "Up already? I was just getting to the good part of floating.");
            if (p.getRandom().nextInt(3) == 0) WispCare.later(p, "tip_progress");
        }
    }

    @SubscribeEvent
    public static void achieved(net.minecraftforge.event.entity.player.AdvancementEvent.AdvancementEarnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && e.getAdvancement().getDisplay() != null && e.getAdvancement().getDisplay().shouldAnnounceChat())
            remark(p, 0.3, 120, "Ooh, an achievement. Don't let it go to your head.", "Look at you, getting things done.", "Fancy. I'm proud. I think. It's the warm feeling.");
    }

    /** Its wisp was killed (the void, a command): it is back after a rest. */
    static void fell(Wisp w, UUID owner) {
        if (w.level() instanceof ServerLevel l) WispBrain.fell(l, owner);
    }

    /** Through a portal: the wisp that was with them follows. */
    @SubscribeEvent
    public static void crossed(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !CineConfig.WISP.get()) return;
        UUID id = LIVE.get(p.getUUID());
        ServerLevel from = p.getServer().getLevel(e.getFrom());
        if (id != null && from != null && from.getEntity(id) instanceof Wisp w && w.isAlive() && !w.leaving() && !w.brief()) WispBrain.crossed(p.serverLevel(), p.getUUID());
    }

    /**
     * Dying makes a new player entity, and Forge carries over only the {@code PlayerPersisted} sub-tag of {@code getPersistentData()}: every key the Wisp
     * keeps on them (its colour, how it looks, what it remembers, regard) sits at the top level and would vanish. Copy them across by hand. Only on a
     * death: a dimension change keeps the same player and needs nothing.
     */
    @SubscribeEvent
    public static void cloned(PlayerEvent.Clone e) {
        if (!e.isWasDeath()) return;
        CompoundTag from = e.getOriginal().getPersistentData(), to = e.getEntity().getPersistentData();
        for (String k : from.getAllKeys()) if (k.startsWith("GroidWisp")) to.put(k, from.get(k).copy());
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (p.getPersistentData().contains(GRAVE)) GUIDE.put(p.getUUID(), p.serverLevel().getGameTime() + 100);
        if (CineConfig.WISP.get()) WispBrain.respawned(p.serverLevel(), p.getUUID());
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent e) {
        LIVE.remove(e.getEntity().getUUID());
        STREAK.remove(e.getEntity().getUUID());
        WispBrain.forget(e.getEntity().getUUID());
        if (e.getEntity() instanceof ServerPlayer p) WispGifts.sweep(p);
        voiceLeft.accept(e.getEntity().getUUID());
        WispStash.forget(e.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        WispGifts.sweep(p);
        if (voiceActive.getAsBoolean() && hearsVoice(p)) p.sendSystemMessage(Component.literal("Your Wisp can understand what you say on voice chat. The speech is turned into text on this server and thrown away. /wisp voice off to stop it.").withStyle(ChatFormatting.AQUA));
    }

    @SubscribeEvent
    public static void started(net.minecraftforge.event.server.ServerStartedEvent e) {
        if (CineConfig.WISP.get()) WispLearn.load();                        // what it learned from "did you mean...?" answers, before the brain learns the phrasebook
        if (CineConfig.WISP.get()) WispSense.start();                       // learns the phrasebook (and loads the brain, if it is set up) off the server thread
    }

    @SubscribeEvent
    public static void stopping(net.minecraftforge.event.server.ServerStoppingEvent e) {
        WispGifts.stopping(e.getServer());
    }

    /** "140 blocks north-east", or the dimension if it is elsewhere; null if it is already close (nothing to say). */
    static String where(ServerPlayer p, ResourceKey<Level> dim, BlockPos at) {
        if (p.level().dimension() != dim) return "in the " + (dim == Level.NETHER ? "Nether" : dim == Level.OVERWORLD ? "Overworld" : dim.location().getPath());
        double d = Math.hypot(at.getX() - p.getX(), at.getZ() - p.getZ());
        if (d < 24) return null;
        return Math.round(d / 5) * 5 + " blocks " + compass(p, at.getX(), at.getZ());
    }

    /** Where this player last died, or null. */
    static Grave grave(ServerPlayer p) {
        if (!p.getPersistentData().contains(GRAVE)) return null;
        CompoundTag g = p.getPersistentData().getCompound(GRAVE);
        ResourceKey<Level> dim = ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.parse(g.getString("Dim")));
        return new Grave(dim, new BlockPos(g.getInt("X"), g.getInt("Y"), g.getInt("Z")), g.getLong("T"), g.getString("Cause"));
    }

    /** What killed them, in words: "a Zombie", "a fall", "lava". */
    private static String causeOf(net.minecraft.world.damagesource.DamageSource src) {
        var killer = src.getEntity();
        if (killer != null && !(killer instanceof Player)) return "a " + WispMind.nameOf(killer.getType());
        if (killer instanceof Player k) return k.getName().getString();
        return switch (src.type().msgId()) {
            case "fall" -> "a fall";
            case "lava" -> "lava";
            case "drown" -> "drowning";
            case "starve" -> "starving";
            case "inFire", "onFire", "inWall" -> src.type().msgId().equals("inWall") ? "suffocating" : "fire";
            case "outOfWorld", "genericKill" -> "the void";
            case "explosion", "explosion.player" -> "an explosion";
            case "wither" -> "the wither effect";
            case "magic", "indirectMagic" -> "magic";
            case "cactus" -> "a cactus";
            case "lightningBolt" -> "lightning";
            default -> src.type().msgId();
        };
    }

    /** Test: the storage at {@code pos} is theirs (as if they had opened it). */
    public static boolean testOwn(ServerPlayer p, BlockPos pos) {
        if (!(p.level() instanceof ServerLevel l)) return false;
        WispOwned.get(l).claim(l, pos, p.getUUID());
        return true;
    }

    /** Test: pretends they died here, just now. */
    public static void testGrave(ServerPlayer p) {
        CompoundTag g = new CompoundTag();
        g.putString("Dim", p.level().dimension().location().toString());
        g.putInt("X", p.getBlockX() + 60);
        g.putInt("Y", p.getBlockY() - 8);
        g.putInt("Z", p.getBlockZ() - 40);
        g.putLong("T", p.getServer().overworld().getGameTime() - 20 * 60 * 2);
        g.putString("Cause", "a Zombie");
        p.getPersistentData().put(GRAVE, g);
    }

    // ---------------------------------------------------------------- whose storage

    @SubscribeEvent
    public static void placed(net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && e.getLevel() instanceof ServerLevel l && WispItems.storage(e.getPlacedBlock())) WispOwned.get(l).claimPlaced(l, e.getPos(), p.getUUID());
    }

    @SubscribeEvent
    public static void opened(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        BlockEntity be = l.getBlockEntity(e.getPos());
        if (be != null && WispItems.storage(be)) WispOwned.get(l).claim(l, e.getPos(), p.getUUID());
    }

    // ---------------------------------------------------------------- the reading, talking, the sending away

    /** Test: the wisp beside {@code p} reads their heat as if clicked. */
    public static boolean readout(ServerPlayer p) {
        UUID id = LIVE.get(p.getUUID());
        if (id == null || !(p.level() instanceof ServerLevel l) || !(l.getEntity(id) instanceof Wisp w)) return false;
        readout(w, p);
        return true;
    }

    /** The wisp tells {@code p} how warm Helvar's attention is on them. */
    public static void readout(Wisp w, ServerPlayer p) {
        int heat = SoulRiders.heatOf(p), need = Math.max(1, CineConfig.RIDER_MIN_HEAT.get());
        double f = heat / (double) need;
        String line;
        if (heat <= 0) line = "Stone cold. He hasn't heard of you. Embarrassing, honestly.";
        else if (f < 0.25) line = "A spark, no more. A few of his, that's all.";
        else if (f < 0.5) line = "Warming. I think he's reading your name aloud.";
        else if (f < 0.75) line = "Hot. Fewer of his, please, if you can spare them.";
        else if (f < 1.0) line = "Nearly there. One more good fight and he sends someone.";
        else if (SoulRiders.paleReady(heat)) line = "Blazing. Past the point where a plain rider comes. If he sends one now, it's the Pale Rider.";
        else line = "Burning. A rider could come any night now. Or any time, in the Nether.";
        long wait = SoulRiders.waitTicks(p);
        if (f >= 1.0 && wait > 0) line = "Burning, but he sent one lately. Not for another " + (wait / 1200 + 1) + " minutes.";
        int filled = (int) Math.min(10, Math.round(f * 10));
        String bar = "▮".repeat(filled) + "▯".repeat(10 - filled);
        w.tell(line, true);
        p.displayClientMessage(Component.literal("Helvar's attention: " + heat + " / " + need + "  " + bar).withStyle(f >= 1 ? ChatFormatting.RED : f >= 0.5 ? ChatFormatting.GOLD : ChatFormatting.AQUA), true);
    }

    /** What a player says (in chat when it is named or is listening, or {@code /wisp ask}) goes to {@link WispMind}. */
    private static final String DEAF = "GroidWispDeaf";

    /** Does it listen to this player's chat? On unless they turned it off ({@code /wisp listen off}). */
    static boolean listens(ServerPlayer p) {
        return !p.getPersistentData().getBoolean(DEAF);
    }

    private static final String NO_VOICE = "GroidWispNoVoice";

    /** Hooks the voice chat plugin sets when it is running (this class must not touch it directly: voice chat is optional). */
    public static volatile java.util.function.BooleanSupplier voiceActive = () -> false;
    public static volatile java.util.function.Consumer<UUID> voiceLeft = id -> { };
    public static volatile Runnable voiceReload = () -> { };

    /** Does it listen to this player's voice? On unless they turned it off ({@code /wisp voice off}) or it is not listening to them at all. */
    public static boolean hearsVoice(ServerPlayer p) {
        return CineConfig.WISP.get() && listens(p) && !p.getPersistentData().getBoolean(NO_VOICE);
    }

    private static final String VOICE_DEBUG = "GroidWispVoiceDebug";

    /** For a player who ran {@code /wisp voice debug}: what the model heard, what the Wisp made of it, and why it may not have answered. */
    public static void voiceDebug(ServerPlayer p, String raw, String fixed) {
        String line = "heard \"" + raw + "\"" + (raw.equalsIgnoreCase(fixed) ? "" : " \u2192 \"" + fixed + "\"");
        WispTalk.Parse parse = WispTalk.parse(WispTalk.voiceFix(fixed));
        boolean named = WispTalk.addressed(WispTalk.voiceFix(fixed));
        line += "  [" + (parse.intent() == WispTalk.Intent.UNKNOWN ? "no command understood" : parse.intent().name()) + (named ? "" : "; it wasn't addressed: start with 'wisp'") + "]";
        org.apache.logging.log4j.LogManager.getLogger("groidcinematics").info("[wisp voice] {} said: {}", p.getGameProfile().getName(), line);
        voiceNote(p, line);
    }

    public static void voiceNote(ServerPlayer p, String msg) {
        if (p.getPersistentData().getBoolean(VOICE_DEBUG)) p.sendSystemMessage(Component.literal("[wisp ears] " + msg).withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    /** What a player said aloud, as text: heard like chat, once the slips speech-to-text makes of its name are put right. */
    public static void hearVoice(ServerPlayer p, String text) {
        if (!hearsVoice(p)) return;
        route(p, WispTalk.voiceFix(text), true);
    }

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGHEST, receiveCanceled = true)
    public static void chat(ServerChatEvent e) {
        ServerPlayer p = e.getPlayer();
        if (!CineConfig.WISP.get() || !listens(p)) return;
        route(p, e.getRawText(), false);
    }

    /**
     * Something a player said, typed or spoken: to it, about it, or to someone else. {@code voice}: said aloud. With other players close by, they are
     * more likely talking to each other, so an unnamed message needs more to count as said to the Wisp; on voice chat, more still (see {@link WispMind#crowd}).
     */
    private static void route(ServerPlayer p, String msg, boolean voice) {
        if (!(p.level() instanceof ServerLevel level)) return;
        for (Wisp c : level.getEntitiesOfClass(Wisp.class, p.getBoundingBox().inflate(16), c -> c.awaitsThanks(p))) if (c.replyTo(p, msg)) return;      // a gift's courier waiting to be thanked
        Wisp w = existing(level, p);
        WispMind.noteChat(p, msg, level.getGameTime());
        WispMind.crowd(p, WispPlayers.near(level, p, voice ? 32 : 20).size(), voice);
        boolean named = WispTalk.addressed(msg) || WispGive.plain(p, msg);       // "give Nate my sword" needs no "wisp" in it
        if (!named && w != null && WispBattle.on(p)) named = true;                // in battle mode every word is meant for it: "food", "heal", no name needed
        boolean convo = w != null && !named && WispMind.inConvo(p, level.getGameTime());
        if (!named && w != null && convo && WispTalk.looseNamed(msg)) named = true;          // "hey wip", "yo wis": it is out and they are talking to it, so a slip of its name is its name                            // spoken to ("wisp, ...", "hey wisp"), not merely mentioned ("my wisp is cute") or not mentioned at all
        if (!named && w == null) return;                                    // nothing out to hear it
        if (!named && !w.inside() && !w.leaving()) {                        // an insult at it that does not use its name ("stupid ghost"): only if it names it, or it is the one being talked to
            boolean toIt = w.listening();
            if ((toIt || WispFeelings.namesIt(msg)) && WispFeelings.severity(msg, toIt) > 0) {
                p.getServer().execute(() -> WispMind.hear(p, msg, true));
                return;
            }
        }
        if (!named && w.inside()) {                                         // inside them, it hears "stop" without its name
            if (WispTalk.parse(msg).intent() == WispTalk.Intent.STOP) p.getServer().execute(() -> WispMind.hear(p, msg, false));
            return;
        }
        if (!named && !w.listening() && !convo && System.getProperty("groidcine.autoshot") != null) org.apache.logging.log4j.LogManager.getLogger("groidcinematics").info("[wisp] overheard '{}'", msg);
        if (!named && !w.listening() && !convo) {                           // not to it, but it is out and has ears
            p.getServer().execute(() -> WispMind.overhear(p, msg));
            return;
        }
        final boolean isConvo = convo, isNamed = named;
        WispSense.prepare(msg, () -> p.getServer().execute(() -> {
            try {
                WispMind.hear(p, msg, isNamed, isConvo);
            } catch (RuntimeException ex) {                                         // one sentence it trips on must not cost the server its tick
                org.apache.logging.log4j.LogManager.getLogger("groidcinematics").error("The Wisp could not make sense of '{}'", msg, ex);
            }
        }));    // to it; or, if not named, a follow-up it may take only if it fits (see WispMind#followUp)
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        com.groid.cinematics.voice.Whisper.vocabulary = WispQA::subjects;                     // the pack's own words, so Whisper is primed to hear them
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("wisp").executes(c -> c.getSource().hasPermission(2) && call(c.getSource().getPlayerOrException()) ? 1 : 0);
        root.then(Commands.literal("listen").executes(c -> listen(c.getSource(), !listens(c.getSource().getPlayerOrException())))
                .then(Commands.literal("on").executes(c -> listen(c.getSource(), true))).then(Commands.literal("off").executes(c -> listen(c.getSource(), false))));
        root.then(Commands.literal("voice").then(Commands.literal("status").executes(c -> {
            c.getSource().sendSuccess(() -> Component.literal(com.groid.cinematics.voice.VoiceEars.status()), false);
            return 1;
        })).then(Commands.literal("debug").executes(c -> voiceDebugFlip(c.getSource(), !p0(c.getSource()).getPersistentData().getBoolean(VOICE_DEBUG)))
                .then(Commands.literal("on").executes(c -> voiceDebugFlip(c.getSource(), true))).then(Commands.literal("off").executes(c -> voiceDebugFlip(c.getSource(), false))))
                .then(Commands.literal("setup").requires(src -> src.hasPermission(2)).then(Commands.literal("whisper").then(Commands.literal("base").executes(c -> setupWhisper(c.getSource(), "base"))).then(Commands.literal("small").executes(c -> setupWhisper(c.getSource(), "small"))).then(Commands.literal("medium").executes(c -> setupWhisper(c.getSource(), "medium"))).then(Commands.literal("turbo").executes(c -> setupWhisper(c.getSource(), "turbo"))).executes(c -> setupWhisper(c.getSource(), "small"))).then(Commands.literal("large").executes(c -> setupVoice(c.getSource(), true))).executes(c -> setupVoice(c.getSource(), false)))
                .executes(c -> voice(c.getSource(), p0(c.getSource()).getPersistentData().getBoolean(NO_VOICE)))
                .then(Commands.literal("on").executes(c -> voice(c.getSource(), true))).then(Commands.literal("off").executes(c -> voice(c.getSource(), false))));
        root.then(Commands.literal("off").requires(src -> src.hasPermission(2)).executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            setMood(p, Mood.OFF);
            UUID id = LIVE.get(p.getUUID());
            if (id != null && p.level() instanceof ServerLevel l && l.getEntity(id) instanceof Wisp w) w.dismiss("Understood. Call me by name if you change your mind.");
            c.getSource().sendSuccess(() -> Component.literal("Your Wisp will not appear. (\"wisp come back\" in chat, or /wisp, brings it back.)"), false);
            return 1;
        }));
        root.then(Commands.literal("on").requires(src -> src.hasPermission(2)).executes(c -> mood(c.getSource().getPlayerOrException(), Mood.NORMAL, c.getSource(), "Your Wisp may appear again: for warnings, and now and then for a visit.")));
        root.then(Commands.literal("quiet").requires(src -> src.hasPermission(2)).executes(c -> mood(c.getSource().getPlayerOrException(), Mood.QUIET, c.getSource(), "Your Wisp will only come for something urgent.")));
        root.then(Commands.literal("chatty").requires(src -> src.hasPermission(2)).executes(c -> mood(c.getSource().getPlayerOrException(), Mood.FOND, c.getSource(), "Your Wisp will stay longer, chat, and visit more.")));
        root.then(Commands.literal("status").requires(src -> src.hasPermission(2)).executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            long now = p.level().getGameTime();
            c.getSource().sendSuccess(() -> Component.literal("Your Wisp is " + mood(p).name().toLowerCase() + " (bond " + p.getPersistentData().getInt(BOND) + ", " + WispFeelings.tier(p, now).name().toLowerCase()
                    + " " + Math.round(WispFeelings.regard(p, now)) + "). Say 'wisp, ...' in chat."), false);
            return 1;
        }));
        root.then(Commands.literal("ask").requires(src -> src.hasPermission(2)).then(Commands.argument("text", com.mojang.brigadier.arguments.StringArgumentType.greedyString()).executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            String text = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "text");
            WispTalk.Parse pr = WispTalk.parse(text);
            c.getSource().sendSuccess(() -> Component.literal(String.format(java.util.Locale.ROOT, "[wisp] read '%s' as %s slot='%s' (%.1f)", text, pr.intent(), pr.slot(), pr.score())).withStyle(ChatFormatting.GRAY), false);
            WispTrace.note(String.format(java.util.Locale.ROOT, "/wisp ask '%s' as %s slot='%s' (%.1f)", text, pr.intent(), pr.slot(), pr.score()));
            WispSense.prepare(text, () -> p.getServer().execute(() -> WispMind.hear(p, text, true)));
            return 1;
        })));
        root.then(Commands.literal("trace").requires(src -> src.hasPermission(2)).executes(c -> wispTrace(c.getSource(), 25))
                .then(Commands.argument("lines", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 120)).executes(c -> wispTrace(c.getSource(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "lines")))));
        root.then(Commands.literal("resync").requires(src -> src.hasPermission(2)).executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            WispProgress.resync(p);
            c.getSource().sendSuccess(() -> Component.literal("[wisp] re-read the boss ledger for " + p.getGameProfile().getName() + "."), false);
            return 1;
        }));
        root.then(Commands.literal("brain").requires(src -> src.hasPermission(2)).executes(c -> {
            c.getSource().sendSuccess(() -> Component.literal("The Wisp's brain: " + WispSense.status() + "."), false);
            return 1;
        }).then(Commands.literal("setup").executes(c -> setupBrain(c.getSource()))));
        root.then(Commands.literal("junk").executes(c -> {
            WispJunk.show(c.getSource().getPlayerOrException());
            return 1;
        }).then(Commands.literal("menu").executes(c -> {
            WispJunk.openMenu(c.getSource().getPlayerOrException());
            return 1;
        })).then(Commands.literal("remove").then(Commands.argument("item", com.mojang.brigadier.arguments.StringArgumentType.greedyString()).executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            boolean had = WispJunk.remove(p, com.mojang.brigadier.arguments.StringArgumentType.getString(c, "item"));
            if (had) WispJunk.show(p);
            else p.displayClientMessage(Component.literal("That wasn't on your junk list."), false);
            return had ? 1 : 0;
        }))).then(Commands.literal("clear").executes(c -> {
            WispJunk.clear(c.getSource().getPlayerOrException());
            c.getSource().sendSuccess(() -> Component.literal("Junk list cleared."), false);
            return 1;
        })));
        // where your own Wisp hovers (yours alone: everyone sees it there, and nobody else's setting moves it)
        var spot = Commands.literal("spot").executes(c -> spotShow(c.getSource()));
        spot.then(Commands.literal("left").executes(c -> spotSet(c.getSource(), 0, Math.max(0.5, Math.abs(WispSpot.of(c.getSource().getPlayerOrException())[0])))));
        spot.then(Commands.literal("right").executes(c -> spotSet(c.getSource(), 0, -Math.max(0.5, Math.abs(WispSpot.of(c.getSource().getPlayerOrException())[0])))));
        spot.then(Commands.literal("side").then(Commands.argument("blocks", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(-6, 6)).executes(c -> spotSet(c.getSource(), 0, com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(c, "blocks")))));
        spot.then(Commands.literal("ahead").then(Commands.argument("blocks", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(-4, 8)).executes(c -> spotSet(c.getSource(), 1, com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(c, "blocks")))));
        spot.then(Commands.literal("height").then(Commands.argument("blocks", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(-3, 3)).executes(c -> spotSet(c.getSource(), 2, com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(c, "blocks")))));
        spot.then(Commands.literal("reset").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            WispSpot.reset(p);
            return spotShow(c.getSource());
        }));
        root.then(spot);
        e.getDispatcher().register(root);
    }

    /** {@code /wisp trace [lines]}: what the Wisp last heard and said, so a bad answer can be read in chat (dev/operator). */
    private static int wispTrace(CommandSourceStack src, int n) {
        var lines = WispTrace.recent(n);
        if (lines.isEmpty()) {
            src.sendSuccess(() -> Component.literal("Nothing yet. Talk to your Wisp, or /wisp ask <text>, and it shows up here."), false);
            return 0;
        }
        src.sendSuccess(() -> Component.literal("Last " + lines.size() + " Wisp exchanges" + (WispTrace.on() ? "" : " (also write logs/wisp_trace.log: run with -Dgroidcine.wisptrace=true)") + ":"), false);
        for (String l : lines) src.sendSuccess(() -> Component.literal(l).withStyle(ChatFormatting.GRAY), false);
        return lines.size();
    }

    /** Test ({@code /groid wisp give}): the Wisp carries what is in hand off and back, and hands it over as if from a friend (a delivery, with one player). */
    public static boolean testGive(ServerPlayer p) {
        Wisp w = attend(p);
        if (w == null || p.getMainHandItem().isEmpty()) return false;
        var st = p.getMainHandItem().split(p.getMainHandItem().getCount());
        w.setPos(p.getX() + 30, p.getY() + 4, p.getZ());
        w.deliver(p, new java.util.ArrayList<>(java.util.List.of(st)), "Your friend", st.getCount() + "x " + st.getHoverName().getString());
        return true;
    }

    /** {@code /wisp voice setup [large]}: downloads the speech library and model on the server (an operator runs it once). */
    private static int setupVoice(CommandSourceStack src, boolean large) {
        net.minecraft.server.MinecraftServer server = src.getServer();
        if (!net.minecraftforge.fml.ModList.get().isLoaded("voicechat")) {
            src.sendFailure(Component.literal("Simple Voice Chat isn't installed on this server, so there is nothing to hear."));
            return 0;
        }
        src.sendSuccess(() -> Component.literal("Setting up voice hearing: downloading about " + (large ? "155" : "67") + " MB from Maven Central and alphacephei.com (Apache-2.0). It runs in the background."), true);
        com.groid.cinematics.voice.VoiceSetup.run(new java.io.File(net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get().toFile(), "groidcinematics_vosk"), large,
                m -> server.execute(() -> src.sendSuccess(() -> Component.literal(m), false)),
                ok -> server.execute(() -> {
                    if (ok) voiceReload.run();
                    src.sendSuccess(() -> Component.literal(ok ? (voiceActive.getAsBoolean() ? "Voice hearing is on. Say 'wisp' out loud." : "Downloaded, but it did not load: see the server log for 'The Wisp will not hear voice chat'.") : "Voice setup did not finish."), false);
                }));
        return 1;
    }

    private static int spotSet(CommandSourceStack src, int which, double to) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        double[] s = WispSpot.of(p);
        s[which] = to;
        WispSpot.set(p, s[0], s[1], s[2]);
        return spotShow(src);
    }

    private static int spotShow(CommandSourceStack src) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        double[] s = WispSpot.of(p);
        Wisp w = p.level() instanceof ServerLevel l ? existing(l, p) : null;
        if (w != null) w.setSpot(s);
        src.sendSuccess(() -> Component.literal(String.format(java.util.Locale.ROOT, "Your Wisp hovers %.1f to your %s, %.1f ahead, %.1f %s your eyes (only yours). /wisp spot left|right|side|ahead|height <blocks>|reset",
                Math.abs(s[0]), s[0] >= 0 ? "left" : "right", s[1], Math.abs(s[2]), s[2] >= 0 ? "above" : "below")), false);
        return 1;
    }

    /** {@code /wisp brain setup}: the sentence model that lets the Wisp understand wordings its phrasebook does not have (an operator runs it once). */
    private static int setupBrain(CommandSourceStack src) {
        net.minecraft.server.MinecraftServer server = src.getServer();
        src.sendSuccess(() -> Component.literal("Setting up the Wisp's brain: downloading about 130 MB from Maven Central and Hugging Face (MIT), keeping about 50 MB. It runs in the background."), true);
        com.groid.cinematics.voice.VoiceSetup.runBrain(WispSense.dir(),
                m -> server.execute(() -> src.sendSuccess(() -> Component.literal(m), false)),
                ok -> server.execute(() -> {
                    if (ok) WispSense.start();
                    src.sendSuccess(() -> Component.literal(ok ? "Done. '/wisp brain' says when it is ready." : "Brain setup did not finish."), false);
                }));
        return 1;
    }

    /** {@code /wisp voice setup whisper [small]}: Whisper hears far better than Vosk and is used instead of it once it is there. */
    private static int setupWhisper(CommandSourceStack src, String model) {
        net.minecraft.server.MinecraftServer server = src.getServer();
        if (!net.minecraftforge.fml.ModList.get().isLoaded("voicechat")) {
            src.sendFailure(Component.literal("Simple Voice Chat isn't installed on this server, so there is nothing to hear."));
            return 0;
        }
        src.sendSuccess(() -> Component.literal("Setting up Whisper: downloading about " + com.groid.cinematics.voice.VoiceSetup.whisperMB(model) + " MB from Maven Central and Hugging Face (open licences)" + (model.equals("turbo") ? ". Turbo is CPU-heavy: for a strong server only" : "") + ". It runs in the background."), true);
        com.groid.cinematics.voice.VoiceSetup.runWhisper(new java.io.File(net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get().toFile(), "groidcinematics_whisper"), model,
                m -> server.execute(() -> src.sendSuccess(() -> Component.literal(m), false)),
                ok -> server.execute(() -> {
                    if (ok) voiceReload.run();
                    src.sendSuccess(() -> Component.literal(ok ? (voiceActive.getAsBoolean() ? "Whisper is on. Say 'wisp' out loud." : "Downloaded, but it did not load: see the server log for 'The Wisp will not hear voice chat'.") : "Whisper setup did not finish."), false);
                }));
        return 1;
    }

    private static ServerPlayer p0(CommandSourceStack src) {
        try {
            return src.getPlayerOrException();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    /** {@code /wisp voice [on|off]}: whether it understands what they say on voice chat (the speech is turned into text on the server and thrown away). */
    private static int voiceDebugFlip(CommandSourceStack src, boolean on) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        p.getPersistentData().putBoolean(VOICE_DEBUG, on);
        src.sendSuccess(() -> Component.literal(on ? "Voice debug on: everything the Wisp hears you say aloud is shown here, with what it made of it. " + com.groid.cinematics.voice.VoiceEars.status() : "Voice debug off."), false);
        return 1;
    }

    private static int voice(CommandSourceStack src, boolean on) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        p.getPersistentData().putBoolean(NO_VOICE, !on);
        String note = voiceActive.getAsBoolean() ? "" : " (Voice hearing isn't set up on this server right now.)";
        src.sendSuccess(() -> Component.literal(on ? "Your Wisp will understand what you say on voice chat. It is turned into text on the server and thrown away; say 'wisp, ...'." + note : "Your Wisp no longer listens to your voice. (/wisp voice on to undo.)"), false);
        return 1;
    }

    /** {@code /wisp listen [on|off]}: whether it reads their chat (on) or only answers the commands (off). Bare {@code /wisp listen} flips it. */
    private static int listen(CommandSourceStack src, boolean on) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        p.getPersistentData().putBoolean(DEAF, !on);
        src.sendSuccess(() -> Component.literal(on ? "Your Wisp is listening to your chat again." : "Your Wisp has stopped listening to your chat. (/wisp listen on to undo.)"), false);
        return 1;
    }

    private static int mood(ServerPlayer p, Mood m, CommandSourceStack src, String msg) {
        setMood(p, m);
        src.sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }

    /** The compass word from {@code p} toward (x, z). */
    public static String compass(ServerPlayer p, double x, double z) {
        double deg = Math.toDegrees(Math.atan2(z - p.getZ(), x - p.getX()));
        String[] w = {"east", "south-east", "south", "south-west", "west", "north-west", "north", "north-east"};
        return w[Math.floorMod((int) Math.round(deg / 45.0), 8)];
    }
}
