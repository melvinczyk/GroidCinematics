package com.groid.cinematics.added.lab.iron;
import java.util.function.Supplier;
import net.minecraft.world.entity.ai.attributes.Attribute;

/** GROID: no spell power here: these give no attribute, and the code that looks one up finds none (getAttribute(null) is null). */
public final class AttributeRegistry {
    public static final Supplier<Attribute> SPELL_POWER = () -> null;
    public static final Supplier<Attribute> SPELL_RESIST = () -> null;

    private AttributeRegistry() {}
}
