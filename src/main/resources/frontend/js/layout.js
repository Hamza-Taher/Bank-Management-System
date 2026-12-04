/*
 * Shared layout, navigation, session check, and UI helpers for
 * authenticated pages. Uses DOM APIs only (never innerHTML).
 */
(function () {
    "use strict";

    const ROLE_LABELS = {
        USER: "Customer",
        BANK_EMPLOYEE: "Bank employee",
        BANK_MANAGER: "Bank manager",
        SYSTEM_ADMIN: "System administrator"
    };

    const ROLE_NAV = {
        USER: [
            { id: "dashboard", label: "Dashboard", href: "/dashboard.html" },
            { id: "accounts", label: "Accounts", href: "/pages/accounts.html" },
            { id: "wallet", label: "Wallet", href: "/pages/wallet.html" },
            { id: "loans", label: "Loans", href: "/pages/loans.html" },
            { id: "requests", label: "Requests", href: "/pages/requests.html" },
            { id: "transactions", label: "Transactions", href: "/pages/transactions.html" }
        ],
        BANK_EMPLOYEE: [
            { id: "dashboard", label: "Dashboard", href: "/dashboard.html" },
            { id: "requests", label: "Requests", href: "/pages/requests.html" },
            { id: "users", label: "Customers", href: "/pages/users.html" },
            { id: "accounts", label: "Accounts", href: "/pages/accounts.html" },
            { id: "wallet", label: "Wallets", href: "/pages/wallet.html" },
            { id: "transactions", label: "Transactions", href: "/pages/transactions.html" }
        ],
        BANK_MANAGER: [
            { id: "dashboard", label: "Dashboard", href: "/dashboard.html" },
            { id: "loans", label: "Loans", href: "/pages/loans.html" },
            { id: "accounts", label: "Accounts", href: "/pages/accounts.html" },
            { id: "transactions", label: "Transactions", href: "/pages/transactions.html" }
        ],
        SYSTEM_ADMIN: [
            { id: "dashboard", label: "Dashboard", href: "/dashboard.html" },
            { id: "users", label: "Users", href: "/pages/users.html" },
            { id: "accounts", label: "Accounts", href: "/pages/accounts.html" },
            { id: "transactions", label: "Transactions", href: "/pages/transactions.html" },
            { id: "loans", label: "Loans", href: "/pages/loans.html" },
            { id: "requests", label: "Requests", href: "/pages/requests.html" },
            { id: "wallet", label: "Wallets", href: "/pages/wallet.html" }
        ]
    };

    function $(id) {
        return document.getElementById(id);
    }

    async function signOut(reason) {
        await window.BankApi.logout();
        window.BankSession.clear();
        window.location.replace("/login?reason=" + encodeURIComponent(reason || "signed-out"));
    }

    function renderNav(role, activePage) {
        const nav = $("main-nav");
        if (!nav) return;
        nav.textContent = "";
        const items = ROLE_NAV[role] || [];
        items.forEach((item) => {
            const link = document.createElement("a");
            link.className = "nav__link" + (item.id === activePage ? " nav__link--active" : "");
            link.href = item.href;
            link.textContent = item.label;
            if (item.id === activePage) {
                link.setAttribute("aria-current", "page");
            }
            nav.appendChild(link);
        });
    }

    function setupSignOutDialog() {
        const dialog = $("signout-dialog");
        const btn = $("signout-btn");
        if (!btn) return;

        btn.addEventListener("click", () => {
            if (dialog && typeof dialog.showModal === "function") {
                dialog.returnValue = "";
                dialog.showModal();
            } else if (window.confirm("Sign out? You will need to sign in again to continue.")) {
                signOut("signed-out");
            }
        });

        if (dialog) {
            dialog.addEventListener("close", () => {
                if (dialog.returnValue === "confirm") {
                    signOut("signed-out");
                } else {
                    btn.focus();
                }
            });
        }
    }

    async function init(options) {
        const opts = options || {};
        const local = window.BankSession.get();
        if (!local) {
            window.location.replace("/login");
            return null;
        }

        let me;
        try {
            me = await window.BankApi.me();
        } catch (err) {
            if (err && err.code === "UNAUTHORIZED") {
                window.location.replace("/login?reason=expired");
                return null;
            }
            // If network error, still show local identity or show error in page.
            me = local;
        }

        const session = {
            userId: me.userId != null ? me.userId : local.userId,
            username: me.username,
            role: me.role,
            signedInAt: local.signedInAt
        };
        window.BankSession.save(session);

        if (Array.isArray(opts.allowedRoles) && !opts.allowedRoles.includes(session.role)) {
            window.location.replace("/dashboard.html");
            return null;
        }

        const nameEl = $("user-name");
        const initialEl = $("user-initial");
        const roleBadgeEl = $("user-role-badge");
        if (nameEl) nameEl.textContent = session.username;
        if (initialEl) initialEl.textContent = session.username.charAt(0).toUpperCase();
        if (roleBadgeEl) roleBadgeEl.textContent = ROLE_LABELS[session.role] || session.role;

        renderNav(session.role, opts.activePage || "");
        setupSignOutDialog();

        window.BankSession.watchIdle(() => signOut("expired"));
        window.addEventListener("pageshow", () => {
            if (!window.BankSession.get()) {
                window.location.replace("/login");
            }
        });

        return session;
    }

    function confirmAction(options) {
        const opts = options || {};
        const dialog = $("confirm-dialog");
        if (!dialog || typeof dialog.showModal !== "function") {
            return Promise.resolve(window.confirm(opts.message || "Are you sure?"));
        }

        const titleEl = $("confirm-title");
        const msgEl = $("confirm-desc");
        const okBtn = $("confirm-ok");
        if (titleEl) titleEl.textContent = opts.title || "Confirm action";
        if (msgEl) msgEl.textContent = opts.message || "Please confirm you want to continue.";
        if (okBtn) {
            okBtn.textContent = opts.confirmLabel || "Confirm";
            okBtn.className = opts.danger ? "btn btn--danger" : "btn btn--primary";
        }

        return new Promise((resolve) => {
            const onClose = () => {
                dialog.removeEventListener("close", onClose);
                resolve(dialog.returnValue === "confirm");
            };
            dialog.addEventListener("close", onClose);
            dialog.returnValue = "";
            dialog.showModal();
        });
    }

    function showBanner(el, message, type) {
        if (!el) return;
        const kind = type === "error" ? "alert--error" : type === "warning" ? "alert--warning" : "alert--success";
        el.className = "alert " + kind;
        const textEl = el.querySelector("[data-banner-text]") || el;
        textEl.textContent = message;
        el.hidden = false;
        if (type === "error") {
            el.focus();
        }
    }

    function hideBanner(el) {
        if (!el) return;
        el.hidden = true;
        const textEl = el.querySelector("[data-banner-text]");
        if (textEl) textEl.textContent = "";
    }

    function formatMoney(value) {
        const num = Number(value);
        if (!Number.isFinite(num)) return "0.00 EGP";
        return num.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + " EGP";
    }

    function formatDate(value) {
        if (!value) return "—";
        const d = new Date(value);
        if (Number.isNaN(d.getTime())) return String(value);
        return d.toLocaleString(undefined, { dateStyle: "medium", timeStyle: "short" });
    }

    function createStatusBadge(status) {
        const span = document.createElement("span");
        const upper = String(status || "").toUpperCase();
        let variant = "";
        if (upper === "APPROVED" || upper === "ACTIVE" || upper === "PAID" || upper === "DEPOSIT") {
            variant = " badge--success";
        } else if (upper === "PENDING" || upper === "TRANSFER") {
            variant = " badge--warning";
        } else if (upper === "REJECTED" || upper === "FROZEN" || upper === "CLOSED" || upper === "WITHDRAW") {
            variant = " badge--danger";
        }
        span.className = "badge" + variant;
        span.textContent = upper.replace(/_/g, " ");
        return span;
    }

    function handleAuthError(err) {
        if (err && err.code === "UNAUTHORIZED") {
            window.location.replace("/login?reason=expired");
            return true;
        }
        return false;
    }

    window.BankLayout = Object.freeze({
        ROLE_LABELS,
        init,
        confirmAction,
        showBanner,
        hideBanner,
        formatMoney,
        formatDate,
        createStatusBadge,
        handleAuthError
    });
})();
