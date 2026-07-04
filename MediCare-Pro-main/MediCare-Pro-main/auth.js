// ===== MEDICARE PRO - AUTHENTICATION =====
// Requires api.js to be loaded first.

// Register new user
async function register() {
    let fullname = document.getElementById("fullname")?.value;
    let email = document.getElementById("email")?.value;
    let password = document.getElementById("password")?.value;
    let confirmPassword = document.getElementById("confirmPassword")?.value;

    if (!fullname || !email || !password || !confirmPassword) {
        alert("Fill all required fields");
        return;
    }

    if (password !== confirmPassword) {
        alert("Passwords do not match");
        return;
    }

    try {
        const data = await api.post("/auth/register", {
            name: fullname,
            email: email,
            password: password
        });

        // auto-login after registering
        localStorage.setItem("token", data.token);
        localStorage.setItem("currentUser", JSON.stringify(data.user));

        alert("Account created successfully! Redirecting to dashboard...");
        window.location = "dashboard.html";
    } catch (err) {
        alert(err.message);
    }
}

// Login user
async function login() {
    let email = document.getElementById("email")?.value;
    let password = document.getElementById("password")?.value;

    if (!email || !password) {
        alert("Please enter email and password");
        return;
    }

    try {
        const data = await api.post("/auth/login", { email, password });

        localStorage.setItem("token", data.token);
        localStorage.setItem("currentUser", JSON.stringify(data.user));

        window.location = "dashboard.html";
    } catch (err) {
        alert(err.message || "Invalid email or password");
    }
}

// Check if user is authenticated — call this at the top of every protected page.
// Verifies the token against the server (not just "is something in localStorage").
async function checkAuth() {
    const token = localStorage.getItem("token");
    if (!token) {
        window.location = "login.html";
        return;
    }

    try {
        const user = await api.get("/auth/me");
        if (user) {
            localStorage.setItem("currentUser", JSON.stringify(user));
        }
    } catch (err) {
        // apiRequest already redirects to login.html on 401
    }
}

// Get current logged-in user (cached copy — refreshed by checkAuth)
function getCurrentUser() {
    return JSON.parse(localStorage.getItem("currentUser")) || null;
}

// Logout user
function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("currentUser");
    window.location = "login.html";
}

// Navigate to page
function navigateTo(page) {
    window.location.href = page;
}

// Initialize user profile display (avatar initials, name, email in sidebar)
document.addEventListener("DOMContentLoaded", function() {
    let user = getCurrentUser();
    if (user) {
        let avatarElements = document.querySelectorAll(".user-avatar");
        avatarElements.forEach(el => {
            let initials = user.name.split(" ").map(n => n[0]).join("").toUpperCase();
            el.textContent = initials;
        });

        let userNameElements = document.querySelectorAll(".user-details h5");
        let userEmailElements = document.querySelectorAll(".user-details p");
        userNameElements.forEach(el => el.textContent = user.name);
        userEmailElements.forEach(el => el.textContent = user.email);
    }
});