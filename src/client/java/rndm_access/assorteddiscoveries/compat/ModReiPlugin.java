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
        addReiRecipeInfo(registry, ModBlocks.PURPLE_MUSHROOM, "purple_mushroom");
        addReiRecipeInfo(registry, ModBlocks.PURPLE_MUSHROOM_BLOCK, "purple_mushroom_block");
        addReiRecipeInfo(registry, ModItems.CINDERSNAP_BERRIES, "cindersnap_berries");
        addReiRecipeInfo(registry, ModItems.FROSTBITE_BERRIES, "frostbite_berries");
        addReiRecipeInfo(registry, ModItems.BLUEBERRIES, "blueberries");
        addReiRecipeInfo(registry, ModBlocks.WILD_GREEN_ONIONS, "wild_green_onion");
        addReiRecipeInfo(registry, ModItems.GREEN_ONION_SEEDS, "green_onion_seeds");
        addReiRecipeInfo(registry, ModItems.GREEN_ONION, "green_onion");
        addReiRecipeInfo(registry, ModBlocks.BOG_BLOSSOM, "bog_blossom");
        addReiRecipeInfo(registry, ModBlocks.CATTAIL, "cattail");
        addReiRecipeInfo(registry, ModItems.BLOOD_KELP_SEED_CLUSTER, "blood_kelp_seed_clusters");
        addReiRecipeInfo(registry, ModItems.BLOOD_KELP, "blood_kelp");
        addReiRecipeInfo(registry, ModBlocks.DIRT_PATH_SLAB, "dirt_path_slab");
        addReiRecipeInfo(registry, ModItems.SPRUCE_CONE, "spruce_cone");
        addReiRecipeInfo(registry, ModBlocks.NETHER_SMOKY_QUARTZ_ORE, "nether_smoky_quartz_ore");
        addReiRecipeInfo(registry, ModItems.SMOKY_QUARTZ, "smoky_quartz");
        addReiRecipeInfo(registry, ModBlocks.SNAPDRAGON, "snapdragon");
        addReiRecipeInfo(registry, ModBlocks.SHORT_ENDER_GRASS, "short_ender_grass");
        addReiRecipeInfo(registry, ModItems.WITCHS_CRADLE_BRANCH, "witchs_cradle_branch");
        addReiRecipeInfo(registry, ModBlocks.GRASS_SLAB, "grass_slab");
        addReiRecipeInfo(registry, ModBlocks.PODZOL_SLAB, "podzol_slab");
        addReiRecipeInfo(registry, ModBlocks.MYCELIUM_SLAB, "mycelium_slab");
    }

    private static void addReiRecipeInfo(DisplayRegistry registry, ItemLike item, String key) {
        DefaultInformationDisplay info = DefaultInformationDisplay.createFromEntry(
                EntryStacks.of(item),
                Component.translatable(item.asItem().getDescriptionId())
        );
        info.line(Component.translatable("jei." + AssortedDiscoveries.MOD_ID + "." + key + ".info"));
        registry.add(info);
    }
}
