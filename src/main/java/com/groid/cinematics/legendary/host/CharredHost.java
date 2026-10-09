package com.groid.cinematics.legendary.host;

import com.groid.cinematics.client.HostReskins;
import com.groid.cinematics.lore.helvar.army.HostEntities;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.CollapsedKingdom.BeheadedKnight.BeheadedKnightEntity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.CollapsedKingdom.ResurrectedKnight.ResurrectedKnightEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

/**
 * The Charred Knight and the Charred Revenant: Legendary Monsters' Beheaded and Resurrected Knights (Builder warriors of the Collapsed
 * Kingdom, not Helvar's) as he made some of them: taken down to the Nether and burned black in his service (canon: lore bible 6.2).
 * Their bodies, moves and duo are the mod's own; what he added is in {@link Charred}.
 */
public final class CharredHost {
    public static RegistryObject<EntityType<CharredKnight>> KNIGHT;
    public static RegistryObject<EntityType<CharredRevenant>> REVENANT;

    private CharredHost() {}

    public static void init(IEventBus modBus) {
        KNIGHT = HostEntities.ENTITIES.register("charred_knight", () -> EntityType.Builder.<CharredKnight>of(CharredKnight::new, MobCategory.MONSTER)
                .sized(1.2F, 3.0F).fireImmune().clientTrackingRange(10).build("groidcinematics:charred_knight"));
        REVENANT = HostEntities.ENTITIES.register("charred_revenant", () -> EntityType.Builder.<CharredRevenant>of(CharredRevenant::new, MobCategory.MONSTER)
                .sized(1.0F, 2.8F).fireImmune().clientTrackingRange(10).build("groidcinematics:charred_revenant"));
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(KNIGHT.get(), Charred.buff(BeheadedKnightEntity.createAttributes()).build());
            e.put(REVENANT.get(), Charred.buff(ResurrectedKnightEntity.createAttributes()).build());
        });
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> CharredRenderers.register(modBus));
    }

    /** Client: the mod's own renderers, our charred skins and soul-light over them. */
    static final class CharredRenderers {
        static void register(IEventBus modBus) {
            modBus.addListener((net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers e) -> {
                e.registerEntityRenderer(KNIGHT.get(), ctx -> {
                    var r = new net.miauczel.legendary_monsters.entity.client.Render.BeheadedKnightRenderer(ctx) {
                        @Override
                        public net.minecraft.resources.ResourceLocation getTextureLocation(BeheadedKnightEntity k) {
                            return HostReskins.tex("charred_knight");
                        }
                    };
                    r.addLayer(new HostReskins.Glow<>(r, "charred_knight"));
                    return r;
                });
                e.registerEntityRenderer(REVENANT.get(), ctx -> {
                    var r = new net.miauczel.legendary_monsters.entity.client.Render.ResurrectedKnightRenderer(ctx) {
                        @Override
                        public net.minecraft.resources.ResourceLocation getTextureLocation(ResurrectedKnightEntity k) {
                            return HostReskins.tex("charred_revenant");
                        }
                    };
                    r.addLayer(new HostReskins.Glow<>(r, "charred_revenant"));
                    return r;
                });
            });
        }
    }
}
