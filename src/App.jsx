import { useEffect, useState } from 'react';
import { ArrowDown, ArrowRight, Compass, Menu, Search, Star, X } from 'lucide-react';
import GameDetailDialog from './GameDetailDialog.jsx';
import { categories, games as catalogGames } from './games.js';

const REVIEW_STORAGE_KEY = 'valhalla-anonymous-reviews';
const REVIEWER_ID_STORAGE_KEY = 'valhalla-anonymous-reviewer-id';

function getReviewerId() {
  try {
    const saved = window.localStorage.getItem(REVIEWER_ID_STORAGE_KEY);
    if (saved && /^[a-f0-9]{20}$/.test(saved)) return saved;
    const bytes = window.crypto.getRandomValues(new Uint8Array(10));
    const reviewerId = Array.from(bytes, (byte) => byte.toString(16).padStart(2, '0')).join('');
    window.localStorage.setItem(REVIEWER_ID_STORAGE_KEY, reviewerId);
    return reviewerId;
  } catch {
    return Array.from(window.crypto.getRandomValues(new Uint8Array(10)), (byte) => byte.toString(16).padStart(2, '0')).join('');
  }
}

function readSavedReviews() {
  try {
    const saved = JSON.parse(window.localStorage.getItem(REVIEW_STORAGE_KEY) || '{}');
    return saved && typeof saved === 'object' && !Array.isArray(saved) ? saved : {};
  } catch {
    return {};
  }
}

