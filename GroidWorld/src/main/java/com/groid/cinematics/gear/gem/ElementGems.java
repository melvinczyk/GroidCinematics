package com.groid.cinematics.gear.gem;

import com.groid.cinematics.gear.armor.power.MoveDamage;
import com.groid.cinematics.gear.armor.power.Powers;
import com.groid.cinematics.vfx.Vfx;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * GROID: what the element gems do (docs/proposals/ENDGAME_REWARDS.md section 12). A worn gem of the Fallen fork's {@code fallen_gems_affixes:element/<id>} (read
 * from the sockets of the armor, the main hand and the off hand) gives its wearer an <b>aura</b> (an attached effect, {@code vfx/gem/<id>/aura}) and an
 * <b>ability</b> that goes off by itself on a cooldown whenever a foe is near. The stats of the gem are the fork's own data; this is the part data cannot do.
 * <ul>
 * <li><b>Damage</b> is a percent of the wearer's real hit per blow ({@code gem.<id>} in {@link MoveDamage}, so {@code /groid moves set gem.fire 150} retunes it),
 * written to the table of {@code MoveDamage}: about 130% of a hit per cast on one target under 8 s, 200% to 15 s. <b>Nothing here is a share of a foe's health</b>:
 * a tick of Pestilence is a few percent of the wearer's hit, so it cannot melt a boss however many ticks land.</li>
 * <li><b>Purity</b> (epic, mythic, ancient: the best of that element's gems): +20% damage and 10% off the cooldown each step. <b>Resonance</b>: every further gem
 * of one element anywhere on the wearer takes 8% off the cooldown (never past 40%) and widens the ability 5% (never past 30%).</li>
 * </ul>
 */
public final class ElementGems {
    private ElementGems() {}

    static final String PREFIX = "fallen_gems_affixes:element/";
    private static final GemElement[] ELS = GemElement.values();
    private static final String[] RARITIES = {"epic", "mythic", "ancient"};

    /** What a player wears: gems and best purity per element, the tick each ability is next ready, when the aura was last sent. */
    static final class State {
        final int[] count = new int[ELS.length], rarity = new int[ELS.length];
        final long[] ready = new long[ELS.length];
        long scanned = -100, aura = -100;
        boolean any;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    /** {@code /groid gem}: elements given to a player by hand (for the dev client, which has no Apotheosis to socket a gem): {count, rarity} per element. */
    private static final Map<UUID, int[][]> FORCED = new HashMap<>();
    private static long tick;

    private record Task(long due, ServerPlayer p, Runnable r) {}

    private static final List<Task> TASKS = new ArrayList<>();
    private record Plague(UUID owner, int left, boolean spread, float mult) {}

    private static final Map<UUID, Plague> PLAGUE = new HashMap<>();

    /** Runs {@code r} {@code delay} ticks from now, if the wearer is still there. */
    private static void later(ServerPlayer p, int delay, Runnable r) {
        TASKS.add(new Task(tick + Math.max(0, delay), p, r));
    }

    // ------------------------------------------------------------------------------------------------------------------------ what is worn

    private static State state(ServerPlayer p, long now) {
        State s = STATES.computeIfAbsent(p.getUUID(), k -> new State());
        if (now - s.scanned < 20) return s;
        s.scanned = now;
        java.util.Arrays.fill(s.count, 0);
        java.util.Arrays.fill(s.rarity, 0);
        int[][] forced = FORCED.get(p.getUUID());
        if (forced != null) {
            for (int i = 0; i < ELS.length; i++) {
                s.count[i] = forced[0][i];
                s.rarity[i] = forced[1][i];
            }
        } else {
            for (EquipmentSlot slot : EquipmentSlot.values()) read(p.getItemBySlot(slot), s);
        }
        s.any = false;
        for (int c : s.count) s.any |= c > 0;
        return s;
    }

    /** The gems socketed in a stack as Apotheosis keeps them: {@code affix_data.gems}, each a gem stack with its {@code gem} id and {@code affix_data.rarity}. */
    private static void read(ItemStack stack, State s) {
        CompoundTag t = stack.getTag();
        if (t == null || !t.contains("affix_data", 10)) return;
        ListTag gems = t.getCompound("affix_data").getList("gems", 10);
        for (int i = 0; i < gems.size(); i++) {
            CompoundTag g = gems.getCompound(i).getCompound("tag");
            String id = g.getString("gem");
            if (!id.startsWith(PREFIX)) continue;
            GemElement e = GemElement.of(id.substring(PREFIX.length()));
            if (e == null) continue;
            String r = g.getCompound("affix_data").getString("rarity").replace("apotheosis:", "");
            int rank = Math.max(0, java.util.Arrays.asList(RARITIES).indexOf(r));
            s.count[e.ordinal()]++;
            s.rarity[e.ordinal()] = Math.max(s.rarity[e.ordinal()], rank);
        }
    }

    private static float mult(State s, int e) {
        return 1F + 0.2F * s.rarity[e];
    }

    private static float widen(State s, int e) {
        return 1F + Math.min(0.30F, 0.05F * (s.count[e] - 1));
    }

    /** Ticks between casts: purity 10% off a step, each further gem 8% (the whole never under 40% of the base). */
    static int cooldown(State s, int e) {
        float f = (1F - 0.1F * s.rarity[e]) * (1F - Math.min(0.40F, 0.08F * (s.count[e] - 1)));
        return Math.round(ELS[e].cooldown * 20 * Math.max(0.4F, f));
    }

    // ------------------------------------------------------------------------------------------------------------------------ the tick

    @SubscribeEvent
    public static void serverTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        tick++;
        for (Iterator<Task> it = TASKS.iterator(); it.hasNext(); ) {
            Task t = it.next();
            if (tick < t.due) continue;
            it.remove();
            if (t.p.isAlive() && !t.p.hasDisconnected()) t.r.run();
        }
        if (tick % 20 == 0 && !PLAGUE.isEmpty()) plagueTick(e.getServer());
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || !p.isAlive() || p.isSpectator()) return;
        long now = p.level().getGameTime();
        if ((now + p.getId()) % 10 != 0) return;
        State s = state(p, now);
        if (!s.any) return;
        for (int i = 0; i < ELS.length; i++) {
            if (s.count[i] == 0) continue;
            GemElement el = ELS[i];
            if (now - s.aura >= 30) Vfx.on(p, "gem/" + el.id() + "/aura", 0, 0, 0).tint(el.tint, el.tint2).send();
            if (now < s.ready[i]) continue;
            List<LivingEntity> foes = foes(p, el.range * widen(s, i));
            if (foes.isEmpty()) continue;
            s.ready[i] = now + cooldown(s, i);
            cast(p, el, foes, s, i);
        }
        if (now - s.aura >= 30) s.aura = now;
    }

    private static List<LivingEntity> foes(ServerPlayer p, double range) {
        List<LivingEntity> f = new ArrayList<>(Powers.foes(p, p.position(), range, 5));
        f.sort(Comparator.comparingDouble(v -> v.distanceToSqr(p)));
        return f;
    }

    // ------------------------------------------------------------------------------------------------------------------------ the abilities

    /** One blow of {@code el}'s ability: its percent of the wearer's real hit (the table of {@link MoveDamage}), the purity's multiplier on it. */
    private static boolean hit(ServerPlayer p, LivingEntity v, GemElement el, float mult, Vec3 from, double push, double lift) {
        float written = MoveDamage.defaultOf(el.move()) * 8F / 100F;   // as written if the file has not been read: the same percent of an 8 hit
        return Powers.hitAs(p, v, el.move(), mult, written, from, push, lift);
    }

    private static void fx(ServerLevel lv, GemElement el, String name, Vec3 at) {
        Vfx.at(lv, "gem/" + el.id() + "/" + name, at).tint(el.tint, el.tint2).send();
    }

    private static void sound(ServerLevel lv, Vec3 at, net.minecraft.sounds.SoundEvent s, float vol, float pitch) {
        lv.playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, vol, pitch);
    }

    /** Goes off: the ability of {@code el} on these foes (nearest first). */
    static void cast(ServerPlayer p, GemElement el, List<LivingEntity> foes, State s, int e) {
        ServerLevel lv = (ServerLevel) p.level();
        float m = mult(s, e), w = widen(s, e);
        switch (el) {
            case LIGHTNING -> lightning(p, lv, el, foes, m);
            case FIRE -> fire(p, lv, el, foes, m, w);
            case ICE -> ice(p, lv, el, foes, m);
            case WATER -> water(p, lv, el, foes, m, w);
            case STONE -> stone(p, lv, el, foes, m, w, s.rarity[e]);
            case SWAMP -> swamp(p, lv, el, foes, m);
            case NATURE -> nature(p, lv, el, foes, m, s.rarity[e]);
            case BLOOD -> blood(p, lv, el, foes, m);
            case WIND -> wind(p, lv, el, foes, m, w);
            case SHADOW -> shadow(p, lv, el, foes, m);
            case ENDER -> ender(p, lv, el, foes, m, w);
        }
    }

    /** Stormcaller: a bolt from the sky on each of the three nearest, each leaping to a second foe. */
    private static void lightning(ServerPlayer p, ServerLevel lv, GemElement el, List<LivingEntity> foes, float m) {
        for (int i = 0; i < Math.min(3, foes.size()); i++) {
            LivingEntity t = foes.get(i);
            int n = i;
            later(p, n * 4, () -> {
                if (!t.isAlive()) return;
                Vec3 at = t.position();
                Vfx.at(lv, "gem/lightning/bolt", at.add(0, 16, 0)).to(at.add(0, 1, 0)).tint(el.tint, el.tint2).send();
                fx(lv, el, "cast", at);
                sound(lv, at, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.7F, 1.5F);
                hit(p, t, el, m, p.position(), 0.2, 0.15);
                for (LivingEntity o : Powers.foes(p, at, 7, 3)) {
                    if (o == t) continue;
                    Vfx.at(lv, "gem/lightning/chain", at.add(0, 1, 0)).to(o.position().add(0, 1, 0)).tint(el.tint, el.tint2).send();
                    fx(lv, el, "cast", o.position());
                    hit(p, o, el, m, at, 0.1, 0.1);
                    break;
                }
            });
        }
    }

    /** Pillars of Cinder: a marked ring under up to six foes, then a column of fire where each stood. */
    private static void fire(ServerPlayer p, ServerLevel lv, GemElement el, List<LivingEntity> foes, float m, float w) {
        for (int i = 0; i < Math.min(6, foes.size()); i++) {
            LivingEntity t = foes.get(i);
            Vec3 mark = Powers.floor(lv, t.position());
            fx(lv, el, "mark", mark);
            later(p, 14 + i * 2, () -> {
                Vec3 at = t.isAlive() ? Powers.floor(lv, t.position()) : mark;
                fx(lv, el, "pillar", at);
                sound(lv, at, SoundEvents.BLAZE_SHOOT, 0.8F, 0.6F);
                for (LivingEntity v : Powers.foes(p, at, 2.4 * w, 3)) {
                    if (hit(p, v, el, m, at, 0, 0.7)) v.setSecondsOnFire(3);
                }
            });
        }
    }

    /** Glacier: a line of spikes breaking out of the ground toward the nearest foe, freezing what they catch. */
    private static void ice(ServerPlayer p, ServerLevel lv, GemElement el, List<LivingEntity> foes, float m) {
        Vec3 dir = foes.get(0).position().subtract(p.position()).multiply(1, 0, 1);
        dir = dir.lengthSqr() < 1e-4 ? p.getLookAngle().multiply(1, 0, 1) : dir;
        Vec3 d = dir.normalize();
        Set<UUID> struck = new HashSet<>();
        for (int i = 1; i <= 9; i++) {
            Vec3 at = Powers.floor(lv, p.position().add(d.scale(i * 1.6)));
            later(p, i * 2, () -> {
                fx(lv, el, "spike", at);
                sound(lv, at, SoundEvents.GLASS_BREAK, 0.5F, 1.4F);
                for (LivingEntity v : Powers.foes(p, at, 2.0, 3)) {
                    if (!struck.add(v.getUUID())) continue;
                    hit(p, v, el, m, at, 0, 0.55);
                    v.setTicksFrozen(v.getTicksRequiredToFreeze() + 80);
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3));
                }
            });
        }
    }

    /** Tidal Wave: one great wave out toward the nearest foe, lifting and throwing everything it meets. */
    private static void water(ServerPlayer p, ServerLevel lv, GemElement el, List<LivingEntity> foes, float m, float w) {
        Vec3 dir = foes.get(0).position().subtract(p.position()).multiply(1, 0, 1);
        Vec3 d = (dir.lengthSqr() < 1e-4 ? p.getLookAngle().multiply(1, 0, 1) : dir).normalize();
        Set<UUID> struck = new HashSet<>();
        sound(lv, p.position(), SoundEvents.GENERIC_SPLASH, 1.2F, 0.5F);
        for (int i = 0; i < 24; i++) {
            Vec3 at = Powers.floor(lv, p.position().add(d.scale(2 + i * 0.7)));
            later(p, i, () -> {
                Vfx.at(lv, "gem/water/crest", at).dir(d).tint(el.tint, el.tint2).scale(1.0 * w).send();
                for (LivingEntity v : Powers.foes(p, at, 3.2 * w, 3)) {
                    if (!struck.add(v.getUUID())) continue;
                    hit(p, v, el, m, at.subtract(d), 1.4, 0.9);
                }
            });
        }
    }

    /** Quake: the ground rings out from the wearer, throws up what stands on it, and gives them a shell of absorption. */
    private static void stone(ServerPlayer p, ServerLevel lv, GemElement el, List<LivingEntity> foes, float m, float w, int rarity) {
        Vec3 at = Powers.floor(lv, p.position());
        fx(lv, el, "quake", at);
        Powers.shake(lv, at, 12F, 0.5F, 12);
        sound(lv, at, SoundEvents.GENERIC_EXPLODE, 0.6F, 0.6F);
        for (LivingEntity v : Powers.foes(p, at, 7.4 * w, 4)) hit(p, v, el, m, at, 0.5, 0.9);
        p.setAbsorptionAmount(Math.max(p.getAbsorptionAmount(), Math.min(p.getMaxHealth() * (0.08F + 0.04F * rarity), 40F)));
    }

    /** Pestilence: a plague on the nearest foes that ticks for six seconds, and jumps once to the foes about one that dies of it. */
    private static void swamp(ServerPlayer p, ServerLevel lv, GemElement el, List<LivingEntity> foes, float m) {
        for (int i = 0; i < Math.min(6, foes.size()); i++) {
            PLAGUE.put(foes.get(i).getUUID(), new Plague(p.getUUID(), 6, false, m));
            Vfx.on(foes.get(i), "gem/swamp/plague", 0, 0, 0).tint(el.tint, el.tint2).send();
        }
        sound(lv, p.position(), SoundEvents.SLIME_SQUISH, 0.8F, 0.6F);
    }

    private static void plagueTick(net.minecraft.server.MinecraftServer server) {
        for (Iterator<Map.Entry<UUID, Plague>> it = PLAGUE.entrySet().iterator(); it.hasNext(); ) {
            var en = it.next();
            Plague pl = en.getValue();
            ServerPlayer owner = server.getPlayerList().getPlayer(pl.owner);
            Entity v = null;
            for (ServerLevel l : server.getAllLevels()) if ((v = l.getEntity(en.getKey())) != null) break;
            if (owner == null || !(v instanceof LivingEntity victim) || !victim.isAlive()) {
                it.remove();
                continue;
            }
            hit(owner, victim, GemElement.SWAMP, pl.mult, victim.position(), 0, 0);
            Vfx.on(victim, "gem/swamp/plague", 0, 0, 0).tint(GemElement.SWAMP.tint, GemElement.SWAMP.tint2).send();
            if (pl.left <= 1) it.remove();
            else en.setValue(new Plague(pl.owner, pl.left - 1, pl.spread, pl.mult));
        }
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (dead.level().isClientSide) return;
        Plague pl = PLAGUE.remove(dead.getUUID());
        if (pl == null || pl.spread || pl.left <= 1) return;
        ServerPlayer owner = dead.getServer().getPlayerList().getPlayer(pl.owner);
        if (owner == null) return;
        int n = 0;
        for (LivingEntity v : Powers.foes(owner, dead.position(), 7, 3)) {
            if (v == dead || PLAGUE.containsKey(v.getUUID()) || n >= 3) continue;
            PLAGUE.put(v.getUUID(), new Plague(pl.owner, pl.left, true, pl.mult));   // spread once: what it catches does not spread again
            Vfx.on(v, "gem/swamp/plague", 0, 0, 0).tint(GemElement.SWAMP.tint, GemElement.SWAMP.tint2).send();
            n++;
        }
    }

    /** Verdant Surge: roots up under the nearest foes hold them fast; a bloom mends the wearer and whoever is with them (a tenth of their health). */
    private static void nature(ServerPlayer p, ServerLevel lv, GemElement el, List<LivingEntity> foes, float m, int rarity) {
        for (int i = 0; i < Math.min(5, foes.size()); i++) {
            LivingEntity t = foes.get(i);
            fx(lv, el, "roots", Powers.floor(lv, t.position()));
            Powers.hold(t, 60);
            hit(p, t, el, m, p.position(), 0, 0);
        }
        float part = 0.08F + 0.02F * rarity;
        for (Player o : lv.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(8))) {
            if (o != p && !Powers.isAlly(p, o) && o.getTeam() != p.getTeam()) continue;
            o.heal(o.getMaxHealth() * part);
            Vfx.on(o, "gem/nature/bloom", 0, 0, 0).tint(el.tint, el.tint2).send();
        }
        sound(lv, p.position(), SoundEvents.AZALEA_LEAVES_PLACE, 1F, 0.8F);
    }

    /** Crimson Tithe: four pulses of blood drawn from the foes within reach (the four nearest) into the wearer, who keeps part of what they take. */
    private static void blood(ServerPlayer p, ServerLevel lv, GemElement el, List<LivingEntity> foes, float m) {
        for (int pulse = 0; pulse < 4; pulse++) {
            later(p, pulse * 10, () -> {
                int n = 0;
                for (LivingEntity v : foes(p, 10)) {
                    if (n++ >= 4) break;
                    Vfx.at(lv, "gem/blood/drain", v.position().add(0, 1, 0)).to(p).tint(el.tint, el.tint2).send();
                    if (hit(p, v, el, m, p.position(), 0, 0))
                        p.heal(Math.min(p.getMaxHealth() * 0.04F, Powers.damage(p, el.move(), MoveDamage.defaultOf(el.move()) * 8F / 100F) * m * 0.3F));
                }
            });
        }
        sound(lv, p.position(), SoundEvents.WARDEN_HEARTBEAT, 1F, 0.8F);
    }

    /** Cyclone: a tornado on the nearest foe that draws in and throws up what is near it for three seconds. */
    private static void wind(ServerPlayer p, ServerLevel lv, GemElement el, List<LivingEntity> foes, float m, float w) {
        Vec3 c = Powers.floor(lv, foes.get(0).position());
        Vfx.at(lv, "gem/wind/cyclone", c).tint(el.tint, el.tint2).scale(w).send();
        sound(lv, c, SoundEvents.ELYTRA_FLYING, 1.4F, 0.5F);
        for (int i = 0; i < 12; i++) {
            later(p, i * 5, () -> {
                for (LivingEntity v : Powers.foes(p, c, 4.6 * w, 6)) {
                    hit(p, v, el, m, c, 0, 0);
                    Vec3 in = c.subtract(v.position()).multiply(1, 0, 1);
                    in = in.lengthSqr() < 1e-3 ? Vec3.ZERO : in.normalize().scale(0.22);
                    v.setDeltaMovement(in.x, 0.5, in.z);
                    v.hurtMarked = true;
                }
            });
        }
    }

    /** Umbral Clones: afterimages cut the three nearest three times each, out of the dark; the wearer slips out of sight and moves quick for two seconds. */
    private static void shadow(ServerPlayer p, ServerLevel lv, GemElement el, List<LivingEntity> foes, float m) {
        fx(lv, el, "vanish", p.position());
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 40, 0, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 2, false, false));
        sound(lv, p.position(), SoundEvents.ENDERMAN_TELEPORT, 0.8F, 0.6F);
        for (int i = 0; i < Math.min(3, foes.size()); i++) {
            LivingEntity t = foes.get(i);
            for (int k = 0; k < 3; k++) {
                later(p, 4 + i * 3 + k * 6, () -> {
                    if (!t.isAlive()) return;
                    fx(lv, el, "slash", t.position());
                    sound(lv, t.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 0.7F);
                    hit(p, t, el, m, t.position().add(p.getLookAngle().scale(-1)), 0.15, 0.05);
                });
            }
        }
    }

    /** Rift: a portal opens under the nearest foes and draws everything near it in for 1.5 seconds, then implodes. */
    private static void ender(ServerPlayer p, ServerLevel lv, GemElement el, List<LivingEntity> foes, float m, float w) {
        for (int i = 0; i < Math.min(3, foes.size()); i++) {
            Vec3 c = Powers.floor(lv, foes.get(i).position());
            fx(lv, el, "rift", c);
            sound(lv, c, SoundEvents.PORTAL_TRIGGER, 0.5F, 1.6F);
            for (int k = 0; k < 15; k++) {
                later(p, k * 2, () -> {
                    for (LivingEntity v : Powers.foes(p, c, 6 * w, 4)) {
                        Vec3 in = c.subtract(v.position()).multiply(1, 0, 1);
                        if (in.lengthSqr() < 0.3) continue;
                        in = in.normalize().scale(0.35);
                        v.setDeltaMovement(in.x, v.getDeltaMovement().y, in.z);
                        v.hurtMarked = true;
                    }
                });
            }
            later(p, 32, () -> {
                fx(lv, el, "implode", c);
                sound(lv, c, SoundEvents.GENERIC_EXPLODE, 0.7F, 1.5F);
                for (LivingEntity v : Powers.foes(p, c, 3.6 * w, 4)) hit(p, v, el, m, c, 0.4, 0.5);
            });
        }
    }

    // ------------------------------------------------------------------------------------------------------------------------ passives

    /** Rift's escape: a blow of a quarter of the wearer's health or more halves and blinks them away (it spends the ability's cooldown). Wind: no fall damage. */
    @SubscribeEvent
    public static void hurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.level().isClientSide) return;
        long now = p.level().getGameTime();
        State s = state(p, now);
        int en = GemElement.ENDER.ordinal();
        if (s.count[en] == 0 || now < s.ready[en] || e.getAmount() < p.getMaxHealth() * 0.25F) return;
        Vec3 away = e.getSource().getEntity() != null ? p.position().subtract(e.getSource().getEntity().position()).multiply(1, 0, 1) : p.getLookAngle().scale(-1);
        Vec3 d = away.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : away.normalize();
        for (int dist = 8; dist >= 3; dist--) {
            Vec3 to = p.position().add(d.scale(dist));
            if (!p.level().noCollision(p, p.getBoundingBox().move(to.subtract(p.position())))) continue;
            ServerLevel lv = (ServerLevel) p.level();
            fx(lv, GemElement.ENDER, "implode", p.position());
            p.teleportTo(to.x, to.y, to.z);
            fx(lv, GemElement.ENDER, "implode", to);
            e.setAmount(e.getAmount() * 0.5F);
            s.ready[en] = now + cooldown(s, en);
            List<LivingEntity> foes = foes(p, 12);
            if (!foes.isEmpty()) cast(p, GemElement.ENDER, foes, s, en);
            return;
        }
    }

    @SubscribeEvent
    public static void fall(LivingFallEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (state(p, p.level().getGameTime()).count[GemElement.WIND.ordinal()] > 0) e.setDamageMultiplier(0F);
    }

    @SubscribeEvent
    public static void left(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) {
        STATES.remove(e.getEntity().getUUID());
        FORCED.remove(e.getEntity().getUUID());
    }

    // ------------------------------------------------------------------------------------------------------------------------ command

    /**
     * {@code /groid gem}: {@code give <element> [count] [epic|mythic|ancient]} (what the dev client uses in place of a socketed gem: it counts as worn for
     * the caller until they log out), {@code clear}, {@code cast <element>} (now, ignoring the cooldown, on the foes about the caller).
     */
    public static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var names = java.util.Arrays.stream(ELS).map(GemElement::id).toList();
        var el = Commands.argument("element", com.mojang.brigadier.arguments.StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(names, b));
        root.then(Commands.literal("gem")
                .then(Commands.literal("clear").executes(c -> {
                    FORCED.remove(c.getSource().getPlayerOrException().getUUID());
                    STATES.remove(c.getSource().getPlayerOrException().getUUID());
                    c.getSource().sendSuccess(() -> Component.literal("[gem] cleared"), false);
                    return 1;
                }))
                .then(Commands.literal("give").then(el.executes(c -> give(c.getSource(), c.getArgument("element", String.class), 1, "epic"))
                        .then(Commands.argument("count", IntegerArgumentType.integer(1, 12)).executes(c -> give(c.getSource(), c.getArgument("element", String.class), IntegerArgumentType.getInteger(c, "count"), "epic"))
                                .then(Commands.argument("rarity", com.mojang.brigadier.arguments.StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(RARITIES, b))
                                        .executes(c -> give(c.getSource(), c.getArgument("element", String.class), IntegerArgumentType.getInteger(c, "count"), c.getArgument("rarity", String.class)))))))
                .then(Commands.literal("cast").then(Commands.argument("element", com.mojang.brigadier.arguments.StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(names, b)).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    GemElement e = GemElement.of(c.getArgument("element", String.class));
                    if (e == null) return 0;
                    State s = state(p, p.level().getGameTime());
                    List<LivingEntity> foes = foes(p, 16);
                    if (foes.isEmpty()) {
                        c.getSource().sendFailure(Component.literal("[gem] no foes within 16 blocks"));
                        return 0;
                    }
                    cast(p, e, foes, s, e.ordinal());
                    return 1;
                }))));
    }

    private static int give(CommandSourceStack src, String element, int count, String rarity) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        GemElement e = GemElement.of(element);
        int r = java.util.Arrays.asList(RARITIES).indexOf(rarity);
        if (e == null || r < 0) {
            src.sendFailure(Component.literal("[gem] element or rarity unknown"));
            return 0;
        }
        int[][] f = FORCED.computeIfAbsent(p.getUUID(), k -> new int[2][ELS.length]);
        f[0][e.ordinal()] = count;
        f[1][e.ordinal()] = r;
        STATES.remove(p.getUUID());
        src.sendSuccess(() -> Component.literal("[gem] wearing " + count + " " + rarity + " " + e.id() + " gem(s): " + e.ability), false);
        return 1;
    }
}
