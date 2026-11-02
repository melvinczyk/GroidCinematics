package com.groid.cinematics.compat.vzling.wraith.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector4f;
import vzling.lib.client.model.animation.AnimatedModel;

@OnlyIn(Dist.CLIENT)
public final class ModelAnchorUtil {
    private static final String[] CHILDREN_FIELDS = new String[]{"children", "children"};
    private static final Map<String, String[]> REQUESTS = new HashMap();
    private static final Map<String, Vec3[]> CAPTURED = new HashMap();
    private static Field childrenField;
    private static boolean resolved;

    private ModelAnchorUtil() {
    }

    private static String key(int entityId, String groupA, String groupB) {
        return entityId + ":" + groupA + ":" + groupB;
    }

    public static void request(int entityId, String groupA, String groupB) {
        REQUESTS.put(key(entityId, groupA, groupB), new String[]{groupA, groupB});
    }

    public static void release(int entityId, String groupA, String groupB) {
        String k = key(entityId, groupA, groupB);
        REQUESTS.remove(k);
        CAPTURED.remove(k);
    }

    public static void releaseAll(int entityId) {
        String prefix = entityId + ":";
        REQUESTS.keySet().removeIf((k) -> k.startsWith(prefix));
        CAPTURED.keySet().removeIf((k) -> k.startsWith(prefix));
    }

    public static void clear() {
        REQUESTS.clear();
        CAPTURED.clear();
    }

    public static void capture(LivingEntity entity, float partialTick) {
        int entityId = entity.getId();
        String prefix = entityId + ":";

        for(Map.Entry<String, String[]> entry : REQUESTS.entrySet()) {
            if (((String)entry.getKey()).startsWith(prefix)) {
                String[] groups = (String[])entry.getValue();
                CAPTURED.put((String)entry.getKey(), new Vec3[]{getGroupPosition(entity, groups[0], partialTick), getGroupPosition(entity, groups[1], partialTick)});
            }
        }

    }

    public static Vec3[] captured(int entityId, String groupA, String groupB) {
        return (Vec3[])CAPTURED.get(key(entityId, groupA, groupB));
    }

    public static Vec3 getGroupPosition(LivingEntity entity, String group, float partialTick) {
        List<ModelPart> path = findPath(entity, group);
        if (path == null) {
            return null;
        } else {
            float yaw = Mth.lerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
            PoseStack stack = new PoseStack();
            stack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
            stack.scale(-1.0F, -1.0F, 1.0F);
            applyRendererScale(entity, partialTick, stack);
            stack.translate(0.0F, -1.5F, 0.0F);

            for(ModelPart part : path) {
                part.translateAndRotate(stack);
            }

            Vector4f vector = (new Vector4f(0.0F, 0.0F, 0.0F, 1.0F)).mul(stack.last().pose());
            return entity.getPosition(partialTick).add((new Vec3((double)vector.x(), (double)vector.y(), (double)vector.z())).scale((double)entity.getScale()));
        }
    }

    private static java.lang.reflect.Method SCALE;

    private static void applyRendererScale(LivingEntity entity, float partialTick, PoseStack stack) {
        EntityRenderer<?> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);
        if (renderer instanceof LivingEntityRenderer living) {
            try {                                                       // GROID: their access transformer opened scale(); reflection here
                if (SCALE == null) SCALE = net.minecraftforge.fml.util.ObfuscationReflectionHelper.findMethod(LivingEntityRenderer.class, "m_7546_", LivingEntity.class, com.mojang.blaze3d.vertex.PoseStack.class, float.class);
                SCALE.invoke(living, entity, stack, partialTick);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }

    }

    public static List<ModelPart> findPath(LivingEntity entity, String group) {
        EntityRenderer<?> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);
        if (renderer instanceof LivingEntityRenderer<?, ?> living) {
            return findPath(living.getModel(), group);
        } else {
            return null;
        }
    }

    public static List<ModelPart> findPath(EntityModel<?> model, String group) {
        ModelPart root = root(model);
        if (root != null && group.indexOf(47) >= 0) {
            List<ModelPart> path = new ArrayList();
            path.add(root);
            ModelPart current = root;

            for(String name : group.split("/")) {
                if (!current.hasChild(name)) {
                    path = null;
                    break;
                }

                current = current.getChild(name);
                path.add(current);
            }

            if (path != null) {
                return path;
            }
        }

        List<ModelPart> best = new ArrayList();

        for(ModelPart candidate : candidates(model, root)) {
            List<ModelPart> path = new ArrayList();
            path.add(candidate);
            if (search(candidate, group, path) && path.size() > best.size()) {
                best = path;
            }
        }

        return best.isEmpty() ? null : best;
    }

    private static ModelPart root(EntityModel<?> model) {
        ModelPart var10000;
        if (model instanceof AnimatedModel animated) {
            var10000 = animated.root();
        } else {
            var10000 = null;
        }

        return var10000;
    }

    private static List<ModelPart> candidates(EntityModel<?> model, ModelPart root) {
        List<ModelPart> candidates = new ArrayList();
        if (root != null) {
            candidates.add(root);
        }

        for(Class<?> type = model.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for(Field field : type.getDeclaredFields()) {
                if (ModelPart.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        if (field.get(model) instanceof ModelPart part) {
                            candidates.add(part);
                        }
                    } catch (Throwable var10) {
                    }
                }
            }
        }

        return candidates;
    }

    private static boolean search(ModelPart part, String group, List<ModelPart> path) {
        Map<String, ModelPart> children = children(part);
        if (children == null) {
            return false;
        } else {
            for(Map.Entry<String, ModelPart> entry : children.entrySet()) {
                path.add((ModelPart)entry.getValue());
                if (((String)entry.getKey()).equals(group) || search((ModelPart)entry.getValue(), group, path)) {
                    return true;
                }

                path.remove(path.size() - 1);
            }

            return false;
        }
    }

    private static Map<String, ModelPart> children(ModelPart part) {
        if (!resolved) {
            resolved = true;

            for(String name : CHILDREN_FIELDS) {
                try {
                    Field field = ModelPart.class.getDeclaredField(name);
                    field.setAccessible(true);
                    childrenField = field;
                    break;
                } catch (Throwable var7) {
                }
            }
        }

        if (childrenField == null) {
            return null;
        } else {
            try {
                return (Map)childrenField.get(part);
            } catch (Throwable var6) {
                return null;
            }
        }
    }
}
