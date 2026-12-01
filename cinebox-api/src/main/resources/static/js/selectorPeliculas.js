import {boton, nodo} from './ui.js';

const normalizar = texto => texto.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase();

export function selectorPeliculas(peliculas, {iniciales = [], limite = Infinity, alCambiar} = {}) {
  const seleccion = new Set(iniciales);
  const titulos = new Map(peliculas.map(p => [p.peliId, p.peliTitulo]));
  const indice = peliculas.map(p => ({id: p.peliId, titulo: p.peliTitulo, texto: normalizar(p.peliTitulo)}));
  const entrada = nodo('input', {type: 'search', placeholder: 'Escribe un título', autocomplete: 'off'});
  const resultados = nodo('ul', {class: 'selector-resultados'});
  const elegidas = nodo('ol', {class: 'selector-elegidas'});
  const estado = nodo('p', {class: 'muted', 'aria-live': 'polite'});

  function mostrarResultados() {
    const palabras = normalizar(entrada.value).trim().split(/\s+/).filter(Boolean);
    const coincidencias = indice.filter(p => !seleccion.has(p.id) && palabras.every(palabra => p.texto.includes(palabra)));
    resultados.replaceChildren(...coincidencias.slice(0, 6).map(p => {
      const agregar = boton(p.titulo, () => {
        seleccion.add(p.id);
        actualizar();
        entrada.focus();
      }, 'text-button');
      agregar.disabled = seleccion.size >= limite;
      agregar.setAttribute('aria-label', `Agregar ${p.titulo}`);
      return nodo('li', {}, agregar);
    }));
    if (!coincidencias.length) {
      resultados.append(nodo('li', {class: 'muted'}, 'No hay películas disponibles para esta búsqueda.'));
    }
  }

  function actualizar() {
    elegidas.replaceChildren(...Array.from(seleccion, id => {
      const titulo = titulos.get(id);
      const quitar = boton('Quitar', () => {
        seleccion.delete(id);
        actualizar();
        entrada.focus();
      }, 'text-button');
      quitar.setAttribute('aria-label', `Quitar ${titulo}`);
      return nodo('li', {}, nodo('span', {}, titulo), quitar);
    }));
    elegidas.hidden = !seleccion.size;
    estado.textContent = Number.isFinite(limite)
      ? `${seleccion.size} de ${limite} seleccionadas`
      : `${seleccion.size} seleccionadas`;
    mostrarResultados();
    alCambiar?.([...seleccion]);
  }

  entrada.addEventListener('input', mostrarResultados);
  entrada.addEventListener('keydown', event => {
    if (event.key === 'Enter') {
      event.preventDefault();
      resultados.querySelector('button:enabled')?.click();
    }
  });
  actualizar();
  const etiqueta = nodo('label', {class: 'selector-busqueda'},
    'Buscar películas',
    nodo('span', {class: 'selector-input'},
      nodo('span', {class: 'selector-lupa', 'aria-hidden': 'true'}),
      entrada));
  return {
    entrada,
    campo: nodo('div', {class: 'selector-peliculas'}, etiqueta, resultados, estado, elegidas),
    get ids() { return [...seleccion]; },
  };
}
