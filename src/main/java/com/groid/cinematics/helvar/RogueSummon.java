package com.groid.cinematics.helvar;

import com.groid.cinematics.CineConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Helvar's rogue summons. A player carrying summoner scrolls (his pages) is sometimes answered: he laughs, the ground opens and one of
 * the kept rises, outlined in soul-blue, to take them. It is a real fight, and it pays in scrolls: two miniboss scrolls, three focuses, and
 * often an enhancement scroll. An elite (see {@link Elite}): a boss bar, wards, workings drawn on the ground, nothing out-runs it.
 */
public final class RogueSummon {
    public static final String TAG = "GroidRogue", NEXT = "GroidRogueNext";
    private static final UUID HEALTH = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1103");
    private static final int RISE_TICKS = 135, EMERGE_FROM = 42, EMERGE_TO = 118;

    private static final String[] MINIBOSS_SCROLLS = {"kobolediator", "wadjet", "skeletosaurus", "withered_abomination", "beheaded_knight", "resurrected_knight",
            "cerberus", "aptrgangr", "mutant_wither_skeleton", "the_prowler", "ender_golem", "coral_golem", "coralssus", "clawdian", "eel", "invoker", "absorber",
            "evoker", "ravager", "carnager", "nehemoth", "ancient_demon_lord", "juggernaut", "servus_colossus", "incarnation", "relic_earthshaker", "lava_eater",
            "warped_mosco", "bulldrogioth", "trawler", "wrought", "crayfish", "maneater", "gum_worm", "mutant_creeper", "mutant_enderman", "mutant_skeleton",
            "mutant_snow_golem", "mutant_zombie", "mutant_blaze", "mutant_frozen_zombie", "mutant_hoglin", "mutant_husk", "mutant_jungle_zombie", "mutant_shulker",
            "crop_king", "brainiac", "forsaken", "giant", "tank"};
    private static final String[] FOCUSES = {"anchoring", "berserker", "bulwark", "companionship", "dispelling", "dominion", "echo", "enduring", "everlasting",
            "ferocity", "fury", "haste", "leeching", "piercing", "precision", "rending", "sunder", "swiftcall", "undying", "vigor"};

    private static final class Rise {
        final Mob mob;
        final double ground;
        final UUID target;
        final boolean envoy;
        int t;

        Rise(Mob mob, double ground, UUID target, boolean envoy) {
            this.mob = mob;
            this.ground = ground;
            this.target = target;
            this.envoy = envoy;
        }
    }

    private static final List<Rise> RISING = new ArrayList<>();
    /** The last one raised (for the test command to look at). */
    public static Mob last;

    private RogueSummon() {}

