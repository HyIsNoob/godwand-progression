package net.godwand.progression;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

/** Fabric has no global loot modifiers: the same rule files become an extra pool on each matching table. */
final class FabricShared {
    private FabricShared() {}

    /** The bundled rule files, read once. shortcut: datapacks cannot change chest rules on Fabric; read them from the resource manager if packs ask for it. */
    static final List<CardRule> RULES = load();

    private static List<CardRule> load() {
        List<CardRule> out = new ArrayList<>();
        try {
            JsonObject list = read("/data/neoforge/loot_modifiers/global_loot_modifiers.json");
            for (var entry : list.getAsJsonArray("entries")) {
                String path = entry.getAsString().substring(entry.getAsString().indexOf(':') + 1);
                JsonObject rule = read("/data/godwand_progression/loot_modifiers/" + path + ".json");
                out.add(CardRule.FIELDS.codec().parse(JsonOps.INSTANCE, rule).result().orElseThrow(() -> new IllegalStateException("bad rule " + path)));
            }
        } catch (IOException | RuntimeException e) {
            Progression.LOG.error("Could not read the chest card rules; chests will not drop cards", e);
        }
        return List.copyOf(out);
    }

    private static JsonObject read(String path) throws IOException {
        try (InputStream in = FabricShared.class.getResourceAsStream(path)) {
            if (in == null) throw new IOException("missing " + path);
            try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) { return JsonParser.parseReader(r).getAsJsonObject(); }
        }
    }

    /** One roll (the pool default) at the rule's chance, one card picked evenly: the same odds as the loot modifier on NeoForge. */
    static LootPool.Builder pool(CardRule rule) {
        LootPool.Builder pool = LootPool.lootPool().when(LootItemRandomChanceCondition.randomChance(rule.chance()));
        for (String id : rule.cards()) {
            var card = Progression.CARDS.get(id);
            if (card != null) pool.add(LootItem.lootTableItem(card.get()));
        }
        return pool;
    }

    /** config/godwand_progression.properties: startingSkills=spatial_path,stone_cannon */
    static List<String> startingSkills(Path configDir) {
        Path file = configDir.resolve("godwand_progression.properties");
        Properties p = new Properties();
        try {
            if (Files.exists(file)) try (Reader r = Files.newBufferedReader(file)) { p.load(r); }
            else try (Writer w = Files.newBufferedWriter(file)) {
                p.setProperty("startingSkills", String.join(",", Skills.DEFAULT_START));
                p.store(w, "Skills every player has without a card. Skill ids: " + Skills.ALL.stream().map(Skills.Skill::id).toList());
            }
        } catch (IOException e) {
            Progression.LOG.error("Could not read {}; using the default starting skills", file, e);
        }
        String raw = p.getProperty("startingSkills", String.join(",", Skills.DEFAULT_START));
        return Arrays.stream(raw.split(",")).map(String::trim).filter(Skills::isId).toList();
    }

    static void putCard(String id, Item item) { Progression.CARDS.put(id, () -> item); }
}
