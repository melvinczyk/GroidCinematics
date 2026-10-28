package com.groid.cinematics.gear.armor;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

/**
 * The Possessed Paladin's armor changes its colours: one piece alone in the crafting grid becomes the same piece of the next look
 * (Possessed Paladin, then Orion's, then the Paladin of Justice's, then round again); the Tremorzilla's turns charred and back; Paimon's turns to gem dust and back.
 * Enchantments, damage and the rest of the piece's data go with it.
 */
public final class ArmorVariantRecipe extends CustomRecipe {
    /** Each set's looks, in the order the recipe turns them. */
    private static final List<List<String>> LOOKS = List.of(List.of("paladin", "orion", "holy"), List.of("tremor", "tremor_ash"), List.of("dragon", "dragon_bone"), List.of("paimon", "paimon_gem"));

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, GroidCinematics.MOD_ID);
    public static final RegistryObject<RecipeSerializer<ArmorVariantRecipe>> SERIALIZER =
            SERIALIZERS.register("armor_variant", () -> new SimpleCraftingRecipeSerializer<>(ArmorVariantRecipe::new));

    public ArmorVariantRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    public static void init(IEventBus bus) {
        SERIALIZERS.register(bus);
    }

    private static ItemStack next(CraftingContainer grid) {
        if (!ModList.get().isLoaded("geckolib")) return ItemStack.EMPTY;
        ItemStack only = ItemStack.EMPTY;
        for (int i = 0; i < grid.getContainerSize(); i++) {
            ItemStack s = grid.getItem(i);
            if (s.isEmpty()) continue;
            if (!only.isEmpty()) return ItemStack.EMPTY;
            only = s;
        }
        if (!(only.getItem() instanceof GroidArmorItem armor)) return ItemStack.EMPTY;
        List<String> looks = LOOKS.stream().filter(l -> l.contains(armor.set().id())).findFirst().orElse(null);
        if (looks == null) return ItemStack.EMPTY;
        int at = looks.indexOf(armor.set().id());
        ArmorItem.Type type = armor.getType();
        var item = ForgeRegistries.ITEMS.getValue(GroidCinematics.id(looks.get((at + 1) % looks.size()) + "_" + type.getName()));
        if (item == null || item == net.minecraft.world.item.Items.AIR) return ItemStack.EMPTY;
        ItemStack out = new ItemStack(item);
        if (only.hasTag()) out.setTag(only.getTag().copy());
        return out;
    }

    @Override
    public boolean matches(CraftingContainer grid, Level level) {
        return !next(grid).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingContainer grid, RegistryAccess access) {
        return next(grid);
    }

    @Override
    public boolean canCraftInDimensions(int w, int h) {
        return w * h >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER.get();
    }
}
