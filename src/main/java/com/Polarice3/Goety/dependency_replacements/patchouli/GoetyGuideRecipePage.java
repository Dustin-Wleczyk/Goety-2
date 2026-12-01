package com.Polarice3.Goety.dependency_replacements.patchouli;

import com.Polarice3.Goety.Goety;
import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.BookNoneCondition;
import com.klikli_dev.modonomicon.book.page.BookTextPage;
import com.klikli_dev.modonomicon.data.BookPageType;
import com.klikli_dev.modonomicon.registry.BookPageTypeRegistry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

import java.util.Locale;

public final class GoetyGuideRecipePage extends BookTextPage {
    public enum Kind {
        RITUAL, CAULDRON, BRAZIER, CATALYST, SACRIFICE;

        public final Identifier id = Goety.location(name().toLowerCase(Locale.ROOT));
        private BookPageType<GoetyGuideRecipePage> type;
    }

    private record Contents(String id, String recipe, BookTextHolder title, BookTextHolder text, BookCondition condition) {
        private static final BookTextHolder EMPTY = new BookTextHolder("");
        private static final MapCodec<Contents> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.fieldOf("id").forGetter(Contents::id),
                Codec.STRING.fieldOf("recipe").forGetter(Contents::recipe),
                BookTextHolder.CODEC.optionalFieldOf("title", EMPTY).forGetter(Contents::title),
                BookTextHolder.CODEC.optionalFieldOf("text", EMPTY).forGetter(Contents::text),
                BookCondition.CODEC.optionalFieldOf("condition", new BookNoneCondition()).forGetter(Contents::condition)
        ).apply(instance, Contents::new));
    }

    private final Kind kind;
    private final Contents contents;

    private GoetyGuideRecipePage(Kind kind, Contents contents) {
        super(contents.title(), contents.text(), true, false, contents.id(), contents.condition());
        this.kind = kind;
        this.contents = contents;
    }

    public static void register() {
        for (Kind kind : Kind.values()) {
            var codec = Contents.CODEC.xmap(contents -> new GoetyGuideRecipePage(kind, contents), page -> page.contents);
            kind.type = BookPageTypeRegistry.register(kind.id, codec, ByteBufCodecs.fromCodecWithRegistries(codec.codec()));
        }
    }

    public Kind kind() {
        return this.kind;
    }

    public String recipe() {
        return this.contents.recipe();
    }

    @Override
    public BookPageType<?> type() {
        return this.kind.type;
    }
}
