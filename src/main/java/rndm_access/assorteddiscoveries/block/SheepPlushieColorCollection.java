package rndm_access.assorteddiscoveries.block;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Group;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.apache.commons.lang3.function.TriFunction;

import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

public record SheepPlushieColorCollection<T>(T white, T orange, T magenta, T lightBlue, T yellow, T lime, T pink,
                                             T gray, T lightGray, T cyan, T purple, T blue, T brown, T green,
                                             T red, T black) implements Group<T> {
    public static final SheepPlushieColorCollection<SheepPlushieColor> VALUES = new SheepPlushieColorCollection<>(
            SheepPlushieColor.WHITE, SheepPlushieColor.ORANGE,
            SheepPlushieColor.MAGENTA, SheepPlushieColor.LIGHT_BLUE, SheepPlushieColor.YELLOW,
            SheepPlushieColor.LIME, SheepPlushieColor.PINK, SheepPlushieColor.GRAY,
            SheepPlushieColor.LIGHT_GRAY, SheepPlushieColor.CYAN, SheepPlushieColor.PURPLE,
            SheepPlushieColor.BLUE, SheepPlushieColor.BROWN, SheepPlushieColor.GREEN,
            SheepPlushieColor.RED, SheepPlushieColor.BLACK
    );
    public static final SheepPlushieColorCollection<String> NAMES = VALUES.map(SheepPlushieColor::getName);

    public static <T> SheepPlushieColorCollection<T> create(final T value) {
        return new SheepPlushieColorCollection<>(value, value, value, value, value, value, value, value, value,
                value, value, value, value, value, value, value);
    }

    public static <B extends Block, Id> SheepPlushieColorCollection<Block> registerBlocks(
            final SheepPlushieColorCollection<Id> ids,
            final TriFunction<Id, Function<BlockBehaviour.Properties, Block>,
                    BlockBehaviour.Properties, Block> register, final BiFunction<SheepPlushieColor,
                    BlockBehaviour.Properties, B> colorBlockFactory, final Function<SheepPlushieColor,
                    BlockBehaviour.Properties> propertiesSupplier) {
        return zipMap(VALUES, ids, (color, id) -> register.apply(id, (p) ->
                colorBlockFactory.apply(color, p), propertiesSupplier.apply(color)));
    }

    public static SheepPlushieColorCollection<String> prefixWithColor(final SheepPlushieColorCollection<String> ids) {
        return zipMap(NAMES, ids, (color, id) -> color + "_" + id);
    }

    public List<T> asList() {
        ImmutableList.Builder<T> builder = ImmutableList.builderWithExpectedSize(16);
        Objects.requireNonNull(builder);
        this.forEach(builder::add);
        return builder.build();
    }

    public void forEach(final Consumer<T> consumer) {
        consumer.accept(this.white);
        consumer.accept(this.orange);
        consumer.accept(this.magenta);
        consumer.accept(this.lightBlue);
        consumer.accept(this.yellow);
        consumer.accept(this.lime);
        consumer.accept(this.pink);
        consumer.accept(this.gray);
        consumer.accept(this.lightGray);
        consumer.accept(this.cyan);
        consumer.accept(this.purple);
        consumer.accept(this.blue);
        consumer.accept(this.brown);
        consumer.accept(this.green);
        consumer.accept(this.red);
        consumer.accept(this.black);
    }

    public <U> SheepPlushieColorCollection<U> map(final Function<T, U> mapper) {
        return new SheepPlushieColorCollection<>(
                mapper.apply(this.white), mapper.apply(this.orange),
                mapper.apply(this.magenta), mapper.apply(this.lightBlue), mapper.apply(this.yellow),
                mapper.apply(this.lime), mapper.apply(this.pink), mapper.apply(this.gray), mapper.apply(this.lightGray),
                mapper.apply(this.cyan), mapper.apply(this.purple), mapper.apply(this.blue), mapper.apply(this.brown),
                mapper.apply(this.green), mapper.apply(this.red), mapper.apply(this.black)
        );
    }

    public static <T, U, R> SheepPlushieColorCollection<R> zipMap(
            final SheepPlushieColorCollection<T> first, final SheepPlushieColorCollection<U> second,
            final BiFunction<T, U, R> operation) {
        return VALUES.map(color -> operation.apply(first.pick(color), second.pick(color)));
    }

    public T pick(final SheepPlushieColor dyeColor) {
        return switch (dyeColor) {
            case WHITE -> this.white;
            case ORANGE -> this.orange;
            case MAGENTA -> this.magenta;
            case LIGHT_BLUE -> this.lightBlue;
            case YELLOW -> this.yellow;
            case LIME -> this.lime;
            case PINK -> this.pink;
            case GRAY -> this.gray;
            case LIGHT_GRAY -> this.lightGray;
            case CYAN -> this.cyan;
            case PURPLE -> this.purple;
            case BLUE -> this.blue;
            case BROWN -> this.brown;
            case GREEN -> this.green;
            case RED -> this.red;
            case BLACK -> this.black;
        };
    }
}

