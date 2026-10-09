package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.lore.helvar.Bearers;
import com.groid.cinematics.net.CineNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * <b>The tithe.</b> A camp is not only a place to be torn down: it is where Helvar keeps what he has taken. The people of the land he has
 * claimed are kneeling in his camp, bound, and <i>every few minutes one of them is written into the ledger</i>: the Standard draws the soul out
 * of them across the camp (a thread of souls, three seconds) and they stand up again as a Soul Zombie of the garrison.
 * <ul>
 * <li><b>Free them.</b> Right-click a captive (sneaking, the garrison does not notice; standing, it does). It runs from him, thanks you
 * (Hero of the Village, emeralds, experience) and is no more his. A captive being drawn can still be saved in those three seconds.</li>
 * <li><b>Two ways in.</b> The Standard is warded while banners stand <i>and</i> fewer than {@link #ENOUGH} captives are free. Cut down the banners
 * for a fight, or creep in and free {@link #ENOUGH} of them for a quiet one. Either leaves him open.</li>
 * <li><b>Time is his.</b> The tithe runs whether or not anyone is watching (when it is loaded): a camp left alone empties its pens into its
 * garrison, and the garrison it grew is the one you fight when you come. Villagers here are made for the camp, never taken from a village.</li>
 * </ul>
 */
public final class Captives {
    public static final String TAG = "GroidCaptive", TITHE_AT = "GroidTitheAt";
    public static final int ENOUGH = 2, TITHE_EVERY = 20 * 60 * 8, TITHE_WIND = 60, PEN_R = 5;

    private Captives() {}

    /** {@code n} more captives kneel in the pens round the Standard. */
    public static void seize(ServerLevel level, Camps.Camp k, int n) {
        for (int i = 0; i < n; i++) {
            double a = (k.captives.size() + i) * 2.399 + level.random.nextDouble() * 0.3, r = PEN_R + level.random.nextDouble() * 1.5;
            BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, k.pos.offset((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r)));
            if (!level.getFluidState(at.below()).isEmpty() || Math.abs(at.getY() - k.pos.getY()) > 5) at = k.pos.offset(i - n / 2, 0, -3);
            Villager v = EntityType.VILLAGER.create(level);
            if (v == null) return;
            v.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, (float) Math.toDegrees(Math.atan2(-(k.pos.getX() - at.getX()), k.pos.getZ() - at.getZ())) + 180F, 0);
            v.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null, null);
            var jobs = ForgeRegistries.VILLAGER_PROFESSIONS.getValues().stream().filter(p -> p != VillagerProfession.NONE && p != VillagerProfession.NITWIT).toList();
            if (!jobs.isEmpty()) v.setVillagerData(v.getVillagerData().setProfession(jobs.get(level.random.nextInt(jobs.size()))).setLevel(1 + level.random.nextInt(3)));
            v.setNoAi(true);
            v.setInvulnerable(true);
            v.setPersistenceRequired();
            v.setGlowingTag(true);
            v.setCustomName(Component.literal("Held for the ledger").withStyle(net.minecraft.ChatFormatting.AQUA));
            v.setCustomNameVisible(false);
            v.getPersistentData().putString(TAG, k.standard.toString());
            level.addFreshEntity(v);
            k.captives.add(v.getUUID());
            level.sendParticles(ParticleTypes.SOUL, v.getX(), v.getY() + 0.8, v.getZ(), 8, 0.3, 0.5, 0.3, 0.03);
        }
    }

    /** How many of this camp's captives still kneel (alive, not freed). */
    public static int held(ServerLevel level, Camps.Camp k) {
        int n = 0;
        for (UUID u : k.captives) if (level.getEntity(u) instanceof Villager v && v.isAlive() && v.getPersistentData().contains(TAG)) n++;
        return n;
    }

    /** Every second, for a camp with someone near: voices from the pens, and the tithe. */
    public static void tick(ServerLevel level, Camps.Camp k, long now) {
        if (now % 120 == 0) {
            for (UUID u : k.captives)
                if (level.getEntity(u) instanceof Villager v && v.isAlive() && v.getPersistentData().contains(TAG) && level.random.nextInt(3) == 0) {
                    level.playSound(null, v.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 1.4F, 0.9F);
                    break;
                }
        }
        // a thread is already drawing one of them: finish it
        for (UUID u : new ArrayList<>(k.captives)) {
            if (!(level.getEntity(u) instanceof Villager v) || !v.isAlive()) continue;
            if (v.getPersistentData().contains(TITHE_AT) && now >= v.getPersistentData().getLong(TITHE_AT)) write(level, k, v);
        }
        if (now < k.nextTithe) return;
        k.nextTithe = now + TITHE_EVERY;
        Entity standard = level.getEntity(k.standard);
        for (UUID u : k.captives) {
            if (!(level.getEntity(u) instanceof Villager v) || !v.isAlive() || !v.getPersistentData().contains(TAG) || v.getPersistentData().contains(TITHE_AT) || standard == null) continue;
            v.getPersistentData().putLong(TITHE_AT, now + TITHE_WIND);
            SoulFx.stream(level, v, standard, TITHE_WIND + 10);
            level.playSound(null, v.blockPosition(), SoundEvents.VILLAGER_HURT, SoundSource.NEUTRAL, 1.6F, 0.7F);
            level.playSound(null, v.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.6F, 0.5F);
            break;
        }
    }

    /** The soul is drawn: it stands up a Soul Zombie of the garrison, and the ledger has another line. */
    private static void write(ServerLevel level, Camps.Camp k, Villager v) {
        k.captives.remove(v.getUUID());
        Bearers.ledger(level, v, CineNetwork.LedgerWrite.KEPT);
        Mob z = Units.unit(level, "zombie", v.blockPosition(), k.standard);
        if (z != null) {
            z.getPersistentData().putString("GroidCamp", k.standard.toString());
            z.moveTo(v.getX(), v.getY(), v.getZ(), v.getYRot(), 0);
            level.addFreshEntity(z);
        }
        level.sendParticles(ParticleTypes.SOUL, v.getX(), v.getY() + 1, v.getZ(), 24, 0.3, 0.6, 0.3, 0.06);
        level.playSound(null, v.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.HOSTILE, 1.4F, 0.6F);
        v.discard();
    }

    /** The camp's Standard fell: whoever is still held is let go, quietly. */
    public static void release(ServerLevel level, Camps.Camp k) {
        for (UUID u : k.captives) if (level.getEntity(u) instanceof Villager v && v.isAlive()) unbind(v);
        k.captives.clear();
    }

    private static void unbind(Villager v) {
        v.setNoAi(false);
        v.setInvulnerable(false);
        v.setGlowingTag(false);
        v.setCustomName(null);
        v.getPersistentData().remove(TAG);
        v.getPersistentData().remove(TITHE_AT);
    }

    /** Nothing of his hunts the people he is keeping. */
    @SubscribeEvent
    public static void target(net.minecraftforge.event.entity.living.LivingChangeTargetEvent e) {
        if (e.getNewTarget() != null && e.getNewTarget().getPersistentData().contains(TAG)) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void interact(PlayerInteractEvent.EntityInteract e) {
        if (e.getLevel().isClientSide() || e.getHand() != InteractionHand.MAIN_HAND || !(e.getTarget() instanceof Villager v) || !v.getPersistentData().contains(TAG)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getLevel() instanceof ServerLevel level) || !(e.getEntity() instanceof ServerPlayer p)) return;
        Camps.Camp k = Camps.campOf(level, UUID.fromString(v.getPersistentData().getString(TAG)));
        unbind(v);
        v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 20, 1));
        v.getNavigation().moveTo(v.getX() + (v.getX() - p.getX()) * 6, v.getY(), v.getZ() + (v.getZ() - p.getZ()) * 6, 1.2);
        p.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 20 * 60 * 20, 0));
        ItemStack gift = new ItemStack(Items.EMERALD, 3 + level.random.nextInt(4));
        if (!p.getInventory().add(gift)) p.drop(gift, false);
        ExperienceOrb.award(level, v.position(), 60);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, v.getX(), v.getY() + 1, v.getZ(), 16, 0.4, 0.6, 0.4, 0.02);
        level.playSound(null, v.blockPosition(), SoundEvents.VILLAGER_CELEBRATE, SoundSource.NEUTRAL, 1.5F, 1F);
        if (k == null) return;
        k.captives.remove(v.getUUID());
        k.freed++;
        Camps.data(level).setDirty();
        if (k.freed == ENOUGH && Camps.livingBanners(level, k) > 0) Camps.wardFailed(level, k);
        if (!p.isShiftKeyDown()) {                                          // standing in the open: the garrison sees who did it
            for (Mob m : level.getEntitiesOfClass(Mob.class, new AABB(v.blockPosition()).inflate(24), m -> m.isAlive() && k.standard.toString().equals(m.getPersistentData().getString("GroidCamp"))
                    && !m.getPersistentData().getBoolean("GroidStandard"))) {
                Aggro.alert(level, m, p, 30);
                break;
            }
        }
    }
}
