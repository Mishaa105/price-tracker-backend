package io.github.Mishaa105.price_tracker.service.update;

import io.github.Mishaa105.price_tracker.dto.exchange_rate.Data;
import io.github.Mishaa105.price_tracker.infrastructure.extractor.fetcher.ExchangeRateDataFetcher;
import io.github.Mishaa105.price_tracker.infrastructure.saver.frankfurter.ExchangeRateSaver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExchangeRateUpdateServiceTest
{
    @Mock
    private ExchangeRateDataFetcher exchangeRateDataFetcher;

    @Mock
    private ExchangeRateSaver exchangeRateSaver;

    @InjectMocks
    private ExchangeRateUpdateService exchangeRateUpdateService;

    @Test
    void startExchangeRateUpdateSavesFetchedRates()
    {
        var rates = List.of(new Data("EUR", 0.9));
        when(exchangeRateDataFetcher.getExchangeRates()).thenReturn(rates);

        exchangeRateUpdateService.startExchangeRateUpdate();

        verify(exchangeRateSaver).saveExchangeRatesToDb(rates);
    }

    @Test
    void startExchangeRateUpdateDoesNotSaveWhenFetchFails()
    {
        var failure = new IllegalStateException("Exchange rate provider unavailable");
        when(exchangeRateDataFetcher.getExchangeRates()).thenThrow(failure);

        assertThatThrownBy(exchangeRateUpdateService::startExchangeRateUpdate).isSameAs(failure);

        verifyNoInteractions(exchangeRateSaver);
    }
}
