/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech.client;

import java.lang.reflect.Method;

final class ShaderPackCompat {
    private static final System.Logger LOGGER = System.getLogger("exo_mech.shader_compat");
    private static final Api API = ShaderPackCompat.discover();
    private static boolean warned;

    private static Api discover() {
        try {
            Class<?> type = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            return new Api(type.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]), type.getMethod("isShaderPackInUse", new Class[0]), type.getMethod("isRenderingShadowPass", new Class[0]));
        }
        catch (ClassNotFoundException absent) {
            return null;
        }
        catch (LinkageError | ReflectiveOperationException ex) {
            LOGGER.log(System.Logger.Level.WARNING, "\u65e0\u6cd5\u8fde\u63a5 Oculus \u516c\u5f00\u6e32\u67d3\u63a5\u53e3\uff0c\u5c06\u4fdd\u7559\u539f\u7248\u6e32\u67d3\u8def\u5f84", ex);
            return null;
        }
    }

    private static boolean query(Method method) {
        try {
            return Boolean.TRUE.equals(method.invoke(ShaderPackCompat.API.instance, new Object[0]));
        }
        catch (LinkageError | ReflectiveOperationException ex) {
            if (!warned) {
                warned = true;
                LOGGER.log(System.Logger.Level.WARNING, "\u65e0\u6cd5\u8bfb\u53d6 Oculus \u6e32\u67d3\u72b6\u6001", ex);
            }
            return false;
        }
    }

    static boolean active() {
        return API != null && ShaderPackCompat.query(ShaderPackCompat.API.enabled);
    }

    static boolean shadowPass() {
        return API != null && ShaderPackCompat.query(ShaderPackCompat.API.shadow);
    }

    private ShaderPackCompat() {
    }

    private record Api(Object instance, Method enabled, Method shadow) {
    }
}

