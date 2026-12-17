package rndm_access.assorteddiscoveries.jei_compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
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
        registration.addIngredientInfo(
                new ItemStack(ModBlocks.PURPLE_MUSHROOM),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".purple_mushroom.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModBlocks.PURPLE_MUSHROOM_BLOCK),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".purple_mushroom_block.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.CINDERSNAP_BERRIES),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".cindersnap_berries.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.FROSTBITE_BERRIES),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".frostbite_berries.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.BLUEBERRIES),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".blueberries.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModBlocks.WILD_GREEN_ONIONS),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".wild_green_onion.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.GREEN_ONION_SEEDS),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".green_onion_seeds.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.GREEN_ONION),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".green_onion.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModBlocks.BOG_BLOSSOM),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".bog_blossom.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModBlocks.CATTAIL),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".cattail.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.BLOOD_KELP_SEED_CLUSTER),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".blood_kelp_seed_clusters.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.BLOOD_KELP),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".blood_kelp.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModBlocks.DIRT_PATH_SLAB),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".dirt_path_slab.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.SPRUCE_CONE),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".spruce_cone.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModBlocks.NETHER_SMOKY_QUARTZ_ORE),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".nether_smoky_quartz_ore.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.SMOKY_QUARTZ),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".smoky_quartz.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModBlocks.SNAPDRAGON),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".snapdragon.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModBlocks.SHORT_ENDER_GRASS),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".short_ender_grass.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.WITCHS_CRADLE_BRANCH),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".witchs_cradle_branch.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModBlocks.GRASS_SLAB),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".grass_slab.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModBlocks.PODZOL_SLAB),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".podzol_slab.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModBlocks.MYCELIUM_SLAB),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + AssortedDiscoveries.MOD_ID + ".mycelium_slab.info")
        );
    }
}
