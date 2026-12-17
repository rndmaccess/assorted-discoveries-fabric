package rndm_access.assorteddiscoveries.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import rndm_access.assorteddiscoveries.AssortedDiscoveries;
import rndm_access.assorteddiscoveries.core.ModBlocks;
import rndm_access.assorteddiscoveries.core.ModItems;

@JeiPlugin
public class ModJeiPlugin implements IModPlugin {

    @Override
    public Identifier getPluginUid() {
        return AssortedDiscoveries.makeModId("jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        addJeiRecipeInfo(registration, ModBlocks.PURPLE_MUSHROOM, "purple_mushroom");
        addJeiRecipeInfo(registration, ModBlocks.PURPLE_MUSHROOM_BLOCK, "purple_mushroom_block");
        addJeiRecipeInfo(registration, ModItems.CINDERSNAP_BERRIES, "cindersnap_berries");
        addJeiRecipeInfo(registration, ModItems.FROSTBITE_BERRIES, "frostbite_berries");
        addJeiRecipeInfo(registration, ModItems.BLUEBERRIES, "blueberries");
        addJeiRecipeInfo(registration, ModBlocks.WILD_GREEN_ONIONS, "wild_green_onion");
        addJeiRecipeInfo(registration, ModItems.GREEN_ONION_SEEDS, "green_onion_seeds");
        addJeiRecipeInfo(registration, ModItems.GREEN_ONION, "green_onion");
        addJeiRecipeInfo(registration, ModBlocks.BOG_BLOSSOM, "bog_blossom");
        addJeiRecipeInfo(registration, ModBlocks.CATTAIL, "cattail");
        addJeiRecipeInfo(registration, ModItems.BLOOD_KELP_SEED_CLUSTER, "blood_kelp_seed_clusters");
        addJeiRecipeInfo(registration, ModItems.BLOOD_KELP, "blood_kelp");
        addJeiRecipeInfo(registration, ModBlocks.DIRT_PATH_SLAB, "dirt_path_slab");
        addJeiRecipeInfo(registration, ModItems.SPRUCE_CONE, "spruce_cone");
        addJeiRecipeInfo(registration, ModBlocks.NETHER_SMOKY_QUARTZ_ORE, "nether_smoky_quartz_ore");
        addJeiRecipeInfo(registration, ModItems.SMOKY_QUARTZ, "smoky_quartz");
        addJeiRecipeInfo(registration, ModBlocks.SNAPDRAGON, "snapdragon");
        addJeiRecipeInfo(registration, ModBlocks.SHORT_ENDER_GRASS, "short_ender_grass");
        addJeiRecipeInfo(registration, ModItems.WITCHS_CRADLE_BRANCH, "witchs_cradle_branch");
        addJeiRecipeInfo(registration, ModBlocks.GRASS_SLAB, "grass_slab");
        addJeiRecipeInfo(registration, ModBlocks.PODZOL_SLAB, "podzol_slab");
        addJeiRecipeInfo(registration, ModBlocks.MYCELIUM_SLAB, "mycelium_slab");
    }

    private static void addJeiRecipeInfo(IRecipeRegistration registration, ItemLike item, String key) {
        registration.addIngredientInfo(
                new ItemStack(item),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + "." + key + ".info")
        );
    }
}
