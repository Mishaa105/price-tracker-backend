package io.github.Mishaa105.price_tracker.infrastructure.saver.frankfurter;

import io.github.Mishaa105.price_tracker.dto.exchange_rate.Data;
import io.github.Mishaa105.price_tracker.entity.Currency;
import io.github.Mishaa105.price_tracker.infrastructure.db.repository.CurrencyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExchangeRateSaverTest
{
    @Mock
    private CurrencyRepository currencyRepository;

    @InjectMocks
    private ExchangeRateSaver saver;

    @Test
    void saveExchangeRatesUpdatesKnownCurrencyAndInsertsMissingCurrency()
    {
        var rates = List.of(new Data("EUR", 0.92), new Data("PLN", 3.95));
        when(currencyRepository.updateExchangeRatesByCurrency("EUR", 0.92)).thenReturn(1);
        when(currencyRepository.updateExchangeRatesByCurrency("PLN", 3.95)).thenReturn(0);

        saver.saveExchangeRatesToDb(rates);

        verify(currencyRepository).updateExchangeRatesByCurrency("EUR", 0.92);
        var inserted = ArgumentCaptor.forClass(Currency.class);
        verify(currencyRepository).save(inserted.capture());
        assertThat(inserted.getValue().getCurrency()).isEqualTo("PLN");
        assertThat(inserted.getValue().getExchangeRate()).isEqualByComparingTo("3.95");
    }
}
