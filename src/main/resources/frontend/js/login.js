(function () {
    "use strict";

    const $ = (id) => document.getElementById(id);

    const form = $("login-form");
    const usernameInput = $("username");
    const passwordInput = $("password");
    const submitBtn = $("submit-btn");
    const submitLabel = $("submit-label");
    const submitSpinner = $("submit-spinner");
    const formError = $("form-error");
    const formErrorText = $("form-error-text");
    const notice = $("notice");
    const noticeText = $("notice-text");
    const togglePassword = $("toggle-password");
    const capsWarning = $("caps-warning");

    // Already signed in on this tab? Go straight to the dashboard.
    if (window.BankSession.get()) {
        window.location.replace("/dashboard.html");
        return;
    }

    // Messages passed back from the dashboard (fixed keys, never free text).
    const NOTICES = {
        "signed-out": "You have been signed out.",
        "expired": "Your session ended after a period of inactivity. Please sign in again."
    };
    const reason = new URLSearchParams(window.location.search).get("reason");
    if (reason && Object.prototype.hasOwnProperty.call(NOTICES, reason)) {
        noticeText.textContent = NOTICES[reason];
        notice.hidden = false;
        // Remove the query string so a refresh doesn't repeat the message.
        window.history.replaceState(null, "", window.location.pathname);
    }

    function setFieldError(input, message) {
        const errorEl = $(input.id + "-error");
        if (message) {
            errorEl.textContent = message;
            errorEl.hidden = false;
            input.setAttribute("aria-invalid", "true");
        } else {
            errorEl.textContent = "";
            errorEl.hidden = true;
            input.removeAttribute("aria-invalid");
        }
    }

    function showFormError(message) {
        formErrorText.textContent = message;
        formError.hidden = false;
        formError.focus();
    }

    function hideFormError() {
        formError.hidden = true;
        formErrorText.textContent = "";
    }

    function setLoading(loading) {
        submitBtn.disabled = loading;
        submitBtn.setAttribute("aria-busy", String(loading));
        submitSpinner.hidden = !loading;
        submitLabel.textContent = loading ? "Signing in…" : "Sign in";
        usernameInput.readOnly = loading;
        passwordInput.readOnly = loading;
    }

    function validate() {
        const username = usernameInput.value.trim();
        const password = passwordInput.value;
        let firstInvalid = null;

        if (!username) {
            setFieldError(usernameInput, "Enter your username.");
            firstInvalid = firstInvalid || usernameInput;
        } else if (username.length > 50) {
            setFieldError(usernameInput, "Username must be 50 characters or fewer.");
            firstInvalid = firstInvalid || usernameInput;
        } else {
            setFieldError(usernameInput, "");
        }

        if (!password) {
            setFieldError(passwordInput, "Enter your password.");
            firstInvalid = firstInvalid || passwordInput;
        } else {
            setFieldError(passwordInput, "");
        }

        if (firstInvalid) firstInvalid.focus();
        return firstInvalid ? null : { username, password };
    }

    // Clear a field's error as soon as the user fixes it.
    [usernameInput, passwordInput].forEach((input) =>
        input.addEventListener("input", () => {
            if (input.getAttribute("aria-invalid") === "true" && input.value.trim()) {
                setFieldError(input, "");
            }
        })
    );

    togglePassword.addEventListener("click", () => {
        const show = passwordInput.type === "password";
        passwordInput.type = show ? "text" : "password";
        togglePassword.textContent = show ? "Hide" : "Show";
        togglePassword.setAttribute("aria-pressed", String(show));
        togglePassword.setAttribute("aria-label", show ? "Hide password" : "Show password");
        passwordInput.focus();
    });
    togglePassword.setAttribute("aria-label", "Show password");

    function updateCaps(event) {
        if (typeof event.getModifierState === "function") {
            capsWarning.hidden = !event.getModifierState("CapsLock");
        }
    }
    passwordInput.addEventListener("keydown", updateCaps);
    passwordInput.addEventListener("keyup", updateCaps);
    passwordInput.addEventListener("blur", () => (capsWarning.hidden = true));

    let submitting = false;

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        if (submitting) return;

        hideFormError();
        notice.hidden = true;

        const values = validate();
        if (!values) return;

        submitting = true;
        setLoading(true);

        try {
            const user = await window.BankApi.login(values.username, values.password);
            window.BankSession.save(user);
            passwordInput.value = "";
            window.location.replace("/dashboard.html");
        } catch (err) {
            const message = err instanceof window.BankApi.ApiError
                ? err.message
                : "Something went wrong while signing in. Please try again.";
            passwordInput.value = "";
            setLoading(false);
            submitting = false;
            showFormError(message);
        }
    });

    usernameInput.focus();
})();
