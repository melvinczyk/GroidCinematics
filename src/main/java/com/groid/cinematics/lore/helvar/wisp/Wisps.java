package com.groid.cinematics.lore.helvar.wisp;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.lore.helvar.army.HostEntities;
import com.groid.cinematics.lore.helvar.army.SoulRiders;
import com.groid.cinematics.lore.helvar.army.Units;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.RegisterCommandsEvent;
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
 * ({@link #scout}), spares a <i>spark</i> of Regeneration when the player is nearly dead in a fight, leads them back to their <i>grave</i>, and
 * remarks on a Summoner Scroll in hand. Clicking it shows how warm Helvar's attention is ({@link #readout}); sneak-clicking, or {@code /wisp off},
 * sends it away. It is rationed: each kind has its own cooldown, the small remarks share a global gap, and it speaks idly only now and then.
 */
public final class Wisps {
    /** What it reacts to. {@code critical}: said whatever else it said lately; {@code summons}: raises a wisp if none is with the player; {@code cool}: seconds before it says this kind again. */
    public enum Kind {
        MUSTER(true, true, 45), HOST(true, true, 90), RIDER(true, true, 60), RIDERNEAR(true, true, 150), ENVOY(true, true, 60), CLONE(true, true, 60),
        WARM(false, true, 300), HOT(true, true, 300), CAMP(true, true, 120), HOUNDS(true, true, 90), DEATH(true, true, 5),
        STANDARD(false, true, 150), BINDER(false, true, 150), CLERK(false, true, 150), DRUMMER(false, true, 200), BEAST(false, true, 150),
        SPARK(true, true, 360), SCROLL(false, false, 1200), CHEER(false, false, 240);

        final boolean critical, summons;
        final int cool;

        Kind(boolean critical, boolean summons, int cool) {
            this.critical = critical;
            this.summons = summons;
            this.cool = cool;
        }
    }

    private static final String MET = "GroidWispMet", CD = "GroidWispCd_", OFF = "GroidWispOff", MUTE = "GroidWispMute", GAP = "GroidWispGap", KILLS = "GroidWispKills";
    private static final int MUTE_TICKS = 20 * 60 * 10, GAP_TICKS = 20 * 25;
    private static final Map<UUID, UUID> LIVE = new HashMap<>();           // player -> their wisp
    private record Grave(ResourceKey<Level> dim, BlockPos at) {}
    private static final Map<UUID, Grave> GRAVES = new HashMap<>();
    private static final Map<UUID, Long> GUIDE = new HashMap<>();          // player -> when to point at their grave

    private Wisps() {}

    // ---------------------------------------------------------------- lines (short; it is a bubble)

    private static final String[] GREET = {
            "Oh! You can see me. Lovely.",
            "I'm a wisp. Helvar never wrote me down, and I'd like to keep it that way.",
            "Click me for your heat. Sneak-click and I'll leave you be."};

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
        };
    }

    private static final String[] IDLE = {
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

    /** A remark for a quiet moment, fitted to what the player is doing if anything is worth it. */
    public static String idle(RandomSource r, net.minecraft.world.entity.player.Player p) {
        if (p.getHealth() < p.getMaxHealth() * 0.5F && r.nextInt(3) == 0) return "You look a bit peaky. Eat something?";
        if (p.level().isNight() && r.nextInt(4) == 0) return "Nice night for it. Any night is, when you're a light.";
        return IDLE[r.nextInt(IDLE.length)];
    }

    public static String goodbye(RandomSource r) {
        return BYE[r.nextInt(BYE.length)];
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
        if (data.getBoolean(OFF) || now < data.getLong(MUTE) || now < data.getLong(CD + kind.name())) return false;
        if (!kind.critical && now < data.getLong(GAP)) return false;
        Wisp w = existing(level, p);
        if (w == null) {
            if (!kind.summons) return false;
            w = create(level, p);
            if (w == null) return false;
        }
        data.putLong(CD + kind.name(), now + 20L * kind.cool);
        data.putLong(GAP, now + GAP_TICKS);
        if (!data.getBoolean(MET)) {
            data.putBoolean(MET, true);
            for (String g : GREET) w.tell(g, false);
        }
        String[] pool = pool(kind);
        String text = pool[level.random.nextInt(pool.length)];
        if (text.contains("%s")) text = String.format(text, fmt.length > 0 ? fmt[0] : "somewhere");
        w.tell(text, false);
        w.stay(20 * CineConfig.WISP_STAY.get());
        if (mark != null && mark.isAlive()) mark.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0, false, false));
        if (kind == Kind.SPARK) {
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1, true, true));
            level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 14, 0.4, 0.7, 0.4, 0.04);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1.0, p.getZ(), 8, 0.35, 0.6, 0.35, 0.02);
        }
        return true;
    }

    /** Test / {@code /wisp}: a wisp beside {@code p} (unmuting it). */
    public static boolean call(ServerPlayer p) {
        if (!(p.level() instanceof ServerLevel level)) return false;
        p.getPersistentData().putBoolean(OFF, false);
        p.getPersistentData().putLong(MUTE, 0);
        Wisp w = existing(level, p);
        if (w != null) {
            w.stay(20 * CineConfig.WISP_STAY.get());
            return true;
        }
        w = create(level, p);
        if (w == null) return false;
        if (!p.getPersistentData().getBoolean(MET)) {
            p.getPersistentData().putBoolean(MET, true);
            for (String g : GREET) w.tell(g, false);
        } else w.tell("Hello again.", false);
        return true;
    }

    private static Wisp existing(ServerLevel level, ServerPlayer p) {
        UUID id = LIVE.get(p.getUUID());
        if (id != null && level.getEntity(id) instanceof Wisp w && w.isAlive() && !w.leaving() && p.getUUID().equals(w.owner())) return w;
        return null;
    }

    private static Wisp create(ServerLevel level, ServerPlayer p) {
        Wisp w = HostEntities.WISP.get().create(level);
        if (w == null) return null;
        var at = Wisp.spot(p, 0);
        w.moveTo(at.x, at.y, at.z, p.getYRot(), 0);
        w.setOwner(p, 20 * CineConfig.WISP_STAY.get());
        level.addFreshEntity(w);
        LIVE.put(p.getUUID(), w.getUUID());
        return w;
    }

    // ---------------------------------------------------------------- what it notices

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 20 != 7 || !CineConfig.WISP.get() || !CineConfig.ENABLED.get()) return;
        for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) {
            if (p.isSpectator() || !p.isAlive() || !(p.level() instanceof ServerLevel level)) continue;
            long now = level.getGameTime();
            Long guide = GUIDE.get(p.getUUID());
            if (guide != null && now >= guide) {
                GUIDE.remove(p.getUUID());
                Grave g = GRAVES.get(p.getUUID());
                String where = g == null ? null : where(p, g);
                if (where != null) warn(p, Kind.DEATH, where);
            }
            if (e.getServer().getTickCount() % 40 == 7) {
                scout(level, p);
                vitals(level, p);
                held(p);
            }
        }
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
    private static String where(ServerPlayer p, Grave g) {
        if (p.level().dimension() != g.dim()) return "in the " + (g.dim() == Level.NETHER ? "Nether" : g.dim() == Level.OVERWORLD ? "Overworld" : g.dim().location().getPath());
        double d = Math.hypot(g.at().getX() - p.getX(), g.at().getZ() - p.getZ());
        if (d < 24) return null;
        return Math.round(d / 5) * 5 + " blocks " + compass(p, g.at().getX(), g.at().getZ());
    }

    // ---------------------------------------------------------------- the reading, the sending away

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

    /** Sneak-clicked: it goes, and stays away for a while. */
    public static void dismissed(Wisp w, ServerPlayer p) {
        p.getPersistentData().putLong(MUTE, p.serverLevel().getGameTime() + MUTE_TICKS);
        w.dismiss("Fine, fine. I'll go. /wisp if you want me back.");
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("wisp").executes(c -> call(c.getSource().getPlayerOrException()) ? 1 : 0);
        root.then(Commands.literal("off").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            p.getPersistentData().putBoolean(OFF, true);
            UUID id = LIVE.get(p.getUUID());
            if (id != null && p.level() instanceof ServerLevel l && l.getEntity(id) instanceof Wisp w) w.dismiss("Understood. /wisp if you change your mind.");
            c.getSource().sendSuccess(() -> Component.literal("Your Wisp will not appear. (/wisp brings it back.)"), false);
            return 1;
        }));
        root.then(Commands.literal("on").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            p.getPersistentData().putBoolean(OFF, false);
            p.getPersistentData().putLong(MUTE, 0);
            c.getSource().sendSuccess(() -> Component.literal("Your Wisp may appear again."), false);
            return 1;
        }));
        e.getDispatcher().register(root);
    }

    /** The compass word from {@code p} toward (x, z). */
    public static String compass(ServerPlayer p, double x, double z) {
        double deg = Math.toDegrees(Math.atan2(z - p.getZ(), x - p.getX()));
        String[] w = {"east", "south-east", "south", "south-west", "west", "north-west", "north", "north-east"};
        return w[Math.floorMod((int) Math.round(deg / 45.0), 8)];
    }
}
