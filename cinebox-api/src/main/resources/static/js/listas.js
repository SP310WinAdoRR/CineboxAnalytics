import { action, api, display, empty, node, options, withStatus } from './api.js';

export function listas() {
  const form = document.querySelector('#list-form');
  const fields = form.elements;
  const filter = document.querySelector('#list-filter');
  const movie = document.querySelector('#add-movie');
  const status = document.querySelector('#list-status');
  const results = document.querySelector('#list-results');
  const detail = document.querySelector('#list-detail');
  const title = document.querySelector('#list-form-title');
  const filmFields = document.querySelector('#list-films');
  const cancel = document.querySelector('#list-cancel');
  let editing = null;
  let openList = null;
  let users = new Map();

  function reset() {
    const author = fields.usuId.value;
    editing = null;
    form.reset();
    fields.usuId.disabled = false;
    fields.usuId.value = author;
    fields.peliculasIds.disabled = false;
    filmFields.hidden = false;
    title.textContent = 'Crear lista';
    cancel.hidden = true;
  }

  function edit(list) {
    editing = list.listaId;
    fields.usuId.value = list.usuId;
    fields.usuId.disabled = true;
    fields.titulo.value = list.listaTitulo;
    fields.descripcion.value = list.listaDescripcion ?? '';
    fields.esPublica.checked = list.listaEsPublica;
    fields.peliculasIds.disabled = true;
    filmFields.hidden = true;
    title.textContent = 'Editar lista';
    cancel.hidden = false;
    fields.titulo.focus();
  }

  async function showDetail(list) {
    const movies = await api(`/listas/${list.listaId}/peliculas`);
    openList = list.listaId;
    const entries = node('ol', undefined, 'data-list');
    for (const item of movies) {
      entries.append(node('li', `${item.peliTitulo} · ${item.peliDuracion} min`));
    }
    detail.replaceChildren(node('h2', list.listaTitulo), movies.length ? entries : empty('Lista sin películas.'));
    detail.hidden = false;
    detail.scrollIntoView({ block: 'nearest' });
  }

  async function loadLists() {
    const lists = await api(filter.value ? '/listas/usuario/' + filter.value : '/listas');
    results.replaceChildren(...lists.map(list => {
      const row = node('article', undefined, 'record');
      row.append(node('h3', list.listaTitulo),
        node('p', `${users.get(list.usuId) ?? 'Usuario ' + list.usuId} · ${list.listaEsPublica ? 'Pública' : 'Privada'}`, 'meta'));
      if (list.listaDescripcion) row.append(node('p', list.listaDescripcion));
      const controls = node('div', undefined, 'actions');
      const remove = action('Eliminar', () => {
        if (!window.confirm('¿Eliminar esta lista y su detalle?')) return;
        withStatus(status, async () => {
          await api('/listas/' + list.listaId, 'DELETE');
          if (openList === list.listaId) detail.hidden = true;
          if (editing === list.listaId) reset();
          await loadLists();
          display(status, 'Lista eliminada.');
        }, remove);
      }, 'secondary danger');
      controls.append(action('Ver películas', () => withStatus(status, () => showDetail(list))),
        action('Editar', () => edit(list)), remove);
      row.append(controls);
      return row;
    }));
    if (!lists.length) results.append(empty('No hay listas para mostrar.'));
  }

  filter.addEventListener('change', () => withStatus(status, loadLists));
  movie.addEventListener('change', () => {
    if (!movie.value) return;
    const parts = fields.peliculasIds.value.split(',').map(value => value.trim()).filter(Boolean);
    if (!parts.includes(movie.value)) parts.push(movie.value);
    fields.peliculasIds.value = parts.join(', ');
    movie.value = '';
  });
  cancel.addEventListener('click', reset);
  form.addEventListener('submit', event => {
    event.preventDefault();
    const id = editing;
    const data = { titulo: fields.titulo.value, descripcion: fields.descripcion.value, esPublica: fields.esPublica.checked };
    withStatus(status, async () => {
      if (!id) {
        const tokens = fields.peliculasIds.value.split(',').map(value => value.trim());
        if (tokens.some(value => !/^\d+$/.test(value) || Number(value) < 1 || Number(value) > 2147483647)) {
          throw new Error('Ingresa IDs enteros positivos separados por comas.');
        }
        data.usuId = Number(fields.usuId.value);
        data.peliculasIds = tokens.map(Number);
      }
      const saved = await api(id ? '/listas/' + id : '/listas/completa', id ? 'PUT' : 'POST', data);
      reset();
      await loadLists();
      if (openList === saved.listaId) await showDetail(saved);
      display(status, id ? 'Lista actualizada.' : `Lista #${saved.listaId} guardada con ${saved.peliculasAgregadas} películas.`);
    }, event.submitter);
  });

  return () => withStatus(status, async () => {
    const [profiles, films] = await Promise.all([api('/usuarios'), api('/peliculas')]);
    users = new Map(profiles.map(user => [user.usuId, user.nombre]));
    options(fields.usuId, profiles, u => u.usuId, u => u.nombre, 'Selecciona un usuario');
    if (!fields.usuId.value && profiles.length) fields.usuId.value = profiles[0].usuId;
    options(filter, profiles, u => u.usuId, u => u.nombre, 'Todos los usuarios');
    options(movie, films, f => f.peliId, f => f.peliTitulo, 'Selecciona una película');
    await loadLists();
  });
}
