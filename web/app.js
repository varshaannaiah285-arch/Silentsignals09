// Silent Signals 3-Column Communication Dashboard
// Connects to authenticated Java OOPS + H2 backend.

const state = {
    board: {
        user: null,
        preferences: null,
        categories: [],
        cards: [],
        currentMessage: { cards: [], combinedText: "" },
        savedMessages: []
    },
    activeCategory: "all",
    activeContext: "all",
    searchQuery: "",
    activeView: "home",
    selectedCustomIcon: "star",
    speechRate: 1.0,
    autoSpeakCard: false
};

const CATEGORY_ICON_MAP = {
    emotions: "happy",
    needs: "water",
    requests: "hello",
    everyday: "chat",
    social: "friends",
    health: "medkit",
    college: "gradcap",
    daily: "home"
};

// Consistent calm duotone/line SVG icon library
const ICONS = {
    happy: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="17" fill="#FDE7C5"/><circle cx="18.5" cy="20" r="1.4" fill="#24302C"/><circle cx="29.5" cy="20" r="1.4" fill="#24302C"/><path d="M17 28c2 4 12 4 14 0"/></svg>`,
    sad: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="17" fill="#E3ECF5"/><circle cx="18.5" cy="20" r="1.4" fill="#24302C"/><circle cx="29.5" cy="20" r="1.4" fill="#24302C"/><path d="M17 31c2.5-3.5 11.5-3.5 14 0"/><path d="M32 25c1.5 2.5 2.5 4 0 6-2.5-2-1.5-3.5 0-6Z" fill="#8DB3D1" stroke="none"/></svg>`,
    angry: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="17" fill="#F6CFCB"/><path d="M15 17l6 3M33 17l-6 3"/><circle cx="18.5" cy="22" r="1.4" fill="#24302C"/><circle cx="29.5" cy="22" r="1.4" fill="#24302C"/><path d="M18 32c2-3 10-3 12 0"/></svg>`,
    scared: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="17" fill="#E6E0F5"/><circle cx="18.5" cy="20" r="2" fill="#FFFFFF"/><circle cx="29.5" cy="20" r="2" fill="#FFFFFF"/><ellipse cx="24" cy="30" rx="3.5" ry="4.5" fill="#24302C"/></svg>`,
    excited: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="17" fill="#FDE7C5"/><path d="M16 19l2-2 2 2M28 19l2-2 2 2"/><path d="M16 27c1.5 5.5 14.5 5.5 16 0Z" fill="#ECAFA9"/></svg>`,
    confused: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="17" fill="#F7EAD6"/><circle cx="18.5" cy="20" r="1.4" fill="#24302C"/><circle cx="29.5" cy="20" r="1.4" fill="#24302C"/><path d="M17 30c2-2 4 2 6 0s4 2 7 0"/><path d="M36 9c2.2 0 3.6 1.4 3.6 3.2 0 1.8-2.2 2.2-2.2 4.1M37.4 19.5h.01"/></svg>`,
    tired: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="17" fill="#EAE6DE"/><path d="M15 21c2 1.4 4 1.4 6 0M27 21c2 1.4 4 1.4 6 0"/><ellipse cx="24" cy="30" rx="2.8" ry="3.4" fill="#FFFFFF"/></svg>`,
    lonely: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="17" r="5.5" fill="#E4EFE6"/><path d="M14 37c0-5.5 4.5-9.5 10-9.5s10 4 10 9.5" fill="#E4EFE6"/><circle cx="24" cy="24" r="17" stroke-dasharray="3 4"/></svg>`,
    worried: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="17" fill="#F7E2D2"/><path d="M15 19l5-2M33 19l-5-2"/><circle cx="18.5" cy="22" r="1.4" fill="#24302C"/><circle cx="29.5" cy="22" r="1.4" fill="#24302C"/><path d="M18 31c2-1.6 4-1.6 6 0s4 1.6 6 0"/></svg>`,
    calm: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="17" fill="#DCEADF"/><path d="M16 21c1.5 1.4 3.5 1.4 5 0M27 21c1.5 1.4 3.5 1.4 5 0"/><path d="M18 28c2.5 2.4 9.5 2.4 12 0"/></svg>`,
    grateful: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M24 39S10 30 10 19a8 8 0 0 1 14-5 8 8 0 0 1 14 5c0 11-14 20-14 20Z" fill="#F4D3D2"/></svg>`,
    water: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M24 8S12 22 12 30a12 12 0 0 0 24 0c0-8-12-22-12-22Z" fill="#CFE3EE"/><path d="M18 30a6 6 0 0 0 6 6" stroke="#FFFFFF"/></svg>`,
    food: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="26" r="14" fill="#FFFFFF"/><circle cx="24" cy="26" r="9" fill="#F4D8BE"/><path d="M9 12v26M6 12v8c0 2.5 6 2.5 6 0v-8M39 12v26"/></svg>`,
    restroom: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="10" y="8" width="28" height="32" rx="6" fill="#FFFFFF"/><circle cx="19" cy="18" r="2.6" fill="#24302C"/><path d="M15 23h8v10h-8z" fill="#CBDCD0"/><circle cx="29" cy="18" r="2.6" fill="#24302C"/><path d="M25 23h8l1.5 10h-11z" fill="#EFD2D1"/></svg>`,
    sleep: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M31 12a13 13 0 1 0 5 23 11 11 0 0 1-5-23Z" fill="#EFEAF8"/><path d="M29 14h7l-7 7h7"/></svg>`,
    rest: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M8 29h32v8H8z" fill="#DCEADF"/><path d="M10 29v-7a3 3 0 0 1 3-3h10v10M23 23h13a4 4 0 0 1 4 4v2"/><path d="M8 37v4M40 37v4"/></svg>`,
    help: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="17" fill="#F6CFCB"/><circle cx="24" cy="24" r="8" fill="#FFFFFF"/><path d="M24 19v6M24 28.5h.01" stroke="#9A4848" stroke-width="2.6"/></svg>`,
    medicine: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="11" y="11" width="26" height="26" rx="7" fill="#FFFFFF"/><path d="M24 17v14M17 24h14" stroke="#B4625A" stroke-width="3.4"/></svg>`,
    hungry: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 24h24a12 12 0 0 1-24 0Z" fill="#F4D8BE"/><path d="M18 14c0-2 2-3 2-5M24 14c0-2 2-3 2-5M30 14c0-2 2-3 2-5"/></svg>`,
    thirsty: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 14h18l-2.5 23h-13L15 14Z" fill="#DCE8F0"/><path d="M24 14l4-7h6"/><path d="M16 25h16"/></svg>`,
    blanket: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="10" y="13" width="28" height="22" rx="5" fill="#DCEADF"/><path d="M10 21h28M14 35v4M20 35v4M28 35v4M34 35v4"/></svg>`,
    want: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M13 31c0-6 4-9 8-9h10c2 0 3 2.5 1 4l-6 4H13Z" fill="#FBEADB"/><rect x="20" y="10" width="8" height="8" rx="2" fill="#FFFFFF"/></svg>`,
    need: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 35V22l6-9 6 9v13H18Z" fill="#FBEADB"/><path d="M12 35h24"/></svg>`,
    stop: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="17,8 31,8 40,17 40,31 31,40 17,40 8,31 8,17" fill="#F4D3D2"/><path d="M16 24h16" stroke="#9A4848" stroke-width="2.8"/></svg>`,
    wait: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="16" fill="#FFFFFF"/><path d="M24 15v9l6 4"/></svg>`,
    "come-here": `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="15" cy="17" r="5" fill="#FBEADB"/><path d="M9 34c0-5 3-8 6-8s6 3 6 8"/><path d="M39 24H25M30 19l-5 5 5 5"/></svg>`,
    again: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M35 20a12 12 0 1 0 2 9"/><polyline points="29,20 35,20 35,14"/></svg>`,
    more: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="16" fill="#DCEADF"/><path d="M24 16v16M16 24h16"/></svg>`,
    open: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 10h16l10 5v23l-10-4H12V10Z" fill="#DCEADF"/><circle cx="33" cy="24" r="1.4" fill="#24302C"/></svg>`,
    close: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="14" y="10" width="20" height="28" rx="2" fill="#FFFFFF"/><circle cx="29" cy="24" r="1.4" fill="#24302C"/><path d="M7 24h5M41 24h-5"/></svg>`,
    "please-help": `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 29l8-12c1.2-2 4-.8 3.2 1.6L22 26h9c2 0 2.8 2.4 1.2 3.8L26 37H14Z" fill="#F4DFC8"/><path d="M35 12v8M35 24h.01" stroke="#486851" stroke-width="2.6"/></svg>`,
    "excuse-me": `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="9" y="11" width="30" height="21" rx="7" fill="#FFFFFF"/><path d="M18 32l-4 7 9-7" fill="#FFFFFF"/><path d="M18 21h12"/></svg>`,
    yes: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="16" fill="#DCEADF"/><path d="M17 24l5 5 10-10"/></svg>`,
    no: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="16" fill="#F4D3D2"/><path d="M18 18l12 12M30 18L18 30"/></svg>`,
    "thank-you": `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M24 39S10 30 10 19a8 8 0 0 1 14-5 8 8 0 0 1 14 5c0 11-14 20-14 20Z" fill="#F4D3D2"/></svg>`,
    sorry: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="16" fill="#F7EAD6"/><path d="M17 20c1.5-1.5 3.5-1.5 5 0M26 20c1.5-1.5 3.5-1.5 5 0"/><path d="M18 31c2.5-2.5 9.5-2.5 12 0"/></svg>`,
    "not-understand": `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="16" fill="#FFFFFF"/><path d="M19.5 19a4.5 4.5 0 1 1 6.5 4c-1.5.8-2 1.8-2 3.5"/><circle cx="24" cy="31.5" r="1.2" fill="#24302C"/></svg>`,
    please: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 36V19l5-8 5 8v17H19Z" fill="#F8F2E4"/><path d="M24 11v25"/></svg>`,
    maybe: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="16" fill="#EFEAE1"/><path d="M16 24c2-3 5-3 8 0s6 3 8 0"/></svg>`,
    hello: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 27V15a2.2 2.2 0 1 1 4.4 0v9m0-11a2.2 2.2 0 1 1 4.4 0v11m0-9a2.2 2.2 0 1 1 4.4 0v10c0 7-4 12-10 12-4.5 0-8-3-9.5-7.5l-2.2-6a2.2 2.2 0 0 1 4.1-1.6L17 27Z" fill="#F5DFC9"/></svg>`,
    goodbye: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="19" cy="17" r="5.5" fill="#F5DFC9"/><path d="M10 38c0-6.5 4.2-10 9-10s9 3.5 9 10" fill="#E3ECF5"/><path d="M31 19c3-3 7-3 10 0M32 25h9"/></svg>`,
    sunrise: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 29a10 10 0 0 1 20 0" fill="#FDE7C5"/><path d="M8 33h32M24 10v4M12 16l3 3M36 16l-3 3"/></svg>`,
    moon: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M31 13a12 12 0 1 0 4 21 10 10 0 0 1-4-21Z" fill="#E3DCF6"/><circle cx="34" cy="14" r="1.2" fill="#24302C"/></svg>`,
    play: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="15" fill="#E6E0F5"/><polygon points="20,17 32,24 20,31" fill="#FFFFFF"/></svg>`,
    chat: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="9" y="11" width="30" height="21" rx="7" fill="#FFFFFF"/><path d="M18 32l-4 7 9-7" fill="#FFFFFF"/><circle cx="18" cy="21.5" r="1.4" fill="#24302C"/><circle cx="24" cy="21.5" r="1.4" fill="#24302C"/><circle cx="30" cy="21.5" r="1.4" fill="#24302C"/></svg>`,
    "thumbs-up": `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 22l5-10a3 3 0 0 1 3 3v5h9a3 3 0 0 1 3 3.5l-2 11a3 3 0 0 1-3 2.5H17V22Z" fill="#DCEADF"/><rect x="10" y="22" width="7" height="15" rx="2" fill="#FFFFFF"/></svg>`,
    "wave-chat": `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="17" cy="19" r="5" fill="#E6E0F5"/><circle cx="31" cy="19" r="5" fill="#DCEADF"/><path d="M9 36c0-5 3.5-8 8-8s8 3 8 8M23 36c0-5 3.5-8 8-8s8 3 8 8"/></svg>`,
    pain: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="24,8 28,17 38,14 32,23 40,28 30,30 33,40 24,33 15,40 18,30 8,28 16,23 10,14 20,17" fill="#F6CFCB"/></svg>`,
    headache: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="26" r="14" fill="#F8DDD8"/><path d="M22 14l-3 7h5l-2 7" stroke="#9A4848"/><path d="M18 32c2-2 10-2 12 0"/></svg>`,
    fever: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20 10a4 4 0 0 1 8 0v17a7 7 0 1 1-8 0V10Z" fill="#FFFFFF"/><circle cx="24" cy="33" r="4" fill="#C97067" stroke="none"/><path d="M24 18v15" stroke="#C97067" stroke-width="2.4"/></svg>`,
    stomach: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 10v7c-5 2-8 7-7 13 1 5 6 8 12 8 7 0 12-5 12-12 0-5-3-9-8-10v-6" fill="#F8DDD8"/><path d="M18 26c2-2 4 2 6 0s4 2 6 0"/></svg>`,
    doctor: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 11v11a9 9 0 0 0 18 0V11" fill="none"/><path d="M24 31v5a5 5 0 0 0 10 0v-6"/><circle cx="34" cy="27" r="3" fill="#DCEADF"/></svg>`,
    sick: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="16" fill="#E6EFE8"/><rect x="14" y="24" width="20" height="10" rx="4" fill="#FFFFFF"/><circle cx="19" cy="19" r="1.4" fill="#24302C"/><circle cx="29" cy="19" r="1.4" fill="#24302C"/></svg>`,
    dizzy: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M24 24a2 2 0 1 1 2 2 4 4 0 1 1-4-4 7 7 0 1 1 7 7 11 11 0 1 1-11-11"/></svg>`,
    classroom: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="8" y="10" width="32" height="20" rx="3" fill="#DCEADF"/><path d="M16 30l-3 8M32 30l3 8M15 18h18M15 23h10"/></svg>`,
    teacher: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="21" cy="16" r="5.5" fill="#F5DFC9"/><path d="M11 36c0-6 4.5-10 10-10s10 4 10 10" fill="#E3ECF5"/><path d="M31 23l9-8"/></svg>`,
    notes: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="12" y="9" width="24" height="30" rx="3" fill="#FFFFFF"/><path d="M17 17h14M17 23h14M17 29h9"/></svg>`,
    assignment: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="12" y="11" width="24" height="28" rx="3" fill="#FFFFFF"/><rect x="19" y="8" width="10" height="5" rx="2" fill="#DCE8F0"/><path d="M17 22l3 3 6-6M17 30h14"/></svg>`,
    doubt: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="24" cy="24" r="16" fill="#E7EFF0"/><path d="M20 19a4 4 0 1 1 5.5 3.7c-1.2.6-1.5 1.5-1.5 3"/><circle cx="24" cy="31" r="1.2" fill="#24302C"/></svg>`,
    break: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M11 20h20v11a8 8 0 0 1-8 8h-4a8 8 0 0 1-8-8V20Z" fill="#F5DFC9"/><path d="M31 22h4a3 3 0 0 1 0 6h-4M17 12v4M24 12v4"/></svg>`,
    library: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="9" y="12" width="8" height="24" rx="1.5" fill="#DCEADF"/><rect x="20" y="10" width="8" height="26" rx="1.5" fill="#E3ECF5"/><rect x="31" y="14" width="8" height="22" rx="1.5" fill="#F7EAD6"/></svg>`,
    exam: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="11" y="10" width="22" height="28" rx="3" fill="#FFFFFF"/><path d="M16 18h12M16 24h8"/><path d="M28 33l9-9 3 3-9 9-4 1 1-4Z" fill="#FDE7C5"/></svg>`,
    home: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 22L24 10l15 12v16H9V22Z" fill="#EFE5D5"/><rect x="20" y="26" width="8" height="12" fill="#FFFFFF"/></svg>`,
    family: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="16" cy="17" r="4" fill="#F5DFC9"/><circle cx="32" cy="17" r="4" fill="#F5DFC9"/><circle cx="24" cy="23" r="3" fill="#FDE7C5"/><path d="M9 36c0-5 3-8 7-8s7 3 7 8M25 36c0-5 3-8 7-8s7 3 7 8M18 36c0-3.5 2.5-6 6-6s6 2.5 6 6" fill="#DCEADF"/></svg>`,
    friends: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="17" cy="17" r="5" fill="#E3ECF5"/><circle cx="31" cy="17" r="5" fill="#F4D3D2"/><path d="M9 36c0-5.5 3.5-9 8-9s8 3.5 8 9M23 36c0-5.5 3.5-9 8-9s8 3.5 8 9"/></svg>`,
    travel: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="9" y="18" width="30" height="14" rx="4" fill="#E3ECF5"/><path d="M14 18l4-6h12l4 6"/><circle cx="16" cy="34" r="2.8" fill="#24302C"/><circle cx="32" cy="34" r="2.8" fill="#24302C"/></svg>`,
    shopping: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 16h24l-2 22H14L12 16Z" fill="#F7EAD6"/><path d="M18 16v-3a6 6 0 0 1 12 0v3"/></svg>`,
    bathroom: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M8 25h32v5a7 7 0 0 1-7 7H15a7 7 0 0 1-7-7v-5Z" fill="#DCE8F0"/><path d="M13 25V13a3 3 0 0 1 6 0"/></svg>`,
    kitchen: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M11 21h26v9a8 8 0 0 1-8 8H19a8 8 0 0 1-8-8v-9Z" fill="#EAE6DE"/><path d="M18 14h12M8 21h3M37 21h3"/></svg>`,
    phone: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="15" y="8" width="18" height="32" rx="4" fill="#FFFFFF"/><path d="M21 34h6"/></svg>`,
    medkit: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="9" y="14" width="30" height="24" rx="5" fill="#B8CCE8"/><path d="M18 14v-3a3 3 0 0 1 3-3h6a3 3 0 0 1 3 3v3"/><path d="M24 21v10M19 26h10"/></svg>`,
    gradcap: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="24,10 6,19 24,28 42,19" fill="#5D6B73"/><path d="M13 23v9c0 3 5 6 11 6s11-3 11-6v-9"/><path d="M40 20v11"/></svg>`,
    star: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="24,8 29,18 40,19.5 32,27.5 34,38.5 24,33 14,38.5 16,27.5 8,19.5 19,18" fill="#FDE7C5"/></svg>`,
    heart: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M24 39S10 30 10 19a8 8 0 0 1 14-5 8 8 0 0 1 14 5c0 11-14 20-14 20Z" fill="#F4D3D2"/></svg>`,
    music: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 33V14l16-3v19"/><circle cx="15" cy="34" r="4" fill="#E3ECF5"/><circle cx="31" cy="31" r="4" fill="#E3ECF5"/></svg>`,
    keyboard: `<svg viewBox="0 0 48 48" width="44" height="44" fill="none" stroke="#24302C" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="8" y="14" width="32" height="20" rx="4" fill="#EAE6DE"/><path d="M14 21h20M17 27h14"/></svg>`
};

