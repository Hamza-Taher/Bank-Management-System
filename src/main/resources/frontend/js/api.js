/*
 * Frontend API client for the Bank System backend.
 *
 * Uses same-origin session cookies (HttpOnly BANK_SESSION) with
 * credentials: "same-origin". Never logs credentials or payloads.
 */
(function () {
    "use strict";

    const config = window.BANK_CONFIG || {};
    const BASE_URL = String(config.apiBaseUrl || "").replace(/\/+$/, "");
    const TIMEOUT_MS = Number(config.requestTimeoutMs) || 15000;

    const KNOWN_ROLES = ["USER", "BANK_EMPLOYEE", "BANK_MANAGER", "SYSTEM_ADMIN"];

    class ApiError extends Error {
        constructor(code, message, status) {
            super(message);
            this.name = "ApiError";
            this.code = code;
            this.status = status || 0;
        }
    }

    async function request(method, path, body, options) {
        const opts = options || {};
        const controller = new AbortController();
        const timer = setTimeout(() => controller.abort(), TIMEOUT_MS);

        const headers = { Accept: "application/json" };
        if (body !== undefined) {
            headers["Content-Type"] = "application/json";
        }

        let response;
        try {
            response = await fetch(BASE_URL + path, {
                method,
                headers,
                body: body !== undefined ? JSON.stringify(body) : undefined,
                credentials: "same-origin",
                cache: "no-store",
                signal: controller.signal
            });
        } catch (err) {
            if (err && err.name === "AbortError") {
                throw new ApiError("TIMEOUT", "The server took too long to respond. Please try again.");
            }
            throw new ApiError("NETWORK", "Unable to reach the bank server. Check that it is running and try again.");
        } finally {
            clearTimeout(timer);
        }

        let data = null;
        try {
            data = await response.json();
        } catch (_) {
            data = null;
        }

        if (response.status === 401 && !opts.isLogin) {
            if (window.BankSession) {
                window.BankSession.clear();
            }
            throw new ApiError("UNAUTHORIZED", (data && data.message) || "Your session has expired. Please sign in again.", 401);
        }

        if (!response.ok || (data && data.success === false)) {
            const message = data && typeof data.message === "string"
                ? data.message
                : "The server returned an unexpected error (" + response.status + ").";
            const code = response.status === 401
                ? "INVALID_CREDENTIALS"
                : response.status === 403
                    ? "FORBIDDEN"
                    : "HTTP_" + response.status;
            throw new ApiError(code, message, response.status);
        }

        if (!data) {
            throw new ApiError("BAD_RESPONSE", "The server sent a response that could not be read.", response.status);
        }

        return data;
    }

    async function login(username, password) {
        const data = await request("POST", "/login", { username, password }, { isLogin: true });
        if (typeof data.username !== "string" || !KNOWN_ROLES.includes(data.role)) {
            throw new ApiError("BAD_RESPONSE", "The server sent an unexpected sign-in response.");
        }
        return {
            userId: data.userId,
            username: data.username,
            role: data.role
        };
    }

    async function logout() {
        try {
            await request("POST", "/logout", undefined, { isLogin: true });
        } catch (_) {
            // Clear local UI state even if the server already dropped the session.
        }
    }

    function me() {
        return request("GET", "/api/me");
    }

    // Accounts
    function getAccounts() {
        return request("GET", "/api/accounts");
    }
    function createAccount(accountType, userId) {
        const payload = userId != null ? { accountType, userId } : { accountType };
        return request("POST", "/api/accounts", payload);
    }
    function deposit(accountNumber, amount) {
        return request("POST", "/api/accounts/deposit", { accountNumber, amount });
    }
    function withdraw(accountNumber, amount) {
        return request("POST", "/api/accounts/withdraw", { accountNumber, amount });
    }
    function transfer(fromAccount, toAccount, amount) {
        return request("POST", "/api/accounts/transfer", { fromAccount, toAccount, amount });
    }

    // Wallets
    function getWallets() {
        return request("GET", "/api/wallets");
    }
    function createWallet() {
        return request("POST", "/api/wallets", {});
    }
    function walletDeposit(walletId, amount) {
        return request("POST", "/api/wallets/deposit", { walletId, amount });
    }
    function walletWithdraw(walletId, amount) {
        return request("POST", "/api/wallets/withdraw", { walletId, amount });
    }

    // Loans
    function getLoans() {
        return request("GET", "/api/loans");
    }
    function requestLoan(amount, repaymentMonths) {
        return request("POST", "/api/loans", { amount, repaymentMonths });
    }
    function approveLoan(loanId) {
        return request("POST", "/api/loans/approve", { loanId });
    }
    function rejectLoan(loanId) {
        return request("POST", "/api/loans/reject", { loanId });
    }

    // Requests
    function getRequests() {
        return request("GET", "/api/requests");
    }
    function createRequest(requestType, description) {
        return request("POST", "/api/requests", { requestType, description });
    }
    function approveRequest(requestId) {
        return request("POST", "/api/requests/approve", { requestId });
    }
    function rejectRequest(requestId) {
        return request("POST", "/api/requests/reject", { requestId });
    }

    // Transactions
    function getTransactions() {
        return request("GET", "/api/transactions");
    }

    // Users
    function getUsers() {
        return request("GET", "/api/users");
    }
    function createUser(user) {
        return request("POST", "/api/users", user);
    }
    function deleteUser(userId) {
        return request("DELETE", "/api/users/" + encodeURIComponent(String(userId)));
    }

    window.BankApi = Object.freeze({
        ApiError,
        KNOWN_ROLES,
        login,
        logout,
        me,
        getAccounts,
        createAccount,
        deposit,
        withdraw,
        transfer,
        getWallets,
        createWallet,
        walletDeposit,
        walletWithdraw,
        getLoans,
        requestLoan,
        approveLoan,
        rejectLoan,
        getRequests,
        createRequest,
        approveRequest,
        rejectRequest,
        getTransactions,
        getUsers,
        createUser,
        deleteUser
    });
})();
