/* ============================================
   SIGHOSP – ClinicalCare S.A.S.
   Sprint 1: Utilidades JavaScript globales
   ============================================ */

const API = '/api';

// ---- Sesión ----
const Auth = {
  save(data) {
    localStorage.setItem('sighosp_token', data.token);
    localStorage.setItem('sighosp_user', JSON.stringify({
      id: data.id,
      nombre: data.nombreCompleto,
      correo: data.correo,
      rol: data.rol,
      avatar: data.avatarUrl
    }));
  },
  token()   { return localStorage.getItem('sighosp_token'); },
  user()    { const u = localStorage.getItem('sighosp_user'); return u ? JSON.parse(u) : null; },
  loggedIn(){ return !!this.token() && !!this.user(); },
  logout()  { localStorage.removeItem('sighosp_token'); localStorage.removeItem('sighosp_user'); window.location.href = '/login.html'; },
  headers() { return { 'Content-Type': 'application/json', 'Authorization': 'Bearer ' + this.token() }; }
};

// ---- Protección de rutas (F-07) ----
// Llamar al inicio de cada página protegida
function requireAuth(rolesPermitidos = []) {
  if (!Auth.loggedIn()) {
    window.location.href = '/login.html';
    return false;
  }
  if (rolesPermitidos.length > 0) {
    const rol = Auth.user().rol;
    if (!rolesPermitidos.includes(rol)) {
      window.location.href = '/sin-acceso.html';
      return false;
    }
  }
  return true;
}

// ---- Redirección post-login según rol (F-03) ----
function redirectByRole(rol) {
  const routes = {
    PACIENTE:       '/dashboard-paciente.html',
    MEDICO:         '/dashboard-medico.html',
    ENFERMERO:      '/dashboard-enfermero.html',
    ADMINISTRATIVO: '/dashboard-admin.html',
    FARMACEUTICO:   '/farmacia.html',            // Sprint 4
    LABORATORISTA:  '/laboratorio-resultados.html', // Sprint 4
    AUDITOR_MEDICO: '/dashboard-medico.html',    // Sprint 5
    ADMINISTRADOR:  '/dashboard-admin.html'
  };
  window.location.href = routes[rol] || '/dashboard-paciente.html';
}

// ---- Fetch helpers ----
async function apiFetch(endpoint, options = {}) {
  const resp = await fetch(API + endpoint, {
    headers: Auth.headers(),
    ...options
  });
  const data = await resp.json();
  if (!resp.ok) throw { status: resp.status, ...data };
  return data;
}

async function apiPublic(endpoint, options = {}) {
  const resp = await fetch(API + endpoint, {
    headers: { 'Content-Type': 'application/json' },
    ...options
  });
  const data = await resp.json();
  if (!resp.ok) throw { status: resp.status, ...data };
  return data;
}

// ---- UI helpers ----
function showAlert(id, msg, type = 'error') {
  const el = document.getElementById(id);
  if (!el) return;
  el.className = `alert alert-${type} show`;
  el.innerHTML = (type === 'error' ? '⚠️ ' : '✅ ') + msg;
}
function hideAlert(id) {
  const el = document.getElementById(id);
  if (el) el.className = 'alert';
}
function showFieldError(fieldId, msg) {
  const f = document.getElementById('err-' + fieldId);
  const i = document.getElementById(fieldId);
  if (f) { f.textContent = msg; f.classList.add('show'); }
  if (i) i.classList.add('error');
}
function clearFieldErrors() {
  document.querySelectorAll('.field-error').forEach(e => { e.classList.remove('show'); e.textContent = ''; });
  document.querySelectorAll('input.error, select.error').forEach(e => e.classList.remove('error'));
}
function setLoading(btnId, loading, label = 'Guardar') {
  const btn = document.getElementById(btnId);
  if (!btn) return;
  btn.disabled = loading;
  btn.textContent = loading ? 'Procesando…' : label;
}

// ---- Sidebar builder (F-06) ----
function buildSidebar(modulos, currentRoute) {
  const nav = document.getElementById('sidebar-nav');
  if (!nav || !modulos) return;
  nav.innerHTML = '';
  modulos.forEach(m => {
    const a = document.createElement('a');
    a.href = m.disponible ? m.ruta : '#';
    a.className = 'nav-item' + (m.activo ? ' active' : '') + (!m.disponible ? ' disabled' : '');
    a.innerHTML = `
      <span class="nav-icon">${iconFor(m.icono)}</span>
      <span>${m.nombre}</span>
      ${!m.disponible ? '<span class="coming-soon">Próx.</span>' : ''}
    `;
    if (!m.disponible) a.addEventListener('click', e => e.preventDefault());
    nav.appendChild(a);
  });
}

function iconFor(name) {
  const icons = {
    home: '🏠', calendar: '📅', 'calendar-check': '📋',
    'file-medical': '📄', 'file-medical-alt': '📋',
    flask: '🧪', pills: '💊', video: '🎥',
    receipt: '🧾', prescription: '💊',
    'bell-exclamation': '🔔', bell: '🔔'
  };
  return icons[name] || '📌';
}

// ---- Topbar/Avatar ----
function renderUserBar() {
  const u = Auth.user();
  if (!u) return;
  const initials = u.nombre.split(' ').map(w => w[0]).join('').substring(0, 2).toUpperCase();
  const elAvatar = document.getElementById('user-avatar');
  const elName   = document.getElementById('user-name');
  const elRole   = document.getElementById('user-role');
  if (elAvatar) elAvatar.textContent = initials;
  if (elName)   elName.textContent   = u.nombre;
  if (elRole)   elRole.textContent   = formatRole(u.rol);
  // topbar
  const tbName = document.getElementById('topbar-username');
  if (tbName)  tbName.textContent = u.nombre.split(' ')[0];
  const tbAvatar = document.getElementById('topbar-avatar');
  if (tbAvatar) tbAvatar.textContent = initials;
}

function formatRole(rol) {
  const r = { PACIENTE:'Paciente', MEDICO:'Médico', ENFERMERO:'Enfermero/a',
    ADMINISTRATIVO:'Administrativo', FARMACEUTICO:'Farmacéutico',
    ADMINISTRADOR:'Administrador' };
  return r[rol] || rol;
}

// ---- Sidebar toggle (responsive) ----
function initSidebarToggle() {
  const btn = document.getElementById('btn-menu');
  const sidebar = document.getElementById('sidebar');
  const overlay = document.getElementById('overlay');
  if (!btn || !sidebar) return;
  btn.addEventListener('click', () => {
    sidebar.classList.toggle('open');
    if (overlay) overlay.classList.toggle('show');
  });
  if (overlay) overlay.addEventListener('click', () => {
    sidebar.classList.remove('open');
    overlay.classList.remove('show');
  });
}

// Ocultar loader de página
function hideLoader() {
  const l = document.getElementById('page-loader');
  if (l) l.style.display = 'none';
}
