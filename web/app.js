// Silent Signals Frontend Application
// Communicates with the Java OOPS backend via REST JSON endpoints.

const state = {
    board: {
        categories: [],
        cards: [],
        currentMessage: { cards: [], combinedText: "" },
        savedMessages: []
    },
    activeCategory: "all",
    activeView: "home",
    selectedCustomIcon: "star",
    speechRate: 1.0,
    autoSpeakCard: false
};

// Crisp inline SVG pictograms for every card and custom icon option
const ICONS = {
    happy: `<svg viewBox="0 0 64 64" width="52" height="52"><circle cx="32" cy="32" r="24" fill="#FFD166" stroke="#1E293B" stroke-width="3"/><circle cx="23" cy="26" r="3" fill="#1E293B"/><circle cx="41" cy="26" r="3" fill="#1E293B"/><path d="M21 37c2.5 5 19.5 5 22 0" fill="none" stroke="#1E293B" stroke-width="3.2" stroke-linecap="round"/></svg>`,
    sad: `<svg viewBox="0 0 64 64" width="52" height="52"><circle cx="32" cy="32" r="24" fill="#A5D8FF" stroke="#1E293B" stroke-width="3"/><circle cx="23" cy="26" r="3" fill="#1E293B"/><circle cx="41" cy="26" r="3" fill="#1E293B"/><path d="M22 43c3-5 17-5 20 0" fill="none" stroke="#1E293B" stroke-width="3.2" stroke-linecap="round"/><path d="M44 33c2 4 4 6 0 9-4-3-2-5 0-9Z" fill="#3B82F6"/></svg>`,
    angry: `<svg viewBox="0 0 64 64" width="52" height="52"><circle cx="32" cy="32" r="24" fill="#FF8787" stroke="#1E293B" stroke-width="3"/><path d="M18 22l9 4M46 22l-9 4" stroke="#1E293B" stroke-width="3" stroke-linecap="round"/><circle cx="23" cy="29" r="2.8" fill="#1E293B"/><circle cx="41" cy="29" r="2.8" fill="#1E293B"/><path d="M23 44c3-4 15-4 18 0" fill="none" stroke="#1E293B" stroke-width="3.2" stroke-linecap="round"/></svg>`,
    scared: `<svg viewBox="0 0 64 64" width="52" height="52"><circle cx="32" cy="32" r="24" fill="#D0BFFF" stroke="#1E293B" stroke-width="3"/><circle cx="23" cy="26" r="3.5" fill="#FFFFFF" stroke="#1E293B" stroke-width="2"/><circle cx="41" cy="26" r="3.5" fill="#FFFFFF" stroke="#1E293B" stroke-width="2"/><ellipse cx="32" cy="42" rx="6" ry="7" fill="#1E293B"/></svg>`,
    excited: `<svg viewBox="0 0 64 64" width="52" height="52"><circle cx="32" cy="32" r="24" fill="#FFE066" stroke="#1E293B" stroke-width="3"/><path d="M20 24l3-4 3 4-3 4zM38 24l3-4 3 4-3 4z" fill="#1E293B"/><path d="M20 35c2 8 22 8 24 0Z" fill="#FF6B6B" stroke="#1E293B" stroke-width="2.5"/></svg>`,
    water: `<svg viewBox="0 0 64 64" width="52" height="52"><path d="M32 10C32 10 16 28 16 39a16 16 0 0 0 32 0c0-11-16-29-16-29Z" fill="#4DABF7" stroke="#1E293B" stroke-width="3"/><path d="M24 39a8 8 0 0 0 8 8" fill="none" stroke="#FFFFFF" stroke-width="3" stroke-linecap="round"/></svg>`,
    food: `<svg viewBox="0 0 64 64" width="52" height="52"><circle cx="32" cy="34" r="20" fill="#FFFFFF" stroke="#1E293B" stroke-width="3"/><circle cx="32" cy="34" r="13" fill="#FFA94D" stroke="#1E293B" stroke-width="2"/><path d="M12 16v32M8 16v10c0 3 8 3 8 0V16M52 16v32" stroke="#1E293B" stroke-width="2.8" stroke-linecap="round"/></svg>`,
    restroom: `<svg viewBox="0 0 64 64" width="52" height="52"><rect x="14" y="10" width="36" height="44" rx="8" fill="#E7F5FF" stroke="#1E293B" stroke-width="3"/><circle cx="25" cy="23" r="4" fill="#1E293B"/><path d="M20 30h10v14H20z" fill="#3B82F6"/><circle cx="40" cy="23" r="4" fill="#1E293B"/><path d="M35 30h10l2 14H33z" fill="#EC4899"/></svg>`,
    sleep: `<svg viewBox="0 0 64 64" width="52" height="52"><path d="M42 16a18 18 0 1 0 6 31 15 15 0 0 1-6-31Z" fill="#FFD43B" stroke="#1E293B" stroke-width="3"/><path d="M38 18h10l-10 10h10" fill="none" stroke="#1E293B" stroke-width="2.8" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
    help: `<svg viewBox="0 0 64 64" width="52" height="52"><circle cx="32" cy="32" r="23" fill="#FF6B6B" stroke="#1E293B" stroke-width="3"/><circle cx="32" cy="32" r="11" fill="#FFFFFF" stroke="#1E293B" stroke-width="2.5"/><path d="M32 25v8M32 38h.01" stroke="#B91C1C" stroke-width="3.5" stroke-linecap="round"/></svg>`,
    "please-help": `<svg viewBox="0 0 64 64" width="52" height="52"><path d="M18 38l10-16c1.5-2.5 5-1 4 2l-4 10h12c2.5 0 3.5 3 1.5 4.8L33 48H18Z" fill="#FFD8A8" stroke="#1E293B" stroke-width="3" stroke-linejoin="round"/><path d="M45 14v10M45 29h.01" stroke="#1D6FE8" stroke-width="3.5" stroke-linecap="round"/></svg>`,
    "need-something": `<svg viewBox="0 0 64 64" width="52" height="52"><rect x="12" y="14" width="40" height="30" rx="8" fill="#FFFFFF" stroke="#1E293B" stroke-width="3"/><path d="M24 44l-6 9 13-9" fill="#FFFFFF" stroke="#1E293B" stroke-width="3" stroke-linejoin="round"/><circle cx="24" cy="29" r="3" fill="#1D6FE8"/><circle cx="32" cy="29" r="3" fill="#1D6FE8"/><circle cx="40" cy="29" r="3" fill="#1D6FE8"/></svg>`,
    "go-outside": `<svg viewBox="0 0 64 64" width="52" height="52"><rect x="12" y="12" width="22" height="40" rx="3" fill="#8CE99A" stroke="#1E293B" stroke-width="3"/><circle cx="29" cy="32" r="2.5" fill="#1E293B"/><path d="M38 32h16M48 25l7 7-7 7" fill="none" stroke="#1E293B" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
    hello: `<svg viewBox="0 0 64 64" width="52" height="52"><path d="M22 36V19a3 3 0 1 1 6 0v12m0-15a3 3 0 1 1 6 0v15m0-12a3 3 0 1 1 6 0v14c0 9-5 16-13 16-6 0-11-4-13-10l-3-8a3 3 0 0 1 5.6-2.2L22 36Z" fill="#FFD8A8" stroke="#1E293B" stroke-width="2.8" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
    "thank-you": `<svg viewBox="0 0 64 64" width="52" height="52"><path d="M32 52S12 39 12 24a11 11 0 0 1 20-6 11 11 0 0 1 20 6c0 15-20 28-20 28Z" fill="#FF6B8B" stroke="#1E293B" stroke-width="3" stroke-linejoin="round"/></svg>`,
    goodbye: `<svg viewBox="0 0 64 64" width="52" height="52"><circle cx="24" cy="22" r="8" fill="#FFD8A8" stroke="#1E293B" stroke-width="3"/><path d="M12 50c0-9 6-14 12-14s12 5 12 14" fill="#74C0FC" stroke="#1E293B" stroke-width="3"/><path d="M40 24c4-4 10-4 14 0M42 32h12" stroke="#1E293B" stroke-width="3" stroke-linecap="round"/></svg>`,
    sorry: `<svg viewBox="0 0 64 64" width="52" height="52"><circle cx="32" cy="32" r="23" fill="#FFE066" stroke="#1E293B" stroke-width="3"/><path d="M20 25c2-2 5-2 7 0M37 25c2-2 5-2 7 0" fill="none" stroke="#1E293B" stroke-width="2.8" stroke-linecap="round"/><path d="M24 42c3-3 13-3 16 0" fill="none" stroke="#1E293B" stroke-width="3" stroke-linecap="round"/></svg>`,
    star: `<svg viewBox="0 0 64 64" width="52" height="52"><polygon points="32,10 39,24 54,26 43,37 46,52 32,45 18,52 21,37 10,26 25,24" fill="#FFD43B" stroke="#1E293B" stroke-width="3" stroke-linejoin="round"/></svg>`,
    heart: `<svg viewBox="0 0 64 64" width="52" height="52"><path d="M32 52S12 39 12 24a11 11 0 0 1 20-6 11 11 0 0 1 20 6c0 15-20 28-20 28Z" fill="#FF8787" stroke="#1E293B" stroke-width="3"/></svg>`,
    home: `<svg viewBox="0 0 64 64" width="52" height="52"><path d="M12 30L32 13l20 17v22H12Z" fill="#A5D8FF" stroke="#1E293B" stroke-width="3" stroke-linejoin="round"/><rect x="26" y="36" width="12" height="16" fill="#FFD43B" stroke="#1E293B" stroke-width="2.5"/></svg>`,
    music: `<svg viewBox="0 0 64 64" width="52" height="52"><path d="M24 44V18l24-5v26" fill="none" stroke="#1E293B" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round"/><circle cx="19" cy="45" r="6" fill="#74C0FC" stroke="#1E293B" stroke-width="3"/><circle cx="43" cy="40" r="6" fill="#74C0FC" stroke="#1E293B" stroke-width="3"/></svg>`,
    medicine: `<svg viewBox="0 0 64 64" width="52" height="52"><rect x="14" y="14" width="36" height="36" rx="10" fill="#FFFFFF" stroke="#1E293B" stroke-width="3"/><path d="M32 22v20M22 32h20" stroke="#E03131" stroke-width="6" stroke-linecap="round"/></svg>`,
    keyboard: `<svg viewBox="0 0 64 64" width="52" height="52"><rect x="10" y="18" width="44" height="28" rx="6" fill="#E2E8F0" stroke="#1E293B" stroke-width="3"/><path d="M18 28h28M22 36h20" stroke="#1E293B" stroke-width="3" stroke-linecap="round"/></svg>`
};

