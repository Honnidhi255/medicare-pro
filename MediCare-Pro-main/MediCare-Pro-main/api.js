// ===== MEDICARE PRO - API WRAPPER =====
// Include this file on every page, BEFORE auth.js and app.js:
// <script src="api.js"></script>

const API_BASE = "http://localhost:5000/api";

async function apiRequest(path, options = {}) {
    const token = localStorage.getItem("token");

    const res = await fetch(`${API_BASE}${path}`, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            ...(token && { Authorization: `Bearer ${token}` }),
            ...options.headers
        }
    });

    // token missing/expired -> bounce to login
    if (res.status === 401) {
        localStorage.removeItem("token");
        localStorage.removeItem("currentUser");
        window.location.href = "login.html";
        return null;
    }

    // some endpoints (e.g. delete) may return no body
    let data = null;
    try {
        data = await res.json();
    } catch (e) {
        // no JSON body, that's fine
    }

    if (!res.ok) {
        throw new Error((data && data.error) || "Request failed");
    }

    return data;
}

// Shorthand helpers
const api = {
    get: (path) => apiRequest(path),
    post: (path, body) => apiRequest(path, { method: "POST", body: JSON.stringify(body) }),
    put: (path, body) => apiRequest(path, { method: "PUT", body: JSON.stringify(body) }),
    patch: (path, body) => apiRequest(path, { method: "PATCH", body: body ? JSON.stringify(body) : undefined }),
    delete: (path) => apiRequest(path, { method: "DELETE" })
};