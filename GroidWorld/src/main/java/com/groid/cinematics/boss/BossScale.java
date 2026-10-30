package com.groid.cinematics.boss;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The other mods' bosses' fixed-number moves follow their attack damage, as their attack-damage moves already do: raising a boss's attack
 * (the pack's AttributeSetter datapack, Auto Leveling) raises every one of its blows by the same factor. A blow the boss's mod writes as a number
 * lands for that number times {@link #of}: its live attack damage (whatever raises it: the pack's datapack, its level) over the attack its
 * mod gives it, times its strength ({@link BossStrength}). So each move is a fixed multiple of the boss's attack. The part of a blow that is a share of the victim's max health is kept as written. Projectile-typed blows are left alone (Auto Leveling's projectile bonus already raises them), and so
 * are blows of ours that scale themselves ({@link #own}).
 *
 * <p>Each mod's compat registers its bosses ({@link #register}) with what its fixed moves are: {@link Moves}. The audit and the numbers:
 * {@code docs/BOSS_DAMAGE_AUDIT.md}.
 */
public final class BossScale {
    /**
     * Whether a blow is one of a boss's fixed moves. Given the blow as its mod dealt it ({@code raw}, before difficulty), the part of it that is a
     * share of the victim's max health (0 if none), or {@link Float#NaN} when it is not a fixed move (its attack-damage moves, anything else).
     */
    @FunctionalInterface
    public interface Moves {
        float share(DamageSource source, LivingEntity boss, LivingEntity victim, float raw);
    }

    /** {@code ref}: the attack its moves were written against, or 0 for its mod's own default attack damage. */
    private record Spec(float ref, Moves moves) {}

    private static final Map<ResourceLocation, Spec> SPECS = new HashMap<>();
    /** Every boss with a strength setting: those registered here, and ours whose moves scale themselves through {@link #of}. */
    private static final java.util.Set<String> LISTED = new java.util.TreeSet<>();
    private static final Map<EntityType<?>, Float> DEFAULT_ATTACK = new IdentityHashMap<>();
    private static int own;
    private static LivingEntity rawVictim;
    private static DamageSource rawSource;
    private static float raw;

    private BossScale() {}

    /** A boss whose fixed moves follow its attack damage; {@code ref} 0 uses its mod's default attack. */
    public static void register(String id, float ref, Moves moves) {
        SPECS.put(new ResourceLocation(id), new Spec(ref, moves));
        LISTED.add(id);
    }

    /** A boss of ours whose moves call {@link #of} themselves: given a strength setting. */
    public static void listed(String id) {
        LISTED.add(id);
    }

    /** Every boss with a strength setting, by entity id. */
    public static java.util.Set<String> listed() {
        return java.util.Collections.unmodifiableSet(LISTED);
    }

    /** Every blow it deals that is not projectile-typed is one of its fixed moves (it has no attack-damage moves), none with a health share. */
    public static final Moves ALL = (s, b, v, r) -> 0F;

    /**
     * Its fixed moves as {@code (number, share)} pairs: a blow of exactly {@code number + share × the victim's max health} is that move.
     * Attack-damage blows never match (the pack's attack is far above any written number, and at the mod's own attack the factor is 1).
     */
    public static Moves table(float... pairs) {
        return (s, b, v, r) -> {
            float max = v.getMaxHealth();
            for (int i = 0; i + 1 < pairs.length; i += 2) {
                float share = pairs[i + 1] * max;
                if (Math.abs(r - (pairs[i] + share)) <= 1e-4F * Math.max(1F, r)) return share;
            }
            return Float.NaN;
        };
    }

    /** Runs a blow of ours that already scales with the boss's attack, so it is not scaled twice. */
    public static <T> T own(Supplier<T> blow) {
        own++;
        try {
            return blow.get();
        } finally {
            own--;
        }
    }

    /**
     * How many times its written numbers a boss's fixed moves land for: its live attack damage over {@code ref} (0: its mod's default
     * attack), never under 1 (a boss the pack has no entry for hits as its mod wrote it), times its strength ({@link BossStrength}).
     */
    public static float of(LivingEntity boss, float ref) {
        float k = (float) BossStrength.get(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(boss.getType())));
        AttributeInstance a = boss.getAttribute(Attributes.ATTACK_DAMAGE);
        if (a == null) return k;
        if (ref <= 0F) ref = defaultAttack(boss.getType(), (float) a.getBaseValue());
        return ref <= 0F ? k : Math.max(1F, (float) a.getValue() / ref) * k;
    }


    /** {@link #of(LivingEntity, float)} against its mod's default attack. */
    public static float of(LivingEntity boss) {
        return of(boss, 0F);
    }

    @SuppressWarnings("unchecked")
    private static float defaultAttack(EntityType<?> type, float base) {
        return DEFAULT_ATTACK.computeIfAbsent(type, t -> {
            EntityType<? extends LivingEntity> lt = (EntityType<? extends LivingEntity>) t;
            return DefaultAttributes.hasSupplier(lt) && DefaultAttributes.getSupplier(lt).hasAttribute(Attributes.ATTACK_DAMAGE)
                    ? (float) DefaultAttributes.getSupplier(lt).getBaseValue(Attributes.ATTACK_DAMAGE) : base;
        });
    }

    /** The blow as its mod dealt it: a player's is scaled by difficulty before the hurt event, so its first amount is kept here. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAttack(LivingAttackEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        rawVictim = event.getEntity();
        rawSource = event.getSource();
        raw = event.getAmount();
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        DamageSource source = event.getSource();
        boolean known = victim == rawVictim && source == rawSource;
        rawVictim = null;
        rawSource = null;
        if (own > 0 || SPECS.isEmpty() || victim.level().isClientSide() || source.is(DamageTypeTags.IS_PROJECTILE)) return;
        if (!(boss(source) instanceof LivingEntity boss) || boss == victim) return;
        Spec spec = SPECS.get(ForgeRegistries.ENTITY_TYPES.getKey(boss.getType()));
        if (spec == null) return;
        float r = known ? raw : event.getAmount();
        if (r <= 0F) return;
        float share = spec.moves.share(source, boss, victim, r);
        if (Float.isNaN(share)) return;
        share = Math.min(Math.max(share, 0F), r);
        float k = of(boss, spec.ref);
        if (k == 1F) return;
        event.setAmount(event.getAmount() * ((r - share) * k + share) / r);
    }

    /** The boss behind a blow: its source's owner, or the owner a projectile carries in its data (the Roaring Knight's spells). */
    public static Entity boss(DamageSource source) {
        if (source.getEntity() != null) return source.getEntity();
        Entity direct = source.getDirectEntity();
        if (direct == null || !(direct.level() instanceof ServerLevel level) || !direct.getPersistentData().hasUUID("ownerUUID")) return null;
        return level.getEntity(direct.getPersistentData().getUUID("ownerUUID"));
    }
}
