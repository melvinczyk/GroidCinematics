package com.groid.cinematics.geckolib.host;

import com.groid.cinematics.lore.helvar.army.HostEntities;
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
 * Helvar's host in bodies of his own castle (GeckoLib; only loaded with GeckoLib installed). Models, textures and animations come from
 * tools/host_mobs (build2.py: Block Factory's Bosses' soul skeletons and knights, modified in Blockbench), under
 * assets/groidcinematics/{geo,textures,animations}/entity/host/&lt;name&gt;.
 */
public final class HostMobs {
    public record Kind(String name, RegistryObject<? extends EntityType<? extends Monster>> type, Supplier<AttributeSupplier.Builder> attrs, float scale, float shadow) {}

    public static final List<Kind> KINDS = new ArrayList<>();
    public static RegistryObject<EntityType<KeptLegionary>> LEGIONARY;
    public static RegistryObject<EntityType<KeptArcher>> ARCHER;
    public static RegistryObject<EntityType<StandardBearer>> STANDARD;
    public static RegistryObject<EntityType<DirgeDrummer>> DRUMMER;
    public static RegistryObject<EntityType<ScrollBinder>> BINDER;
    public static RegistryObject<EntityType<SoulClerk>> CLERK;
    public static RegistryObject<EntityType<KeptCavalier>> CAVALIER;
    public static RegistryObject<EntityType<WarBanner>> BANNER;
    public static RegistryObject<EntityType<SoulTentacle>> TENTACLE;
    public static RegistryObject<EntityType<SoulRider>> RIDER;
    public static RegistryObject<EntityType<RiderKnight>> RIDER_KNIGHT;
    public static RegistryObject<EntityType<PaleRider>> PALE_RIDER;
    public static RegistryObject<EntityType<PaleKnight>> PALE_KNIGHT;
    public static RegistryObject<EntityType<SoulHound>> HOUND;

    private HostMobs() {}

    private static <T extends Monster> RegistryObject<EntityType<T>> reg(String name, EntityType.EntityFactory<T> f, float w, float h,
                                                                        Supplier<AttributeSupplier.Builder> attrs, float scale, float shadow) {
        RegistryObject<EntityType<T>> ro = HostEntities.ENTITIES.register(name, () -> EntityType.Builder.of(f, MobCategory.MONSTER)
                .sized(w, h).fireImmune().clientTrackingRange(10).build("groidcinematics:" + name));
        KINDS.add(new Kind(name, ro, attrs, scale, shadow));
        return ro;
    }

    public static void init(IEventBus modBus) {
        LEGIONARY = reg("kept_legionary", KeptLegionary::new, 0.75F, 2.5F, KeptLegionary::attributes, 1.0F, 0.6F);
        ARCHER = reg("kept_archer", KeptArcher::new, 0.65F, 2.2F, KeptArcher::attributes, 1.0F, 0.5F);
        STANDARD = reg("standard_bearer", StandardBearer::new, 0.9F, 3.0F, StandardBearer::attributes, 1.2F, 0.8F);
        DRUMMER = reg("dirge_drummer", DirgeDrummer::new, 1.2F, 3.3F, DirgeDrummer::attributes, 1.35F, 1.0F);
        BINDER = reg("scroll_binder", ScrollBinder::new, 0.65F, 2.2F, ScrollBinder::attributes, 1.0F, 0.5F);
        CLERK = reg("soul_clerk", SoulClerk::new, 0.7F, 2.4F, SoulClerk::attributes, 1.05F, 0.5F);
        CAVALIER = reg("kept_cavalier", KeptCavalier::new, 1.4F, 3.0F, KeptCavalier::attributes, 1.0F, 1.1F);
        BANNER = reg("war_banner", WarBanner::new, 0.9F, 2.8F, WarBanner::attributes, 1.0F, 0.5F);
        RIDER = reg("soul_rider", SoulRider::new, 2.4F, 5.7F, SoulRider::attributes, 1.25F, 2.5F);
        RIDER_KNIGHT = reg("soul_rider_knight", RiderKnight::new, 1.5F, 4.3F, RiderKnight::attributes, 1.5F, 1.4F);
        PALE_RIDER = reg("pale_soul_rider", PaleRider::new, 2.4F, 5.7F, SoulRider::attributes, 1.25F, 2.5F);
        PALE_KNIGHT = reg("pale_soul_rider_knight", PaleKnight::new, 1.5F, 4.3F, RiderKnight::attributes, 1.5F, 1.4F);
        HOUND = reg("soul_hound", SoulHound::new, 1.0F, 1.7F, SoulHound::attributes, 0.8F, 0.8F);
        TENTACLE = reg("soul_tentacle", SoulTentacle::new, 0.8F, 2.6F, SoulTentacle::attributes, 0.55F, 0.3F);
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            for (Kind k : KINDS) e.put(k.type().get(), k.attrs().get().build());
        });
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.geckolib.host.client.KeptRenderer.register(modBus));
    }
}
