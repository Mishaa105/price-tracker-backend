package io.github.Mishaa105.price_tracker.infrastructure.extractor.fetcher;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CatalogDataFetcherTest
{
    private final CatalogDataFetcher fetcher = new CatalogDataFetcher(new ObjectMapper());

    @Test
    void catalogExtractsProductIdsFromConceptsAndSkipsMissingIds()
    {
        String response = """
                {"data":{"categoryGridRetrieve":{"concepts":[
                  {"id":"concept-1","products":[{"id":"game-1"},null,{},{"id":"game-2"}]},
                  {"id":"concept-2","products":[]},
                  {}
                ]}}}
                """;

        List<String> ids = fetcher.getListOfProductsId(response);

        assertThat(ids).containsExactly("game-1", "game-2", "concept-2");
    }

    @Test
    void catalogReadsProductsWhenConceptsAreEmpty()
    {
        String response = """
                {"data":{"categoryGridRetrieve":{"concepts":[],"products":[{"id":"game-1"}]}}}
                """;

        List<String> ids = fetcher.getListOfProductsId(response);

        assertThat(ids).containsExactly("game-1");
    }

    @Test
    void catalogReturnsEmptyListForLastPage()
    {
        String response = """
                {"data":{"categoryGridRetrieve":{"concepts":[],"products":[]}}}
                """;

        List<String> ids = fetcher.getListOfProductsId(response);

        assertThat(ids).isEmpty();
    }
}
