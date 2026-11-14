package com.groid.cinematics.openhand;

import com.groid.cinematics.helvar.army.HostEntities;
import com.groid.cinematics.openhand.mob.BellRinger;
import com.groid.cinematics.openhand.mob.Believer;
import com.groid.cinematics.openhand.mob.CalledThing;
import com.groid.cinematics.openhand.mob.GildedOccultore;
import com.groid.cinematics.openhand.mob.LordOfGehinnom;
import com.groid.cinematics.openhand.mob.Occultore;
import com.groid.cinematics.openhand.mob.OccultMob;
import com.groid.cinematics.openhand.mob.Seeping;
import com.groid.cinematics.openhand.mob.Weaver;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * The Open Hand's own bodies (GeckoLib; only registered with GeckoLib installed): the Occultore, the Seeping and the Weaver, ported from the MIT-licensed mod
 * "Occult", the Gilded Occultore (the Occultore in gold), the Believer and the Bell-Ringer, the Cult of Azazel's own Believer and Bellemoth (MIT; NOTICE-occult.txt), and
 * the altar's ladder: the Called Thing and the Lord of Gehinnom (tools/gen_ladder_bodies.py). Models, textures and animations are under assets/groidcinematics/{geo,textures,animations}/entity/hand/&lt;name&gt;.
 */
public final class HandMobs {
    public record Kind(String name, RegistryObject<? extends EntityType<? extends Monster>> type, Supplier<AttributeSupplier.Builder> attrs, float scale, float shadow) {}

    public static final List<Kind> KINDS = new ArrayList<>();
    public static RegistryObject<EntityType<Occultore>> OCCULTORE;
    public static RegistryObject<EntityType<Seeping>> SEEPING;
    public static RegistryObject<EntityType<Weaver>> WEAVER;
    public static RegistryObject<EntityType<GildedOccultore>> GILDED;
    public static RegistryObject<EntityType<Believer>> BELIEVER;
    public static RegistryObject<EntityType<BellRinger>> BELL_RINGER;
    public static RegistryObject<EntityType<CalledThing>> CALLED_THING;
    public static RegistryObject<EntityType<LordOfGehinnom>> LORD;
    /** The altar's statues of Azazel (scenery; calling/AltarStatue). */
    public static RegistryObject<EntityType<com.groid.cinematics.openhand.calling.AltarStatue>> STATUE;
    /** The caravan's cart (caravan/CaravanChariot). */
    public static RegistryObject<EntityType<com.groid.cinematics.openhand.caravan.CaravanChariot>> CHARIOT;

    private HandMobs() {}

    private static <T extends Monster> RegistryObject<EntityType<T>> reg(String name, EntityType.EntityFactory<T> f, float w, float h,
                                                                        Supplier<AttributeSupplier.Builder> attrs, float scale, float shadow) {
        RegistryObject<EntityType<T>> ro = HostEntities.ENTITIES.register(name, () -> EntityType.Builder.of(f, MobCategory.MONSTER)
                .sized(w, h).fireImmune().clientTrackingRange(10).build("groidcinematics:" + name));
        KINDS.add(new Kind(name, ro, attrs, scale, shadow));
        return ro;
    }

