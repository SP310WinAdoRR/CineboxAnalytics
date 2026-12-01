import {api, usuarioActivo} from './api.js';
import {cargarPeliculas} from './catalogo.js';
import {aviso, boton, campo, dialogo, ejecutar, formatoNota, nodo, q} from './ui.js';

export async function perfil(abrir, refrescar) {
  const view = q('#profile-view');
  const usuario = usuarioActivo();
  if (!usuario) return;
  view.replaceChildren(nodo('h1', {id: 'profile-title'}, 'Mi cine'), nodo('p', {class: 'muted'}, 'Cargando tu perfil…'));
  const [favoritas, listas, resenas, auditoria, peliculas] = await Promise.all([
    api('/mi/favoritas'), api('/mi/listas'), api('/mi/resenas'), api('/mi/auditoria'), cargarPeliculas(),
  ]);
  if (view.hidden || usuarioActivo()?.usuId !== usuario.usuId) return;
  const titulos = new Map(peliculas.map(p => [p.peliId, p.peliTitulo]));
  const error = nodo('p', {role: 'alert', class: 'form-message', hidden: true});
  const favoriteRows = favoritas.map(film => {
    const quitar = boton('Quitar', () => ejecutar(quitar, error, async () => {
      await api(`/mi/favoritas/${film.peliId}`, 'DELETE');
      await refrescar();
    }), 'text-button');
    return fila(boton(film.titulo, () => abrir(film.peliId), 'text-button'), quitar);
  });
  const listRows = listas.map(list => {
    const eliminar = boton('Eliminar', () => {
      if (!window.confirm(`¿Eliminar «${list.listaTitulo}»?`)) return;
      ejecutar(eliminar, error, async () => {
        await api(`/listas/${list.listaId}`, 'DELETE');
        aviso('Lista eliminada.');
        await refrescar();
      });
    }, 'text-button danger');
    const ver = boton(list.listaTitulo, () => verLista(list, abrir), 'text-button');
    return fila(nodo('div', {}, ver, nodo('span', {class: 'muted'}, list.listaEsPublica ? 'Pública' : 'Privada')),
      nodo('div', {}, boton('Editar', () => editarLista(usuario, peliculas, refrescar, list), 'text-button'), eliminar));
  });
  const reviewRows = resenas.map(review => fila(
    boton(titulos.get(review.peliId) ?? 'Ver película', () => abrir(review.peliId), 'text-button'),
    nodo('span', {class: 'accent'}, `★ ${formatoNota.format(review.score)}`)));
  view.replaceChildren(
    nodo('div', {class: 'profile-heading'}, nodo('h1', {id: 'profile-title'}, 'Mi cine'),
      nodo('p', {class: 'accent'}, usuario.plan)),
    nodo('p', {class: 'muted'}, usuario.nombre),
    error,
    seccion('Mis favoritas', favoriteRows, 'Agrega hasta cuatro favoritas desde las fichas.',
      boton('Configurar Top 4', () => editarFavoritas(favoritas, peliculas, refrescar))),
    seccion('Mis listas', listRows, 'Aún no tienes listas.',
      boton('Nueva lista', () => editarLista(usuario, peliculas, refrescar), 'button')),
    seccion('Mis reseñas', reviewRows, 'Aún no has reseñado películas.'),
    nodo('details', {class: 'profile-section'},
      nodo('summary', {}, 'Historial de plan'),
      auditoria.length ? nodo('ul', {}, ...auditoria.map(cambio => nodo('li', {},
        `${cambio.fecha.slice(0, 10)} · ${cambio.planAnterior} → ${cambio.planNuevo}`)))
        : nodo('p', {class: 'muted status'}, 'Tu plan conserva su estado inicial.')));
}

function fila(izquierda, derecha) {
  return nodo('li', {class: 'profile-row'}, izquierda, derecha);
}

function seccion(title, rows, empty, action) {
  return nodo('section', {class: 'profile-section'},
    nodo('div', {class: 'profile-heading'}, nodo('h2', {}, title), action),
    rows.length ? nodo('ul', {class: 'profile-list'}, ...rows) : nodo('p', {class: 'muted status'}, empty));
}

