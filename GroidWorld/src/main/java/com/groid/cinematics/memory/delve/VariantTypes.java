package com.groid.cinematics.memory.delve;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Boss variants as entities of their own (docs/delve/ENCOUNTERS.md, "Adding a variant"): a Frost Sentinel is the Dune Sentinel's own class and model under
 * its own id, {@code groidcinematics:frost_sentinel}, with its own texture. Being its own type, it is its own boss everywhere a boss is known by its id: the
 * Groid Tags tiers, the fight tracker and the ledger count it apart from the Dune Sentinel, and the base mob's own scenes and compat never fire for it.
 *
 * <p>Adding one is a line in the base mod's {@code compat/<mod>/DelveVariants} ({@link #add}: the id, the base id, the base's constructor and attribute
 * builder), a renderer line in its {@code DelveVariantsClient} (the base renderer drawing {@link #skin}), a texture at
 * {@code textures/entity/delve/<id>.png} on the base's UV layout ({@code tools/make_delve_skins.py}), and its kit in encounters.json. The hitbox is the base's,
 * copied at setup, so nothing about its size is written twice.
 */
public final class VariantTypes {
    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GroidCinematics.MOD_ID);

    private record Def(RegistryObject<? extends EntityType<? extends Mob>> type, ResourceLocation base, Supplier<AttributeSupplier.Builder> attributes) {}

    private static final List<Def> DEFS = new ArrayList<>();

    private VariantTypes() {}

    public static void init(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(VariantTypes::attributes);
        modBus.addListener(VariantTypes::setup);
    }

    /** A variant of {@code base} (a {@code modid:name} entity id), made by the base's own constructor, with the base's attributes. */
    public static <T extends Mob> RegistryObject<EntityType<T>> add(String id, String base, EntityType.EntityFactory<T> make, Supplier<AttributeSupplier.Builder> attributes) {
        RegistryObject<EntityType<T>> type = TYPES.register(id, () -> EntityType.Builder.of(make, MobCategory.MONSTER).sized(1f, 2f).clientTrackingRange(10)
                .fireImmune().build(GroidCinematics.MOD_ID + ":" + id));
        DEFS.add(new Def(type, new ResourceLocation(base), attributes));
        return type;
    }

    /** A variant's texture: {@code groidcinematics:textures/entity/delve/<id>.png}. */
    public static ResourceLocation skin(String id) {
        return GroidCinematics.id("textures/entity/delve/" + id + ".png");
    }

    /** The base a variant type of ours is built on, or null when {@code id} is not one. */
    @javax.annotation.Nullable
    public static ResourceLocation base(ResourceLocation id) {
        for (Def d : DEFS) if (d.type().getId().equals(id)) return d.base();
        return null;
    }

    /** Every variant type registered, by id: for tests and the dev command. */
    public static List<ResourceLocation> ids() {
        List<ResourceLocation> out = new ArrayList<>();
        for (Def d : DEFS) out.add(d.type().getId());
        return out;
    }

    private static void attributes(EntityAttributeCreationEvent e) {
        for (Def d : DEFS) e.put(d.type().get(), d.attributes().get().build());
    }

    /** The base's hitbox onto the variant: {@code EntityType} keeps it in its one {@link EntityDimensions} field. */
    private static void setup(FMLCommonSetupEvent e) {
        e.enqueueWork(() -> {
            Field dims = null;
            for (Field f : EntityType.class.getDeclaredFields()) if (f.getType() == EntityDimensions.class) dims = f;
            if (dims == null) {
                GroidCinematics.LOG.warn("[delve] no hitbox field on EntityType; variants keep 1x2");
                return;
            }
            dims.setAccessible(true);
            for (Def d : DEFS) {
                EntityType<?> base = ForgeRegistries.ENTITY_TYPES.getValue(d.base());
                if (base == null || base == EntityType.PIG && !d.base().getPath().equals("pig")) continue;
                try {
                    dims.set(d.type().get(), base.getDimensions());
                } catch (ReflectiveOperationException ex) {
                    GroidCinematics.LOG.warn("[delve] {} keeps 1x2: {}", d.type().getId(), ex.toString());
                }
            }
        });
    }
}