function App() {
  const [activeCategory, setActiveCategory] = useState('All sagas');
  const [query, setQuery] = useState('');
  const [catalog, setCatalog] = useState(catalogGames);
  const [anonymousReviews, setAnonymousReviews] = useState(readSavedReviews);
  const [dialogGame, setDialogGame] = useState(null);
  const [notice, setNotice] = useState('');
  const [mobileNavOpen, setMobileNavOpen] = useState(false);

  useEffect(() => {
    fetch('/api/games')
      .then((response) => response.ok ? response.json() : null)
      .then((serverGames) => {
        if (!Array.isArray(serverGames)) return;
        const byId = new Map(serverGames.map((game) => [game.id, game]));
        setCatalog((current) => current.map((game) => {
          const serverGame = byId.get(game.id);
          return serverGame ? { ...game, score: serverGame.score, reviews: serverGame.reviews } : game;
        }));
      })
      .catch(() => {});
  }, []);

  const games = catalog.map((game) => {
    const ownReview = anonymousReviews[game.id];
    if (!ownReview || ownReview.synced) return game;
    return {
      ...game,
      score: Math.round((game.score * game.reviews + ownReview.rating * 10) / (game.reviews + 1)),
      reviews: game.reviews + 1,
    };
  });
  const featured = games.find((game) => game.featured) || games[0];
  const filteredGames = games.filter((game) => {
    const matchesCategory = activeCategory === 'All sagas' || game.genre === activeCategory;
    const matchesQuery = `${game.name} ${game.studio} ${game.genre}`.toLowerCase().includes(query.toLowerCase());
    return matchesCategory && matchesQuery;
  });

  const openGameDetails = (game) => {
    setDialogGame(game);
    setMobileNavOpen(false);
  };

  const submitReview = async (gameId, review) => {
    if (anonymousReviews[gameId]) {
      setNotice('This browser has already used its one review for this game.');
      return;
    }

    let synced = false;
    try {
      const response = await fetch(`/api/games/${gameId}/reviews`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ rating: review.rating, body: review.body, reviewerId: getReviewerId() }),
      });
      if (response.status === 409) {
        const alreadyReviewed = {
          ...anonymousReviews,
          [gameId]: { rating: 0, body: '', synced: true, alreadySubmitted: true },
        };
        setAnonymousReviews(alreadyReviewed);
        try {
          window.localStorage.setItem(REVIEW_STORAGE_KEY, JSON.stringify(alreadyReviewed));
        } catch {
          // Keep the server-side duplicate decision even when browser storage is unavailable.
        }
        setNotice('A review for this game has already been submitted from this browser.');
        setDialogGame(null);
        return;
      }
      synced = response.ok && response.headers.get('content-type')?.includes('application/json');
    } catch {
      synced = false;
    }

    const savedReview = { ...review, synced };
    const nextReviews = { ...anonymousReviews, [gameId]: savedReview };
    setAnonymousReviews(nextReviews);
    try {
      window.localStorage.setItem(REVIEW_STORAGE_KEY, JSON.stringify(nextReviews));
    } catch {
      if (!synced) setNotice('Your review was added for this session, but browser storage is unavailable.');
    }
    if (synced) {
      setCatalog((current) => current.map((game) => game.id === gameId ? {
        ...game,
        score: Math.round((game.score * game.reviews + review.rating * 10) / (game.reviews + 1)),
        reviews: game.reviews + 1,
      } : game));
      setNotice('Your anonymous review was saved.');
    } else {
      setNotice('Your anonymous review is saved in this browser only.');
    }
    setDialogGame(null);
  };

  return (
    <div className="app-shell">
      <header className="topbar">
        <a className="brand" href="#top" aria-label="Valhalla Requiem home">
          <span className="brand-mark">ᛉ</span>
          <span><strong>VALHALLA</strong><small>REQUIEM</small></span>
        </a>
        <button className="mobile-menu icon-button" onClick={() => setMobileNavOpen(!mobileNavOpen)} aria-label="Toggle navigation">
          {mobileNavOpen ? <X /> : <Menu />}
        </button>
        <nav className={mobileNavOpen ? 'main-nav open' : 'main-nav'} aria-label="Main navigation">
          <a className="nav-link selected" href="#hall" onClick={() => setMobileNavOpen(false)}>The hall</a>
          <a className="nav-link" href="#about" onClick={() => setMobileNavOpen(false)}>The oath</a>
        </nav>
        <div className="top-actions">
          <span className="online-indicator"><i /> {catalogGames.length} WORLDS IN THE HALL</span>
        </div>
      </header>

      {notice && <div className="notice" role="status">{notice}<button aria-label="Dismiss notice" onClick={() => setNotice('')}><X size={16} /></button></div>}

      <main id="top">
        <section className="hero" style={{ '--hero-image': `url("${featured.art}")` }}>
          <div className="hero-copy">
            <div className="eyebrow"><span className="rune-rule" /> STORIES WORTHY OF THE NINE REALMS <span className="rune-rule" /></div>
            <p className="hero-kicker">A player-made chronicle of worlds survived.</p>
            <h1>Every world<br />leaves its<br /><em>mark.</em></h1>
            <p className="hero-description">Explore the hall, find your next journey, and leave an anonymous review.</p>
            <div className="hero-actions">
              <button className="primary-button" onClick={() => document.getElementById('hall')?.scrollIntoView({ behavior: 'smooth' })}>Explore the hall <ArrowDown size={15} /></button>
              <span className="hero-proof"><Compass size={17} /> NO SIGN-IN REQUIRED</span>
            </div>
          </div>
          <div className="hero-plate">
            <span className="plate-label">THE HALL'S CALL</span>
            <strong>{String(featured.score)}<small>/100</small></strong>
            <span className="plate-title">{featured.name}</span>
            <span className="plate-reviews">{featured.reviews.toLocaleString()} ratings</span>
            <span className="plate-notch" />
          </div>
          <div className="hero-bottom"><span>01 / {catalogGames.length} — TALES FROM THE HALL</span><span>DESCEND INTO THE HALL <ArrowDown size={13} /></span></div>
        </section>

        <section className="hall-section" id="hall">
          <div className="section-heading">
            <div>
              <div className="eyebrow muted"><span className="rune-rule" /> A HAND-CURATED COLLECTION <span className="rune-rule" /></div>
              <h2>The great hall</h2>
              <p className="section-subtitle">One hundred hand-picked games, with details ready to explore.</p>
            </div>
            <div className="section-count"><span>{String(filteredGames.length).padStart(2, '0')}</span><small>TALES<br />ON THE WALL</small></div>
          </div>

          <div className="toolbar">
            <div className="category-list" role="group" aria-label="Filter by genre">
              {categories.map((category) => <button key={category} className={activeCategory === category ? 'category active' : 'category'} onClick={() => setActiveCategory(category)}>{category}</button>)}
            </div>
            <label className="search-field"><Search size={16} /><input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Seek a game or studio" aria-label="Search games" /><span>/</span></label>
          </div>

          {filteredGames.length === 0 ? <div className="empty-state"><Compass size={24} /><h3>No saga found</h3><p>Try another title, studio, or genre.</p></div> : <div className="game-grid">
            {filteredGames.map((game, index) => <article className="game-card" key={game.id} style={{ '--card-delay': `${Math.min(index, 8) * 45}ms` }}>
              <button className="game-art" style={{ backgroundImage: `linear-gradient(180deg, transparent 35%, rgba(16,19,18,.84) 100%), url("${game.cover}")` }} onClick={() => openGameDetails(game)} aria-label={`View details for ${game.name}`}>
                <span className="art-index">{String(index + 1).padStart(2, '0')}</span>
                <span className="art-genre">{game.genre.toUpperCase()}</span>
                <span className="art-title">{game.name}</span>
                <span className="art-studio">{game.studio}</span>
              </button>
              <div className="game-meta">
                <div><span className="game-genre">{game.genre} <i /> {game.year}</span><h3>{game.name}</h3><p>{game.excerpt}</p></div>
                <div className="score-block"><strong>{game.score}</strong><span>HALL SCORE</span></div>
              </div>
              <div className="card-footer"><span><Star size={13} fill="currentColor" /> {game.reviews.toLocaleString()} ratings</span><button onClick={() => openGameDetails(game)}>Game details <ArrowRight size={13} /></button></div>
            </article>)}
          </div>}
        </section>

        <section className="oath-strip" id="about">
          <div className="oath-symbol">ᛟ</div>
          <div><span className="eyebrow muted">THE OATH OF THE HALL</span><h2>Stories are better shared.</h2><p>No account or game-service key is needed. Leave a review without sharing your identity.</p></div>
          <div className="oath-points"><span><Compass size={16} /> Curated game collection</span><span><Star size={16} /> Anonymous reviews</span><span><Search size={16} /> Search by game or genre</span></div>
        </section>
      </main>

      <footer className="site-footer"><a className="brand footer-brand" href="#top"><span className="brand-mark">ᛉ</span><span><strong>VALHALLA</strong><small>REQUIEM</small></span></a><span>THE STORIES END. THE RECORD REMAINS.</span><span>BUILT FOR THOSE WHO PLAY.</span></footer>

      {dialogGame && <GameDetailDialog
        key={dialogGame.id}
        game={dialogGame}
        existingReview={anonymousReviews[dialogGame.id]}
        onClose={() => setDialogGame(null)}
        onSubmitReview={(review) => submitReview(dialogGame.id, review)}
      />}
    </div>
  );
}

export default App;
