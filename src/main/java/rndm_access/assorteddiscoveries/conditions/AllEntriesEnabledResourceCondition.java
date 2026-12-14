package rndm_access.assorteddiscoveries.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.core.HolderGetter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import rndm_access.assorteddiscoveries.AssortedDiscoveries;
import rndm_access.assorteddiscoveries.config.ModConfig;
import rndm_access.assorteddiscoveries.config.json.JsonConfig;
import rndm_access.assorteddiscoveries.config.json.json_objects.JsonConfigEntry;
import rndm_access.assorteddiscoveries.config.json.json_objects.BooleanJsonConfigEntry;
import rndm_access.assorteddiscoveries.core.ModResourceConditionTypes;

import java.util.List;

public record AllEntriesEnabledResourceCondition(List<String> configKeys) implements ResourceCondition {
    public static final MapCodec<AllEntriesEnabledResourceCondition> CODEC
            = RecordCodecBuilder.mapCodec((instance) -> instance.group(
                    Codec.withAlternative(Codec.STRING.listOf(), Codec.STRING.xmap(List::of, List::getFirst))
                            .fieldOf("value")
                            .forGetter(AllEntriesEnabledResourceCondition::configKeys)
            ).apply(instance, AllEntriesEnabledResourceCondition::new));

    @Override
    public @NonNull ResourceConditionType<?> getType() {
        return ModResourceConditionTypes.ALL_ENTRIES_ENABLED;
    }

    @Override
    public boolean test(HolderGetter.@Nullable Provider registryInfo) {
        // Just load the resource like normal if there are no config keys listed!
        if (this.configKeys.isEmpty()) {
            return true;
        }

        JsonConfig config = ModConfig.CONFIG_MANAGER.getConfig();
        for (String configKey : this.configKeys) {
            JsonConfigEntry<?> entry = config.getEntry(configKey);
            if (entry instanceof BooleanJsonConfigEntry boolEntry) {
                if (!boolEntry.getActiveValue()) {
                    return false;
                }
            } else {
                AssortedDiscoveries.LOGGER.error("Failed to load resource: {} is not a valid boolean config entry!", configKey);
                return false;
            }
        }
        return true;
    }
}