    /** The Nether is his: an envoy comes there two and a half times as readily and again after 15 minutes. The Overworld's come after 30, and only at night. */
    private static final double NETHER_CHANCE = 2.5;

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (!RISING.isEmpty()) rise();
        if (e.getServer().getTickCount() % 20 != 0 || !CineConfig.ENABLED.get() || !CineConfig.HELVAR_WATCH.get()) return;
        double base = CineConfig.ROGUE_CHANCE.get();
        if (base <= 0 || com.groid.cinematics.openhand.OpenHand.helvarGone(e.getServer())) return;
        for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) {
            if (!(p.level() instanceof ServerLevel level) || p.isSpectator() || p.gameMode.getGameModeForPlayer() == GameType.CREATIVE) continue;
            if (level.getDifficulty() == Difficulty.PEACEFUL) continue;
            boolean nether = level.dimension() == Level.NETHER;
            // a Sanctum (Jaden's Nether Expansion) is his ground: an envoy is likelier there, even to someone with no scroll, but still rare
            boolean in = nether && inSanctum(level, p.blockPosition());
            if (!nether && (level.dimension() != Level.OVERWORLD || level.isDay())) continue;
            if (level.getGameTime() < p.getPersistentData().getLong(NEXT)) continue;
            // a scroll in the hand is read aloud, and he hears: four times as likely as one merely carried
            double chance = Math.max(holdsScroll(p) ? 4 : carriesScrolls(p) ? 1 : 0, in ? 1 : 0) * base * (nether ? NETHER_CHANCE : 1) * (in ? CineConfig.SANCTUM_CHANCE.get() : 1);
            if (chance <= 0 || level.random.nextDouble() >= chance || hunted(level, p)) continue;
            if (summon(level, p, in)) {
                long next = level.getGameTime() + 20L * 60 * (in ? CineConfig.SANCTUM_COOLDOWN.get() : nether ? CineConfig.ENVOY_COOLDOWN_NETHER.get() : CineConfig.ENVOY_COOLDOWN_OVERWORLD.get());
                // one envoy answers a party: everyone within 128 blocks shares the cooldown, or a group in a Sanctum would each draw their own
                for (ServerPlayer o : level.players()) if (o == p || o.distanceToSqr(p) < 128 * 128) o.getPersistentData().putLong(NEXT, next);
            }
        }
    }

    /** The cooldown survives death (the new body is the same player). */
    @SubscribeEvent
    public static void clone(net.minecraftforge.event.entity.player.PlayerEvent.Clone e) {
        if (e.isWasDeath()) e.getEntity().getPersistentData().putLong(NEXT, e.getOriginal().getPersistentData().getLong(NEXT));
    }

    /** Is one of his envoys already out near this player (sent for them or anyone else)? Never a second. */
    private static boolean hunted(ServerLevel level, ServerPlayer p) {
        return !level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(128), m -> m.isAlive() && m.getPersistentData().getBoolean(TAG)).isEmpty();
    }

    private static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.structure.Structure> SANCTUM =
            net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE, new ResourceLocation("netherexp", "sanctum"));

    /** Is {@code pos} inside one of the Sanctum's pieces? (Nothing happens without that mod: no such structure exists.) */
    private static boolean inSanctum(ServerLevel level, BlockPos pos) {
        return level.structureManager().getStructureWithPieceAt(pos, SANCTUM).isValid();
    }

    public static boolean isScroll(ItemStack s) {
        ResourceLocation k = s.isEmpty() ? null : ForgeRegistries.ITEMS.getKey(s.getItem());
        return k != null && k.getNamespace().equals("summonerscrolls") && k.getPath().endsWith("_summoner_scroll");
    }

    private static boolean holdsScroll(Player p) {
        return isScroll(p.getMainHandItem()) || isScroll(p.getOffhandItem());
    }

    private static boolean carriesScrolls(Player p) {
        for (ItemStack s : p.getInventory().items) if (isScroll(s)) return true;
        return false;
    }

    /**
     * May one of his rise at {@code stand} (the block it would stand in) for {@code p}? Never at someone's home: not within 48 blocks of the
     * player's bed or respawn anchor; in the Overworld only under open sky, on natural ground (never a cave, a roof, a built floor); and in either
     * dimension never among a player's works (three or more beds, doors, chests, furnaces, planks, wool, glass, torches and the like round it).
     */
    public static boolean wild(ServerLevel level, ServerPlayer p, BlockPos stand) {
        return wild(level, p, stand, false);
    }

    /** {@code sanctum}: it is his own ground (full of candles and chests that are not a player's), so only the bed rule applies. */
    public static boolean wild(ServerLevel level, ServerPlayer p, BlockPos stand, boolean sanctum) {
        BlockPos home = p.getRespawnPosition();
        if (home != null && p.getRespawnDimension() == level.dimension() && home.distSqr(stand) < 48 * 48) return false;
        if (level.dimension() == Level.OVERWORLD) {
            if (!level.canSeeSky(stand) || !com.groid.cinematics.helvar.army.Warp.natural(level.getBlockState(stand.below()))) return false;
        }
        if (sanctum) return true;
        int works = 0;
        for (int dx = -8; dx <= 8; dx++)
            for (int dz = -8; dz <= 8; dz++)
                for (int dy = -2; dy <= 5; dy++) {
                    if (made(level.getBlockState(stand.offset(dx, dy, dz))) && ++works >= 3) return false;
                }
        return true;
    }

    /** A block that says someone lives here. */
    private static boolean made(BlockState s) {
        if (s.isAir()) return false;
        return s.hasBlockEntity() || s.is(net.minecraft.tags.BlockTags.BEDS) || s.is(net.minecraft.tags.BlockTags.DOORS) || s.is(net.minecraft.tags.BlockTags.TRAPDOORS)
                || s.is(net.minecraft.tags.BlockTags.PLANKS) || s.is(net.minecraft.tags.BlockTags.WOOL) || s.is(net.minecraft.tags.BlockTags.WOODEN_FENCES)
                || s.is(net.minecraft.tags.BlockTags.CANDLES) || s.is(net.minecraft.tags.BlockTags.RAILS) || s.is(net.minecraft.tags.BlockTags.IMPERMEABLE)
                || s.is(net.minecraft.world.level.block.Blocks.TORCH) || s.is(net.minecraft.world.level.block.Blocks.WALL_TORCH) || s.is(net.minecraft.world.level.block.Blocks.SOUL_TORCH)
                || s.is(net.minecraft.world.level.block.Blocks.LANTERN) || s.is(net.minecraft.world.level.block.Blocks.SOUL_LANTERN) || s.is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE)
                || s.is(net.minecraft.world.level.block.Blocks.LADDER) || s.is(net.minecraft.world.level.block.Blocks.GLASS_PANE);
    }

    public static boolean summon(ServerLevel level, ServerPlayer p) {
        return summon(level, p, false);
    }

    public static boolean summon(ServerLevel level, ServerPlayer p, boolean sanctum) {
        if (level.dimension() != Level.OVERWORLD && level.dimension() != Level.NETHER) return false;          // his reach: the Overworld and the Nether, no further
        List<EntityType<?>> types = new ArrayList<>();
        for (String s : CineConfig.ENVOY_BODIES.get()) {
            ResourceLocation k = new ResourceLocation(s);
            if (ForgeRegistries.ENTITY_TYPES.containsKey(k)) types.add(ForgeRegistries.ENTITY_TYPES.getValue(k));
        }
        if (types.isEmpty()) return false;
        for (int tries = 0; tries < 30; tries++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = 8 + level.random.nextDouble() * 4;
            BlockPos col = BlockPos.containing(p.getX() + Math.cos(a) * r, p.getY() + 3, p.getZ() + Math.sin(a) * r);
            BlockPos ground = null;
            for (int dy = 0; dy < 10 && ground == null; dy++) {
                BlockPos b = col.below(dy);
                if (!level.getBlockState(b).getCollisionShape(level, b).isEmpty() && level.getBlockState(b.above()).getCollisionShape(level, b.above()).isEmpty()
                        && level.getBlockState(b.above(2)).getCollisionShape(level, b.above(2)).isEmpty()) ground = b;
            }
            if (ground == null || !wild(level, p, ground.above(), sanctum)) continue;
            if (!(types.get(level.random.nextInt(types.size())).create(level) instanceof Mob m)) return false;
            double top = ground.getY() + 1;
            m.moveTo(ground.getX() + 0.5, top - m.getBbHeight() - 0.4, ground.getZ() + 0.5, (float) (Math.toDegrees(Math.atan2(p.getZ() - ground.getZ(), p.getX() - ground.getX())) - 90), 0);
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(ground), MobSpawnType.EVENT, null, null);
            m.getPersistentData().putBoolean(TAG, true);
            m.getPersistentData().putString(Elite.QUARRY, p.getStringUUID());
            m.setPersistenceRequired();
            Bearers.raise(m, 1);                           // his banner, his armour where it fits: he sent it
            m.setCustomName(net.minecraft.network.chat.Component.literal("Envoy of Helvar").withStyle(ChatFormatting.AQUA));
            level.addFreshEntity(m);
            rise(level, m, top, p.getUUID(), true, 1F);
            last = m;
            HelvarVoice.speak(level, ground, p, HelvarVoice.Kind.RISE);
            com.groid.cinematics.wisp.Wisps.warn(p, com.groid.cinematics.wisp.Wisps.Kind.ENVOY);
            return true;
        }
        return false;
    }

    /**
     * Raises {@code m} out of the ground at {@code (its x, top, its z)} the way his envoys come: the seal burns into the earth (drawn {@code scale}
     * times larger for something big) and the ground quakes, then it climbs out in a pillar of soul-fire and roars. Still and untouchable until it
     * stands; then it hunts {@code target}. {@code envoy}: it is named and outlined only now (a rider is not).
     */
    public static void rise(ServerLevel level, Mob m, double top, UUID target, boolean envoy, float scale) {
        m.setNoAi(true);
        m.setInvulnerable(true);
        m.setPos(m.getX(), top - m.getBbHeight() - 0.4, m.getZ());
        RISING.add(new Rise(m, top, target, envoy));
        for (ServerPlayer o : level.players())
            if (o.distanceToSqr(m.getX(), top, m.getZ()) < 140 * 140) com.groid.cinematics.core.net.CineNetwork.send(o, new com.groid.cinematics.core.net.CineNetwork.RogueRise(m.getX(), top, m.getZ(), scale));
        level.playSound(null, m.blockPosition(), SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.4F, 0.6F);
    }

    /**
     * The rising, in beats: the seal burns and the ground quakes (the client draws that), the earth cracks, then it comes up out of the stone in
     * a pillar of soul-fire, and when it stands the ground bursts outward and it roars.
     */
    private static void rise() {
        for (var it = RISING.iterator(); it.hasNext(); ) {
            Rise r = it.next();
            Mob m = r.mob;
            if (m.isRemoved() || !(m.level() instanceof ServerLevel level)) { it.remove(); continue; }
            r.t++;
            double from = r.ground - m.getBbHeight() - 0.4, k = Math.min(1.0, Math.max(0.0, (r.t - EMERGE_FROM) / (double) (EMERGE_TO - EMERGE_FROM)));
            double y = from + (r.ground - from) * (k * k * (3 - 2 * k));
            m.setPos(m.getX(), y, m.getZ());
            m.setDeltaMovement(0, 0, 0);
            m.fallDistance = 0;
            double x = m.getX(), z = m.getZ();
            BlockState below = level.getBlockState(BlockPos.containing(x, r.ground - 0.5, z));
            var crack = new BlockParticleOption(ParticleTypes.BLOCK, below);
            if (r.t % 12 == 1 && r.t < EMERGE_TO) level.playSound(null, m.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.5F + r.t / 80F, 0.6F);
            if (r.t < EMERGE_FROM) {
                // the quake: the stone lifts and falls
                if (r.t % 3 == 0) {
                    double a = level.random.nextDouble() * Math.PI * 2, d = 0.6 + r.t * 0.07;
                    level.sendParticles(crack, x + Math.cos(a) * d, r.ground + 0.1, z + Math.sin(a) * d, 5, 0.25, 0.05, 0.25, 0.12);
                }
                if (r.t % 9 == 0) level.playSound(null, m.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.5F + r.t / 90F, 0.35F);
            }
            if (r.t == EMERGE_FROM) {
                level.sendParticles(crack, x, r.ground + 0.2, z, 90, 1.4, 0.2, 1.4, 0.35);
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, r.ground + 0.2, z, 60, 0.8, 0.2, 0.8, 0.25);
                level.playSound(null, m.blockPosition(), SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 3F, 0.55F);
                level.playSound(null, m.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2F, 0.4F);
            }
            if (r.t > EMERGE_FROM && r.t < EMERGE_TO) {
                // coming up: earth falling off it, soul-fire spiralling up its body
                double ang = r.t * 0.55;
                for (int i = 0; i < 3; i++) {
                    double aa = ang + i * Math.PI * 2 / 3, hh = (r.t - EMERGE_FROM) * 0.03 + i * 0.4;
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x + Math.cos(aa) * 0.9, r.ground + (hh % (m.getBbHeight() + 1)), z + Math.sin(aa) * 0.9, 1, 0, 0.03, 0, 0.01);
                }
                if (r.t % 2 == 0) level.sendParticles(crack, x, r.ground + 0.1, z, 6, 0.7, 0.1, 0.7, 0.2);
                if (r.t % 25 == 0) level.playSound(null, m.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.5F, 0.4F + (float) k * 0.4F);
            }
            if (r.t >= RISE_TICKS) {
                m.setNoAi(false);
                m.setInvulnerable(false);
                // only now is it outlined and named: until it stands, it is the ground's
                if (r.envoy) {
                    m.addEffect(new MobEffectInstance(MobEffects.GLOWING, MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
                    m.setCustomNameVisible(true);
                }
                m.setPos(x, r.ground, z);
                Player p = level.getPlayerByUUID(r.target);
                if (p != null && p.isAlive()) m.setTarget(p);
                // it stands: the ground bursts outward and it roars
                level.sendParticles(ParticleTypes.SONIC_BOOM, x, r.ground + 1, z, 1, 0, 0, 0, 0);
                level.sendParticles(ParticleTypes.SOUL, x, r.ground + 1, z, 60, 0.7, 1.0, 0.7, 0.14);
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, r.ground + 0.2, z, 70, 2.2, 0.1, 2.2, 0.35);
                level.sendParticles(crack, x, r.ground + 0.2, z, 80, 2.4, 0.1, 2.4, 0.5);
                level.playSound(null, m.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.4F, 1.5F);
                level.playSound(null, m.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.5F, 0.45F);
                level.playSound(null, m.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 2F, 0.5F);
                // shoved back: nothing near it stands in its way
                for (Player near : level.getEntitiesOfClass(Player.class, m.getBoundingBox().inflate(6, 2, 6))) {
                    var away = near.position().subtract(m.position()).multiply(1, 0, 1).normalize().scale(0.9);
                    near.push(away.x, 0.35, away.z);
                    near.hurtMarked = true;
                }
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (e.getEntity().getPersistentData().getBoolean(TAG) && e.getEntity().level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SOUL, e.getEntity().getX(), e.getEntity().getY() + 1, e.getEntity().getZ(), 40, 0.4, 0.8, 0.4, 0.1);
            level.playSound(null, e.getEntity().blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.4F, 0.6F);
            Bearers.ledger(level, e.getEntity(), com.groid.cinematics.core.net.CineNetwork.LedgerWrite.ROGUE);
        }
    }

    /** Only a player's kill pays. */
    @SubscribeEvent
    public static void loot(LivingDropsEvent e) {
        var m = e.getEntity();
        if (!m.getPersistentData().getBoolean(TAG) || !(m.level() instanceof ServerLevel level) || !(e.getSource().getEntity() instanceof ServerPlayer)) return;
        List<ItemStack> rewards = bounty(level.random, 2, 3, 0.6F);
        for (ItemStack s : rewards) e.getDrops().add(new ItemEntity(level, m.getX(), m.getY() + 0.5, m.getZ(), s));
    }

    /** Summoner Scrolls' own prizes: {@code scrolls} random miniboss scrolls, {@code focuses} different focuses, and maybe an enhancement scroll. */
    public static List<ItemStack> bounty(net.minecraft.util.RandomSource r, int scrolls, int focuses, float enhancement) {
        List<ItemStack> out = new ArrayList<>();
        List<String> allowed = new ArrayList<>();
        for (String sc : MINIBOSS_SCROLLS) if (!com.groid.cinematics.CineConfig.SCROLL_BLACKLIST.get().contains(sc)) allowed.add(sc);
        for (int i = 0; i < scrolls && !allowed.isEmpty(); i++) add(out, allowed.get(r.nextInt(allowed.size())) + "_summoner_scroll");
        List<String> pool = new ArrayList<>(List.of(FOCUSES));
        for (int i = 0; i < focuses && !pool.isEmpty(); i++) add(out, pool.remove(r.nextInt(pool.size())) + "_focus");
        if (r.nextFloat() < enhancement) add(out, "enhancement_scroll");
        return out;
    }

    private static void add(List<ItemStack> out, String path) {
        Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation("summonerscrolls", path));
        if (it != null && it != net.minecraft.world.item.Items.AIR) out.add(new ItemStack(it));
    }
}
