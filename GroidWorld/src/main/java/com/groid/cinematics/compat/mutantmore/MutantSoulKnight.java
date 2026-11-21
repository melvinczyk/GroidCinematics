package com.groid.cinematics.compat.mutantmore;

import com.alexander.mutantmore.entities.MutantWitherSkeleton;
import com.groid.cinematics.helvar.host.SoulTentacle;
import com.groid.cinematics.helvar.army.Aggro;
import com.groid.cinematics.helvar.army.SoulBlows;
import com.groid.cinematics.helvar.army.SoulFx;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The Mutant Soul Knight: Mutant More's Mutant Wither Skeleton (its body, its animations, its lunge, its wither slashes and rib crush)
 * in the black of Helvar's soul knights, the elite of his host. What he made of it:
 * <ul>
 * <li><b>its blows take the soul</b> ({@link SoulBlows}): armour does not turn them, a stream of souls runs into it, it heals on them;</li>
 * <li><b>it wields the Underworld Knight's own swords</b> (Block Factory's Bosses), not scimitars;</li>
 * <li>no wither breath (the mod's blinding gas);</li>
 * <li><b>the call of the dead</b>: at two thirds and at one third of its life it rises from its crouch (the mod's own intro) and calls
 * soul tentacles up under everyone near. Where they will rise is drawn on the ground first.</li>
 * </ul>
 */
public class MutantSoulKnight extends MutantWitherSkeleton {
    private static final int WARN = 40;
    private int calls;
    private final List<Pending> pending = new ArrayList<>();

    private record Pending(long due, UUID victim, Vec3 at) {}

    public MutantSoulKnight(EntityType<? extends MutantWitherSkeleton> type, Level level) {
        super(type, level);
        SoulBlows.mark(this);
    }

    /** Mutant More's own walk and hurt griefing (blocks broken round it as it moves and when it is struck) ignores the mobGriefing game rule and our events. */
    @Override
    public net.minecraftforge.common.ForgeConfigSpec.ConfigValue<Boolean> walkGriefingConfig() {
        return com.groid.cinematics.CineConfig.MOB_GRIEFING.get() ? super.walkGriefingConfig() : com.groid.cinematics.helvar.army.NoGrief.off();
    }

    @Override
    public net.minecraftforge.common.ForgeConfigSpec.ConfigValue<Boolean> hurtGriefingConfig() {
        return com.groid.cinematics.CineConfig.MOB_GRIEFING.get() ? super.hurtGriefingConfig() : com.groid.cinematics.helvar.army.NoGrief.off();
    }

    /** Its wither breath (a blinding black gas) is the mod's, not his: he has the draw of souls instead. */
    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.removeAllGoals(g -> g instanceof com.alexander.mutantmore.ai.goals.mutant_wither_skeleton.MutantWitherSkeletonWitherBreathAttackGoal);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance diff) {
        Item big = item("block_factorys_bosses:large_sword"), small = item("block_factorys_bosses:knight_sword");
        if (big == null || small == null) {
            super.populateDefaultEquipmentSlots(random, diff);
            return;
        }
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(big));
        setDropChance(EquipmentSlot.MAINHAND, 0F);
        setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(small));
        setDropChance(EquipmentSlot.OFFHAND, 0F);
    }

    private static Item item(String id) {
        var key = new ResourceLocation(id);
        return ForgeRegistries.ITEMS.containsKey(key) ? ForgeRegistries.ITEMS.getValue(key) : null;
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return other instanceof LivingEntity le && Aggro.hosts(le) || super.isAlliedTo(other);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public List<AbstractTickableSoundInstance> getBattleMusic() {
        return new ArrayList<>();                      // the host has its drums
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit && !level().isClientSide() && calls < 2 && isAlive() && getHealth() <= getMaxHealth() * (calls == 0 ? 0.66F : 0.33F)) {
            calls++;
            call();
        }
        return hit;
    }

    /** It rises (the mod's intro) and the dead come up under everyone near. */
    private void call() {
        onMutated();
        ServerLevel level = (ServerLevel) level();
        level.playSound(null, blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 3F, 0.6F);
        for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(24, 8, 24), p -> p.isAlive() && !p.isCreative() && !p.isSpectator())) {
            Vec3 at = p.position();
            SoulFx.decal(level, at, 1.7F, WARN);
            pending.add(new Pending(level.getGameTime() + WARN, p.getUUID(), at));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || pending.isEmpty()) return;
        ServerLevel level = (ServerLevel) level();
        for (var it = pending.iterator(); it.hasNext(); ) {
            Pending p = it.next();
            if (level.getGameTime() < p.due()) continue;
            it.remove();
            if (level.getEntity(p.victim()) instanceof LivingEntity v && v.isAlive()) SoulTentacle.grab(level, this, v, p.at(), 80, 0.07F);
        }
    }
}
