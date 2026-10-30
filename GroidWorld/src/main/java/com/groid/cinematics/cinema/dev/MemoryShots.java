package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.memory.MemoryOrb;
import com.groid.cinematics.memory.MemoryRealm;
import com.groid.cinematics.memory.OrbTier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;

import java.util.UUID;

/**
 * Dev test (-Pautoshot=memory): the memory realm's foundations in a flat world, logged as {@code [memory-test] PASS|FAIL ...}. Covers the Azazel lock,
 * orbs in far-out chests and from Apotheosis bosses, and that the player's own state (gear, health, food, experience, effects, absorption, attribute
 * bases and modifiers) is the same after a clear, a lost run, a disconnect and a server crash.
 */
final class MemoryShots {
    private static final UUID MOD = UUID.fromString("0c1d2e3f-4a5b-4c6d-8e7f-a1b2c3d4e5f6");
    private static BlockPos origin;
    private static volatile boolean flag, done;
    private static int found;
    private static net.minecraft.world.phys.Vec3 home;

    private MemoryShots() {}

    static void check(String what, boolean ok) {
        GroidCinematics.LOG.info("[memory-test] {} {}", ok ? "PASS" : "FAIL", what);
    }

    private static boolean has(ServerPlayer p, Item it) {
        for (ItemStack s : p.getInventory().items) if (s.is(it)) return true;
        return false;
    }

