package com.groid.cinematics.added.mhef;

import com.groid.cinematics.core.command.CineCommand;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * GROID: switches on the gem-fed beasts from MHEF (Anjanath, Rathalos; CC0) and Dinosauria (Torvosaurus), as {@code groidcinematics:mhef_anjanath},
 * {@code mhef_rathalos}, {@code dino_torvosaurus}. They fight through the beast engine ({@code added/beast}, switched on by {@code UmBoot}); nothing
 * spawns them but {@code /groid mh summon <beast>}, like the other gem-fed beasts. docs/beasts/MHEF.md.
 */
public final class MhefBoot {
    private MhefBoot() {}

    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");

    /** GROID 0.254: Anjanath's props of real blocks (BlockProp): flung debris, magma pillars, spat embers. */
    public static final RegistryObject<EntityType<BlockProp>> BLOCK_PROP = ENTITIES.register("block_prop", () -> EntityType.Builder
            .<BlockProp>of(BlockProp::new, MobCategory.MISC).sized(0.9F, 0.9F).clientTrackingRange(10).updateInterval(1).fireImmune().build("groidcinematics:block_prop"));
    public static final RegistryObject<EntityType<MhefAnjanath>> ANJANATH = ENTITIES.register("mhef_anjanath", () -> EntityType.Builder
            .<MhefAnjanath>of(MhefAnjanath::new, MobCategory.MONSTER).sized(2.0F, 4.0F).fireImmune().clientTrackingRange(12).updateInterval(2).build("groidcinematics:mhef_anjanath"));
    public static final RegistryObject<EntityType<MhefRathalos>> RATHALOS = ENTITIES.register("mhef_rathalos", () -> EntityType.Builder
            .<MhefRathalos>of(MhefRathalos::new, MobCategory.MONSTER).sized(2.3F, 3.4F).fireImmune().clientTrackingRange(14).updateInterval(2).build("groidcinematics:mhef_rathalos"));
    public static final RegistryObject<EntityType<DinoTorvosaurus>> TORVOSAURUS = ENTITIES.register("dino_torvosaurus", () -> EntityType.Builder
            .<DinoTorvosaurus>of(DinoTorvosaurus::new, MobCategory.MONSTER).sized(1.7F, 3.4F).clientTrackingRange(12).updateInterval(2).build("groidcinematics:dino_torvosaurus"));

    /** Drawn size before {@code BeastScale.K}: matched to the other giants (Anjanath 28 blocks long, Rathalos 27, Torvosaurus 24). */
    public static final float ANJANATH_SCALE = 1.0F, RATHALOS_SCALE = 0.85F, TORVO_SCALE = 1.1F;

    private static final Map<String, RegistryObject<? extends EntityType<? extends Mob>>> SUMMONABLE = new LinkedHashMap<>();

