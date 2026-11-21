package com.groid.cinematics.compat.azazel;

import com.benji.netherman.NetherExp;
import com.benji.netherman.entity.AzazelEntity;
import com.benji.netherman.entity.BelieverEntity;
import com.benji.netherman.entity.CrimsonArrowEntity;
import com.groid.cinematics.compat.azazel.AzazelFight.State;
import com.groid.cinematics.compat.azazel.AzazelFight.Zone;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

import static com.groid.cinematics.compat.azazel.AzazelFight.*;

/**
 * More of the Chariot's fight (the owner's choice, 2026-10-28), every one of them made of what is already there: the Cult of Azazel's own
 * entities, items, sounds and his clips, vanilla particles and display entities. Nothing drawn for it.
 * <ul>
 * <li><b>Earthquake</b> ({@link #quake}): lanes drawn from him through each of you, then the floor cracks open down them, the floor's own
 *     block thrown up; it takes whoever is standing on a lane (jump, or step off). The mod's own earthquake breaks blocks, so it is not used.</li>
 * <li><b>Gaze of the Mask</b> ({@link #gaze}): a fan drawn, then a beam from his mask sweeps it, stopped by any block: the Lair's pillars are cover.</li>
 * <li><b>Crimson volley</b> ({@link #volley}): salvos of the mod's Crimson Arrows, and his Splash falling on marked spots, leaving burning pools.</li>
 * <li><b>"You wear my work"</b> ({@link #reclaim}): he calls back the gems set in one of your gear. They are never taken from it: their
 *     likenesses orbit him for fifteen seconds while you are weakened and he is strengthened by what they are worth (their rarity).
 *     Strike the orbiting gems to break them and end it.</li>
 * <li><b>Cult weapons</b> ({@link #arsenal}): his own scythe sweeps a ring round him (jump it), his spear is thrown down a lane, or his
 *     shield floats before him (arrows and bolts do nothing, blows from in front of it half).</li>
 * <li><b>The congregation</b> ({@link #congregation}, from the Mask Cracks): Believers kneel in rows and pray, each prayer healing him
 *     (a gold thread); Manipulators and, from the Mask Falls, Gehinnom Guards come with them.</li>
 * <li><b>Mirror Chariots</b> ({@link #mirrors}, the Mask Falls): two of him ({@link MirrorChariot}) circle the hall casting Smite; a blow
 *     shatters one (it gathers again); only he bleeds gem dust when struck, and now and then he trades places with one.</li>
 * <li><b>Last breath</b> ({@link #lastBreath}, under a tenth of his health): the hall darkens in pulses, he barely rests, Apotheosis every
 *     fifteen seconds.</li>
 * </ul>
 */
public final class AzazelWrath {
    private static final DustParticleOptions CRIMSON = new DustParticleOptions(new Vector3f(0.75F, 0.05F, 0.1F), 1.4F),
            BEAM = new DustParticleOptions(new Vector3f(1F, 0.85F, 0.35F), 1.6F);
    private static final UUID TAKEN_DAMAGE = UUID.fromString("5d0a2e41-7c1b-4f6a-9a33-1b8c2d4e6f01"), TAKEN_ARMOR = UUID.fromString("5d0a2e41-7c1b-4f6a-9a33-1b8c2d4e6f02");
    /** On every display, hitbox and creature this makes: gone if found after a restart. */
    private static final String MADE = "groid_wrath";

    private AzazelWrath() {}

    private static SoundEvent mod(String name) {
        return SoundEvent.createVariableRangeEvent(new ResourceLocation("netherman", name));
    }

    // ------------------------------------------------------------------ Earthquake

    /** Half the width of an Earthquake lane, as drawn and as it strikes. */
    private static final double QUAKE_LANE = 1.3;

