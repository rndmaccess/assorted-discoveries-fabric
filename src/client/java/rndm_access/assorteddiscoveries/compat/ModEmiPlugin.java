package rndm_access.assorteddiscoveries.compat;

import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ItemLike;
import rndm_access.assorteddiscoveries.AssortedDiscoveries;
import rndm_access.assorteddiscoveries.core.ModBlocks;
import rndm_access.assorteddiscoveries.core.ModItems;

import java.util.List;

public class ModEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        addEmiRecipeInfo(registry, ModBlocks.PURPLE_MUSHROOM, "purple_mushroom");
        addEmiRecipeInfo(registry, ModBlocks.PURPLE_MUSHROOM_BLOCK, "purple_mushroom_block");
        addEmiRecipeInfo(registry, ModItems.CINDERSNAP_BERRIES, "cindersnap_berries");
        addEmiRecipeInfo(registry, ModItems.FROSTBITE_BERRIES, "frostbite_berries");
        addEmiRecipeInfo(registry, ModItems.BLUEBERRIES, "blueberries");
        addEmiRecipeInfo(registry, ModBlocks.WILD_GREEN_ONIONS, "wild_green_onion");
        addEmiRecipeInfo(registry, ModItems.GREEN_ONION_SEEDS, "green_onion_seeds");
        addEmiRecipeInfo(registry, ModItems.GREEN_ONION, "green_onion");
        addEmiRecipeInfo(registry, ModBlocks.BOG_BLOSSOM, "bog_blossom");
        addEmiRecipeInfo(registry, ModBlocks.CATTAIL, "cattail");
        addEmiRecipeInfo(registry, ModItems.BLOOD_KELP_SEED_CLUSTER, "blood_kelp_seed_clusters");
        addEmiRecipeInfo(registry, ModItems.BLOOD_KELP, "blood_kelp");
        addEmiRecipeInfo(registry, ModBlocks.DIRT_PATH_SLAB, "dirt_path_slab");
        addEmiRecipeInfo(registry, ModItems.SPRUCE_CONE, "spruce_cone");
        addEmiRecipeInfo(registry, ModBlocks.NETHER_SMOKY_QUARTZ_ORE, "nether_smoky_quartz_ore");
        addEmiRecipeInfo(registry, ModItems.SMOKY_QUARTZ, "smoky_quartz");
        addEmiRecipeInfo(registry, ModBlocks.SNAPDRAGON, "snapdragon");
        addEmiRecipeInfo(registry, ModBlocks.SHORT_ENDER_GRASS, "short_ender_grass");
        addEmiRecipeInfo(registry, ModItems.WITCHS_CRADLE_BRANCH, "witchs_cradle_branch");
        addEmiRecipeInfo(registry, ModBlocks.GRASS_SLAB, "grass_slab");
        addEmiRecipeInfo(registry, ModBlocks.PODZOL_SLAB, "podzol_slab");
        addEmiRecipeInfo(registry, ModBlocks.MYCELIUM_SLAB, "mycelium_slab");
    }

    private static void addEmiRecipeInfo(EmiRegistry registry, ItemLike item, String key) {
        registry.addRecipe(new EmiInfoRecipe(
                List.of(EmiStack.of(item)),
                List.of(Component.translatable("jei." + AssortedDiscoveries.MOD_ID + "." + key + ".info")),
                AssortedDiscoveries.makeModId("/info/" + key)
        ));
    }
}