const CUSTOM_ICON_KEYS = ["star", "heart", "home", "music", "medicine", "water", "food", "happy", "notes", "phone"];

function getIconSvg(iconKey, size = 44) {
    const svg = ICONS[iconKey] || ICONS.star;
    return svg.replace(/width="44" height="44"/, `width="${size}" height="${size}"`);
}

async function apiRequest(url, options = {}) {
    const res = await fetch(url, {
        credentials: "same-origin",
        ...options
    });
    if (res.status === 401 && !url.includes("/api/auth/change-password")) {
        window.location.href = "/login";
        throw new Error("Session expired. Redirecting to login...");
    }
    const data = await res.json();
    if (!res.ok) {
        throw new Error(data.error || "Request failed");
    }
    return data;
}

function apiGet(url) {
    return apiRequest(url);
}

function apiPost(url, payload = {}) {
    return apiRequest(url, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    });
}

function showToast(message) {
    const toast = document.getElementById("statusToast");
    toast.textContent = message;
    toast.classList.remove("hidden");
    clearTimeout(showToast._timer);
    showToast._timer = setTimeout(() => {
        toast.classList.add("hidden");
    }, 2600);
}

function speakText(text) {
    if (!text || !text.trim()) {
        showToast("Select one or more cards first to speak.");
        return;
    }
    const speakBtn = document.getElementById("speakBtn");
    if (!("speechSynthesis" in window)) {
        showToast("Message ready: \"" + text + "\"");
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
    } catch (_) {
        speakBtn.classList.remove("speaking");
        showToast("Message: \"" + text + "\"");
    }
}

