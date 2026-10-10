package com.groid.cinematics.lore.helvar;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * <b>The Soul-Drawn.</b> When one of Helvar's banner-bearers or his envoy lands a blow, it does not only take the soul, it keeps a piece:
 * the victim's <i>maximum</i> health is struck out, a little more with every blow. The piece belongs to that one mob and comes back the
 * moment it falls (a bearer's kill frees whoever it branded). Death does not return it to anyone else: it is only the dead who are let go.
 * <p>Held as an attribute modifier per mob on the player ({@link #NAME}), a record of who holds how much in the player's data, and a visible
 * infinite effect ({@link #EFFECT}) whose level is how many souls are held.
 */
public final class Brand {
    public static final String NAME = "helvar_brand", DATA = "GroidBrands";
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, GroidCinematics.MOD_ID);
    public static final RegistryObject<MobEffect> EFFECT = EFFECTS.register("soul_drawn", Drawn::new);

    /** The effect: only the icon and the name; the health itself is the modifiers. Milk does not cure it. */
    public static final class Drawn extends MobEffect {
        Drawn() {
            super(MobEffectCategory.HARMFUL, 0x4FD8D0);
        }

        @Override
        public List<net.minecraft.world.item.ItemStack> getCurativeItems() {
            return new ArrayList<>();
        }
    }

    private Brand() {}

    public static void init(IEventBus bus) {
        EFFECTS.register(bus);
    }

    private static UUID uuid(String source) {
        return UUID.nameUUIDFromBytes((NAME + source).getBytes());
    }

    /** {@code by} (a banner-bearer or his envoy) has struck {@code p}: another piece of their health is kept. */
    public static void strike(ServerPlayer p, Mob by) {
        if (!by.getPersistentData().getBoolean(Bearers.TAG)) return;
        float hp = by.getPersistentData().contains("GroidBrandHp") ? by.getPersistentData().getFloat("GroidBrandHp") : 2F;
        var max = p.getAttribute(Attributes.MAX_HEALTH);
        if (max == null) return;
        CompoundTag all = p.getPersistentData().getCompound(DATA);
        String src = by.getStringUUID();
        CompoundTag mine = all.getCompound(src);
        float base = (float) max.getBaseValue(), held = mine.getFloat("lost"), others = 0;
        for (String k : all.getAllKeys()) if (!k.equals(src)) others += all.getCompound(k).getFloat("lost");
        // one mob never keeps more than half; together they never leave less than two hearts
        float room = Math.min(base * 0.5F - held, base - 4F - others - held);
        if (room <= 0) return;
        float lost = held + Math.min(hp, room);
        mine.putFloat("lost", lost);
        mine.putLong("seen", p.level().getGameTime());
        all.put(src, mine);
        p.getPersistentData().put(DATA, all);
        apply(p, src, lost);
        refresh(p, all);
        if (held == 0) {
            p.displayClientMessage(Component.literal("It has taken a piece of your soul. Kill it to have it back.").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC), true);
            p.level().playSound(null, p.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.2F, 0.5F);
        }
    }

    private static void apply(ServerPlayer p, String src, float lost) {
        var max = p.getAttribute(Attributes.MAX_HEALTH);
        UUID id = uuid(src);
        if (max.getModifier(id) != null) max.removeModifier(id);
        max.addPermanentModifier(new AttributeModifier(id, NAME, -lost, AttributeModifier.Operation.ADDITION));
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    private static void refresh(ServerPlayer p, CompoundTag all) {
        int n = all.getAllKeys().size();
        if (n == 0) p.removeEffect(EFFECT.get());
        else p.addEffect(new MobEffectInstance(EFFECT.get(), MobEffectInstance.INFINITE_DURATION, n - 1, false, false, true));
    }

    /** Gives back what {@code source} kept, to whoever it branded. */
    public static void lift(MinecraftServer server, UUID source) {
        String src = source.toString();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            CompoundTag all = p.getPersistentData().getCompound(DATA);
            if (!all.contains(src)) continue;
            release(p, src, all);
            if (p.level() instanceof ServerLevel l) {
                l.sendParticles(ParticleTypes.SOUL, p.getX(), p.getY() + 1, p.getZ(), 24, 0.4, 0.7, 0.4, 0.08);
                l.playSound(null, p.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.2F, 1.3F);
            }
            p.displayClientMessage(Component.literal("What it took of you returns.").withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC), true);
        }
    }

    private static void release(ServerPlayer p, String src, CompoundTag all) {
        var max = p.getAttribute(Attributes.MAX_HEALTH);
        if (max != null && max.getModifier(uuid(src)) != null) max.removeModifier(uuid(src));
        all.remove(src);
        p.getPersistentData().put(DATA, all);
        refresh(p, all);
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (e.getEntity() instanceof Mob m && m.getPersistentData().getBoolean(Bearers.TAG) && m.getServer() != null) lift(m.getServer(), m.getUUID());
    }

    /** Death un-brands (the new body is made whole); so does a record whose holder is long gone (despawned, or lost to a reset). */
    @SubscribeEvent
    public static void clone(PlayerEvent.Clone e) {
        if (!e.isWasDeath()) return;
        e.getEntity().getPersistentData().remove(DATA);
        var max = e.getEntity().getAttribute(Attributes.MAX_HEALTH);
        if (max != null) for (AttributeModifier m : new ArrayList<>(max.getModifiers())) if (NAME.equals(m.getName())) max.removeModifier(m.getId());
        e.getEntity().removeEffect(EFFECT.get());
    }

    /** A hundred blocks from what holds it (or in another dimension, or it is gone): you got away, and what it kept is given back at once. */
    private static final double REACH = 100;

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount % 20 != 11) return;
        var max = p.getAttribute(Attributes.MAX_HEALTH);
        if (max == null) return;
        CompoundTag all = p.getPersistentData().getCompound(DATA);
        // only ever our own modifiers are touched, and one with no record behind it (a lost record, an old save) is taken off: nothing stays on a player for good
        for (AttributeModifier m : new ArrayList<>(max.getModifiers())) {
            if (!NAME.equals(m.getName())) continue;
            boolean held = false;
            for (String src : all.getAllKeys()) if (uuid(src).equals(m.getId())) { held = true; break; }
            if (!held) max.removeModifier(m.getId());
        }
        if (all.isEmpty()) {
            if (p.hasEffect(EFFECT.get())) refresh(p, all);
            return;
        }
        long now = p.level().getGameTime();
        for (String src : new ArrayList<>(all.getAllKeys())) {
            Entity holder = p.serverLevel().getEntity(UUID.fromString(src));
            CompoundTag c = all.getCompound(src);
            boolean near = holder != null && holder.isAlive() && holder.distanceToSqr(p) < REACH * REACH;
            if (near) {
                c.putLong("seen", now);
            } else {      // it fell, or you are away from it
                release(p, src, p.getPersistentData().getCompound(DATA));
                p.displayClientMessage(Component.literal("What it took of you returns.").withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC), true);
                continue;
            }
            if (max.getModifier(uuid(src)) == null) apply(p, src, c.getFloat("lost"));      // survives a reload of attributes
        }
        refresh(p, p.getPersistentData().getCompound(DATA));
    }
}
