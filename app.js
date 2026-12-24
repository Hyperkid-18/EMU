const apps = [
  { name: "Browser", icon: "globe", style: "app-browser" },
  { name: "Files", icon: "folder", style: "app-files" },
  { name: "Notes", icon: "note", style: "app-notes" },
  { name: "Photos", icon: "image", style: "app-photos" },
  { name: "Music", icon: "music", style: "app-music" },
  { name: "Settings", icon: "settings", style: "app-settings" },
  { name: "Calendar", icon: "note", style: "app-notes" },
  { name: "Weather", icon: "sun", style: "app-browser" },
];

const $ = (selector, root = document) => root.querySelector(selector);
const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];
const icon = (name) => `<svg class="icon"><use href="#i-${name}"></use></svg>`;
const launcher = $("#launcher-popover");
const quickPanel = $("#quick-popover");
const appWindow = $("#app-window");
let toastTimer;

function updateClock() {
  const now = new Date();
  const time = new Intl.DateTimeFormat(undefined, { hour: "numeric", minute: "2-digit" }).format(now);
  const date = new Intl.DateTimeFormat(undefined, { weekday: "long", month: "long", day: "numeric" }).format(now);
  $("#top-clock").textContent = time;
  $("#quick-clock").textContent = time;
  $("#top-date").textContent = date;
  $("#quick-date").textContent = date;
}
updateClock();
window.setInterval(updateClock, 30_000);

function appButton(app) {
  return `<button class="launcher-app" data-open="${app.name}"><span class="app-icon ${app.style}">${icon(app.icon)}</span><span>${app.name}</span></button>`;
}

function renderLauncher(search = "") {
  const matching = apps.filter(({ name }) => name.toLowerCase().includes(search.trim().toLowerCase()));
  $("#launcher-grid").innerHTML = matching.length ? matching.map(appButton).join("") : '<div class="launcher-empty">No apps found. Try another search.</div>';
}
renderLauncher();

const appContent = {
  Browser: () => `
    <div class="browser-bar">${icon("arrow")}<input id="browser-search" type="text" value="https://today.sol" aria-label="Browser address"><button id="browser-go" aria-label="Go">${icon("arrow")}</button></div>
    <div class="browser-hero"><div><span class="brand-mark">s</span><h3>A fresh start.</h3><p>The things you need, without the noise.</p></div></div>`,
  Files: () => `
    <h2 class="app-heading">My files</h2><p class="app-subtitle">A home for all the things you keep.</p>
    <div class="file-toolbar"><p>Home <span style="color:#706d81">/</span> Everything</p><button id="new-folder">${icon("plus")} New folder</button></div>
    <div class="file-grid">
      <button class="file-card" data-file="Designs"><span class="app-icon app-files">${icon("folder")}</span>Designs</button>
      <button class="file-card" data-file="Photos"><span class="app-icon app-photos">${icon("image")}</span>Photos</button>
      <button class="file-card" data-file="Notes"><span class="app-icon app-notes">${icon("note")}</span>Notes</button>
      <button class="file-card" data-file="Weekend.jpg"><span class="app-icon app-browser">${icon("image")}</span>Weekend.jpg</button>
      <button class="file-card" data-file="Playlist"><span class="app-icon app-music">${icon("music")}</span>Playlist</button>
    </div>`,
  Notes: () => `
    <div class="note-editor"><input id="note-title" value="A little reminder" aria-label="Note title"><textarea id="note-body" placeholder="Write something worth remembering...">Good ideas need a place to land.\n\nMake space for what matters. The rest can wait.</textarea><button class="primary-button note-save" id="save-note">Save note</button></div>`,
  Photos: () => `
    <h2 class="app-heading">A few good moments</h2><p class="app-subtitle">Your favorite little pieces of yesterday.</p>
    <div class="photo-grid">${Array.from({ length: 5 }, () => `<div class="photo-tile">${icon("image")}</div>`).join("")}</div>`,
  Music: () => `
    <h2 class="app-heading" style="text-align:center">A softer soundtrack</h2><p class="app-subtitle" style="text-align:center">A mix for finding your focus.</p>
    <div class="music-player"><div class="album-art">${icon("music")}</div><div class="track-info"><h3>Slow morning</h3><p>Small hours · Sunday set</p><div class="track-progress"><span></span></div><div class="track-times"><span>1:24</span><span>4:08</span></div><div class="player-controls"><button aria-label="Previous track">${icon("chevron")}</button><button class="play-button" id="music-play" aria-label="Play music">${icon("play")}</button><button aria-label="Next track">${icon("chevron")}</button></div></div></div>`,
  Settings: () => settingsContent("General"),
  Calendar: () => `
    <h2 class="app-heading">Your week, at a glance.</h2><p class="app-subtitle">A little space for everything you're making happen.</p>
    <div class="agenda-row"><div class="agenda-time">2:30<span>PM</span></div><div class="agenda-marker"></div><div class="agenda-detail"><strong>Design catch-up</strong><span>Studio room · 30 min</span></div></div>
    <div class="agenda-row agenda-next"><div class="agenda-time">4:00<span>PM</span></div><div class="agenda-marker"></div><div class="agenda-detail"><strong>Take a little walk</strong><span>A reminder to reset</span></div></div>
    <div class="agenda-row agenda-next"><div class="agenda-time">Tomorrow</div><div class="agenda-marker"></div><div class="agenda-detail"><strong>Make something just for fun</strong><span>Whenever you find a moment</span></div></div>`,
  Weather: () => `
    <h2 class="app-heading">The day outside</h2><p class="app-subtitle">A little sunshine, wherever you are.</p>
    <div class="weather-main" style="justify-content:flex-start;gap:22px"><div class="sun-illustration" style="width:90px;height:90px"><span style="width:43px;height:43px"></span></div><div><span class="temperature">21°</span><span class="weather-condition">Mostly sunny</span></div></div>
    <p style="margin-top:12px;color:#aaa7bb;font-size:11px">Feels like 22° <span style="margin:0 8px">·</span> High 24° <span style="margin:0 8px">·</span> Low 16°</p>`,
};