    public static void init(IEventBus modBus) {
        ENTITIES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(ANJANATH.get(), MhefAnjanath.attributes().build());
            e.put(RATHALOS.get(), MhefRathalos.attributes().build());
            e.put(TORVOSAURUS.get(), DinoTorvosaurus.attributes().build());
        });
        SUMMONABLE.put("anjanath", ANJANATH);
        SUMMONABLE.put("rathalos", RATHALOS);
        SUMMONABLE.put("torvosaurus", TORVOSAURUS);
        CineCommand.branch(root -> {
            var summon = Commands.literal("summon");
            SUMMONABLE.forEach((name, type) -> summon.then(Commands.literal(name).executes(ctx -> {
                var src = ctx.getSource();
                Mob mob = type.get().spawn(src.getLevel(), BlockPos.containing(src.getPosition()), MobSpawnType.COMMAND);
                if (mob == null) {
                    src.sendFailure(Component.literal("Could not spawn the " + name + "."));
                    return 0;
                }
                mob.setPersistenceRequired();
                src.sendSuccess(() -> Component.literal("The " + name + " arrives."), true);
                return 1;
            })));
            root.then(Commands.literal("mh").then(summon));
        });
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener(Client::renderers));
    }

    // ---------------------------------------------------------------------------------------------------------------- client

    static final class Client {
        static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(ANJANATH.get(), c -> new Renderer<>(c, "mhef/anjanath", ANJANATH_SCALE, 1.6F));
            e.registerEntityRenderer(BLOCK_PROP.get(), BlockPropRenderer::new);
            e.registerEntityRenderer(RATHALOS.get(), c -> new Renderer<>(c, "mhef/rathalos", RATHALOS_SCALE, 2.0F));
            e.registerEntityRenderer(TORVOSAURUS.get(), c -> new Renderer<>(c, "dino/torvosaurus", TORVO_SCALE, 1.4F));
        }
    }

    /** Bones a gem-fed beast never shows: Torvosaurus' tack (saddle, chest, armour) from its taming in Dinosauria. */
    private static final Set<String> TACK = Set.of("saddle", "saddle2", "chest", "saddlehead", "armor", "armorneck", "armorhead");

    static final class Model<T extends MhBeast> extends GeoModel<T> {
        private final ResourceLocation geo, anim;
        private final String head;

        Model(String path, String head) {
            this.geo = new ResourceLocation("groidcinematics", "geo/" + path + ".geo.json");
            this.anim = new ResourceLocation("groidcinematics", "animations/" + path + ".animation.json");
            this.head = head;
        }

        @Override
        public ResourceLocation getModelResource(T e) {
            return this.geo;
        }

        @Override
        public ResourceLocation getTextureResource(T e) {
            return new ResourceLocation("groidcinematics", "textures/" + e.texture(e.variant()) + ".png");
        }

        @Override
        public ResourceLocation getAnimationResource(T e) {
            return this.anim;
        }

        @Override
        public void setCustomAnimations(T e, long id, AnimationState<T> state) {
            super.setCustomAnimations(e, id, state);
            if (e instanceof DinoTorvosaurus) {   // GROID 0.258: only its own tack (Rathalos' re-rig has a real "chest": it hid its neck, head and wings)
                for (String b : TACK) {
                    CoreGeoBone bone = this.getAnimationProcessor().getBone(b);
                    if (bone != null) bone.setHidden(true);
                }
            }
            CoreGeoBone angry = this.getAnimationProcessor().getBone("angry"), calm = this.getAnimationProcessor().getBone("normal");
            if (angry != null && calm != null) {   // Torvosaurus' pouch: swollen while it spits
                boolean spit = e.animationprocedure.contains("spit");
                angry.setHidden(!spit);
                calm.setHidden(spit);
            }
            // GROID 0.250: its look is BeastPose's last layer (wrapped, clamped, along the neck, eased): added here unwrapped, the head spun round
        }
    }

    static final class Renderer<T extends MhBeast> extends GeoEntityRenderer<T> {
        private final float scale;

        Renderer(EntityRendererProvider.Context c, String path, float scale, float shadow) {
            super(c, new Model<>(path, path.endsWith("anjanath") ? "Head_Main" : "head"));
            this.addRenderLayer(new com.groid.cinematics.added.beast.BeastPose.Layer<>(this));   // GROID 0.250: its pose (movement blend space, action, look), first
            this.addRenderLayer(new com.groid.cinematics.added.beast.HuntWounds<>(this));   // GROID: the Hunt's wounds, where it was hurt
            this.scale = scale * com.groid.cinematics.added.beast.BeastScale.K;
            this.shadowRadius = shadow * com.groid.cinematics.added.beast.BeastScale.K;
        }

        @Override
        public RenderType getRenderType(T e, ResourceLocation tex, MultiBufferSource buf, float pt) {
            return RenderType.entityCutoutNoCull(tex);
        }

        @Override
        public void preRender(PoseStack pose, T e, BakedGeoModel model, MultiBufferSource buf, VertexConsumer vc, boolean re, float pt, int light, int overlay,
                              float r, float g, float b, float a) {
            this.scaleHeight = this.scale;
            this.scaleWidth = this.scale;
            super.preRender(pose, e, model, buf, vc, re, pt, light, overlay, r, g, b, a);
        }
    }
}
