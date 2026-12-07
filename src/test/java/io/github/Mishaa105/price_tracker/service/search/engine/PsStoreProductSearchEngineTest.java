package io.github.Mishaa105.price_tracker.service.search.engine;

import io.github.Mishaa105.price_tracker.infrastructure.client.GraphQlUrlBuilder;
import io.github.Mishaa105.price_tracker.infrastructure.client.PlayStationClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PsStoreProductSearchEngineTest
{
    private static final String QUERY = "Astro Bot";
    private static final String URL = "https://example.com/search";

    @Mock
    private GraphQlUrlBuilder urlBuilder;

    @Mock
    private PlayStationClient client;

    private PsStoreProductSearchEngine engine;

    @BeforeEach
    void setUp()
    {
        engine = new PsStoreProductSearchEngine(urlBuilder, client, new ObjectMapper());
        when(urlBuilder.buildSearchUrl(QUERY)).thenReturn(URL);
    }

    @Test
    void searchReturnsProductIdsInStoreOrder()
    {
        when(client.getData(URL, "en-US")).thenReturn("""
                {"data":{"universalSearch":{"results":[
                  {"id":"game-1","url":"/product/game-1"},
                  {"id":"game-2","url":"/product/game-2"}
                ]}}}
                """);

        List<String> ids = engine.search(QUERY);

        assertThat(ids).containsExactly("game-1", "game-2");
    }

    @Test
    void searchReturnsEmptyListWhenStoreHasNoMatches()
    {
        when(client.getData(URL, "en-US")).thenReturn("""
                {"data":{"universalSearch":{"results":[]}}}
                """);

        List<String> ids = engine.search(QUERY);

        assertThat(ids).isEmpty();
    }
}