function settingsContent(section) {
  return `
    <div class="settings-layout"><nav class="settings-nav" aria-label="Settings sections">
      <button class="${section === "General" ? "active" : ""}" data-section="General">${icon("settings")} General</button>
      <button class="${section === "Appearance" ? "active" : ""}" data-section="Appearance">${icon("sun")} Appearance</button>
      <button class="${section === "Network" ? "active" : ""}" data-section="Network">${icon("wifi")} Network</button>
      <button class="${section === "Notifications" ? "active" : ""}" data-section="Notifications">${icon("bell")} Notifications</button>
    </nav><div class="settings-panel">${settingsPanel(section)}</div></div>`;
}

function settingsPanel(section) {
  if (section === "Appearance") return `
    <h3>Make it yours</h3><p>A little atmosphere goes a long way.</p>
    <div class="setting-row"><span><strong>Soft glow</strong><small>Gentle color accents across your space</small></span><button class="switch active" aria-label="Toggle soft glow"></button></div>
    <div class="setting-row"><span><strong>Reduce motion</strong><small>Keep transitions calm and simple</small></span><button class="switch" aria-label="Toggle reduce motion"></button></div>`;
  if (section === "Network") return `
    <h3>Stay connected</h3><p>Your connection, at a glance.</p>
    <div class="setting-row"><span><strong>Wi-Fi</strong><small>Home network · Connected</small></span><button class="switch active" aria-label="Toggle Wi-Fi"></button></div>
    <div class="setting-row"><span><strong>Bluetooth</strong><small>Available to pair</small></span><button class="switch active" aria-label="Toggle Bluetooth"></button></div>`;
  if (section === "Notifications") return `
    <h3>Only the important things</h3><p>Decide what gets your attention.</p>
    <div class="setting-row"><span><strong>Quiet hours</strong><small>Give yourself a little breathing room</small></span><button class="switch" aria-label="Toggle quiet hours"></button></div>
    <div class="setting-row"><span><strong>Calendar reminders</strong><small>A heads-up before your plans</small></span><button class="switch active" aria-label="Toggle calendar reminders"></button></div>`;
  return `
    <h3>Your desktop</h3><p>A comfortable place to get things done.</p>
    <div class="setting-row"><span><strong>Notifications</strong><small>Nothing new right now</small></span><button class="switch active" aria-label="Toggle notifications"></button></div>
    <div class="setting-row"><span><strong>Start with your favorite apps</strong><small>Keep your usual tools close</small></span><button class="switch active" aria-label="Toggle favorite apps"></button></div>`;
}

function openApp(name) {
  const app = apps.find((item) => item.name === name);
  if (!app) return;
  $("#window-title").textContent = name;
  const iconHolder = $("#window-app-icon");
  iconHolder.className = `app-icon ${app.style}`;
  iconHolder.innerHTML = icon(app.icon);
  $("#window-content").innerHTML = appContent[name]();
  appWindow.hidden = false;
  launcher.hidden = true;
  quickPanel.hidden = true;
  $("#app-search").value = "";
  renderLauncher();
  $$(".dock-app").forEach((button) => button.classList.toggle("is-open", button.dataset.open === name));
}

function showToast(message) {
  const toast = $("#toast");
  toast.textContent = message;
  toast.classList.add("visible");
  clearTimeout(toastTimer);
  toastTimer = window.setTimeout(() => toast.classList.remove("visible"), 2200);
}

