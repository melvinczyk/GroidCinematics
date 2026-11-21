package com.groid.cinematics.memory.client;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A delve's air, client side: each room set plays the ambience of the pack mod whose place it resembles (Alex's Caves for the toxic and magnetic caves, Aquamirae's
 * blizzard for the frozen prison, Nether Expansion's vents for copper, and so on): a loop that eases in under the whole run, a mood sound now and then from somewhere
 * near, and a sparse extra. Their sound events are read from the other mods at run time, nothing is copied; one that is not installed is left out.
 * Minecraft's own music is already silenced in the memory dimension ({@link DreadMusic}).
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class DelveAmbience {
    /** A set's air: loops (event, volume), then one-shot moods and additions. */
    private record Air(List<Loop> loops, List<String> moods, List<String> extras) {}

    private record Loop(String event, float vol) {}

    private static Loop l(String e, float v) {
        return new Loop(e, v);
    }

    private static final String AC = "alexscaves:", AQ = "aquamirae:", NX = "netherexp:", MC = "minecraft:";
    private static final Map<String, Air> AIR = Map.ofEntries(
            Map.entry("toxic", new Air(List.of(l(AC + "toxic_caves_ambience", 0.9F)), List.of(AC + "toxic_caves_ambience_mood"), List.of(AC + "toxic_caves_ambience_additions"))),
            Map.entry("magnetic", new Air(List.of(l(AC + "magnetic_caves_ambience", 0.9F)), List.of(AC + "magnetic_caves_ambience_mood"), List.of(AC + "magnetic_caves_ambience_additions"))),
            Map.entry("tomb", new Air(List.of(l(AC + "forlorn_hollows_ambience", 0.85F)), List.of(AC + "forlorn_hollows_ambience_mood"), List.of(AC + "forlorn_hollows_ambience_additions"))),
            Map.entry("frozen", new Air(List.of(l(AQ + "ambient.blizzard", 0.55F), l(AQ + "ambient.ice_maze.loop", 0.6F)), List.of(NX + "block.thin_black_ice.cracking", AQ + "ambient.ship_horn"), List.of())),
            Map.entry("copper", new Air(List.of(l(NX + "ambient.vent_mire.loop", 0.9F)), List.of(NX + "ambient.vent_mire.mood"), List.of())),
            Map.entry("dwemer", new Air(List.of(l(NX + "ambient.vent_mire.loop", 0.6F), l(MC + "ambient.basalt_deltas.loop", 0.4F)), List.of(NX + "ambient.vent_mire.mood"), List.of())),
            Map.entry("sanctum", new Air(List.of(l(MC + "ambient.soul_sand_valley.loop", 0.8F)), List.of(MC + "ambient.soul_sand_valley.mood"), List.of(MC + "ambient.soul_sand_valley.additions"))),
            Map.entry("draugr", new Air(List.of(l(NX + "ambient.soul_sand_valley.black_ice_glaciers.loop", 0.8F)), List.of(MC + "ambient.soul_sand_valley.mood"), List.of(MC + "ambient.soul_sand_valley.additions"))),
            Map.entry("archaion", new Air(List.of(l(MC + "ambient.basalt_deltas.loop", 0.7F)), List.of(MC + "ambient.basalt_deltas.mood"), List.of(MC + "ambient.basalt_deltas.additions"))),
            Map.entry("asterion", new Air(List.of(l(MC + "ambient.nether_wastes.loop", 0.7F)), List.of(MC + "ambient.nether_wastes.mood"), List.of(MC + "ambient.nether_wastes.additions"))),
            Map.entry("stone_labyrinth", new Air(List.of(l(MC + "ambient.warped_forest.loop", 0.7F)), List.of(MC + "ambient.warped_forest.mood"), List.of(MC + "ambient.warped_forest.additions"))));
    private static final Air DEFAULT = new Air(List.of(l(MC + "ambient.basalt_deltas.loop", 0.6F)), List.of(MC + "ambient.basalt_deltas.mood"), List.of());

    /**
     * Each set's music (2026-11-14, the owner: "you only play cave sounds, not actual music"): the pieces of the mod whose place the set resembles, Alex's Caves'
     * biome music for its caves, Aquamirae's ice maze, Nether Expansion's and the Nether's own for the rest. One track now and then, eased in and left to end:
     * never a loop. An event of a mod that is not installed is skipped.
     */
    private static final String BP = "biomesoplenty:", GS = "galosphere:", DN = "dungeonnowloading:";
    private static final Map<String, List<String>> MUSIC = Map.ofEntries(
            Map.entry("toxic", List.of(AC + "toxic_caves_music", BP + "music.nether.undergrowth", AC + "abyssal_chasm_music")),
            Map.entry("magnetic", List.of(AC + "magnetic_caves_music", GS + "music.biome.crystal_canyons", BP + "music.nether.crystalline_chasm")),
            Map.entry("tomb", List.of(AC + "forlorn_hollows_music", BP + "music.nether.withered_abyss", DN + "music_temple_of_duality")),
            Map.entry("frozen", List.of(AQ + "music.ice_maze_theme", AQ + "music.blizzard_theme", NX + "music.nether.soul_sand_valley.black_ice_glaciers", BP + "music.nether.crystalline_chasm")),
            Map.entry("copper", List.of(NX + "music.nether.vent_mire", BP + "music.nether.erupting_inferno", MC + "music.nether.basalt_deltas")),
            Map.entry("dwemer", List.of(AC + "abyssal_chasm_music", MC + "music.nether.basalt_deltas", GS + "music.biome.lichen_caves", NX + "music.nether.vent_mire")),
            Map.entry("sanctum", List.of(MC + "music.nether.soul_sand_valley", BP + "music.nether.withered_abyss", DN + "music_temple_of_duality")),
            Map.entry("draugr", List.of(NX + "music.nether.soul_sand_valley.black_ice_glaciers", BP + "music.nether.withered_abyss", MC + "music.nether.soul_sand_valley")),
            Map.entry("archaion", List.of(MC + "music.nether.basalt_deltas", AC + "primordial_caves_music", DN + "music_temple_of_duality", MC + "music.nether.crimson_forest")),
            Map.entry("asterion", List.of(MC + "music.nether.nether_wastes", MC + "music.nether.crimson_forest", BP + "music.nether.visceral_heap")),
            Map.entry("stone_labyrinth", List.of(NX + "music.nether.warped_forest", MC + "music.nether.warped_forest", BP + "music.nether.undergrowth", GS + "music.biome.lichen_caves")));
    private static final List<String> MUSIC_DEFAULT = List.of(MC + "music.nether.basalt_deltas", MC + "music.nether.soul_sand_valley", AC + "abyssal_chasm_music");
    private static final float MUSIC_VOLUME = 0.8F;

    /** One piece of music: played once, eased in over ~10 s, quieter while a fight is on. */
    static final class Track extends AbstractTickableSoundInstance {
        Track(SoundEvent ev) {
            super(ev, SoundSource.MUSIC, RandomSource.create());
            looping = false;
            delay = 0;
            volume = 0.001F;
            relative = true;
            attenuation = SoundInstance.Attenuation.NONE;
        }

        @Override
        public void tick() {
            float goal = fighting ? MUSIC_VOLUME * 0.7F : MUSIC_VOLUME;
            volume = Mth.clamp(goal > volume ? Math.min(goal, volume + 0.0015F) : Math.max(goal, volume - 0.006F), 0.001F, 1F);
            if (!on) stop();
        }

        void end() {
            stop();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }
    }

    private static Track track;
    private static int musicIn = 900;

    private static String set = "";
    private static boolean on, fighting;
    private static final List<Layer> LAYERS = new ArrayList<>();
    private static String playing = "";
    private static int moodIn = 200, extraIn = 120;

    private DelveAmbience() {}

    /** From the delve's HUD packet: whether a run is on, its room set, and whether a fight is. */
    public static void update(boolean active, String setId, boolean inFight) {
        on = active;
        set = setId == null ? "" : setId;
        fighting = inFight;
    }

    private static SoundEvent event(String id) {
        ResourceLocation rl = new ResourceLocation(id);
        return ForgeRegistries.SOUND_EVENTS.containsKey(rl) ? ForgeRegistries.SOUND_EVENTS.getValue(rl) : null;
    }

    /** One loop: eased toward {@code goal}, stopped when it has faded out and is over. */
    private static final class Layer extends AbstractTickableSoundInstance {
        final float full;
        boolean over;

        Layer(SoundEvent ev, float full) {
            super(ev, SoundSource.AMBIENT, RandomSource.create());
            this.full = full;
            looping = true;
            delay = 0;
            volume = 0.001F;
            relative = true;
            attenuation = SoundInstance.Attenuation.NONE;
        }

        @Override
        public void tick() {
            float goal = over ? 0F : (fighting ? full * 0.55F : full) * (track != null ? 0.5F : 1F);
            volume = Mth.clamp(goal > volume ? Math.min(goal, volume + 0.004F) : Math.max(goal, volume - 0.01F), 0F, 1F);
            if (over && volume <= 0.002F) stop();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }
    }

    private static void oneShot(Minecraft mc, List<String> ids, float vol) {
        if (ids.isEmpty() || mc.player == null) return;
        SoundEvent ev = event(ids.get(mc.player.getRandom().nextInt(ids.size())));
        if (ev == null) return;
        RandomSource r = mc.player.getRandom();
        double a = r.nextDouble() * Math.PI * 2, d = 6 + r.nextDouble() * 10;
        mc.getSoundManager().play(new SimpleSoundInstance(ev, SoundSource.AMBIENT, vol, 0.9F + r.nextFloat() * 0.2F, RandomSource.create(),
                mc.player.getX() + Math.cos(a) * d, mc.player.getY() + r.nextDouble() * 3 - 1, mc.player.getZ() + Math.sin(a) * d));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        var mc = Minecraft.getInstance();
        boolean live = on && mc.level != null && mc.player != null && !mc.isPaused();
        if (!live) {
            if (track != null && !on) track.end();
            for (Layer l : LAYERS) l.over = true;
            if (!on || mc.level == null) {
                LAYERS.clear();
                playing = "";
            }
            return;
        }
        Air air = AIR.getOrDefault(set, DEFAULT);
        if (!playing.equals(set)) {                                                            // a new run, or a new set: the old air fades, the new one comes in
            for (Layer l : LAYERS) l.over = true;
            LAYERS.clear();
            for (Loop lp : air.loops()) {
                SoundEvent ev = event(lp.event());
                if (ev == null) continue;
                Layer layer = new Layer(ev, lp.vol());
                LAYERS.add(layer);
                mc.getSoundManager().play(layer);
            }
            playing = set;
            musicIn = 20 * (4 + mc.player.getRandom().nextInt(8));                            // the first piece within seconds
            moodIn = 100 + mc.player.getRandom().nextInt(200);
            extraIn = 60 + mc.player.getRandom().nextInt(200);
        } else {
            for (int i = 0; i < LAYERS.size(); i++) if (LAYERS.get(i).isStopped() && !LAYERS.get(i).over) {                 // a loop the sound engine dropped (a world change): bring it back
                Loop lp = air.loops().stream().filter(x -> event(x.event()) != null).skip(i).findFirst().orElse(null);
                if (lp == null) continue;
                Layer layer = new Layer(event(lp.event()), lp.vol());
                LAYERS.set(i, layer);
                mc.getSoundManager().play(layer);
            }
        }
        if (track != null && track.isStopped()) {
            track = null;
            musicIn = 20 * (15 + mc.player.getRandom().nextInt(40));                          // then a short breath of ambience, and the next piece
        }
        if (track == null && --musicIn <= 0) {
            List<SoundEvent> have = new ArrayList<>();
            for (String id : MUSIC.getOrDefault(set, MUSIC_DEFAULT)) {
                SoundEvent ev = event(id);
                if (ev != null) have.add(ev);
            }
            if (have.isEmpty()) musicIn = 20 * 60;
            else {
                track = new Track(have.get(mc.player.getRandom().nextInt(have.size())));
                mc.getSoundManager().play(track);
            }
        }
        if (--moodIn <= 0) {
            oneShot(mc, air.moods(), 0.9F);
            moodIn = (fighting ? 500 : 240) + mc.player.getRandom().nextInt(fighting ? 600 : 360);
        }
        if (--extraIn <= 0) {
            oneShot(mc, air.extras(), 0.8F);
            extraIn = 140 + mc.player.getRandom().nextInt(260);
        }
    }

    /** No name over any mob in a delve (owner 2026-11-13: "annoying and unnecessary"): elites, knacks and variants are read by their look, glow and bar.
     *  Our own mobs never carry one anywhere (owner 2026-11-13: "every single custom mob"), save a Soul Clone (its name is whose soul it is) and the
     *  dev lineup's labels (still, AI off, name shown on purpose). */
    @SubscribeEvent
    public static void nameTag(net.minecraftforge.client.event.RenderNameTagEvent e) {
        net.minecraft.world.entity.Entity m = e.getEntity();
        if (m instanceof net.minecraft.world.entity.player.Player) return;
        if (on || ours(m)) e.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
    }

    private static boolean ours(net.minecraft.world.entity.Entity m) {
        if (!(m instanceof net.minecraft.world.entity.Mob) || m instanceof com.groid.cinematics.helvar.clone.SoulClone
                || ((net.minecraft.world.entity.Mob) m).isNoAi() && m.isCustomNameVisible()) return false;
        var key = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(m.getType());
        return key != null && com.groid.cinematics.GroidCinematics.MOD_ID.equals(key.getNamespace());
    }
}
