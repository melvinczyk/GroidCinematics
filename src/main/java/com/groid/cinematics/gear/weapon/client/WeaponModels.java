package com.groid.cinematics.gear.weapon.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.gear.weapon.Weapons;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * How a boss weapon looks in a player's hands: the boss's own weapon, at his scale for a player (the mod's item model stays for the
 * inventory, the ground and frames, and on any mob that carries the item). Each weapon has one model of ours per form
 * ({@code models/item/weapon/...}); a weapon drawn from the boss's own GeckoLib model ({@link GeoWeapon}) has a builtin/entity one and is
 * drawn by its renderer, put in front of the item's own.
 * <p>
 * Done on the baked models: the item's model is wrapped; its overrides see who holds the stack, and for a player hand back the form's
 * model, whose transforms are ours.
 */
public final class WeaponModels {
    private record Spec(ResourceLocation[] forms, @Nullable GeoWeapon geo) {}

    private static final Map<ResourceLocation, Spec> SPECS = new LinkedHashMap<>();

    private WeaponModels() {}

    /** {@code item} looks like {@code forms} (one model of ours per form, e.g. groidcinematics:item/weapon/roaring_blade) in a player's hands. */
    public static void json(ResourceLocation item, ResourceLocation... forms) {
        SPECS.put(item, new Spec(forms, null));
    }

    /** {@code item} is drawn by {@code geo} in a player's hands; {@code hand} its builtin/entity model (the transforms). */
    public static void geo(ResourceLocation item, ResourceLocation hand, GeoWeapon geo) {
        SPECS.put(item, new Spec(new ResourceLocation[] {hand}, geo));
    }

    public static void registerAdditional(ModelEvent.RegisterAdditional e) {
        for (Spec s : SPECS.values()) for (ResourceLocation m : s.forms) e.register(m);
    }

    public static void bake(ModelEvent.ModifyBakingResult e) {
        Map<ResourceLocation, BakedModel> models = e.getModels();
        for (var entry : SPECS.entrySet()) {
            ModelResourceLocation id = new ModelResourceLocation(entry.getKey(), "inventory");
            BakedModel original = models.get(id);
            ResourceLocation[] names = entry.getValue().forms;
            BakedModel[] forms = new BakedModel[names.length];
            for (int i = 0; i < names.length; i++) forms[i] = models.get(names[i]);
            if (original == null || forms[0] == null || forms[0] == models.get(ModelResourceLocation.vanilla("builtin/missing", "missing"))) {
                GroidCinematics.LOG.warn("[weapons] no model for {} ({})", entry.getKey(), names[0]);
                continue;
            }
            models.put(id, new Held(original, forms, entry.getValue().geo));
        }
    }

    /** Client setup (after every mod's items have their renderers): our renderer goes in front of a GeckoLib weapon's own. */
    public static void hookRenderers() {
        Field f = ObfuscationReflectionHelper.findField(Item.class, "renderProperties");
        for (var entry : SPECS.entrySet()) {
            GeoWeapon geo = entry.getValue().geo;
            Item item = ForgeRegistries.ITEMS.getValue(entry.getKey());
            if (geo == null || item == null) continue;
            try {
                IClientItemExtensions own = IClientItemExtensions.of(item);
                geo.over(own.getCustomRenderer());
                f.set(item, new IClientItemExtensions() {
                    @Override
                    public net.minecraft.client.model.HumanoidModel.ArmPose getArmPose(LivingEntity entity, net.minecraft.world.InteractionHand hand, ItemStack stack) {
                        return own.getArmPose(entity, hand, stack);
                    }

                    @Override
                    public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                        return geo;
                    }
                });
            } catch (IllegalAccessException ex) {
                GroidCinematics.LOG.warn("[weapons] could not draw {} ourselves", entry.getKey(), ex);
            }
        }
    }

    /** The item's own model, which hands a player its form's model of ours. */
    private static final class Held extends BakedModelWrapper<BakedModel> {
        private final BakedModel[] forms;
        @Nullable
        private final GeoWeapon geo;
        private final ItemOverrides overrides;

        Held(BakedModel original, BakedModel[] forms, @Nullable GeoWeapon geo) {
            super(original);
            this.forms = forms;
            this.geo = geo;
            this.overrides = new ItemOverrides() {
                @Nullable
                @Override
                public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity holder, int seed) {
                    BakedModel own = originalModel.getOverrides().resolve(originalModel, stack, level, holder, seed);
                    if (own == null) own = originalModel;
                    if (!(holder instanceof Player)) return own;
                    int form = Weapons.form(stack);
                    return new Form(own, Held.this.forms[Math.min(form, Held.this.forms.length - 1)], Held.this.geo, form);
                }
            };
        }

        @Override
        public ItemOverrides getOverrides() {
            return overrides;
        }
    }

    /** In a player's hands: ours; in the inventory, on the ground, in a frame: the item's own. */
    private static final class Form extends BakedModelWrapper<BakedModel> {
        private final BakedModel ours;
        @Nullable
        private final GeoWeapon geo;
        private final int form;

        Form(BakedModel own, BakedModel ours, @Nullable GeoWeapon geo, int form) {
            super(own);
            this.ours = ours;
            this.geo = geo;
            this.form = form;
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext ctx, PoseStack pose, boolean leftHand) {
            if (ctx == ItemDisplayContext.GUI || ctx == ItemDisplayContext.GROUND || ctx == ItemDisplayContext.FIXED || ctx == ItemDisplayContext.NONE)
                return originalModel.applyTransform(ctx, pose, leftHand);
            if (geo != null) geo.next(form);
            return ours.applyTransform(ctx, pose, leftHand);
        }
    }
}
