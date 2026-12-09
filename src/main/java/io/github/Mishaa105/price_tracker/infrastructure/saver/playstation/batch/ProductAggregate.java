package io.github.Mishaa105.price_tracker.infrastructure.saver.playstation.batch;

import io.github.Mishaa105.price_tracker.entity.Brand;
import io.github.Mishaa105.price_tracker.entity.Currency;
import io.github.Mishaa105.price_tracker.entity.CurrentPrice;
import io.github.Mishaa105.price_tracker.entity.Genre;
import io.github.Mishaa105.price_tracker.entity.Language;
import io.github.Mishaa105.price_tracker.entity.Offer;
import io.github.Mishaa105.price_tracker.entity.Platform;
import io.github.Mishaa105.price_tracker.entity.Price;
import io.github.Mishaa105.price_tracker.entity.Product;
import io.github.Mishaa105.price_tracker.entity.Publisher;
import io.github.Mishaa105.price_tracker.entity.StoreClassification;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
public class ProductAggregate
{
    private final List<Product> products = new ArrayList<>();
    private final List<Offer> offers = new ArrayList<>();
    private final List<CurrentPrice> currentPrices = new ArrayList<>();
    private final List<Price> prices = new ArrayList<>();
    private final Set<Platform> platforms = new HashSet<>();
    private final List<Publisher> publishers = new ArrayList<>();
    private final List<StoreClassification> storeClassifications = new ArrayList<>();
    private final List<Brand> brands = new ArrayList<>();
    private final List<Currency> currencies = new ArrayList<>();
    private final Set<Language> languages = new HashSet<>();
    private final Set<Genre> genres = new HashSet<>();
}
