package com.groid.cinematics.memory;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * The Labyrinth's borrowed horrors, all optional: sounds and bodies from Cave Dweller (MIT), Befall and Goofy Horror Mod, looked up by registry name at run time. Nothing of theirs is
 * copied into this mod; with a mod missing, its sounds are skipped and its bodies are never spawned (the Shy Guy carries the maze alone).
 */
public final class Dread {
    private static final String[] BOTS = {"goofy_horror_mod:face_1", "goofy_horror_mod:face_2", "goofy_horror_mod:face_3", "goofy_horror_mod:face_4", "goofy_horror_mod:face_5",
            "goofy_horror_mod:face_6", "goofy_horror_mod:face_7", "goofy_horror_mod:face_8", "goofy_horror_mod:face_9", "goofy_horror_mod:face_10", "goofy_horror_mod:godly_face",
            "cave_dweller:cave_dweller", "befalltwo:preacher", "befalltwo:skavenzoexy", "befalltwo:be_happy"};
    public static final String[] STEP = {"cave_dweller:chase_step_1", "cave_dweller:chase_step_2", "cave_dweller:chase_step_3", "cave_dweller:chase_step_4"},
            SPOTTED = {"cave_dweller:spotted"}, CHASE = {"cave_dweller:chase_1", "cave_dweller:chase_2", "cave_dweller:chase_3", "cave_dweller:chase_4"},
            AMBIENT = {"cave_dweller:cavenoise_1", "cave_dweller:cavenoise_2", "cave_dweller:cavenoise_3", "cave_dweller:cavenoise_4"},
            GLITCH = {"befalltwo:glitch", "befalltwo:dontworry"}, BONES = {"goofy_horror_mod:bone_crack_1", "goofy_horror_mod:bone_crack_2", "goofy_horror_mod:bone_crack_3", "goofy_horror_mod:bone_crack_4",
            "befalltwo:bonesnap5", "befalltwo:bonesnap55"}, STING = {"goofy_horror_mod:new1", "goofy_horror_mod:new2", "goofy_horror_mod:new3", "goofy_horror_mod:new4", "goofy_horror_mod:new5"};

    private Dread() {
    }

    /** The bodies that are installed, as a nextbot would wear them. */
    public static List<EntityType<?>> bots() {
        List<EntityType<?>> out = new ArrayList<>();
        for (String id : BOTS) {
            ResourceLocation rl = new ResourceLocation(id);
            if (ForgeRegistries.ENTITY_TYPES.containsKey(rl)) out.add(ForgeRegistries.ENTITY_TYPES.getValue(rl));
        }
        return out;
    }

    /** One of {@code ids} that is installed, or null. */
    public static SoundEvent pick(RandomSource rnd, String... ids) {
        List<SoundEvent> have = new ArrayList<>();
        for (String id : ids) {
            SoundEvent e = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(id));
            if (e != null) have.add(e);
        }
        return have.isEmpty() ? null : have.get(rnd.nextInt(have.size()));
    }

    /** Plays one of {@code ids} at {@code at} (nothing if none is installed). */
    public static void play(ServerLevel level, RandomSource rnd, BlockPos at, float volume, float pitch, String... ids) {
        SoundEvent e = pick(rnd, ids);
        if (e != null) level.playSound(null, at, e, SoundSource.HOSTILE, volume, pitch);
    }
}
