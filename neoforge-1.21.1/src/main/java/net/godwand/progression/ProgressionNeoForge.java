package net.godwand.progression;

import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;

@Mod(Progression.MOD_ID)
public final class ProgressionNeoForge {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Progression.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Progression.MOD_ID);
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.ConfigValue<List<? extends String>> START = BUILDER
            .comment("Skills every player has without a card. Skill ids: " + Skills.ALL.stream().map(Skills.Skill::id).toList())
            .defineListAllowEmpty("startingSkills", () -> Skills.DEFAULT_START, () -> "stone_cannon", Skills::isId);
    private static final ModConfigSpec.BooleanValue SCROLL = BUILDER
            .comment("true: a player who has not learned a skill can still cast it once per card in their inventory (the card is spent on the cast)")
            .define("scrollCasts", false);
    private static final ModConfigSpec SPEC = BUILDER.build();

    static {
        for (Skills.Skill skill : Skills.ALL)
            Progression.CARDS.put(skill.id(), ITEMS.register("card_" + skill.id(), () -> new SkillCardItem(skill, new Item.Properties())));
        LOOT.register("add_card", () -> CardLootModifier.CODEC);
    }

    public ProgressionNeoForge(ModContainer container, IEventBus modBus) {
        ITEMS.register(modBus);
        LOOT.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey().location().toString().equals("godwand:godwand_tab")) Progression.CARDS.values().forEach(c -> e.accept(c.get()));
        });
        container.registerConfig(ModConfig.Type.SERVER, SPEC);
        Progression.startingSkills = START::get;
        Progression.scrollCasts = SCROLL::get;
        Progression.store = new PersistentStore();
        Progression.hasAdvancement = (player, id) -> {
            AdvancementHolder advancement = player.server.getAdvancements().get(id);
            return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
        };
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent e) -> e.addListener(new BossDrops()));
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> ProgressCommands.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.Clone e) -> Progression.copy(e.getOriginal(), e.getEntity()));
        NeoForge.EVENT_BUS.addListener((LivingDeathEvent e) -> BossDrops.onDeath(e.getEntity(), e.getSource()));
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent e) -> {
            if (e.getItemStack().getItem() instanceof SkillCardItem card) e.getToolTip().addAll(Progression.tooltip(card.skill));
        });
        SkillGateBridge.install();
    }
}
