/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$BooleanValue
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$DoubleValue
 *  net.minecraftforge.common.ForgeConfigSpec$IntValue
 */
package com.groid.cinematics.added.exomech;

import net.minecraftforge.common.ForgeConfigSpec;

public final class MechClientConfig {
    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec.BooleanValue HUD_ENABLED;
    public static final ForgeConfigSpec.DoubleValue HUD_X;
    public static final ForgeConfigSpec.DoubleValue HUD_Y;
    public static final ForgeConfigSpec.DoubleValue HUD_SCALE;
    public static final ForgeConfigSpec.IntValue HUD_OFFSET_X;
    public static final ForgeConfigSpec.IntValue HUD_OFFSET_Y;
    public static final ForgeConfigSpec.IntValue HUD_GAP;
    public static final ForgeConfigSpec.BooleanValue AVOID_EFFECTS;
    public static final ForgeConfigSpec.BooleanValue STORM_ENABLED;
    public static final ForgeConfigSpec.BooleanValue STORM_FLASH;
    public static final ForgeConfigSpec.BooleanValue STORM_SOUND;
    public static final ForgeConfigSpec.DoubleValue STORM_STRENGTH;
    public static final ForgeConfigSpec.BooleanValue LOGIN_CREDITS_ENABLED;
    public static final ForgeConfigSpec SPEC;

    private MechClientConfig() {
    }

    static {
        B.comment("\u8fdb\u5165\u4e16\u754c\u65f6\u7684\u672c\u5730\u81f4\u8c22\u63d0\u793a\uff0c\u4ec5\u5f71\u54cd\u5f53\u524d\u5ba2\u6237\u7aef\u3002").translation("config.starmech.login_credits").push("login_credits");
        LOGIN_CREDITS_ENABLED = B.comment("\u662f\u5426\u663e\u793a\u6a21\u578b\u63d0\u4f9b\u8005\u4e0e\u6a21\u7ec4\u4f5c\u8005\u7684\u4e24\u884c\u81f4\u8c22\u53ca\u5173\u6ce8\u94fe\u63a5\u3002\u9ed8\u8ba4\u5f00\u542f\uff0c\u6bcf\u6b21\u8fdb\u5165\u4e16\u754c\u663e\u793a\u4e00\u6b21\uff1b\u5173\u95ed\u540e\u4e24\u884c\u5747\u4e0d\u663e\u793a\u3002\u5efa\u8bae\u9000\u51fa\u6e38\u620f\u540e\u4fee\u6539\uff0c\u4e0b\u6b21\u8fdb\u5165\u4e16\u754c\u751f\u6548\u3002").translation("config.starmech.login_credits.enabled").define("enabled", true);
        B.pop();
        B.comment("\u661f\u6d41\u5de8\u68b0\u72ec\u7acb\u8840\u6761\uff1b\u5750\u6807\u5355\u4f4d\u4e3aGUI\u50cf\u7d20\uff0c\u4e0d\u5f71\u54cd\u670d\u52a1\u5668\u548c\u5176\u4ed6\u73a9\u5bb6\u3002\u4fee\u6539\u540e\u91cd\u542f\u5ba2\u6237\u7aef\u4fdd\u8bc1\u751f\u6548\u3002").push("boss_hud");
        HUD_ENABLED = B.comment("\u663e\u793a\u81ea\u5b9a\u4e49\u8840\u6761\u3002").define("enabled", true);
        HUD_X = B.comment("\u6c34\u5e73\u951a\u70b9\uff1a0\u9760\u5de6\uff0c0.5\u5c45\u4e2d\uff0c1\u9760\u53f3\u3002").defineInRange("anchor_x", 1.0, 0.0, 1.0);
        HUD_Y = B.comment("\u5782\u76f4\u951a\u70b9\uff1a0\u9876\u90e8\uff0c0.5\u5c45\u4e2d\uff0c1\u5e95\u90e8\u3002").defineInRange("anchor_y", 0.0, 0.0, 1.0);
        HUD_OFFSET_X = B.comment("\u5728\u951a\u70b9\u57fa\u7840\u4e0a\u6c34\u5e73\u504f\u79fb\uff1b\u6b63\u6570\u5411\u53f3\uff0c\u8d1f\u6570\u5411\u5de6\u3002").defineInRange("offset_x", -8, -4096, 4096);
        HUD_OFFSET_Y = B.comment("\u5728\u951a\u70b9\u57fa\u7840\u4e0a\u5782\u76f4\u504f\u79fb\uff1b\u6b63\u6570\u5411\u4e0b\uff0c\u8d1f\u6570\u5411\u4e0a\u3002").defineInRange("offset_y", 10, -4096, 4096);
        HUD_SCALE = B.comment("\u8840\u6761\u6574\u4f53\u7f29\u653e\uff1b\u7a97\u53e3\u592a\u5c0f\u65f6\u81ea\u52a8\u7f29\u5c0f\u4ee5\u5b8c\u6574\u663e\u793a\u5168\u90e8\u673a\u4f53\u3002").defineInRange("scale", 0.72, 0.25, 2.0);
        HUD_GAP = B.comment("\u591a\u673a\u8840\u6761\u95f4\u9694\uff0c\u968f\u6574\u4f53\u7f29\u653e\u3002").defineInRange("row_gap", 3, 0, 40);
        AVOID_EFFECTS = B.comment("\u53f3\u4e0a\u89d2\u5e03\u5c40\u65f6\u81ea\u52a8\u907f\u8ba9\u836f\u6c34\u56fe\u6807\uff1b\u5b8c\u5168\u624b\u52a8\u5b9a\u4f4d\u65f6\u53ef\u5173\u95ed\u3002").define("avoid_effect_icons", true);
        B.pop();
        B.comment("Boss\u5468\u56f4\u7684\u672c\u5730\u96f7\u66b4\u6f14\u51fa\uff0c\u4e0d\u4fee\u6539\u4e16\u754c\u5929\u6c14\u5b58\u6863\uff0c\u4e0d\u751f\u6210\u4f1a\u4f24\u4eba\u6216\u70b9\u706b\u7684\u95ea\u7535\u3002").push("boss_atmosphere");
        STORM_ENABLED = B.comment("\u542f\u7528\u53d8\u8272\u5929\u7a7a\u3001\u96e8\u5e55\u4e0e\u5206\u53c9\u95ea\u7535\u3002").define("enabled", true);
        STORM_STRENGTH = B.comment("\u5929\u7a7a\u67d3\u8272\u4e0e\u96e8\u5e55\u5f3a\u5ea6\uff0c0\u5173\u95ed\u3002").defineInRange("strength", 0.85, 0.0, 1.0);
        STORM_FLASH = B.comment("\u5141\u8bb8\u4f4e\u4eae\u5ea6\u5929\u7a7a\u95ea\u5149\uff1b\u5149\u654f\u73a9\u5bb6\u53ef\u5173\u95ed\uff0c\u4ecd\u4fdd\u7559\u5206\u53c9\u8f6e\u5ed3\u3002").define("sky_flash", true);
        STORM_SOUND = B.comment("\u64ad\u653e\u8fdc\u96f7\u4e0e\u96e8\u58f0\uff0c\u53d7\u5929\u6c14\u97f3\u91cf\u63a7\u5236\u3002").define("weather_sound", true);
        B.pop();
        SPEC = B.build();
    }
}

