const API = "";
const $ = (id) => document.getElementById(id);

function getToken() { return localStorage.getItem("accessToken") || ""; }
function setToken(t) {
  if (t) localStorage.setItem("accessToken", t);
  else localStorage.removeItem("accessToken");
  renderJwtState();
}
function renderJwtState() {
  const t = getToken();
  $("jwtState").textContent = t ? (t.slice(0, 18) + "…") : "brak";
}

async function request(path, { method="GET", body=null, auth=false } = {}) {
  try {
    const headers = { "Content-Type": "application/json" };
    if (auth) {
      const t = getToken();
      if (t) headers["Authorization"] = "Bearer " + t;
    }
    const res = await fetch(API + path, {
      method,
      headers,
      body: body ? JSON.stringify(body) : null
    });

    const text = await res.text();
    let json = null;
    try { json = text ? JSON.parse(text) : null; } catch { /* ignore */ }

    return { ok: res.ok, status: res.status, text, json };
  } catch (e) {
    return { ok: false, status: 0, text: String(e), json: null };
  }
}

function show(outEl, result) {
  const payload = result.json ? JSON.stringify(result.json, null, 2) : result.text;
  outEl.textContent = `HTTP ${result.status}\n` + (payload || "");
}

function escapeHtml(s) {
  return String(s)
    .replaceAll("&","&amp;")
    .replaceAll("<","&lt;")
    .replaceAll(">","&gt;")
    .replaceAll('"',"&quot;")
    .replaceAll("'","&#039;");
}

function renderPost(container, p, { showDelete=false } = {}) {
  const div = document.createElement("div");
  div.className = "post";
  const author = p.author?.username ?? "(?)";
  const created = p.createdAt ?? "";
  div.innerHTML = `
    <h3>#${p.id} — ${escapeHtml(p.title || "")}</h3>
    <div class="meta">
      <span>autor: <b>${escapeHtml(author)}</b></span>
      <span>${escapeHtml(created)}</span>
    </div>
    <div class="content">${escapeHtml(p.content || "")}</div>
  `;

  if (showDelete) {
    const btn = document.createElement("button");
    btn.className = "danger";
    btn.textContent = "Usuń";
    btn.onclick = async () => {
      if (!confirm(`Usunąć post #${p.id}?`)) return;
      const r = await request(`/posts/${p.id}`, { method: "DELETE", auth: true });
      if (!r.ok) alert(`Nie udało się usunąć (HTTP ${r.status})`);
      await refreshMine();
      await refreshAll();
    };
    const wrap = document.createElement("div");
    wrap.className = "actions";
    wrap.appendChild(btn);
    div.appendChild(wrap);
  }

  container.appendChild(div);
}

async function refreshAll() {
  const r = await request("/posts");
  const box = $("allPosts");
  box.innerHTML = "";
  if (!r.ok) {
    box.innerHTML = `<div class="status">HTTP ${r.status}\n${escapeHtml(r.text)}</div>`;
    return;
  }
  (r.json || []).forEach(p => renderPost(box, p, { showDelete:false }));
}

async function refreshMine() {
  const r = await request("/posts/mine", { auth: true });
  const box = $("myPosts");
  box.innerHTML = "";
  if (!r.ok) {
    box.innerHTML = `<div class="status">HTTP ${r.status}\n${escapeHtml(r.text)}</div>`;
    return;
  }
  (r.json || []).forEach(p => renderPost(box, p, { showDelete:true }));
}

// events
window.addEventListener("DOMContentLoaded", () => {
  renderJwtState();
  refreshAll();
  refreshMine();

  $("btnRegister").onclick = async () => {
    const body = {
      username: $("regUsername").value.trim(),
      email: $("regEmail").value.trim(),
      password: $("regPassword").value
    };
    const r = await request("/auth/register", { method: "POST", body });
    show($("regOut"), r);
  };

  $("btnLogin").onclick = async () => {
    const body = {
      email: $("logEmail").value.trim(),
      password: $("logPassword").value
    };
    const r = await request("/auth/login", { method: "POST", body });
    show($("logOut"), r);
    if (r.ok && r.json && r.json.accessToken) {
      setToken(r.json.accessToken);
      await refreshMine();
    }
  };

  $("btnLogout").onclick = async () => {
    setToken("");
    $("logOut").textContent = "---";
    $("postOut").textContent = "---";
    await refreshMine();
  };

  $("btnCreatePost").onclick = async () => {
    const body = {
      title: $("postTitle").value.trim(),
      content: $("postContent").value.trim()
    };
    const r = await request("/posts", { method: "POST", body, auth: true });
    show($("postOut"), r);
    if (r.ok) {
      $("postTitle").value = "";
      $("postContent").value = "";
      await refreshMine();
      await refreshAll();
    }
  };

  $("btnRefreshAll").onclick = refreshAll;
  $("btnRefreshMine").onclick = refreshMine;
});
