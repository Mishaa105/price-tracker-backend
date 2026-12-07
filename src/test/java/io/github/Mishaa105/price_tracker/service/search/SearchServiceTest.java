package io.github.Mishaa105.price_tracker.service.search;

import io.github.Mishaa105.price_tracker.service.search.engine.ProductSearchEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest
{
    private static final String QUERY = "Astro Bot";

    @Mock
    private ProductSearchEngine storeSearch;

    @Mock
    private ProductSearchEngine databaseSearch;

    private SearchService searchService;

    @BeforeEach
    void setUp()
    {
        searchService = new SearchService(storeSearch, databaseSearch);
    }

    @Test
    void searchReturnsStoreResultsWhenStoreIsAvailable()
    {
        when(storeSearch.search(QUERY)).thenReturn(List.of("store-id"));

        List<String> productIds = searchService.search(QUERY);

        assertThat(productIds).containsExactly("store-id");
        verifyNoInteractions(databaseSearch);
    }

    @Test
    void searchFallsBackToDatabaseWhenStoreFails()
    {
        when(storeSearch.search(QUERY)).thenThrow(new IllegalStateException("Store unavailable"));
        when(databaseSearch.search(QUERY)).thenReturn(List.of("local-id"));

        List<String> productIds = searchService.search(QUERY);

        assertThat(productIds).containsExactly("local-id");
    }
}
