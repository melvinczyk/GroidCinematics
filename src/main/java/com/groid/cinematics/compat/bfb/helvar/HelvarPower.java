package com.groid.cinematics.compat.bfb.helvar;

import com.groid.cinematics.gear.armor.GroidArmors;
import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.KeptGuard;
import com.groid.cinematics.gear.armor.power.Powers;
import com.groid.cinematics.gear.armor.power.SoulLedger;
import com.groid.cinematics.helvar.host.Grasp;
import com.groid.cinematics.helvar.army.HostEntities;
import com.groid.cinematics.helvar.army.SoulFx;
import com.groid.cinematics.helvar.army.SoulZombie;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

import java.util.List;

/**
 * <b>Helvar's armor</b>: a crown for a king of the dead. Its wearer keeps souls the way he does.
 * <ul>
 * <li>Always: <b>the harvest</b>. What dies near the wearer gives up its soul: it arcs into the wearer's own ledger (it opens at their
 * shoulder, and the name is written in) and mends them a little. The first soul brings the ledger itself ({@link SoulLedger}).</li>
 * <li><b>Grasp of the Kept</b>: his soul tentacle (the one his servants call) rises under what the wearer looks at, holds it, and drinks it
 * into them.</li>
 * <li><b>Soul Nova</b>: the souls in the ledger pour out round the wearer; a ring as wide as the blast closes, and it bursts. Each soul
 * spent makes it heavier (up to twenty).</li>
 * <li>The ledger itself, used: <b>raise the kept</b>. Three souls a body: up to three of the dead stand up out of soul sand and fight for
 * the wearer for a minute.</li>
 * </ul>
 */
public final class HelvarPower extends ArmorPower {
    private static final int RAISE_COST = 3, RAISE_TICKS = 20 * 60, NOVA_MAX = 20;

    public HelvarPower() {
        SoulLedger.RAISE = HelvarPower::raise;
    }

    @Override
    public int cooldown(int slot) {
        return slot == Powers.PRIMARY ? 200 : 600;
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        return slot == Powers.PRIMARY ? grasp(level, p) : nova(level, p);
    }

    // ------------------------------------------------------------------ the harvest

