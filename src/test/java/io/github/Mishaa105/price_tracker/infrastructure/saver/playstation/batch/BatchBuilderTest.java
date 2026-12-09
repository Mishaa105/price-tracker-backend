package io.github.Mishaa105.price_tracker.infrastructure.saver.playstation.batch;

import io.github.Mishaa105.price_tracker.dto.product.ProductResponse;
import io.github.Mishaa105.price_tracker.dto.product.genre.ProductGenresResponse;
import io.github.Mishaa105.price_tracker.dto.product.language.LanguageCache;
import io.github.Mishaa105.price_tracker.dto.product.language.LanguageData;
import io.github.Mishaa105.price_tracker.dto.product.language.ProductLanguagesResponse;
import io.github.Mishaa105.price_tracker.dto.product.language.ScreenLanguagesByPlatform;
import io.github.Mishaa105.price_tracker.dto.product.language.SpokenLanguagesByPlatform;
import io.github.Mishaa105.price_tracker.dto.product.media.ProductMediaResponse;
import io.github.Mishaa105.price_tracker.dto.product.metadata.Metadata;
import io.github.Mishaa105.price_tracker.dto.product.metadata.MetadataCache;
import io.github.Mishaa105.price_tracker.dto.product.metadata.ProductMetadataResponse;
import io.github.Mishaa105.price_tracker.dto.product.offer.Args;
import io.github.Mishaa105.price_tracker.dto.product.offer.GameName;
import io.github.Mishaa105.price_tracker.dto.product.offer.OfferCache;
import io.github.Mishaa105.price_tracker.dto.product.offer.PriceData;
import io.github.Mishaa105.price_tracker.dto.product.offer.PriceDto;
import io.github.Mishaa105.price_tracker.dto.product.offer.ProductOfferResponse;
import io.github.Mishaa105.price_tracker.entity.CurrentPrice;
import io.github.Mishaa105.price_tracker.entity.Language;
import io.github.Mishaa105.price_tracker.entity.Price;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

class BatchBuilderTest
{
    @Test
    void buildBatchLinksRegionalPricesAndPlatformLanguagesToProduct()
    {
        String productId = "game-first-001";
        var discount = new PriceData(new PriceDto(3999, 1999, "USD", "PS Plus", "2026-12-31"));
        var regular = new PriceData(new PriceDto(14999, null, "PLN", null, null));
        var offer = new ProductOfferResponse(new Args(productId),
                new OfferCache(Map.of(productId, new GameName("Sample Game", "Sample Game")),
                        Map.of("discount", discount, "regular", regular)));
        var metadata = new Metadata(null, Set.of("PS5"), "Full game", null, "Publisher", null, null);
        var languageData = new LanguageData(
                Set.of(new SpokenLanguagesByPlatform("PS5", Set.of("English")),
                        new SpokenLanguagesByPlatform("PS4", Set.of("German"))),
                Set.of(new ScreenLanguagesByPlatform("PS5", Set.of("French"))));
        var response = new ProductResponse(offer, new ProductMediaResponse(null),
                new ProductMetadataResponse(new MetadataCache(Map.of(productId, metadata))),
                new ProductGenresResponse(null),
                new ProductLanguagesResponse(new LanguageCache(Map.of(productId, languageData))));

        ProductAggregate aggregate = new BatchBuilder().buildBatch(List.of(response)).getFirst();

        assertThat(aggregate.getProducts()).hasSize(1);
        var product = aggregate.getProducts().getFirst();
        assertThat(product.getProductId()).isEqualTo(productId);
        assertThat(product.getLanguages()).extracting(Language::getLanguage, Language::getType)
                .containsExactlyInAnyOrder(tuple("English", "SPOKEN"), tuple("French", "SCREEN"));
        assertThat(aggregate.getCurrentPrices())
                .extracting(CurrentPrice::getProduct, CurrentPrice::getOriginalPrice, CurrentPrice::getDiscountPrice,
                        price -> price.getPriceCurrencyCode().getCurrency())
                .containsExactlyInAnyOrder(tuple(product, 3999, 1999, "USD"), tuple(product, 14999, null, "PLN"));
        assertThat(aggregate.getPrices())
                .extracting(Price::getProduct, Price::getOriginalPrice, Price::getDiscountPrice,
                        price -> price.getPriceCurrencyCode().getCurrency())
                .containsExactlyInAnyOrder(tuple(product, 3999, 1999, "USD"), tuple(product, 14999, null, "PLN"));
    }
}
