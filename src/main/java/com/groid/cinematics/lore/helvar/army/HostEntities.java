package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Helvar's own bodies. Registered here: the Soul Zombie (the game's zombie in his colours; always). Elsewhere, each with the mod it needs:
 * his castle's soldiers in our GeckoLib bodies ({@code geckolib.host}), the Mutant Soul Zombie ({@code mutantmonsters.host}), the
 * Charred Knight and Revenant and the Withered Beast ({@code legendary.host}). A missing mod only means that unit is not in the host.
 */
public final class HostEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GroidCinematics.MOD_ID);
    public static final ResourceLocation BEAST = GroidCinematics.id("withered_beast");
    public static final RegistryObject<EntityType<SoulZombie>> SOUL_ZOMBIE = ENTITIES.register("soul_zombie", () -> EntityType.Builder.of(SoulZombie::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F).clientTrackingRange(8).build("groidcinematics:soul_zombie"));

    public static final RegistryObject<EntityType<com.groid.cinematics.lore.helvar.clone.SoulClone>> SOUL_CLONE = ENTITIES.register("soul_clone", () ->
            EntityType.Builder.<com.groid.cinematics.lore.helvar.clone.SoulClone>of(com.groid.cinematics.lore.helvar.clone.SoulClone::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F).clientTrackingRange(10).build("groidcinematics:soul_clone"));

    public static final RegistryObject<EntityType<SoulFx>> SOUL_FX = ENTITIES.register("soul_fx", () -> EntityType.Builder.<SoulFx>of(SoulFx::new, MobCategory.MISC)
            .sized(0.1F, 0.1F).noSave().fireImmune().clientTrackingRange(12).updateInterval(2).build("groidcinematics:soul_fx"));

    /** Helvar's Treacherous Candle, set burning in his hall in his first life ({@link TreacherousCandle}). */
    public static final RegistryObject<EntityType<TreacherousCandle>> TREACHEROUS_CANDLE = ENTITIES.register("treacherous_candle", () -> EntityType.Builder.<TreacherousCandle>of(TreacherousCandle::new, MobCategory.MISC)
            .sized(0.8F, 1.6F).noSave().fireImmune().clientTrackingRange(10).updateInterval(20).build("groidcinematics:treacherous_candle"));

    /** The Wisp: not his. A small light on the player's side that warns of him ({@code lore.helvar.wisp}). */
    public static final RegistryObject<EntityType<com.groid.cinematics.lore.helvar.wisp.Wisp>> WISP = ENTITIES.register("wisp", () ->
            EntityType.Builder.<com.groid.cinematics.lore.helvar.wisp.Wisp>of(com.groid.cinematics.lore.helvar.wisp.Wisp::new, MobCategory.MISC)
                    .sized(0.7F, 0.9F).noSave().fireImmune().clientTrackingRange(10).updateInterval(1).build("groidcinematics:wisp"));

    private HostEntities() {}

    public static void init(IEventBus modBus) {
        ENTITIES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(SOUL_ZOMBIE.get(), SoulZombie.attributes().build()));
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(SOUL_CLONE.get(), com.groid.cinematics.lore.helvar.clone.SoulClone.attributes().build()));
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(WISP.get(), com.groid.cinematics.lore.helvar.wisp.Wisp.attributes().build()));
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.WispRenderer.register(modBus));
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.geckolib.host.Telegraphs.class);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.client.HostReskins.register(modBus));
    }

    /** A body that plays a named move (its windup) when its ability starts; the server calls it, every client sees it. */
    public interface Acts {
        void act(String move);
    }

    /** Not a unit of the host but its working (a soul tentacle): no ledger line, no damage cap, not counted. */
    public interface Ephemeral {}

    /** A body that can plant Helvar's standard (the Standard-Bearer): with its animation, or at once. */
    public interface Planter {
        void plantStandard();

        void setPlanted(boolean on);
    }
}
