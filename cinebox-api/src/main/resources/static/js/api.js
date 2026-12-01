let estado = {usuario: null, csrf: null};

export function usuarioActivo() {
  return estado.usuario;
}

export async function api(path, method = 'GET', data) {
  const headers = {Accept: 'application/json'};
  if (method !== 'GET') headers['X-CineBox-CSRF'] = estado.csrf ?? '';
  if (data !== undefined) headers['Content-Type'] = 'application/json';
  const response = await fetch(path, {
    method, headers, body: data === undefined ? undefined : JSON.stringify(data),
    credentials: 'same-origin',
  });
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    const error = new Error(body.error ?? `No se pudo completar la operación (HTTP ${response.status}).`);
    error.status = response.status;
    throw error;
  }
  return response.status === 204 ? null : response.json();
}

export async function consultarSesion() {
  estado = await api('/sesion');
  return estado.usuario;
}

export async function entrar(data, registrar) {
  estado = await api(registrar ? '/sesion/registro' : '/sesion', 'POST', data);
  return estado.usuario;
}

export async function cambiarPlan(plan) {
  const usuarioId = estado.usuario?.usuId;
  const {plan: actualizado} = await api('/mi/plan', 'PUT', {plan});
  if (estado.usuario?.usuId === usuarioId && usuarioId != null) {
    estado = {...estado, usuario: {...estado.usuario, plan: actualizado}};
  }
  return actualizado;
}

export async function salir() {
  await api('/sesion', 'DELETE');
  return consultarSesion();
}
