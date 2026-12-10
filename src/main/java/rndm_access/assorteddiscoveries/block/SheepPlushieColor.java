package rndm_access.assorteddiscoveries.block;

public enum SheepPlushieColor {
    WHITE("white", 16383998),
    ORANGE("orange", 16351261),
    MAGENTA("magenta", 13061821),
    LIGHT_BLUE( "light_blue", 3847130),
    YELLOW("yellow", 16701501),
    LIME("lime", 8439583),
    PINK("pink", 15961002),
    GRAY("gray", 4673362),
    LIGHT_GRAY("light_gray", 10329495),
    CYAN("cyan", 1481884),
    PURPLE("purple", 8991416),
    BLUE("blue", 3949738),
    BROWN("brown", 8606770),
    GREEN("green", 6192150),
    RED("red", 11546150),
    BLACK("black", 1908001);

    private final int textureColor;
    private final String name;

    SheepPlushieColor(String name, int textureColor) {
        this.textureColor = textureColor;
        this.name = name;
    }

    public int getTextureColor() {
        return textureColor;
    }

    public String getName() {
        return name;
    }
}