function closeMobileSidebar() {
    document.getElementById("leftSidebar").classList.remove("open");
    document.getElementById("sidebarBackdrop").classList.add("hidden");
}

function switchView(viewName) {
    state.activeView = viewName;
    document.querySelectorAll(".view-panel").forEach(panel => {
        panel.classList.toggle("active", panel.id === `view-${viewName}`);
    });
    const navView = viewName === "about" ? "settings" : viewName;
    document.querySelectorAll(".sidebar-nav-item").forEach(btn => {
        btn.classList.toggle("active", btn.dataset.view === navView);
    });
    closeMobileSidebar();
}

function computeInitials(name) {
    const clean = (name || "U").trim();
    const parts = clean.split(/\s+/);
    if (parts.length >= 2) {
        return (parts[0][0] + parts[1][0]).toUpperCase();
    }
    return clean.slice(0, 2).toUpperCase();
}

function applyUserAndPreferences() {
    const user = state.board.user;
    const prefs = state.board.preferences;
    if (user) {
        document.getElementById("accountFullName").textContent = user.fullName;
        document.getElementById("accountEmail").textContent = user.email;
    }
    if (!prefs) return;

    state.speechRate = prefs.speechRate;
    state.autoSpeakCard = prefs.autoSpeakCard;

    const displayName = prefs.profileName || "User";
    const initials = computeInitials(displayName);
    document.getElementById("profileNameDisplay").textContent = displayName;
    document.getElementById("avatarInitials").textContent = initials;
    document.getElementById("mobileAvatarInitials").textContent = initials;

    document.getElementById("profileNameInput").value = displayName;
    document.getElementById("speechRateInput").value = String(prefs.speechRate);
    document.getElementById("speechRateValue").textContent = Number(prefs.speechRate).toFixed(1) + "x";
    document.getElementById("largeCardsToggle").checked = prefs.largeCards;
    document.getElementById("highContrastToggle").checked = prefs.highContrast;
    document.getElementById("autoSpeakToggle").checked = prefs.autoSpeakCard;

    document.body.classList.toggle("large-cards", prefs.largeCards);
    document.body.classList.toggle("high-contrast", prefs.highContrast);
}