    public static void init(IEventBus modBus) {
        STATUE = HostEntities.ENTITIES.register("altar_statue", () -> EntityType.Builder.<com.groid.cinematics.openhand.calling.AltarStatue>of(
                com.groid.cinematics.openhand.calling.AltarStatue::new, MobCategory.MISC).sized(1.2F, 3.2F).fireImmune().clientTrackingRange(10).build("groidcinematics:altar_statue"));
        CHARIOT = HostEntities.ENTITIES.register("caravan_chariot", () -> EntityType.Builder.<com.groid.cinematics.openhand.caravan.CaravanChariot>of(
                com.groid.cinematics.openhand.caravan.CaravanChariot::new, MobCategory.MISC).sized(3.0F, 3.4F).fireImmune().clientTrackingRange(12).updateInterval(2)
                .build("groidcinematics:caravan_chariot"));
        OCCULTORE = reg("occultore", Occultore::new, 1.0F, 3.0F, Occultore::attributes, 1.15F, 0.8F);
        SEEPING = reg("seeping", Seeping::new, 1.1F, 3.5F, Seeping::attributes, 1.1F, 0.9F);
        WEAVER = reg("weaver", Weaver::new, 2.6F, 3.7F, Weaver::attributes, 1.1F, 1.5F);
        GILDED = reg("gilded_occultore", GildedOccultore::new, 1.2F, 3.6F, GildedOccultore::attributes, 1.4F, 1.0F);
        BELIEVER = reg("believer", Believer::new, 0.6F, 1.9F, Believer::attributes, 1.0F, 0.5F);
        BELL_RINGER = reg("bell_ringer", BellRinger::new, 2.2F, 4.4F, BellRinger::attributes, 0.85F, 1.6F);
        CALLED_THING = reg("called_thing", CalledThing::new, 1.4F, 4.0F, CalledThing::attributes, 1.3F, 1.3F);
        LORD = reg("lord_of_gehinnom", LordOfGehinnom::new, 2.0F, 4.9F, LordOfGehinnom::attributes, 1.5F, 1.8F);
        com.groid.cinematics.openhand.paimon.wop.WopBoot.init(modBus);              // Paimon (ported, openhand/paimon/wop; docs/bosses/PAIMON.md)
        com.groid.cinematics.added.abyssal.AbyssalBoot.init(modBus);                // the Abyssal Corrupter (ported, added/abyssal; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.devourer.DevourerBoot.init(modBus);              // the Devourer of Gods (ported, added/devourer; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.infinitygolem.InfinityGolemBoot.init(modBus);    // the Infinity Golem (ported, added/infinitygolem; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.soulslike.SoulsLikeBoot.init(modBus);            // the Nightlord and Melkor (ported, added/soulslike; docs/notices/NOTICE-soulslike.txt)
        com.groid.cinematics.added.slopstrocity.SlopstrocityBoot.init(modBus);      // the Slopstrocity (ported from NeoForge 1.21.1, added/slopstrocity; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.saintsdragons.SaintsDragonsBoot.init(modBus);    // the null mobs: Latcher, Winged, Whettled (ported, added/saintsdragons; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.mechmonstrosity.MechMonstrosityBoot.init(modBus); // the Mech Monstrosity (ported from 1.19.2, added/mechmonstrosity; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.antarchy.AntarchyBoot.init(modBus);              // the Antarchy Beasts (ported, added/antarchy; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.archaion.ArchaionBoot.init(modBus);               // the Last of Deepslate, his Archaics and the Ancient Keep (ported from NeoForge 1.21.1, added/archaion; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.asterion.AsterionBoot.init(modBus);               // the Minotaur and its arena (ported from Forge 1.20.1, added/asterion; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.monsterexpansion.MonsterExpansionBoot.init(modBus); // Skrythe, Rhyza, Rakoth, Leivekilth (ported mobs only, added/monsterexpansion; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.kotm.KotmBoot.init(modBus);                       // the KOTM mobs: gem-fed beast picks (ported, added/kotm; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.m3h.M3hBoot.init(modBus);                         // the M3H monsters, 1:1 (added/m3h; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.unnamed.UmBoot.init(modBus);                      // the Unnamed Monster Beasts, 1:1 (added/unnamed; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.mhef.MhefBoot.init(modBus);                       // Anjanath, Rathalos (MHEF, CC0) and Torvosaurus (Dinosauria): gem-fed beasts (added/mhef; docs/MHEF_BEASTS.md)
        com.groid.cinematics.added.morebosses.MbBoot.init(modBus);                   // the Copper Monstrosity (Lu's More Bosses): a memory boss (added/morebosses; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.legend.LbBoot.init(modBus);                       // the six Legendary Bosses: memory bosses with their Monument (added/legend; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.ember.EiBoot.init(modBus);                        // the Ice Sentinel and Fire Gargoyle (Ember and Icicle): memory bosses (added/ember; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.cftd.CfBoot.init(modBus);                         // the Agony Soul, Marble Guardian and Deep Darkest Spawn (Call From The Depth): memory bosses (added/cftd; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.mebahel.MebahelBoot.init(modBus);                 // Mebahel's Dwarven Automatons and Draugr, Fabric -> Forge (added/mebahel; docs/delve/MEBAHEL.md)
        com.groid.cinematics.added.dodo.DodoBoot.init(modBus);                       // Dodo's Mobs' Dead Horn (added/dodo; docs/delve/MEBAHEL.md)
        com.groid.cinematics.added.mythology.MythologyBoot.init(modBus);             // Mobs of Mythology's Automaton (added/mythology; docs/delve/MEBAHEL.md)
        com.groid.cinematics.added.warden.WardenBoot.init(modBus);                   // the Abyssal Warden (Warden Reborn, MIT): a memory boss (added/warden; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.creaking.CkBoot.init(modBus);                     // the Cruncher (The Creaking Forest, GPLv3): a memory boss (added/creaking; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.exomech.ExoBoot.init(modBus);                    // the Exo Mechs (Exo Mech): a world memory (added/exomech; docs/THIRD_PARTY.md)
        com.groid.cinematics.added.bestiary.BsBoot.init(modBus);                    // Vaskar's Bestiary's lair bosses: memory bosses (added/bestiary; docs/THIRD_PARTY.md)
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            for (Kind k : KINDS) e.put(k.type().get(), k.attrs().get().build());
            e.put(CHARIOT.get(), com.groid.cinematics.openhand.caravan.CaravanChariot.attributes().build());
        });
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.openhand.client.HandRenderer.register(modBus));
    }

    /** A cult body by name, for the Calling; null if its mod's GeckoLib body is not registered. */
    public static EntityType<? extends OccultMob> byName(String name) {
        for (Kind k : KINDS) if (k.name().equals(name)) {
            @SuppressWarnings("unchecked")
            EntityType<? extends OccultMob> t = (EntityType<? extends OccultMob>) k.type().get();
            return t;
        }
        return null;
    }
}
