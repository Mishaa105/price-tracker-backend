package io.github.Mishaa105.price_tracker.infrastructure.extractor.fetcher;

import io.github.Mishaa105.price_tracker.dto.product.ProductResponse;
import io.github.Mishaa105.price_tracker.infrastructure.client.JsoupClient;
import io.github.Mishaa105.price_tracker.infrastructure.extractor.impl.ProductGenresExtractor;
import io.github.Mishaa105.price_tracker.infrastructure.extractor.impl.ProductLanguagesExtractor;
import io.github.Mishaa105.price_tracker.infrastructure.extractor.impl.ProductMediaExtractor;
import io.github.Mishaa105.price_tracker.infrastructure.extractor.impl.ProductMetadataExtractor;
import io.github.Mishaa105.price_tracker.infrastructure.extractor.impl.ProductOfferExtractor;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductDataFetcherTest {
    private static final String REGION = "/en-us/";
    private static final String PRODUCT_ID = "game-first-001";

    @Mock
    private JsoupClient client;

    private ProductDataFetcher fetcher;

    @BeforeEach
    void setUp() {
        var mapper = new ObjectMapper();
        fetcher = new ProductDataFetcher(client, new ProductOfferExtractor(mapper),
                new ProductMediaExtractor(mapper), new ProductMetadataExtractor(mapper),
                new ProductLanguagesExtractor(mapper), new ProductGenresExtractor(mapper));
    }

    @Test
    void getProductResponseReadsEmbeddedProductSections() {
        var page = Jsoup.parse("""
                <script id="env:offers">
                  {"args":{"productId":"game-first-001"},"cache":{
                    "Product:game-first-001":{"name":"Sample Game","invariantName":"Sample Game"},
                    "GameCTA:deal":{"price":{"originalPriceFormatted":"$39.99","basePriceValue":3999,
                      "discountedValue":1999,"currencyCode":"USD","membershipType":"PS Plus"}}
                  }}
                </script>
                <script id="env:media">
                  {"cache":{"Product:game-first-001":{"media":[
                    {"url":"https://example.com/cover.jpg","type":"MASTER"}
                  ]}}}
                </script>
                <script id="env:metadata">
                  {"cache":{"Product:game-first-001":{"platforms":["PS5"],"showRatingInfo":true}}}
                </script>
                <script id="env:genres">
                  {"cache":{"Product:game-first-001":{"localizedGenres":[{"value":"Action"}]}}}
                </script>
                <script id="env:languages">
                  {"cache":{"Product:game-first-001":{"spokenLanguagesByPlatform":[
                    {"platform":"PS5","spokenLanguages":["English"]}
                  ]}}}
                </script>
                """);
        when(client.loadHtmlPage(REGION, JsoupClient.RequestType.PRODUCT, PRODUCT_ID)).thenReturn(page);

        ProductResponse response = fetcher.getProductResponse(REGION, PRODUCT_ID);

        assertThat(response.offerResponse().getId()).isEqualTo(PRODUCT_ID);
        assertThat(response.offerResponse().getListOfAvailablePriceData()).singleElement()
                .satisfies(price -> {
                    assertThat(price.basePriceValue()).isEqualTo(3999);
                    assertThat(price.discountedValue()).isEqualTo(1999);
                    assertThat(price.currencyCode()).isEqualTo("USD");
                });
        assertThat(response.mediaResponse().getPreviewUrl()).isEqualTo("https://example.com/cover.jpg");
        assertThat(response.metadataResponse().getPlatforms()).containsExactly("PS5");
        assertThat(response.genresResponse().getGenres()).containsExactly("Action");
        assertThat(response.languagesResponse()).isNotNull();
    }

    @Test
    void getProductResponseLeavesMalformedOrMissingSectionsEmpty() {
        var page = Jsoup.parse("""
                <script id="env:offers">{"originalPriceFormatted":</script>
                <script id="env:genres">
                  {"cache":{"Product:game-first-001":{"localizedGenres":[{"value":"Action"}]}}}
                </script>
                """);
        when(client.loadHtmlPage(REGION, JsoupClient.RequestType.PRODUCT, PRODUCT_ID)).thenReturn(page);

        ProductResponse response = fetcher.getProductResponse(REGION, PRODUCT_ID);

        assertThat(response.offerResponse()).isNull();
        assertThat(response.mediaResponse()).isNull();
        assertThat(response.genresResponse().getGenres()).containsExactly("Action");
    }

    @Test
    void getProductResponseReturnsNullWhenPageIsUnavailable() {
        when(client.loadHtmlPage(REGION, JsoupClient.RequestType.PRODUCT, PRODUCT_ID)).thenReturn(null);

        ProductResponse response = fetcher.getProductResponse(REGION, PRODUCT_ID);

        assertThat(response).isNull();
    }
}
