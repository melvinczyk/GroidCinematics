package com.groid.cinematics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.AnnotationHelper;
import java.io.Reader;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * The ported Special Mobs (added/specialmobs, docs/delve/SPECIAL_MOBS.md): every species the Delve may spawn by id is listed, registers as
 * groidcinematics:sm_&lt;species&gt;, has its attribute supplier, factory and config, and its name and textures.
 * Runs the real species classes on a bootstrapped vanilla registry: what their registration does at mod construction, without a game.
 */
class SpecialMobsTest {
    /** The ids the Delve may name (docs/delve/SPECIAL_MOBS.md): the picks, and what they spawn. */
    static final String[] IDS = {
        "madscientistzombie", "plaguezombie", "hungryzombie", "frozenzombie", "firezombie", "brutezombie",
        "splittingcreeper", "minicreeper", "lightningcreeper", "implodingcreeper", "snowcreeper", "sandcreeper", "gravelcreeper", "darkcreeper",
        "ninjaskeleton", "gatlingskeleton", "sniperskeleton", "knightskeleton", "spitfireskeleton", "fireskeleton", "weatheredskeleton", "strayskeleton",
        "knightwitherskeleton", "gatlingwitherskeleton", "ninjawitherskeleton", "spitfirewitherskeleton",
        "motherspider", "webspider", "flyingspider", "desertspider", "palespider", "poisonspider", "babyspider",
        "mothercavespider", "webcavespider", "desertcavespider", "babycavespider",
        "desiccatedsilverfish", "toughsilverfish", "blindingsilverfish", "firesilverfish",
        "lightningenderman", "icyenderman", "runicenderman", "blindingenderman", "mirageenderman",
        "joltblaze", "infernoblaze", "armoredblaze", "hellfireblaze", "wildfireblaze", "conflagrationblaze", "cinderblaze",
        "stickymagmacube", "volatilemagmacube", "hardenedmagmacube",
        "potionslime", "frozenslime",
        "icewitch", "undeadwitch", "shadowswitch",
        "babyghast",
    };

    static final Path RES = Path.of("src/main/resources/assets");

    @BeforeAll
    static void boot() {
        SharedConstants.tryDetectVersion();
        try {
            Bootstrap.bootStrap();
        } catch (ExceptionInInitializerError e) {
            // Forge's network hooks need the mod launcher's event transformer, which a unit test does not have; the vanilla registries are up by then
        }
        MobFamily.initBestiary();
    }

    private static List<MobFamily.Species<?>> registered() {
        List<MobFamily.Species<?>> out = new ArrayList<>();
        for (MobFamily.Species<?> s : MobFamily.getAllSpecies()) {
            if (s.entityType != null) out.add(s);
        }
        return out;
    }

    @Test
    void everyPickIsRegisteredAndNothingElse() {
        TreeSet<String> got = new TreeSet<>();
        for (MobFamily.Species<?> s : registered()) {
            assertEquals(ResourceLocation.fromNamespaceAndPath("groidcinematics", "sm_" + s.name.toLowerCase(Locale.ROOT)), s.entityType.getId());
            got.add(s.name.toLowerCase(Locale.ROOT));
        }
        assertEquals(new TreeSet<>(List.of(IDS)), got);
        // the families' vanilla replacements are species (their bestiary info is the variants' base) but have no entity type
        for (MobFamily<?, ?> f : MobFamily.getAll()) {
            assertTrue(f.vanillaReplacement.entityType == null, f.name + "'s vanilla replacement is registered");
        }
    }

    /** The species' static @SpecialMob.AttributeSupplier, its own or a parent's (what AnnotationHelper.createAttributes calls in the game). */
    private static Method attributeSupplier(Class<?> type) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers()) && m.isAnnotationPresent(SpecialMob.AttributeSupplier.class)) return m;
            }
        }
        return null;
    }

    /**
     * Every species has an attribute supplier, a factory and a config, and its changes (add or multiply) apply to its family's map. The vanilla maps
     * themselves need Forge's attributes (swim speed, ...), which are registered only in the game: here a stand-in map takes the changes.
     */
    @Test
    void everySpeciesHasAttributes() {
        for (MobFamily.Species<?> s : registered()) {
            Method m = attributeSupplier(s.entityClass);
            assertNotNull(m, s.name + " has no attribute supplier");
            assertEquals(AttributeSupplier.Builder.class, m.getReturnType(), s.name + "'s attribute supplier");
            assertNotNull(s.config, s.name + " has no config");
            assertNotNull(AnnotationHelper.getEntityFactory(s), s.name + " has no factory");
        }
        // the mother spider: +16 health over the spider's 16, +3 attack over its 2 (armor, not in this map, is skipped)
        MobFamily.Species<?> mother = registered().stream().filter(s -> s.name.equals("MotherSpider")).findFirst().orElseThrow();
        AttributeSupplier m = mother.config.GENERAL.attributeChanges.build(
                AttributeSupplier.builder().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.ATTACK_DAMAGE, 2.0),
                AttributeSupplier.builder().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.ATTACK_DAMAGE, 2.0));
        assertEquals(32.0, m.getBaseValue(Attributes.MAX_HEALTH), 1e-6);
        assertEquals(5.0, m.getBaseValue(Attributes.ATTACK_DAMAGE), 1e-6);
    }

    @Test
    void everySpeciesHasItsNameAndTextures() throws Exception {
        JsonObject lang;
        try (Reader r = Files.newBufferedReader(RES.resolve("groidcinematics/lang/en_us.json"))) {
            lang = JsonParser.parseReader(r).getAsJsonObject();
        }
        for (MobFamily.Species<?> s : registered()) {
            String key = "entity.groidcinematics.sm_" + s.name.toLowerCase(Locale.ROOT);
            assertTrue(lang.has(key), "no English name: " + key);
            BestiaryInfo info = s.bestiaryInfo;
            for (ResourceLocation tex : new ResourceLocation[] {info.texture, info.eyesTexture, info.overlayTexture, info.animationTexture}) {
                if (tex == null) continue;
                Path file = RES.resolve(tex.getNamespace()).resolve(tex.getPath());
                assertTrue(tex.getNamespace().equals("minecraft") || Files.exists(file), s.name + ": missing texture " + tex);
            }
        }
    }
}
