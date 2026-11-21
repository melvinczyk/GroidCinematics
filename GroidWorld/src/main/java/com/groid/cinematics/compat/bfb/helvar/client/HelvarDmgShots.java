package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.dev.AutoShot;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Dev test of Helvar's damage ({@code -Pautoshot=helvardmg}): the pack's attribute and level datapacks are put in the world before
 * {@link HelvarShots}' arena makes him, then each of his lives' moves is forced and he fights on his own a while; every blow that reaches
 * the player is logged before armor beside his attack damage. Read it with {@code grep helvardmg run/logs/latest.log}.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, value = Dist.CLIENT)
final class HelvarDmgShots {
    private static final boolean ON = "helvardmg".equals(AutoShot.mode());
    private static final ResourceKey<Level> NETHER = Level.OVERWORLD;      // HelvarShots places his arena in the overworld
    private static final String PACKS = System.getProperty("user.home") + "/Documents/curseforge/minecraft/Instances/Groid Pack OG/global_packs/required_data/";
    private static final String[][] LIVES = {
            {"start", "candlefall", "pillars", "fissure", "shockwave", "blades", "lance"},
            {"second", "shockwave", "blades", "phantom"},
            {"echo", "rings", "nova", "grasp", "blades", "lance"}};
    private static String move = "-";
    private static int life;
    private static UnderworldKnightEntity helvar;

    private HelvarDmgShots() {}

    private static void log(String s) {
        GroidCinematics.LOG.info("[helvardmg] {}", s);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHurt(LivingHurtEvent e) {
        if (!ON || helvar == null || !(e.getEntity() instanceof ServerPlayer p)) return;
        var src = e.getSource();
        if (src.getEntity() != helvar && src.getDirectEntity() != helvar && src.getEntity() != null) return;
        double atk = helvar.getAttributeValue(Attributes.ATTACK_DAMAGE);
        String type = src.typeHolder().unwrapKey().map(k -> k.location().toString()).orElse("?");
        String via = src.getDirectEntity() == null ? "-" : String.valueOf(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(src.getDirectEntity().getType()));
        log(String.format("life %d move %-10s %-36s via %-40s %8.2f  = %.3f x attack %.2f", life, move, type, via, e.getAmount(), e.getAmount() / atk, atk));
        p.setHealth(p.getMaxHealth());
    }

    /** The pack's attribute and level datapacks, loaded as required packs into the test world from the start (a /reload does not pick up new ones). */
    @Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    static final class Packs {
        @SubscribeEvent
        public static void onFinders(net.minecraftforge.event.AddPackFindersEvent event) {
            // also for the Chariot's attacks (azazelfx: AzazelShots), so their logged damage is the pack's
            if (!(ON || "azazelfx".equals(AutoShot.mode())) || event.getPackType() != net.minecraft.server.packs.PackType.SERVER_DATA) return;
            for (String z : new String[]{"Boss Base Armor.zip", "Nether Attributes.zip", "Auto Leveling.zip"}) {
                java.io.File file = new java.io.File(PACKS + z);
                var pack = net.minecraft.server.packs.repository.Pack.readMetaAndCreate("helvardmg/" + z, net.minecraft.network.chat.Component.literal(z), true,
                        s -> new net.minecraft.server.packs.FilePackResources(s, file, false), net.minecraft.server.packs.PackType.SERVER_DATA,
                        net.minecraft.server.packs.repository.Pack.Position.TOP, net.minecraft.server.packs.repository.PackSource.WORLD);
                if (pack != null) event.addRepositorySource(c -> c.accept(pack));
                else log("pack not readable: " + file);
            }
        }
    }

    /** Helvar found in his arena; the player beside him in survival; each life's moves forced, then he fights on his own. */
    static void fight() {
        // found on the server's own thread, where HelvarShots saw him
        AutoShot.step((mc, p) -> {
            if (HelvarShots.at == null) return true;
            ServerLevel nether = p.getServer().getLevel(NETHER);
            p.getServer().execute(() -> {
                for (UnderworldKnightEntity h : nether.getEntitiesOfClass(UnderworldKnightEntity.class, new AABB(HelvarShots.at, HelvarShots.at).inflate(64))) helvar = h;
            });
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            if (helvar == null) {
                log("no Helvar in the arena: stopping");
                mc.stop();
                return true;
            }
            int level = 0;
            try {
                level = (Integer) Class.forName("daripher.autoleveling.event.MobsLevelingEvents").getMethod("getLevel", net.minecraft.world.entity.LivingEntity.class).invoke(null, helvar);
            } catch (Throwable ignored) {
            }
            log(String.format("Helvar at %s, level %d, attack %.2f, health %.0f", helvar.blockPosition().toShortString(), level,
                    helvar.getAttributeValue(Attributes.ATTACK_DAMAGE), helvar.getMaxHealth()));
            AutoShot.cmd(p, "attribute @s minecraft:generic.max_health base set 1000000");
            AutoShot.cmd(p, "effect clear @s");
            AutoShot.cmd(p, "gamemode survival");
            near(p);
            return true;
        });
        AutoShot.wait(40);
        for (int l = 0; l < LIVES.length; l++) {
            final int lf = l;
            String[] moves = LIVES[l];
            for (int i = 0; i < moves.length; i++) {
                final String m = moves[i];
                AutoShot.step((mc, p) -> {
                    life = lf;
                    move = m;
                    p.setHealth(p.getMaxHealth());
                    near(p);
                    AutoShot.cmd(p, String.format("execute in minecraft:overworld positioned %.1f %.1f %.1f run groid helvar fight %s", helvar.getX(), helvar.getY(), helvar.getZ(), m));
                    return true;
                });
                AutoShot.wait(i == 0 ? 700 : 160);      // the first: his life's scene plays out first
            }
            AutoShot.step((mc, p) -> {
                move = "ai";
                near(p);
                return true;
            });
            AutoShot.wait(400);
        }
        AutoShot.step((mc, p) -> {
            log("done");
            helvar = null;
            mc.stop();
            return true;
        });
    }

    /** The player six blocks from him, if further. */
    private static void near(ServerPlayer p) {
        if (helvar == null || p.level() == helvar.level() && p.distanceTo(helvar) <= 10) return;
        AutoShot.cmd(p, String.format("execute in minecraft:overworld run tp @s %.1f %.1f %.1f", helvar.getX() + 6, helvar.getY(), helvar.getZ()));
    }
}
