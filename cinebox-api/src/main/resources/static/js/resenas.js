import { action, api, display, empty, node, options, withStatus } from './api.js';

export function resenas() {
  const dialog = document.querySelector('#movie-dialog');
  const status = document.querySelector('#review-status');
  const rows = document.querySelector('#reviews');
  const form = document.querySelector('#review-form');
  const fields = form.elements;
  const heading = document.querySelector('#review-form-title');
  const cancel = document.querySelector('#review-cancel');
  let filmId;
  let editing;
  let users = [];
  let refreshCatalog;

  function reset() {
    const user = fields.usuId.value || users[0]?.usuId;
    editing = null;
    form.reset();
    fields.usuId.value = user ?? '';
    heading.textContent = 'Escribir reseña';
    cancel.hidden = true;
  }

  function edit(review) {
    editing = review;
    fields.usuId.value = review.usuId;
    fields.score.value = review.score;
    fields.comentario.value = review.comentario ?? '';
    fields.esSpoiler.checked = review.esSpoiler;
    fields.esFavorita.checked = review.esFavorita;
    heading.textContent = 'Editar reseña';
    cancel.hidden = false;
    display(status, '');
    fields.comentario.focus();
  }

  async function loadReviews() {
    const reviews = await api('/reviews?peliculaId=' + filmId);
    const names = new Map(users.map(user => [user.usuId, user.nombre]));
    rows.replaceChildren(...reviews.map(review => {
      const article = node('article', undefined, 'record');
      const author = names.get(review.usuId) ?? `Usuario ${review.usuId}`;
      article.append(node('h3', `${author} · ${Number(review.score).toFixed(1)}/5`),
        node('p', review.fecha.slice(0, 10), 'meta'));
      if (review.esSpoiler) {
        const spoiler = node('details');
        spoiler.append(node('summary', 'Mostrar comentario con spoilers'), node('p', review.comentario ?? ''));
        article.append(spoiler);
      } else if (review.comentario) {
        article.append(node('p', review.comentario));
      }
      const controls = node('div', undefined, 'actions');
      const remove = action('Eliminar', () => {
        if (!window.confirm('¿Eliminar esta reseña?')) return;
        withStatus(status, async () => {
          await api('/reviews/' + review.reviewId, 'DELETE');
          if (editing?.reviewId === review.reviewId) reset();
          await loadReviews();
          refreshCatalog();
          display(status, 'Reseña eliminada.');
        }, remove);
      }, 'secondary danger');
      controls.append(action('Editar', () => edit(review)), remove);
      article.append(controls);
      return article;
    }));
    if (!reviews.length) rows.append(empty('Esta película aún no tiene reseñas.'));
  }

  document.querySelector('#close-movie').addEventListener('click', () => dialog.close());
  cancel.addEventListener('click', reset);
  form.addEventListener('submit', event => {
    event.preventDefault();
    const id = editing?.reviewId;
    const body = {
      peliId: filmId, usuId: Number(fields.usuId.value), score: Number(fields.score.value),
      comentario: fields.comentario.value, esSpoiler: fields.esSpoiler.checked,
      esFavorita: fields.esFavorita.checked, posterId: editing?.posterId
    };
    withStatus(status, async () => {
      await api(id ? '/reviews/' + id : '/reviews', id ? 'PUT' : 'POST', body);
      reset();
      await loadReviews();
      refreshCatalog();
      display(status, 'Reseña guardada.');
    }, event.submitter);
  });

  return async function open(id, refresh) {
    const [movie, profiles] = await Promise.all([api('/peliculas/' + id), api('/usuarios')]);
    filmId = id;
    refreshCatalog = refresh;
    users = profiles;
    document.querySelector('#movie-title').textContent = movie.peliTitulo;
    document.querySelector('#movie-bio').textContent = movie.peliBio ?? '';
    document.querySelector('#movie-meta').textContent =
      `${movie.peliFechaEstreno.slice(0, 4)} · ${movie.peliPais} · ${movie.peliDuracion} min`;
    options(fields.usuId, users, u => u.usuId, u => u.nombre, 'Selecciona un usuario');
    reset();
    rows.replaceChildren();
    dialog.showModal();
    await withStatus(status, loadReviews);
  };
}
