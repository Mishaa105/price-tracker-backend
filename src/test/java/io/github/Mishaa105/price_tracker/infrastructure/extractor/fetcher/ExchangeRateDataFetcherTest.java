package io.github.Mishaa105.price_tracker.infrastructure.extractor.fetcher;

import io.github.Mishaa105.price_tracker.dto.exchange_rate.Data;
import io.github.Mishaa105.price_tracker.infrastructure.client.FrankfurterClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExchangeRateDataFetcherTest
{
    @Mock
    private FrankfurterClient client;

    @Test
    void getExchangeRatesReadsQuotesForCurrentDate()
    {
        var fetcher = new ExchangeRateDataFetcher(new ObjectMapper(), client);
        LocalDate dateBeforeCall = LocalDate.now();
        when(client.getExchangeRatesData(anyString())).thenAnswer(call -> {
            LocalDate date = LocalDate.parse(call.getArgument(0, String.class));
            assertThat(date).isBetween(dateBeforeCall, LocalDate.now());
            return """
                    [{"quote":"EUR","rate":0.92},{"quote":"PLN","rate":3.95}]
                    """;
        });

        List<Data> rates = fetcher.getExchangeRates();

        assertThat(rates).containsExactly(new Data("EUR", 0.92), new Data("PLN", 3.95));
    }
}
