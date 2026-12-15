package net.godwand.progression;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TablePatternTest {
    @Test void exactIdMatchesOnlyItself() {
        var p = new TablePattern(List.of("minecraft:chests/simple_dungeon"), List.of());
        assertTrue(p.matches("minecraft:chests/simple_dungeon"));
        assertFalse(p.matches("minecraft:chests/simple_dungeon_2"));
        assertFalse(p.matches(null));
    }

    @Test void wildcardCoversModdedChestsButNotOtherTables() {
        var p = new TablePattern(List.of("*:chests/*"), List.of("*:chests/village/*"));
        assertTrue(p.matches("minecraft:chests/end_city_treasure"));
        assertTrue(p.matches("betterdungeons:chests/spider_dungeon"));
        assertFalse(p.matches("minecraft:chests/village/village_armorer"));
        assertFalse(p.matches("minecraft:entities/zombie"));
    }

    @Test void dotsAreLiteral() {
        assertFalse(new TablePattern(List.of("a.b:*"), List.of()).matches("axb:c"));
    }

    @Test void everySkillIdIsUniqueAndStartersAreKnown() {
        assertEquals(Skills.ALL.size(), Skills.ALL.stream().map(Skills.Skill::id).distinct().count());
        assertTrue(Skills.DEFAULT_START.stream().allMatch(Skills::isId));
        assertTrue(Skills.byId("PURPLE").isPresent());
    }
}
