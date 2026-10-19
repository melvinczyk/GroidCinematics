package com.groid.cinematics.compat.titanmixin;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/** The titans' hooks reach into Alex's Caves (Tremorzilla) and Ben's Titans (Dagonzilla): each applied only with its mod there. */
public final class TitanMixinPlugin implements IMixinConfigPlugin {
    private boolean alexscaves, benstitans;

    @Override
    public void onLoad(String mixinPackage) {
        LoadingModList mods = LoadingModList.get();
        alexscaves = mods != null && mods.getModFileById("alexscaves") != null;
        benstitans = mods != null && mods.getModFileById("benstitans") != null;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return mixinClassName.contains("Tremorzilla") ? alexscaves : mixinClassName.contains("Dagonzilla") ? benstitans : false;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
