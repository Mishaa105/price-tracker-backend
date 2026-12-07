package io.github.Mishaa105.price_tracker.service.update;

import io.github.Mishaa105.price_tracker.config.Executor;
import io.github.Mishaa105.price_tracker.dto.product.ProductResponse;
import io.github.Mishaa105.price_tracker.dto.product.genre.ProductGenresResponse;
import io.github.Mishaa105.price_tracker.dto.product.language.ProductLanguagesResponse;
import io.github.Mishaa105.price_tracker.dto.product.media.ProductMediaResponse;
import io.github.Mishaa105.price_tracker.dto.product.metadata.ProductMetadataResponse;
import io.github.Mishaa105.price_tracker.dto.product.offer.Args;
import io.github.Mishaa105.price_tracker.dto.product.offer.ProductOfferResponse;
import io.github.Mishaa105.price_tracker.enums.graphql.GenreEnum;
import io.github.Mishaa105.price_tracker.enums.graphql.PlatformEnum;
import io.github.Mishaa105.price_tracker.enums.graphql.ProductTypeEnum;
import io.github.Mishaa105.price_tracker.enums.graphql.SortByEnum;
import io.github.Mishaa105.price_tracker.enums.regions.Regions;
import io.github.Mishaa105.price_tracker.infrastructure.client.GraphQlUrlBuilder;
import io.github.Mishaa105.price_tracker.infrastructure.client.PlayStationClient;
import io.github.Mishaa105.price_tracker.infrastructure.extractor.fetcher.CatalogDataFetcher;
import io.github.Mishaa105.price_tracker.infrastructure.extractor.fetcher.ProductDataFetcher;
import io.github.Mishaa105.price_tracker.infrastructure.saver.playstation.batch.BatchBuilder;
import io.github.Mishaa105.price_tracker.infrastructure.saver.playstation.batch.BatchSaver;
import io.github.Mishaa105.price_tracker.infrastructure.saver.playstation.batch.ProductAggregate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.ExecutorService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayStationDataUpdateServiceTest {
    @Mock
    private CatalogDataFetcher catalogDataFetcher;

    @Mock
    private PlayStationClient playStationClient;

    @Mock
    private ProductDataFetcher productDataFetcher;

    @Mock
    private GraphQlUrlBuilder urlBuilder;

    @Mock
    private BatchBuilder batchBuilder;

    @Mock
    private BatchSaver batchSaver;

    @Mock
    private Executor executor;

    @Mock
    private ExecutorService executorService;

    @InjectMocks
    private PlayStationDataUpdateService updateService;

    @Test
    void updatePaginatesAndSavesOnlyCompleteUniqueProducts() {
        String locale = Regions.US.getLocaleHeaderCode();
        String region = Regions.US.getRegionCode();
        String firstId = "game-first-001";
        String secondId = "game-next-0002";
        String incompleteId = "game-partial-3";
        String failedId = "game-failed-04";
        var firstResponse = completeResponse(firstId);
        var secondResponse = completeResponse(secondId);
        var incompleteResponse = new ProductResponse(null, null, null, null, null);
        var firstBatch = List.of(new ProductAggregate());
        var secondBatch = List.of(new ProductAggregate());
        when(urlBuilder.buildProductsUrl(ProductTypeEnum.PS5, PlatformEnum.PS5,
                SortByEnum.NAME_A_Z, GenreEnum.ACTION, 1000, 0)).thenReturn("first-url");
        when(urlBuilder.buildProductsUrl(ProductTypeEnum.PS5, PlatformEnum.PS5,
                SortByEnum.NAME_A_Z, GenreEnum.ACTION, 1000, 1000)).thenReturn("second-url");
        when(urlBuilder.buildProductsUrl(ProductTypeEnum.PS5, PlatformEnum.PS5,
                SortByEnum.NAME_A_Z, GenreEnum.ACTION, 1000, 2000)).thenReturn("last-url");
        when(playStationClient.getData(any(), anyString())).thenReturn("empty-response");
        when(playStationClient.getData("first-url", locale)).thenReturn("first-response");
        when(playStationClient.getData("second-url", locale)).thenReturn("second-response");
        when(catalogDataFetcher.getListOfProductsId("empty-response")).thenReturn(List.of());
        when(catalogDataFetcher.getListOfProductsId("first-response"))
                .thenReturn(List.of("concept", firstId, incompleteId, failedId));
        when(catalogDataFetcher.getListOfProductsId("second-response")).thenReturn(List.of(firstId, secondId));
        when(productDataFetcher.getProductResponse(region, firstId)).thenReturn(firstResponse);
        when(productDataFetcher.getProductResponse(region, secondId)).thenReturn(secondResponse);
        when(productDataFetcher.getProductResponse(region, incompleteId)).thenReturn(incompleteResponse);
        when(productDataFetcher.getProductResponse(region, failedId))
                .thenThrow(new IllegalStateException("Product unavailable"));
        when(batchBuilder.buildBatch(List.of(firstResponse))).thenReturn(firstBatch);
        when(batchBuilder.buildBatch(List.of(secondResponse))).thenReturn(secondBatch);
        when(executor.virtualThreadExecutor()).thenReturn(executorService);
        doAnswer(call -> {
            call.getArgument(0, Runnable.class).run();
            return null;
        }).when(executorService).execute(any(Runnable.class));

        updateService.startFullDbUpdate();

        verify(productDataFetcher).getProductResponse(region, firstId);
        verify(productDataFetcher).getProductResponse(region, secondId);
        verify(productDataFetcher).getProductResponse(region, incompleteId);
        verify(productDataFetcher).getProductResponse(region, failedId);
        verifyNoMoreInteractions(productDataFetcher);
        var order = inOrder(playStationClient, batchSaver);
        order.verify(playStationClient).getData("first-url", locale);
        order.verify(batchSaver).saveBatchToDb(firstBatch);
        order.verify(playStationClient).getData("second-url", locale);
        order.verify(batchSaver).saveBatchToDb(secondBatch);
        order.verify(playStationClient).getData("last-url", locale);
        verifyNoMoreInteractions(batchSaver);
    }

    private static ProductResponse completeResponse(String productId) {
        return new ProductResponse(new ProductOfferResponse(
                new Args(productId), null),
                new ProductMediaResponse(null), new ProductMetadataResponse(null),
                new ProductGenresResponse(null), new ProductLanguagesResponse(null));
    }
}
