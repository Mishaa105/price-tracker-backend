package io.github.Mishaa105.price_tracker.service.product_page;

import io.github.Mishaa105.price_tracker.dto.product_page.CurrentPricePoint;
import io.github.Mishaa105.price_tracker.dto.product_page.PricePoint;
import io.github.Mishaa105.price_tracker.dto.product_page.ProductPage;
import io.github.Mishaa105.price_tracker.infrastructure.db.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductPageServiceTest
{
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductPageService productPageService;

    @Test
    void getProductPageCombinesDetailsLanguagesAndPriceHistory()
    {
        String productId = "game-id";
        var history = new PricePoint(LocalDateTime.of(2026, 12, 1, 0, 0), 2999, 3999, "PS Plus", "USD", null, null);
        var current = new CurrentPricePoint(1999, 3999, "PS Plus", "USD", null, null);
        when(productRepository.getProductNameById(productId)).thenReturn("Game");
        when(productRepository.getProductReleaseDateById(productId)).thenReturn("2026-03-01");
        when(productRepository.getProductStoreClassificationById(productId)).thenReturn("Full game");
        when(productRepository.getProductPlatformsById(productId)).thenReturn(List.of("PS5"));
        when(productRepository.getProductScreenLanguagesById(productId)).thenReturn(List.of("French"));
        when(productRepository.getProductSpokenLanguagesById(productId)).thenReturn(List.of("English"));
        when(productRepository.getProductAllPrices(productId)).thenReturn(List.of(history));
        when(productRepository.getProductCurrentPrices(productId)).thenReturn(List.of(current));

        ProductPage page = productPageService.getProductPage(productId);

        assertThat(page.name()).isEqualTo("Game");
        assertThat(page.releaseDate()).isEqualTo("2026-03-01");
        assertThat(page.storeClassification()).isEqualTo("Full game");
        assertThat(page.platforms()).containsExactly("PS5");
        assertThat(page.screenLanguages()).containsExactly("French");
        assertThat(page.spokenLanguages()).containsExactly("English");
        assertThat(page.prices()).containsExactly(history);
        assertThat(page.currentPrices()).containsExactly(current);
    }
}
