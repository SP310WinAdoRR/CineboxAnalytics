import { catalogo } from './catalogo.js';
import { listas } from './listas.js';
import { perfil } from './perfil.js';
import { gestion } from './gestion.js';

const pages = { peliculas: catalogo(), listas: listas(), perfil: perfil(), gestion: gestion() };
const nav = document.querySelector('nav');
const main = document.querySelector('main');

function navigate() {
  const hash = location.hash.slice(1);
  const page = Object.hasOwn(pages, hash) ? hash : 'peliculas';
  for (const section of main.children) section.hidden = section.id !== page;
  for (const link of nav.querySelectorAll('a')) {
    if (link.hash === '#' + page) link.setAttribute('aria-current', 'page');
    else link.removeAttribute('aria-current');
  }
  pages[page]();
}

window.addEventListener('hashchange', navigate);
navigate();
