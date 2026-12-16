package rndm_access.assorteddiscoveries.compat;

import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.plugin.common.displays.DefaultInformationDisplay;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ItemLike;
import rndm_access.assorteddiscoveries.AssortedDiscoveries;
import rndm_access.assorteddiscoveries.core.ModBlocks;
import rndm_access.assorteddiscoveries.core.ModItems;

public class ModReiPlugin implements REIClientPlugin {

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        addInfo(registry, ModBlocks.PURPLE_MUSHROOM, "purple_mushroom");
        addInfo(registry, ModBlocks.PURPLE_MUSHROOM_BLOCK, "purple_mushroom_block");
        addInfo(registry, ModItems.CINDERSNAP_BERRIES, "cindersnap_berries");
        addInfo(registry, ModItems.FROSTBITE_BERRIES, "frostbite_berries");
        addInfo(registry, ModItems.BLUEBERRIES, "blueberries");
        addInfo(registry, ModBlocks.WILD_GREEN_ONIONS, "wild_green_onion");
        addInfo(registry, ModItems.GREEN_ONION_SEEDS, "green_onion_seeds");
        addInfo(registry, ModItems.GREEN_ONION, "green_onion");
        addInfo(registry, ModBlocks.BOG_BLOSSOM, "bog_blossom");
        addInfo(registry, ModBlocks.CATTAIL, "cattail");
        addInfo(registry, ModItems.BLOOD_KELP_SEED_CLUSTER, "blood_kelp_seed_clusters");
        addInfo(registry, ModItems.BLOOD_KELP, "blood_kelp");
        addInfo(registry, ModBlocks.DIRT_PATH_SLAB, "dirt_path_slab");
        addInfo(registry, ModItems.SPRUCE_CONE, "spruce_cone");
        addInfo(registry, ModBlocks.NETHER_SMOKY_QUARTZ_ORE, "nether_smoky_quartz_ore");
        addInfo(registry, ModItems.SMOKY_QUARTZ, "smoky_quartz");
        addInfo(registry, ModBlocks.SNAPDRAGON, "snapdragon");
        addInfo(registry, ModBlocks.SHORT_ENDER_GRASS, "short_ender_grass");
        addInfo(registry, ModItems.WITCHS_CRADLE_BRANCH, "witchs_cradle_branch");
    }

    private static void addInfo(DisplayRegistry registry, ItemLike item, String key) {
        DefaultInformationDisplay info = DefaultInformationDisplay.createFromEntry(
                EntryStacks.of(item),
                Component.translatable(item.asItem().getDescriptionId())
        );
        info.line(Component.translatable("jei." + AssortedDiscoveries.MOD_ID + "." + key + ".info"));
        registry.add(info);
    }
}
