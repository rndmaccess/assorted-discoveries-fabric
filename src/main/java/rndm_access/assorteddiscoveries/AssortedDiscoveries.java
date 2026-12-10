package rndm_access.assorteddiscoveries;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.registry.*;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.UniformGenerator;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rndm_access.assorteddiscoveries.block.UnstrippedWoodenWallBlock;
import rndm_access.assorteddiscoveries.config.BooleanEntriesS2CPayload;
import rndm_access.assorteddiscoveries.config.ConfigSyncManager;
import rndm_access.assorteddiscoveries.config.ModConfig;
import rndm_access.assorteddiscoveries.config.json.JsonConfig;
import rndm_access.assorteddiscoveries.core.*;
import rndm_access.assorteddiscoveries.dispenser_behaviors.EndBoneMealDispenserBehavior;

import java.util.Optional;

public class AssortedDiscoveries implements ModInitializer {
    public static final String MOD_ID = "assorteddiscoveries";
    public static final Logger LOGGER = LoggerFactory.getLogger("AssortedDiscoveries");
    private static final ResourceKey<@NotNull CreativeModeTab> MOD_CREATIVE_TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB, makeModId("item_group"));
    public static final CreativeModeTab MOD_CREATIVE_TAB = FabricCreativeModeTab.builder()
            .icon(() -> new ItemStack(ModBlocks.ENDERMAN_PLUSHIE.asItem()))
            .title(Component.translatable("itemGroup." + MOD_ID))
            .build();

    @Override
    public void onInitialize() {

        // Config
        // We start parsing the config file here so we don't accidentally
        // create backups if there is a dependency problem
        ModConfig.updateFromFile();
        AssortedDiscoveries.registerConfigEvents();
        ModResourceConditionTypes.register();

        // General Registries
        ModParticleTypes.register();
        ModBlocks.register();
        ModItems.register();
        AssortedDiscoveries.registerDispenserBehaviorTypes();
        AssortedDiscoveries.modifyCreativeTabs();
        ModBlockEntityTypes.register();
        ModSoundEvents.register();
        AssortedDiscoveries.modifyLootTables();
        AssortedDiscoveries.registerVillagerInteractions();
        AssortedDiscoveries.registerStrippableWoodenWalls();
        AssortedDiscoveries.addAliases();

        // World Generation Registries
        ModFeatureTypes.register();
        AssortedDiscoveries.addFeaturesToBiomes();

        // Prevent entities from pathfinding through bushes!
        LandPathTypeRegistry.register(ModBlocks.CINDERSNAP_BERRY_BUSH, PathType.DAMAGING, PathType.DAMAGING);
        LandPathTypeRegistry.register(ModBlocks.FROSTBITE_BERRY_BUSH, PathType.DAMAGING, PathType.DAMAGING);
        LandPathTypeRegistry.register(ModBlocks.WITCHS_CRADLE, PathType.DAMAGING, PathType.DAMAGING);
    }

    private static void addAliases() {
        String oldId = "assorted-discoveries";

        // Migrate blocks when possible
        for (Identifier id : BuiltInRegistries.BLOCK.keySet()) {
            if (id.getNamespace().equals(MOD_ID)) {
                BuiltInRegistries.BLOCK.addAlias(
                        Identifier.fromNamespaceAndPath(oldId, id.getPath()),
                        id
                );
            }
        }

        // Migrate items when possible
        for (Identifier id : BuiltInRegistries.ITEM.keySet()) {
            if (id.getNamespace().equals(MOD_ID)) {
                BuiltInRegistries.ITEM.addAlias(
                        Identifier.fromNamespaceAndPath(oldId, id.getPath()),
                        id
                );
            }
        }

        aliasToVanilla("calcite_slab");
        aliasToVanilla("calcite_stairs");
        aliasToVanilla("calcite_wall");
        aliasToVanilla("calcite_bricks", "polished_calcite_bricks");
        aliasToVanilla("calcite_brick_slab", "polished_calcite_brick_slab");
        aliasToVanilla("calcite_brick_stairs", "polished_calcite_brick_stairs");
        aliasToVanilla("calcite_brick_wall", "polished_calcite_brick_wall");
        aliasToVanilla("polished_calcite");
        aliasToVanilla("polished_calcite_slab");
        aliasToVanilla("polished_calcite_stairs");
        aliasToVanilla("polished_calcite_wall");
        aliasToVanilla("snow_bricks");
        aliasToVanilla("snow_brick_slab");
        aliasToVanilla("snow_brick_stairs");
        aliasToVanilla("snow_brick_wall");

        aliasModEntry("mossy_calcite_bricks", "mossy_polished_calcite_bricks");
        aliasModEntry("mossy_calcite_brick_slab", "mossy_polished_calcite_brick_slab");
        aliasModEntry("mossy_calcite_brick_stairs", "mossy_polished_calcite_brick_stairs");
        aliasModEntry("mossy_calcite_brick_wall", "mossy_polished_calcite_brick_wall");
        aliasModEntry("cracked_calcite_bricks", "cracked_polished_calcite_bricks");
        aliasModEntry("cracked_calcite_brick_slab", "cracked_polished_calcite_brick_slab");
        aliasModEntry("cracked_calcite_brick_stairs", "cracked_polished_calcite_brick_stairs");
        aliasModEntry("cracked_calcite_brick_wall", "cracked_polished_calcite_brick_wall");
        aliasModEntry("chiseled_calcite_bricks", "chiseled_polished_calcite_bricks");

        BuiltInRegistries.BLOCK_ENTITY_TYPE.addAlias(Identifier.fromNamespaceAndPath(oldId, "dyed_campfire"),
                Identifier.fromNamespaceAndPath(MOD_ID, "dyed_campfire"));
    }

    private static void aliasToVanilla(String path) {
        aliasToVanilla(path, path);
    }

    private static void aliasToVanilla(String oldPath, String vanillaPath) {
        String oldModId = "assorted-discoveries";

        Identifier oldId = Identifier.fromNamespaceAndPath(oldModId, oldPath);
        Identifier newId = Identifier.withDefaultNamespace(vanillaPath);
        BuiltInRegistries.BLOCK.addAlias(oldId, newId);
        BuiltInRegistries.ITEM.addAlias(oldId, newId);
    }

    private static void aliasModEntry(String oldPath, String newPath) {
        String oldModId = "assorted-discoveries";

        Identifier oldId = Identifier.fromNamespaceAndPath(oldModId, oldPath);
        Identifier newId = Identifier.fromNamespaceAndPath(MOD_ID, newPath);
        BuiltInRegistries.BLOCK.addAlias(oldId, newId);
        BuiltInRegistries.ITEM.addAlias(oldId, newId);
    }

    public static Identifier makeModId(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    private static void registerDispenserBehaviorTypes() {
        Registry.register(
                BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE,
                Identifier.fromNamespaceAndPath(MOD_ID, "end_bone_meal"),
                EndBoneMealDispenserBehavior.CODEC
        );
    }

    private static void registerStrippableWoodenWalls() {
        UnstrippedWoodenWallBlock.registerStrippableWall(ModBlocks.OAK_WALL, ModBlocks.STRIPPED_OAK_WALL);
        UnstrippedWoodenWallBlock.registerStrippableWall(ModBlocks.SPRUCE_WALL, ModBlocks.STRIPPED_SPRUCE_WALL);
        UnstrippedWoodenWallBlock.registerStrippableWall(ModBlocks.BIRCH_WALL, ModBlocks.STRIPPED_BIRCH_WALL);
        UnstrippedWoodenWallBlock.registerStrippableWall(ModBlocks.JUNGLE_WALL, ModBlocks.STRIPPED_JUNGLE_WALL);
        UnstrippedWoodenWallBlock.registerStrippableWall(ModBlocks.ACACIA_WALL, ModBlocks.STRIPPED_ACACIA_WALL);
        UnstrippedWoodenWallBlock.registerStrippableWall(ModBlocks.DARK_OAK_WALL, ModBlocks.STRIPPED_DARK_OAK_WALL);
        UnstrippedWoodenWallBlock.registerStrippableWall(ModBlocks.MANGROVE_WALL, ModBlocks.STRIPPED_MANGROVE_WALL);
        UnstrippedWoodenWallBlock.registerStrippableWall(ModBlocks.CRIMSON_WALL, ModBlocks.STRIPPED_CRIMSON_WALL);
        UnstrippedWoodenWallBlock.registerStrippableWall(ModBlocks.WARPED_WALL, ModBlocks.STRIPPED_WARPED_WALL);
        UnstrippedWoodenWallBlock.registerStrippableWall(ModBlocks.CHERRY_WALL, ModBlocks.STRIPPED_CHERRY_WALL);
        UnstrippedWoodenWallBlock.registerStrippableWall(ModBlocks.BAMBOO_WALL, ModBlocks.STRIPPED_BAMBOO_WALL);
        UnstrippedWoodenWallBlock.registerStrippableWall(ModBlocks.PALE_OAK_WALL, ModBlocks.STRIPPED_PALE_OAK_WALL);
        UnstrippedWoodenWallBlock.registerStrippableWall(ModBlocks.POPLAR_WALL, ModBlocks.STRIPPED_POPLAR_WALL);
    }

    private static void registerConfigEvents() {
        PayloadTypeRegistry.clientboundPlay().register(BooleanEntriesS2CPayload.ID, BooleanEntriesS2CPayload.CODEC);

        ServerPlayerEvents.JOIN.register(AssortedDiscoveries::sendConfigToPlayer);
    }

    private static void sendConfigToPlayer(ServerPlayer player) {
        JsonConfig config = ModConfig.CONFIG_MANAGER.getConfig();
        BooleanEntriesS2CPayload payload = new BooleanEntriesS2CPayload(ConfigSyncManager.collectBooleanSyncEntries(config));
        String playerName = player.getName().getString();

        if (ServerPlayNetworking.canSend(player, payload.type())) {
            ServerPlayNetworking.send(player, payload);
            LOGGER.info("Sent config data to {}!", playerName);
        }
    }

    private static void registerVillagerInteractions() {
        VillagerInteractionRegistries.registerCompostable(ModItems.GREEN_ONION);
    }

    private static void addFeaturesToBiomes() {

        if (ModConfig.ENABLE_CATTAILS.getActiveValue()) {
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.PATCH_CATTAIL_SWAMP),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.PATCH_CATTAIL_SWAMP);
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.PATCH_CATTAIL_RIVER),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.PATCH_CATTAIL_RIVER);
        }

        if (ModConfig.ENABLE_SMOKY_QUARTZ_BLOCKS.getActiveValue()) {
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.ORE_SMOKY_QUARTZ),
                    GenerationStep.Decoration.UNDERGROUND_ORES, ModPlacedFeatureKeys.ORE_SMOKY_QUARTZ);
        }

        if (ModConfig.ENABLE_PURPLE_MUSHROOMS.getActiveValue()) {
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.PATCH_HUGE_PURPLE_MUSHROOM),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.PATCH_HUGE_PURPLE_MUSHROOM);
        }

        if (ModConfig.ENABLE_BLUEBERRIES.getActiveValue()) {
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.PATCH_BLUEBERRY_BUSH),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.PATCH_BLUEBERRY_COMMON);
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.PATCH_BLUEBERRY_BUSH),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.PATCH_BLUEBERRY_RARE);
        }

        if (ModConfig.ENABLE_WITCHS_CRADLES.getActiveValue()) {
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.PATCH_WITCHS_CRADLE),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.PATCH_WITCHS_CRADLE_COMMON);
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.PATCH_WITCHS_CRADLE),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.PATCH_WITCHS_CRADLE_RARE);
        }

        if (ModConfig.ENABLE_ENDER_PLANTS.getActiveValue()) {
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.PATCH_ENDER_PLANTS),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.PATCH_ENDER_PLANTS);
        }

        if (ModConfig.ENABLE_BLOOD_KELP.getActiveValue()) {
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.BLOOD_KELP),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.BLOOD_KELP);
        }

        if (ModConfig.ENABLE_BOG_BLOSSOMS.getActiveValue()) {
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.BOG_BLOSSOM),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.BOG_BLOSSOM);
        }

        if (ModConfig.ENABLE_BAUXITE.getActiveValue()) {
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.ORE_BAUXITE),
                    GenerationStep.Decoration.UNDERGROUND_ORES, ModPlacedFeatureKeys.ORE_BAUXITE_LOWER);
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.ORE_BAUXITE),
                    GenerationStep.Decoration.UNDERGROUND_ORES, ModPlacedFeatureKeys.ORE_BAUXITE_UPPER);
        }

        if (ModConfig.ENABLE_CINDERSNAP_BERRIES.getActiveValue()) {
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.PATCH_CINDERSNAP_BERRY_BUSH),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.PATCH_CINDERSNAP_BERRY_BUSH_COMMON);
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.PATCH_CINDERSNAP_BERRY_BUSH),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.PATCH_CINDERSNAP_BERRY_BUSH_RARE);
        }

        if (ModConfig.ENABLE_FROSTBITE_BERRIES.getActiveValue()) {
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.PATCH_FROSTBITE_BERRY_BUSH),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.PATCH_FROSTBITE_BERRY_BUSH_COMMON);
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.PATCH_FROSTBITE_BERRY_BUSH),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.PATCH_FROSTBITE_BERRY_BUSH_RARE);
        }

        if (ModConfig.ENABLE_GREEN_ONIONS.getActiveValue()) {
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.PATCH_WILD_GREEN_ONIONS),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.PATCH_WILD_GREEN_ONIONS_COMMON);
            BiomeModifications.addFeature(BiomeSelectors.tag(ModBiomeTags.PATCH_WILD_GREEN_ONIONS),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatureKeys.PATCH_WILD_GREEN_ONIONS_RARE);
        }
    }

    private static void modifyLootTables() {
        Optional<ResourceKey<@NotNull LootTable>> spruceLeavesLootTableId = Blocks.SPRUCE_LEAVES.getLootTable();

        LootTableEvents.MODIFY.register((key, tableBuilder, source,
                                         registries) -> {
            if(source.isBuiltin() && spruceLeavesLootTableId.isPresent() && spruceLeavesLootTableId.get().equals(key)) {
                modifySpruceLeavesLootTable(registries, tableBuilder);
            }
        });
    }

    private static void modifySpruceLeavesLootTable(HolderLookup.Provider registries, LootTable.Builder builder) {
        if (ModConfig.ENABLE_FORESTS_BOUNTY.getActiveValue()) {
            Optional<Holder.Reference<Enchantment>> fortune = registries.get(Enchantments.FORTUNE);
            assert fortune.isPresent();
            Holder<Enchantment> fortuneEnchant = Holder.direct(fortune.get().value());

            LootPool.Builder poolBuilder = LootPool.lootPool()
                    .setRolls(ContextIntProviders.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.SPRUCE_CONE))
                    .when(BonusLevelTableCondition.bonusLevelFlatChance(fortuneEnchant, 0.02F, 0.023F,
                            0.025F, 0.035F, 0.1F))
                    .apply(SetItemCountFunction.setCount(
                            Holder.direct(new UniformGenerator(
                                    ContextIntProviders.exactly(1),
                                    ContextIntProviders.exactly(2)))))
                    .apply(ApplyExplosionDecay.explosionDecay());

            builder.withPool(poolBuilder);
        }
    }

    private static void modifyCreativeTabs() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, MOD_CREATIVE_TAB_KEY, MOD_CREATIVE_TAB);
        CreativeModeTabEvents.modifyOutputEvent(MOD_CREATIVE_TAB_KEY).register((entries) -> {
            if (ModConfig.ENABLE_SLIME_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.SLIME_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_MAGMA_CUBE_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.MAGMA_CUBE_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_CAT_PLUSHIES.getActiveValue()) {
                entries.accept(ModBlocks.OCELOT_PLUSHIE.asItem());
                entries.accept(ModBlocks.WHITE_CAT_PLUSHIE.asItem());
                entries.accept(ModBlocks.TABBY_CAT_PLUSHIE.asItem());
                entries.accept(ModBlocks.TUXEDO_CAT_PLUSHIE.asItem());
                entries.accept(ModBlocks.RED_CAT_PLUSHIE.asItem());
                entries.accept(ModBlocks.SIAMESE_CAT_PLUSHIE.asItem());
                entries.accept(ModBlocks.BRITISH_SHORTHAIR_CAT_PLUSHIE.asItem());
                entries.accept(ModBlocks.CALICO_CAT_PLUSHIE.asItem());
                entries.accept(ModBlocks.PERSIAN_CAT_PLUSHIE.asItem());
                entries.accept(ModBlocks.RAGDOLL_CAT_PLUSHIE.asItem());
                entries.accept(ModBlocks.BLACK_CAT_PLUSHIE.asItem());
                entries.accept(ModBlocks.JELLIE_CAT_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_WOLF_PLUSHIES.getActiveValue()) {
                entries.accept(ModBlocks.PALE_WOLF_PLUSHIE.asItem());
                entries.accept(ModBlocks.BLACK_WOLF_PLUSHIE.asItem());
                entries.accept(ModBlocks.ASHEN_WOLF_PLUSHIE.asItem());
                entries.accept(ModBlocks.CHESTNUT_WOLF_PLUSHIE.asItem());
                entries.accept(ModBlocks.RUSTY_WOLF_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_ZOMBIE_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.ZOMBIE_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_SKELETON_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.SKELETON_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_ENDERMAN_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.ENDERMAN_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_CREEPER_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.CREEPER_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_SPIDER_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.SPIDER_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_CAVE_SPIDER_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.CAVE_SPIDER_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_GUARDIAN_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.GUARDIAN_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_PHANTOM_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.PHANTOM_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_BAT_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.BAT_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_SQUID_PLUSHIES.getActiveValue()) {
                entries.accept(ModBlocks.SQUID_PLUSHIE.asItem());
                entries.accept(ModBlocks.GLOW_SQUID_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_BEE_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.BEE_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_PIGLIN_PLUSHIES.getActiveValue()) {
                entries.accept(ModBlocks.PIGLIN_PLUSHIE.asItem());
                entries.accept(ModBlocks.ZOMBIFIED_PIGLIN_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_HOGLIN_PLUSHIES.getActiveValue()) {
                entries.accept(ModBlocks.HOGLIN_PLUSHIE.asItem());
                entries.accept(ModBlocks.ZOGLIN_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_GHAST_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.GHAST_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_BLAZE_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.BLAZE_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_STRIDER_PLUSHIES.getActiveValue()) {
                entries.accept(ModBlocks.STRIDER_PLUSHIE.asItem());
                entries.accept(ModBlocks.SHIVERING_STRIDER_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_CHICKEN_PLUSHIES.getActiveValue()) {
                entries.accept(ModBlocks.TEMPERATE_CHICKEN_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_PIG_PLUSHIES.getActiveValue()) {
                entries.accept(ModBlocks.TEMPERATE_PIG_PLUSHIE.asItem());
                entries.accept(ModBlocks.COLD_PIG_PLUSHIE.asItem());
                entries.accept(ModBlocks.WARM_PIG_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_COW_PLUSHIES.getActiveValue()) {
                entries.accept(ModBlocks.TEMPERATE_COW_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_MOOSHROOM_PLUSHIES.getActiveValue()) {
                entries.accept(ModBlocks.RED_MOOSHROOM_PLUSHIE.asItem());
                entries.accept(ModBlocks.BROWN_MOOSHROOM_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_SHEEP_PLUSHIES.getActiveValue()) {
                ModBlocks.DYED_SHEEP_PLUSHIES.forEach((block) -> entries.accept(block.asItem()));
            }

            if (ModConfig.ENABLE_HORSE_PLUSHIES.getActiveValue()) {
                entries.accept(ModBlocks.WHITE_HORSE_PLUSHIE.asItem());
                entries.accept(ModBlocks.GRAY_HORSE_PLUSHIE.asItem());
                entries.accept(ModBlocks.BROWN_HORSE_PLUSHIE.asItem());
                entries.accept(ModBlocks.BLACK_HORSE_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_RABBIT_PLUSHIES.getActiveValue()) {
                entries.accept(ModBlocks.BROWN_RABBIT_PLUSHIE.asItem());
                entries.accept(ModBlocks.WHITE_RABBIT_PLUSHIE.asItem());
                entries.accept(ModBlocks.BLACK_RABBIT_PLUSHIE.asItem());
                entries.accept(ModBlocks.WHITE_SPLOTCHED_RABBIT_PLUSHIE.asItem());
                entries.accept(ModBlocks.GOLD_RABBIT_PLUSHIE.asItem());
                entries.accept(ModBlocks.TOAST_RABBIT_PLUSHIE.asItem());
                entries.accept(ModBlocks.SALT_RABBIT_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_ILLAGER_PLUSHIES.getActiveValue()) {
                entries.accept(ModBlocks.PILLAGER_PLUSHIE.asItem());
                entries.accept(ModBlocks.VINDICATOR_PLUSHIE.asItem());
                entries.accept(ModBlocks.EVOKER_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_VILLAGER_PLUSHIES.getActiveValue()) {
                entries.accept(ModBlocks.PLAINS_VILLAGER_PLUSHIE.asItem());
                entries.accept(ModBlocks.DESERT_VILLAGER_PLUSHIE.asItem());
                entries.accept(ModBlocks.JUNGLE_VILLAGER_PLUSHIE.asItem());
                entries.accept(ModBlocks.SAVANNA_VILLAGER_PLUSHIE.asItem());
                entries.accept(ModBlocks.SNOWY_VILLAGER_PLUSHIE.asItem());
                entries.accept(ModBlocks.SWAMP_VILLAGER_PLUSHIE.asItem());
                entries.accept(ModBlocks.TAIGA_VILLAGER_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_WITCH_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.WITCH_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_PUFFERFISH_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.PUFFERFISH_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_WITHER_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.WITHER_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_ALLAY_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.ALLAY_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_VEX_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.VEX_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_SHULKER_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.SHULKER_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_CAMEL_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.CAMEL_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_CREAKING_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.CREAKING_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_SNIFFER_PLUSHIE.getActiveValue()) {
                entries.accept(ModBlocks.SNIFFER_PLUSHIE.asItem());
            }

            if (ModConfig.ENABLE_PLANTER_BOXES.getActiveValue()) {
                entries.accept(ModBlocks.OAK_PLANTER_BOX.asItem());
                entries.accept(ModBlocks.SPRUCE_PLANTER_BOX.asItem());
                entries.accept(ModBlocks.BIRCH_PLANTER_BOX.asItem());
                entries.accept(ModBlocks.JUNGLE_PLANTER_BOX.asItem());
                entries.accept(ModBlocks.ACACIA_PLANTER_BOX.asItem());
                entries.accept(ModBlocks.DARK_OAK_PLANTER_BOX.asItem());
                entries.accept(ModBlocks.MANGROVE_PLANTER_BOX.asItem());
                entries.accept(ModBlocks.CHERRY_PLANTER_BOX.asItem());
                entries.accept(ModBlocks.BAMBOO_PLANTER_BOX.asItem());
                entries.accept(ModBlocks.PALE_OAK_PLANTER_BOX.asItem());
                entries.accept(ModBlocks.POPLAR_PLANTER_BOX.asItem());
                entries.accept(ModBlocks.CRIMSON_PLANTER_BOX.asItem());
                entries.accept(ModBlocks.WARPED_PLANTER_BOX.asItem());
            }

            if (ModConfig.ENABLE_WOODEN_WALLS.getActiveValue()) {
                entries.accept(ModBlocks.OAK_WALL.asItem());
                entries.accept(ModBlocks.SPRUCE_WALL.asItem());
                entries.accept(ModBlocks.BIRCH_WALL.asItem());
                entries.accept(ModBlocks.JUNGLE_WALL.asItem());
                entries.accept(ModBlocks.ACACIA_WALL.asItem());
                entries.accept(ModBlocks.DARK_OAK_WALL.asItem());
                entries.accept(ModBlocks.MANGROVE_WALL.asItem());
                entries.accept(ModBlocks.CHERRY_WALL.asItem());
                entries.accept(ModBlocks.BAMBOO_WALL.asItem());
                entries.accept(ModBlocks.PALE_OAK_WALL.asItem());
                entries.accept(ModBlocks.POPLAR_WALL.asItem());
                entries.accept(ModBlocks.CRIMSON_WALL.asItem());
                entries.accept(ModBlocks.WARPED_WALL.asItem());
            }

            if (ModConfig.ENABLE_STRIPPED_WOODEN_WALLS.getActiveValue()) {
                entries.accept(ModBlocks.STRIPPED_OAK_WALL.asItem());
                entries.accept(ModBlocks.STRIPPED_SPRUCE_WALL.asItem());
                entries.accept(ModBlocks.STRIPPED_BIRCH_WALL.asItem());
                entries.accept(ModBlocks.STRIPPED_JUNGLE_WALL.asItem());
                entries.accept(ModBlocks.STRIPPED_ACACIA_WALL.asItem());
                entries.accept(ModBlocks.STRIPPED_DARK_OAK_WALL.asItem());
                entries.accept(ModBlocks.STRIPPED_MANGROVE_WALL.asItem());
                entries.accept(ModBlocks.STRIPPED_CHERRY_WALL.asItem());
                entries.accept(ModBlocks.STRIPPED_BAMBOO_WALL.asItem());
                entries.accept(ModBlocks.STRIPPED_PALE_OAK_WALL.asItem());
                entries.accept(ModBlocks.STRIPPED_POPLAR_WALL.asItem());
                entries.accept(ModBlocks.STRIPPED_CRIMSON_WALL.asItem());
                entries.accept(ModBlocks.STRIPPED_WARPED_WALL.asItem());
            }

            if (ModConfig.ENABLE_ROPE_LADDERS.getActiveValue()) {
                entries.accept(ModBlocks.OAK_ROPE_LADDER.asItem());
                entries.accept(ModBlocks.SPRUCE_ROPE_LADDER.asItem());
                entries.accept(ModBlocks.BIRCH_ROPE_LADDER.asItem());
                entries.accept(ModBlocks.JUNGLE_ROPE_LADDER.asItem());
                entries.accept(ModBlocks.ACACIA_ROPE_LADDER.asItem());
                entries.accept(ModBlocks.DARK_OAK_ROPE_LADDER.asItem());
                entries.accept(ModBlocks.MANGROVE_ROPE_LADDER.asItem());
                entries.accept(ModBlocks.CHERRY_ROPE_LADDER.asItem());
                entries.accept(ModBlocks.BAMBOO_ROPE_LADDER.asItem());
                entries.accept(ModBlocks.PALE_OAK_ROPE_LADDER.asItem());
                entries.accept(ModBlocks.POPLAR_ROPE_LADDER.asItem());
                entries.accept(ModBlocks.CRIMSON_ROPE_LADDER.asItem());
                entries.accept(ModBlocks.WARPED_ROPE_LADDER.asItem());
            }

            if (ModConfig.ENABLE_IRON_LADDERS.getActiveValue()) {
                entries.accept(ModBlocks.IRON_LADDER.asItem());
            }

            if (ModConfig.ENABLE_DYED_CAMPFIRES.getActiveValue()) {
                entries.accept(ModBlocks.WHITE_CAMPFIRE.asItem());
                entries.accept(ModBlocks.ORANGE_CAMPFIRE.asItem());
                entries.accept(ModBlocks.MAGENTA_CAMPFIRE.asItem());
                entries.accept(ModBlocks.LIGHT_BLUE_CAMPFIRE.asItem());
                entries.accept(ModBlocks.YELLOW_CAMPFIRE.asItem());
                entries.accept(ModBlocks.LIME_CAMPFIRE.asItem());
                entries.accept(ModBlocks.PINK_CAMPFIRE.asItem());
                entries.accept(ModBlocks.GRAY_CAMPFIRE.asItem());
                entries.accept(ModBlocks.LIGHT_GRAY_CAMPFIRE.asItem());
                entries.accept(ModBlocks.CYAN_CAMPFIRE.asItem());
                entries.accept(ModBlocks.PURPLE_CAMPFIRE.asItem());
                entries.accept(ModBlocks.BLUE_CAMPFIRE.asItem());
                entries.accept(ModBlocks.BROWN_CAMPFIRE.asItem());
                entries.accept(ModBlocks.GREEN_CAMPFIRE.asItem());
                entries.accept(ModBlocks.RED_CAMPFIRE.asItem());
                entries.accept(ModBlocks.BLACK_CAMPFIRE.asItem());
            }

            if (ModConfig.ENABLE_DYED_LANTERNS.getActiveValue()) {
                ModBlocks.DYED_LANTERNS.forEach((block) -> entries.accept(block.asItem()));
            }

            if (ModConfig.ENABLE_DYED_TORCHES.getActiveValue()) {
                entries.accept(ModItems.WHITE_TORCH);
                entries.accept(ModItems.ORANGE_TORCH);
                entries.accept(ModItems.MAGENTA_TORCH);
                entries.accept(ModItems.LIGHT_BLUE_TORCH);
                entries.accept(ModItems.YELLOW_TORCH);
                entries.accept(ModItems.LIME_TORCH);
                entries.accept(ModItems.PINK_TORCH);
                entries.accept(ModItems.GRAY_TORCH);
                entries.accept(ModItems.LIGHT_GRAY_TORCH);
                entries.accept(ModItems.CYAN_TORCH);
                entries.accept(ModItems.PURPLE_TORCH);
                entries.accept(ModItems.BLUE_TORCH);
                entries.accept(ModItems.BROWN_TORCH);
                entries.accept(ModItems.GREEN_TORCH);
                entries.accept(ModItems.RED_TORCH);
                entries.accept(ModItems.BLACK_TORCH);
            }

            if (ModConfig.ENABLE_TWISTED_NETHERRACK.getActiveValue()) {
                entries.accept(ModBlocks.TWISTED_NETHERRACK.asItem());
                entries.accept(ModBlocks.TWISTED_NETHERRACK_STAIRS.asItem());
                entries.accept(ModBlocks.TWISTED_NETHERRACK_SLAB.asItem());
                entries.accept(ModBlocks.TWISTED_NETHERRACK_WALL.asItem());
            }

            if (ModConfig.ENABLE_WEEPING_NETHERRACK.getActiveValue()) {
                entries.accept(ModBlocks.WEEPING_NETHERRACK.asItem());
                entries.accept(ModBlocks.WEEPING_NETHERRACK_STAIRS.asItem());
                entries.accept(ModBlocks.WEEPING_NETHERRACK_SLAB.asItem());
                entries.accept(ModBlocks.WEEPING_NETHERRACK_WALL.asItem());
            }

            if (ModConfig.ENABLE_TWISTED_NETHER_BRICKS.getActiveValue()) {
                entries.accept(ModBlocks.TWISTED_NETHER_BRICKS.asItem());
                entries.accept(ModBlocks.TWISTED_NETHER_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.TWISTED_NETHER_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.TWISTED_NETHER_BRICK_WALL.asItem());
            }

            if (ModConfig.ENABLE_WEEPING_NETHER_BRICKS.getActiveValue()) {
                entries.accept(ModBlocks.WEEPING_NETHER_BRICKS.asItem());
                entries.accept(ModBlocks.WEEPING_NETHER_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.WEEPING_NETHER_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.WEEPING_NETHER_BRICK_WALL.asItem());
            }

            if (ModConfig.ENABLE_TWISTED_BLACKSTONE.getActiveValue()) {
                entries.accept(ModBlocks.TWISTED_BLACKSTONE.asItem());
                entries.accept(ModBlocks.TWISTED_BLACKSTONE_STAIRS.asItem());
                entries.accept(ModBlocks.TWISTED_BLACKSTONE_SLAB.asItem());
                entries.accept(ModBlocks.TWISTED_BLACKSTONE_WALL.asItem());
            }

            if (ModConfig.ENABLE_WEEPING_BLACKSTONE.getActiveValue()) {
                entries.accept(ModBlocks.WEEPING_BLACKSTONE.asItem());
                entries.accept(ModBlocks.WEEPING_BLACKSTONE_STAIRS.asItem());
                entries.accept(ModBlocks.WEEPING_BLACKSTONE_SLAB.asItem());
                entries.accept(ModBlocks.WEEPING_BLACKSTONE_WALL.asItem());
            }

            if (ModConfig.ENABLE_TWISTED_POLISHED_BLACKSTONE_BRICKS.getActiveValue()) {
                entries.accept(ModBlocks.TWISTED_POLISHED_BLACKSTONE_BRICKS.asItem());
                entries.accept(ModBlocks.TWISTED_POLISHED_BLACKSTONE_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.TWISTED_POLISHED_BLACKSTONE_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.TWISTED_POLISHED_BLACKSTONE_BRICK_WALL.asItem());
            }

            if (ModConfig.ENABLE_WEEPING_POLISHED_BLACKSTONE_BRICKS.getActiveValue()) {
                entries.accept(ModBlocks.WEEPING_POLISHED_BLACKSTONE_BRICKS.asItem());
                entries.accept(ModBlocks.WEEPING_POLISHED_BLACKSTONE_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.WEEPING_POLISHED_BLACKSTONE_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.WEEPING_POLISHED_BLACKSTONE_BRICK_WALL.asItem());
            }

            if (ModConfig.ENABLE_BLACKSTONE_TILES.getActiveValue()) {
                entries.accept(ModBlocks.BLACKSTONE_TILES.asItem());
                entries.accept(ModBlocks.BLACKSTONE_TILE_STAIRS.asItem());
                entries.accept(ModBlocks.BLACKSTONE_TILE_SLAB.asItem());
                entries.accept(ModBlocks.BLACKSTONE_TILE_WALL.asItem());
            }

            if (ModConfig.ENABLE_BLACKSTONE_TILES.getActiveValue() && ModConfig.ENABLE_TWISTED_BLACKSTONE_TILES.getActiveValue()) {
                entries.accept(ModBlocks.TWISTED_BLACKSTONE_TILES.asItem());
                entries.accept(ModBlocks.TWISTED_BLACKSTONE_TILE_STAIRS.asItem());
                entries.accept(ModBlocks.TWISTED_BLACKSTONE_TILE_SLAB.asItem());
                entries.accept(ModBlocks.TWISTED_BLACKSTONE_TILE_WALL.asItem());
            }

            if (ModConfig.ENABLE_BLACKSTONE_TILES.getActiveValue() && ModConfig.ENABLE_WEEPING_BLACKSTONE_TILES.getActiveValue()) {
                entries.accept(ModBlocks.WEEPING_BLACKSTONE_TILES.asItem());
                entries.accept(ModBlocks.WEEPING_BLACKSTONE_TILE_STAIRS.asItem());
                entries.accept(ModBlocks.WEEPING_BLACKSTONE_TILE_SLAB.asItem());
                entries.accept(ModBlocks.WEEPING_BLACKSTONE_TILE_WALL.asItem());
            }

            boolean enableSmokyQuartzBlocks = ModConfig.ENABLE_SMOKY_QUARTZ_BLOCKS.getActiveValue();
            if (enableSmokyQuartzBlocks) {
                entries.accept(ModBlocks.NETHER_SMOKY_QUARTZ_ORE.asItem());
                entries.accept(ModItems.SMOKY_QUARTZ);
                entries.accept(ModBlocks.SMOKY_QUARTZ_BLOCK.asItem());
                entries.accept(ModBlocks.SMOKY_QUARTZ_STAIRS.asItem());
                entries.accept(ModBlocks.SMOKY_QUARTZ_SLAB.asItem());
                entries.accept(ModBlocks.SMOKY_QUARTZ_WALL.asItem());
                entries.accept(ModBlocks.CHISELED_SMOKY_QUARTZ_BLOCK.asItem());
                entries.accept(ModBlocks.SMOKY_QUARTZ_PILLAR.asItem());
            }

            boolean enableSmokyQuartzBricks = ModConfig.ENABLE_SMOKY_QUARTZ_BRICKS.getActiveValue();
            if (enableSmokyQuartzBlocks && enableSmokyQuartzBricks) {
                entries.accept(ModBlocks.SMOKY_QUARTZ_BRICKS.asItem());
                entries.accept(ModBlocks.SMOKY_QUARTZ_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.SMOKY_QUARTZ_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.SMOKY_QUARTZ_BRICK_WALL.asItem());
            }

            if (enableSmokyQuartzBlocks && ModConfig.ENABLE_SMOOTH_SMOKY_QUARTZ.getActiveValue()) {
                entries.accept(ModBlocks.SMOOTH_SMOKY_QUARTZ.asItem());
                entries.accept(ModBlocks.SMOOTH_SMOKY_QUARTZ_STAIRS.asItem());
                entries.accept(ModBlocks.SMOOTH_SMOKY_QUARTZ_SLAB.asItem());
                entries.accept(ModBlocks.SMOOTH_SMOKY_QUARTZ_WALL.asItem());
            }

            if (enableSmokyQuartzBlocks && enableSmokyQuartzBricks
                    && ModConfig.ENABLE_SMOKY_QUARTZ_TILES.getActiveValue()) {
                entries.accept(ModBlocks.SMOKY_QUARTZ_TILES);
                entries.accept(ModBlocks.SMOKY_QUARTZ_TILE_STAIRS.asItem());
                entries.accept(ModBlocks.SMOKY_QUARTZ_TILE_SLAB.asItem());
                entries.accept(ModBlocks.SMOKY_QUARTZ_TILE_WALL.asItem());
            }

            if (ModConfig.ENABLE_QUARTZ_BRICK_BLOCKS.getActiveValue()) {
                entries.accept(ModBlocks.QUARTZ_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.QUARTZ_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.QUARTZ_BRICK_WALL.asItem());
            }

            if (ModConfig.ENABLE_QUARTZ_TILES.getActiveValue()) {
                entries.accept(ModBlocks.QUARTZ_TILES.asItem());
                entries.accept(ModBlocks.QUARTZ_TILE_STAIRS.asItem());
                entries.accept(ModBlocks.QUARTZ_TILE_SLAB.asItem());
                entries.accept(ModBlocks.QUARTZ_TILE_WALL.asItem());
            }

            if (ModConfig.ENABLE_QUARTZ_WALLS.getActiveValue()) {
                entries.accept(ModBlocks.QUARTZ_WALL.asItem());
                entries.accept(ModBlocks.SMOOTH_QUARTZ_WALL.asItem());
            }

            if (ModConfig.ENABLE_BAUXITE.getActiveValue()) {
                entries.accept(ModBlocks.BAUXITE.asItem());
                entries.accept(ModBlocks.BAUXITE_SLAB.asItem());
                entries.accept(ModBlocks.BAUXITE_STAIRS.asItem());
                entries.accept(ModBlocks.BAUXITE_WALL.asItem());
            }

            if (ModConfig.ENABLE_BAUXITE.getActiveValue() && ModConfig.ENABLE_BAUXITE_BRICKS.getActiveValue()) {
                entries.accept(ModBlocks.BAUXITE_BRICKS.asItem());
                entries.accept(ModBlocks.BAUXITE_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.BAUXITE_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.BAUXITE_BRICK_WALL.asItem());
            }

            if (ModConfig.ENABLE_BAUXITE.getActiveValue() && ModConfig.ENABLE_BAUXITE_BRICKS.getActiveValue()
                    && ModConfig.ENABLE_CRACKED_BAUXITE_BRICKS.getActiveValue()) {
                entries.accept(ModBlocks.CRACKED_BAUXITE_BRICKS.asItem());
                entries.accept(ModBlocks.CRACKED_BAUXITE_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.CRACKED_BAUXITE_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.CRACKED_BAUXITE_BRICK_WALL.asItem());
            }

            if (ModConfig.ENABLE_BAUXITE.getActiveValue() && ModConfig.ENABLE_BAUXITE_BRICKS.getActiveValue()
                    && ModConfig.ENABLE_MOSSY_BAUXITE_BRICKS.getActiveValue()) {
                entries.accept(ModBlocks.MOSSY_BAUXITE_BRICKS.asItem());
                entries.accept(ModBlocks.MOSSY_BAUXITE_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.MOSSY_BAUXITE_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.MOSSY_BAUXITE_BRICK_WALL.asItem());
            }

            if (ModConfig.ENABLE_STONE_TILES.getActiveValue()) {
                entries.accept(ModBlocks.STONE_TILES.asItem());
                entries.accept(ModBlocks.STONE_TILE_SLAB.asItem());
                entries.accept(ModBlocks.STONE_TILE_STAIRS.asItem());
                entries.accept(ModBlocks.STONE_TILE_WALL.asItem());
            }

            if (ModConfig.ENABLE_STONE_TILES.getActiveValue() && ModConfig.ENABLE_CRACKED_STONE_TILES.getActiveValue()) {
                entries.accept(ModBlocks.CRACKED_STONE_TILES.asItem());
                entries.accept(ModBlocks.CRACKED_STONE_TILE_SLAB.asItem());
                entries.accept(ModBlocks.CRACKED_STONE_TILE_STAIRS.asItem());
                entries.accept(ModBlocks.CRACKED_STONE_TILE_WALL.asItem());
            }

            if (ModConfig.ENABLE_MOSSY_STONE_TILES.getActiveValue()) {
                entries.accept(ModBlocks.MOSSY_STONE_TILES.asItem());
                entries.accept(ModBlocks.MOSSY_STONE_TILE_SLAB.asItem());
                entries.accept(ModBlocks.MOSSY_STONE_TILE_STAIRS.asItem());
                entries.accept(ModBlocks.MOSSY_STONE_TILE_WALL.asItem());
            }

            if (ModConfig.ENABLE_CRACKED_STONE_BRICK_BLOCKS.getActiveValue()) {
                entries.accept(ModBlocks.CRACKED_STONE_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.CRACKED_STONE_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.CRACKED_STONE_BRICK_WALL.asItem());
            }

            if (ModConfig.ENABLE_STONE_WALLS.getActiveValue()) {
                entries.accept(ModBlocks.STONE_WALL.asItem());
            }

            if (ModConfig.ENABLE_CALCITE_BRICKS.getActiveValue()) {
                entries.accept(ModBlocks.CHISELED_POLISHED_CALCITE_BRICKS.asItem());
            }

            if (ModConfig.ENABLE_CRACKED_CALCITE_BRICKS.getActiveValue() && ModConfig.ENABLE_CALCITE_BRICKS.getActiveValue()) {
                entries.accept(ModBlocks.CRACKED_POLISHED_CALCITE_BRICKS.asItem());
                entries.accept(ModBlocks.CRACKED_POLISHED_CALCITE_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.CRACKED_POLISHED_CALCITE_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.CRACKED_POLISHED_CALCITE_BRICK_WALL.asItem());
            }

            if (ModConfig.ENABLE_MOSSY_CALCITE_BRICKS.getActiveValue() && ModConfig.ENABLE_CALCITE_BRICKS.getActiveValue()) {
                entries.accept(ModBlocks.MOSSY_POLISHED_CALCITE_BRICKS.asItem());
                entries.accept(ModBlocks.MOSSY_POLISHED_CALCITE_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.MOSSY_POLISHED_CALCITE_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.MOSSY_POLISHED_CALCITE_BRICK_WALL.asItem());
            }

            if (ModConfig.ENABLE_DRIPSTONE_BLOCKS.getActiveValue()) {
                entries.accept(ModBlocks.DRIPSTONE_STAIRS.asItem());
                entries.accept(ModBlocks.DRIPSTONE_SLAB.asItem());
                entries.accept(ModBlocks.DRIPSTONE_WALL.asItem());
            }

            boolean enablePolishedDripstone = ModConfig.ENABLE_POLISHED_DRIPSTONE.getActiveValue();
            if (enablePolishedDripstone) {
                entries.accept(ModBlocks.POLISHED_DRIPSTONE.asItem());
                entries.accept(ModBlocks.POLISHED_DRIPSTONE_STAIRS.asItem());
                entries.accept(ModBlocks.POLISHED_DRIPSTONE_SLAB.asItem());
                entries.accept(ModBlocks.POLISHED_DRIPSTONE_WALL.asItem());
            }

            boolean enableDripstoneBricks = ModConfig.ENABLE_DRIPSTONE_BRICKS.getActiveValue();
            if (enablePolishedDripstone && enableDripstoneBricks) {
                entries.accept(ModBlocks.DRIPSTONE_BRICKS.asItem());
                entries.accept(ModBlocks.DRIPSTONE_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.DRIPSTONE_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.DRIPSTONE_BRICK_WALL.asItem());
                entries.accept(ModBlocks.CHISELED_DRIPSTONE_BRICKS.asItem());
            }

            if (enablePolishedDripstone && enableDripstoneBricks
                    && ModConfig.ENABLE_CRACKED_DRIPSTONE_BRICKS.getActiveValue()) {
                entries.accept(ModBlocks.CRACKED_DRIPSTONE_BRICKS.asItem());
                entries.accept(ModBlocks.CRACKED_DRIPSTONE_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.CRACKED_DRIPSTONE_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.CRACKED_DRIPSTONE_BRICK_WALL.asItem());
            }

            if (enablePolishedDripstone && enableDripstoneBricks
                    && ModConfig.ENABLE_MOSSY_DRIPSTONE_BRICKS.getActiveValue()) {
                entries.accept(ModBlocks.MOSSY_DRIPSTONE_BRICKS.asItem());
                entries.accept(ModBlocks.MOSSY_DRIPSTONE_BRICK_STAIRS.asItem());
                entries.accept(ModBlocks.MOSSY_DRIPSTONE_BRICK_SLAB.asItem());
                entries.accept(ModBlocks.MOSSY_DRIPSTONE_BRICK_WALL.asItem());
            }

            boolean enableDripstoneTiles = ModConfig.ENABLE_MOSSY_DRIPSTONE_BRICKS.getActiveValue();
            if (enablePolishedDripstone && enableDripstoneBricks && enableDripstoneTiles) {
                entries.accept(ModBlocks.DRIPSTONE_TILES.asItem());
                entries.accept(ModBlocks.DRIPSTONE_TILE_STAIRS.asItem());
                entries.accept(ModBlocks.DRIPSTONE_TILE_SLAB.asItem());
                entries.accept(ModBlocks.DRIPSTONE_TILE_WALL.asItem());
            }

            if (enablePolishedDripstone && enableDripstoneBricks && enableDripstoneTiles
                    && ModConfig.ENABLE_CRACKED_DRIPSTONE_TILES.getActiveValue()) {
                entries.accept(ModBlocks.CRACKED_DRIPSTONE_TILES.asItem());
                entries.accept(ModBlocks.CRACKED_DRIPSTONE_TILE_STAIRS.asItem());
                entries.accept(ModBlocks.CRACKED_DRIPSTONE_TILE_SLAB.asItem());
                entries.accept(ModBlocks.CRACKED_DRIPSTONE_TILE_WALL.asItem());
            }

            if (enablePolishedDripstone && enableDripstoneBricks && enableDripstoneTiles
                    && ModConfig.ENABLE_MOSSY_DRIPSTONE_TILES.getActiveValue()) {
                entries.accept(ModBlocks.MOSSY_DRIPSTONE_TILES.asItem());
                entries.accept(ModBlocks.MOSSY_DRIPSTONE_TILE_STAIRS.asItem());
                entries.accept(ModBlocks.MOSSY_DRIPSTONE_TILE_SLAB.asItem());
                entries.accept(ModBlocks.MOSSY_DRIPSTONE_TILE_WALL.asItem());
            }

            if (ModConfig.ENABLE_PACKED_SNOW.getActiveValue()) {
                entries.accept(ModBlocks.PACKED_SNOW.asItem());
                entries.accept(ModBlocks.PACKED_SNOW_STAIRS.asItem());
                entries.accept(ModBlocks.PACKED_SNOW_SLAB.asItem());
                entries.accept(ModBlocks.PACKED_SNOW_WALL.asItem());
            }

            if (ModConfig.ENABLE_DIRT_SLABS.getActiveValue()) {
                entries.accept(ModBlocks.GRASS_SLAB.asItem());
                entries.accept(ModBlocks.PODZOL_SLAB.asItem());
                entries.accept(ModBlocks.MYCELIUM_SLAB.asItem());
                entries.accept(ModBlocks.DIRT_PATH_SLAB.asItem());
                entries.accept(ModBlocks.DIRT_SLAB.asItem());
                entries.accept(ModBlocks.ROOTED_DIRT_SLAB.asItem());
                entries.accept(ModBlocks.COARSE_DIRT_SLAB.asItem());
            }

            if (ModConfig.ENABLE_PURPLE_MUSHROOMS.getActiveValue()) {
                entries.accept(ModBlocks.PURPLE_MUSHROOM_BLOCK.asItem());
            }

            if (ModConfig.ENABLE_CATTAILS.getActiveValue()) {
                entries.accept(ModBlocks.CATTAIL.asItem());
            }

            if (ModConfig.ENABLE_BOG_BLOSSOMS.getActiveValue()) {
                entries.accept(ModBlocks.BOG_BLOSSOM.asItem());
            }

            boolean enableEnderPlants = ModConfig.ENABLE_ENDER_PLANTS.getActiveValue();
            if (enableEnderPlants) {
                entries.accept(ModBlocks.SNAPDRAGON.asItem());
                entries.accept(ModBlocks.SHORT_ENDER_GRASS.asItem());
            }

            boolean enablePurpleMushrooms = ModConfig.ENABLE_PURPLE_MUSHROOMS.getActiveValue();
            if (enablePurpleMushrooms) {
                entries.accept(ModBlocks.PURPLE_MUSHROOM.asItem());
            }

            boolean enableBloodKelp = ModConfig.ENABLE_BLOOD_KELP.getActiveValue();
            if (enableBloodKelp) {
                entries.accept(ModBlocks.DRIED_BLOOD_KELP_BLOCK);
                entries.accept(ModBlocks.BLOOD_KELP_LANTERN);
                entries.accept(ModItems.BLOOD_KELP_SEED_CLUSTER);
                entries.accept(ModItems.BLOOD_KELP);
                entries.accept(ModItems.DRIED_BLOOD_KELP);
            }

            boolean enableGreenOnion = ModConfig.ENABLE_GREEN_ONIONS.getActiveValue();
            if (enableGreenOnion) {
                entries.accept(ModBlocks.WILD_GREEN_ONIONS.asItem());
                entries.accept(ModItems.GREEN_ONION_SEEDS);
                entries.accept(ModItems.GREEN_ONION);
            }

            if (ModConfig.ENABLE_CARAMEL_APPLE.getActiveValue()) {
                entries.accept(ModItems.CARAMEL);
                entries.accept(ModBlocks.CARAMEL_BLOCK.asItem());
            }

            boolean enableForestsBounty = ModConfig.ENABLE_FORESTS_BOUNTY.getActiveValue();
            if (enableForestsBounty) {
                entries.accept(ModItems.SPRUCE_CONE);
            }

            if (ModConfig.ENABLE_NOODLE_SOUP.getActiveValue()) {
                entries.accept(ModItems.NOODLES);
            }

            boolean enableWitchsCradles = ModConfig.ENABLE_WITCHS_CRADLES.getActiveValue();
            if (enableWitchsCradles) {
                entries.accept(ModItems.WITCHS_CRADLE_BRANCH);
            }

            if (ModConfig.ENABLE_BLUEBERRIES.getActiveValue()) {
                entries.accept(ModItems.BLUEBERRIES);
            }

            boolean enableCindersnapBerries = ModConfig.ENABLE_CINDERSNAP_BERRIES.getActiveValue();
            if (enableCindersnapBerries) {
                entries.accept(ModItems.CINDERSNAP_BERRIES);
            }

            boolean enableFrostbiteBerries = ModConfig.ENABLE_FROSTBITE_BERRIES.getActiveValue();
            if (enableFrostbiteBerries) {
                entries.accept(ModItems.FROSTBITE_BERRIES);
            }

            if (ModConfig.ENABLE_FRIED_EGG.getActiveValue()) {
                entries.accept(ModItems.FRIED_EGG);
            }

            if (ModConfig.ENABLE_CARAMEL_APPLE.getActiveValue()) {
                entries.accept(ModItems.CARAMEL_APPLE);
            }

            if (ModConfig.ENABLE_FORESTS_BOUNTY.getActiveValue()) {
                entries.accept(ModItems.FORESTS_BOUNTY);
            }

            if (ModConfig.ENABLE_NOODLE_SOUP.getActiveValue()) {
                entries.accept(ModItems.NOODLE_SOUP);
            }

            if (ModConfig.ENABLE_HOGLIN_STEW.getActiveValue()) {
                entries.accept(ModItems.HOGLIN_STEW);
            }

            if (ModConfig.ENABLE_WITCHS_CRADLES.getActiveValue()) {
                entries.accept(ModItems.WITCHS_CRADLE_SOUP);
            }

            if (ModConfig.ENABLE_PUDDING.getActiveValue()) {
                entries.accept(ModItems.BERRY_PUDDING);
                entries.accept(ModItems.PUDDING);
            }

            if (ModConfig.ENABLE_FROSTBITE_BERRIES.getActiveValue() && ModConfig.ENABLE_WARPED_FORAGE_MIX.getActiveValue()) {
                entries.accept(ModItems.WARPED_FORAGE_MIX);
            }

            if (enableCindersnapBerries && ModConfig.ENABLE_CRIMSON_FORAGE_MIX.getActiveValue()) {
                entries.accept(ModItems.CRIMSON_FORAGE_MIX);
            }

            boolean enableBlueberries = ModConfig.ENABLE_BLUEBERRIES.getActiveValue();
            if (enableBlueberries && ModConfig.ENABLE_BLUEBERRY_JUICE.getActiveValue()) {
                entries.accept(ModItems.BLUEBERRY_JUICE);
            }

            if (ModConfig.ENABLE_SWEET_BERRY_JUICE.getActiveValue()) {
                entries.accept(ModItems.SWEET_BERRY_JUICE);
            }

            if (ModConfig.ENABLE_CINDERSNAP_BERRY_JUICE.getActiveValue() && ModConfig.ENABLE_CINDERSNAP_BERRIES.getActiveValue()) {
                entries.accept(ModItems.CINDERSNAP_BERRY_JUICE);
            }

            if (ModConfig.ENABLE_FROSTBITE_BERRY_JUICE.getActiveValue() && ModConfig.ENABLE_FROSTBITE_BERRIES.getActiveValue()) {
                entries.accept(ModItems.FROSTBITE_BERRY_JUICE);
            }

            if (ModConfig.ENABLE_BLUEBERRIES.getActiveValue() && ModConfig.ENABLE_BLUEBERRY_PIE.getActiveValue()) {
                entries.accept(ModBlocks.BLUEBERRY_PIE.asItem());
            }

            if (ModConfig.ENABLE_SWEET_BERRY_PIE.getActiveValue()) {
                entries.accept(ModBlocks.SWEET_BERRY_PIE.asItem());
            }

            if (ModConfig.ENABLE_CHOCOLATE_CAKE.getActiveValue()) {
                entries.accept(ModBlocks.CHOCOLATE_CAKE.asItem());
            }

            if (ModConfig.ENABLE_RED_VELVET_CAKE.getActiveValue()) {
                entries.accept(ModBlocks.RED_VELVET_CAKE.asItem());
            }

            if (enableBlueberries) {
                entries.accept(ModBlocks.BLUEBERRY_CRATE.asItem());
            }

            if (enableGreenOnion) {
                entries.accept(ModBlocks.GREEN_ONION_CRATE.asItem());
                entries.accept(ModBlocks.GREEN_ONION_SEEDS_BAG.asItem());
            }

            if (enableWitchsCradles) {
                entries.accept(ModBlocks.WITCHS_CRADLE_CRATE.asItem());
            }

            if (enableFrostbiteBerries) {
                entries.accept(ModBlocks.FROSTBITE_BERRY_CRATE.asItem());
            }

            if (enableCindersnapBerries) {
                entries.accept(ModBlocks.CINDERSNAP_BERRY_CRATE.asItem());
            }

            if (enableBloodKelp) {
                entries.accept(ModBlocks.BLOOD_KELP_CRATE.asItem());
                entries.accept(ModBlocks.BLOOD_KELP_SEED_CLUSTER_BAG.asItem());
            }

            if (enableForestsBounty) {
                entries.accept(ModBlocks.SPRUCE_CONE_CRATE.asItem());
            }

            if (enablePurpleMushrooms) {
                entries.accept(ModBlocks.PURPLE_MUSHROOM_CRATE.asItem());
            }

            if (enableEnderPlants) {
                entries.accept(ModBlocks.SNAPDRAGON_CRATE.asItem());
            }
        });
    }
}
