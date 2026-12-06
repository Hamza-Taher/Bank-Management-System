/*
 * Browser-side session helper.
 *
 * IMPORTANT: the backend does not issue session tokens, so this is only a
 * convenience for the UI (who is signed in on this tab). It is NOT a
 * security boundary; real authorization must be enforced by the server.
 *
 * - Stored in sessionStorage (cleared when the tab closes), never localStorage.
 * - Only the username, role and sign-in time are kept. Passwords are never stored.
 * - The session ends automatically after a period of inactivity.
 */
(function () {
    "use strict";

    const KEY = "bank.session";
    const ACTIVITY_KEY = "bank.lastActivity";
    const config = window.BANK_CONFIG || {};
    const IDLE_MS = (Number(config.sessionIdleMinutes) || 15) * 60 * 1000;
    const KNOWN_ROLES = ["USER", "BANK_EMPLOYEE", "BANK_MANAGER", "SYSTEM_ADMIN"];

    function safeStorage() {
        try {
            return window.sessionStorage;
        } catch (_) {
            return null;
        }
    }

    function save(user) {
        const store = safeStorage();
        if (!store) return;
        const existing = get();
        const record = {
            userId: user.userId != null ? user.userId : (existing ? existing.userId : null),
            username: user.username,
            role: user.role,
            signedInAt: user.signedInAt || (existing && existing.username === user.username ? existing.signedInAt : new Date().toISOString())
        };
        store.setItem(KEY, JSON.stringify(record));
        touch();
    }

    function touch() {
        const store = safeStorage();
        if (store) store.setItem(ACTIVITY_KEY, String(Date.now()));
    }

    function isExpired() {
        const store = safeStorage();
        if (!store) return true;
        const last = Number(store.getItem(ACTIVITY_KEY));
        return !last || Date.now() - last > IDLE_MS;
    }

    function get() {
        const store = safeStorage();
        if (!store) return null;
        try {
            const record = JSON.parse(store.getItem(KEY) || "null");
            if (!record || typeof record.username !== "string" || !KNOWN_ROLES.includes(record.role)) {
                return null;
            }
            if (isExpired()) {
                clear();
                return null;
            }
            return record;
        } catch (_) {
            clear();
            return null;
        }
    }

    function clear() {
        const store = safeStorage();
        if (!store) return;
        store.removeItem(KEY);
        store.removeItem(ACTIVITY_KEY);
    }

    /**
     * Tracks user activity and calls onExpire once the idle limit passes.
     */
    function watchIdle(onExpire) {
        let lastWrite = 0;
        const markActive = () => {
            const now = Date.now();
            if (now - lastWrite > 5000) {
                lastWrite = now;
                touch();
            }
        };
        ["pointerdown", "keydown", "scroll", "touchstart"].forEach((evt) =>
            window.addEventListener(evt, markActive, { passive: true })
        );
        const check = () => {
            if (isExpired()) {
                clearInterval(interval);
                clear();
                onExpire();
            }
        };
        const interval = setInterval(check, 15000);
        document.addEventListener("visibilitychange", () => {
            if (document.visibilityState === "visible") check();
        });
    }

    window.BankSession = Object.freeze({ save, get, clear, watchIdle, IDLE_MS });
})();
