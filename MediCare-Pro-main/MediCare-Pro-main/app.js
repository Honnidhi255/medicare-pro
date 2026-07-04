// ===== MEDICARE PRO - APPLICATION LOGIC =====
// Requires api.js and auth.js to be loaded first.

// Maps the form's frequency dropdown values to the backend's enum
function mapFrequency(formValue) {
    const map = {
        once: "DAILY",
        twice: "DAILY",
        thrice: "DAILY",
        every12: "DAILY",
        every8: "DAILY",
        weekly: "WEEKLY",
        asneed: "AS_NEEDED"
    };
    return map[formValue] || "DAILY";
}

// ===== MEDICINE MANAGEMENT =====

async function getMedicines(search) {
    const query = search ? `?search=${encodeURIComponent(search)}` : "";
    return await api.get(`/medicines${query}`) || [];
}

// medicineData uses the SAME field names as your add-medicine.html form:
// { medicineName, dosage, medicineType, quantity, frequency, startDate, endDate, time, reason, sideEffects, notes }
async function addMedicine(medicineData) {
    try {
        await api.post("/medicines", {
            name: medicineData.medicineName,
            dosage: medicineData.dosage,
            type: medicineData.medicineType,
            frequency: mapFrequency(medicineData.frequency),
            stockQuantity: Number(medicineData.quantity) || 0,
            notes: medicineData.notes,
            reason: medicineData.reason,
            sideEffects: medicineData.sideEffects,
            startDate: medicineData.startDate,
            endDate: medicineData.endDate || null,
            reminderTimes: medicineData.time ? [medicineData.time] : []
        });
        alert("Medicine added successfully!");
        return true;
    } catch (err) {
        alert(err.message);
        return false;
    }
}

async function updateMedicine(id, medicineData) {
    try {
        await api.put(`/medicines/${id}`, {
            ...(medicineData.medicineName && { name: medicineData.medicineName }),
            ...(medicineData.dosage && { dosage: medicineData.dosage }),
            ...(medicineData.medicineType && { type: medicineData.medicineType }),
            ...(medicineData.frequency && { frequency: mapFrequency(medicineData.frequency) }),
            ...(medicineData.quantity !== undefined && { stockQuantity: Number(medicineData.quantity) }),
            ...(medicineData.notes !== undefined && { notes: medicineData.notes }),
            ...(medicineData.reason !== undefined && { reason: medicineData.reason }),
            ...(medicineData.sideEffects !== undefined && { sideEffects: medicineData.sideEffects }),
            ...(medicineData.endDate !== undefined && { endDate: medicineData.endDate }),
            ...(medicineData.time && { reminderTimes: [medicineData.time] })
        });
        return true;
    } catch (err) {
        alert(err.message);
        return false;
    }
}

async function deleteMedicine(id) {
    if (!confirm("Are you sure you want to delete this medicine?")) return false;
    try {
        await api.delete(`/medicines/${id}`);
        return true;
    } catch (err) {
        alert(err.message);
        return false;
    }
}

// ===== DOSES / SCHEDULE =====

async function getTodaySchedule() {
    // { stats: { total, completed, pending, missed }, logs: [...] }
    return await api.get("/doses/today");
}

async function getUpcoming(days = 7) {
    return await api.get(`/doses/upcoming?days=${days}`) || [];
}

async function getHistory(from, to) {
    let query = "";
    if (from || to) {
        const params = new URLSearchParams();
        if (from) params.set("from", from);
        if (to) params.set("to", to);
        query = `?${params.toString()}`;
    }
    return await api.get(`/doses/history${query}`);
}

async function markMedicineTaken(doseLogId) {
    try {
        await api.patch(`/doses/${doseLogId}/complete`);
        return true;
    } catch (err) {
        alert(err.message);
        return false;
    }
}

async function markMedicineMissed(doseLogId) {
    try {
        await api.patch(`/doses/${doseLogId}/missed`);
        return true;
    } catch (err) {
        alert(err.message);
        return false;
    }
}

// ===== REPORTS =====

async function getComplianceReport(days = 30) {
    return await api.get(`/reports/compliance?days=${days}`);
}

// ===== HEALTH PROFILE =====

async function getHealthProfile() {
    return await api.get("/profile");
}

async function saveHealthProfile(profileData) {
    try {
        await api.put("/profile", profileData);
        alert("Health information updated!");
        return true;
    } catch (err) {
        alert(err.message);
        return false;
    }
}

// ===== FORM HANDLING =====

document.addEventListener("DOMContentLoaded", function() {
    // Pre-fill Profile Form with the logged-in user's basic info
    let profileForm = document.getElementById("profileForm");
    if (profileForm) {
        let user = getCurrentUser();
        if (user) {
            let nameParts = user.name.split(" ");
            if (document.getElementById("firstName")) document.getElementById("firstName").value = nameParts[0] || "";
            if (document.getElementById("lastName")) document.getElementById("lastName").value = nameParts.slice(1).join(" ") || "";
            if (document.getElementById("email")) document.getElementById("email").value = user.email || "";
        }
    }

    // Handle Add Medicine Form
    let addMedicineForm = document.getElementById("addMedicineForm");
    if (addMedicineForm) {
        addMedicineForm.addEventListener("submit", async function(e) {
            e.preventDefault();

            let medicineData = {
                medicineName: document.getElementById("medicineName").value,
                dosage: document.getElementById("dosage").value,
                medicineType: document.getElementById("medicineType").value,
                quantity: document.getElementById("quantity").value,
                frequency: document.getElementById("frequency").value,
                startDate: document.getElementById("startDate").value,
                endDate: document.getElementById("endDate").value,
                time: document.getElementById("time").value,
                reason: document.getElementById("reason").value,
                sideEffects: document.getElementById("sideEffects").value,
                notes: document.getElementById("notes").value
            };

            if (await addMedicine(medicineData)) {
                setTimeout(() => {
                    window.location.href = "medicines.html";
                }, 500);
            }
        });
    }
});

// ===== NOTIFICATIONS =====

function enableNotifications() {
    if ("Notification" in window) {
        if (Notification.permission === "granted") {
            return;
        } else if (Notification.permission !== "denied") {
            Notification.requestPermission().then(function(permission) {
                if (permission === "granted") {
                    console.log("Notifications enabled");
                }
            });
        }
    }
}

function sendReminder(medicineName, dosage, time) {
    if (Notification.permission === "granted") {
        new Notification("💊 Medicine Reminder", {
            body: `Time to take ${medicineName} (${dosage})`
        });
    }
}

// ===== HELPER FUNCTIONS =====

function formatDate(dateString) {
    let date = new Date(dateString);
    return date.toLocaleDateString("en-US", { weekday: 'short', year: 'numeric', month: 'short', day: 'numeric' });
}

function formatTime(dateString) {
    let date = new Date(dateString);
    return date.toLocaleTimeString("en-US", { hour: '2-digit', minute: '2-digit' });
}

function exportHistory() {
    alert("Exporting history...");
}

function printHistory() {
    window.print();
}

function downloadReport() {
    alert("Downloading report...");
}

// ===== INITIALIZE =====

enableNotifications();

// Set default date to today
window.addEventListener("load", function() {
    let dateInputs = document.querySelectorAll('input[type="date"]');
    let today = new Date().toISOString().split("T")[0];
    dateInputs.forEach(input => {
        if (input.id === "startDate" || input.id === "historyDate" || input.id === "date") {
            if (!input.value) {
                input.value = today;
            }
        }
    });
});