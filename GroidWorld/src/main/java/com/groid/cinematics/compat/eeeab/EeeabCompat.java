package com.groid.cinematics.compat.eeeab;

import com.groid.cine.client.ClientScenes;
import com.groid.cine.client.CullingCompat;
import com.groid.cinematics.core.command.CineCommand;
import com.groid.cinematics.compat.eeeab.immortal.ImmortalBeats;
import com.groid.cinematics.compat.eeeab.immortal.ImmortalCommands;
import com.groid.cinematics.compat.eeeab.immortal.ImmortalDirector;
import com.groid.cinematics.compat.eeeab.immortal.client.ImmortalScript;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** EEEAB's Mobs (only loaded with it installed). So far: the Immortal, the Builders' Great Ward of the Overworld; the Realm Warden (its waking and its fight); the Nameless Guardian (its waking, madness, death and fight). */
public final class EeeabCompat {
    private EeeabCompat() {}

    public static void init(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.register(ImmortalDirector.class);
        // the Immortal's laser and shuriken are config numbers plus a share of the victim's health; its blows are its attack
        com.groid.cinematics.boss.BossScale.register("eeeabsmobs:immortal", 0F, (s, b, v, r) ->
                s.getDirectEntity() instanceof com.eeeab.eeeabsmobs.sever.entity.effect.EntityImmortalLaser
                        || s.getDirectEntity() instanceof com.eeeab.eeeabsmobs.sever.entity.effect.projectile.EntityImmortalShuriken
                        ? b instanceof com.eeeab.eeeabsmobs.sever.entity.mob.IMob m ? m.getDamageAmountByTargetHealthPct(v) : 0F : Float.NaN);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.eeeab.realm.RealmDirector.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.eeeab.realm.RealmFight.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.eeeab.nameless.NamelessDirector.class);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.eeeab.nameless.NamelessFight.class);
        com.groid.cinematics.gear.armor.power.Powers.register("nameless", new NamelessPower());
        com.groid.cinematics.gear.armor.power.Powers.register("realm", new RealmPower());
        CineCommand.branch(ImmortalCommands::register);
        CineCommand.branch(com.groid.cinematics.compat.eeeab.realm.RealmCommands::register);
        CineCommand.branch(com.groid.cinematics.compat.eeeab.nameless.NamelessCommands::register);
        overloadRed();
        com.groid.cinematics.core.command.BossReset.register("immortal", ImmortalDirector::resetAll, com.eeeab.eeeabsmobs.sever.entity.mob.immortal.EntityImmortalBoss.class, ImmortalDirector::reset);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> client(modBus));
    }

    /**
     * The Realm Warden's own second-phase colour (its swipes, trails, landing flashes, every effect of the mod's that asks its phase)
     * is cyan; ours is the overload's red. The mod keeps its two phase colours in one table: the second is turned red in place.
     */
    private static void overloadRed() {
        try {
            var f = com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden.class.getDeclaredField("COLORS");
            f.setAccessible(true);
            org.joml.Vector4f[] colors = (org.joml.Vector4f[]) f.get(null);
            if (colors.length > 1) colors[1].set(1F, 0.2F, 0.12F, 1F);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            com.groid.cinematics.GroidCinematics.LOG.warn("[realm] could not turn its second phase red: {}", ex.toString());
        }
    }

    private static void client(IEventBus modBus) {
        com.groid.cinematics.compat.eeeab.realm.client.RealmLook.install(modBus);
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            ClientScenes.register(ImmortalBeats.WAKE, () -> new ImmortalScript(ImmortalBeats.Kind.WAKE));
            ClientScenes.register(ImmortalBeats.STAGE, () -> new ImmortalScript(ImmortalBeats.Kind.STAGE));
            ClientScenes.register(ImmortalBeats.DEATH, () -> new ImmortalScript(ImmortalBeats.Kind.DEATH));
            CullingCompat.protect(new ResourceLocation("eeeabsmobs", "immortal"));
            ClientScenes.register(com.groid.cinematics.compat.eeeab.realm.RealmBeats.WAKE, com.groid.cinematics.compat.eeeab.realm.client.RealmScript::new);
            ClientScenes.register(com.groid.cinematics.compat.eeeab.realm.RealmBeats.OVERLOAD, com.groid.cinematics.compat.eeeab.realm.client.RealmOverloadScript::new);
            ClientScenes.register(com.groid.cinematics.compat.eeeab.realm.RealmBeats.DEATH, com.groid.cinematics.compat.eeeab.realm.client.RealmDeathScript::new);
            CullingCompat.protect(new ResourceLocation("eeeabsmobs", "realm_warden"));
            ClientScenes.register(com.groid.cinematics.compat.eeeab.nameless.NamelessBeats.WAKE, com.groid.cinematics.compat.eeeab.nameless.client.NamelessScript::new);
            ClientScenes.register(com.groid.cinematics.compat.eeeab.nameless.NamelessBeats.MADNESS, com.groid.cinematics.compat.eeeab.nameless.client.NamelessMadnessScript::new);
            ClientScenes.register(com.groid.cinematics.compat.eeeab.nameless.NamelessBeats.DEATH, com.groid.cinematics.compat.eeeab.nameless.client.NamelessDeathScript::new);
            CullingCompat.protect(new ResourceLocation("eeeabsmobs", "nameless_guardian"));
        }));
    }
}
