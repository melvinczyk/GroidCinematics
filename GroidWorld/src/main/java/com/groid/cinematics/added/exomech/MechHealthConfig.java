/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$IntValue
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.BossHealthRules;
import net.minecraftforge.common.ForgeConfigSpec;

public final class MechHealthConfig {
    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec.IntValue ARES = MechHealthConfig.health("ares", "\u963f\u745e\u65af", 0);
    public static final ForgeConfigSpec.IntValue ARTEMIS = MechHealthConfig.health("artemis", "\u963f\u5c14\u5fd2\u5f25\u65af", 1);
    public static final ForgeConfigSpec.IntValue APOLLO = MechHealthConfig.health("apollo", "\u963f\u6ce2\u7f57", 3);
    public static final ForgeConfigSpec.IntValue THANATOS = MechHealthConfig.health("thanatos", "\u5854\u7eb3\u6258\u65af", 2);
    public static final ForgeConfigSpec SPEC = B.build();

    private MechHealthConfig() {
    }

    private static ForgeConfigSpec.IntValue health(String key, String label, int variant) {
        B.comment(new String[]{label + "\uff1a\u5168\u5c40\u6700\u5927\u751f\u547d\uff0c\u540c\u4e00\u6e38\u620f/\u670d\u52a1\u7aef\u76ee\u5f55\u7684\u6240\u6709\u5b58\u6863\u5171\u7528\u3002", "\u57fa\u7840\u751f\u547d\u503c\uff0c2\u70b9=1\u9897\u5fc3\uff1b\u4e0d\u518d\u53e0\u52a0\u53c2\u6218\u4eba\u6570\u500d\u7387\u6216\u53cc\u5b50\u51cf\u534a\u3002", "\u8303\u56f4 1\uff5e100000000\uff1b\u5c5e\u6027\u6548\u679c\u4ecd\u751f\u6548\uff0c\u4f46\u6700\u7ec8\u6700\u5927\u751f\u547d\u4e0d\u8d85\u8fc7100000000\u3002", "\u7531\u670d\u52a1\u7aef\u51b3\u5b9a\uff1b\u91cd\u8f7d\u914d\u7f6e\u6216\u91cd\u542f\u540e\uff0c\u5df2\u6709\u673a\u4f53\u4fdd\u7559\u5269\u4f59\u751f\u547d\u6bd4\u4f8b\uff0c\u5df2\u51fb\u7834\u673a\u4f53\u4e0d\u590d\u6d3b\u3002"}).push(key);
        ForgeConfigSpec.IntValue value = B.defineInRange("max_health", BossHealthRules.defaultHealth(variant), 1, 100000000);
        B.pop();
        return value;
    }

    public static int maximum(int variant) {
        return (Integer)(variant == 0 ? ARES : (variant == 1 ? ARTEMIS : (variant == 3 ? APOLLO : THANATOS))).get();
    }
}

