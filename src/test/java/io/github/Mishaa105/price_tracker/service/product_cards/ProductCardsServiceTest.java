package io.github.Mishaa105.price_tracker.service.product_cards;

import io.github.Mishaa105.price_tracker.dto.product_card.CurrentPriceDto;
import io.github.Mishaa105.price_tracker.dto.product_card.ProductCardDto;
import io.github.Mishaa105.price_tracker.entity.Product;
import io.github.Mishaa105.price_tracker.infrastructure.db.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductCardsServiceTest
{
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductCardsService productCardsService;

    @Test
    void getProductCardsBuildsCardWithPlatformsAndPrices()
    {
        String productId = "game-id";
        var product = new Product();
        product.setName("Game");
        product.setPreviewUrl("https://example.com/preview.png");
        product.setEdition("Standard");
        var platforms = List.of("PS5");
        var prices = List.of(new CurrentPriceDto(1999, 3999, "PS Plus", "USD"));
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.getProductPlatformsById(productId)).thenReturn(platforms);
        when(productRepository.getProductCurrentPricesForMainPage(productId)).thenReturn(prices);

        List<ProductCardDto> cards = productCardsService.getProductCards(List.of(productId));

        assertThat(cards).containsExactly(new ProductCardDto("Game", productId, "https://example.com/preview.png",
                "Standard", platforms, prices));
    }

    @Test
    void getProductCardsSkipsMissingProductAndContinues()
    {
        String knownId = "game-id";
        String missingId = "missing-id";
        when(productRepository.findById(missingId)).thenReturn(Optional.empty());
        when(productRepository.findById(knownId)).thenReturn(Optional.of(new Product()));

        List<ProductCardDto> cards = productCardsService.getProductCards(List.of(missingId, knownId));

        assertThat(cards).extracting(ProductCardDto::productId).containsExactly(knownId);
    }
}
