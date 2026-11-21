package com.groid.cinematics.compat.simplyswords;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.dev.AutoShot;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Dev test for the Simply Swords bridge ({@code -Pautoshot=ssgear}): a boss weapon takes awakening, a gem goes into its socket, and the power
 * the socket holds lands on a blow. Read the PASS/FAIL lines with {@code python tools/agent.py log} (or {@code grep ssgear run/logs/latest.log}).
 */
public final class SimplySwordsShots {
    private static final String WEAPON = "legendary_monsters:soul_great_sword";
    /** A gem power that always does something on a blow (freeze: slowness, then its frost at a chance). */
    private static final String POWER = "freeze";

    private SimplySwordsShots() {}

    private static void log(String s) {
        GroidCinematics.LOG.info("[ssgear-test] {}", s);
    }

    public static void plan() {
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "time set noon");
            AutoShot.cmd(p, "clear @s");
            AutoShot.cmd(p, "item replace entity @s hotbar.0 with " + WEAPON);
            AutoShot.cmd(p, "item replace entity @s hotbar.1 with simplyswords:runefused_gem");
            AutoShot.cmd(p, "summon minecraft:zombie ~ ~ ~3 {NoAI:1b,Tags:[\"ssdummy\"],PersistenceRequired:1b}");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step(SimplySwordsShots::check);
        AutoShot.wait(5);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[tag=ssdummy]");
            log("done");
            mc.stop();
            return true;
        });
    }

    private static boolean check(net.minecraft.client.Minecraft mc, net.minecraft.server.level.ServerPlayer p) {
        ItemStack weapon = p.getInventory().getItem(0);
        ItemStack gem = p.getInventory().getItem(1);
        Item soul = ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(WEAPON));
        log((soul != null && weapon.is(soul) ? "PASS" : "FAIL") + " the boss weapon is in hand: " + weapon.getItem());
        log((SimplySwordsCompat.awakenable(weapon) ? "PASS" : "FAIL") + " the weapon takes awakening (its profile is registered)");

        LivingEntity dummy = null;
        for (LivingEntity e : p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(12),
                e -> e.getTags().contains("ssdummy"))) dummy = e;
        if (dummy == null) {
            log("FAIL no dummy to strike");
            return true;
        }

        // an old stack keeps what it had: the pre-1.70 tag is carried into the component, never dropped, and the rest of the stack is untouchable
        weapon.setHoverName(net.minecraft.network.chat.Component.literal("Kept"));
        weapon.enchant(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, 5);
        weapon.getOrCreateTag().putString("runic_power", POWER);
        SimplySwordsCompat.struck(p, weapon, dummy);
        boolean slowed = dummy.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
        boolean carried = !weapon.getOrCreateTag().contains("runic_power");
        int sharpness = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(
                net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, weapon);
        log((slowed && carried ? "PASS" : "FAIL") + " the old " + POWER + " tag was carried over (slow " + (slowed ? "on" : "off")
                + ", tag " + (carried ? "gone" : "still there") + ")");
        boolean kept = "Kept".equals(weapon.getHoverName().getString()) && sharpness == 5;
        log((kept ? "PASS" : "FAIL") + " the stack kept its own data (name \"" + weapon.getHoverName().getString()
                + "\", sharpness " + sharpness + ")");

        // a fresh weapon (the one above has its runic socket taken now)
        ItemStack fresh = new ItemStack(soul);
        boolean socketed = SimplySwordsCompat.socket(p, fresh, gem);
        log((socketed && gem.isEmpty() ? "PASS" : "FAIL") + " a runefused gem went into its socket (gem left: " + gem.getCount() + ")");

        setLevel(fresh, 8);
        log((SimplySwordsCompat.level(fresh) == 8 ? "PASS" : "FAIL") + " awakening at 8: " + SimplySwordsCompat.level(fresh) + "/8");
        return true;
    }

    private static void setLevel(ItemStack weapon, int n) {
        try {
            Class<?> api = Class.forName("net.sweenus.simplyswords.api.AwakeningApi");
            api.getMethod("setLevel", ItemStack.class, int.class).invoke(null, weapon, n);
        } catch (ReflectiveOperationException | RuntimeException e) {
            log("FAIL could not set the awakening level: " + e);
        }
    }
}
