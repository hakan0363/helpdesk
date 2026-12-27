"use strict";

const $ = id => document.getElementById(id);
const pageSize = 8;
const roles = { IT_MANAGER: "IT manager", REQUESTER: "Requester", TECHNICIAN: "Technician" };
const demoIds = {
  IT_MANAGER: ["demo-manager"],
  REQUESTER: demoUsers("requester", 10),
  TECHNICIAN: demoUsers("technician", 5)
};
const lastUser = {};
let actor = { role: "IT_MANAGER", id: demoIds.IT_MANAGER[0] };
let tickets = [];
let selected = null;
let page = 0;
let busy = false;

function demoUsers(role, count) {
  return Array.from({ length: count }, (_, i) => "demo-" + role + "-" + String(i + 1).padStart(2, "0"));
}

// Only static path data is used for icons. All API text goes through textContent.
const paths = {
  person: "M20 21v-2a5 5 0 0 0-5-5H9a5 5 0 0 0-5 5v2 M16 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0",
  chevron: "m6 9 6 6 6-6", forward: "m9 6 6 6-6 6", back: "m15 6-6 6 6 6",
  x: "M6 6l12 12M18 6 6 18", plus: "M12 5v14M5 12h14",
  refresh: "M20 11a8 8 0 0 0-14-5L3 9m0-6v6h6M4 13a8 8 0 0 0 14 5l3-3m0 6v-6h-6",
  search: "M18 10.5a7.5 7.5 0 1 1-15 0 7.5 7.5 0 0 1 15 0M16 16l5 5",
  history: "M3 11a9 9 0 1 1 2 7M3 5v6h6M12 7v5l3 2",
  clock: "M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0M12 7v5l3 2",
  up: "m5 12 7-7 7 7M5 19l7-7 7 7",
  calendar: "M4 5h16v16H4zM4 10h16M8 3v4m8-4v4",
  comment: "M4 5h16v11H10l-5 4v-4H4z",
  ticket: "M3 5h18v5a2 2 0 0 0 0 4v5H3v-5a2 2 0 0 0 0-4zM15 5v2m0 4v2m0 4v2"
};

function icon(key) {
  const ns = "http://www.w3.org/2000/svg";
  const svg = document.createElementNS(ns, "svg");
  svg.setAttribute("viewBox", "0 0 24 24");
  svg.setAttribute("aria-hidden", "true");
  svg.classList.add("icon");
  const path = document.createElementNS(ns, "path");
  path.setAttribute("d", paths[key]);
  svg.append(path);
  return svg;
}

function el(tag, cls, text) {
  const node = document.createElement(tag);
  if (cls) node.className = cls;
  if (text != null) node.textContent = text;
  return node;
}

function button(label, action) {
  const node = el("button", "", label);
  node.type = "button";
  node.onclick = action;
  return node;
}

const date = new Intl.DateTimeFormat("en", {
  month: "short", day: "numeric", year: "numeric", hour: "2-digit", minute: "2-digit"
});
const timestamp = value => date.format(new Date(value));
const readable = value => value[0] + value.slice(1).toLowerCase().replaceAll("_", " ");
const shortId = id => "#" + id.slice(-8).toUpperCase();

function statusBadge(ticket) {
  return el("span", "badge " + ticket.status, readable(ticket.status));
}

function priorityBadge(ticket) {
  const badge = el("span", "priority " + ticket.priority, ticket.priority);
  const bars = el("span", "bars");
  bars.append(el("i"), el("i"), el("i"), el("i"));
  badge.prepend(bars);
  return badge;
}

function escalation() {
  const label = el("span", "escalation", "Escalated");
  label.prepend(icon("up"));
  return label;
}

function notice(message = "", error = false) {
  $("notice").hidden = !message;
  $("notice").className = error ? "error" : "";
  $("notice").textContent = message;
  if (error) $("notice").scrollIntoView({ block: "nearest" });
}

