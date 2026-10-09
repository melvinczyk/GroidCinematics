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
 * the kept rises, outlined in soul-blue, to take them. It is a real fight, and it pays in scrolls: a miniboss scroll, two focuses, and
 * sometimes an enhancement scroll.
 */
public final class RogueSummon {
    public static final String TAG = "GroidRogue";
    private static final UUID HEALTH = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1103");
    private static final int RISE_TICKS = 70;

    private static final String[] KEPT = {"cataclysm:aptrgangr", "majruszsdifficulty:cerberus", "legendary_monsters:beheaded_knight",
            "legendary_monsters:resurrected_knight", "mutantmore:mutant_wither_skeleton", "mutantmonsters:mutant_skeleton"};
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
            var hp = m.getAttribute(Attributes.MAX_HEALTH);
            if (hp != null) { hp.addPermanentModifier(new AttributeModifier(HEALTH, "helvar_rogue", 0.5, AttributeModifier.Operation.MULTIPLY_BASE)); m.setHealth(m.getMaxHealth()); }
            m.addEffect(new MobEffectInstance(MobEffects.GLOWING, MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
            spectral(level, m);
            level.addFreshEntity(m);
            RISING.add(new Rise(m, top, p.getUUID()));
            HelvarVoice.speak(level, ground, p, HelvarVoice.Kind.RISE);
            level.playSound(null, ground, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.4F, 0.6F);
            return true;
        }
        return false;
    }

    /** Outlined in soul-blue for everyone (a scoreboard team's colour is the glow's colour). */
    private static void spectral(ServerLevel level, Mob m) {
        var sb = level.getScoreboard();
        PlayerTeam team = sb.getPlayerTeam("groid_kept");
        if (team == null) {
            team = sb.addPlayerTeam("groid_kept");
            team.setColor(ChatFormatting.AQUA);
        }
        sb.addPlayerToTeam(m.getStringUUID(), team);
    }

    private static void rise() {
        for (var it = RISING.iterator(); it.hasNext(); ) {
            Rise r = it.next();
            Mob m = r.mob;
            if (m.isRemoved() || !(m.level() instanceof ServerLevel level)) { it.remove(); continue; }
            r.t++;
            double from = r.ground - m.getBbHeight() - 0.4, y = from + (r.ground - from) * Math.min(1.0, r.t / (double) RISE_TICKS);
            m.setPos(m.getX(), y, m.getZ());
            m.setDeltaMovement(0, 0, 0);
            m.fallDistance = 0;
            double ang = r.t * 0.5;
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX() + Math.cos(ang) * 0.8, r.ground + 0.05 + r.t * 0.012, m.getZ() + Math.sin(ang) * 0.8, 1, 0, 0.02, 0, 0.01);
            if (r.t % 4 == 0) {
                BlockState below = level.getBlockState(BlockPos.containing(m.getX(), r.ground - 0.5, m.getZ()));
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, below), m.getX(), r.ground + 0.1, m.getZ(), 6, 0.5, 0.05, 0.5, 0.15);
            }
            if (r.t % 20 == 1) level.playSound(null, m.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.0F, 0.5F + r.t / 140F);
            if (r.t >= RISE_TICKS) {
                m.setNoAi(false);
                m.setInvulnerable(false);
                m.setPos(m.getX(), r.ground, m.getZ());
                Player p = level.getPlayerByUUID(r.target);
                if (p != null && p.isAlive()) m.setTarget(p);
                level.sendParticles(ParticleTypes.SOUL, m.getX(), r.ground + 1, m.getZ(), 30, 0.5, 0.8, 0.5, 0.1);
                level.playSound(null, m.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.6F, 1.6F);
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (e.getEntity().getPersistentData().getBoolean(TAG) && e.getEntity().level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SOUL, e.getEntity().getX(), e.getEntity().getY() + 1, e.getEntity().getZ(), 40, 0.4, 0.8, 0.4, 0.1);
            level.playSound(null, e.getEntity().blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.4F, 0.6F);
            Bearers.ledger(level, e.getEntity(), true);
        }
    }

    /** Only a player's kill pays. */
    @SubscribeEvent
    public static void loot(LivingDropsEvent e) {
        var m = e.getEntity();
        if (!m.getPersistentData().getBoolean(TAG) || !(m.level() instanceof ServerLevel level) || !(e.getSource().getEntity() instanceof ServerPlayer)) return;
        List<ItemStack> rewards = new ArrayList<>();
        add(rewards, MINIBOSS_SCROLLS[level.random.nextInt(MINIBOSS_SCROLLS.length)] + "_summoner_scroll");
        int a = level.random.nextInt(FOCUSES.length), b;
        do b = level.random.nextInt(FOCUSES.length); while (b == a);
        add(rewards, FOCUSES[a] + "_focus");
        add(rewards, FOCUSES[b] + "_focus");
        if (level.random.nextFloat() < 0.35F) add(rewards, "enhancement_scroll");
        for (ItemStack s : rewards) e.getDrops().add(new ItemEntity(level, m.getX(), m.getY() + 0.5, m.getZ(), s));
    }

    private static void add(List<ItemStack> out, String path) {
        Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation("summonerscrolls", path));
        if (it != null && it != net.minecraft.world.item.Items.AIR) out.add(new ItemStack(it));
    }
}
