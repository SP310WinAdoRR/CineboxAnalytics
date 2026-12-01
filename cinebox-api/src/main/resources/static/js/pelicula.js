import {api, usuarioActivo} from './api.js';
import {afichePara} from './catalogo.js';
import {aviso, boton, campo, dialogo, ejecutar, formatoNota, nodo, poster, q} from './ui.js';

let idAbierto;

export async function abrirPelicula(id, cuenta, refrescar) {
  idAbierto = id;
  const dialog = q('#film-dialog');
  const content = q('#film-content');
  const usuario = usuarioActivo();
  dialogo(dialog, content, nodo('h2', {id: 'film-title'}, 'Cargando película…'));
  try {
    const [film, reviews, options, favoritas] = await Promise.all([
      api(`/peliculas/${id}`), api(`/reviews?peliculaId=${id}`),
      api(`/peliculas/afiches?pelicula=${id}`), usuario ? api('/mi/favoritas') : [],
    ]);
    if (!dialog.open || idAbierto !== id) return;
    const recargar = () => abrirPelicula(id, cuenta, refrescar);
    const render = (edicion = null) => {
      const actual = afichePara(id, options);
      const portada = poster(film.peliTitulo, actual?.url, false);
      const error = nodo('p', {role: 'alert', class: 'form-message', hidden: true});
      const media = reviews.length ? reviews.reduce((sum, item) => sum + Number(item.score), 0) / reviews.length : null;
      const info = nodo('div', {},
        nodo('h2', {id: 'film-title'}, film.peliTitulo),
        nodo('p', {class: 'muted'}, [(film.peliFechaEstreno ?? '').slice(0, 4), film.peliPais,
          film.peliDuracion ? `${film.peliDuracion} min` : null].filter(Boolean).join(' · ')),
        nodo('p', {class: 'film-description'}, film.peliBio ?? ''),
        media == null ? null : nodo('p', {class: 'accent'}, `★ ${formatoNota.format(media)} · ${reviews.length} ${reviews.length === 1 ? 'reseña' : 'reseñas'}`));
      if (usuario) {
        const favorita = favoritas.some(item => item.peliId === id);
        const favorite = boton(favorita ? 'Quitar de favoritas' : 'Añadir a favoritas', () =>
          ejecutar(favorite, error, async () => {
            if (favorita) await api(`/mi/favoritas/${id}`, 'DELETE');
            else await api('/mi/favoritas', 'POST', {peliId: id});
            aviso(favorita ? 'Película retirada de tus favoritas.' : 'Película añadida a tus favoritas.');
            await recargar();
            await refrescar();
          }));
        info.append(nodo('div', {class: 'film-actions'}, favorite));
      }

      const cabecera = nodo('div', {class: 'film-detail-header'}, portada, info);
      if (actual) {
        const banner = nodo('img', {class: 'film-backdrop', src: actual.url, alt: ''});
        banner.addEventListener('error', () => banner.remove(), {once: true});
        cabecera.prepend(banner);
      }
      const sections = [cabecera, error];
      if (usuario?.plan === 'PATRON' && options.length > 1) {
        const variants = nodo('fieldset', {class: 'choice-row', 'aria-label': 'Variantes de afiche'});
        for (const [index, item] of options.entries()) {
          const label = item.predeterminado ? 'Predeterminado' : `Variante ${index}`;
          const option = nodo('button', {type: 'button', class: 'poster-choice',
            'aria-pressed': String(item.id === actual?.id)},
          nodo('img', {src: item.url, alt: ''}), label);
          option.addEventListener('click', async () => {
            if (item.id === actual?.id) return;
            variants.disabled = true;
            try {
              await ejecutar(option, error, async () => {
                if (item.predeterminado) await api(`/peliculas/${id}/afiche`, 'DELETE');
                else await api(`/peliculas/${id}/afiche`, 'PUT', {aficheId: item.id});
                aviso('Afiche y banner actualizados.');
                await recargar();
                await refrescar();
              });
            } finally {
              variants.disabled = false;
            }
          });
          variants.append(option);
        }
        sections.push(nodo('section', {class: 'detail-section'}, nodo('h3', {}, 'Tu afiche y banner'),
          variants));
      }

      const reviewsSection = nodo('section', {class: 'detail-section'}, nodo('h3', {}, 'Reseñas'));
      if (usuario) {
        reviewsSection.append(editor(id, edicion, recargar, refrescar, render));
      } else {
        reviewsSection.append(boton('Inicia sesión para reseñar', async () => {
          dialog.close();
          await cuenta(id);
        }, 'text-button'));
      }

      const list = nodo('ul', {class: 'review-list'});
      for (const review of reviews) {
        const propia = review.usuId === usuario?.usuId;
        const date = (review.fecha ?? '').slice(0, 10);
        const header = nodo('div', {class: 'review-meta'},
          nodo('strong', {}, review.autor),
          propia ? nodo('span', {class: 'muted'}, 'Tu reseña') : null,
          nodo('span', {class: 'accent'}, `★ ${formatoNota.format(review.score)}`),
          nodo('time', {datetime: date, class: 'muted'}, date));
        const article = nodo('li', {}, header);
        if (review.comentario) {
          article.append(review.esSpoiler
            ? nodo('details', {}, nodo('summary', {}, 'Mostrar spoiler'), nodo('p', {}, review.comentario))
            : nodo('p', {}, review.comentario));
        }
        if (propia) {
          const editar = boton('Editar', () => {
            render(review);
            q('input[type=radio]:checked', content)?.focus();
          }, 'text-button');
          const eliminar = boton('Eliminar reseña', () => {
            if (!window.confirm('¿Eliminar esta reseña?')) return;
            ejecutar(eliminar, error, async () => {
              await api(`/reviews/${review.reviewId}`, 'DELETE');
              aviso('Reseña eliminada.');
              await recargar();
              await refrescar();
            });
          }, 'text-button danger');
          article.append(nodo('div', {class: 'film-actions'}, editar, eliminar));
        }
        list.append(article);
      }
      reviewsSection.append(reviews.length ? list : nodo('p', {class: 'muted'}, 'Aún no hay reseñas.'));
      dialogo(dialog, content, ...sections, reviewsSection);
    };
    render();
  } catch (error) {
    if (dialog.open && idAbierto === id) {
      dialogo(dialog, content, nodo('h2', {id: 'film-title'}, 'Ficha de película'),
        nodo('p', {role: 'alert', class: 'form-message'}, error.message));
    }
  }
}

