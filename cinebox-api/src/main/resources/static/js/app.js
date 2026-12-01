import {consultarSesion, usuarioActivo} from './api.js';
import {cartelera} from './catalogo.js';
import {cerrarCuenta, cuentaAlDia, cuentaDialogo} from './cuenta.js';
import {abrirPelicula} from './pelicula.js';
import {perfil} from './perfil.js';
import {mensaje, q} from './ui.js';

const links = [...document.querySelectorAll('[data-nav]')];
let busquedaTimer;

function vista() {
  const hash = location.hash.slice(1);
  if (hash === 'ranking') return hash;
  if (hash === 'perfil' && usuarioActivo()) return hash;
  return 'cartelera';
}

async function refrescar() {
  const actual = vista();
  q('#catalog-view').hidden = actual === 'perfil';
  q('#profile-view').hidden = actual !== 'perfil';
  for (const link of links) {
    if (link.dataset.nav === actual) link.setAttribute('aria-current', 'page');
    else link.removeAttribute('aria-current');
  }
  const status = q('#page-status');
  mensaje(status, '');
  try {
    if (actual === 'perfil') await perfil(abrir, refrescar);
    else await cartelera(actual, abrir);
  } catch (error) {
    mensaje(status, error.message);
  }
}

async function cambiaCuenta() {
  cuentaAlDia();
  if (!usuarioActivo() && location.hash === '#perfil') history.replaceState(null, '', '#cartelera');
  await refrescar();
}

function mostrarCuenta(desdePelicula) {
  cuentaDialogo(async () => {
    await cambiaCuenta();
    if (desdePelicula) abrir(desdePelicula);
  });
}

function abrir(id) {
  return abrirPelicula(id, mostrarCuenta, refrescar);
}

q('#account-button').addEventListener('click', () => {
  if (usuarioActivo()) cerrarCuenta(cambiaCuenta);
  else mostrarCuenta();
});
addEventListener('hashchange', () => {
  if (location.hash !== '#contenido') refrescar();
});
q('#search-form').addEventListener('submit', event => {
  event.preventDefault();
  clearTimeout(busquedaTimer);
  refrescar();
});
q('#search-title').addEventListener('input', () => {
  clearTimeout(busquedaTimer);
  busquedaTimer = setTimeout(refrescar, 180);
});
q('#search-title').addEventListener('keydown', event => {
  if (event.key === 'Escape' && event.target.value) {
    event.target.value = '';
    clearTimeout(busquedaTimer);
    refrescar();
  }
});

try {
  await consultarSesion();
  await cambiaCuenta();
} catch (error) {
  await refrescar();
  mensaje(q('#page-status'), error.message);
}
