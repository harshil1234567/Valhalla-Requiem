package com.valhalla.requiem.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.valhalla.requiem.domain.Game;
import com.valhalla.requiem.domain.Review;
import com.valhalla.requiem.repository.GameRepository;
import com.valhalla.requiem.repository.ReviewRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class GameControllerTest {
    private static final String REVIEWER_ID = "0123456789abcdef0123";

    @Mock
    private GameRepository games;
    @Mock
    private ReviewRepository reviews;
    @InjectMocks
    private GameController controller;

    @Test
    void rejectsAnotherReviewFromTheSameReviewerForAGame() {
        when(games.findById("elden-ring")).thenReturn(Optional.of(org.mockito.Mockito.mock(Game.class)));
        when(reviews.existsByReviewerIdAndGameId(REVIEWER_ID, "elden-ring")).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> controller.createReview("elden-ring", new GameController.ReviewRequest(8, "Good", REVIEWER_ID)));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(reviews, never()).saveAndFlush(any(Review.class));
    }

    @Test
    void mapsConcurrentDuplicateInsertToConflict() {
        when(games.findById("elden-ring")).thenReturn(Optional.of(org.mockito.Mockito.mock(Game.class)));
        when(reviews.existsByReviewerIdAndGameId(REVIEWER_ID, "elden-ring")).thenReturn(false);
        when(reviews.saveAndFlush(any(Review.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> controller.createReview("elden-ring", new GameController.ReviewRequest(8, "Good", REVIEWER_ID)));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(games, never()).save(any(Game.class));
    }

    @Test
    void storesReviewForStaticCatalogGameNotSeededInDatabase() {
        when(games.findById("counter-strike-2")).thenReturn(Optional.empty());
        when(reviews.existsByReviewerIdAndGameId(REVIEWER_ID, "counter-strike-2")).thenReturn(false);

        var result = controller.createReview("counter-strike-2",
                new GameController.ReviewRequest(8, "Good", REVIEWER_ID));

        assertEquals("inscribed", result.get("status"));
        verify(reviews).saveAndFlush(any(Review.class));
        verify(games, never()).save(any(Game.class));
    }

    @Test
    void exposesCommunityReviewsWithoutReviewerIdentity() {
        when(reviews.findTop100ByGameIdOrderByCreatedAtDesc("elden-ring"))
                .thenReturn(java.util.List.of(new Review(REVIEWER_ID, "elden-ring", 9, "A memorable journey")));

        var result = controller.getReviews("elden-ring");

        assertEquals(1, result.size());
        assertEquals(9, result.get(0).rating());
        assertEquals("A memorable journey", result.get(0).body());
        assertNotNull(result.get(0).createdAt());
    }
}
