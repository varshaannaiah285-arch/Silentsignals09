// Handles Login and Registration forms on /login and /register

document.addEventListener("DOMContentLoaded", () => {
    // Password show/hide toggles
    document.querySelectorAll(".toggle-pw-btn").forEach(btn => {
        btn.addEventListener("click", () => {
            const input = document.getElementById(btn.dataset.target);
            if (!input) return;
            const isHidden = input.type === "password";
            input.type = isHidden ? "text" : "password";
            btn.textContent = isHidden ? "Hide" : "Show";
        });
    });

    const loginForm = document.getElementById("loginForm");
    if (loginForm) {
        loginForm.addEventListener("submit", handleLogin);
    }

    const registerForm = document.getElementById("registerForm");
    if (registerForm) {
        registerForm.addEventListener("submit", handleRegister);
    }
});

function setAlert(type, message) {
    const alertBox = document.getElementById("authAlert");
    if (!alertBox) return;
    alertBox.className = "auth-alert " + type;
    alertBox.textContent = message;
}

async function handleLogin(event) {
    event.preventDefault();
    const email = document.getElementById("loginEmail").value.trim();
    const password = document.getElementById("loginPassword").value;
    const submitBtn = document.getElementById("loginSubmitBtn");

    if (!email || !password) {
        setAlert("error", "Please enter both your email and password.");
        return;
    }

    submitBtn.disabled = true;
    try {
        const res = await fetch("/api/auth/login", {
            method: "POST",
            credentials: "same-origin",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email, password })
        });
        const data = await res.json();
        if (!res.ok) {
            setAlert("error", data.error || "Login failed.");
            submitBtn.disabled = false;
            return;
        }
        setAlert("success", "Welcome back! Opening your communication board...");
        window.location.href = "/app";
    } catch (err) {
        setAlert("error", "Could not connect to server. Please make sure Silent Signals is running.");
        submitBtn.disabled = false;
    }
}

async function handleRegister(event) {
    event.preventDefault();
    const fullName = document.getElementById("regName").value.trim();
    const email = document.getElementById("regEmail").value.trim();
    const password = document.getElementById("regPassword").value;
    const confirm = document.getElementById("regConfirm").value;
    const submitBtn = document.getElementById("regSubmitBtn");

    if (fullName.length < 2) {
        setAlert("error", "Please enter your full name (at least 2 characters).");
        return;
    }
    if (password.length < 8 || !/[a-zA-Z]/.test(password) || !/[0-9]/.test(password)) {
        setAlert("error", "Password must be at least 8 characters and include a letter and a number.");
        return;
    }
    if (password !== confirm) {
        setAlert("error", "Passwords do not match.");
        return;
    }

    submitBtn.disabled = true;
    try {
        const res = await fetch("/api/auth/register", {
            method: "POST",
            credentials: "same-origin",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ fullName, email, password })
        });
        const data = await res.json();
        if (!res.ok) {
            setAlert("error", data.error || "Registration failed.");
            submitBtn.disabled = false;
            return;
        }
        setAlert("success", "Account created! Opening your personalised board...");
        window.location.href = "/app";
    } catch (err) {
        setAlert("error", "Could not connect to server. Please make sure Silent Signals is running.");
        submitBtn.disabled = false;
    }
}