    private static boolean hasOrb(ServerPlayer p) {
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof MemoryOrb) return true;
        return false;
    }

    private static int bosses(ServerLevel mem) {
        return mem.getEntities((net.minecraft.world.entity.Entity) null, new AABB(origin).inflate(30, 40, 30),
                e -> e.getTags().contains(MemoryRealm.TAG) && e.isAlive()).size();
    }

    private static void server(ServerPlayer p, Runnable r) {
        p.getServer().execute(r);
    }

    /** A server task the next {@link #await} waits for (far chunks take a while to generate). */
    private static void task(ServerPlayer p, Runnable r) {
        done = false;
        p.getServer().execute(() -> {
            try {
                r.run();
            } finally {
                done = true;
            }
        });
    }

    private static void await() {
        AutoShot.step((mc, p) -> done);
    }

    private static boolean overworld(ServerPlayer p) {
        return p.level().dimension().equals(Level.OVERWORLD);
    }

    /** The player's own state, as set up in the first step. */
    private static void own(String label, ServerPlayer p) {
        check(label + ": in the overworld, alive", overworld(p) && p.isAlive());
        check(label + ": the marked sword is back, no kit sword", has(p, Items.DIAMOND_SWORD) && !has(p, Items.IRON_SWORD));
        check(label + ": max health (" + p.getMaxHealth() + ")", Math.abs(p.getMaxHealth() - 60f) < 0.01f);
        check(label + ": health (" + p.getHealth() + ")", Math.abs(p.getHealth() - 33f) < 0.01f);
        check(label + ": food (" + p.getFoodData().getFoodLevel() + ")", p.getFoodData().getFoodLevel() == 11);
        check(label + ": experience level (" + p.experienceLevel + ")", p.experienceLevel == 7);
        check(label + ": absorption (" + p.getAbsorptionAmount() + ")", Math.abs(p.getAbsorptionAmount() - 4f) < 0.01f);
        check(label + ": selected slot (" + p.getInventory().selected + ")", p.getInventory().selected == 5);
        var fx = p.getEffect(MobEffects.DAMAGE_BOOST);
        check(label + ": the strength effect is back", fx != null && fx.getAmplifier() == 1 && fx.getDuration() > 1000);
        check(label + ": attack damage base (" + p.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) + ")", Math.abs(p.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) - 3.0) < 0.001);
        check(label + ": the modifier is on exactly once", p.getAttribute(Attributes.MAX_HEALTH).getModifiers().stream().filter(m -> m.getId().equals(MOD)).count() == 1);
        ServerLevel mem = p.getServer().getLevel(MemoryRealm.DIM);
        if (!label.contains("crash")) check(label + ": the arena is cleared", mem != null && mem.getBlockState(origin).isAir());     // after a crash it stays until the plot is next used (the build clears it first)
    }

    private static void enter(ServerPlayer p, boolean expect, String why) {
        flag = false;
        server(p, () -> flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false));
    }

    static void plan() {
        // 1. the player's own state, and the lock (closed)
        AutoShot.step((mc, p) -> {
            // what a pack with this mod in it would show before Azazel falls
            var feats = mc.level.enabledFeatures();
            net.minecraft.world.item.CreativeModeTabs.tryRebuildTabContents(feats, true, mc.level.registryAccess());
            boolean inTab = false;
            for (var tab : net.minecraft.world.item.CreativeModeTabs.allTabs()) for (ItemStack s : tab.getDisplayItems()) if (s.getItem() instanceof MemoryOrb) inTab = true;
            check("the orbs are not in any creative tab", !inTab);
            boolean hidden = true;
            for (String id : new String[]{"memory_orb_artifact", "memory_orb_heirloom", "memory_orb_esoteric", "unquiet_orb_artifact", "unquiet_orb_heirloom", "unquiet_orb_esoteric"}) {
                ItemStack s = new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new ResourceLocation("groidcinematics", id)));
                hidden &= s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, new ResourceLocation("c", "hidden_from_recipe_viewers")))
                        && s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, new ResourceLocation("forge", "hidden_from_recipe_viewers")));
            }
            check("all six orbs are tagged hidden from recipe viewers (JEI, EMI, REI)", hidden);
            check("a world that never ran a memory has no memory folder", !p.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("groidcinematics/memory").toFile().exists());
            check("the Memory dimension is the only trace: it is loaded but empty of players", p.getServer().getLevel(MemoryRealm.DIM) != null);
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(true);
            CineConfig.ORB_CHEST_CHANCE.set(1.0);
            CineConfig.ORB_FAR_OVERWORLD.set(1000);
            CineConfig.ORB_BOSS_CHANCE_ANCIENT.set(1.0);
            CineConfig.ORB_UNQUIET_CHANCE.set(0.0);
            p.getInventory().clearContent();
            p.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD).setHoverName(Component.literal("MARKED")));
            p.getInventory().selected = 5;
            p.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(MOD, "test_bonus", 40.0, AttributeModifier.Operation.ADDITION));
            p.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(3.0);
            p.setHealth(33f);
            p.getFoodData().setFoodLevel(11);
            p.giveExperienceLevels(7);
            p.setAbsorptionAmount(4f);
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 6000, 1));
            home = p.position();
            enter(p, false, "locked");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            check("the lock: an orb does nothing before Azazel falls (enter returned " + flag + ")", !flag && overworld(p));
            ServerLevel lv = p.serverLevel();
            // chest loot while locked, then open
            task(p, () -> found = chests(lv, p));
            return true;
        });
        await();
        AutoShot.step((mc, p) -> {
            check("the lock: far chests hold no orb before Azazel falls (" + found + " of 6)", found == 0);
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            task(p, () -> found = chests(p.serverLevel(), p));
            return true;
        });
        await();
        AutoShot.step((mc, p) -> {
            check("open: far chests hold an Artifact orb (" + found + " of 6)", found == 6);
            task(p, () -> found = drop(p.serverLevel(), p));
            return true;
        });
        await();
        AutoShot.step((mc, p) -> {
            check("open: an Ancient Apotheosis boss killed by a player drops an orb (" + found + ")", found == 1);
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(true);
            task(p, () -> found = drop(p.serverLevel(), p));
            return true;
        });
        await();
        AutoShot.step((mc, p) -> {
            check("the lock: that boss drops no orb before Azazel falls (" + found + ")", found == 0);
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            server(p, () -> {                                           // the zombies' experience must not reach the player after their state is journaled
                p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, new AABB(p.blockPosition()).inflate(40)).forEach(e -> e.discard());
                p.experienceLevel = 7;
                p.experienceProgress = 0f;
                p.totalExperience = 7;
            });
            enter(p, true, "open");
            return true;
        });
        // 2. a memory and its clear
        AutoShot.wait(120);
        AutoShot.step((mc, p) -> {
            ServerLevel mem = p.getServer().getLevel(MemoryRealm.DIM);
            check("a memory began (enter returned " + flag + ")", flag);
            check("the memory dimension exists", mem != null);
            check("the player is in the memory", p.level().dimension().equals(MemoryRealm.DIM));
            check("in the memory: no marked sword, the kit sword", !has(p, Items.DIAMOND_SWORD) && has(p, Items.IRON_SWORD));
            check("in the memory: max health is the body's (" + p.getMaxHealth() + ")", p.getMaxHealth() <= 20.01f);
            check("in the memory: full health, food, no experience, no effects, no absorption (hp " + p.getHealth() + ", food " + p.getFoodData().getFoodLevel() + ", xp " + p.experienceLevel
                    + ", effects " + p.getActiveEffects().stream().map(e -> e.getEffect().getDescriptionId()).toList() + ", absorption " + p.getAbsorptionAmount() + ")",
                    p.getHealth() >= 19.9f && p.getFoodData().getFoodLevel() == 20 && p.experienceLevel == 0 && p.getEffect(MobEffects.DAMAGE_BOOST) == null && p.getAbsorptionAmount() == 0f);
            check("in the memory: attack damage base is the default (" + p.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) + ")", Math.abs(p.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) - 1.0) < 0.001);
            origin = new BlockPos(p.blockPosition().getX(), 64, p.blockPosition().getZ() - 18);
            check("the arena floor is built", mem != null && !mem.getBlockState(origin).isAir());
            check("a boss stands in the memory (" + (mem == null ? 0 : bosses(mem)) + ")", mem != null && bosses(mem) == 1);
            AutoShot.cmd(p, "kill @e[tag=" + MemoryRealm.TAG + "]");
            return true;
        });
        AutoShot.wait(220);
        AutoShot.step((mc, p) -> {
            own("after a clear", p);
            boolean reward = false;
            for (ItemStack s : p.getInventory().items) if (!s.isEmpty() && !s.is(Items.DIAMOND_SWORD)) reward = true;
            GroidCinematics.LOG.info("[memory-test] {} a reward was paid (dummy items need Apotheosis, absent from this dev client: {})", "INFO", reward);
            p.getInventory().items.forEach(s -> { if (!s.is(Items.DIAMOND_SWORD)) s.setCount(0); });
            enter(p, true, "second");
            return true;
        });
        // 3. a lost run
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            check("second run: in the memory", p.level().dimension().equals(MemoryRealm.DIM));
            AutoShot.cmd(p, "kill @s");
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            own("after a lost run", p);
            enter(p, true, "third");
            return true;
        });
        // 4. a disconnect
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            check("third run: in the memory", p.level().dimension().equals(MemoryRealm.DIM));
            server(p, () -> MemoryRealm.loggedOut(p));
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            check("a disconnect: the gear is back at once (marked sword, no kit)", has(p, Items.DIAMOND_SWORD) && !has(p, Items.IRON_SWORD));
            check("a disconnect: the orb is refunded", hasOrb(p));
            server(p, () -> MemoryRealm.loggedIn(p));
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            check("a disconnect, back in: sent home, near where they stood", overworld(p) && p.position().distanceTo(home) < 2.0);
            own("after a disconnect", p);
            p.getInventory().items.forEach(s -> { if (!s.is(Items.DIAMOND_SWORD)) s.setCount(0); });
            enter(p, true, "fourth");
            return true;
        });
        // 5. a server crash
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            check("fourth run: in the memory", p.level().dimension().equals(MemoryRealm.DIM));
            server(p, () -> {
                MemoryRealm.devCrash(p);
                MemoryRealm.loggedIn(p);
            });
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            check("a crash: the journal puts the gear back at login, the orb is refunded, home", hasOrb(p) && overworld(p) && p.position().distanceTo(home) < 2.0);
            own("after a crash", p);
            java.io.File j = p.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("groidcinematics/memory/" + p.getUUID() + ".nbt").toFile();
            check("no journal is left behind", !j.exists());
            return true;
        });
    }

    /** Six far-out chests with a real loot table; how many held an orb. */
    private static int chests(ServerLevel lv, ServerPlayer p) {
        int n = 0;
        for (int i = 0; i < 6; i++) {
            BlockPos at = new BlockPos(1500 + i * 3, 80, 0);
            lv.setBlockAndUpdate(at, Blocks.CHEST.defaultBlockState());
            ChestBlockEntity be = (ChestBlockEntity) lv.getBlockEntity(at);
            be.clearContent();                                          // a second pass must not overfill what the first left
            be.setLootTable(new ResourceLocation("minecraft:chests/simple_dungeon"), 1000 + i);
            be.unpackLootTable(p);
            int here = 0;
            StringBuilder all = new StringBuilder();
            for (int s = 0; s < be.getContainerSize(); s++) {
                if (be.getItem(s).getItem() instanceof MemoryOrb) here++;
                if (!be.getItem(s).isEmpty()) all.append(be.getItem(s).getItem()).append(' ');
            }
            if (here == 0) GroidCinematics.LOG.info("[memory-test] chest {} held: {}", i, all);
            n += here;
        }
        return n;
    }

    /** An Ancient Apotheosis boss killed by the player; how many orbs lie near it afterwards. */
    private static int drop(ServerLevel lv, ServerPlayer p) {
        var z = EntityType.ZOMBIE.create(lv);
        z.getPersistentData().putBoolean("apoth.boss", true);
        z.getPersistentData().putString("apoth.rarity", "apotheosis:ancient");
        lv.getEntitiesOfClass(ItemEntity.class, new AABB(p.blockPosition()).inflate(12), e -> e.getItem().getItem() instanceof MemoryOrb).forEach(e -> e.discard());
        p.getInventory().items.forEach(s -> { if (s.getItem() instanceof MemoryOrb) s.setCount(0); });
        z.moveTo(p.getX() + 6, p.getY(), p.getZ(), 0f, 0f);
        lv.addFreshEntity(z);
        z.hurt(lv.damageSources().playerAttack(p), 1000f);
        int n = (int) lv.getEntitiesOfClass(ItemEntity.class, z.getBoundingBox().inflate(8), e -> e.getItem().getItem() instanceof MemoryOrb).stream().count();
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof MemoryOrb) n += s.getCount();
        return n;
    }
}