function renderMessageBar() {
    const chipsContainer = document.getElementById("selectedChips");
    const combinedBar = document.getElementById("combinedSentenceBar");
    const combinedText = document.getElementById("combinedSentenceText");
    const countEl = document.getElementById("composerCount");

    const cards = state.board.currentMessage.cards || [];
    const combined = state.board.currentMessage.combinedText || "";
    chipsContainer.innerHTML = "";
    countEl.textContent = cards.length === 1 ? "1 card selected" : `${cards.length} cards selected`;

    if (cards.length === 0) {
        const empty = document.createElement("p");
        empty.className = "composer-empty";
        empty.textContent = "Tap any communication card or quick phrase to start building your message.";
        chipsContainer.appendChild(empty);
        combinedBar.classList.add("hidden");
        combinedText.textContent = "";
        return;
    }

    cards.forEach((card, index) => {
        const chip = document.createElement("button");
        chip.type = "button";
        chip.className = "word-chip";
        chip.style.backgroundColor = card.cardColor;
        chip.title = `Remove "${card.label}"`;
        chip.innerHTML = `
            <span class="word-chip-icon">${getIconSvg(card.iconKey, 28)}</span>
            <span>${escapeHtml(card.label)}</span>
            <span class="word-chip-remove" aria-hidden="true">×</span>
        `;
        chip.addEventListener("click", () => handleRemoveCardAt(index));
        chipsContainer.appendChild(chip);
    });

    combinedText.textContent = combined;
    combinedBar.classList.remove("hidden");
}

