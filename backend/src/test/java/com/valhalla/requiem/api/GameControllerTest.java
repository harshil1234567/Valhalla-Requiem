package com.valhalla.requiem.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
        verify(reviews, never()).save(any(Review.class));
    }

    @Test
    void mapsConcurrentDuplicateInsertToConflict() {
        when(games.findById("elden-ring")).thenReturn(Optional.of(org.mockito.Mockito.mock(Game.class)));
        when(reviews.existsByReviewerIdAndGameId(REVIEWER_ID, "elden-ring")).thenReturn(false);
        when(reviews.save(any(Review.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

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
        verify(reviews).save(any(Review.class));
        verify(games, never()).save(any(Game.class));
    }
}