    /** Lanes from him through each of you (and two more beside), then the floor cracks open down them. Jump, or step off the lane. */
    static int quake(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        int warn = 30 - phase * 4, run = 14;
        double len = 26;
        float dmg = damage(a, phase) * 0.9F;
        anim(a, "f_strike", Math.round(warn / 0.66F));
        level.playSound(null, a.blockPosition(), mod("wheel_attack"), SoundSource.HOSTILE, 4F, 0.7F);
        Vec3 o = floor(level, a.position());
        List<Vec3> dirs = new ArrayList<>();
        for (Player p : ps) dirs.add(flat(p.position().subtract(o)));
        Vec3 first = dirs.get(0);
        for (int k = -1; k <= 1; k += 2) {
            double ang = Math.atan2(first.z, first.x) + k * Math.toRadians(40);
            dirs.add(new Vec3(Math.cos(ang), 0, Math.sin(ang)));
        }
        for (Vec3 d : dirs) fx(level, AzazelFx.LANE, o, warn, (float) QUAKE_LANE, (float) len, angle(d));
        at(s, now + warn, () -> level.playSound(null, a.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 4F, 0.4F));
        for (Vec3 d : dirs) {
            Set<UUID> hit = new HashSet<>();
            at(s, now + warn, () -> AzazelPaimonFx.cast(a, AzazelPaimonFx.HORIZON, AzazelPaimonFx.ACTIVE, o, floor(level, o.add(d.scale(len))), (float) QUAKE_LANE, run + 24, 2100));
            for (int i = 0; i < run; i++) {
                final double from = len * i / run, to = len * (i + 1) / run;
                final boolean burst = i % 4 == 3;
                at(s, now + warn + i, () -> {
                    for (double x = from; x < to; x += 0.6) {
                        Vec3 p = floor(level, o.add(d.scale(x)));
                        var below = level.getBlockState(BlockPos.containing(p).below());
                        if (!below.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, below), p.x, p.y + 0.2, p.z, 6, 0.35, 0.1, 0.35, 0.25);
                        level.sendParticles(ParticleTypes.LAVA, p.x, p.y + 0.1, p.z, 1, 0.2, 0, 0.2, 0);
                    }
                    Vec3 mid = floor(level, o.add(d.scale((from + to) / 2)));
                    level.playSound(null, BlockPos.containing(mid), SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 1.6F, 0.5F);
                    if (burst) impact(a, mid, 1.8F);
                    Vec3 p0 = o.add(d.scale(from)), p1 = o.add(d.scale(to));
                    for (LivingEntity v : near(level, a, mid, (to - from) / 2 + QUAKE_LANE, 2)) {
                        if (!v.onGround() || !AzazelEdicts.onSegment(v, p0, p1, QUAKE_LANE) || !hit.add(v.getUUID())) continue;
                        hit(a, v, dmg, o, 0.3, 0.75);
                        v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
                    }
                });
            }
        }
        return warn + run + 16;
    }

    // ------------------------------------------------------------------ Gaze of the Mask

    /** A fan drawn on the floor toward one of you, then a beam from his mask sweeps it, stopped by any block (the pillars are cover). */
    static int gaze(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        Player p = ps.get(level.random.nextInt(ps.size()));
        Vec3 dir = flat(p.position().subtract(a.position()));
        double half = Math.toRadians(70), reach = 32;
        int warn = 40 - phase * 6, sweep = 40 - phase * 6;
        float dmg = damage(a, phase) * 0.22F;
        face(a, dir);
        anim(a, "f_cast", warn + sweep + 10);
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 4F, 0.6F);
        fx(level, AzazelFx.FAN, floor(level, a.position()), warn + sweep, (float) half, (float) reach, angle(dir));
        int side = level.random.nextBoolean() ? 1 : -1;
        Map<UUID, Long> last = new java.util.HashMap<>();
        int[] beam = {-1};
        at(s, now + warn, () -> {
            level.playSound(null, a.blockPosition(), SoundEvents.GUARDIAN_ATTACK, SoundSource.HOSTILE, 5F, 0.5F);
            Vec3 eye = a.position().add(0, a.getBbHeight() * 0.62, 0);
            beam[0] = AzazelPaimonFx.cast(a, AzazelPaimonFx.THRONE, AzazelPaimonFx.FOLLOW, eye, eye.add(dir), 0.5F, sweep + 2, 6500);
        });
        for (int t = 0; t < sweep; t++) {
            final int tt = t;
            at(s, now + warn + t, () -> {
                double ang = Math.atan2(dir.z, dir.x) + side * (-half + 2 * half * tt / sweep);
                Vec3 d = new Vec3(Math.cos(ang), 0, Math.sin(ang));
                face(a, d);
                Vec3 eye = a.position().add(0, a.getBbHeight() * 0.62, 0);
                Vec3 aim = floor(level, a.position().add(d.scale(reach))).add(0, 1.0, 0);
                var clip = level.clip(new ClipContext(eye, aim, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, a));
                Vec3 end = clip.getType() == HitResult.Type.MISS ? aim : clip.getLocation();
                Vec3 seg = end.subtract(eye);
                double l = seg.length();
                AzazelPaimonFx.move(a, beam[0], eye, end);
                if (tt % 6 == 0) impact(a, end, 1.6F);
                for (double x = 0; x < l; x += 0.9) {
                    Vec3 q = eye.add(seg.scale(x / l));
                    level.sendParticles(BEAM, q.x, q.y, q.z, 1, 0.03, 0.03, 0.03, 0);
                }
                level.sendParticles(ParticleTypes.FLAME, end.x, end.y, end.z, 6, 0.2, 0.2, 0.2, 0.02);
                for (LivingEntity v : near(level, a, eye.add(seg.scale(0.5)), l / 2 + 1, 8)) {
                    Vec3 c = v.position().add(0, v.getBbHeight() / 2, 0);
                    double k = Math.max(0, Math.min(1, c.subtract(eye).dot(seg) / (l * l)));
                    if (c.distanceTo(eye.add(seg.scale(k))) > 0.6 + v.getBbWidth() / 2) continue;
                    Long was = last.get(v.getUUID());
                    if (was != null && level.getGameTime() - was < 5) continue;
                    last.put(v.getUUID(), level.getGameTime());
                    hit(a, v, dmg, eye, 0.2, 0.05);
                    v.setSecondsOnFire(3);
                }
            });
        }
        return warn + sweep + 12;
    }

    // ------------------------------------------------------------------ Crimson volley

    /** Salvos of the mod's Crimson Arrows at you, and his Splash falling on marked spots, each leaving a burning pool. */
    static int volley(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        int salvos = 3, per = 4 + 2 * phase, splashes = 2 + phase * 2;
        float dmg = damage(a, phase);
        anim(a, "f_cast", salvos * 14 + 40);
        for (int k = 0; k < salvos; k++) {
            at(s, now + 8 + k * 14L, () -> {
                level.playSound(null, a.blockPosition(), mod("arrow_attack"), SoundSource.HOSTILE, 4F, 1F);
                for (int i = 0; i < per; i++) {
                    Player p = ps.get(level.random.nextInt(ps.size()));
                    if (!p.isAlive()) continue;
                    CrimsonArrowEntity arrow = new CrimsonArrowEntity(level, a);
                    Vec3 from = a.position().add((level.random.nextDouble() - 0.5) * 3, a.getBbHeight() * 0.8, (level.random.nextDouble() - 0.5) * 3);
                    arrow.setPos(from.x, from.y, from.z);
                    arrow.setBaseDamage(dmg * 0.12);
                    arrow.addTag(AzazelDamage.ARROW);
                    Vec3 to = p.position().add(p.getDeltaMovement().scale(8)).add(0, 1, 0).subtract(from);
                    arrow.shoot(to.x, to.y + to.horizontalDistance() * 0.12, to.z, 1.7F, 7F);
                    level.addFreshEntity(arrow);
                }
            });
        }
        for (int i = 0; i < splashes; i++) {
            Player p = ps.get(level.random.nextInt(ps.size()));
            Vec3 spot = floor(level, p.position().add((level.random.nextDouble() - 0.5) * 8, 0, (level.random.nextDouble() - 0.5) * 8));
            long land = now + 30 + i * 8L;
            at(s, land - 30, () -> fx(level, AzazelFx.SIGIL, spot, 30, 2.4F, 0, 0));
            at(s, land - 12, () -> {
                if (!NetherExp.SPLASH_ENTITY.isPresent()) return;
                Entity sp = NetherExp.SPLASH_ENTITY.get().create(level);
                if (!(sp instanceof Projectile pr)) return;
                pr.setOwner(a);
                pr.setPos(spot.x, spot.y + 12, spot.z);
                pr.setDeltaMovement(0, -1.0, 0);
                level.addFreshEntity(pr);
            });
            at(s, land, () -> {
                level.playSound(null, BlockPos.containing(spot), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 2F, 0.6F);
                level.sendParticles(CRIMSON, spot.x, spot.y + 0.3, spot.z, 40, 1.2, 0.2, 1.2, 0);
                impact(a, spot, 2.4F);
                for (LivingEntity v : near(level, a, spot, 2.4, 2.5)) hit(a, v, dmg * 0.5F, spot, 0.4, 0.3);
                s.zones.add(new Zone(spot, 2.4, level.getGameTime(), level.getGameTime() + 160));
                fx(level, AzazelFx.FIRE, spot, 160, 2.4F, 0F, 0);
            });
        }
        return salvos * 14 + 40;
    }

    // ------------------------------------------------------------------ "You wear my work"

    /** The gems he has called back to him, round him, from one player. */
    private static final class Reclaim {
        final UUID from;
        final long until;
        final List<Display.ItemDisplay> gems = new ArrayList<>();
        final List<Interaction> hits = new ArrayList<>();
        final List<Float> weights = new ArrayList<>();

        Reclaim(UUID from, long until) {
            this.from = from;
            this.until = until;
        }
    }

    private static final Map<AzazelEntity, Reclaim> RECLAIMS = new WeakHashMap<>();

    /** The gems set in {@code p}'s worn and held gear (Apotheosis's sockets, read from the items; nothing is taken out of them). */
    private static List<ItemStack> gems(Player p) {
        List<ItemStack> out = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            CompoundTag tag = p.getItemBySlot(slot).getTag();
            if (tag == null || !tag.contains("affix_data", Tag.TAG_COMPOUND)) continue;
            ListTag list = tag.getCompound("affix_data").getList("gems", Tag.TAG_COMPOUND);
            for (Tag g : list) {
                ItemStack gem = ItemStack.of((CompoundTag) g);
                if (!gem.isEmpty()) out.add(gem);
            }
        }
        return out;
    }

    /** What a gem is worth to him: more the rarer it is. */
    private static float worth(ItemStack gem) {
        CompoundTag tag = gem.getTag();
        String r = tag == null ? "" : tag.getCompound("affix_data").getString("rarity");
        if (r.contains("ancient")) return 2.5F;
        if (r.contains("mythic")) return 2F;
        if (r.contains("epic")) return 1.75F;
        if (r.contains("rare") && !r.contains("uncommon")) return 1.5F;
        if (r.contains("uncommon")) return 1.25F;
        return 1F;
    }

    /**
     * "You wear my work.": a gold chain to whoever carries the most of his gems, and their likenesses come out of it to circle him for
     * fifteen seconds (eight at most). Their gear keeps every gem. While the gems circle him they are weakened (Weakness; less damage and
     * armour, more the more the gems are worth) and he hits harder and is hurt less. Struck, a gem breaks; all broken, it ends and he is
     * open. 0 if no one carries a gem (then something else is chosen).
     */
    static int reclaim(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        if (RECLAIMS.containsKey(a)) return 0;
        Player p = null;
        List<ItemStack> best = List.of();
        for (Player q : ps) {
            List<ItemStack> g = gems(q);
            if (g.size() > best.size()) {
                best = g;
                p = q;
            }
        }
        if (p == null) {
            com.groid.cinematics.GroidCinematics.LOG.info("[azazel] reclaim: no one here wears his gems");
            return 0;
        }
        long now = level.getGameTime();
        final Player who = p;
        final List<ItemStack> taken = best.subList(0, Math.min(8, best.size()));
        anim(a, "f_gather", 60);
        level.playSound(null, a.blockPosition(), mod("weakness"), SoundSource.HOSTILE, 4F, 0.8F);
        level.playSound(null, who.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 3F, 0.5F);
        AzazelFx.chain(level, a, who, 40);
        at(s, now + 30, () -> {
            if (!who.isAlive() || !a.isAlive()) return;
            Reclaim r = new Reclaim(who.getUUID(), level.getGameTime() + 300 + phase * 60L);
            float w = 0;
            for (ItemStack g : taken) {
                ItemStack one = g.copy();
                one.setCount(1);
                Vec3 at = who.position().add(0, 1.2, 0);
                Display.ItemDisplay d = display(level, one, at, 0.9F);
                Interaction box = hitbox(level, at, 0.9F);
                if (d == null || box == null) continue;
                r.gems.add(d);
                r.hits.add(box);
                float v = worth(g);
                r.weights.add(v);
                w += v;
            }
            if (r.gems.isEmpty()) {
                com.groid.cinematics.GroidCinematics.LOG.warn("[azazel] reclaim: {} gem(s) found, none could be shown", taken.size());
                return;
            }
            RECLAIMS.put(a, r);
            s.stolen = w;
            weaken(who, w, true);
            level.playSound(null, who.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2F, 0.5F);
            com.groid.cinematics.GroidCinematics.LOG.info("[azazel] he calls back {} gem(s) of {} (worth {})", r.gems.size(), who.getGameProfile().getName(), w);
        });
        return 60;
    }

    /** {@code p} weakened by gems worth {@code w} (on), or as they were (off). */
    private static void weaken(Player p, float w, boolean on) {
        double k = -Math.min(0.5, 0.07 * w);
        for (var e : new Object[][]{{Attributes.ATTACK_DAMAGE, TAKEN_DAMAGE}, {Attributes.ARMOR, TAKEN_ARMOR}}) {
            AttributeInstance i = p.getAttribute((net.minecraft.world.entity.ai.attributes.Attribute) e[0]);
            if (i == null) continue;
            i.removeModifier((UUID) e[1]);
            if (on) i.addTransientModifier(new AttributeModifier((UUID) e[1], "azazel_reclaim", k, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
        if (on) p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 400, w >= 5 ? 1 : 0));
        else p.removeEffect(MobEffects.WEAKNESS);
    }

    private static void tickReclaim(ServerLevel level, AzazelEntity a, State s, long now, boolean fighting) {
        Reclaim r = RECLAIMS.get(a);
        if (r == null) return;
        Player p = level.getPlayerByUUID(r.from);
        if (!fighting || now >= r.until || r.gems.isEmpty() || p == null || !p.isAlive()) {
            endReclaim(level, a, s, r, p, !r.gems.isEmpty() || now >= r.until);
            return;
        }
        double turn = now * 0.08;
        for (int i = 0; i < r.gems.size(); i++) {
            double ang = turn + Math.PI * 2 * i / r.gems.size();
            Vec3 at = a.position().add(Math.cos(ang) * 3.4, a.getBbHeight() * 0.55 + Math.sin(now * 0.1 + i) * 0.3, Math.sin(ang) * 3.4);
            r.gems.get(i).setPos(at.x, at.y, at.z);
            r.gems.get(i).setYRot((float) (now * 9 % 360));
            r.hits.get(i).setPos(at.x, at.y - 0.45, at.z);
            if (now % 4 == 0) level.sendParticles(GemCopy.BLUSH, at.x, at.y, at.z, 1, 0.1, 0.1, 0.1, 0);
        }
        if (now % 20 == 0) AzazelFx.chain(level, p, a, 18);
    }

    /** Over: the likenesses gone, the player as they were, his gain gone; broken (not timed out) leaves him open. */
    private static void endReclaim(ServerLevel level, AzazelEntity a, State s, Reclaim r, Player p, boolean timedOut) {
        RECLAIMS.remove(a);
        for (var d : r.gems) d.discard();
        for (var h : r.hits) h.discard();
        s.stolen = 0;
        if (p != null) weaken(p, 0, false);
        if (!timedOut && a.isAlive()) {
            s.openUntil = level.getGameTime() + 100;
            level.playSound(null, a.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 4F, 0.5F);
            fx(level, AzazelFx.WAVE, floor(level, a.position()), 14, 0, 8F, 0);
        }
        com.groid.cinematics.GroidCinematics.LOG.info("[azazel] the called-back gems are {}", timedOut ? "returned (time)" : "broken: he is open");
    }

    /** A player strikes one of the gems circling him: it breaks. */
    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (!(event.getTarget() instanceof Interaction box) || !(box.level() instanceof ServerLevel level)) return;
        for (var e : RECLAIMS.entrySet()) {
            Reclaim r = e.getValue();
            int i = r.hits.indexOf(box);
            if (i < 0) continue;
            event.setCanceled(true);
            Vec3 at = r.gems.get(i).position();
            r.gems.remove(i).discard();
            r.hits.remove(i).discard();
            float w = r.weights.remove(i);
            State s = state(e.getKey());
            s.stolen = Math.max(0, s.stolen - w);
            Player p = level.getPlayerByUUID(r.from);
            if (p != null) weaken(p, s.stolen, s.stolen > 0);
            level.playSound(null, BlockPos.containing(at), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 2F, 0.8F);
            GemCopy.burst(level, at.subtract(0, 1, 0));
            return;
        }
    }

    // ------------------------------------------------------------------ his own weapons

    /** One of his weapons, his own models: the scythe's sweep, the spear's throw, or the shield before him. */
    static int arsenal(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        int which = level.random.nextInt(level.getGameTime() < s.shieldUntil ? 2 : 3);
        return switch (which) {
            case 0 -> scythe(level, a, s, phase);
            case 1 -> spear(level, a, s, ps, phase);
            default -> shield(level, a, s, ps);
        };
    }

    private static ItemStack item(net.minecraftforge.registries.RegistryObject<Item> it) {
        return it.isPresent() ? new ItemStack(it.get()) : ItemStack.EMPTY;
    }

    /** His scythe round him once, wide: the ring is drawn first; jump as it passes, or be out of its reach. */
    private static int scythe(ServerLevel level, AzazelEntity a, State s, int phase) {
        long now = level.getGameTime();
        int warn = 30 - phase * 4, round = 20;
        double r = 6.5;
        float dmg = damage(a, phase) * 1.2F;
        anim(a, "f_strike", Math.round((warn + round) / 0.66F));
        Vec3 c = floor(level, a.position());
        fx(level, AzazelFx.SIGIL, c, warn + round, (float) (r + 2.5), 0, 0);
        Display.ItemDisplay d = display(level, item(NetherExp.AZAZEL_SCYTHE), c.add(r, 1.4, 0), 3.2F);
        level.playSound(null, a.blockPosition(), mod("spec_attack1"), SoundSource.HOSTILE, 4F, 0.8F);
        Set<UUID> hit = new HashSet<>();
        double start = level.random.nextDouble() * Math.PI * 2;
        for (int t = 0; t < warn + round; t++) {
            final int tt = t;
            at(s, now + t, () -> {
                if (d == null) return;
                Vec3 cc = floor(level, a.position());
                double ang = start + (tt < warn ? 0.05 * tt : 0.05 * warn + Math.PI * 2 * (tt - warn) / round);
                Vec3 at = cc.add(Math.cos(ang) * r, 1.4, Math.sin(ang) * r);
                d.setPos(at.x, at.y, at.z);
                d.setYRot((float) Math.toDegrees(ang) + 90F);
                if (tt < warn) return;
                if (tt % 2 == 0) level.playSound(null, BlockPos.containing(at), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.4F, 0.6F);
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y, at.z, 1, 0, 0, 0, 0);
                for (LivingEntity v : near(level, a, at, 3.0, 2.5)) if (v.onGround() && hit.add(v.getUUID())) hit(a, v, dmg, cc, 1.2, 0.45);
            });
        }
        at(s, now + warn + round, () -> {
            if (d != null) d.discard();
        });
        return warn + round + 10;
    }

    /** His spear down a lane through one of you, then it stands in the floor a moment. */
    private static int spear(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        Player p = ps.get(level.random.nextInt(ps.size()));
        Vec3 o = floor(level, a.position());
        Vec3 dir = flat(p.position().subtract(o));
        double len = 28;
        int warn = 26 - phase * 4, fly = 12;
        float dmg = damage(a, phase) * 1.3F;
        face(a, dir);
        anim(a, "f_strike", Math.round(warn / 0.66F));
        fx(level, AzazelFx.LANE, o, warn, 1.2F, (float) len, angle(dir));
        Display.ItemDisplay d = display(level, item(NetherExp.AZAZEL_SPEAR), o.add(0, a.getBbHeight() * 0.7, 0), 3F);
        float yaw = (float) Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90F;
        if (d != null) {
            d.setYRot(yaw);
            d.setXRot(-60F);
        }
        Set<UUID> hit = new HashSet<>();
        int[] streak = {-1};
        at(s, now + warn, () -> {
            level.playSound(null, a.blockPosition(), mod("spec_attack2"), SoundSource.HOSTILE, 4F, 1F);
            fx(level, AzazelFx.LANE_FLASH, o, fly + 4, 1.2F, (float) len, angle(dir));
            streak[0] = AzazelPaimonFx.cast(a, AzazelPaimonFx.HORIZON, AzazelPaimonFx.FOLLOW, o.add(0, 1.2, 0), o.add(0, 1.2, 0).add(dir.scale(0.1)), 0.35F, fly + 6, 0);
        });
        for (int i = 0; i <= fly; i++) {
            final int k = i;
            at(s, now + warn + i, () -> {
                Vec3 at = o.add(dir.scale(len * k / fly)).add(0, 1.2, 0);
                Vec3 was = o.add(dir.scale(len * Math.max(0, k - 1) / fly)).add(0, 1.2, 0);
                if (d != null) {
                    d.setPos(at.x, at.y, at.z);
                    d.setXRot(80F);
                }
                AzazelPaimonFx.move(a, streak[0], o.add(0, 1.2, 0), at);
                // the lane it flies down, as drawn (not only the points it is seen at)
                for (LivingEntity v : near(level, a, was.add(at).scale(0.5), len / fly / 2 + 1.2, 2.5)) {
                    if (AzazelEdicts.onSegment(v, was, at, 1.2) && hit.add(v.getUUID())) hit(a, v, dmg, at.subtract(dir), 1.1, 0.35);
                }
            });
        }
        at(s, now + warn + fly, () -> {
            Vec3 end = floor(level, o.add(dir.scale(len)));
            level.playSound(null, BlockPos.containing(end), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 3F, 0.6F);
            fx(level, AzazelFx.WAVE, end, 10, 0, 3.5F, 0);
            impact(a, end, 3F);
        });
        at(s, now + warn + fly + 40, () -> {
            if (d != null) d.discard();
        });
        return warn + fly + 12;
    }

    /** His shield floats before him, turned to the nearest of you, for eight seconds: arrows and bolts do nothing, blows from in front of it half. */
    private static int shield(ServerLevel level, AzazelEntity a, State s, List<Player> ps) {
        long now = level.getGameTime();
        int life = 160;
        anim(a, "f_summon", 30);
        level.playSound(null, a.blockPosition(), mod("defence"), SoundSource.HOSTILE, 4F, 1F);
        Display.ItemDisplay d = display(level, item(NetherExp.AZAZEL_SHIELD), a.position(), 3.4F);
        s.shieldUntil = now + life;
        for (int t = 0; t < life; t += 1) {
            at(s, now + t, () -> {
                Player n = nearest(a, foes(level, a).isEmpty() ? ps : foes(level, a));
                s.shieldDir = flat(n.position().subtract(a.position()));
                if (d == null) return;
                Vec3 at = a.position().add(s.shieldDir.scale(2.6)).add(0, a.getBbHeight() * 0.45, 0);
                d.setPos(at.x, at.y, at.z);
                d.setYRot((float) Math.toDegrees(Math.atan2(s.shieldDir.z, s.shieldDir.x)) - 90F);
            });
        }
        at(s, now + life, () -> {
            if (d != null) d.discard();
            level.playSound(null, a.blockPosition(), SoundEvents.SHIELD_BREAK, SoundSource.HOSTILE, 2F, 0.6F);
        });
        return 30;
    }

    // ------------------------------------------------------------------ the congregation

    private static final Map<AzazelEntity, List<Mob>> FLOCK = new WeakHashMap<>();

    /**
     * His Believers come: they kneel in two rows at the hall's edge and pray (the mod's own prayer pose), each prayer healing him a little
     * (a gold thread); a Manipulator with them, and from the Mask Falls a Gehinnom Guard. Each rises out of a gold ring first.
     */
    static int congregation(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        List<Mob> flock = FLOCK.computeIfAbsent(a, k -> new ArrayList<>());
        flock.removeIf(m -> !m.isAlive());
        long now = level.getGameTime();
        anim(a, "f_summon", 80);
        level.playSound(null, a.blockPosition(), mod("summon1"), SoundSource.HOSTILE, 4F, 0.8F);
        level.playSound(null, a.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 5F, 0.6F);
        Vec3 c = a.position();
        Vec3 away = flat(c.subtract(ps.get(0).position()));
        Vec3 side = new Vec3(-away.z, 0, away.x);
        int n = Math.max(0, Math.min(4 + phase, 8 - (int) flock.stream().filter(m -> m instanceof BelieverEntity).count()));
        for (int i = 0; i < n; i++) {
            int row = i % 2;
            double off = (i / 2 - (n / 2 - 1) / 2.0) * 2.4;
            Vec3 at = floor(level, c.add(away.scale(9 + row * 2.5)).add(side.scale(off)));
            raise(level, s, now, at, NetherExp.BELIEVER, c, flock, true);
        }
        List<net.minecraftforge.registries.RegistryObject<? extends EntityType<?>>> fighters = new ArrayList<>();
        fighters.add(NetherExp.MANIPULATOR);
        if (phase >= 2) fighters.add(NetherExp.GUARDIAN);
        for (int i = 0; i < fighters.size(); i++) {
            Vec3 at = floor(level, c.add(side.scale(i == 0 ? 6 : -6)));
            raise(level, s, now, at, fighters.get(i), c, flock, false);
        }
        return 70;
    }

    private static void raise(ServerLevel level, State s, long now, Vec3 at, net.minecraftforge.registries.RegistryObject<? extends EntityType<?>> type, Vec3 face, List<Mob> flock, boolean pray) {
        fx(level, AzazelFx.SIGIL, at, 40, 1.6F, 0, 0);
        at(s, now + 40, () -> {
            if (!type.isPresent()) return;
            Entity e = type.get().create(level);
            if (!(e instanceof Mob m)) return;
            Vec3 to = face.subtract(at);
            m.moveTo(at.x, at.y, at.z, (float) Math.toDegrees(Math.atan2(-to.x, to.z)), 0);
            m.addTag(MADE);
            if (pray && m instanceof BelieverEntity b) {
                m.setNoAi(true);
                b.getEntityData().set(BelieverEntity.IS_PRAYING, true);
            } else {
                Player t = level.getNearestPlayer(m, 48);
                if (t != null && !t.isCreative()) m.setTarget(t);
            }
            level.addFreshEntity(m);
            flock.add(m);
            fx(level, AzazelFx.PILLAR, at, 14, 0.9F, 5F, 0);
        });
    }

    /** Each Believer still praying heals him a little, a gold thread from it to him. */
    private static void tickCongregation(ServerLevel level, AzazelEntity a, long now, boolean fighting) {
        List<Mob> flock = FLOCK.get(a);
        if (flock == null) return;
        flock.removeIf(m -> !m.isAlive() || m.isRemoved());
        if (!fighting || now % 20 != 0) return;
        int praying = 0;
        for (Mob m : flock) {
            if (!(m instanceof BelieverEntity) || !m.getEntityData().get(BelieverEntity.IS_PRAYING)) continue;
            praying++;
            AzazelFx.chain(level, m, a, 18);
        }
        if (praying > 0) a.heal(a.getMaxHealth() * 0.0025F * praying);
    }

    // ------------------------------------------------------------------ the Mirror Chariots

    /** Two of him, out of gold light, circling the hall with him from the Mask Falls. */
    static int mirrors(ServerLevel level, AzazelEntity a, State s, List<Player> ps) {
        s.mirrors.removeIf(m -> !m.isAlive() || m.isRemoved());
        long now = level.getGameTime();
        anim(a, "f_summon", 60);
        level.playSound(null, a.blockPosition(), mod("azazel_phase"), SoundSource.HOSTILE, 4F, 1.2F);
        for (int i = s.mirrors.size(); i < 2; i++) {
            final int slot = i;
            double ang = Math.PI * 2 * (i + 1) / 3;
            Vec3 at = floor(level, a.position().add(Math.cos(ang) * 9, 0, Math.sin(ang) * 9));
            fx(level, AzazelFx.PILLAR, at, 40, 1.8F, 9F, 0);
            at(s, now + 30, () -> mirror(level, a, s, at, slot));
        }
        return 50;
    }

    private static void mirror(ServerLevel level, AzazelEntity a, State s, Vec3 at, int slot) {
        if (!a.isAlive() || s.mirrors.size() >= 2) return;
        MirrorChariot m = AzazelFx.MIRROR.get().create(level);
        if (m == null) return;
        m.of = a;
        m.moveTo(at.x, at.y, at.z, a.getYRot(), 0);
        m.getEntityData().set(AzazelEntity.PHASE_STATE, a.getEntityData().get(AzazelEntity.PHASE_STATE));
        m.getEntityData().set(AzazelEntity.IS_AGGRO, true);
        m.addTag(MADE);
        level.addFreshEntity(m);
        s.mirrors.add(m);
        level.playSound(null, m.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 3F, 0.6F);
    }

    /** A mirror struck: it shatters into gold light, and gathers again on the ring eight seconds later (while he still fights). */
    static void shatter(ServerLevel level, MirrorChariot m) {
        AzazelEntity a = m.of;
        Vec3 at = m.position();
        m.discard();
        level.playSound(null, BlockPos.containing(at), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 3F, 0.6F);
        level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 2, at.z, 60, 1, 1.5, 1, 0.08);
        fx(level, AzazelFx.WAVE, floor(level, at), 12, 0, 4F, 0);
        if (a == null || !a.isAlive()) return;
        State s = state(a);
        s.mirrors.remove(m);
        at(s, level.getGameTime() + 160, () -> {
            if (a.isAlive() && a.getEntityData().get(AzazelEntity.PHASE_STATE) >= 2) {
                double ang = level.random.nextDouble() * Math.PI * 2;
                Vec3 to = floor(level, a.position().add(Math.cos(ang) * 9, 0, Math.sin(ang) * 9));
                fx(level, AzazelFx.PILLAR, to, 30, 1.8F, 9F, 0);
                at(s, level.getGameTime() + 30, () -> mirror(level, a, s, to, 0));
            }
        });
    }

    /** They hold their places round him, turn with him, cast Smite in turn; and now and then he trades places with one. */
    private static void tickMirrors(ServerLevel level, AzazelEntity a, State s, long now, boolean fighting) {
        s.mirrors.removeIf(m -> !m.isAlive() || m.isRemoved());
        if (s.mirrors.isEmpty()) return;
        if (!fighting) {
            for (MirrorChariot m : s.mirrors) m.discard();
            s.mirrors.clear();
            return;
        }
        List<Player> ps = foes(level, a);
        for (int i = 0; i < s.mirrors.size(); i++) {
            MirrorChariot m = s.mirrors.get(i);
            double ang = now * 0.012 + Math.PI * 2 * (i + 1) / 3;
            Vec3 want = a.position().add(Math.cos(ang) * 9, 0, Math.sin(ang) * 9);
            Vec3 step = want.subtract(m.position()).scale(0.15);
            m.setPos(m.getX() + step.x, a.getY(), m.getZ() + step.z);
            m.setYRot(a.getYRot());
            m.yBodyRot = a.yBodyRot;
            m.yHeadRot = a.yHeadRot;
            m.getEntityData().set(AzazelEntity.PHASE_STATE, a.getEntityData().get(AzazelEntity.PHASE_STATE));
            m.getEntityData().set(AzazelEntity.ATTACK_STATE, a.getEntityData().get(AzazelEntity.ATTACK_STATE));
            if (!ps.isEmpty() && (now + i * 50) % 100 == 0) {
                Player p = ps.get(level.random.nextInt(ps.size()));
                anim(m, "f_cast", 30);
                Vec3 where = floor(level, p.position().add(p.getDeltaMovement().multiply(1, 0, 1).scale(6)));
                fx(level, AzazelFx.SIGIL, where, SMITE_WARN, (float) SPIKE_R, 0, 0);
                at(s, now + SMITE_WARN - SPIKE_LEAD, () -> spike(level, a, where));
                at(s, now + SMITE_WARN, () -> settle(level, a, where));
                AzazelFx.chain(level, m, p, 12);
            }
        }
        if (now % 240 == 120 && now >= s.busyUntil) {
            MirrorChariot m = s.mirrors.get(level.random.nextInt(s.mirrors.size()));
            Vec3 here = a.position(), there = m.position();
            level.sendParticles(ParticleTypes.END_ROD, here.x, here.y + 2, here.z, 40, 1, 1.5, 1, 0.05);
            level.sendParticles(ParticleTypes.END_ROD, there.x, there.y + 2, there.z, 40, 1, 1.5, 1, 0.05);
            a.teleportTo(there.x, there.y, there.z);
            m.setPos(here.x, here.y, here.z);
            level.playSound(null, BlockPos.containing(there), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 3F, 0.5F);
        }
    }

    // ------------------------------------------------------------------ the last breath

    /** Under a tenth of his health: once, a toll; then the hall darkens in pulses until he breaks. */
    static void lastBreath(ServerLevel level, AzazelEntity a, State s) {
        s.lastBreath = true;
        s.nextApo = Math.min(s.nextApo, level.getGameTime() + 100);
        level.playSound(null, a.blockPosition(), mod("giant_bell"), SoundSource.HOSTILE, 6F, 0.5F);
        level.playSound(null, a.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 3F, 0.5F);
        fx(level, AzazelFx.WAVE, floor(level, a.position()), 30, 0, 40F, 0);
        com.groid.cinematics.GroidCinematics.LOG.info("[azazel] his last breath");
    }

    private static void tickLastBreath(ServerLevel level, AzazelEntity a, State s, long now) {
        if (!s.lastBreath || now < s.nextDark) return;
        s.nextDark = now + 200;
        for (Player p : foes(level, a)) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 70, 0, false, false));
        level.playSound(null, a.blockPosition(), mod("breath_azazel"), SoundSource.HOSTILE, 5F, 0.7F);
    }

    // ------------------------------------------------------------------ what the fight asks of this

    /** Every tick of his fight ({@code fighting}: not held by a scene or his trial): what runs on its own. */
    static void tick(ServerLevel level, AzazelEntity a, State s, long now, boolean fighting) {
        tickReclaim(level, a, s, now, fighting);
        tickCongregation(level, a, now, fighting);
        tickMirrors(level, a, s, now, fighting);
        if (fighting) tickLastBreath(level, a, s, now);
    }

    /** He is gone: all of it with him. */
    static void clear(ServerLevel level, AzazelEntity a, State s) {
        Reclaim r = RECLAIMS.get(a);
        if (r != null) endReclaim(level, a, s, r, level.getPlayerByUUID(r.from), true);
        for (MirrorChariot m : s.mirrors) m.discard();
        s.mirrors.clear();
        FLOCK.remove(a);
    }

    /**
     * A blow on him: his floating shield (projectiles nothing, blows from before it half), the gems he holds (less the more they are worth),
     * and, while his mirrors stand, gem dust where he bleeds (so the real one can be told).
     */
    static float hurt(ServerLevel level, AzazelEntity a, State s, DamageSource src, float dmg) {
        long now = level.getGameTime();
        if (now < s.shieldUntil) {
            Vec3 from = src.getSourcePosition();
            boolean front = from != null && flat(from.subtract(a.position())).dot(s.shieldDir) > 0.3;
            if (src.getDirectEntity() instanceof Projectile) {
                level.playSound(null, a.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 2F, 0.6F);
                return 0;
            }
            if (front) {
                level.playSound(null, a.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.5F, 0.8F);
                dmg *= 0.5F;
            }
        }
        if (s.stolen > 0) dmg *= Math.max(0.6F, 1F - 0.04F * s.stolen);
        if (!s.mirrors.isEmpty()) {
            level.sendParticles(GemCopy.PERIWINKLE, a.getX(), a.getY() + 2, a.getZ(), 20, 0.8, 1.2, 0.8, 0.02);
            level.sendParticles(GemCopy.BLUSH, a.getX(), a.getY() + 2, a.getZ(), 12, 0.8, 1.2, 0.8, 0.02);
        }
        return dmg;
    }

    // ------------------------------------------------------------------ display entities

    /** A display of {@code item} at {@code at}, {@code scale} times its size (vanilla's display entity, the item's own model). */
    private static Display.ItemDisplay display(ServerLevel level, ItemStack item, Vec3 at, float scale) {
        if (item.isEmpty()) return null;
        CompoundTag t = new CompoundTag();
        t.putString("id", "minecraft:item_display");
        t.put("item", item.save(new CompoundTag()));
        t.putString("item_display", "fixed");
        CompoundTag tf = new CompoundTag();
        tf.put("left_rotation", floats(0, 0, 0, 1));
        tf.put("right_rotation", floats(0, 0, 0, 1));
        tf.put("translation", floats(0, 0, 0));
        tf.put("scale", floats(scale, scale, scale));
        t.put("transformation", tf);
        t.putInt("interpolation_duration", 1);
        t.putFloat("view_range", 2F);
        ListTag tags = new ListTag();
        tags.add(net.minecraft.nbt.StringTag.valueOf(MADE));
        t.put("Tags", tags);
        var e = EntityType.create(t, level).orElse(null);
        if (!(e instanceof Display.ItemDisplay d)) return null;
        d.moveTo(at.x, at.y, at.z, 0, 0);
        level.addFreshEntity(d);
        return d;
    }

    /** A box that can be struck (vanilla's interaction entity). */
    private static Interaction hitbox(ServerLevel level, Vec3 at, float size) {
        CompoundTag t = new CompoundTag();
        t.putString("id", "minecraft:interaction");
        t.putFloat("width", size);
        t.putFloat("height", size);
        t.putBoolean("response", true);
        ListTag tags = new ListTag();
        tags.add(net.minecraft.nbt.StringTag.valueOf(MADE));
        t.put("Tags", tags);
        var e = EntityType.create(t, level).orElse(null);
        if (!(e instanceof Interaction i)) return null;
        i.moveTo(at.x, at.y, at.z, 0, 0);
        level.addFreshEntity(i);
        return i;
    }

    private static ListTag floats(float... fs) {
        ListTag l = new ListTag();
        for (float f : fs) l.add(net.minecraft.nbt.FloatTag.valueOf(f));
        return l;
    }

    /** Anything of this found after a restart (its fight is gone): removed. */
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !event.loadedFromDisk() || !event.getEntity().getTags().contains(MADE)) return;
        if (event.getEntity() instanceof Display || event.getEntity() instanceof Interaction) event.setCanceled(true);
    }
}