function getFilteredCards() {
    const allCards = state.board.cards || [];
    const q = state.searchQuery.trim().toLowerCase();

    return allCards.filter(card => {
        if (state.activeCategory !== "all" && card.categoryId !== state.activeCategory) {
            return false;
        }
        if (state.activeContext !== "all") {
            const contexts = card.contexts || [];
            if (!contexts.includes(state.activeContext)) {
                return false;
            }
        }
        if (q) {
            const labelMatch = card.label.toLowerCase().includes(q);
            const phraseMatch = (card.formattedPhrase || "").toLowerCase().includes(q);
            const catMatch = (card.categoryId || "").toLowerCase().includes(q);
            if (!labelMatch && !phraseMatch && !catMatch) {
                return false;
            }
        }
        return true;
    });
}

function renderCategories() {
    const grid = document.getElementById("categoryGrid");
    grid.innerHTML = "";

    const allCards = state.board.cards || [];

    (state.board.categories || []).forEach(cat => {
        // Count cards matching current context inside this category
        const matchingInCat = state.activeContext === "all"
            ? cat.cardCount
            : allCards.filter(c => c.categoryId === cat.id && (c.contexts || []).includes(state.activeContext)).length;

        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "category-tile" + (state.activeCategory === cat.id ? " active" : "");
        btn.style.backgroundColor = cat.colorHex;
        btn.style.borderColor = cat.borderHex;
        btn.setAttribute("role", "tab");
        btn.setAttribute("aria-selected", String(state.activeCategory === cat.id));
        btn.innerHTML = `
            <span class="category-tile-icon">${getIconSvg(CATEGORY_ICON_MAP[cat.id] || "star", 40)}</span>
            <div class="category-tile-text">
                <div class="category-tile-name">${escapeHtml(cat.name)}</div>
                <div class="category-tile-count">${matchingInCat} card${matchingInCat === 1 ? "" : "s"}</div>
            </div>
        `;
        btn.addEventListener("click", () => {
            selectCategory(state.activeCategory === cat.id ? "all" : cat.id);
        });
        grid.appendChild(btn);
    });

    document.querySelectorAll(".context-btn").forEach(btn => {
        btn.classList.toggle("active", btn.dataset.context === state.activeContext);
    });

    document.getElementById("contextAllBtn").classList.toggle("hidden", state.activeContext === "all");
    document.getElementById("categoryAllBtn").classList.toggle("hidden", state.activeCategory === "all");
}

