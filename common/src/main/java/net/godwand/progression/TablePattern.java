package net.godwand.progression;

import java.util.List;
import java.util.regex.Pattern;

/** Loot table ids with '*' wildcards, e.g. "*:chests/*" for every chest table of every mod. */
public final class TablePattern {
    private final List<Pattern> include;
    private final List<Pattern> exclude;

    public TablePattern(List<String> include, List<String> exclude) {
        this.include = include.stream().map(TablePattern::compile).toList();
        this.exclude = exclude.stream().map(TablePattern::compile).toList();
    }

    public boolean matches(String tableId) {
        if (tableId == null) return false;
        return include.stream().anyMatch(p -> p.matcher(tableId).matches())
                && exclude.stream().noneMatch(p -> p.matcher(tableId).matches());
    }

    static Pattern compile(String glob) {
        StringBuilder regex = new StringBuilder();
        for (String part : glob.split("\\*", -1)) {
            if (!regex.isEmpty()) regex.append(".*");
            regex.append(Pattern.quote(part));
        }
        return Pattern.compile(regex.toString());
    }
}
