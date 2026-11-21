package com.groid.cinematics.added.lab.iron;

import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;

/** GROID: PostChain's passes (Travel Optics read them through an access transformer; Groid World has none): its first List field, read once. */
public final class PostChainAccess {
    private static Field passes;

    private PostChainAccess() {}

    @SuppressWarnings("unchecked")
    public static List<PostPass> passes(PostChain chain) {
        try {
            if (passes == null) {
                for (Field f : PostChain.class.getDeclaredFields()) {
                    if (f.getType() == List.class) { f.setAccessible(true); passes = f; break; }
                }
            }
            return (List<PostPass>) passes.get(chain);
        } catch (ReflectiveOperationException | NullPointerException e) {
            return List.of();
        }
    }
}
