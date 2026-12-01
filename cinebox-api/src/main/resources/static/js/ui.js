export const q = (selector, root = document) => root.querySelector(selector);

export function nodo(tag, attrs = {}, ...children) {
  const element = document.createElement(tag);
  for (const [key, value] of Object.entries(attrs)) {
    if (value == null || value === false) continue;
    if (key.startsWith('on')) element.addEventListener(key.slice(2), value);
    else element.setAttribute(key, value === true ? '' : value);
  }
  element.append(...children.filter(child => child != null));
  return element;
}

export function boton(label, action, style = 'button button-outline') {
  return nodo('button', {type: 'button', class: style, onclick: action}, label);
}

export function dialogo(dialog, content, ...children) {
  const cerrar = boton('×', () => dialog.close(), 'dialog-close');
  cerrar.setAttribute('aria-label', 'Cerrar');
  content.replaceChildren(cerrar, ...children);
  if (!dialog.open) dialog.showModal();
}

export function mensaje(element, texto) {
  element.textContent = texto;
  element.hidden = !texto;
}

let avisoTimer;
export function aviso(text) {
  const notice = q('#notice');
  mensaje(notice, text);
  clearTimeout(avisoTimer);
  avisoTimer = setTimeout(() => mensaje(notice, ''), 4200);
}

export async function ejecutar(button, error, operation) {
  button.disabled = true;
  mensaje(error, '');
  try {
    return await operation();
  } catch (failure) {
    mensaje(error, failure.message);
  } finally {
    button.disabled = false;
  }
}

export function poster(title, image, lazy = true) {
  const cover = nodo('div', {class: 'poster-frame'},
    nodo('span', {class: 'poster-fallback', 'aria-hidden': 'true'}, title));
  if (image) {
    const img = nodo('img', {src: image, alt: '', loading: lazy ? 'lazy' : 'eager'});
    img.addEventListener('error', () => img.remove(), {once: true});
    cover.append(img);
  }
  return cover;
}

export function campo(label, control) {
  return nodo('label', {}, label, control);
}

export const formatoNota = new Intl.NumberFormat('es-CO', {maximumFractionDigits: 2});
