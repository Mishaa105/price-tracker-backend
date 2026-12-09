package io.github.Mishaa105.price_tracker.service;

import io.github.Mishaa105.price_tracker.dto.admin.ProductUpdateRequest;
import io.github.Mishaa105.price_tracker.dto.admin.stats.ProductCountByPlatform;
import io.github.Mishaa105.price_tracker.dto.admin.stats.ProductCountByRegion;
import io.github.Mishaa105.price_tracker.dto.admin.stats.Stats;
import io.github.Mishaa105.price_tracker.dto.users.UserProfileAdminResponse;
import io.github.Mishaa105.price_tracker.entity.Genre;
import io.github.Mishaa105.price_tracker.entity.Language;
import io.github.Mishaa105.price_tracker.entity.Platform;
import io.github.Mishaa105.price_tracker.entity.Product;
import io.github.Mishaa105.price_tracker.entity.Users;
import io.github.Mishaa105.price_tracker.enums.auth.Role;
import io.github.Mishaa105.price_tracker.infrastructure.db.repository.GenreRepository;
import io.github.Mishaa105.price_tracker.infrastructure.db.repository.LanguageRepository;
import io.github.Mishaa105.price_tracker.infrastructure.db.repository.PlatformRepository;
import io.github.Mishaa105.price_tracker.infrastructure.db.repository.ProductRepository;
import io.github.Mishaa105.price_tracker.infrastructure.db.repository.PublisherRepository;
import io.github.Mishaa105.price_tracker.infrastructure.db.repository.StoreClassificationRepository;
import io.github.Mishaa105.price_tracker.infrastructure.db.repository.UsersRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminCrudServiceTest
{
    private static final String EMAIL = "player@example.com";
    private static final String PRODUCT_ID = "game-id";
    private final UUID userId = UUID.randomUUID();
    private final Users user = new Users(EMAIL, "encoded-password", "Player", Role.USER);

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StoreClassificationRepository storeClassificationRepository;

    @Mock
    private PublisherRepository publisherRepository;

    @Mock
    private PlatformRepository platformRepository;

    @Mock
    private LanguageRepository languageRepository;

    @Mock
    private GenreRepository genreRepository;

    @InjectMocks
    private AdminCrudService adminCrudService;

    @BeforeEach
    void setUp()
    {
        user.setUserId(userId);
    }

    @Test
    void getUserProfileReturnsAdminView()
    {
        when(usersRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        UserProfileAdminResponse profile = adminCrudService.getUserProfile(EMAIL);

        assertThat(profile).isEqualTo(new UserProfileAdminResponse(userId, EMAIL, "Player", Role.USER));
    }

    @Test
    void getUserProfileRejectsUnknownEmail()
    {
        when(usersRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminCrudService.getUserProfile(EMAIL)).isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void getAllUserProfilesReturnsAdminViews()
    {
        when(usersRepository.findAll()).thenReturn(List.of(user));

        List<UserProfileAdminResponse> profiles = adminCrudService.getAllUserProfiles();

        assertThat(profiles).containsExactly(new UserProfileAdminResponse(userId, EMAIL, "Player", Role.USER));
    }

    @Test
    void changeUserRoleSavesUpdatedRole()
    {
        when(usersRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        adminCrudService.changeUserRole(EMAIL, Role.ADMIN);

        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
        verify(usersRepository).save(user);
    }

    @Test
    void changeUserRoleRejectsUnknownEmail()
    {
        when(usersRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminCrudService.changeUserRole(EMAIL, Role.ADMIN))
                .isInstanceOf(BadCredentialsException.class);

        verify(usersRepository, never()).save(any(Users.class));
    }

    @Test
    void deleteUserDeletesByEmail()
    {
        when(usersRepository.deleteByEmail(EMAIL)).thenReturn(1);

        adminCrudService.deleteUser(EMAIL);

        verify(usersRepository).deleteByEmail(EMAIL);
    }

    @Test
    void deleteUserRejectsUnknownEmail()
    {
        when(usersRepository.deleteByEmail(EMAIL)).thenReturn(0);

        assertThatThrownBy(() -> adminCrudService.deleteUser(EMAIL)).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void deleteProductDeletesById()
    {
        when(productRepository.deleteByProductId(PRODUCT_ID)).thenReturn(1);

        adminCrudService.deleteProductById(PRODUCT_ID);

        verify(productRepository).deleteByProductId(PRODUCT_ID);
    }

    @Test
    void deleteProductRejectsUnknownId()
    {
        when(productRepository.deleteByProductId(PRODUCT_ID)).thenReturn(0);

        assertThatThrownBy(() -> adminCrudService.deleteProductById(PRODUCT_ID))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void updateProductChangesOnlySuppliedFields()
    {
        var product = new Product();
        product.setName("Original title");
        product.setDescription("Original description");
        var spoken = new Language("English", "SPOKEN");
        var screen = new Language("English", "SCREEN");
        product.setLanguages(Set.of(spoken, screen));
        List<String> screenLanguages = List.of();
        var request = new ProductUpdateRequest("New title", null, null, null, null, null, null, null, null, null,
                screenLanguages, null, null);
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(languageRepository.findByLanguageInAndType(screenLanguages, "SCREEN")).thenReturn(Set.of());

        adminCrudService.updateProductById(PRODUCT_ID, request);

        assertThat(product.getName()).isEqualTo("New title");
        assertThat(product.getDescription()).isEqualTo("Original description");
        assertThat(product.getLanguages()).containsExactly(spoken);
        verify(productRepository).save(product);
    }

    @Test
    void updateProductReplacesPlatformsGenresAndSpokenLanguages()
    {
        var product = new Product();
        var screen = new Language("French", "SCREEN");
        product.setLanguages(Set.of(new Language("German", "SPOKEN"), screen));
        product.setPlatforms(Set.of(new Platform("PS4")));
        product.setGenres(Set.of(new Genre("Racing")));
        var platform = new Platform("PS5");
        var genre = new Genre("Action");
        var spoken = new Language("English", "SPOKEN");
        var request = new ProductUpdateRequest(null, null, null, null, null, null, null, null, null, List.of("PS5"),
                null, List.of("English"), List.of("Action"));
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(platformRepository.findByPlatformIn(request.platforms())).thenReturn(Set.of(platform));
        when(genreRepository.findByGenreIn(request.genres())).thenReturn(Set.of(genre));
        when(languageRepository.findByLanguageInAndType(request.spokenLanguages(), "SPOKEN"))
                .thenReturn(Set.of(spoken));

        adminCrudService.updateProductById(PRODUCT_ID, request);

        assertThat(product.getPlatforms()).containsExactly(platform);
        assertThat(product.getGenres()).containsExactly(genre);
        assertThat(product.getLanguages()).containsExactlyInAnyOrder(spoken, screen);
        verify(productRepository).save(product);
    }

    @Test
    void updateProductRejectsUnknownId()
    {
        var request = new ProductUpdateRequest("New title", null, null, null, null, null, null, null, null, null, null,
                null, null);
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adminCrudService.updateProductById(PRODUCT_ID, request))
                .isInstanceOf(EntityNotFoundException.class);

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateProductRejectsUnknownPlatform()
    {
        List<String> platforms = List.of("unknown-platform");
        var request = new ProductUpdateRequest(null, null, null, null, null, null, null, null, null, platforms, null,
                null, null);
        when(productRepository.findByProductId(PRODUCT_ID)).thenReturn(Optional.of(new Product()));
        when(platformRepository.findByPlatformIn(platforms)).thenReturn(Set.of());

        assertThatThrownBy(() -> adminCrudService.updateProductById(PRODUCT_ID, request))
                .isInstanceOf(IllegalArgumentException.class);

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void getStatsCombinesTotalsAndBreakdowns()
    {
        var byRegion = List.of(new ProductCountByRegion("US", 10));
        var byPlatform = List.of(new ProductCountByPlatform("PS5", 8));
        when(usersRepository.count()).thenReturn(3L);
        when(productRepository.count()).thenReturn(10L);
        when(productRepository.countProductsByRegion()).thenReturn(byRegion);
        when(productRepository.countProductsByPlatform()).thenReturn(byPlatform);

        Stats stats = adminCrudService.getStats();

        assertThat(stats).isEqualTo(new Stats(3, 10, byRegion, byPlatform));
    }
}
