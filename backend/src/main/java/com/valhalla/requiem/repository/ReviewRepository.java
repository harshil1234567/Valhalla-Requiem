package com.valhalla.requiem.repository;

import com.valhalla.requiem.domain.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByReviewerIdAndGameId(String reviewerId, String gameId);
    List<Review> findTop100ByGameIdOrderByCreatedAtDesc(String gameId);
}
