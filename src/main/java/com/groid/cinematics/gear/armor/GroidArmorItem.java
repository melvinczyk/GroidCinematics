package com.groid.cinematics.gear.armor;

import com.groid.cinematics.gear.armor.client.GroidArmorRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

/** A piece of a boss's armor set, drawn with GeckoLib from the set's own model. */
public class GroidArmorItem extends ArmorItem implements GeoItem {
    private final ArmorSet set;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public GroidArmorItem(ArmorSet set, Type type, Properties props) {
        super(new GroidArmorMaterial(set), type, props);
        this.set = set;
    }

    public ArmorSet set() { return set; }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private GroidArmorRenderer renderer;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                if (renderer == null) renderer = new GroidArmorRenderer(set);
                renderer.prepForRender(entity, stack, slot, original);
                return renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idle", 3, state -> {
            state.getController().setAnimation(RawAnimation.begin().thenLoop(clip(state.getData(software.bernie.geckolib.constant.DataTickets.ENTITY))));
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    /** The set's own clip for what its wearer is doing: the Harbinger's launchers open as it fires and its jets flare as it flies. */
    private String clip(@Nullable net.minecraft.world.entity.Entity wearer) {
        if (wearer == null || !set.id().equals("harbinger")) return "idle";
        String move = com.groid.cinematics.gear.armor.power.Moving.of(wearer);
        if (move.equals("harbinger_laser") || move.equals("harbinger_barrage")) return "laser_launch";
        if (move.equals("harbinger_hover")) return "jetpack_thrust";
        return wearer instanceof LivingEntity l && l.isFallFlying() ? "fall_flying" : "idle";
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.groidcinematics." + set.id() + "_armor.tooltip").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        com.groid.cinematics.gear.armor.power.PowerTips.append(set.power(), set.id(), set.helmetOnly(), tip);
    }
}
