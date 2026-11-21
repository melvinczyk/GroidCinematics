package com.groid.cinematics.added.asterion.port.compat;

import com.groid.cinematics.added.asterion.port.legacy.ItemInteractionResult;
import net.minecraft.world.InteractionResult;

public final class InteractionCompat {
    private InteractionCompat() {
    }

    public static ItemInteractionResult item(InteractionResult result) {
        return switch (result) {
            default -> throw new IncompatibleClassChangeError();
            case SUCCESS -> ItemInteractionResult.SUCCESS;
            case CONSUME -> ItemInteractionResult.CONSUME;
            case CONSUME_PARTIAL -> ItemInteractionResult.CONSUME_PARTIAL;
            case FAIL -> ItemInteractionResult.FAIL;
            case PASS -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        };
    }
}

