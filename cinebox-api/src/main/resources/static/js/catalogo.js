import {api} from './api.js';
import {boton, formatoNota, mensaje, nodo, poster, q} from './ui.js';

let solicitudes = 0;
let afiches = new Map();
let todas = [];

export function afichePara(id, options = afiches.get(id) ?? []) {
  return options.find(item => item.elegido) ?? options.find(item => item.predeterminado);
}

export async function cargarPeliculas() {
  todas = await api('/peliculas/catalogo');
  return todas;
}

export function peliculasGuardadas() {
  return todas;
}

export async function cartelera(vista, abrir) {
  const current = ++solicitudes;
  const ranking = vista === 'ranking';
  const term = q('#search-title').value.trim();
  const endpoint = ranking ? '/peliculas/mejor-calificadas' : `/peliculas/catalogo?titulo=${encodeURIComponent(term)}`;
  q('#catalog-title').textContent = ranking ? 'Mejor calificadas' : 'Cartelera';
  q('#search-form').hidden = ranking;
  q('#feature').hidden = true;
  const [peliculas, opciones] = await Promise.all([api(endpoint), api('/peliculas/afiches')]);
  if (current !== solicitudes || q('#catalog-view').hidden) return;
  afiches = new Map();
  for (const option of opciones) {
    if (!afiches.has(option.peliId)) afiches.set(option.peliId, []);
    afiches.get(option.peliId).push(option);
  }

  if (!ranking && !term) {
    todas = peliculas;
    const destacada = peliculas.find(film => film.peliTitulo === 'Dune: Part Two' && afichePara(film.peliId))
      ?? peliculas.find(film => afichePara(film.peliId));
    if (destacada) mostrarDestacada(destacada, abrir);
  }

  const lista = ranking || term ? peliculas : [
    ...peliculas.filter(film => afichePara(film.peliId)),
    ...peliculas.filter(film => !afichePara(film.peliId)),
  ];
  mensaje(q('#catalog-count'), lista.length ? `${lista.length} ${lista.length === 1 ? 'película' : 'películas'}` : 'No encontramos películas.');
  q('#film-grid').replaceChildren(...lista.map(film => {
    const score = film.totalReviews ? `★ ${formatoNota.format(film.promedioCalificacion)}` : '';
    return nodo('button', {type: 'button', class: 'film-tile', onclick: () => abrir(film.peliId)},
      poster(film.peliTitulo, afichePara(film.peliId)?.url),
      nodo('strong', {}, film.peliTitulo),
      nodo('span', {class: 'film-meta'}, (film.peliFechaEstreno ?? '').slice(0, 4),
        nodo('span', {class: 'accent'}, score)));
  }));
}

function mostrarDestacada(film, abrir) {
  const feature = q('#feature');
  const image = nodo('img', {class: 'feature-art', src: afichePara(film.peliId).url, alt: ''});
  image.addEventListener('error', () => { feature.hidden = true; }, {once: true});
  feature.replaceChildren(image,
    nodo('div', {class: 'feature-copy'},
      nodo('span', {class: 'eyebrow'}, 'Película destacada'),
      nodo('h2', {class: 'feature-title', id: 'feature-title'}, film.peliTitulo),
      nodo('p', {}, [film.directores, (film.peliFechaEstreno ?? '').slice(0, 4), `${film.peliDuracion} min`]
        .filter(Boolean).join(' · ')),
      boton('Ver película →', () => abrir(film.peliId), 'button')));
  feature.hidden = false;
}
