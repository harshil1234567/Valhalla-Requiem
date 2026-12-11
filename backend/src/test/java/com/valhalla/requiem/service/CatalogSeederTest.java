    package com.valhalla.requiem.service;

    import static org.junit.jupiter.api.Assertions.assertEquals;
    import static org.junit.jupiter.api.Assertions.assertTrue;
    import static org.mockito.ArgumentMatchers.argThat;
    import static org.mockito.Mockito.verify;
    import static org.mockito.Mockito.when;

    import com.fasterxml.jackson.databind.ObjectMapper;
    import com.valhalla.requiem.domain.Game;
    import com.valhalla.requiem.domain.Review;
    import com.valhalla.requiem.repository.GameRepository;
    import com.valhalla.requiem.repository.ReviewRepository;
    import java.util.HashSet;
    import java.util.List;
    import org.junit.jupiter.api.Test;
    import org.junit.jupiter.api.extension.ExtendWith;
    import org.mockito.Mock;
    import org.mockito.junit.jupiter.MockitoExtension;
    import org.springframework.core.io.DefaultResourceLoader;

    @ExtendWith(MockitoExtension.class)
    class CatalogSeederTest {
        @Mock
        private GameRepository games;
        @Mock
        private ReviewRepository reviews;

        @Test
        void seedsAllHundredEntriesFromTheBundledCatalog() {
            when(games.findAll()).thenReturn(List.of());
            when(reviews.findAll()).thenReturn(List.of());
            CatalogSeeder seeder = new CatalogSeeder(games, reviews, new ObjectMapper(), new DefaultResourceLoader());

            seeder.run();

            verify(games).saveAll(argThat(savedGames -> {
                HashSet<String> ids = new HashSet<>();
                savedGames.forEach(game -> ids.add(game.getId()));
                return ids.size() == 100
                        && ids.contains("elden-ring")
                        && ids.contains("counter-strike-2")
                        && ids.contains("titanfall-2");
            }));
        }

        @Test
        void doesNotSeedWhenCatalogResourceIsMissing() {
            CatalogSeeder seeder = new CatalogSeeder(games, reviews, new ObjectMapper(),
                    new DefaultResourceLoader(getClass().getClassLoader()) {
                        @Override
                        public org.springframework.core.io.Resource getResource(String location) {
                            return super.getResource("classpath:missing-games.json");
                        }
                    });

            IllegalStateException exception = org.junit.jupiter.api.Assertions.assertThrows(
                    IllegalStateException.class, () -> seeder.run());

            assertTrue(exception.getMessage().contains("bundled game catalog"));
        }

        @Test
        void replacesSeededRatingsWithActualReviewAggregate() {
            Game existingGame = new Game("elden-ring", "ELDEN RING", "FromSoftware", "Action RPG",
                    94, 12840, 2022, "1245620", "art", "cover", "excerpt", "description",
                    true, List.of("Steam"));
            when(games.findAll()).thenReturn(List.of(existingGame));
            when(reviews.findAll()).thenReturn(List.of(new Review("0123456789abcdef0123", "elden-ring", 8, "Great")));
            CatalogSeeder seeder = new CatalogSeeder(games, reviews, new ObjectMapper(), new DefaultResourceLoader());

            seeder.run();

            assertEquals(1, existingGame.getReviews());
            assertEquals(80, existingGame.getScore());
            verify(games).saveAll(argThat(savedGames -> savedGames.iterator().hasNext()));
        }

        @Test
        void clearsSeededRatingsWhenThereAreNoActualReviews() {
            Game existingGame = new Game("elden-ring", "ELDEN RING", "FromSoftware", "Action RPG",
                    94, 12840, 2022, "1245620", "art", "cover", "excerpt", "description",
                    true, List.of("Steam"));
            when(games.findAll()).thenReturn(List.of(existingGame));
            when(reviews.findAll()).thenReturn(List.of());
            CatalogSeeder seeder = new CatalogSeeder(games, reviews, new ObjectMapper(), new DefaultResourceLoader());

            seeder.run();

            assertEquals(0, existingGame.getReviews());
            assertEquals(0, existingGame.getScore());
        }
    }
