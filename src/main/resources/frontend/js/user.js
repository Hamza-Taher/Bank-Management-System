(async function () {
    "use strict";

    const $ = (id) => document.getElementById(id);

    const session = await window.BankLayout.init({
        activePage: "users",
        allowedRoles: ["SYSTEM_ADMIN", "BANK_EMPLOYEE"]
    });
    if (!session) return;

    const isAdmin = session.role === "SYSTEM_ADMIN";
    const banner = $("status-banner");
    const tbody = $("users-tbody");
    const searchInput = $("user-search");

    let allUsers = [];

    if (isAdmin) {
        $("page-title").textContent = "User Management";
        $("page-subtitle").textContent = "Create, view, and remove users across all system roles.";
        $("users-table-title").textContent = "All Users";
        $("create-user-form").hidden = false;
        $("col-actions").hidden = false;
    } else {
        $("page-title").textContent = "Customer Directory";
        $("page-subtitle").textContent = "View registered bank customers.";
        $("users-table-title").textContent = "Customers";
    }

    async function handleDelete(user) {
        const ok = await window.BankLayout.confirmAction({
            title: "Delete user \"" + user.username + "\"?",
            message: "This will permanently remove user #" + user.id + " (" + user.role + ").",
            confirmLabel: "Delete user",
            danger: true
        });
        if (!ok) return;

        window.BankLayout.hideBanner(banner);
        try {
            const res = await window.BankApi.deleteUser(user.id);
            window.BankLayout.showBanner(banner, res.message || "User deleted.", "success");
            await loadUsers();
        } catch (err) {
            if (window.BankLayout.handleAuthError(err)) return;
            window.BankLayout.showBanner(banner, err.message || "Failed to delete user.", "error");
        }
    }

    function render() {
        const query = searchInput.value.trim().toLowerCase();
        const filtered = allUsers.filter((u) => {
            if (!query) return true;
            return String(u.username || "").toLowerCase().includes(query)
                || String(u.email || "").toLowerCase().includes(query);
        });

        tbody.textContent = "";
        if (filtered.length === 0) {
            $("users-table-wrap").hidden = true;
            $("users-empty").hidden = false;
            return;
        }
        $("users-empty").hidden = true;
        $("users-table-wrap").hidden = false;

        filtered.forEach((user) => {
            const tr = document.createElement("tr");

            const tdId = document.createElement("td");
            const strong = document.createElement("strong");
            strong.textContent = "#" + user.id;
            tdId.appendChild(strong);
            tr.appendChild(tdId);

            const tdUsername = document.createElement("td");
            tdUsername.textContent = user.username;
            tr.appendChild(tdUsername);

            const tdEmail = document.createElement("td");
            tdEmail.textContent = user.email;
            tr.appendChild(tdEmail);

            const tdRole = document.createElement("td");
            const badge = document.createElement("span");
            badge.className = "badge";
            badge.textContent = window.BankLayout.ROLE_LABELS[user.role] || user.role;
            tdRole.appendChild(badge);
            tr.appendChild(tdRole);

            const tdPhone = document.createElement("td");
            tdPhone.textContent = user.phoneNumber || "—";
            tr.appendChild(tdPhone);

            if (isAdmin) {
                const tdActions = document.createElement("td");
                const isSelf = session.userId != null && Number(user.id) === Number(session.userId);
                if (isSelf) {
                    const selfBadge = document.createElement("span");
                    selfBadge.className = "badge badge--muted";
                    selfBadge.textContent = "Current user";
                    tdActions.appendChild(selfBadge);
                } else {
                    const delBtn = document.createElement("button");
                    delBtn.type = "button";
                    delBtn.className = "btn btn--danger btn--sm";
                    delBtn.textContent = "Delete";
                    delBtn.addEventListener("click", () => handleDelete(user));
                    tdActions.appendChild(delBtn);
                }
                tr.appendChild(tdActions);
            }

            tbody.appendChild(tr);
        });
    }

    async function loadUsers() {
        try {
            const data = await window.BankApi.getUsers();
            allUsers = Array.isArray(data.users) ? data.users : [];
            render();
        } catch (err) {
            if (window.BankLayout.handleAuthError(err)) return;
            window.BankLayout.showBanner(banner, err.message || "Failed to load users.", "error");
        }
    }

    if (isAdmin) {
        $("create-user-form").addEventListener("submit", async (e) => {
            e.preventDefault();
            const username = $("new-username").value.trim();
            const email = $("new-email").value.trim();
            const password = $("new-password").value;
            const role = $("new-role").value;
            const phoneNumber = $("new-phone").value.trim();

            if (!username || !email || !password) {
                window.BankLayout.showBanner(banner, "Username, email, and password are required.", "error");
                return;
            }
            if (!email.includes("@")) {
                window.BankLayout.showBanner(banner, "Enter a valid email address.", "error");
                return;
            }

            const btn = e.target.querySelector("button[type='submit']");
            btn.disabled = true;
            window.BankLayout.hideBanner(banner);
            try {
                const res = await window.BankApi.createUser({
                    username,
                    email,
                    password,
                    role,
                    phoneNumber
                });
                e.target.reset();
                window.BankLayout.showBanner(banner, res.message || "User created.", "success");
                await loadUsers();
            } catch (err) {
                if (window.BankLayout.handleAuthError(err)) return;
                window.BankLayout.showBanner(banner, err.message || "Failed to create user.", "error");
            } finally {
                btn.disabled = false;
            }
        });
    }

    searchInput.addEventListener("input", render);
    $("refresh-btn").addEventListener("click", () => {
        window.BankLayout.hideBanner(banner);
        loadUsers();
    });

    await loadUsers();
    $("loading").hidden = true;
    $("content").hidden = false;
})();
