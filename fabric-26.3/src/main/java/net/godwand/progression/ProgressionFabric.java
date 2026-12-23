package net.godwand.progression;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.Item;

import java.util.List;

public final class ProgressionFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        for (Skills.Skill skill : Skills.ALL)
            { var key = ResourceKey.create(Registries.ITEM, Progression.id("card_" + skill.id())); FabricShared.putCard(skill.id(), Registry.register(BuiltInRegistries.ITEM, key, new SkillCardItem(skill, new Item.Properties().setId(key)))); }
        var config = FabricShared.config(FabricLoader.getInstance().getConfigDir());
        List<String> start = FabricShared.startingSkills(config);
        boolean scroll = FabricShared.scrollCasts(config);
        Progression.startingSkills = () -> start;
        Progression.scrollCasts = () -> scroll;
        Progression.hasAdvancement = (player, id) -> {
            AdvancementHolder advancement = player.level().getServer().getAdvancements().get(id);
            return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
        };
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("godwand", "godwand_tab")))
                .register(e -> Progression.CARDS.values().forEach(c -> e.accept(c.get())));
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            String id = key.identifier().toString();
            for (CardRule rule : FabricShared.RULES) if (rule.pattern().matches(id)) table.withPool(FabricShared.pool(rule));
        });
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new Drops());
        ServerLivingEntityEvents.AFTER_DEATH.register(BossDrops::onDeath);
        ServerPlayerEvents.COPY_FROM.register((from, to, alive) -> Progression.copy(from, to));
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, env) -> ProgressCommands.register(dispatcher));
        SkillGateBridge.install();
    }

    private static final class Drops extends BossDrops implements IdentifiableResourceReloadListener {
        @Override
        public Identifier getFabricId() { return Progression.id("boss_drops"); }
    }
}