function renderCardGrid() {
    const grid = document.getElementById("cardGrid");
    grid.innerHTML = "";

    const filtered = getFilteredCards();
    const totalCount = (state.board.cards || []).length;
    const isFiltered = state.activeCategory !== "all" || state.activeContext !== "all" || state.searchQuery.trim() !== "";

    const activeCatObj = (state.board.categories || []).find(c => c.id === state.activeCategory);
    const heading = document.getElementById("cardsSectionHeading");
    if (activeCatObj) {
        heading.textContent = `${activeCatObj.name} Cards`;
    } else if (state.activeContext !== "all") {
        const cap = state.activeContext.charAt(0).toUpperCase() + state.activeContext.slice(1);
        heading.textContent = `${cap} Situation Cards`;
    } else {
        heading.textContent = "All Communication Cards";
    }

    document.getElementById("visibleCountLabel").textContent = isFiltered
        ? `${filtered.length} of ${totalCount} shown`
        : `${totalCount} cards`;
    document.getElementById("resetFiltersBtn").classList.toggle("hidden", !isFiltered);

    const borderLookup = {};
    (state.board.categories || []).forEach(cat => {
        borderLookup[cat.id] = cat.borderHex;
    });

    if (filtered.length === 0) {
        const empty = document.createElement("div");
        empty.className = "empty-search-state";
        empty.innerHTML = `
            <p style="margin-bottom: 10px; font-weight: 600;">No communication cards match your current search or filter.</p>
            <button type="button" id="inlineResetBtn" class="secondary-btn">Show All Cards</button>
        `;
        empty.querySelector("#inlineResetBtn").addEventListener("click", resetFilters);
        grid.appendChild(empty);
        return;
    }

    filtered.forEach(card => {
        const wrap = document.createElement("div");
        wrap.className = "comm-card-wrap";

        if (card.custom) {
            const delBtn = document.createElement("button");
            delBtn.type = "button";
            delBtn.className = "custom-delete-btn";
            delBtn.title = `Delete custom card "${card.label}"`;
            delBtn.setAttribute("aria-label", `Delete custom card ${card.label}`);
            delBtn.textContent = "×";
            delBtn.addEventListener("click", (e) => {
                e.stopPropagation();
                handleDeleteCustomCard(card);
            });
            wrap.appendChild(delBtn);
        }

        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "comm-card";
        btn.style.backgroundColor = card.cardColor;
        btn.style.borderColor = borderLookup[card.categoryId] || "#DDD6CA";
        btn.title = `${card.label} — "${card.formattedPhrase}"`;
        btn.innerHTML = `
            ${card.custom ? '<span class="custom-badge">Custom</span>' : ''}
            <div class="comm-card-icon">${getIconSvg(card.iconKey, 44)}</div>
            <div class="comm-card-label">${escapeHtml(card.label)}</div>
        `;
        btn.addEventListener("click", () => handleSelectCard(card));
        wrap.appendChild(btn);
        grid.appendChild(wrap);
    });

    const addTile = document.createElement("button");
    addTile.type = "button";
    addTile.className = "add-card-tile";
    addTile.innerHTML = `
        <svg viewBox="0 0 24 24" width="26" height="26" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
            <circle cx="12" cy="12" r="9"/>
            <line x1="12" y1="8" x2="12" y2="16"/>
            <line x1="8" y1="12" x2="16" y2="12"/>
        </svg>
        <span>+ Custom Card</span>
    `;
    addTile.addEventListener("click", () => {
        switchView("custom");
        document.getElementById("customCardLabel").focus();
    });
    grid.appendChild(addTile);
}