const conflicts = {
  OWN_TICKET: "This technician is the one who made this request. Select a different technician.",
  SAME_TECHNICIAN: "This technician is already assigned.",
  CAPACITY_REACHED: "This technician is at capacity. Choose another technician.",
  NOT_QUALIFIED: "This technician does not cover the ticket category.",
  INVALID_STATUS_TRANSITION: "This action is unavailable in the current ticket status.",
  LIMIT_REACHED: "This ticket cannot be reopened again. Create a new ticket.",
  WINDOW_EXPIRED: "This ticket was closed too long ago to reopen. Create a new ticket.",
  TICKET_CLOSED: "This ticket is closed. Reopen it to add a comment."
};

async function api(path, body, user = actor, base = "/api/tickets") {
  const headers = { "X-Actor-Id": user.id, "X-Actor-Role": user.role };
  const options = { headers, cache: "no-store" };
  if (body) {
    headers["Content-Type"] = "application/json";
    options.method = "POST";
    options.body = JSON.stringify(body);
  }
  let response;
  try {
    response = await fetch(base + path, options);
  } catch {
    throw new Error("Request failed. Check the connection and use a valid demo user ID.");
  }
  const data = await response.json().catch(() => null);
  if (response.ok && data) return data;
  const messages = {
    400: "Check the highlighted fields.",
    403: "Access denied. Check your user ID and role.",
    404: "Ticket or technician not found. Check the ID and refresh.",
    409: conflicts[data?.reason] ?? "This action conflicts with the ticket. Refresh and try again."
  };
  const error = new Error(messages[response.status] ?? "Unable to load the response. Refresh and try again.");
  error.fields = data?.errors;
  throw error;
}

function clearErrors(form) {
  form.querySelectorAll(".field-error").forEach(node => node.remove());
  form.querySelectorAll("[aria-invalid]").forEach(node => {
    node.removeAttribute("aria-invalid");
    node.removeAttribute("aria-describedby");
  });
  form.querySelector(".error").textContent = "";
}

document.addEventListener("input", event => {
  const input = event.target;
  if (!input.form) return;
  if (input.hasAttribute("aria-invalid")) {
    $(input.getAttribute("aria-describedby"))?.remove();
    input.removeAttribute("aria-invalid");
    input.removeAttribute("aria-describedby");
  }
  if (!input.form.querySelector("[aria-invalid]")) input.form.querySelector(".error").textContent = "";
});

function showError(error, form) {
  if (!form) return notice(error.message, true);
  const summary = form.querySelector(".error");
  summary.textContent = error.message;
  for (const [key, message] of Object.entries(error.fields ?? {})) {
    const name = { "X-Actor-Id": "actor", "X-Actor-Role": "role" }[key] ?? key;
    const input = form.elements.namedItem(name);
    if (!input) {
      summary.textContent = key + " — " + message;
      continue;
    }
    const hint = el("span", "field-error", message);
    hint.id = "error-" + name;
    input.after(hint);
    input.setAttribute("aria-invalid", "true");
    input.setAttribute("aria-describedby", hint.id);
  }
  form.querySelector("[aria-invalid]")?.focus();
  if (!form.querySelector("[aria-invalid]")) summary.scrollIntoView({ block: "nearest" });
}

// Serialize user changes and mutations so one identity never sees another's late response.
async function run(task, form) {
  if (busy) return;
  busy = true;
  notice();
  if (form) clearErrors(form);
  const containers = document.querySelectorAll("header,main,dialog[open]");
  containers.forEach(node => node.inert = true);
  let failure;
  try {
    await task();
  } catch (error) {
    failure = error;
  } finally {
    containers.forEach(node => node.inert = false);
    busy = false;
  }
  if (failure) {
    const visibleForm = form?.isConnected && !form.closest("dialog:not([open])");
    showError(failure, visibleForm ? form : null);
  }
}

