(async function () {
    "use strict";

    const $ = (id) => document.getElementById(id);

    const session = await window.BankLayout.init({ activePage: "wallet" });
    if (!session) return;

    const isCustomer = session.role === "USER";
    const banner = $("status-banner");
    const tbody = $("wallets-tbody");

    let wallets = [];

    if (isCustomer) {
        $("page-title").textContent = "My Wallets";
        $("page-subtitle").textContent = "Create a digital wallet, add funds, or withdraw funds.";
        $("customer-wallet-ops").hidden = false;
    } else {
        $("page-title").textContent = "Customer Wallets";
        $("page-subtitle").textContent = "Read-only overview of registered wallets.";
        $("col-owner").hidden = false;
    }

    function populateSelectors() {
        const activeWallets = wallets.filter((w) => String(w.status).toUpperCase() === "ACTIVE");
        [$("wallet-deposit-id"), $("wallet-withdraw-id")].forEach((sel) => {
            if (!sel) return;
            const prev = sel.value;
            sel.textContent = "";
            if (activeWallets.length === 0) {
                const opt = document.createElement("option");
                opt.value = "";
                opt.textContent = "No active wallets";
                sel.appendChild(opt);
                sel.disabled = true;
                return;
            }
            sel.disabled = false;
            activeWallets.forEach((w) => {
                const opt = document.createElement("option");
                opt.value = String(w.id);
                opt.textContent = "Wallet #" + w.id + " (" + window.BankLayout.formatMoney(w.balance) + ")";
                sel.appendChild(opt);
            });
            if (prev && activeWallets.some((w) => String(w.id) === prev)) {
                sel.value = prev;
            }
        });
    }

    function render() {
        tbody.textContent = "";
        if (wallets.length === 0) {
            $("wallets-table-wrap").hidden = true;
            $("wallets-empty").hidden = false;
            return;
        }
        $("wallets-empty").hidden = true;
        $("wallets-table-wrap").hidden = false;

        wallets.forEach((w) => {
            const tr = document.createElement("tr");

            const tdId = document.createElement("td");
            const strong = document.createElement("strong");
            strong.textContent = "#" + w.id;
            tdId.appendChild(strong);
            tr.appendChild(tdId);

            if (!isCustomer) {
                const tdOwner = document.createElement("td");
                tdOwner.textContent = w.ownerUsername || ("User #" + w.ownerId);
                tr.appendChild(tdOwner);
            }

            const tdStatus = document.createElement("td");
            tdStatus.appendChild(window.BankLayout.createStatusBadge(w.status));
            tr.appendChild(tdStatus);

            const tdBalance = document.createElement("td");
            tdBalance.className = "table__num";
            tdBalance.textContent = window.BankLayout.formatMoney(w.balance);
            tr.appendChild(tdBalance);

            tbody.appendChild(tr);
        });
    }

    async function loadWallets() {
        try {
            const data = await window.BankApi.getWallets();
            wallets = Array.isArray(data.wallets) ? data.wallets : [];
            if (isCustomer) populateSelectors();
            render();
        } catch (err) {
            if (window.BankLayout.handleAuthError(err)) return;
            window.BankLayout.showBanner(banner, err.message || "Failed to load wallets.", "error");
        }
    }

    if (isCustomer) {
        const createBtn = $("create-wallet-btn");
        createBtn.addEventListener("click", async () => {
            createBtn.disabled = true;
            createBtn.textContent = "Creating…";
            window.BankLayout.hideBanner(banner);
            try {
                const res = await window.BankApi.createWallet();
                window.BankLayout.showBanner(banner, res.message || "Wallet created.", "success");
                await loadWallets();
            } catch (err) {
                if (window.BankLayout.handleAuthError(err)) return;
                window.BankLayout.showBanner(banner, err.message || "Failed to create wallet.", "error");
            } finally {
                createBtn.disabled = false;
                createBtn.textContent = "Create Wallet";
            }
        });

        $("wallet-deposit-form").addEventListener("submit", async (e) => {
            e.preventDefault();
            const walletId = Number($("wallet-deposit-id").value);
            const amount = Number($("wallet-deposit-amount").value);
            if (!walletId) {
                window.BankLayout.showBanner(banner, "Create an active wallet first.", "error");
                return;
            }
            if (!Number.isFinite(amount) || amount <= 0) {
                window.BankLayout.showBanner(banner, "Enter a deposit amount greater than zero.", "error");
                return;
            }
            const btn = e.target.querySelector("button[type='submit']");
            btn.disabled = true;
            window.BankLayout.hideBanner(banner);
            try {
                const res = await window.BankApi.walletDeposit(walletId, amount);
                e.target.reset();
                window.BankLayout.showBanner(banner, res.message || "Wallet deposit successful.", "success");
                await loadWallets();
            } catch (err) {
                if (window.BankLayout.handleAuthError(err)) return;
                window.BankLayout.showBanner(banner, err.message || "Deposit failed.", "error");
            } finally {
                btn.disabled = false;
            }
        });

        $("wallet-withdraw-form").addEventListener("submit", async (e) => {
            e.preventDefault();
            const walletId = Number($("wallet-withdraw-id").value);
            const amount = Number($("wallet-withdraw-amount").value);
            if (!walletId) {
                window.BankLayout.showBanner(banner, "Select an active wallet first.", "error");
                return;
            }
            if (!Number.isFinite(amount) || amount <= 0) {
                window.BankLayout.showBanner(banner, "Enter a withdrawal amount greater than zero.", "error");
                return;
            }
            const ok = await window.BankLayout.confirmAction({
                title: "Confirm wallet withdrawal",
                message: "Withdraw " + window.BankLayout.formatMoney(amount) + " from Wallet #" + walletId + "?",
                confirmLabel: "Withdraw",
                danger: false
            });
            if (!ok) return;

            const btn = e.target.querySelector("button[type='submit']");
            btn.disabled = true;
            window.BankLayout.hideBanner(banner);
            try {
                const res = await window.BankApi.walletWithdraw(walletId, amount);
                e.target.reset();
                window.BankLayout.showBanner(banner, res.message || "Wallet withdrawal successful.", "success");
                await loadWallets();
            } catch (err) {
                if (window.BankLayout.handleAuthError(err)) return;
                window.BankLayout.showBanner(banner, err.message || "Withdrawal failed.", "error");
            } finally {
                btn.disabled = false;
            }
        });
    }

    $("refresh-btn").addEventListener("click", () => {
        window.BankLayout.hideBanner(banner);
        loadWallets();
    });

    await loadWallets();
    $("loading").hidden = true;
    $("content").hidden = false;
})();