    @Override
    public void nearbyDeath(ServerPlayer p, LivingEntity dead, Powers.Use u) {
        if (dead instanceof Player || dead instanceof ArmorStand || dead.getPersistentData().hasUUID(Powers.OWN) || dead instanceof HostEntities.Ephemeral) return;
        ItemStack ledger = SoulLedger.find(p);
        if (ledger == null) {
            if (GroidArmors.LEDGER == null) return;
            ledger = new ItemStack(GroidArmors.LEDGER.get());
            if (!p.getInventory().add(ledger)) {
                p.drop(ledger, false);
                return;
            }
            ledger = SoulLedger.find(p);
            if (ledger == null) return;
            p.displayClientMessage(Component.translatable("power.groidcinematics.helvar.ledger_given").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC), true);
        }
        SoulLedger.write(ledger, dead.getType());
        p.heal(1F);
        Vec3 at = dead.position();
        CineNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p),
                new CineNetwork.PowerHarvest(dead.getType().getDescriptionId(), at.x, at.y, at.z, p.getId()));
    }

    // ------------------------------------------------------------------ the moves

    private static boolean grasp(ServerLevel level, ServerPlayer p) {
        LivingEntity v = Powers.aimed(p, 20);
        if (v == null) return false;
        Powers.anim(p, "helvar_grasp");
        Vec3 at = Powers.floor(level, v.position());
        level.playSound(null, v.blockPosition(), SoundEvents.WARDEN_DIG, SoundSource.PLAYERS, 1.5F, 0.7F);
        SoulFx.spawn(level, SoulFx.SEAL, at, 30, 1.6F, 0, 0);
        // held where it stands while the tentacle comes up for it
        Powers.hold(v, 40);
        float drain = Math.max(0.01F, Math.min(0.15F, 3F / Math.max(1F, v.getMaxHealth())));
        if (Grasp.available()) {
            Powers.at(p, 8, () -> {
                if (!v.isAlive()) return;
                var t = Grasp.grab(level, p, v, Powers.floor(level, v.position()), 60, drain);
                com.groid.cinematics.GroidCinematics.LOG.debug("[powers] grasp {} -> {}", v, t);
            });
        } else {
            // no tentacle (GeckoLib's host is missing): the souls are drawn out along a stream instead
            SoulFx.stream(level, v, p, 60);
            for (int i = 1; i <= 6; i++)
                Powers.at(p, i * 10, () -> {
                    if (v.isAlive() && Powers.hit(p, v, 3F, p.position(), 0, 0)) p.heal(2F);
                });
        }
        return true;
    }

    private static boolean nova(ServerLevel level, ServerPlayer p) {
        ItemStack ledger = SoulLedger.find(p);
        int souls = ledger == null ? 0 : SoulLedger.spend(ledger, Math.min(NOVA_MAX, SoulLedger.total(ledger))).size();
        int wind = 36;
        double reach = 9 + souls * 0.15;
        Vec3 c = p.position();
        Powers.anim(p, "helvar_nova");
        SoulFx.spawn(level, SoulFx.NOVA, c, wind + 30, (float) reach, wind, 1);
        if (souls > 0) SoulFx.follow(level, SoulFx.ORBIT, p, wind, 1.6F, Math.min(12, souls));
        level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 1.6F, 0.6F);
        p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 14, 1, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, wind + 20, 0, false, false));
        Powers.use(p).noFallUntil = level.getGameTime() + wind + 40;
        float blast = 10F + souls * 1.2F;
        Powers.at(p, wind, () -> {
            level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2F, 0.6F);
            level.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2F, 0.6F);
            SoulFx.spawn(level, SoulFx.BURST, p.position().add(0, 1, 0), 16, 0.9F, 0, 0);
            Powers.shake(level, p.position(), (float) reach, 0.8F, 18);
            for (LivingEntity v : Powers.foes(p, c, reach, 6)) {
                if (!p.hasLineOfSight(v)) continue;
                Powers.hit(p, v, blast, c, 1.4, 0.6);
            }
        });
        return true;
    }

    /** The ledger used: three souls a body, up to three, raised round the keeper. */
    private static void raise(ServerPlayer p, ItemStack ledger) {
        if (p.getCooldowns().isOnCooldown(ledger.getItem())) return;
        int bodies = Math.min(3, SoulLedger.total(ledger) / RAISE_COST);
        if (bodies <= 0) {
            p.displayClientMessage(Component.translatable("power.groidcinematics.helvar.too_few", RAISE_COST).withStyle(ChatFormatting.GRAY), true);
            return;
        }
        ServerLevel level = p.serverLevel();
        List<String> spent = SoulLedger.spend(ledger, bodies * RAISE_COST);
        p.getCooldowns().addCooldown(ledger.getItem(), 20 * 20);
        Powers.anim(p, "helvar_ledger");
        level.playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.5F, 0.6F);
        level.playSound(null, p.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 2F, 0.5F);
        Vec3 face = Vec3.directionFromRotation(0, p.getYRot());
        for (int i = 0; i < bodies; i++) {
            double a = Math.toRadians(p.getYRot() + 90 + (i - (bodies - 1) / 2.0) * 50);
            Vec3 spot = Powers.floor(level, p.position().add(face.scale(2.2)).add(Math.cos(a) * 1.8, 0, Math.sin(a) * 1.8));
            int delay = 14 + i * 6;
            SoulFx.spawn(level, SoulFx.SEAL, spot, delay + 10, 1.2F, 0, 0);
            Powers.at(p, delay, () -> {
                SoulFx.spawn(level, SoulFx.RISE, spot, 30, 1, 0, 0);
                SoulZombie z = HostEntities.SOUL_ZOMBIE.get().create(level);
                if (z == null) return;
                z.moveTo(spot.x, spot.y, spot.z, p.getYRot(), 0);
                z.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(spot)), MobSpawnType.MOB_SUMMONED, null, null);
                z.setBaby(false);
                z.getPersistentData().putBoolean(SoulZombie.RETURNED, true);
                // a keeper's dead are stronger than Helvar's rank and file, and stronger for every soul his ledger gave up for them
                var hp = z.getAttribute(Attributes.MAX_HEALTH);
                if (hp != null) hp.setBaseValue(40 + spent.size() * 2);
                var dmg = z.getAttribute(Attributes.ATTACK_DAMAGE);
                if (dmg != null) dmg.setBaseValue(8);
                z.setHealth(z.getMaxHealth());
                z.setCanPickUpLoot(false);
                KeptGuard.raise(z, p, RAISE_TICKS);
                level.addFreshEntity(z);
                level.playSound(null, BlockPos.containing(spot), SoundEvents.ZOMBIE_AMBIENT, SoundSource.PLAYERS, 1F, 0.5F);
            });
        }
    }
}