async function verLista(list, abrir) {
  const dialog = q('#list-dialog');
  const content = q('#list-content');
  const heading = nodo('h2', {id: 'list-title'}, list.listaTitulo);
  const load = nodo('p', {class: 'muted'}, 'Cargando películas…');
  dialogo(dialog, content, heading, load);
  try {
    const peliculas = await api(`/listas/${list.listaId}/peliculas`);
    if (!dialog.open || !load.isConnected) return;
    const rows = peliculas.map(film => nodo('li', {}, boton(film.peliTitulo, () => {
      dialog.close();
      abrir(film.peliId);
    }, 'text-button')));
    dialogo(dialog, content, heading, list.listaDescripcion ? nodo('p', {}, list.listaDescripcion) : null,
      nodo('ol', {}, ...rows));
  } catch (error) {
    load.textContent = error.message;
  }
}

function editarFavoritas(favoritas, peliculas, refrescar) {
  const dialog = q('#list-dialog');
  const error = nodo('p', {role: 'alert', hidden: true, class: 'form-message'});
  const submit = nodo('button', {type: 'submit', class: 'button'}, 'Guardar Top 4');
  const orden = Array.from({length: 4}, (_, index) => {
    const id = favoritas.find(film => film.posicion === index + 1)?.peliId;
    const select = nodo('select', {required: true},
      nodo('option', {value: ''}, 'Elige una película'),
      ...peliculas.map(film => nodo('option', {value: film.peliId, selected: film.peliId === id}, film.peliTitulo)));
    return select;
  });
  const form = nodo('form', {class: 'stack-form', onsubmit: event => {
    event.preventDefault();
    ejecutar(submit, error, async () => {
      const peliculasIds = orden.map(select => Number(select.value));
      if (new Set(peliculasIds).size !== 4) throw new Error('Selecciona cuatro películas distintas.');
      await api('/mi/favoritas', 'PUT', {peliculasIds});
      dialog.close();
      aviso('Top 4 actualizado.');
      await refrescar();
    });
  }}, ...orden.map((select, index) => campo(`Posición ${index + 1}`, select)), error, submit);
  dialogo(dialog, q('#list-content'), nodo('h2', {id: 'list-title'}, 'Configurar Top 4'), form);
  orden[0].focus();
}

function editarLista(usuario, peliculas, refrescar, list = null) {
  const dialog = q('#list-dialog');
  const titulo = nodo('input', {required: true, maxlength: 150, value: list?.listaTitulo ?? ''});
  const descripcion = nodo('textarea', {maxlength: 4000}, list?.listaDescripcion ?? '');
  const privada = nodo('input', {type: 'checkbox', checked: list && !list.listaEsPublica, disabled: usuario.plan !== 'PATRON'});
  const submit = nodo('button', {type: 'submit', class: 'button'}, list ? 'Guardar cambios' : 'Crear lista');
  const error = nodo('p', {role: 'alert', hidden: true, class: 'form-message'});
  const seleccion = new Set();
  const cantidad = nodo('output', {class: 'muted'}, '0 seleccionadas');
  const choices = nodo('div', {class: 'list-choices'});
  if (!list) {
    for (const film of peliculas) {
      const input = nodo('input', {type: 'checkbox', onchange: () => {
        if (input.checked) seleccion.add(film.peliId);
        else seleccion.delete(film.peliId);
        cantidad.textContent = `${seleccion.size} seleccionadas`;
      }});
      choices.append(nodo('label', {class: 'check'}, input, film.peliTitulo));
    }
  }
  const form = nodo('form', {class: 'stack-form', onsubmit: event => {
    event.preventDefault();
    ejecutar(submit, error, async () => {
      if (!list && !seleccion.size) throw new Error('Selecciona al menos una película.');
      const data = {titulo: titulo.value.trim(), descripcion: descripcion.value.trim(),
        esPublica: !privada.checked};
      if (list) await api(`/listas/${list.listaId}`, 'PUT', data);
      else await api('/listas/completa', 'POST', {...data, peliculasIds: [...seleccion]});
      dialog.close();
      aviso(list ? 'Lista actualizada.' : 'Lista creada.');
      await refrescar();
    });
  }}, campo('Título', titulo), campo('Descripción', descripcion),
  list ? null : nodo('fieldset', {}, nodo('legend', {}, 'Películas en orden de selección'), choices, cantidad),
  nodo('label', {class: 'check'}, privada, usuario.plan === 'PATRON' ? 'Lista privada' : 'Lista privada · PATRON'),
  error, submit);
  dialogo(dialog, q('#list-content'), nodo('h2', {id: 'list-title'}, list ? 'Editar lista' : 'Nueva lista'), form);
  titulo.focus();
}
