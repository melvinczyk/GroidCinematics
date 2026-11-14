package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.ability.PowerBlock;
import com.groid.cinematics.added.bestiary.neo.bus.api.IEventBus;
import com.groid.cinematics.added.bestiary.neo.neoforge.common.NeoForge;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.entity.living.LivingDamageEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.entity.living.LivingIncomingDamageEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredHolder;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredRegister;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * GROID: by hand, in place of Vaskar's Bestiary's Beasts hub (tools/port_bestiary.py). Only the five lair bosses, what they throw or leave, and their two
 * effects, all as groidcinematics:bs_&lt;name&gt;. No items (loot, trophies, discs and spawn eggs are cut: a memory pays the Hall's table), no spawning, no
 * dens: the Ledger, which kept one boss of each kind per world, is a stand-in that lets every memory have its own.
 */
public final class Beasts {
    public static final Logger LOG = LoggerFactory.getLogger("groid/bestiary");
    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, "bestiary");
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, "bestiary");

    public static final DeferredHolder<EntityType<?>, EntityType<SandMaw>> SAND_MAW = TYPES.register("sand_maw", () -> EntityType.Builder.of(SandMaw::new, MobCategory.MONSTER).sized(2.4f, 6.5f).clientTrackingRange(16).updateInterval(1).fireImmune().build("bs_sand_maw"));
    public static final DeferredHolder<EntityType<?>, EntityType<DeepMother>> DEEP_MOTHER = TYPES.register("deep_mother", () -> EntityType.Builder.of(DeepMother::new, MobCategory.MONSTER).sized(6.0f, 5.0f).clientTrackingRange(16).updateInterval(1).build("bs_deep_mother"));
    public static final DeferredHolder<EntityType<?>, EntityType<DeepArm>> DEEP_ARM = TYPES.register("deep_arm", () -> EntityType.Builder.of(DeepArm::new, MobCategory.MISC).sized(2.2f, 8.5f).clientTrackingRange(10).updateInterval(1).noSave().build("bs_deep_arm"));
    public static final DeferredHolder<EntityType<?>, EntityType<Meteor>> METEOR = TYPES.register("meteor", () -> EntityType.Builder.of(Meteor::new, MobCategory.MISC).sized(1.2f, 1.2f).clientTrackingRange(10).updateInterval(1).noSave().fireImmune().build("bs_meteor"));
    public static final DeferredHolder<EntityType<?>, EntityType<InkGlob>> INK_GLOB = TYPES.register("ink_glob", () -> EntityType.Builder.of(InkGlob::new, MobCategory.MISC).sized(0.6f, 0.6f).clientTrackingRange(8).updateInterval(1).noSave().build("bs_ink_glob"));
    public static final DeferredHolder<EntityType<?>, EntityType<EmberHeart>> EMBER_HEART = TYPES.register("ember_heart", () -> EntityType.Builder.of(EmberHeart::new, MobCategory.MONSTER).sized(3.6f, 5.0f).clientTrackingRange(16).fireImmune().build("bs_ember_heart"));
    public static final DeferredHolder<EntityType<?>, EntityType<IceColossus>> ICE_COLOSSUS = TYPES.register("ice_colossus", () -> EntityType.Builder.of(IceColossus::new, MobCategory.MONSTER).sized(4.0f, 4.4f).clientTrackingRange(16).build("bs_ice_colossus"));
    public static final DeferredHolder<EntityType<?>, EntityType<TrapCrown>> TRAP_CROWN = TYPES.register("trap_crown", () -> EntityType.Builder.of(TrapCrown::new, MobCategory.MONSTER).sized(3.6f, 3.4f).clientTrackingRange(16).updateInterval(1).build("bs_trap_crown"));
    public static final DeferredHolder<EntityType<?>, EntityType<AcidBlob>> ACID_BLOB = TYPES.register("acid_blob", () -> EntityType.Builder.of(AcidBlob::new, MobCategory.MISC).sized(0.6f, 0.6f).clientTrackingRange(8).updateInterval(1).noSave().build("bs_acid_blob"));
    public static final DeferredHolder<EntityType<?>, EntityType<AcidSplat>> ACID_SPLAT = TYPES.register("acid_splat", () -> EntityType.Builder.of(AcidSplat::new, MobCategory.MISC).sized(2.0f, 0.1f).clientTrackingRange(8).updateInterval(20).noSave().build("bs_acid_splat"));
    public static final DeferredHolder<EntityType<?>, EntityType<BeastCorpse>> CORPSE = TYPES.register("beast_corpse", () -> EntityType.Builder.of(BeastCorpse::new, MobCategory.MISC).sized(3.0f, 2.0f).clientTrackingRange(12).updateInterval(2).fireImmune().build("bs_beast_corpse"));
    /** The Trap Crown's roots and other moving blocks (the Abilities registry's, the only part of it kept). */
    public static final DeferredHolder<EntityType<?>, EntityType<PowerBlock>> POWER_BLOCK = TYPES.register("power_block", () -> EntityType.Builder.<PowerBlock>of(PowerBlock::new, MobCategory.MISC).sized(0.0f, 0.0f).clientTrackingRange(10).updateInterval(1).noSave().build("bs_power_block"));

    public static final DeferredHolder<MobEffect, MobEffect> INKED = EFFECTS.register("inked", () -> new MobEffect(MobEffectCategory.HARMFUL, 2757680) {});
    public static final DeferredHolder<MobEffect, MobEffect> FALL = EFFECTS.register("beast_fall", () -> new MobEffect(MobEffectCategory.NEUTRAL, 16771232) {});

    /** The bosses' loot items: not ported. Their loot lists come out empty. */
    public static final Supplier<Item> COLOSSUS_HEART = () -> Items.AIR, CROWN_LOBE = () -> Items.AIR, CROWN_NECTAR = () -> Items.AIR, DEEP_EYE = () -> Items.AIR,
            DEEP_INK = () -> Items.AIR, EMBER_CORE = () -> Items.AIR, SAND_MAW_TOOTH = () -> Items.AIR, DISC_SAND_MAW = () -> Items.AIR,
            DISC_ICE_COLOSSUS = () -> Items.AIR, DISC_EMBER_HEART = () -> Items.AIR, DISC_DEEP_MOTHER = () -> Items.AIR, DISC_TRAP_CROWN = () -> Items.AIR;

    private Beasts() {}

    public static void register(IEventBus bus) {
        BeastFx.register(bus);
        BeastSounds.register(bus);
        ColossusSounds.register(bus);
        GuardSounds.register(bus);
        ColossusIce.register(bus);
        CrownRoot.register(bus);
        HollowFlora.register(bus);
        TYPES.register(bus);
        EFFECTS.register(bus);
        FightLog.init();
        // the original's damage rules against players: its bosses hit a fifth harder (the Deep Mother a third), never more than 60 % of a life at once
        NeoForge.EVENT_BUS.addListener(LivingIncomingDamageEvent.class, e -> {
            if (!(e.getEntity() instanceof Player)) return;
            Entity by = e.getSource().getEntity();
            if (by instanceof DeepMother) e.setAmount(e.getAmount() * 1.3f);
            else if (by instanceof Beast || by instanceof SandMaw) e.setAmount(e.getAmount() * 1.2f);
        });
        NeoForge.EVENT_BUS.addListener(LivingDamageEvent.Pre.class, e -> {
            if (!(e.getEntity() instanceof Player p)) return;
            Entity by = e.getSource().getEntity();
            if (by instanceof Beast || by instanceof SandMaw || by instanceof DeepMother) e.setNewDamage(Math.min(e.getNewDamage(), p.getMaxHealth() * 0.6f));
        });
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingChangeTargetEvent e) -> {
            if (e.getNewTarget() instanceof DeepMother && e.getEntity() instanceof Mob) e.setCanceled(true);
        });
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.EntityJoinLevelEvent e) -> {
            if (e.loadedFromDisk() && e.getEntity().getTags().contains("skarrn_beast_flung")) e.setCanceled(true);
        });
    }

    public static void attributes(net.minecraftforge.event.entity.EntityAttributeCreationEvent e) {
        e.put(SAND_MAW.get(), SandMaw.attributes().build());
        e.put(DEEP_MOTHER.get(), DeepMother.attributes().build());
        e.put(EMBER_HEART.get(), EmberHeart.attributes().build());
        e.put(ICE_COLOSSUS.get(), IceColossus.attributes().build());
        e.put(TRAP_CROWN.get(), TrapCrown.attributes().build());
    }

    public static boolean soft(BlockGetter level, BlockPos p, BlockState s) {
        if (s.isAir() || s.hasBlockEntity()) return false;
        float hard = s.getDestroySpeed(level, p);
        return hard >= 0.0f && hard < 10.0f && s.getBlock().getExplosionResistance() < 600.0f && !s.is(BlockTags.WITHER_IMMUNE) && !s.is(BlockTags.DRAGON_IMMUNE);
    }

    /** GROID: loot is the Hall's: the boss leaves nothing of its own. */
    static List<ItemStack> withDisc(List<ItemStack> loot, Supplier<Item> disc, RandomSource r) {
        return List.of();
    }

    /** A memory boss has no den to walk home to. */
    static void homeward(Mob m, ServerLevel level, String name) {}

    /** GROID: the original kept one boss of each kind per world, with dens and a respawn wait. In a memory every fight has its own; nothing is kept. */
    public static final class Ledger {
        private Ledger() {}

        public static void died(ServerLevel level, String who) {}

        public static long untilBack(ServerLevel level, String who) {
            return 0L;
        }

        @Nullable
        public static UUID one(ServerLevel level, String who) {
            return null;
        }

        public static void gone(ServerLevel level, String who) {}

        public static boolean dead(ServerLevel level, String who) {
            return false;
        }

        public static boolean free(ServerLevel level, String who) {
            return true;
        }

        @Nullable
        public static BlockPos den(ServerLevel level, String who) {
            return null;
        }

        public static boolean claim(ServerLevel level, String name, UUID id) {
            return true;
        }

        public static boolean counts(ServerLevel level, String name, UUID id, boolean ledgered) {
            return false;
        }

        public static void born(ServerLevel level, String name, UUID id) {}

        public static void born(ServerLevel level, String who) {}
    }
}
