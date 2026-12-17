package rndm_access.assorteddiscoveries.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import rndm_access.assorteddiscoveries.AssortedDiscoveries;

public final class ModBlockTags {
    public static final TagKey<Block> END_BONE_MEALABLE_BLOCKS = of("end_bone_mealable_blocks");
    public static final TagKey<Block> SUPPORTS_SNAPDRAGON = of("supports_snapdragon");
    public static final TagKey<Block> SUPPORTS_ENDER_GRASS = of("supports_ender_grass");
    public static final TagKey<Block> SUPPORTS_CINDERSNAP_BERRY_BUSH = of("supports_cindersnap_berry_bush");
    public static final TagKey<Block> SUPPORTS_FROSTBITE_BERRY_BUSH = of("supports_frostbite_berry_bush");
    public static final TagKey<Block> OVERWORLD_PLANTER_BOXES = of("overworld_planter_boxes");
    public static final TagKey<Block> NETHER_PLANTER_BOXES = of("nether_planter_boxes");
    public static final TagKey<Block> WOODEN_WALLS = of("wooden_walls");
    public static final TagKey<Block> SNOW_WALLS = of("snow_walls");
    public static final TagKey<Block> SOIL_SLABS = of("soil_slabs");
    public static final TagKey<Block> MYCELIUM_SPREAD_SOURCES = of("mycelium_spread_sources");
    public static final TagKey<Block> PODZOL_SPREAD_SOURCES = of("podzol_spread_sources");

    private ModBlockTags() {}

    private static TagKey<Block> of(String name) {
        return TagKey.create(Registries.BLOCK, AssortedDiscoveries.makeModId(name));
    }
}
