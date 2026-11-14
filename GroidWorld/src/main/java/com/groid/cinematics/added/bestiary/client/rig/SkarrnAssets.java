/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.mojang.logging.LogUtils
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.packs.resources.Resource
 *  net.minecraft.server.packs.resources.ResourceManager
 *  net.minecraft.server.packs.resources.SimplePreparableReloadListener
 *  net.minecraft.util.profiling.ProfilerFiller
 *  org.slf4j.Logger
 */
package com.groid.cinematics.added.bestiary.client.rig;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.groid.cinematics.added.bestiary.client.rig.AnimSet;
import com.groid.cinematics.added.bestiary.client.rig.RigDef;
import java.io.BufferedReader;
import java.io.Reader;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

public final class SkarrnAssets
extends SimplePreparableReloadListener<SkarrnAssets.Loaded> {
    private static final Logger LOG = LogUtils.getLogger();
    public static final ResourceLocation RIG = new ResourceLocation("bestiary", "rigs/skarrn.json");
    public static final ResourceLocation ANIM = new ResourceLocation("bestiary", "anims/skarrn.json");
    private static volatile RigDef rig;
    private static volatile AnimSet anim;
    private static volatile int generation;

    public static RigDef rig() {
        return rig;
    }

    public static AnimSet anim() {
        return anim;
    }

    public static int generation() {
        return generation;
    }

    protected Loaded prepare(ResourceManager manager, ProfilerFiller profiler) {
        JsonObject j;
        RigDef r = null;
        AnimSet a = null;
        try {
            j = SkarrnAssets.read(manager, RIG);
            if (j != null) {
                r = RigDef.parse(j);
            }
        }
        catch (Exception e) {
            LOG.error("[skarrn] could not load {}, keeping the previous rig", RIG, e);
        }
        try {
            j = SkarrnAssets.read(manager, ANIM);
            if (j != null) {
                a = AnimSet.parse(j, ANIM.toString());
            }
        }
        catch (Exception e) {
            LOG.error("[skarrn] could not load {}, keeping the previous animation", ANIM, e);
        }
        return new Loaded(r, a);
    }

    protected void apply(Loaded loaded, ResourceManager manager, ProfilerFiller profiler) {
        if (loaded.rig != null) {
            rig = loaded.rig;
        }
        if (loaded.anim != null) {
            anim = loaded.anim;
        }
        ++generation;
        LOG.info("[skarrn] rig: {} bones, animation drives {} bones", (rig == null ? 0 : SkarrnAssets.rig.bones.size()), (anim == null ? 0 : SkarrnAssets.anim.boneNames.size()));
    }

    private static JsonObject read(ResourceManager manager, ResourceLocation loc) throws Exception {
        Optional res = manager.getResource(loc);
        if (res.isEmpty()) {
            LOG.error("[skarrn] missing {}", loc);
            return null;
        }
        try (BufferedReader reader = ((Resource)res.get()).openAsReader();){
            JsonObject jsonObject = JsonParser.parseReader((Reader)reader).getAsJsonObject();
            return jsonObject;
        }
    }

    public record Loaded(RigDef rig, AnimSet anim) {
    }
}