function togglePopover(popover) {
  const willOpen = popover.hidden;
  launcher.hidden = true;
  quickPanel.hidden = true;
  popover.hidden = !willOpen;
  if (popover === launcher && willOpen) {
    $("#app-search").value = "";
    renderLauncher();
    window.setTimeout(() => $("#app-search").focus(), 0);
  }
}

document.addEventListener("click", (event) => {
  const target = event.target;
  if (!(target instanceof Element)) return;
  const openButton = target.closest("[data-open]");
  if (openButton) {
    openApp(openButton.dataset.open);
    return;
  }
  if (target.closest("#launcher-button, #dock-launcher")) {
    togglePopover(launcher);
    return;
  }
  if (target.closest("#quick-settings-button")) {
    togglePopover(quickPanel);
    return;
  }
  if (target.closest("#window-close, #window-minimize")) {
    appWindow.hidden = true;
    return;
  }
  if (target.closest("#window-maximize")) {
    appWindow.classList.toggle("maximized");
    const maximized = appWindow.classList.contains("maximized");
    appWindow.style.width = maximized ? "min(1000px, calc(100vw - 40px))" : "";
    appWindow.style.height = maximized ? "min(700px, calc(100svh - 105px))" : "";
    return;
  }
  if (target.closest("#launcher-settings, #quick-settings-open")) {
    openApp("Settings");
    return;
  }
  const toggle = target.closest(".quick-toggle");
  if (toggle) {
    const isActive = toggle.classList.toggle("active");
    toggle.querySelector("small").textContent = isActive
      ? (toggle.dataset.toggle === "wifi" ? "Connected" : "On")
      : "Off";
    return;
  }
  const section = target.closest("[data-section]");
  if (section) {
    $$(".settings-nav button").forEach((button) => button.classList.toggle("active", button === section));
    $(".settings-panel").innerHTML = settingsPanel(section.dataset.section);
    return;
  }
  const switchButton = target.closest(".switch");
  if (switchButton) {
    switchButton.classList.toggle("active");
    showToast(switchButton.classList.contains("active") ? "Setting turned on" : "Setting turned off");
    return;
  }
  if (target.closest("#save-note")) {
    const title = $("#note-title").value.trim() || "Untitled note";
    const text = $("#note-body").value.trim();
    $("#note-preview").textContent = text.split("\n").find((line) => line.trim()) || title;
    showToast("Note saved");
    return;
  }
  if (target.closest("#new-folder")) {
    const folderName = window.prompt("Name your new folder");
    if (folderName?.trim()) {
      const card = document.createElement("button");
      card.className = "file-card";
      card.dataset.file = folderName.trim();
      card.innerHTML = `<span class="app-icon app-files">${icon("folder")}</span>${escapeHtml(folderName.trim())}`;
      $(".file-grid").append(card);
      showToast(`Created “${folderName.trim()}”`);
    }
    return;
  }
  if (target.closest("#browser-go")) {
    const address = $("#browser-search").value.trim();
    showToast(address ? `Ready to explore ${address}` : "Enter a place to visit");
    return;
  }
  if (target.closest("#music-play")) {
    const button = target.closest("#music-play");
    button.innerHTML = button.dataset.playing === "true" ? icon("play") : "Ⅱ";
    button.dataset.playing = button.dataset.playing === "true" ? "false" : "true";
    return;
  }
  if (target.closest("#notifications-button")) {
    showToast("You're all caught up");
    return;
  }
  if (!target.closest(".popover, .dock-wrap, .topbar, .app-window")) {
    launcher.hidden = true;
    quickPanel.hidden = true;
  }
});

document.addEventListener("input", (event) => {
  if (event.target.id === "app-search") renderLauncher(event.target.value);
});

document.addEventListener("keydown", (event) => {
  if (event.key === "Escape") {
    launcher.hidden = true;
    quickPanel.hidden = true;
    appWindow.hidden = true;
  }
  if (event.key === "/" && !["INPUT", "TEXTAREA"].includes(document.activeElement.tagName)) {
    event.preventDefault();
    launcher.hidden = false;
    quickPanel.hidden = true;
    $("#app-search").focus();
  }
  if ((event.key === "Enter" || event.key === " ") && event.target.matches(".note-widget")) openApp("Notes");
});

function escapeHtml(text) {
  return text.replace(/[&<>"']/g, (character) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
  })[character]);
}

$("#note-preview").textContent = "Good ideas need a place to land.";

document.addEventListener("input", (event) => {
  if (event.target.matches(".brightness-control input")) {
    document.documentElement.style.setProperty("--wallpaper-brightness", `${event.target.value}%`);
    $(".desktop").style.filter = `brightness(${0.68 + Number(event.target.value) / 280})`;
  }
});