function calificacion(valor) {
  const stars = nodo('div', {class: 'star-control'});
  const output = nodo('output', {class: 'muted', 'aria-live': 'polite'},
    valor ? `${formatoNota.format(valor)} de 5` : 'Selecciona una nota');
  const fills = [];
  function pintar(score) {
    fills.forEach((fill, index) => {
      fill.style.width = `${Math.max(0, Math.min(1, score - index)) * 100}%`;
    });
  }
  for (let index = 0; index < 5; index++) {
    const fill = nodo('span', {class: 'star-fill', 'aria-hidden': 'true'}, '★');
    fills.push(fill);
    const star = nodo('span', {class: 'star'}, nodo('span', {class: 'star-shape', 'aria-hidden': 'true'}, '☆'), fill);
    for (const score of [index + .5, index + 1]) {
      const id = `star-${score * 2}`;
      const radio = nodo('input', {id, class: 'sr-only', type: 'radio', name: 'score', value: score,
        checked: score === valor, required: true, 'aria-label': `${formatoNota.format(score)} de cinco estrellas`,
        onchange: () => {
          valor = score;
          pintar(score);
          output.textContent = `${formatoNota.format(score)} de 5`;
        }});
      const label = nodo('label', {for: id, title: radio.getAttribute('aria-label'),
        onpointerenter: () => pintar(score)});
      star.append(radio, label);
    }
    stars.append(star);
  }
  stars.addEventListener('pointerleave', () => pintar(valor));
  pintar(valor);
  return nodo('fieldset', {}, nodo('legend', {}, 'Calificación'), nodo('div', {class: 'rating'}, stars, output));
}

function editor(id, review, recargar, refrescar, render) {
  const submit = nodo('button', {class: 'button', type: 'submit'}, review ? 'Guardar cambios' : 'Publicar reseña');
  const comentario = nodo('textarea', {name: 'comentario', maxlength: 4000,
    placeholder: '¿Qué te pareció la película?'}, review?.comentario ?? '');
  const spoiler = nodo('input', {type: 'checkbox', name: 'esSpoiler', checked: review?.esSpoiler});
  const error = nodo('p', {role: 'alert', class: 'form-message', hidden: true});
  const form = nodo('form', {class: 'editor', onsubmit: event => {
    event.preventDefault();
    ejecutar(submit, error, async () => {
      const score = Number(new FormData(form).get('score'));
      await api(review ? `/reviews/${review.reviewId}` : '/reviews', review ? 'PUT' : 'POST',
        {peliId: id, score, comentario: comentario.value.trim(), esSpoiler: spoiler.checked});
      aviso(review ? 'Reseña actualizada.' : 'Reseña publicada.');
      await recargar();
      await refrescar();
    });
  }}, calificacion(Number(review?.score ?? 0)), campo('Comentario', comentario),
  nodo('label', {class: 'check'}, spoiler, 'Contiene spoilers'), error,
  nodo('div', {class: 'form-actions'}, submit,
    review ? boton('Cancelar edición', () => render(), 'text-button') : null));
  q('textarea', form).parentElement.className = 'field';
  return form;
}
