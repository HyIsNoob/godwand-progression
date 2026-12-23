package net.godwand.progression;

import com.mojang.serialization.Codec;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

@Mod(Progression.MOD_ID)
public final class ProgressionForge {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Progression.MOD_ID);
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Progression.MOD_ID);
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> START = BUILDER
            .comment("Skills every player has without a card. Skill ids: " + Skills.ALL.stream().map(Skills.Skill::id).toList())
            .defineListAllowEmpty(List.of("startingSkills"), () -> Skills.DEFAULT_START, Skills::isId);
    private static final ForgeConfigSpec.BooleanValue SCROLL = BUILDER
            .comment("true: a player who has not learned a skill can still cast it once per card in their inventory (the card is spent on the cast)")
            .define("scrollCasts", false);
    private static final ForgeConfigSpec SPEC = BUILDER.build();

    static {
        for (Skills.Skill skill : Skills.ALL)
            Progression.CARDS.put(skill.id(), ITEMS.register("card_" + skill.id(), () -> new SkillCardItem(skill, new Item.Properties())));
        LOOT.register("add_card", CardLootModifier.CODEC);
    }

    public ProgressionForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modBus);
        LOOT.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey().location().toString().equals("godwand:godwand_tab")) Progression.CARDS.values().forEach(c -> e.accept(c.get()));
        });
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SPEC, "godwand_progression-server.toml");
        Progression.startingSkills = START::get;
        Progression.scrollCasts = SCROLL::get;
        Progression.store = new PersistentStore();
        Progression.hasAdvancement = (player, id) -> {
            Advancement advancement = player.server.getAdvancements().getAdvancement(id);
            return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
        };
        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent e) -> e.addListener(new BossDrops()));
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> ProgressCommands.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.Clone e) -> Progression.copy(e.getOriginal(), e.getEntity()));
        MinecraftForge.EVENT_BUS.addListener((LivingDeathEvent e) -> BossDrops.onDeath(e.getEntity(), e.getSource()));
        MinecraftForge.EVENT_BUS.addListener((ItemTooltipEvent e) -> {
            if (e.getItemStack().getItem() instanceof SkillCardItem card) e.getToolTip().addAll(Progression.tooltip(card.skill));
        });
        SkillGateBridge.install();
    }
}