function renderSavedMessages() {
    const list = document.getElementById("savedMessagesList");
    list.innerHTML = "";

    const saved = state.board.savedMessages || [];
    if (saved.length === 0) {
        list.innerHTML = `<p class="composer-empty">No saved messages yet. Build a message in My Message and click Save.</p>`;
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
        btn.innerHTML = getIconSvg(key, 28);
        btn.addEventListener("click", () => {
            state.selectedCustomIcon = key;
            renderIconPicker();
        });
        picker.appendChild(btn);
    });
}

function renderAll() {
    applyUserAndPreferences();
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

function selectContext(contextId) {
    state.activeContext = state.activeContext === contextId ? "all" : contextId;
    renderCategories();
    renderCardGrid();
}

function resetFilters() {
    state.activeCategory = "all";
    state.activeContext = "all";
    state.searchQuery = "";
    const searchInput = document.getElementById("cardSearchInput");
    searchInput.value = "";
    document.getElementById("clearSearchBtn").classList.add("hidden");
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

async function handleQuickPhrase(cardId) {
    try {
        state.board = await apiPost("/api/message/add", { cardId });
        renderMessageBar();
        if (state.autoSpeakCard) {
            const found = (state.board.cards || []).find(c => c.id === cardId);
            if (found) speakText(found.label);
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
    const cards = state.board.currentMessage.cards || [];
    if (cards.length === 0) {
        showToast("Nothing to undo.");
        return;
    }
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
        document.getElementById("saveDrawer").classList.add("hidden");
        renderMessageBar();
        showToast("Message cleared.");
    } catch (err) {
        showToast(err.message);
    }
}

function openSaveDrawer() {
    const cards = state.board.currentMessage.cards || [];
    if (cards.length === 0) {
        showToast("Select at least one card before saving.");
        return;
    }
    const defaultTitle = cards.map(c => c.label).slice(0, 3).join(" + ");
    const input = document.getElementById("saveTitleInput");
    input.value = defaultTitle;
    document.getElementById("saveDrawer").classList.remove("hidden");
    input.focus();
    input.select();
}

async function handleConfirmSave(event) {
    event.preventDefault();
    const title = document.getElementById("saveTitleInput").value.trim();
    try {
        const res = await apiPost("/api/message/save", { title });
        state.board = res.board;
        document.getElementById("saveDrawer").classList.add("hidden");
        renderSavedMessages();
        showToast(`Saved "${res.savedMessage.title}" to My Messages.`);
    } catch (err) {
        showToast(err.message);
    }
}

async function handleLoadSavedMessage(messageId) {
    try {
        state.board = await apiPost("/api/message/load", { messageId });
        renderMessageBar();
        switchView("home");
        showToast("Loaded saved message into My Message.");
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
        state.activeContext = "all";
        state.searchQuery = "";
        document.getElementById("cardSearchInput").value = "";
        renderAll();
        switchView("home");
        showToast(`Created custom card "${res.createdCard.label}".`);
    } catch (err) {
        showToast(err.message);
    }
}

async function handleDeleteCustomCard(card) {
    try {
        state.board = await apiPost("/api/cards/delete", { cardId: card.id });
        renderCategories();
        renderCardGrid();
        showToast(`Deleted custom card "${card.label}".`);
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
        showToast("Added phrase to My Message.");
    } catch (err) {
        showToast(err.message);
    }
}

async function persistPreferences(patch) {
    try {
        state.board = await apiPost("/api/preferences", patch);
        applyUserAndPreferences();
    } catch (err) {
        showToast(err.message);
    }
}

async function handleChangePassword(event) {
    event.preventDefault();
    const currentInput = document.getElementById("currentPasswordInput");
    const newInput = document.getElementById("newPasswordInput");
    try {
        await apiPost("/api/auth/change-password", {
            currentPassword: currentInput.value,
            newPassword: newInput.value
        });
        currentInput.value = "";
        newInput.value = "";
        showToast("Password updated successfully.");
    } catch (err) {
        showToast(err.message);
    }
}

async function handleLogout() {
    try {
        await apiPost("/api/auth/logout");
    } catch (_) {
    }
    window.location.href = "/login";
}

function escapeHtml(str) {
    return String(str)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
}

function bindEvents() {
    // Mobile sidebar drawer
    document.getElementById("mobileSidebarToggle").addEventListener("click", () => {
        document.getElementById("leftSidebar").classList.add("open");
        document.getElementById("sidebarBackdrop").classList.remove("hidden");
    });
    document.getElementById("sidebarBackdrop").addEventListener("click", closeMobileSidebar);

    // Sidebar navigation
    document.querySelectorAll(".sidebar-nav-item").forEach(btn => {
        btn.addEventListener("click", () => switchView(btn.dataset.view));
    });

    document.getElementById("logoutBtn").addEventListener("click", handleLogout);
    document.getElementById("profileBadgeBtn").addEventListener("click", () => switchView("settings"));
    document.getElementById("mobileAvatarBtn").addEventListener("click", () => switchView("settings"));

    // Message Composer controls
    document.getElementById("speakBtn").addEventListener("click", () => {
        speakText(state.board.currentMessage.combinedText);
    });
    document.getElementById("clearBtn").addEventListener("click", handleClearMessage);
    document.getElementById("backspaceBtn").addEventListener("click", handleBackspace);
    document.getElementById("saveQuickBtn").addEventListener("click", openSaveDrawer);
    document.getElementById("saveDrawer").addEventListener("submit", handleConfirmSave);
    document.getElementById("cancelSaveBtn").addEventListener("click", () => {
        document.getElementById("saveDrawer").classList.add("hidden");
    });

    // Context & Category filters
    document.querySelectorAll(".context-btn").forEach(btn => {
        btn.addEventListener("click", () => selectContext(btn.dataset.context));
    });
    document.getElementById("contextAllBtn").addEventListener("click", () => {
        state.activeContext = "all";
        renderCategories();
        renderCardGrid();
    });
    document.getElementById("categoryAllBtn").addEventListener("click", () => {
        selectCategory("all");
    });

    // Search
    const searchInput = document.getElementById("cardSearchInput");
    const clearSearchBtn = document.getElementById("clearSearchBtn");
    searchInput.addEventListener("input", (e) => {
        state.searchQuery = e.target.value;
        clearSearchBtn.classList.toggle("hidden", !state.searchQuery);
        renderCardGrid();
    });
    clearSearchBtn.addEventListener("click", () => {
        state.searchQuery = "";
        searchInput.value = "";
        clearSearchBtn.classList.add("hidden");
        renderCardGrid();
        searchInput.focus();
    });
    document.getElementById("resetFiltersBtn").addEventListener("click", resetFilters);

    // Quick Phrases
    document.querySelectorAll(".quick-phrase-pill").forEach(btn => {
        btn.addEventListener("click", () => handleQuickPhrase(btn.dataset.cardId));
    });

    // Custom Cards & Typed Phrases
    document.getElementById("customCardForm").addEventListener("submit", handleCreateCustomCard);
    document.getElementById("typedPhraseForm").addEventListener("submit", handleAddTypedPhrase);
    document.getElementById("speakTypedDirectBtn").addEventListener("click", () => {
        const text = document.getElementById("typedPhraseInput").value.trim();
        speakText(text);
    });

    // Settings & About
    document.getElementById("openAboutBtn").addEventListener("click", () => switchView("about"));
    document.getElementById("backToSettingsBtn").addEventListener("click", () => switchView("settings"));
    document.getElementById("changePasswordForm").addEventListener("submit", handleChangePassword);

    let profileTimer = null;
    document.getElementById("profileNameInput").addEventListener("input", (e) => {
        const name = e.target.value.trim() || "User";
        document.getElementById("profileNameDisplay").textContent = name;
        const initials = computeInitials(name);
        document.getElementById("avatarInitials").textContent = initials;
        document.getElementById("mobileAvatarInitials").textContent = initials;
        clearTimeout(profileTimer);
        profileTimer = setTimeout(() => persistPreferences({ profileName: name }), 350);
    });

    document.getElementById("speechRateInput").addEventListener("input", (e) => {
        state.speechRate = parseFloat(e.target.value);
        document.getElementById("speechRateValue").textContent = state.speechRate.toFixed(1) + "x";
    });
    document.getElementById("speechRateInput").addEventListener("change", (e) => {
        persistPreferences({ speechRate: e.target.value });
    });

    document.getElementById("largeCardsToggle").addEventListener("change", (e) => {
        persistPreferences({ largeCards: String(e.target.checked) });
    });

    document.getElementById("highContrastToggle").addEventListener("change", (e) => {
        persistPreferences({ highContrast: String(e.target.checked) });
    });

    document.getElementById("autoSpeakToggle").addEventListener("change", (e) => {
        persistPreferences({ autoSpeakCard: String(e.target.checked) });
    });
}

async function init() {
    bindEvents();
    renderIconPicker();
    try {
        state.board = await apiGet("/api/board");
        renderAll();
    } catch (err) {
        showToast(err.message);
    }
}

document.addEventListener("DOMContentLoaded", init);
