package com.groid.cinematics.gear.armor;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The apex+ bosses' armor sets. A set comes only from its boss (a chance at a random piece per kill; the Harbinger's also always
 * drops a smithing template that turns netherite armor into the set). Needs GeckoLib (the renderer); each set also needs its boss's
 * mod. Started from {@code GroidCinematics} only when GeckoLib is installed.
 */
public final class GroidArmors {
    private static final ResourceLocation WITHERITE = new ResourceLocation("cataclysm", "witherite_ingot");
    private static final ResourceLocation NETHERITE = new ResourceLocation("minecraft", "netherite_ingot");
    /** Every boss set's armor points (helmet, chestplate, leggings, boots) and toughness: the Hadean Enforcer's. */
    private static final int[] APEX = {9, 18, 14, 10};
    private static final float TOUGHNESS = 8.5F;

    public static final List<ArmorSet> SETS = List.of(
            new ArmorSet("harbinger", "cataclysm", new ResourceLocation("cataclysm", "the_harbinger"), WITHERITE, 48, APEX, TOUGHNESS, 0.15F, 0.35F, true, true),
            new ArmorSet("roaring", "roaring", new ResourceLocation("roaring", "roaring_knight"), NETHERITE, 50, APEX, TOUGHNESS, 0.2F, 0.25F, true, true),
            // the Roaring armor made over (smithing, with the template the Knight drops when it dies changed): the Kaizo Knight's
            new ArmorSet("kaizo", "roaring", new ResourceLocation("roaring", "roaring_knight"), NETHERITE, 50, APEX, TOUGHNESS, 0.2F, 0F, true, true),
            new ArmorSet("paladin", "legendary_monsters", new ResourceLocation("legendary_monsters", "posessed_paladin"), NETHERITE, 52, APEX, TOUGHNESS, 0.25F, 0.25F, true, true),
            // the Paladin's armor as Orion wore it cursed (black and red) and as the Paladin of Justice (white and gold): the same model and stats
            // and power, his other two textures; reached by the transform recipe ({@link ArmorVariantRecipe}), never dropped
            new ArmorSet("orion", "legendary_monsters", new ResourceLocation("legendary_monsters", "posessed_paladin"), NETHERITE, 52, APEX, TOUGHNESS, 0.25F, 0F, true, false),
            new ArmorSet("holy", "legendary_monsters", new ResourceLocation("legendary_monsters", "posessed_paladin"), NETHERITE, 52, APEX, TOUGHNESS, 0.25F, 0F, true, false),
            new ArmorSet("helvar", "block_factorys_bosses", new ResourceLocation("block_factorys_bosses", "underworld_knight"), NETHERITE, 55, APEX, TOUGHNESS, 0.2F, 0.2F, true, true),
            // the Fairkeepers: each serpent's own head, worn as a helm
            new ArmorSet("ouros", "dungeonnowloading", new ResourceLocation("dungeonnowloading", "fairkeeper_ouros"), NETHERITE, 45, APEX, TOUGHNESS, 0.1F, 0.3F, true, true, true),
            new ArmorSet("boros", "dungeonnowloading", new ResourceLocation("dungeonnowloading", "fairkeeper_boros"), NETHERITE, 45, APEX, TOUGHNESS, 0.1F, 0.3F, true, true, true),
            new ArmorSet("nameless", "eeeabsmobs", new ResourceLocation("eeeabsmobs", "nameless_guardian"), NETHERITE, 50, APEX, TOUGHNESS, 0.2F, 0.25F, true, true),
            new ArmorSet("realm", "eeeabsmobs", new ResourceLocation("eeeabsmobs", "realm_warden"), NETHERITE, 52, APEX, TOUGHNESS, 0.25F, 0.25F, true, true),
            // the Bone King's skull and plate (tools/gen_lux_armor.py)
            new ArmorSet("lux", "alexscaves", new ResourceLocation("alexscaves", "luxtructosaurus"), NETHERITE, 55, APEX, TOUGHNESS, 0.3F, 0.25F, true, true),
            // the Tremorzilla's own head, hide, spines and tail (tools/gen_armor.py tremor), and the same charred grey as it is in its second
            // phase (tremor_ash): the same stats and power, reached by the transform recipe, never dropped
            new ArmorSet("tremor", "alexscaves", new ResourceLocation("alexscaves", "tremorzilla"), NETHERITE, 55, APEX, TOUGHNESS, 0.3F, 0.25F, true, true),
            new ArmorSet("tremor_ash", "alexscaves", new ResourceLocation("alexscaves", "tremorzilla"), NETHERITE, 55, APEX, TOUGHNESS, 0.3F, 0F, true, false),
            // the Twisted Warden's jaws, maw, arms and legs (tools/gen_twisted_armor.py)
            new ArmorSet("twisted", "ydtwo", new ResourceLocation("ydtwo", "twisted_warden"), NETHERITE, 55, APEX, TOUGHNESS, 0.3F, 0.25F, true, true),
            // Sirok the Sandworm's head, worn as a helm (tools/gen_bfb_armor.py sandworm)
            new ArmorSet("sandworm", "block_factorys_bosses", new ResourceLocation("block_factorys_bosses", "sandworm"), NETHERITE, 45, APEX, TOUGHNESS, 0.1F, 0.3F, false, true, true),
            // Ashlord the Infernal Dragon's skull, wings, forelegs, hind legs and tail (tools/gen_bfb_armor.py dragon), and its second body,
            // burnt to the bone (dragon_bone): the same stats and power, reached by the transform recipe, never dropped
            new ArmorSet("dragon", "block_factorys_bosses", new ResourceLocation("block_factorys_bosses", "infernal_dragon"), NETHERITE, 55, APEX, TOUGHNESS, 0.3F, 0.25F, true, true),
            new ArmorSet("dragon_bone", "block_factorys_bosses", new ResourceLocation("block_factorys_bosses", "infernal_dragon"), NETHERITE, 55, APEX, TOUGHNESS, 0.3F, 0F, true, false),
            // Paimon's own hood, halo, robe, cape, wings, sleeves and legs (tools/gen_paimon_armor.py; he is ours, so it needs no other mod), and the same
            // in his second shape, the gem dust incarnate (paimon_gem, lit): its own moves, reached by the transform recipe, never dropped
            new ArmorSet("paimon", GroidCinematics.MOD_ID, GroidCinematics.id("paimon"), NETHERITE, 55, APEX, TOUGHNESS, 0.25F, 0.25F, false, true),
            new ArmorSet("paimon_gem", GroidCinematics.MOD_ID, GroidCinematics.id("paimon"), NETHERITE, 55, APEX, TOUGHNESS, 0.25F, 0F, true, false));

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GroidCinematics.MOD_ID);
    private static final Map<ArmorSet, List<RegistryObject<Item>>> PIECES = new LinkedHashMap<>();
    private static final Map<ArmorSet, RegistryObject<Item>> TEMPLATES = new LinkedHashMap<>();
    private static final float PIECE_LOOTING = 0.1F;

    private GroidArmors() {}

    public static void init(IEventBus modBus) {
        for (ArmorSet set : SETS) {
            if (!ModList.get().isLoaded(set.mod())) continue;
            List<RegistryObject<Item>> pieces = new ArrayList<>();
            for (ArmorItem.Type type : set.helmetOnly() ? new ArmorItem.Type[] {ArmorItem.Type.HELMET} : ArmorItem.Type.values())
                pieces.add(ITEMS.register(set.id() + "_" + type.getName(), () -> new GroidArmorItem(set, type, new Item.Properties().fireResistant().rarity(Rarity.EPIC))));
            PIECES.put(set, pieces);
            if (set.template()) TEMPLATES.put(set, ITEMS.register(set.id() + "_upgrade_smithing_template", () -> template(set)));
        }
        // Helvar's armor writes the souls it drinks into a ledger of the wearer's own
        if (ModList.get().isLoaded("block_factorys_bosses"))
            LEDGER = ITEMS.register("helvar_ledger", () -> new com.groid.cinematics.gear.armor.power.SoulLedger(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
        ITEMS.register(modBus);
        modBus.addListener(GroidArmors::tab);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(GroidArmors.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.gear.armor.power.Powers.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.gear.armor.power.MoveDamage.class);
        com.groid.cinematics.core.command.CineCommand.branch(com.groid.cinematics.gear.armor.power.MoveDamage::command);
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.gear.armor.client.GroidArmorRenderer::renderArm);
            com.groid.cinematics.gear.armor.power.client.PowerClient.init(modBus);
        });
    }

    /** A set's smithing template (null for a set that has none, or whose mod is absent). */
    public static Item template(String setId) {
        for (Map.Entry<ArmorSet, RegistryObject<Item>> e : TEMPLATES.entrySet()) if (e.getKey().id().equals(setId)) return e.getValue().get();
        return null;
    }

    /** Helvar's ledger (null without Block Factory's Bosses). */
    public static RegistryObject<Item> LEDGER;

    private static SmithingTemplateItem template(ArmorSet set) {
        String key = "item.groidcinematics." + set.id() + "_upgrade";
        List<ResourceLocation> base = new ArrayList<>();
        for (ArmorItem.Type type : ArmorItem.Type.values()) base.add(new ResourceLocation("item/empty_armor_slot_" + type.getName()));
        return new SmithingTemplateItem(
                Component.translatable(key + ".applies_to").withStyle(ChatFormatting.BLUE),
                Component.translatable(key + ".ingredients").withStyle(ChatFormatting.BLUE),
                Component.translatable(key).withStyle(ChatFormatting.GRAY),
                Component.translatable(key + ".base_slot"),
                Component.translatable(key + ".additions_slot"),
                base, List.of(new ResourceLocation("item/empty_slot_amethyst_shard")));
    }

    private static void tab(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() != CreativeModeTabs.COMBAT) return;
        for (ArmorSet set : PIECES.keySet()) {
            if (TEMPLATES.containsKey(set)) e.accept(TEMPLATES.get(set));
            PIECES.get(set).forEach(e::accept);
        }
        if (LEDGER != null) e.accept(LEDGER);
    }

    @SubscribeEvent
    public static void drops(LivingDropsEvent e) {
        var boss = e.getEntity();
        if (boss.level().isClientSide) return;
        ResourceLocation type = ForgeRegistries.ENTITY_TYPES.getKey(boss.getType());
        for (ArmorSet set : PIECES.keySet()) {
            if (!set.boss().equals(type) || set.pieceChance() <= 0F) continue;
            if (TEMPLATES.containsKey(set)) drop(e, new ItemStack(TEMPLATES.get(set).get()));
            var rng = boss.getRandom();
            if (rng.nextFloat() < set.pieceChance() + PIECE_LOOTING * e.getLootingLevel()) {
                List<RegistryObject<Item>> pieces = PIECES.get(set);
                drop(e, new ItemStack(pieces.get(rng.nextInt(pieces.size())).get()));
            }
        }
    }

    private static void drop(LivingDropsEvent e, ItemStack stack) {
        var b = e.getEntity();
        e.getDrops().add(new ItemEntity(b.level(), b.getX(), b.getY() + 0.5, b.getZ(), stack));
    }
}
