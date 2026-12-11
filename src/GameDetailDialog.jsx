import { useEffect, useState } from 'react';
import { ArrowRight, CalendarDays, ExternalLink, Gamepad2, Star, X } from 'lucide-react';
import { apiUrl } from './api.js';

function GameDetailDialog({ game, existingReview, onClose, onSubmitReview }) {
  const [rating, setRating] = useState(existingReview?.rating || 0);
  const [reviewText, setReviewText] = useState(existingReview?.body || '');
  const [submitting, setSubmitting] = useState(false);
  const [communityReviews, setCommunityReviews] = useState([]);
  const [reviewsLoading, setReviewsLoading] = useState(true);
  const [reviewsUnavailable, setReviewsUnavailable] = useState(false);

  useEffect(() => {
    let active = true;
    setReviewsLoading(true);
    setReviewsUnavailable(false);
    fetch(apiUrl(`/api/games/${game.id}/reviews`))
      .then((response) => {
        if (!response.ok) throw new Error(`Review service returned ${response.status}`);
        return response.json();
      })
      .then((reviews) => {
        if (active && Array.isArray(reviews)) setCommunityReviews(reviews);
      })
      .catch(() => {
        if (active) setReviewsUnavailable(true);
      })
      .finally(() => {
        if (active) setReviewsLoading(false);
      });
    return () => { active = false; };
  }, [game.id]);

  useEffect(() => {
    const onKeyDown = (event) => {
      if (event.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [onClose]);

  const submit = async (event) => {
    event.preventDefault();
    if (!rating || submitting) return;
    setSubmitting(true);
    try {
      const review = { rating, body: reviewText.trim(), createdAt: new Date().toISOString() };
      const submitted = await onSubmitReview(review);
      if (submitted) {
        setCommunityReviews((current) => [
          { rating: review.rating, body: review.body, createdAt: review.createdAt },
          ...current,
        ]);
      } else {
        setSubmitting(false);
      }
    } catch (error) {
      setSubmitting(false);
      throw error;
    }
  };

  return (
    <div className="dialog-backdrop detail-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) onClose(); }}>
      <section className="game-detail-dialog" role="dialog" aria-modal="true" aria-labelledby="detail-title">
        <button className="detail-close icon-button" onClick={onClose} aria-label="Close game details"><X /></button>
        <div className="detail-cover" style={{ backgroundImage: `linear-gradient(90deg, rgba(12,17,16,.96), rgba(12,17,16,.78) 43%, rgba(12,17,16,.12)), linear-gradient(0deg, #18201e, transparent 65%), url("${game.art}")` }}>
          <div className="detail-cover-copy">
            <span className="dialog-eyebrow"><Gamepad2 size={14} /> {game.genre}</span>
            <h2 id="detail-title">{game.name}</h2>
            <p>{game.excerpt}</p>
            <div className="detail-facts"><span><CalendarDays size={14} /> {game.year}</span><span>{game.studio}</span></div>
          </div>
        </div>

        <div className="detail-content">
          <div className="detail-main">
            <div className="detail-section-title"><span>THE CHRONICLE</span><small>HAND-WRITTEN GAME GUIDE</small></div>
            <p className="detail-description">{game.description}</p>
            <section className="community-reviews" aria-labelledby="community-reviews-title">
              <div className="detail-section-title"><span id="community-reviews-title">PLAYER REVIEWS</span><small>{communityReviews.length} SHARED</small></div>
              {reviewsLoading ? <p className="community-review-status">Loading community reviews...</p>
                : reviewsUnavailable ? <p className="community-review-status">Community reviews are unavailable right now. The shared review service must be online to load or publish reviews.</p>
                  : communityReviews.length === 0 ? <p className="community-review-status">No player reviews yet. Be the first to share yours.</p>
                    : <div className="community-review-list">
                      {communityReviews.map((review, index) => (
                        <article className="community-review" key={`${review.createdAt}-${index}`}>
                          <div><strong>Anonymous player</strong><span>{review.rating}/10</span></div>
                          {review.body && <p>{review.body}</p>}
                          <time dateTime={review.createdAt}>{new Date(review.createdAt).toLocaleDateString()}</time>
                        </article>
                      ))}
                    </div>}
            </section>
            <div className="detail-screenshots">
              <div className="detail-section-title"><span>IN-GAME SCREENSHOTS</span><small>SCENES FROM THE GAME</small></div>
              <div className="screenshot-strip">
                {game.screenshots.map((screenshot, index) => (
                  <img
                    key={screenshot}
                    src={screenshot}
                    alt={`${game.name} in-game screenshot ${index + 1}`}
                    loading="lazy"
                    decoding="async"
                  />
                ))}
              </div>
            </div>
          </div>

          <aside className="detail-aside">
            <div className="detail-score">
              <span>COMMUNITY SCORE</span>
              <strong>{game.reviews ? game.score : '—'}{game.reviews > 0 && <small>/100</small>}</strong>
              <p>{game.reviews > 0 ? <><Star size={13} fill="currentColor" /> {game.reviews.toLocaleString()} ratings</> : 'No community ratings yet'}</p>
            </div>
            <div className="detail-platforms"><span>AVAILABLE ON</span><div>{game.platforms.map((platform) => <i key={platform}>{platform}</i>)}</div></div>
            <a className="official-link" href={`https://store.steampowered.com/app/${game.appId}/`} target="_blank" rel="noreferrer">View Steam page <ExternalLink size={13} /></a>
            {existingReview ? (
              <div className="detail-review-form submitted-review">
                <div className="dialog-eyebrow">REVIEW ALREADY SUBMITTED</div>
                {existingReview.rating > 0 ? <strong>{existingReview.rating}/10</strong> : (
                  <p>This browser has already submitted a review for this game.</p>
                )}
                {existingReview.body && <p>{existingReview.body}</p>}
                <p className="anonymous-review-note">One review per game is allowed for this browser. Reviews cannot be edited or submitted again.</p>
              </div>
            ) : (
              <form className="detail-review-form" onSubmit={submit}>
                <div className="dialog-eyebrow">ANONYMOUS REVIEW</div>
                <label className="form-label">Your rating <span>OUT OF 10</span></label>
                <div className="rating-picker" role="group" aria-label="Choose a rating out of ten">{Array.from({ length: 10 }, (_, index) => <button type="button" key={index} className={rating > index ? 'rating-dot picked' : 'rating-dot'} onClick={() => setRating(index + 1)} aria-label={`Rate ${index + 1} out of 10`} disabled={submitting}>{rating > index ? <Star size={18} fill="currentColor" /> : <Star size={18} />}</button>)}</div>
                <label className="form-label" htmlFor="review-body">Your testimony <span>OPTIONAL</span></label>
                <textarea id="review-body" value={reviewText} onChange={(event) => setReviewText(event.target.value)} maxLength={1500} placeholder="What will you remember about this journey?" rows="5" disabled={submitting} />
                <p className="anonymous-review-note">Your review is shared with everyone. The review service must be online to submit it. One review per game is allowed for this browser.</p>
                <div className="form-bottom"><span>{reviewText.length}/1500</span><button className="primary-button" type="submit" disabled={!rating || submitting}>{submitting ? 'Saving...' : 'Save review'} <ArrowRight size={15} /></button></div>
              </form>
            )}
          </aside>
        </div>
      </section>
    </div>
  );
}

export default GameDetailDialog;
