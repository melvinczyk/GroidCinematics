package com.groid.cinematics.added.beast;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: what a beast pays (docs/proposals/ENDGAME_REWARDS.md sections 8 to 11). The table is {@code data/groidcinematics/beast_loot.json}, keyed by entity id:
 * <ul>
 * <li><b>Every kill</b> by a player pays the beast's <b>element gem</b> (an Apotheosis gem of the Fallen fork's {@code element/<name>}; purity by a roll, a
 * calamity's unique gem instead) and, for a calamity, its <b>smithing template</b>, always (as a boss's does). A lesser beast pays no gem.</li>
 * <li>A <b>part</b> drops only when it is broken (the rupture meter, {@link BeastParts#fillRupture}), to the player who broke it: one {@code beast_part} item
 * naming the beast and the part. Never on a plain kill.</li>
 * </ul>
 * Gems are built from the tags 7.3.5 reads ({@code gem}, {@code affix_data.rarity}) and skipped when Apotheosis is not installed.
 */
public final class BeastLoot {
    private BeastLoot() {}

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GroidCinematics.MOD_ID);
    public static final RegistryObject<Item> PART = ITEMS.register("beast_part", () -> new PartItem(new Item.Properties().rarity(Rarity.RARE)));
    /** The upgrade fuel of the Artifact rungs and above: a part ground at a grindstone (see {@link #grind}). */
    public static final RegistryObject<Item> ESSENCE = ITEMS.register("beast_essence", () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
    private static final Map<String, RegistryObject<Item>> TEMPLATES = new LinkedHashMap<>();
    private static final Map<ResourceLocation, Entry> TABLE = new LinkedHashMap<>();
    private static final String[] RARITY = {"epic", "mythic", "ancient"};
    private static final float[] PURITY = {0.60F, 0.30F, 0.10F};   // placeholder odds, epic / mythic / ancient

    /** cls: lesser, beast or calamity. gem: an element name, or (calamity) a unique gem id. template: a calamity's template id, else null. */
    record Entry(String cls, String element, String gem, String template) {}

    public static void init(IEventBus modBus) {
        try (InputStream in = BeastLoot.class.getResourceAsStream("/data/groidcinematics/beast_loot.json")) {
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (var e : root.getAsJsonObject("beasts").entrySet()) {
                JsonObject o = e.getValue().getAsJsonObject();
                String t = o.has("template") ? o.get("template").getAsString() : null;
                TABLE.put(new ResourceLocation(GroidCinematics.MOD_ID, e.getKey()),
                        new Entry(o.get("class").getAsString(), o.has("element") ? o.get("element").getAsString() : null, o.has("gem") ? o.get("gem").getAsString() : null, t));
                if (t != null && !TEMPLATES.containsKey(t)) TEMPLATES.put(t, ITEMS.register(t + "_upgrade_smithing_template", () -> template(t)));
            }
        } catch (Exception ex) {
            GroidCinematics.LOG.error("beast_loot.json unreadable: no beast drops", ex);
        }
        ITEMS.register(modBus);
        modBus.addListener(BeastLoot::tab);
        MinecraftForge.EVENT_BUS.register(BeastLoot.class);
        MinecraftForge.EVENT_BUS.register(BeastAddon.class);
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) { modBus.addListener(AddonClient::layers); MinecraftForge.EVENT_BUS.addListener(AddonClient::tick); }
    }

    private static SmithingTemplateItem template(String id) {
        String key = "item.groidcinematics." + id + "_upgrade";
        List<ResourceLocation> base = new ArrayList<>();
        for (ArmorItem.Type type : ArmorItem.Type.values()) base.add(new ResourceLocation("item/empty_armor_slot_" + type.getName()));
        return new SmithingTemplateItem(
                Component.translatable("item.groidcinematics.calamity_upgrade.applies_to").withStyle(ChatFormatting.BLUE),
                Component.translatable("item.groidcinematics.calamity_upgrade.ingredients").withStyle(ChatFormatting.BLUE),
                Component.translatable(key).withStyle(ChatFormatting.GRAY),
                Component.translatable("item.groidcinematics.calamity_upgrade.base_slot"),
                Component.translatable("item.groidcinematics.calamity_upgrade.additions_slot"),
                base, List.of(new ResourceLocation("item/empty_slot_amethyst_shard")));
    }

    private static void tab(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() != CreativeModeTabs.INGREDIENTS) return;
        TEMPLATES.values().forEach(e::accept);
        e.accept(ESSENCE);
    }

    /** Dev: {@code /groid beastpart break <part>} breaks that part of the nearest beast (16 blocks) as the caller; {@code parts} lists them. */
    public static void command(com.mojang.brigadier.builder.LiteralArgumentBuilder<net.minecraft.commands.CommandSourceStack> root) {
        var arg = net.minecraft.commands.Commands.argument("part", com.mojang.brigadier.arguments.StringArgumentType.word());
        root.then(net.minecraft.commands.Commands.literal("beastpart")
                .then(net.minecraft.commands.Commands.literal("parts").executes(c -> run(c.getSource(), null)))
                .then(net.minecraft.commands.Commands.literal("audit").executes(c -> {
                    for (String l : audit()) GroidCinematics.LOG.info("[loot] {}", l);
                    return 1;
                }))
                .then(net.minecraft.commands.Commands.literal("hit").then(net.minecraft.commands.Commands.argument("part", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .then(net.minecraft.commands.Commands.argument("amount", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(1)).executes(c -> hit(c.getSource(),
                                c.getArgument("part", String.class), c.getArgument("amount", Float.class))))))
                .then(net.minecraft.commands.Commands.literal("boxwound").executes(c -> boxWound(c.getSource())))
                .then(net.minecraft.commands.Commands.literal("selftest").executes(c -> selftest(c.getSource())))
                .then(net.minecraft.commands.Commands.literal("break").then(arg.executes(c -> run(c.getSource(), c.getArgument("part", String.class))))));
    }

    /** Dev: spawn every table entry beside the caller, break every part, count the part items the caller got, discard it. Logs one line each. */
    private static int selftest(net.minecraft.commands.CommandSourceStack src) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ServerLevel level = p.serverLevel();
        for (ResourceLocation id : TABLE.keySet()) {
            var type = ForgeRegistries.ENTITY_TYPES.getValue(id);
            Entity en = type == null ? null : type.create(level);
            if (!(en instanceof Mob m)) {
                GroidCinematics.LOG.info("[loot] {} NOT A MOB", id.getPath());
                continue;
            }
            m.moveTo(p.getX() + 3, p.getY(), p.getZ(), 0, 0);
            level.addFreshEntity(m);
            BeastParts bp = BeastParts.get(m);
            if (bp == null) {   // a beast with boxes of its own (the Royals' six, the Kraken's five, Gumborah's eight): wound each past its pool
                p.getInventory().clearContent();
                int made = woundAll(m, p);
                if (made >= 0) {
                    int got = count(p), want = want(id, made);
                    String ess = essenceCheck(p);
                    GroidCinematics.LOG.info("[loot] {} [{}] parts={} broke={} dropped={} expected={}{}{}", id.getPath(), TABLE.get(id).cls(), made, made, got, want, ess, got != want ? "  MISMATCH" : "");
                    p.getInventory().clearContent();
                    m.discard();
                    continue;
                }
            }
            p.getInventory().clearContent();
            int specs = bp == null ? 0 : bp.size(), before = 0, done = 0;
            for (int i = 0; i < specs; i++) if (bp.devBreak(bp.spec(i).name(), p) == null) done++;
            int got = count(p) - before, want = want(id, done);
            String ess = essenceCheck(p);
            GroidCinematics.LOG.info("[loot] {} [{}] parts={} broke={} dropped={} expected={}{}{}{}", id.getPath(), TABLE.get(id).cls(), specs, done, got, want, ess, specs == 0 ? "  NO PART SYSTEM" : "", got != want ? "  MISMATCH" : "");
            m.discard();
        }
        p.getInventory().clearContent();
        return 1;
    }

    /** Dev: wound every box of the nearest Kraken, Gumborah, King or Queen (64 blocks) past its pool; says its speed and the cut on its blows. */
    private static int boxWound(net.minecraft.commands.CommandSourceStack src) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        Mob best = null;
        for (Mob m : p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(64),
                x -> x instanceof com.groid.cinematics.added.antarchy.entity.kraken.KrakenEntity || x instanceof com.groid.cinematics.added.kotm.gumborah.KingGumborahEntity))
            if (best == null || m.distanceToSqr(p) < best.distanceToSqr(p)) best = m;
        if (best == null) {
            src.sendFailure(Component.literal("[boxwound] no Kraken or Gumborah within 64"));
            return 0;
        }
        double before = best.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        int n = woundAll(best, p);
        MultipartWounds w = best instanceof com.groid.cinematics.added.antarchy.entity.kraken.KrakenEntity k ? k.groid$wounds()
                : ((com.groid.cinematics.added.kotm.gumborah.KingGumborahEntity) best).groid$wounds();
        Mob b = best;
        src.sendSuccess(() -> Component.literal("[boxwound] broke " + n + " speed " + before + " (applies next tick) blowCut " + w.blowCut()), false);
        GroidCinematics.LOG.info("[boxwound] {} broke={} speedBefore={} blowCut={}", b.getType().getDescriptionId(), n, before, w.blowCut());
        return 1;
    }

    /** What a beast should drop when every part is broken: a calamity its signature parts, any other every part. */
    private static int want(ResourceLocation id, int broke) {
        return TABLE.get(id).cls().equals("calamity") ? CalamityParts.count(id.getPath()) : broke;
    }

    /** Dev: hit the named zone of the nearest beast as the caller, as a player's blow, and say what it did (its health, and whether it broke). */
    private static int hit(net.minecraft.commands.CommandSourceStack src, String part, float amount) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        Mob best = null;
        for (Mob m : p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(32), BeastParts::isBeast))
            if (best == null || m.distanceToSqr(p) < best.distanceToSqr(p)) best = m;
        BeastParts bp = best == null ? null : BeastParts.get(best);
        if (bp == null) {
            src.sendFailure(Component.literal("[beastpart] no beast within 32 blocks"));
            return 0;
        }
        for (var pe : bp.parts()) {
            BeastPart z = (BeastPart) pe;
            if (!z.spec.name().equals(part)) continue;
            float before = best.getHealth();
            boolean landed = z.hurt(p.damageSources().playerAttack(p), amount);
            Mob b = best;
            src.sendSuccess(() -> Component.literal("[beastpart] landed=" + landed + " hp " + before + " -> " + b.getHealth() + (bp.broken(z.spec) ? " BROKEN" : "")), false);
            return 1;
        }
        src.sendFailure(Component.literal("[beastpart] no zone " + part));
        return 0;
    }

    /** Dev: breaks every box of a beast that keeps its own wound system, as the caller; the number of boxes that broke, or -1 if it has none. */
    private static int woundAll(Mob m, ServerPlayer p) {
        m.setLastHurtByMob(p);
        int n = 0;
        if (m instanceof com.groid.cinematics.added.antarchy.entity.royal.RoyalBossEntity r) {
            var w = r.groid$wounds();
            for (int i = 1; i < com.groid.cinematics.added.antarchy.entity.royal.RoyalWounds.N; i++) {
                w.hit(i, 1e6F);
                if (w.headBroken(i)) n++;
            }
            return n;
        }
        MultipartWounds w = m instanceof com.groid.cinematics.added.antarchy.entity.kraken.KrakenEntity k ? k.groid$wounds()
                : m instanceof com.groid.cinematics.added.kotm.gumborah.KingGumborahEntity g ? g.groid$wounds() : null;
        if (w == null) return -1;
        for (int i = 0; i < w.size(); i++) if (w.hit(i, 1e6F)) n++;
        return n;
    }

    /** Dev: the essence the breaks paid against what the parts are worth, and that every part grinds to essence. */
    private static String essenceCheck(ServerPlayer p) {
        int paid = 0, worth = 0, zero = 0;
        for (ItemStack s : p.getInventory().items) {
            if (s.is(ESSENCE.get())) paid += s.getCount();
            else if (s.is(PART.get())) {
                int e = essence(s);
                worth += e;
                if (e <= 0) zero++;
            }
        }
        return " essence=" + paid + "/" + worth + (paid != worth ? "  ESSENCE MISMATCH" : "") + (zero > 0 ? "  " + zero + " PARTS GRIND TO 0" : "");
    }

    private static int count(ServerPlayer p) {
        int n = 0;
        for (ItemStack s : p.getInventory().items) if (s.getItem() == PART.get()) n += s.getCount();
        return n;
    }

    private static int run(net.minecraft.commands.CommandSourceStack src, String part) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        Mob best = null;
        for (Mob m : p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(16), BeastParts::isBeast))
            if (best == null || m.distanceToSqr(p) < best.distanceToSqr(p)) best = m;
        BeastParts bp = best == null ? null : BeastParts.get(best);
        if (bp == null) {
            src.sendFailure(Component.literal("[beastpart] no beast within 16 blocks"));
            return 0;
        }
        String r = bp.devBreak(part == null ? "?" : part, p);
        src.sendSuccess(() -> Component.literal("[beastpart] " + (r == null ? "broken" : r)), false);
        return r == null ? 1 : 0;
    }

    // ------------------------------------------------------------------------------------------------------------------------ parts

    /** A part broke (server): it drops into the breaker's hands. No part for an unknown beast, or a break no player made. */
    public static void partBroken(Mob mob, BeastParts.Spec spec, Entity by) {
        String part = spec.name();
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (!(by instanceof ServerPlayer player) || id == null || !TABLE.containsKey(id)) return;
        CalamityParts.Sig sig = CalamityParts.of(id.getPath(), part);
        if (TABLE.get(id).cls().equals("calamity") && sig == null) return;   // a calamity pays only its own signature parts (CalamityParts)
        ItemStack s = new ItemStack(PART.get());
        CompoundTag t = s.getOrCreateTag();
        t.putString("beast", id.toString());
        t.putString("part", part);
        t.putString("class", TABLE.get(id).cls());
        if (sig != null) t.putString("title", sig.title());
        t.putString("bones", String.join(",", spec.bones()));   // the icon is these bones of the beast's own model (PartRenderer)
        ItemHandlerHelper.giveItemToPlayer(player, s);
        ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(ESSENCE.get(), essence(s)));   // a break also pays essence: the part itself is still the player's, to wear or grind
        player.displayClientMessage(Component.translatable("beast_part.broke", PartItem.name(s)).withStyle(ChatFormatting.GOLD), true);
    }

    /** The part item: one item, named from its tags ("Zinogre Left Foreleg"). */
    public static final class PartItem extends Item {
        public PartItem(Properties p) {
            super(p);
        }

        /** The grindstone takes only gear unless an item says it may go in: a part does, to grind into essence (grind). */
        @Override
        public boolean canGrindstoneRepair(ItemStack stack) {
            return true;
        }

        @Override
        public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> c) {
            c.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
                private PartRenderer renderer;

                @Override
                public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    if (this.renderer == null) this.renderer = new PartRenderer();
                    return this.renderer;
                }
            });
        }

        static Component name(ItemStack s) {
            CompoundTag t = s.getTag();
            if (t == null || !t.contains("beast")) return Component.translatable("item.groidcinematics.beast_part");
            ResourceLocation id = new ResourceLocation(t.getString("beast"));
            var type = ForgeRegistries.ENTITY_TYPES.getValue(id);
            Component beast = type == null ? Component.literal(id.getPath()) : type.getDescription();
            String part = t.contains("title") ? t.getString("title") : t.getString("part").replace('_', ' ');
            return Component.translatable("item.groidcinematics.beast_part.named", beast, Component.literal(capitalize(part)));
        }

        private static String capitalize(String s) {
            StringBuilder b = new StringBuilder();
            for (String w : s.split(" ")) if (!w.isEmpty()) b.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1)).append(' ');
            return b.toString().trim();
        }

        @Override
        public Component getName(ItemStack s) {
            return name(s);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------------ essence

    /** Essence by part kind (owner 2026-11-29, placeholders): a head or the body 2, a leg, wing or tail 1. */
    static int kindEssence(Hunt.Kind k) {
        return k == Hunt.Kind.HEAD || k == Hunt.Kind.BODY ? 2 : 1;
    }

    /** By the beast's class: a calamity's parts and kill are worth three times a beast's. */
    static int classMult(String cls) {
        return cls.equals("calamity") ? 3 : 1;
    }

    /** Essence every kill pays, broken parts or not: a lesser beast 1, a beast 2, a calamity 6. Breaking parts pays far more (docs/ENDGAME.md). */
    static int killEssence(String cls) {
        return switch (cls) {
            case "calamity" -> 6;
            case "beast" -> 2;
            default -> 1;
        };
    }

    /** Essence a part is worth: on its break, and again if it is ground at a grindstone instead of worn. */
    static int essence(ItemStack part) {
        CompoundTag t = part.getTag();
        if (t == null) return part.getCount();
        return kindEssence(Hunt.kind(t.getString("part"))) * classMult(t.getString("class")) * part.getCount();
    }

    /** A grindstone with only a beast part in it gives essence. */
    @SubscribeEvent
    public static void grind(net.minecraftforge.event.GrindstoneEvent.OnPlaceItem e) {
        ItemStack top = e.getTopItem(), bottom = e.getBottomItem();
        ItemStack part = top.is(PART.get()) ? top : bottom.is(PART.get()) ? bottom : ItemStack.EMPTY;
        ItemStack other = part == top ? bottom : top;
        if (part.isEmpty() || !other.isEmpty()) return;
        e.setOutput(new ItemStack(ESSENCE.get(), essence(part)));
        e.setXp(0);
    }

    // ------------------------------------------------------------------------------------------------------------------------ kills

    @SubscribeEvent
    public static void drops(LivingDropsEvent e) {
        var mob = e.getEntity();
        if (mob.level().isClientSide || !(e.getSource().getEntity() instanceof Player)) return;
        Entry en = TABLE.get(ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()));
        if (en == null) return;
        for (ItemStack st : kill(en, mob.getRandom())) drop(e, st);
    }

    /** What a kill pays: its essence, its template, its element gem (a beast) or unique gem (a calamity), a calamity's Prime gem. */
    static List<ItemStack> kill(Entry en, RandomSource rnd) {
        List<ItemStack> out = new ArrayList<>();
        out.add(new ItemStack(ESSENCE.get(), killEssence(en.cls())));             // every kill pays essence; broken parts pay more
        if (en.template() != null) out.add(new ItemStack(TEMPLATES.get(en.template()).get()));
        if (en.gem() != null && !en.cls().equals("lesser")) {
            String id = en.cls().equals("calamity") ? "fallen_gems_affixes:" + en.gem() : "fallen_gems_affixes:element/" + en.gem();
            ItemStack gem = gem(id, rnd);
            if (!gem.isEmpty()) out.add(gem);
        }
        if (en.cls().equals("calamity") && en.element() != null) {   // the Prime gem: its element, top purity
            ItemStack prime = gem("fallen_gems_affixes:" + (en.element().equals("holy") ? "compat/spell_holy" : "element/" + en.element()), rnd, 2);
            if (!prime.isEmpty()) out.add(prime);
        }
        return out;
    }

    /** Dev: every table entry with what a kill pays, and whether its entity exists. */
    static List<String> audit() {
        List<String> r = new ArrayList<>();
        for (var e : TABLE.entrySet()) {
            Entry en = e.getValue();
            List<String> got = new ArrayList<>();
            if (en.template() != null) got.add("template:" + en.template());
            if (en.gem() != null && !en.cls().equals("lesser")) got.add("gem:" + (en.cls().equals("calamity") ? en.gem() : "element/" + en.gem()));
            if (en.cls().equals("calamity") && en.element() != null) got.add("prime:" + en.element());
            r.add(e.getKey().getPath() + " [" + en.cls() + "] " + (ForgeRegistries.ENTITY_TYPES.containsKey(e.getKey()) ? "" : "NO ENTITY ") + got);
        }
        return r;
    }

    /** An Unquiet orb's bonus (docs/delve/MEMORY_HALL.md): one beast's element gem, the element drawn from the beasts in the table, purity rolled as a kill's. Empty without Apotheosis. */
    public static ItemStack bonusGem(RandomSource rnd) {
        List<String> els = new java.util.ArrayList<>();
        for (Entry en : TABLE.values()) if (en.cls().equals("beast") && en.gem() != null && !els.contains(en.gem())) els.add(en.gem());
        if (els.isEmpty()) return ItemStack.EMPTY;
        return gem("fallen_gems_affixes:element/" + els.get(rnd.nextInt(els.size())), rnd);
    }

    /** An Apotheosis gem (empty without Apotheosis), its purity rolled. */
    static ItemStack gem(String gemId, RandomSource rnd) {
        return gem(gemId, rnd, -1);
    }

    /** purity: 0 to 2 forces it, -1 rolls it. */
    static ItemStack gem(String gemId, RandomSource rnd, int purity) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("apotheosis", "gem"));
        if (item == null || item == net.minecraft.world.item.Items.AIR) return ItemStack.EMPTY;
        float r = rnd.nextFloat();
        int i = purity >= 0 ? purity : r < PURITY[0] ? 0 : r < PURITY[0] + PURITY[1] ? 1 : 2;
        ItemStack s = new ItemStack(item);
        s.getOrCreateTag().putString("gem", gemId);
        CompoundTag af = new CompoundTag();
        af.putString("rarity", "apotheosis:" + RARITY[i]);
        s.getOrCreateTag().put("affix_data", af);
        return s;
    }

    private static void drop(LivingDropsEvent e, ItemStack stack) {
        var b = e.getEntity();
        e.getDrops().add(new ItemEntity(b.level(), b.getX(), b.getY() + 0.5, b.getZ(), stack));
    }
}
