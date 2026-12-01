import {entrar, salir, usuarioActivo} from './api.js';
import {aviso, boton, campo, dialogo, ejecutar, nodo, q} from './ui.js';

export function cuentaAlDia() {
  const usuario = usuarioActivo();
  q('#account-button').textContent = usuario ? 'Cerrar sesión' : 'Iniciar sesión';
  q('#profile-link').hidden = !usuario;
}

export function cuentaDialogo(cambio, registro = false) {
  const dialog = q('#account-dialog');
  const error = nodo('p', {role: 'alert', hidden: true, class: 'form-message'});
  const correo = nodo('input', {type: 'email', name: 'correo', autocomplete: 'email', required: true, maxlength: 150});
  const clave = nodo('input', {type: 'password', name: 'clave',
    autocomplete: registro ? 'new-password' : 'current-password', required: true, maxlength: 128,
    minlength: registro ? 10 : null});
  const submit = nodo('button', {type: 'submit', class: 'button'}, registro ? 'Crear cuenta' : 'Entrar');
  const form = nodo('form', {class: 'stack-form', onsubmit: event => {
    event.preventDefault();
    ejecutar(submit, error, async () => {
      const data = Object.fromEntries(new FormData(form));
      await entrar(data, registro);
      dialog.close();
      aviso(registro ? 'Tu cuenta está lista.' : 'Sesión iniciada.');
      await cambio();
    });
  }});
  if (registro) {
    const fecha = nodo('input', {type: 'date', name: 'fechaNacimiento', required: true});
    const maxFecha = new Date();
    maxFecha.setFullYear(maxFecha.getFullYear() - 13);
    fecha.max = maxFecha.toISOString().slice(0, 10);
    form.append(
      campo('Nombre público', nodo('input', {name: 'nombre', autocomplete: 'nickname', required: true, maxlength: 100})),
      campo('Fecha de nacimiento', fecha));
  }
  form.append(campo('Correo', correo), campo(registro ? 'Contraseña (10 caracteres o más)' : 'Contraseña', clave),
    error, submit);
  dialogo(dialog, q('#account-content'),
    nodo('h2', {id: 'account-title'}, registro ? 'Crear cuenta' : 'Iniciar sesión'),
    form, boton(registro ? 'Ya tengo una cuenta' : 'Crear una cuenta', () => cuentaDialogo(cambio, !registro), 'text-button'));
  q('input', form).focus();
}

export async function cerrarCuenta(cambio) {
  const button = q('#account-button');
  await ejecutar(button, q('#page-status'), async () => {
    await salir();
    aviso('Sesión cerrada.');
    await cambio();
  });
}
