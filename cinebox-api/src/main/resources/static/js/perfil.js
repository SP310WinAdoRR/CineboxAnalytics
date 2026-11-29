import { api, display, node, options, withStatus } from './api.js';

export function perfil() {
  const select = document.querySelector('#profile-user');
  const status = document.querySelector('#profile-status');
  const summary = document.querySelector('#profile-summary');
  const audit = document.querySelector('#audit');
  const favorites = document.querySelector('#favorites');
  const plan = document.querySelector('#plan-form');
  const top = document.querySelector('#top-form');
  const add = document.querySelector('#add-fav-form');
  const picks = [...top.querySelectorAll('select')];

  async function load() {
    const id = select.value;
    for (const form of [plan, top, add]) form.hidden = !id;
    if (!id) {
      summary.textContent = 'Selecciona un usuario.';
      audit.replaceChildren();
      favorites.replaceChildren();
      return;
    }
    const base = '/usuarios/' + id;
    const [user, changes, films] = await Promise.all([
      api(base), api(base + '/auditoria'), api(base + '/favoritas')
    ]);
    if (select.value !== id) return;
    summary.textContent = `${user.nombre} · ${user.plan}`;
    plan.elements.plan.value = user.plan;
    audit.replaceChildren(...changes.map(change => node('li',
      `${change.planAnterior} → ${change.planNuevo} · ${change.fecha.slice(0, 10)}`)));
    if (!changes.length) audit.append(node('li', 'Sin cambios registrados.'));
    favorites.replaceChildren(...films.map(film => {
      const li = node('li', film.titulo);
      li.value = film.posicion;
      return li;
    }));
    if (!films.length) favorites.append(node('li', 'Sin películas favoritas.'));
    for (const pick of picks) pick.value = '';
    for (const film of films) picks[film.posicion - 1].value = film.peliId;
  }

  function submit(form, suffix, verb, data, message) {
    form.addEventListener('submit', event => {
      event.preventDefault();
      const id = select.value;
      withStatus(status, async () => {
        await api('/usuarios/' + id + suffix, verb, data());
        await load();
        display(status, message);
      }, event.submitter);
    });
  }

  select.addEventListener('change', () => withStatus(status, load));
  submit(plan, '/plan', 'PUT', () => ({ plan: plan.elements.plan.value }), 'Plan actualizado.');
  submit(top, '/favoritas', 'PUT',
    () => ({ peliculasIds: picks.map(pick => Number(pick.value)) }), 'Top 4 actualizado.');
  submit(add, '/favoritas', 'POST',
    () => ({ peliId: Number(add.elements.peliId.value) }), 'Película añadida a favoritas.');

  return () => withStatus(status, async () => {
    const [users, films] = await Promise.all([api('/usuarios'), api('/peliculas')]);
    options(select, users, user => user.usuId, user => user.nombre, 'Selecciona un usuario');
    if (!select.value && users.length) select.value = users[0].usuId;
    for (const field of [...picks, add.elements.peliId]) {
      options(field, films, film => film.peliId, film => film.peliTitulo, 'Elige una película');
    }
    await load();
  });
}
