import { action, api, display, empty, node, withStatus } from './api.js';
import { resenas } from './resenas.js';

export function catalogo() {
  const cards = document.querySelector('#catalog');
  const count = document.querySelector('#catalog-count');
  const search = document.querySelector('#search');
  const searchForm = document.querySelector('#search-form');
  const ranking = document.querySelector('#ranking');
  const status = document.querySelector('#catalog-status');
  const openMovie = resenas();
  let ranked = false;
  let request = 0;

  async function load() {
    const current = ++request;
    display(status, 'Cargando películas…');
    try {
      const path = ranked ? '/peliculas/mejor-calificadas'
        : '/peliculas/catalogo?' + new URLSearchParams({ titulo: search.value.trim() });
      const films = await api(path);
      if (current !== request) return;
      count.textContent = `${films.length} ${films.length === 1 ? 'película' : 'películas'}`;
      cards.replaceChildren(...films.map(card));
      if (!films.length) cards.append(empty('No se encontraron películas.'));
      display(status, '');
    } catch (error) {
      if (current === request) display(status, error.message, true);
    }
  }

  function card(film) {
    const article = node('article', undefined, 'film');
    const info = node('div');
    const year = film.peliFechaEstreno.slice(0, 4);
    info.append(node('p', `${year} · ${film.peliDuracion} min · ${film.peliIdioma}`, 'meta'),
      node('h2', film.peliTitulo));
    if (film.directores) info.append(node('p', film.directores, 'meta'));
    const actions = node('div', undefined, 'actions');
    const resenas = film.totalReviews === 1 ? '1 reseña' : `${film.totalReviews} reseñas`;
    const score = film.promedioCalificacion == null ? 'Sin reseñas'
      : `★ ${Number(film.promedioCalificacion).toFixed(1)} · ${resenas}`;
    actions.append(node('span', score, 'score'),
      action('Ver ficha', () => withStatus(status, () => openMovie(film.peliId, load))));
    article.append(info, actions);
    return article;
  }

  searchForm.addEventListener('submit', event => {
    event.preventDefault();
    ranked = false;
    ranking.setAttribute('aria-pressed', 'false');
    load();
  });
  ranking.addEventListener('click', () => {
    ranked = !ranked;
    ranking.setAttribute('aria-pressed', String(ranked));
    if (ranked) search.value = '';
    load();
  });
  return load;
}
