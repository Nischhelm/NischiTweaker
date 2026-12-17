package nischitweaker.features;

import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;
import net.minecraftforge.fml.common.versioning.InvalidVersionSpecificationException;
import net.minecraftforge.fml.common.versioning.VersionRange;
import nischitweaker.Tags;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class ClientModDisconnectMessages {
    private static final List<Rule> rules = new ArrayList<>();

    public static void update(Map<String, ? extends Collection<String>> config) {
        rules.clear();
        config.forEach((message, conditionStrings) -> {
            List<Condition> conditions = new ArrayList<>();
            for (String conditionString : conditionStrings) {
                Condition condition = Condition.parse(conditionString.trim());
                if (condition == null) Tags.LOGGER.warn("Invalid client mod condition \"{}\" for disconnect message \"{}\"", conditionString, message);
                else conditions.add(condition);
            }
            rules.add(new Rule(message.replace("\\n", "\n"), conditions));
        });
    }

    /** @return the disconnect message for a client with the given modid -> version map, null if no rule matches */
    @Nullable
    public static String getMessage(Map<String, String> clientMods) {
        for (Rule rule : rules) {
            if (rule.conditions.stream().allMatch(condition -> condition.test(clientMods))) return rule.message;
        }
        return null;
    }

    private static class Rule {
        private final String message;
        private final List<Condition> conditions;

        private Rule(String message, List<Condition> conditions) {
            this.message = message;
            this.conditions = conditions;
        }
    }

    private static class Condition {
        private final String modid;
        private final boolean present;
        @Nullable
        private final VersionRange range;

        private Condition(String modid, boolean present, @Nullable VersionRange range) {
            this.modid = modid;
            this.present = present;
            this.range = range;
        }

        @Nullable
        private static Condition parse(String condition) {
            if (condition.length() < 2) return null;
            char prefix = condition.charAt(0);
            if (prefix != '+' && prefix != '-') return null;
            String[] split = condition.substring(1).split("@", 2);
            String modid = split[0].trim();
            if (modid.isEmpty()) return null;
            VersionRange range = null;
            if (split.length > 1) {
                try {
                    range = VersionRange.createFromVersionSpec(split[1].trim());
                } catch (InvalidVersionSpecificationException e) {
                    return null;
                }
            }
            return new Condition(modid, prefix == '+', range);
        }

        private boolean test(Map<String, String> clientMods) {
            String version = clientMods.get(modid);
            boolean hasMatchingMod = version != null && (range == null || range.containsVersion(new DefaultArtifactVersion(modid, version)));
            return hasMatchingMod == present;
        }
    }
}
