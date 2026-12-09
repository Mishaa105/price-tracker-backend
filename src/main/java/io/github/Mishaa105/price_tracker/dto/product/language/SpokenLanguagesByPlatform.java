package io.github.Mishaa105.price_tracker.dto.product.language;

import java.util.Set;

public record SpokenLanguagesByPlatform(String platform, Set<String> spokenLanguages)
{
}
