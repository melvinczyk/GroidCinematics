package com.groid.cinematics.gear.armor;

import com.google.gson.JsonObject;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.Map;

/**
 * The apex boss armors are one armor in different clothes (the same stats, other moves and look), so a piece of one can be made over into
 * the same piece of another at the smithing table: the other set's template, the piece, and a Godforged Pearl. Everything on the piece goes
 * with it (enchantments, gems, affixes, its name, its wear). The mythic sets (the Harbinger's, the Roaring Knight's and the Kaizo Knight's)
 * are left out of it both ways.
 */
public final class ApexSwapRecipe implements SmithingRecipe {
    /** The apex sets, whose pieces can be made over. */
    private static final List<String> APEX = List.of("paladin", "orion", "holy", "helvar", "ouros", "boros", "nameless", "realm", "lux", "tremor", "tremor_ash", "twisted", "sandworm", "dragon", "dragon_bone", "paimon", "paimon_gem", "enforcer");
    /** The set each template turns a piece into: ours (by set), and the Hadean Enforcer's own. */
    private static final Map<ResourceLocation, String> TEMPLATES = Map.of(
            new ResourceLocation("hadean_breathe", "flamed_upgrade_smithing_template"), "enforcer");
    private static final ResourceLocation PEARL = new ResourceLocation("apotheosis", "mythic_material");

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, GroidCinematics.MOD_ID);
    public static final RegistryObject<RecipeSerializer<ApexSwapRecipe>> SERIALIZER = SERIALIZERS.register("apex_swap", Serializer::new);

    private final ResourceLocation id;

    public ApexSwapRecipe(ResourceLocation id) {
        this.id = id;
    }

    public static void init(IEventBus bus) {
        SERIALIZERS.register(bus);
    }

    /** The set a template turns pieces into, or null. */
    private static String target(ItemStack template) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(template.getItem());
        if (key == null) return null;
        String foreign = TEMPLATES.get(key);
        if (foreign != null) return foreign;
        if (!key.getNamespace().equals(GroidCinematics.MOD_ID) || !key.getPath().endsWith("_upgrade_smithing_template")) return null;
        String set = key.getPath().substring(0, key.getPath().length() - "_upgrade_smithing_template".length());
        return APEX.contains(set) ? set : null;
    }

    /** The apex set a piece belongs to, or null. */
    private static String setOf(ItemStack stack) {
        if (stack.getItem() instanceof GroidArmorItem g) return APEX.contains(g.set().id()) ? g.set().id() : null;
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return key != null && key.getNamespace().equals("hadean_breathe") && key.getPath().startsWith("enforcer_") && stack.getItem() instanceof ArmorItem ? "enforcer" : null;
    }

    private static Item piece(String set, ArmorItem.Type type) {
        ResourceLocation key = set.equals("enforcer")
                ? new ResourceLocation("hadean_breathe", type == ArmorItem.Type.HELMET ? "enforcer_hood" : "enforcer_" + type.getName())
                : GroidCinematics.id(set + "_" + type.getName());
        Item item = ForgeRegistries.ITEMS.getValue(key);
        return item == null || item == Items.AIR ? null : item;
    }

    private static ItemStack made(Container c) {
        ItemStack template = c.getItem(0), base = c.getItem(1), addition = c.getItem(2);
        String to = target(template), from = setOf(base);
        if (to == null || from == null || to.equals(from) || !(base.getItem() instanceof ArmorItem armor)) return ItemStack.EMPTY;
        if (!ForgeRegistries.ITEMS.getKey(addition.getItem()).equals(PEARL) || !ModList.get().isLoaded("geckolib")) return ItemStack.EMPTY;
        Item item = piece(to, armor.getType());
        if (item == null) return ItemStack.EMPTY;
        ItemStack out = new ItemStack(item);
        if (base.hasTag()) out.setTag(base.getTag().copy());
        // wear is carried as the same share of the piece's life (the sets' durabilities differ)
        if (base.isDamaged() && out.getMaxDamage() > 0)
            out.setDamageValue(Math.min(out.getMaxDamage() - 1, Math.round(out.getMaxDamage() * (base.getDamageValue() / (float) base.getMaxDamage()))));
        return out;
    }

    @Override
    public boolean matches(Container c, Level level) {
        return !made(c).isEmpty();
    }

    @Override
    public ItemStack assemble(Container c, RegistryAccess access) {
        return made(c);
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return target(stack) != null;
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return setOf(stack) != null;
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return PEARL.equals(key);
    }

    @Override
    public boolean isIncomplete() {
        return false;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER.get();
    }

    private static final class Serializer implements RecipeSerializer<ApexSwapRecipe> {
        @Override
        public ApexSwapRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new ApexSwapRecipe(id);
        }

        @Override
        public ApexSwapRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new ApexSwapRecipe(id);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, ApexSwapRecipe recipe) {}
    }
}
