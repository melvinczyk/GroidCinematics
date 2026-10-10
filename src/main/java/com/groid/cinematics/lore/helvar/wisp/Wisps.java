package com.groid.cinematics.lore.helvar.wisp;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.lore.helvar.army.Fetching;
import com.groid.cinematics.lore.helvar.army.HostDirector;
import com.groid.cinematics.lore.helvar.army.HostEntities;
import com.groid.cinematics.lore.helvar.army.SoulRiders;
import com.groid.cinematics.lore.helvar.army.Units;
import com.groid.cinematics.scene.SceneManager;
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
 * what is around them ({@link #hazards}: creepers behind, drowning, worn gear, hunger, unlooted chests and spawners) and answers questions
 * ({@link WispMind}). It is rationed: each kind has its own cooldown, the small remarks share a global gap, and it speaks idly only now and then.
 *
 * <p><b>It keeps to its player's wishes</b> ({@link Mood}). A player who has said nothing gets it for a short while when something is up and a friendly
 * visit now and then ({@link #visit}); one who clicks it and talks to it gets <i>fond</i>: it stays longer, chats, and visits twice as often; one who
 * sneak-clicks it away gets <i>quiet</i>: from then on it comes only for something urgent ({@link Kind#urgent}), says it and leaves, and the first time it
 * comes it says how to have it stay. {@code /wisp off} stops it altogether; calling it by name brings it back.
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
        /** {@code /wisp off} (or "turn off"): it does not come at all until called by name. */
        OFF
    }

    /**
     * What it reacts to. {@code critical}: said whatever else it said lately; {@code summons}: raises a wisp if none is with the player (a player who is
     * fond of it gets it for any kind); {@code cool}: seconds before it says this kind again; {@code urgent}: worth coming for even to a player who sent it away.
     */
    public enum Kind {
        MUSTER(true, true, 45, false), HOST(true, true, 90, true), RIDER(true, true, 60, true), RIDERNEAR(true, true, 150, true), ENVOY(true, true, 60, true), CLONE(true, true, 60, true),
        WARM(false, true, 300, false), HOT(true, true, 300, false), CAMP(true, true, 120, false), HOUNDS(true, true, 90, true), DEATH(true, true, 5, false),
        STANDARD(false, true, 150, false), BINDER(false, true, 150, false), CLERK(false, true, 150, false), DRUMMER(false, true, 200, false), BEAST(false, true, 150, false),
        SPARK(true, true, 360, true), SCROLL(false, false, 1200, false), CHEER(false, false, 240, false),
        AIR(true, true, 40, true), CREEPER(true, true, 20, true), GEAR(false, false, 400, false), HUNGER(false, false, 600, false), DUSK(false, false, 1100, false),
        STORM(false, false, 900, false), LOOT(false, false, 500, false), SPAWNER(false, false, 400, false);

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
            TAUGHT = "GroidWispTaught", HINTS = "GroidWispHints", GAP = "GroidWispGap", KILLS = "GroidWispKills", SENSED = "GroidWispSensed";
    private static final int GAP_TICKS = 20 * 25, FOND_AFTER = 3;
    private static final Map<UUID, UUID> LIVE = new HashMap<>();           // player -> their wisp
    record Grave(ResourceKey<Level> dim, BlockPos at) {}
    private static final Map<UUID, Grave> GRAVES = new HashMap<>();
    private static final Map<UUID, Long> GUIDE = new HashMap<>();          // player -> when to point at their grave

    private Wisps() {}

    // ---------------------------------------------------------------- lines (short; it is a bubble)

    private static final String[] GREET = {
            "Oh! You can see me. I'm a wisp. Helvar never wrote me down, and I'd like to keep it that way.",
            "Click me and I'll stay. Say 'wisp' in chat and ask me things. Sneak-click and I'll leave you be."};

    private static String[] pool(Kind k) {
        return switch (k) {
            case MUSTER -> new String[]{
                    "Drums, to the %s. Someone is throwing a war.",
                    "Horns to the %s. His host is up and walking.",
                    "His host musters %s of here. Pack a lunch. And swords."};
            case HOST -> new String[]{
                    "Company! Find the one with the big banner.",
                    "Shields in front, archers behind. Classic. Go for the banner.",
                    "That's a lot of dead guys. Ignore the front rank and find the Standard."};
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
                    "It hunts you and only you. I'll try to look supportive."};
            case RIDERNEAR -> new String[]{
                    "It's close! Keep moving, and mind the lances.",
                    "The rider's near. Eyes up!"};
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
            case HOUNDS -> new String[]{
                    "Hounds! They have your scent. Put your back to a wall.",
                    "Something's running. Lots of feet. Find a wall."};
            case DEATH -> new String[]{
                    "Welcome back. Your things are %s. I'd hurry.",
                    "Ouch. Your stuff is %s. I kept an eye on it."};
            case SPARK -> new String[]{
                    "Hold still. Have a spark. Don't tell anyone I can do that.",
                    "You look terrible. Here, a spark."};
            case SCROLL -> new String[]{
                    "That scroll's in his handwriting. Just saying.",
                    "Careful with those. That's how he finds his Binders."};
            case CHEER -> new String[]{
                    "Another one for his ledger. Not yours, though.",
                    "Nice. He's going to need more paper."};
            case AIR -> new String[]{"AIR! Up, now!", "You're drowning! Surface!"};
            case CREEPER -> new String[]{"Creeper! Right behind you!", "That hissing is behind you!"};
            case GEAR -> new String[]{"Your %s is nearly gone. Mend it, or swap.", "That %s is on its last legs."};
            case HUNGER -> new String[]{"Your stomach's growling and your pack is empty.", "No food on you. That's a plan, I suppose."};
            case DUSK -> new String[]{"Sun's nearly down. His things wake with the dark.", "Dusk. Back to a light, if you're far from one."};
            case STORM -> new String[]{"Thunder. Lightning likes tall things. Be less tall.", "A storm. Keep your head low and your metal lower."};
            case LOOT -> new String[]{"Something's buried %s. Not yours, I think. Yet.", "I feel a stash %s of here. Unlooted."};
            case SPAWNER -> new String[]{"A spawner hums %s. Torches first, then smash it.", "Something's breeding %s. Light it up."};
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
            "I like it better up here than in the Nether. Quieter."};

    private static final String[] BYE = {"I'll be around.", "Call me with /wisp.", "Stay unwritten.", "Don't get entered without me."};

    /** A remark for a quiet moment: about where they are and what they are doing if there is something worth saying, else a quip. */
    public static String idle(RandomSource r, Player p) {
        String o = r.nextInt(3) != 0 ? observation(r, p) : null;
        return o != null ? o : IDLE[r.nextInt(IDLE.length)];
    }

    /** Something true about the player's surroundings (cheap: no searching), or null. */
    static String observation(RandomSource r, Player p) {
        if (p.getHealth() < p.getMaxHealth() * 0.5F) return "You look a bit peaky. Eat something?";
        Level l = p.level();
        if (l.dimension() == Level.NETHER) return new String[]{"Hot in here. Even for a light.", "The Nether. Everything here is either on fire or about to be.", "Don't dig down. I mean it."}[r.nextInt(3)];
        if (l.dimension() != Level.OVERWORLD) return null;
        if (p.getY() < 0) return "Deepslate. Quiet, and a long way from the sun.";
        if (l.isThundering()) return "Thunder. Remember: be less tall.";
        if (l.isRaining() && l.canSeeSky(p.blockPosition())) return "Rain. The torches don't like it, and neither do I.";
        long t = l.getDayTime() % 24000;
        if (t > 12000 && t < 13500) return "Dusk. The good light's going.";
        if (t >= 13500 && t < 22500) return new String[]{"Nice night for it. Any night is, when you're a light.", "The moon's up. So are the dead, usually."}[r.nextInt(2)];
        var key = l.getBiome(p.blockPosition()).unwrapKey();
        if (key.isPresent()) {
            String b = key.get().location().getPath();
            for (String[] e : BIOME_LINES) if (b.contains(e[0])) return e[1];
        }
        int heat = SoulRiders.heatOf(p), need = Math.max(1, CineConfig.RIDER_MIN_HEAT.get());
        if (heat * 2 >= need) return "He's keeping count of you. Fewer of his, if you can spare them.";
        return null;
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
            return "Click me if you'd like me to stay longer. Sneak-click and I'll only come when it's urgent.";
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
        String extra = engage(w, p, false);
        readout(w, p);
        if (extra != null) w.tell(extra, false);
        CompoundTag d = p.getPersistentData();
        if (d.getInt("GroidWispTips") < 2) {
            d.putInt("GroidWispTips", d.getInt("GroidWispTips") + 1);
            w.tell("Say 'wisp' in chat and ask me things: 'wisp, help'.", false);
        }
    }

    /** Sneak-clicked: it goes, and from then on only comes for something urgent. */
    public static void dismissed(Wisp w, ServerPlayer p) {
        boolean was = mood(p) == Mood.QUIET;
        setMood(p, Mood.QUIET);
        w.dismiss(was ? "Alright." : "Understood. I'll only come for real trouble. Click me then and I'll stay.");
    }

    // ---------------------------------------------------------------- comings

    /** Raises (or reuses) {@code p}'s wisp and gives it this warning. {@code fmt}: the words to put in (a compass point, a distance). */
    public static boolean warn(ServerPlayer p, Kind kind, Object... fmt) {
        return warn(p, kind, null, fmt);
    }

    /** As {@link #warn(ServerPlayer, Kind, Object...)}; {@code mark} is the mob it points out (it glows for a few seconds). False if it kept quiet. */
    public static boolean warn(ServerPlayer p, Kind kind, Mob mark, Object... fmt) {
        if (!CineConfig.WISP.get() || p.isSpectator() || !p.isAlive() || !(p.level() instanceof ServerLevel level)) return false;
        if (level.dimension() != Level.OVERWORLD && level.dimension() != Level.NETHER) return false;
        CompoundTag data = p.getPersistentData();
        long now = level.getGameTime();
        Mood mood = mood(p);
        if (mood == Mood.OFF || (mood == Mood.QUIET && !kind.urgent) || now < data.getLong(CD + kind.name())) return false;
        if (!kind.critical && now < data.getLong(GAP)) return false;
        Wisp w = existing(level, p);
        if (w == null) {
            if (!kind.summons && mood != Mood.FOND) return false;
            w = create(level, p, mood == Mood.QUIET);
            if (w == null) return false;
        }
        data.putLong(CD + kind.name(), now + 20L * kind.cool);
        data.putLong(GAP, now + GAP_TICKS);
        String[] pool = pool(kind);
        String text = pool[level.random.nextInt(pool.length)];
        if (text.contains("%s")) text = String.format(text, fmt.length > 0 ? fmt[0] : "somewhere");
        w.tell(text, false);
        meet(w, p);
        w.stay(stayTicks(mood));
        if (mark != null && mark.isAlive()) mark.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0, false, false));
        if (kind == Kind.SPARK) {
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1, true, true));
            level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 14, 0.4, 0.7, 0.4, 0.04);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1.0, p.getZ(), 8, 0.35, 0.6, 0.35, 0.02);
        }
        return true;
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
        if (was == Mood.OFF || was == Mood.QUIET) setMood(p, Mood.NORMAL);
        Wisp w = existing(level, p);
        if (w != null) {
            engage(w, p, true);
            return true;
        }
        w = create(level, p, false);
        if (w == null) return false;
        if (!p.getPersistentData().getBoolean(MET)) meet(w, p);
        else w.tell(was == Mood.FOND ? "There you are! Hello." : "Hello again.", false);
        return true;
    }

    /** The wisp with {@code p}, raised if need be (they called it by name, or are talking to it). */
    static Wisp attend(ServerPlayer p) {
        if (!(p.level() instanceof ServerLevel level)) return null;
        Wisp w = existing(level, p);
        if (w != null) return w;
        w = create(level, p, false);
        if (w != null) meet(w, p);
        return w;
    }

    static Wisp existing(ServerLevel level, ServerPlayer p) {
        UUID id = LIVE.get(p.getUUID());
        if (id != null && level.getEntity(id) instanceof Wisp w && w.isAlive() && !w.leaving() && p.getUUID().equals(w.owner())) return w;
        return null;
    }

    /** {@code brief}: it only says its one thing and goes (a player who sent it away). */
    private static Wisp create(ServerLevel level, ServerPlayer p, boolean brief) {
        Wisp w = HostEntities.WISP.get().create(level);
        if (w == null) return null;
        var at = Wisp.spot(p, 0);
        w.moveTo(at.x, at.y, at.z, p.getYRot(), 0);
        Mood mood = mood(p);
        w.setBrief(brief);
        w.setOwner(p, stayTicks(brief ? Mood.QUIET : mood == Mood.OFF ? Mood.NORMAL : mood));
        if (mood == Mood.FOND) w.setChatty(2);
        level.addFreshEntity(w);
        LIVE.put(p.getUUID(), w.getUUID());
        return w;
    }

    // ---------------------------------------------------------------- what it notices

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 20 != 7 || !CineConfig.WISP.get() || !CineConfig.ENABLED.get()) return;
        int tc = e.getServer().getTickCount();
        for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) {
            if (p.isSpectator() || !p.isAlive() || !(p.level() instanceof ServerLevel level)) continue;
            Mood mood = mood(p);
            if (mood == Mood.OFF) continue;
            long now = level.getGameTime();
            Long guide = GUIDE.get(p.getUUID());
            if (guide != null && now >= guide) {
                GUIDE.remove(p.getUUID());
                Grave g = GRAVES.get(p.getUUID());
                String where = g == null ? null : where(p, g.dim(), g.at());
                if (where != null) warn(p, Kind.DEATH, where);
            }
            if (CineConfig.WISP_SENSES.get()) urgentSenses(level, p);
            if (tc % 40 == 7) {
                scout(level, p);
                vitals(level, p);
                if (mood != Mood.QUIET) {
                    held(p);
                    if (CineConfig.WISP_SENSES.get()) smallSenses(level, p, mood);
                    visit(level, p, mood);
                }
            }
            if (tc % 200 == 7 && CineConfig.WISP_SENSES.get() && (mood == Mood.FOND || existing(level, p) != null) && mood != Mood.QUIET) scanNearby(level, p);
        }
    }

    /** Things that are happening this second: a creeper hissing behind them, no air. */
    private static void urgentSenses(ServerLevel level, ServerPlayer p) {
        if (p.isCreative()) return;
        if (p.isEyeInFluid(FluidTags.WATER) && p.getAirSupply() < 60 && !p.canBreatheUnderwater()) warn(p, Kind.AIR);
        for (Creeper c : level.getEntitiesOfClass(Creeper.class, p.getBoundingBox().inflate(7), c -> c.isAlive() && c.getSwelling(1F) > 0.05F)) {
            Vec3 to = c.position().subtract(p.position()).normalize();
            if (p.getLookAngle().dot(to) < 0.3) {
                warn(p, Kind.CREEPER);
                return;
            }
        }
    }

    /** Small matters a player who likes it would like to hear: worn gear, hunger, dusk, a storm. */
    private static void smallSenses(ServerLevel level, ServerPlayer p, Mood mood) {
        if (p.isCreative()) return;
        for (ItemStack s : worn(p))
            if (s.isDamageableItem() && s.getMaxDamage() > 60 && s.getDamageValue() >= s.getMaxDamage() * 0.92) {
                if (warn(p, Kind.GEAR, s.getHoverName().getString())) return;
            }
        if (p.getFoodData().getFoodLevel() <= 6) {
            boolean food = false;
            for (ItemStack s : p.getInventory().items) food |= s.isEdible();
            if (!food && warn(p, Kind.HUNGER)) return;
        }
        if (level.dimension() == Level.OVERWORLD) {
            long t = level.getDayTime() % 24000;
            if (t > 11800 && t < 12600 && warn(p, Kind.DUSK)) return;
            if (level.isThundering() && level.canSeeSky(p.blockPosition())) warn(p, Kind.STORM);
        }
    }

    private static java.util.List<ItemStack> worn(ServerPlayer p) {
        java.util.List<ItemStack> l = new java.util.ArrayList<>(p.getInventory().armor);
        l.add(p.getMainHandItem());
        return l;
    }

    /** Unlooted chests and spawners in the loaded chunks near them. */
    private static void scanNearby(ServerLevel level, ServerPlayer p) {
        Found f = scan(level, p, 28);
        CompoundTag d = p.getPersistentData();
        if (f.spawner() != null && warn(p, Kind.SPAWNER, rel(p, f.spawner()))) return;
        if (f.loot() != null && d.getLong(SENSED) != f.loot().asLong() && warn(p, Kind.LOOT, rel(p, f.loot()))) d.putLong(SENSED, f.loot().asLong());
    }

    /** The nearest spawner and the nearest chest or barrel not yet looted (its loot table is still on it), within {@code r} blocks. */
    record Found(BlockPos spawner, BlockPos loot, int hostile) {}

    static Found scan(ServerLevel level, ServerPlayer p, int r) {
        BlockPos spawner = null, loot = null;
        double bs = Double.MAX_VALUE, bl = Double.MAX_VALUE;
        int cx0 = (p.getBlockX() - r) >> 4, cx1 = (p.getBlockX() + r) >> 4, cz0 = (p.getBlockZ() - r) >> 4, cz1 = (p.getBlockZ() + r) >> 4;
        for (int cx = cx0; cx <= cx1; cx++)
            for (int cz = cz0; cz <= cz1; cz++) {
                LevelChunk ch = level.getChunkSource().getChunkNow(cx, cz);
                if (ch == null) continue;
                for (BlockEntity be : ch.getBlockEntities().values()) {
                    double d = be.getBlockPos().distSqr(p.blockPosition());
                    if (d > (double) r * r) continue;
                    if (be instanceof SpawnerBlockEntity) {
                        if (d < bs) {
                            bs = d;
                            spawner = be.getBlockPos();
                        }
                    } else if (be instanceof RandomizableContainerBlockEntity && d < bl && be.saveWithoutMetadata().contains("LootTable")) {
                        bl = d;
                        loot = be.getBlockPos();
                    }
                }
            }
        int hostile = level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(24), m -> m instanceof Enemy && m.isAlive() && !m.getPersistentData().contains(Units.KIND)).size();
        return new Found(spawner, loot, hostile);
    }

    /** "about 15 blocks north, below you". */
    static String rel(ServerPlayer p, BlockPos at) {
        double dx = at.getX() + 0.5 - p.getX(), dz = at.getZ() + 0.5 - p.getZ(), dy = at.getY() - p.getY(), d = Math.hypot(dx, dz);
        String v = dy < -4 ? ", below you" : dy > 4 ? ", above you" : "";
        if (d < 4) return dy < -4 ? "right beneath you" : dy > 4 ? "right above you" : "right by you";
        return "about " + Math.max(5, Math.round(d / 5) * 5) + " blocks " + compass(p, at.getX() + 0.5, at.getZ() + 0.5) + v;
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
        if (now < d.getLong(NEXT) || existing(level, p) != null || busy(level, p)) return;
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
        if (rider != null && rider.distanceTo(p) < 48) warn(p, Kind.RIDERNEAR);
    }

    /** Nearly dead in a fight: it spares a spark. */
    private static void vitals(ServerLevel level, ServerPlayer p) {
        if (p.getHealth() > Math.min(6F, p.getMaxHealth() * 0.3F) || p.isCreative()) return;
        if (level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(14), m -> m instanceof Enemy && m.isAlive() && m.getTarget() == p).isEmpty()) return;
        warn(p, Kind.SPARK);
    }

    /** A Summoner Scroll in hand: a remark (only if it is already with them). */
    private static void held(ServerPlayer p) {
        for (ItemStack s : new ItemStack[]{p.getMainHandItem(), p.getOffhandItem()}) {
            var key = ForgeRegistries.ITEMS.getKey(s.getItem());
            if (key != null && key.getPath().contains("summoner_scroll")) {
                warn(p, Kind.SCROLL);
                return;
            }
        }
    }

    /** One of his fell to this player: now and then, a cheer. */
    public static void kill(ServerPlayer p) {
        CompoundTag d = p.getPersistentData();
        int n = d.getInt(KILLS) + 1;
        d.putInt(KILLS, n);
        if (n % 25 == 0) warn(p, Kind.CHEER);
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) GRAVES.put(p.getUUID(), new Grave(p.level().dimension(), p.blockPosition()));
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && GRAVES.containsKey(p.getUUID())) GUIDE.put(p.getUUID(), p.serverLevel().getGameTime() + 100);
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent e) {
        LIVE.remove(e.getEntity().getUUID());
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
        return GRAVES.get(p.getUUID());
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
        else line = "Burning. A rider could come any night now. Or any time, in the Nether.";
        long wait = SoulRiders.waitTicks(p);
        if (f >= 1.0 && wait > 0) line = "Burning, but he sent one lately. Not for another " + (wait / 1200 + 1) + " minutes.";
        int filled = (int) Math.min(10, Math.round(f * 10));
        String bar = "▮".repeat(filled) + "▯".repeat(10 - filled);
        w.tell(line, true);
        p.displayClientMessage(Component.literal("Helvar's attention: " + heat + " / " + need + "  " + bar).withStyle(f >= 1 ? ChatFormatting.RED : f >= 0.5 ? ChatFormatting.GOLD : ChatFormatting.AQUA), true);
    }

    /** What a player says (in chat when it is named or is listening, or {@code /wisp ask}) goes to {@link WispMind}. */
    @SubscribeEvent
    public static void chat(ServerChatEvent e) {
        ServerPlayer p = e.getPlayer();
        if (!CineConfig.WISP.get() || !(p.level() instanceof ServerLevel level)) return;
        String msg = e.getRawText();
        Wisp w = existing(level, p);
        boolean named = WispTalk.named(msg);
        if (!named && (w == null || !w.listening())) return;
        p.getServer().execute(() -> WispMind.hear(p, msg, named));
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("wisp").executes(c -> call(c.getSource().getPlayerOrException()) ? 1 : 0);
        root.then(Commands.literal("off").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            setMood(p, Mood.OFF);
            UUID id = LIVE.get(p.getUUID());
            if (id != null && p.level() instanceof ServerLevel l && l.getEntity(id) instanceof Wisp w) w.dismiss("Understood. /wisp, or call me by name, if you change your mind.");
            c.getSource().sendSuccess(() -> Component.literal("Your Wisp will not appear. (/wisp brings it back.)"), false);
            return 1;
        }));
        root.then(Commands.literal("on").executes(c -> mood(c.getSource().getPlayerOrException(), Mood.NORMAL, c.getSource(), "Your Wisp may appear again: for warnings, and now and then for a visit.")));
        root.then(Commands.literal("quiet").executes(c -> mood(c.getSource().getPlayerOrException(), Mood.QUIET, c.getSource(), "Your Wisp will only come for something urgent.")));
        root.then(Commands.literal("chatty").executes(c -> mood(c.getSource().getPlayerOrException(), Mood.FOND, c.getSource(), "Your Wisp will stay longer, chat, and visit more.")));
        root.then(Commands.literal("status").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            c.getSource().sendSuccess(() -> Component.literal("Your Wisp is " + mood(p).name().toLowerCase() + " (bond " + p.getPersistentData().getInt(BOND) + "). /wisp on | chatty | quiet | off, or say 'wisp, ...' in chat."), false);
            return 1;
        }));
        root.then(Commands.literal("ask").then(Commands.argument("text", com.mojang.brigadier.arguments.StringArgumentType.greedyString()).executes(c -> {
            WispMind.hear(c.getSource().getPlayerOrException(), com.mojang.brigadier.arguments.StringArgumentType.getString(c, "text"), true);
            return 1;
        })));
        e.getDispatcher().register(root);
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