function filtered() {
  const term = $("search").value.trim().toLowerCase();
  return tickets.filter(t => (!term || t.title.toLowerCase().includes(term) || t.id.includes(term.replace(/^#/, "")))
    && (!$("status").value || t.status === $("status").value)
    && (!$("priority").value || t.priority === $("priority").value));
}

function renderRows() {
  const results = filtered();
  const start = page * pageSize;
  $("count").textContent = tickets.length;
  $("rows").replaceChildren();
  for (const ticket of results.slice(start, start + pageSize)) {
    const row = button("", () => run(() => selectTicket(ticket.id, true)));
    row.className = "row item";
    row.setAttribute("aria-pressed", ticket.id === selected);
    const subject = el("span", "subject");
    const meta = el("span", "meta", shortId(ticket.id));
    const created = el("span", "", timestamp(ticket.createdAt));
    meta.append(created);
    if (ticket.escalated) meta.append(escalation());
    subject.append(el("strong", "", ticket.title), meta);
    row.append(subject, statusBadge(ticket), priorityBadge(ticket));
    $("rows").append(row);
  }
  if (!results.length) {
    $("rows").append(el("p", "empty", tickets.length ? "No matches. Try a different search or filter." : "No tickets for this user."));
  }
  $("range").textContent = results.length
    ? (start + 1) + "–" + Math.min(start + pageSize, results.length) + " of " + results.length
    : "0 tickets";
  $("prev").disabled = page === 0;
  $("next").disabled = start + pageSize >= results.length;
}

function resetFilters() {
  for (const id of ["search", "status", "priority"]) $(id).value = "";
  page = 0;
}

function emptyDetail(text) {
  const placeholder = el("div", "empty", text);
  placeholder.prepend(icon("ticket"));
  $("detail").replaceChildren(placeholder);
}

async function selectTicket(id, scroll = false) {
  selected = id;
  renderRows();
  if (!id) return emptyDetail("Select a ticket to see details.");
  emptyDetail("Loading ticket…");
  try {
    const ticket = await api("/" + id);
    // The ticket stays usable when only its comments fail to load.
    const comments = await api("/" + id + "/comments").catch(error => error);
    renderDetail(ticket, comments);
    if (scroll && matchMedia("(max-width: 900px)").matches) $("detail").scrollIntoView({ block: "start" });
  } catch (error) {
    emptyDetail("Could not load this ticket.");
    throw error;
  }
}

async function load(preferred = selected, user = actor) {
  const data = await api("", null, user);
  if (user !== actor) {
    actor = user;
    resetFilters();
    $("identity").close();
    $("ticketForm").reset();
    renderIdentity();
  }
  tickets = data;
  await loadBreaches();
  const results = filtered();
  const index = results.findIndex(t => t.id === preferred);
  page = Math.floor(Math.max(index, 0) / pageSize);
  await selectTicket(results[index]?.id ?? results[0]?.id);
}

// Only the IT manager may read the dashboard. The ticket list stays usable when this request fails.
async function loadBreaches() {
  const list = $("breachList");
  list.replaceChildren();
  $("breachTotal").textContent = "";
  $("breaches").hidden = actor.role !== "IT_MANAGER";
  if ($("breaches").hidden) return;
  try {
    const { totalBreaches, breachedTickets } = await api("", null, actor, "/api/dashboard");
    $("breachTotal").textContent = "Total " + totalBreaches;
    list.append(breachedTickets.length ? breachTable(breachedTickets) : el("p", "", "No SLA breaches."));
  } catch (error) {
    const message = el("p", "error", "Could not load the SLA breaches. " + error.message);
    message.setAttribute("role", "alert");
    list.append(message);
  }
}

function breachTable(breached) {
  const table = el("table");
  const head = table.createTHead().insertRow();
  for (const label of ["Ticket", "Status", "Priority", "Breaches"]) {
    const cell = el("th", "", label);
    cell.scope = "col";
    head.append(cell);
  }
  const body = table.createTBody();
  for (const ticket of breached) {
    const row = body.insertRow();
    row.insertCell().append(el("strong", "", ticket.title), el("small", "", shortId(ticket.id)));
    row.insertCell().append(statusBadge(ticket));
    row.insertCell().append(priorityBadge(ticket));
    row.insertCell().textContent = ticket.breachCount;
  }
  return table;
}

function renderHistory(ticket) {
  const section = el("section", "history");
  const heading = el("h3", "", "History");
  heading.prepend(icon("history"));
  section.append(heading);
  const list = el("ol");
  for (const event of [...ticket.history].reverse()) {
    const item = el("li");
    const value = v => v == null ? "None" : event.changeType === "STATUS" ? readable(v) : v;
    const change = event.changeType === "CREATION" ? "" : " · " + value(event.oldValue) + " → " + value(event.newValue);
    item.append(el("strong", "", readable(event.changeType) + change),
      el("small", "", (event.changedBy?.id ?? "System") + " · " + timestamp(event.changedAt)));
    if (event.reason) item.append(el("p", "user-text", event.reason));
    list.append(item);
  }
  section.append(list);
  return section;
}

function renderComments(ticket, comments) {
  const section = el("section", "comments");
  const heading = el("h3", "", "Comments");
  heading.prepend(icon("comment"));
  section.append(heading);
  if (comments instanceof Error) {
    section.append(el("p", "error", "Could not load the comments. " + comments.message));
  } else if (!comments.length) {
    section.append(el("p", "none", "No comments yet."));
  } else {
    const list = el("ol");
    for (const comment of comments) {
      const item = el("li");
      item.append(el("strong", "", comment.author.id),
        el("small", "", roles[comment.author.role] + " · " + timestamp(comment.createdAt)),
        el("p", "user-text", comment.text));
      list.append(item);
    }
    section.append(list);
  }
  section.append(commentForm(ticket));
  return section;
}

// Always shown: the API decides who may comment, on which ticket and how long the text may be.
function commentForm(ticket) {
  const form = el("form");
  form.noValidate = true;
  const label = el("label", "", "Add a comment");
  const input = el("textarea");
  input.name = "text";
  input.rows = 3;
  label.append(input);
  const error = el("div", "error");
  error.setAttribute("role", "alert");
  const actions = el("div", "actions");
  actions.append(el("button", "primary", "Add comment"));
  form.append(label, error, actions);
  form.onsubmit = e => {
    e.preventDefault();
    run(async () => {
      await api("/" + ticket.id + "/comments", { text: input.value });
      await selectTicket(ticket.id);
      notice("Comment added.");
    }, form);
  };
  return form;
}

async function update(ticket, path, body, message) {
  await api("/" + ticket.id + path, body);
  resetFilters();
  await load(ticket.id);
  notice(message);
}

function renderActions(ticket) {
  const actions = el("section", "ticket-actions");
  // Role, requester and status select controls only. The server decides authorization and transitions.
  const isRequester = actor.id === ticket.requesterId;
  if (actor.role === "IT_MANAGER") {
    const form = el("form");
    const label = el("label", "", "Technician ID");
    const input = el("input");
    input.name = "technicianId";
    input.setAttribute("list", "technicians");
    input.placeholder = "Choose or enter ID";
    input.autocomplete = "off";
    const submit = el("button", "primary", "Assign");
    const line = el("div", "assignment");
    label.htmlFor = input.id = "technicianId";
    line.append(input, submit);
    const error = el("div", "error");
    error.setAttribute("role", "alert");
    form.append(label, line, error);
    form.onsubmit = e => {
      e.preventDefault();
      run(() => update(ticket, "/assignment", { technicianId: input.value.trim() }, "Ticket assigned."), form);
    };
    actions.append(form);
  }
  const options = actor.role === "TECHNICIAN"
    ? [["Start work", "IN_PROGRESS"], ["Resolve", "RESOLVED"]]
    : [];
  if (isRequester && ticket.status === "RESOLVED") options.push(["Close ticket", "CLOSED"]);
  for (const [text, status] of options) {
    const action = button(text, () => run(() => update(ticket, "/status", { status }, "Ticket updated.")));
    actions.append(action);
  }
  if (isRequester && ["RESOLVED", "CLOSED"].includes(ticket.status)) {
    actions.append(button("Reopen ticket", () => run(() => update(ticket, "/reopen", {}, "Ticket reopened."))));
  }
  actions.hidden = !actions.hasChildNodes();
  return actions;
}

function renderDetail(ticket, comments) {
  const top = el("div", "detail-top");
  const ref = el("span", "ref", shortId(ticket.id));
  ref.prepend(icon("ticket"));
  ref.title = ticket.id;
  top.append(ref, statusBadge(ticket), priorityBadge(ticket));
  const name = el("h2", "user-text", ticket.title);
  const description = el("p", "user-text", ticket.description);
  const times = el("dl");
  for (const [symbol, label, value] of [["calendar", "Created", ticket.createdAt],
    ["clock", "Response deadline", ticket.responseDeadlineAt]]) {
    const term = el("dt", "", label);
    term.prepend(icon(symbol));
    times.append(term, el("dd", "", timestamp(value)));
  }
  const requester = el("dt", "", "Requester");
  requester.prepend(icon("person"));
  times.prepend(requester, el("dd", "", ticket.requesterId));
  const info = el("div", "info");
  info.append(top, name);
  if (ticket.escalated) info.append(escalation());
  info.append(description, times);
  $("detail").replaceChildren(info, renderActions(ticket), renderComments(ticket, comments),
    renderHistory(ticket));
}

function renderIdentity() {
  $("roleName").textContent = roles[actor.role];
  $("userName").textContent = actor.id;
  lastUser[actor.role] = actor.id;
}

function fillUsers() {
  const role = $("actorForm").elements.role.value;
  $("users").replaceChildren(...demoIds[role].map(id => new Option(id, id)));
  $("actorForm").elements.actor.value = lastUser[role] ?? demoIds[role][0];
}

document.querySelectorAll("[data-icon]").forEach(node => node.append(icon(node.dataset.icon)));
document.querySelectorAll("[data-close]").forEach(node => {
  node.onclick = () => node.closest("dialog").close();
});
document.querySelectorAll("dialog").forEach(node => {
  node.oncancel = e => { if (busy) e.preventDefault(); };
});
$("requesters").append(...demoIds.REQUESTER.map(id => new Option(id, id)));
$("technicians").append(...demoIds.TECHNICIAN.map(id => new Option(id, id)));
$("switch").onclick = () => {
  const form = $("actorForm");
  clearErrors(form);
  form.elements.role.value = actor.role;
  fillUsers();
  $("identity").showModal();
};
$("actorForm").elements.role.onchange = fillUsers;
$("actorForm").onsubmit = event => {
  event.preventDefault();
  const form = event.currentTarget;
  const user = { role: form.elements.role.value, id: form.elements.actor.value.trim() };
  run(() => load(selected, user), form);
};
$("new").onclick = () => {
  clearErrors($("ticketForm"));
  $("creator").textContent = actor.id;
  // A disabled field is not sent. The API checks who may name another user.
  const forUser = $("ticketForm").elements.forUserId;
  forUser.disabled = forUser.parentElement.hidden = actor.role !== "IT_MANAGER";
  $("create").showModal();
};
$("ticketForm").onsubmit = event => {
  event.preventDefault();
  const form = event.currentTarget;
  run(async () => {
    const request = Object.fromEntries(new FormData(form));
    // Left empty means "for myself"; the API rejects a blank forUserId.
    if (!request.forUserId) delete request.forUserId;
    const created = await api("", request);
    $("create").close();
    form.reset();
    resetFilters();
    await load(created.id);
    notice("Ticket " + shortId(created.id) + " created.");
  }, form);
};
$("refresh").onclick = () => run(() => load());
function showPage(index) {
  page = index;
  selected = null;
  renderRows();
  emptyDetail("Select a ticket to see details.");
}
$("prev").onclick = () => showPage(page - 1);
$("next").onclick = () => showPage(page + 1);
for (const id of ["search", "status", "priority"]) $(id).oninput = () => showPage(0);

renderIdentity();
renderRows();
run(() => load());
