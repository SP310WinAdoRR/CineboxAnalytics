import { action, api, display, empty, node, withStatus } from './api.js';

const entities = {
  peliculas: {
    id: 'peliId', name: 'peliTitulo', singular: 'película',
    fields: [
      { key: 'peliTitulo', label: 'Título', max: 200, required: true },
      { key: 'peliIdioma', label: 'Idioma', max: 50, required: true },
      { key: 'peliPais', label: 'País', max: 60, required: true },
      { key: 'peliDuracion', label: 'Duración en minutos', type: 'number', min: 1, required: true },
      { key: 'peliFechaEstreno', label: 'Fecha de estreno', type: 'date', required: true },
      { key: 'peliBio', label: 'Sinopsis', type: 'textarea' }
    ]
  },
  usuarios: {
    id: 'usuId', name: 'nombre', singular: 'usuario',
    fields: [
      { key: 'nombre', label: 'Nombre', max: 100, required: true },
      { key: 'correo', label: 'Correo', type: 'email', max: 150, required: true },
      { key: 'fechaNacimiento', label: 'Fecha de nacimiento', type: 'date', required: true },
      { key: 'genero', label: 'Género', options: ['Masculino', 'Femenino', 'No Binario', 'Otro'], required: true },
      { key: 'clave', label: 'Contraseña', type: 'password', required: true },
      { key: 'bio', label: 'Biografía', type: 'textarea' }
    ]
  },
  directores: {
    id: 'dirId', name: 'nombre', singular: 'director',
    fields: [
      { key: 'nombre', label: 'Nombre', max: 120, required: true },
      { key: 'pais', label: 'País', max: 60, required: true },
      { key: 'fechaNacimiento', label: 'Fecha de nacimiento', type: 'date' },
      { key: 'bio', label: 'Biografía', type: 'textarea' }
    ]
  }
};

export function gestion() {
  const select = document.querySelector('#manage-entity');
  const form = document.querySelector('#manage-form');
  const body = document.querySelector('#manage-fields');
  const heading = document.querySelector('#manage-form-title');
  const cancel = document.querySelector('#manage-cancel');
  const rows = document.querySelector('#manage-results');
  const status = document.querySelector('#manage-status');
  let editing = null;

  function editor(record = null) {
    const config = entities[select.value];
    editing = record?.[config.id] ?? null;
    heading.textContent = `${editing ? 'Editar' : 'Crear'} ${config.singular}`;
    cancel.hidden = !editing;
    body.replaceChildren(...config.fields.map(field => {
      const label = node('label', editing && field.key === 'clave' ? 'Nueva contraseña (opcional)' : field.label);
      let input;
      if (field.options) {
        input = node('select');
        input.append(new Option('Selecciona una opción', ''),
          ...field.options.map(option => new Option(option, option)));
      } else if (field.type === 'textarea') {
        input = node('textarea');
        input.rows = 3;
      } else {
        input = node('input');
        input.type = field.type ?? 'text';
        if (field.type === 'password') input.autocomplete = 'new-password';
      }
      input.name = field.key;
      input.required = !!field.required && !(editing && field.key === 'clave');
      if (field.max) input.maxLength = field.max;
      if (field.min) input.min = field.min;
      input.value = record?.[field.key] ?? '';
      label.append(input);
      return label;
    }));
  }

  async function load() {
    const entity = select.value;
    const config = entities[entity];
    const records = await api('/' + entity);
    if (select.value !== entity) return;
    rows.replaceChildren(...records.map(record => {
      const id = record[config.id];
      const row = node('article', undefined, 'record');
      const controls = node('div', undefined, 'actions');
      const remove = action('Eliminar', () => {
        if (!window.confirm(`¿Eliminar el registro de ${config.singular} «${record[config.name]}»?`)) return;
        withStatus(status, async () => {
          await api(`/${entity}/${id}`, 'DELETE');
          if (editing === id && select.value === entity) editor();
          await load();
          display(status, 'Registro eliminado.');
        }, remove);
      }, 'secondary danger');
      controls.append(action('Editar', () => {
        editor(record);
        display(status, '');
        body.querySelector('input')?.focus();
      }), remove);
      row.append(node('h3', record[config.name]), node('p', `ID ${id}`, 'meta'), controls);
      return row;
    }));
    if (!records.length) rows.append(empty('No hay registros.'));
  }

  select.addEventListener('change', () => {
    editor();
    withStatus(status, load);
  });
  cancel.addEventListener('click', () => editor());

  form.addEventListener('submit', event => {
    event.preventDefault();
    const entity = select.value;
    const id = editing;
    const data = {};
    for (const field of entities[entity].fields) {
      const raw = form.elements.namedItem(field.key).value;
      data[field.key] = raw === '' ? null : field.type === 'number' ? Number(raw) : raw;
    }
    withStatus(status, async () => {
      await api(id ? `/${entity}/${id}` : '/' + entity, id ? 'PUT' : 'POST', data);
      if (select.value === entity) editor();
      await load();
      display(status, 'Registro guardado.');
    }, event.submitter);
  });

  return () => {
    editor();
    return withStatus(status, load);
  };
}
