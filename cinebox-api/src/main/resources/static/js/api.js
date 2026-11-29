export async function api(path, method = 'GET', body) {
  const response = await fetch(path, {
    method,
    headers: body === undefined ? undefined : { 'Content-Type': 'application/json' },
    body: body === undefined ? undefined : JSON.stringify(body)
  });
  if (response.status === 204) return null;
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(`HTTP ${response.status} · ${data?.error ?? 'La operación no pudo completarse.'}`);
  }
  return data;
}

export function display(target, message, error = false) {
  target.textContent = message;
  target.dataset.error = error;
  target.hidden = !message;
}

export async function withStatus(target, action, submitButton) {
  display(target, '');
  if (submitButton) submitButton.disabled = true;
  try {
    await action();
  } catch (error) {
    display(target, error.message, true);
  } finally {
    if (submitButton) submitButton.disabled = false;
  }
}

export function node(tag, text, className) {
  const element = document.createElement(tag);
  if (text !== undefined) element.textContent = text;
  if (className) element.className = className;
  return element;
}

export function action(text, handler, className = 'secondary') {
  const button = node('button', text, className);
  button.type = 'button';
  button.addEventListener('click', handler);
  return button;
}

export function options(select, rows, value, label, placeholder) {
  const current = select.value;
  select.replaceChildren(new Option(placeholder, ''), ...rows.map(row => new Option(label(row), value(row))));
  select.value = [...select.options].some(option => option.value === current) ? current : '';
}

export function empty(text) {
  return node('p', text, 'empty');
}
