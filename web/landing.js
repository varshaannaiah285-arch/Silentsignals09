// Landing Page interactivity: auth nav detection + interactive board preview

document.addEventListener("DOMContentLoaded", () => {
    const mobileBtn = document.getElementById("mobileMenuBtn");
    const navLinks = document.getElementById("navLinks");

    if (mobileBtn && navLinks) {
        mobileBtn.addEventListener("click", () => {
            const expanded = navLinks.classList.toggle("open");
            mobileBtn.setAttribute("aria-expanded", String(expanded));
        });
    }

    // Interactive preview board on the hero section
    const sentenceEl = document.getElementById("previewSentence");
    const speakBtn = document.getElementById("previewSpeakBtn");
    const resetBtn = document.getElementById("previewResetBtn");
    let previewParts = ["Hello!", "I feel happy.", "I need water."];

    document.querySelectorAll(".preview-card").forEach(btn => {
        btn.addEventListener("click", () => {
            if (previewParts.length >= 5) {
                previewParts = [];
            }
            previewParts.push(btn.dataset.phrase);
            sentenceEl.textContent = previewParts.join(" ");
        });
    });

    if (resetBtn) {
        resetBtn.addEventListener("click", () => {
            previewParts = [];
            sentenceEl.textContent = "Tap any preview card below...";
        });
    }

    if (speakBtn) {
        speakBtn.addEventListener("click", () => {
            const text = previewParts.join(" ").trim();
            if (!text || !("speechSynthesis" in window)) return;
            window.speechSynthesis.cancel();
            window.speechSynthesis.speak(new SpeechSynthesisUtterance(text));
        });
    }

    // Check if the user is already authenticated to adapt navbar CTAs
    checkSessionNav();
});

async function checkSessionNav() {
    try {
        const res = await fetch("/api/auth/me", { credentials: "same-origin" });
        if (!res.ok) return;
        const data = await res.json();
        if (!data.authenticated) return;

        const authNav = document.getElementById("authNavActions");
        if (authNav) {
            authNav.innerHTML = `
                <a href="/app" class="btn-nav-solid">Open Dashboard</a>
                <button id="landingLogoutBtn" type="button" class="btn-nav-ghost">Log Out</button>
            `;
            document.getElementById("landingLogoutBtn").addEventListener("click", async () => {
                await fetch("/api/auth/logout", { method: "POST", credentials: "same-origin" });
                window.location.reload();
            });
        }

        const heroBtn = document.getElementById("heroGetStarted");
        if (heroBtn) {
            heroBtn.href = "/app";
            heroBtn.textContent = "Go to My Board";
        }
    } catch (_) {
        // Stay in public logged-out mode
    }
}