const CUSTOM_ICON_KEYS = ["star", "heart", "home", "music", "medicine", "water", "food", "happy"];

function getIconSvg(iconKey, size = 52) {
    const svg = ICONS[iconKey] || ICONS.star;
    return svg.replace(/width="52" height="52"/, `width="${size}" height="${size}"`);
}

const API_BASE = (() => {
    if (window.location.protocol === "file:") {
        return "http://localhost:8080";
    }
    const isLocalStaticDev =
        (window.location.hostname === "localhost" || window.location.hostname === "127.0.0.1") &&
        window.location.port &&
        window.location.port !== "8080";
    return isLocalStaticDev ? "http://localhost:8080" : "";
})();

function buildApiUrl(path) {
    return API_BASE + path;
}

async function apiGet(url) {
    const res = await fetch(buildApiUrl(url));
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || "Request failed");
    return data;
}

async function apiPost(url, payload = {}) {
    const res = await fetch(buildApiUrl(url), {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || "Request failed");
    return data;
}

function showToast(message) {
    const toast = document.getElementById("statusToast");
    toast.textContent = message;
    toast.classList.remove("hidden");
    clearTimeout(showToast._timer);
    showToast._timer = setTimeout(() => {
        toast.classList.add("hidden");
    }, 2800);
}

function speakText(text) {
    if (!text || !text.trim()) {
        showToast("Tap one or more cards first to build a message.");
        return;
    }

    const speakBtn = document.getElementById("speakBtn");
    if (!("speechSynthesis" in window)) {
        showToast("Message ready: \"" + text + "\" (Speech API unavailable in this browser)");
        return;
    }

    try {
        window.speechSynthesis.cancel();
        const utterance = new SpeechSynthesisUtterance(text);
        utterance.rate = state.speechRate;
        utterance.pitch = 1.0;

        speakBtn.classList.add("speaking");
        utterance.onend = () => speakBtn.classList.remove("speaking");
        utterance.onerror = () => speakBtn.classList.remove("speaking");

        window.speechSynthesis.speak(utterance);
        showToast("Speaking: \"" + text + "\"");
    } catch (err) {
        speakBtn.classList.remove("speaking");
        showToast("Message: \"" + text + "\"");
    }
}

function switchView(viewName) {
    state.activeView = viewName;
    document.querySelectorAll(".view-panel").forEach(panel => {
        panel.classList.toggle("active", panel.id === `view-${viewName}`);
    });
    const navView = viewName === "about" ? "settings" : viewName;
    document.querySelectorAll(".bottom-nav-btn").forEach(btn => {
        btn.classList.toggle("active", btn.dataset.view === navView);
    });
}

function renderMessageBar() {
    const chipsContainer = document.getElementById("selectedChips");
    const combinedBar = document.getElementById("combinedSentenceBar");
    const combinedText = document.getElementById("combinedSentenceText");

    const cards = state.board.currentMessage.cards || [];
    const combined = state.board.currentMessage.combinedText || "";

    chipsContainer.innerHTML = "";

    if (cards.length === 0) {
        const placeholder = document.createElement("span");
        placeholder.className = "placeholder-text";
        placeholder.textContent = "Tap words or cards below to build a message...";
        chipsContainer.appendChild(placeholder);
        combinedBar.classList.add("hidden");
        combinedText.textContent = "";
        return;
    }

    cards.forEach((card, index) => {
        const chip = document.createElement("button");
        chip.type = "button";
        chip.className = "word-chip";
        chip.style.backgroundColor = card.cardColor;
        chip.title = `Remove "${card.label}" (${card.cardType})`;
        chip.innerHTML = `
            <span class="word-chip-icon">${getIconSvg(card.iconKey, 22)}</span>
            <span>${escapeHtml(card.label)}</span>
            <span class="word-chip-remove" aria-hidden="true">×</span>
        `;
        chip.addEventListener("click", () => handleRemoveCardAt(index));
        chipsContainer.appendChild(chip);
    });

    combinedText.textContent = combined;
    combinedBar.classList.remove("hidden");
}

function renderCategories() {
    const container = document.getElementById("dynamicCategoryPills");
    container.innerHTML = "";

    (state.board.categories || []).forEach(cat => {
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "cat-pill" + (state.activeCategory === cat.id ? " active" : "");
        btn.dataset.category = cat.id;
        btn.setAttribute("role", "tab");
        btn.setAttribute("aria-selected", String(state.activeCategory === cat.id));
        btn.innerHTML = `
            <span class="cat-dot" style="background:${cat.colorHex};"></span>
            <span>${escapeHtml(cat.name)}</span>
            <span class="cat-count">${cat.cardCount}</span>
        `;
        btn.addEventListener("click", () => selectCategory(cat.id));
        container.appendChild(btn);
    });

    const allBtn = document.querySelector('.cat-pill[data-category="all"]');
    if (allBtn) {
        allBtn.classList.toggle("active", state.activeCategory === "all");
        allBtn.setAttribute("aria-selected", String(state.activeCategory === "all"));
    }
}

function renderCardGrid() {
    const grid = document.getElementById("cardGrid");
    grid.innerHTML = "";

    const allCards = state.board.cards || [];
    const filtered = state.activeCategory === "all"
        ? allCards
        : allCards.filter(c => c.categoryId === state.activeCategory);

    const borderLookup = {};
    (state.board.categories || []).forEach(cat => {
        borderLookup[cat.id] = cat.borderHex;
    });

    filtered.forEach(card => {
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "comm-card";
        btn.style.backgroundColor = card.cardColor;
        btn.style.borderColor = borderLookup[card.categoryId] || "#94A3B8";
        btn.title = `${card.label} — ${card.behaviorTag}`;
        btn.innerHTML = `
            ${card.custom ? '<span class="custom-badge">Custom</span>' : ''}
            <div class="comm-card-icon">${getIconSvg(card.iconKey, 54)}</div>
            <div class="comm-card-label">${escapeHtml(card.label)}</div>
        `;
        btn.addEventListener("click", () => handleSelectCard(card));
        grid.appendChild(btn);
    });

    // "+ Add Card" tile
    const addTile = document.createElement("button");
    addTile.type = "button";
    addTile.className = "add-card-tile";
    addTile.innerHTML = `
        <svg viewBox="0 0 24 24" width="34" height="34" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round">
            <circle cx="12" cy="12" r="9"/>
            <line x1="12" y1="8" x2="12" y2="16"/>
            <line x1="8" y1="12" x2="16" y2="12"/>
        </svg>
        <span>+ Custom Card</span>
    `;
    addTile.addEventListener("click", () => {
        switchView("keyboard");
        document.getElementById("customCardLabel").focus();
    });
    grid.appendChild(addTile);
}

function renderSavedMessages() {
    const list = document.getElementById("savedMessagesList");
    list.innerHTML = "";

    const saved = state.board.savedMessages || [];
    if (saved.length === 0) {
        list.innerHTML = `<p class="placeholder-text">No saved messages yet. Build a message at the top and click Save.</p>`;
        return;
    }

    saved.forEach(msg => {
        const item = document.createElement("div");
        item.className = "saved-item";
        item.innerHTML = `
            <div class="saved-item-info">
                <h3>${escapeHtml(msg.title || "Saved Phrase")}</h3>
                <div class="saved-item-phrase">"${escapeHtml(msg.combinedText)}"</div>
                <div class="saved-item-meta">${msg.cards.length} card(s) • Saved at ${escapeHtml(msg.createdAt)}</div>
            </div>
            <div class="saved-item-actions">
                <button type="button" class="mini-btn speak">Speak</button>
                <button type="button" class="mini-btn load">Load</button>
                <button type="button" class="mini-btn danger">Delete</button>
            </div>
        `;

        item.querySelector(".speak").addEventListener("click", () => speakText(msg.combinedText));
        item.querySelector(".load").addEventListener("click", () => handleLoadSavedMessage(msg.id));
        item.querySelector(".danger").addEventListener("click", () => handleDeleteSavedMessage(msg.id));

        list.appendChild(item);
    });
}

function renderIconPicker() {
    const picker = document.getElementById("iconPicker");
    picker.innerHTML = "";

    CUSTOM_ICON_KEYS.forEach(key => {
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "icon-choice" + (state.selectedCustomIcon === key ? " selected" : "");
        btn.setAttribute("aria-label", `Select ${key} icon`);
        btn.innerHTML = getIconSvg(key, 30);
        btn.addEventListener("click", () => {
            state.selectedCustomIcon = key;
            renderIconPicker();
        });
        picker.appendChild(btn);
    });
}

function renderAll() {
    renderMessageBar();
    renderCategories();
    renderCardGrid();
    renderSavedMessages();
}

function selectCategory(categoryId) {
    state.activeCategory = categoryId;
    renderCategories();
    renderCardGrid();
}

async function handleSelectCard(card) {
    try {
        state.board = await apiPost("/api/message/add", { cardId: card.id });
        renderMessageBar();
        if (state.autoSpeakCard) {
            speakText(card.label);
        }
    } catch (err) {
        showToast(err.message);
    }
}

async function handleRemoveCardAt(index) {
    try {
        state.board = await apiPost("/api/message/remove", { index });
        renderMessageBar();
    } catch (err) {
        showToast(err.message);
    }
}

async function handleBackspace() {
    try {
        state.board = await apiPost("/api/message/backspace");
        renderMessageBar();
    } catch (err) {
        showToast(err.message);
    }
}

async function handleClearMessage() {
    try {
        if ("speechSynthesis" in window) {
            window.speechSynthesis.cancel();
        }
        state.board = await apiPost("/api/message/clear");
        renderMessageBar();
        showToast("Message cleared.");
    } catch (err) {
        showToast(err.message);
    }
}

async function handleSaveMessage() {
    const cards = state.board.currentMessage.cards || [];
    if (cards.length === 0) {
        showToast("Select at least one card before saving.");
        return;
    }
    const defaultTitle = cards.map(c => c.label).slice(0, 3).join(" + ");
    try {
        const res = await apiPost("/api/message/save", { title: defaultTitle });
        state.board = res.board;
        renderSavedMessages();
        showToast("Saved to your session messages.");
    } catch (err) {
        showToast(err.message);
    }
}

async function handleLoadSavedMessage(messageId) {
    try {
        state.board = await apiPost("/api/message/load", { messageId });
        renderMessageBar();
        switchView("home");
        showToast("Loaded saved message into the bar.");
    } catch (err) {
        showToast(err.message);
    }
}

async function handleDeleteSavedMessage(messageId) {
    try {
        state.board = await apiPost("/api/message/delete-saved", { messageId });
        renderSavedMessages();
        showToast("Removed saved message.");
    } catch (err) {
        showToast(err.message);
    }
}

async function handleCreateCustomCard(event) {
    event.preventDefault();
    const labelInput = document.getElementById("customCardLabel");
    const categorySelect = document.getElementById("customCardCategory");
    const label = labelInput.value.trim();
    if (!label) {
        showToast("Please enter a card label.");
        return;
    }

    try {
        const res = await apiPost("/api/cards/custom", {
            categoryId: categorySelect.value,
            label: label,
            iconKey: state.selectedCustomIcon
        });
        state.board = res.board;
        labelInput.value = "";
        state.activeCategory = categorySelect.value;
        renderAll();
        switchView("home");
        showToast(`Created ${res.createdCard.cardType}: "${res.createdCard.label}"`);
    } catch (err) {
        showToast(err.message);
    }
}

async function handleAddTypedPhrase(event) {
    event.preventDefault();
    const input = document.getElementById("typedPhraseInput");
    const text = input.value.trim();
    if (!text) {
        showToast("Please type a message first.");
        return;
    }
    try {
        state.board = await apiPost("/api/message/typed", { text });
        input.value = "";
        renderMessageBar();
        switchView("home");
        showToast("Added typed phrase to message bar.");
    } catch (err) {
        showToast(err.message);
    }
}

function escapeHtml(str) {
    return String(str)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
}

function bindEvents() {
    document.getElementById("speakBtn").addEventListener("click", () => {
        speakText(state.board.currentMessage.combinedText);
    });
    document.getElementById("topSpeakBtn").addEventListener("click", () => {
        speakText(state.board.currentMessage.combinedText);
    });
    document.getElementById("clearBtn").addEventListener("click", handleClearMessage);
    document.getElementById("backspaceBtn").addEventListener("click", handleBackspace);
    document.getElementById("saveQuickBtn").addEventListener("click", handleSaveMessage);

    document.getElementById("topKeyboardBtn").addEventListener("click", () => switchView("keyboard"));
    document.getElementById("topSettingsBtn").addEventListener("click", () => switchView("settings"));
    document.getElementById("profileBadgeBtn").addEventListener("click", () => switchView("settings"));

    document.querySelector('.cat-pill[data-category="all"]').addEventListener("click", () => {
        selectCategory("all");
    });

    document.querySelectorAll(".bottom-nav-btn").forEach(btn => {
        btn.addEventListener("click", () => switchView(btn.dataset.view));
    });

    document.getElementById("toggleIntroBtn").addEventListener("click", () => {
        const banner = document.getElementById("purposeBanner");
        banner.classList.add("hidden");
    });

    document.getElementById("customCardForm").addEventListener("submit", handleCreateCustomCard);
    document.getElementById("typedPhraseForm").addEventListener("submit", handleAddTypedPhrase);
    document.getElementById("speakTypedDirectBtn").addEventListener("click", () => {
        const text = document.getElementById("typedPhraseInput").value.trim();
        speakText(text);
    });

    // Settings controls & About navigation
    document.getElementById("openAboutBtn").addEventListener("click", () => switchView("about"));
    document.getElementById("backToSettingsBtn").addEventListener("click", () => switchView("settings"));

    document.getElementById("profileNameInput").addEventListener("input", (e) => {
        const name = e.target.value.trim() || "User";
        document.getElementById("profileNameDisplay").textContent = name;
        savePreferences();
    });

    document.getElementById("speechRateInput").addEventListener("input", (e) => {
        state.speechRate = parseFloat(e.target.value);
        document.getElementById("speechRateValue").textContent = state.speechRate.toFixed(1) + "x";
        savePreferences();
    });

    document.getElementById("largeCardsToggle").addEventListener("change", (e) => {
        document.body.classList.toggle("large-cards", e.target.checked);
        savePreferences();
    });

    document.getElementById("highContrastToggle").addEventListener("change", (e) => {
        document.body.classList.toggle("high-contrast", e.target.checked);
        savePreferences();
    });

    document.getElementById("autoSpeakToggle").addEventListener("change", (e) => {
        state.autoSpeakCard = e.target.checked;
        savePreferences();
    });
}

function savePreferences() {
    try {
        localStorage.setItem("silentSignalsPrefs", JSON.stringify({
            profileName: document.getElementById("profileNameInput").value,
            speechRate: state.speechRate,
            largeCards: document.getElementById("largeCardsToggle").checked,
            highContrast: document.getElementById("highContrastToggle").checked,
            autoSpeakCard: state.autoSpeakCard
        }));
    } catch (_) {
        // Ignore storage errors in restricted contexts
    }
}

function loadPreferences() {
    try {
        const raw = localStorage.getItem("silentSignalsPrefs");
        if (!raw) return;
        const prefs = JSON.parse(raw);
        if (typeof prefs.profileName === "string") {
            document.getElementById("profileNameInput").value = prefs.profileName;
            document.getElementById("profileNameDisplay").textContent = prefs.profileName.trim() || "User";
        }
        if (typeof prefs.speechRate === "number") {
            state.speechRate = prefs.speechRate;
            document.getElementById("speechRateInput").value = String(prefs.speechRate);
            document.getElementById("speechRateValue").textContent = prefs.speechRate.toFixed(1) + "x";
        }
        if (typeof prefs.largeCards === "boolean") {
            document.getElementById("largeCardsToggle").checked = prefs.largeCards;
            document.body.classList.toggle("large-cards", prefs.largeCards);
        }
        if (typeof prefs.highContrast === "boolean") {
            document.getElementById("highContrastToggle").checked = prefs.highContrast;
            document.body.classList.toggle("high-contrast", prefs.highContrast);
        }
        if (typeof prefs.autoSpeakCard === "boolean") {
            state.autoSpeakCard = prefs.autoSpeakCard;
            document.getElementById("autoSpeakToggle").checked = prefs.autoSpeakCard;
        }
    } catch (_) {
        // Ignore storage errors
    }
}

async function init() {
    loadPreferences();
    bindEvents();
    renderIconPicker();
    try {
        state.board = await apiGet("/api/board");
        renderAll();
    } catch (err) {
        showToast("Could not connect to Java backend at http://localhost:8080. Please ensure the Java server is running.");
    }
}

document.addEventListener("DOMContentLoaded", init);
