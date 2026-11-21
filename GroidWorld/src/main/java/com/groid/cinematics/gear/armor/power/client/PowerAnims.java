package com.groid.cinematics.gear.armor.power.client;

import com.groid.cinematics.GroidCinematics;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationFactory;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

/**
 * The powers' moves on the wearer's body, with Player Animator (only class-loaded when it is installed). Each move is an animation in
 * {@code assets/groidcinematics/player_animation/powers.json} (made by tools/gen_power_anims.py), played on a layer of our own above
 * the game's (and above other mods' emotes), faded in and out; in first person the arms move too.
 */
final class PowerAnims {
    private static final ResourceLocation LAYER = GroidCinematics.id("armor_powers");
    private static final FirstPersonConfiguration ARMS = new FirstPersonConfiguration(true, true, true, true);

    private PowerAnims() {}

    static void init() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER, 1500, p -> new ModifierLayer<>());
    }

    @SuppressWarnings("unchecked")
    static void play(AbstractClientPlayer p, String anim) {
        if (!(PlayerAnimationAccess.getPlayerAssociatedData(p).get(LAYER) instanceof ModifierLayer<?> raw)) return;
        ModifierLayer<IAnimation> layer = (ModifierLayer<IAnimation>) raw;
        if (anim.isEmpty()) {
            if (layer.getAnimation() != null) layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(6, Ease.INOUTSINE), null);
            return;
        }
        KeyframeAnimation data = PlayerAnimationRegistry.getAnimation(GroidCinematics.id(anim));
        if (data == null) {
            GroidCinematics.LOG.warn("[powers] no player animation {}", anim);
            return;
        }
        KeyframeAnimationPlayer player = new KeyframeAnimationPlayer(data).setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL).setFirstPersonConfiguration(ARMS);
        layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(3, Ease.OUTQUAD), player);
    }
}
