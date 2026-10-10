package com.groid.cinematics.lore.helvar;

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
    public static final String TAG = "GroidRogue";
    private static final UUID HEALTH = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1103");
    private static final int RISE_TICKS = 135, EMERGE_FROM = 42, EMERGE_TO = 118;

    private static final String[] KEPT = {"cataclysm:aptrgangr", "majruszsdifficulty:cerberus", "groidcinematics:charred_knight",
            "groidcinematics:charred_revenant", "groidcinematics:mutant_soul_knight", "mutantmonsters:mutant_skeleton"};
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
        int t;

        Rise(Mob mob, double ground, UUID target) {
            this.mob = mob;
            this.ground = ground;
            this.target = target;
        }
    }

    private static final List<Rise> RISING = new ArrayList<>();
    /** The last one raised (for the test command to look at). */
    public static Mob last;

    private RogueSummon() {}

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (!RISING.isEmpty()) rise();
        if (e.getServer().getTickCount() % 20 != 0 || !CineConfig.ENABLED.get() || !CineConfig.HELVAR_WATCH.get()) return;
        double chance = CineConfig.ROGUE_CHANCE.get();
        if (chance <= 0) return;
        for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) {
            if (!(p.level() instanceof ServerLevel level) || p.isSpectator() || p.gameMode.getGameModeForPlayer() == GameType.CREATIVE) continue;
            if (level.getDifficulty() == Difficulty.PEACEFUL) continue;
            boolean nether = level.dimension() == Level.NETHER;
            if (!nether && (level.dimension() != Level.OVERWORLD || level.isDay())) continue;
            if (level.getGameTime() < p.getPersistentData().getLong("GroidRogueNext") || level.random.nextDouble() >= chance || !carriesScrolls(p)) continue;
            if (summon(level, p)) p.getPersistentData().putLong("GroidRogueNext", level.getGameTime() + 20 * 60 * 25);
        }
    }

    private static boolean carriesScrolls(Player p) {
        for (ItemStack s : p.getInventory().items) {
            ResourceLocation k = s.isEmpty() ? null : ForgeRegistries.ITEMS.getKey(s.getItem());
            if (k != null && k.getNamespace().equals("summonerscrolls") && k.getPath().endsWith("_summoner_scroll")) return true;
        }
        return false;
    }

    public static boolean summon(ServerLevel level, ServerPlayer p) {
        List<EntityType<?>> types = new ArrayList<>();
        for (String s : KEPT) {
            ResourceLocation k = new ResourceLocation(s);
            if (ForgeRegistries.ENTITY_TYPES.containsKey(k)) types.add(ForgeRegistries.ENTITY_TYPES.getValue(k));
        }
        if (types.isEmpty()) return false;
        for (int tries = 0; tries < 12; tries++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = 8 + level.random.nextDouble() * 4;
            BlockPos col = BlockPos.containing(p.getX() + Math.cos(a) * r, p.getY() + 3, p.getZ() + Math.sin(a) * r);
            BlockPos ground = null;
            for (int dy = 0; dy < 10 && ground == null; dy++) {
                BlockPos b = col.below(dy);
                if (!level.getBlockState(b).getCollisionShape(level, b).isEmpty() && level.getBlockState(b.above()).getCollisionShape(level, b.above()).isEmpty()
                        && level.getBlockState(b.above(2)).getCollisionShape(level, b.above(2)).isEmpty()) ground = b;
            }
            if (ground == null) continue;
            if (!(types.get(level.random.nextInt(types.size())).create(level) instanceof Mob m)) return false;
            double top = ground.getY() + 1;
            m.moveTo(ground.getX() + 0.5, top - m.getBbHeight() - 0.4, ground.getZ() + 0.5, (float) (Math.toDegrees(Math.atan2(p.getZ() - ground.getZ(), p.getX() - ground.getX())) - 90), 0);
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(ground), MobSpawnType.EVENT, null, null);
            m.getPersistentData().putBoolean(TAG, true);
            m.setNoAi(true);
            m.setInvulnerable(true);
            m.setPersistenceRequired();
            Bearers.raise(m, 1);                           // his banner, his armour where it fits: he sent it
            m.setCustomName(net.minecraft.network.chat.Component.literal("Envoy of Helvar").withStyle(ChatFormatting.AQUA));
            level.addFreshEntity(m);
            RISING.add(new Rise(m, top, p.getUUID()));
            last = m;
            HelvarVoice.speak(level, ground, p, HelvarVoice.Kind.RISE);
            for (ServerPlayer o : level.players())
                if (o.distanceToSqr(ground.getX(), ground.getY(), ground.getZ()) < 96 * 96) com.groid.cinematics.net.CineNetwork.send(o, new com.groid.cinematics.net.CineNetwork.RogueRise(ground.getX() + 0.5, top, ground.getZ() + 0.5));
            level.playSound(null, ground, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.4F, 0.6F);
            return true;
        }
        return false;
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
                m.addEffect(new MobEffectInstance(MobEffects.GLOWING, MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
                m.setCustomNameVisible(true);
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
            Bearers.ledger(level, e.getEntity(), com.groid.cinematics.net.CineNetwork.LedgerWrite.ROGUE);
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
        for (int i = 0; i < scrolls; i++) add(out, MINIBOSS_SCROLLS[r.nextInt(MINIBOSS_SCROLLS.length)] + "_summoner_scroll");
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
