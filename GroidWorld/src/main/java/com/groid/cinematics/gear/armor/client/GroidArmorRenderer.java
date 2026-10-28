package com.groid.cinematics.gear.armor.client;

import com.groid.cinematics.gear.armor.ArmorSet;
import com.groid.cinematics.gear.armor.GroidArmorItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import com.groid.cinematics.gear.armor.power.Moving;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * A set's GeckoLib armor, with its glow layer, its {@code cape} bone (if any) swinging as the vanilla cape does, and its sleeve
 * drawn over the player's own arm in first person (vanilla draws no armor there). A set's {@code armorTail} (the Tremorzilla's) hangs
 * from the body but belongs to the leggings: it is drawn with them, not the chestplate, and sways, swinging hard in the tail swipe (the Infernal Dragon's too). The Sandworm's mouth petals part and the
 * dragon's wings fold, spread and beat with what the wearer is doing.
 */
public class GroidArmorRenderer extends GeoArmorRenderer<GroidArmorItem> {
    private HumanoidArm armOnly;  // while drawing the first-person arm: that arm's bone is the only one shown
    private static boolean inHand;  // renderRightHand/LeftHand post the RenderArmEvent we handle: let that inner one through
    public GroidArmorRenderer(ArmorSet set) {
        super(new GeoModel<>() {
            @Override public ResourceLocation getModelResource(GroidArmorItem item) { return set.geo(); }
            @Override public ResourceLocation getTextureResource(GroidArmorItem item) { return set.texture(); }
            @Override public ResourceLocation getAnimationResource(GroidArmorItem item) { return set.animation(); }
        });
        if (!set.glow()) return;
        ResourceLocation glowTexture = set.glowTexture();
        addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(PoseStack pose, GroidArmorItem item, BakedGeoModel model, RenderType type, MultiBufferSource buffers,
                               VertexConsumer buffer, float partialTick, int light, int overlay) {
                RenderType glow = RenderType.eyes(glowTexture);
                getRenderer().reRender(getDefaultBakedModel(item), pose, buffers, item, glow, buffers.getBuffer(glow), partialTick,
                        0xF000F0, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
            }
        });
    }

    @Override
    public void preRender(PoseStack pose, GroidArmorItem item, BakedGeoModel model, MultiBufferSource buffers, VertexConsumer buffer,
                          boolean isReRender, float partialTick, int light, int overlay, float r, float g, float b, float a) {
        super.preRender(pose, item, model, buffers, buffer, isReRender, partialTick, light, overlay, r, g, b, a);
        // negated: armor is drawn flipped in x and y, so a positive tilt here would swing the cape forward into the body
        if (armOnly != null) {
            setAllBonesVisible(false);
            setBoneVisible(armOnly == HumanoidArm.RIGHT ? getRightArmBone() : getLeftArmBone(), true);
        }
        // a Fairkeeper's jaw drops while its serpent's working pours out of it
        Entity wearer = getCurrentEntity();
        String move = wearer == null ? "" : Moving.of(wearer);
        float jaw = move.startsWith("ouros_") || move.startsWith("boros_") ? 28F : 0F;
        model.getBone("ohl_Head_lower_jaw").ifPresent(bone -> bone.setRotX(Mth.DEG_TO_RAD * jaw));
        model.getBone("bhl_Head_lower_jaw").ifPresent(bone -> bone.setRotX(Mth.DEG_TO_RAD * jaw));
        // the Tremorzilla's jaw hangs open; it drops wide while its beam charges and pours out of the mouth
        float drop = move.equals("tremor_charge") || move.equals("tremor_beam") ? 24F : move.equals("tremor_bite") ? bite(wearer, partialTick) : move.equals("dragon_breath") || move.equals("dragon_volley") ? 30F : 0F;
        model.getBone("armorJaw").ifPresent(bone -> bone.setRotX(bone.getInitialSnapshot().getRotX() + Math.copySign(Mth.DEG_TO_RAD * drop, bone.getInitialSnapshot().getRotX())));
        if (model.getBone("armorTail").isPresent()) tail(model, wearer, move, partialTick);
        if (model.getBone("armorPetalNE").isPresent()) petals(model, wearer, move, partialTick);
        if (model.getBone("armorWingL").isPresent()) wings(model, wearer, move, partialTick);
        float swing = capeSwing(getCurrentEntity(), partialTick);
        model.getBone("cape").ifPresent(cape -> cape.setRotX(-Mth.DEG_TO_RAD * swing));
        // a cape hung in two halves (the Paladin's): the lower half trails the upper, always out behind it, with a slow ripple
        model.getBone("lower").ifPresent(lower -> {
            float age = getCurrentEntity() == null ? 0 : getCurrentEntity().tickCount + partialTick;
            lower.setRotX(-Mth.DEG_TO_RAD * (swing * 0.6F + 3.0F + 3.0F * Mth.sin(age * 0.07F) + 2.0F * Mth.sin(age * 0.16F + 1.0F)));
        });
    }

    @Override
    protected void applyBoneVisibilityBySlot(EquipmentSlot slot) {
        super.applyBoneVisibilityBySlot(slot);
        GeoBone body = getBodyBone();
        if (body == null) return;
        GeoBone tail = body.getChildBones().stream().filter(b -> b.getName().equals("armorTail")).findFirst().orElse(null);
        if (tail == null) return;
        // the leggings draw only the tail out of the body; the chestplate everything in it but the tail
        boolean legs = slot == EquipmentSlot.LEGS;
        if (legs) body.setChildrenHidden(false);
        for (GeoBone child : body.getChildBones()) child.setHidden(legs != (child == tail));
    }

    /** The bite's jaw: flung wide as it lunges (to tick 6), snapped shut at tick 9, then two chews. */
    private static float bite(Entity wearer, float partialTick) {
        if (wearer == null) return 0F;
        float t = Moving.ticks(wearer, partialTick);
        if (t < 6) return 34F * t / 6F;
        if (t < 9) return 34F * (9F - t) / 3F;
        return t < 20 ? 8F * Math.abs(Mth.sin((t - 9) * Mth.PI / 5.5F)) : 0F;
    }

    /** The tail's segments sway side to side, more towards the tip and more at a run; in the tail swipe they lash round after the body. */
    private static void tail(BakedGeoModel model, Entity wearer, String move, float partialTick) {
        float age = wearer == null ? 0 : wearer.tickCount + partialTick;
        float walk = wearer instanceof net.minecraft.world.entity.LivingEntity l ? Math.min(1F, l.walkAnimation.speed(partialTick)) : 0F;
        float lash = 0F;
        if ((move.equals("tremor_swipe") || move.equals("dragon_swipe")) && wearer != null) {
            // the body turns first (tremor_swipe); the tail trails it, then whips past
            float t = Mth.clamp(Moving.ticks(wearer, partialTick) / 20F, 0F, 1F);
            lash = Mth.sin(t * Mth.PI) * 38F;
        }
        // the Tremorzilla's segments are its own bones; the dragon's are ours (armorTail1, 2, ...)
        String[] seg = model.getBone("tzt_Tail_tail1").isPresent() ? new String[] {"tzt_Tail_tail1", "tzt_Tail_tail2", "tzt_Tail_tail3", "tzt_Tail_tail4"}
                : new String[] {"armorTail1", "armorTail2", "armorTail3", "armorTail4"};
        for (int i = 0; i < seg.length; i++) {
            int k = i;
            float sway = Mth.sin(age * (0.07F + walk * 0.25F) - k * 0.7F) * (4F + 3F * k) * (1F + walk * 1.5F) + lash * (0.6F + 0.2F * k);
            model.getBone(seg[i]).ifPresent(b -> b.setRotY(b.getInitialSnapshot().getRotY() + Mth.DEG_TO_RAD * sway));
        }
    }

    /**
     * The Sandworm's four mouth petals (armorPetalNE/NW/SE/SW: N up, E the wearer's left) part from the cross they close in: wide as it spits and bites,
     * gaping as it bursts up out of the ground, a slow breath of an opening otherwise.
     */
    private static void petals(BakedGeoModel model, Entity wearer, String move, float partialTick) {
        float age = wearer == null ? 0 : wearer.tickCount + partialTick;
        float open = 2F + 2F * Mth.sin(age * 0.08F);
        if (wearer != null && move.startsWith("sandworm_")) {
            float t = Moving.ticks(wearer, partialTick);
            open = switch (move) {
                case "sandworm_spit" -> 30F * Mth.clamp(t / 4F, 0F, 1F);
                case "sandworm_bite" -> t < 5 ? 40F * t / 5F : Math.max(0F, 40F - (t - 5) * 12F);  // flung wide, then snapped shut
                case "sandworm_emerge" -> 45F * Mth.clamp(1F - (t - 6F) / 14F, 0F, 1F);
                default -> open;
            };
        }
        for (String dir : new String[] {"NE", "NW", "SE", "SW"}) {
            float ny = dir.charAt(0) == 'N' ? 1F : -1F, ex = dir.charAt(1) == 'E' ? 1F : -1F;
            float a = Mth.DEG_TO_RAD * open;
            // each petal swings out about the edge it hangs from: up-and-out for the top ones, down-and-out for the lower
            model.getBone("armorPetal" + dir).ifPresent(b -> {
                b.setRotX(b.getInitialSnapshot().getRotX() + a * ny * 0.7F);
                b.setRotY(b.getInitialSnapshot().getRotY() - a * ex * 0.7F);
            });
        }
    }

    /**
     * The Infernal Dragon's wings (armorWingL/R): folded back along the body on the ground (as modelled), spread out in the air, beating while the wearer
     * flies on them (dragon_fly) and flared wide for the fireball volley.
     */
    private static void wings(BakedGeoModel model, Entity wearer, String move, float partialTick) {
        float age = wearer == null ? 0 : wearer.tickCount + partialTick;
        boolean air = wearer != null && !wearer.onGround();
        float spread = move.equals("dragon_fly") || move.equals("dragon_volley") ? 1F : air ? 0.8F : 0F;
        float beat = move.equals("dragon_fly") ? Mth.sin(age * 0.6F) * 30F : air ? Mth.sin(age * 0.12F) * 6F : Mth.sin(age * 0.06F) * 2F;
        for (String side : new String[] {"L", "R"}) {
            float sx = side.equals("L") ? 1F : -1F;
            model.getBone("armorWing" + side).ifPresent(b -> {
                var r = b.getInitialSnapshot();
                // unfolding undoes the modelled fold (it swings the wing out from behind the back); the beat lifts and drops it
                b.setRotY(r.getRotY() * (1F - spread));
                b.setRotZ(r.getRotZ() * (1F - spread) + Mth.DEG_TO_RAD * beat * sx);
            });
        }
    }

    /** First person: the player's arm as vanilla draws it, then this set's chestplate sleeve over it. On the Forge bus. */
    public static void renderArm(RenderArmEvent e) {
        if (inHand) return;
        AbstractClientPlayer player = e.getPlayer();
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof GroidArmorItem)
                || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer skin)) return;
        e.setCanceled(true);
        inHand = true;
        try {
            if (e.getArm() == HumanoidArm.RIGHT) skin.renderRightHand(e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight(), player);
            else skin.renderLeftHand(e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight(), player);
        } finally {
            inHand = false;
        }
        // the skin's model is now posed for the hand; the armor follows it
        if (!(IClientItemExtensions.of(chest).getHumanoidArmorModel(player, chest, EquipmentSlot.CHEST, skin.getModel()) instanceof GroidArmorRenderer armor))
            return;
        armor.armOnly = e.getArm();
        try {
            armor.renderToBuffer(e.getPoseStack(), null, e.getPackedLight(), OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        } finally {
            armor.armOnly = null;
        }
    }

    /** How far (degrees) the cape lifts back off the shoulders: vanilla's CapeLayer, from the lag of the player's cloak point. */
    private static float capeSwing(Entity entity, float pt) {
        if (!(entity instanceof AbstractClientPlayer p)) return entity != null && entity.isCrouching() ? 31.0F : 6.0F;
        double dx = Mth.lerp(pt, p.xCloakO, p.xCloak) - Mth.lerp(pt, p.xo, p.getX());
        double dy = Mth.lerp(pt, p.yCloakO, p.yCloak) - Mth.lerp(pt, p.yo, p.getY());
        double dz = Mth.lerp(pt, p.zCloakO, p.zCloak) - Mth.lerp(pt, p.zo, p.getZ());
        float yaw = Mth.rotLerp(pt, p.yBodyRotO, p.yBodyRot) * Mth.DEG_TO_RAD;
        float lift = Mth.clamp((float) dy * 10.0F, -6.0F, 32.0F);
        float back = Mth.clamp((float) (dx * Mth.sin(yaw) - dz * Mth.cos(yaw)) * 100.0F, 0.0F, 150.0F);
        lift += Mth.sin(Mth.lerp(pt, p.walkDistO, p.walkDist) * 6.0F) * 32.0F * Mth.lerp(pt, p.oBob, p.bob);
        if (p.isCrouching()) lift += 25.0F;
        return 6.0F + back / 2.0F + lift;
    }
}
