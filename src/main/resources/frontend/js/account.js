(async function () {
    "use strict";

    const $ = (id) => document.getElementById(id);

    const session = await window.BankLayout.init({ activePage: "accounts" });
    if (!session) return;

    const isCustomer = session.role === "USER";
    const banner = $("status-banner");
    const tbody = $("accounts-tbody");
    const searchInput = $("account-search");

    let allAccounts = [];

    if (isCustomer) {
        $("page-title").textContent = "My Accounts";
        $("page-subtitle").textContent = "Open accounts, check balances, deposit, withdraw, or transfer funds.";
        $("accounts-table-title").textContent = "Your Accounts";
        $("customer-ops").hidden = false;
    } else {
        $("page-title").textContent = "All Bank Accounts";
        $("page-subtitle").textContent = "Read-only overview of all customer accounts.";
        $("col-owner").hidden = false;
    }

    function populateAccountSelectors(accounts) {
        const selects = [$("deposit-account"), $("withdraw-account"), $("transfer-from")];
        selects.forEach((sel) => {
            if (!sel) return;
            const prev = sel.value;
            sel.textContent = "";
            if (accounts.length === 0) {
                const opt = document.createElement("option");
                opt.value = "";
                opt.textContent = "No accounts available";
                sel.appendChild(opt);
                sel.disabled = true;
                return;
            }
            sel.disabled = false;
            accounts.forEach((acc) => {
                const opt = document.createElement("option");
                opt.value = acc.accountNumber;
                opt.textContent = acc.accountNumber + " (" + acc.accountType.replace(/_/g, " ") + " · " + window.BankLayout.formatMoney(acc.balance) + ")";
                sel.appendChild(opt);
            });
            if (prev && accounts.some((a) => a.accountNumber === prev)) {
                sel.value = prev;
            }
        });
    }

    function renderAccounts() {
        const query = searchInput.value.trim().toLowerCase();
        const filtered = allAccounts.filter((acc) => {
            if (!query) return true;
            const numMatch = String(acc.accountNumber || "").toLowerCase().includes(query);
            const typeMatch = String(acc.accountType || "").toLowerCase().includes(query);
            const ownerMatch = String(acc.ownerUsername || "").toLowerCase().includes(query);
            return numMatch || typeMatch || ownerMatch;
        });

        $("stat-count").textContent = String(allAccounts.length);
        const total = allAccounts.reduce((sum, a) => sum + Number(a.balance || 0), 0);
        $("stat-total").textContent = window.BankLayout.formatMoney(total);

        tbody.textContent = "";
        if (filtered.length === 0) {
            $("accounts-table-wrap").hidden = true;
            $("accounts-empty").hidden = false;
            return;
        }

        $("accounts-empty").hidden = true;
        $("accounts-table-wrap").hidden = false;

        filtered.forEach((acc) => {
            const tr = document.createElement("tr");

            const tdNum = document.createElement("td");
            const code = document.createElement("strong");
            code.textContent = acc.accountNumber;
            tdNum.appendChild(code);
            tr.appendChild(tdNum);

            const tdType = document.createElement("td");
            tdType.textContent = String(acc.accountType || "").replace(/_/g, " ");
            tr.appendChild(tdType);

            if (!isCustomer) {
                const tdOwner = document.createElement("td");
                tdOwner.textContent = acc.ownerUsername || ("User #" + acc.userId);
                tr.appendChild(tdOwner);
            }

            const tdBal = document.createElement("td");
            tdBal.className = "table__num";
            tdBal.textContent = window.BankLayout.formatMoney(acc.balance);
            tr.appendChild(tdBal);

            const tdDate = document.createElement("td");
            tdDate.textContent = window.BankLayout.formatDate(acc.createdAt);
            tr.appendChild(tdDate);

            tbody.appendChild(tr);
        });
    }

    async function loadAccounts() {
        try {
            const data = await window.BankApi.getAccounts();
            allAccounts = Array.isArray(data.accounts) ? data.accounts : [];
            if (isCustomer) {
                populateAccountSelectors(allAccounts);
            }
            renderAccounts();
        } catch (err) {
            if (window.BankLayout.handleAuthError(err)) return;
            window.BankLayout.showBanner(banner, err.message || "Failed to load accounts.", "error");
        }
    }

    async function runWithButton(form, fn) {
        const btn = form.querySelector("button[type='submit']");
        const prevText = btn.textContent;
        btn.disabled = true;
        btn.textContent = "Processing…";
        window.BankLayout.hideBanner(banner);
        try {
            await fn();
        } catch (err) {
            if (window.BankLayout.handleAuthError(err)) return;
            window.BankLayout.showBanner(banner, err.message || "Operation failed.", "error");
        } finally {
            btn.disabled = false;
            btn.textContent = prevText;
        }
    }

    if (isCustomer) {
        $("open-account-form").addEventListener("submit", (e) => {
            e.preventDefault();
            const type = $("new-account-type").value;
            runWithButton(e.target, async () => {
                const res = await window.BankApi.createAccount(type);
                window.BankLayout.showBanner(banner, res.message || "Account created.", "success");
                await loadAccounts();
            });
        });

        $("deposit-form").addEventListener("submit", (e) => {
            e.preventDefault();
            const accountNumber = $("deposit-account").value;
            const amount = Number($("deposit-amount").value);
            if (!accountNumber) {
                window.BankLayout.showBanner(banner, "Open an account first before depositing.", "error");
                return;
            }
            if (!Number.isFinite(amount) || amount <= 0) {
                window.BankLayout.showBanner(banner, "Enter a deposit amount greater than zero.", "error");
                return;
            }
            runWithButton(e.target, async () => {
                const res = await window.BankApi.deposit(accountNumber, amount);
                e.target.reset();
                window.BankLayout.showBanner(banner, res.message || "Deposit successful.", "success");
                await loadAccounts();
            });
        });

        $("withdraw-form").addEventListener("submit", async (e) => {
            e.preventDefault();
            const accountNumber = $("withdraw-account").value;
            const amount = Number($("withdraw-amount").value);
            if (!accountNumber) {
                window.BankLayout.showBanner(banner, "Select an account first.", "error");
                return;
            }
            if (!Number.isFinite(amount) || amount <= 0) {
                window.BankLayout.showBanner(banner, "Enter a withdrawal amount greater than zero.", "error");
                return;
            }
            const ok = await window.BankLayout.confirmAction({
                title: "Confirm withdrawal",
                message: "Withdraw " + window.BankLayout.formatMoney(amount) + " from " + accountNumber + "?",
                confirmLabel: "Withdraw",
                danger: false
            });
            if (!ok) return;

            runWithButton(e.target, async () => {
                const res = await window.BankApi.withdraw(accountNumber, amount);
                e.target.reset();
                window.BankLayout.showBanner(banner, res.message || "Withdrawal successful.", "success");
                await loadAccounts();
            });
        });

        $("transfer-form").addEventListener("submit", async (e) => {
            e.preventDefault();
            const fromAccount = $("transfer-from").value;
            const toAccount = $("transfer-to").value.trim();
            const amount = Number($("transfer-amount").value);
            if (!fromAccount) {
                window.BankLayout.showBanner(banner, "Select a source account.", "error");
                return;
            }
            if (!toAccount) {
                window.BankLayout.showBanner(banner, "Enter a destination account number.", "error");
                return;
            }
            if (fromAccount === toAccount) {
                window.BankLayout.showBanner(banner, "Source and destination accounts cannot be the same.", "error");
                return;
            }
            if (!Number.isFinite(amount) || amount <= 0) {
                window.BankLayout.showBanner(banner, "Enter a transfer amount greater than zero.", "error");
                return;
            }
            const ok = await window.BankLayout.confirmAction({
                title: "Confirm transfer",
                message: "Transfer " + window.BankLayout.formatMoney(amount) + " from " + fromAccount + " to " + toAccount + "?",
                confirmLabel: "Send transfer",
                danger: false
            });
            if (!ok) return;

            runWithButton(e.target, async () => {
                const res = await window.BankApi.transfer(fromAccount, toAccount, amount);
                e.target.reset();
                window.BankLayout.showBanner(banner, res.message || "Transfer successful.", "success");
                await loadAccounts();
            });
        });
    }

    searchInput.addEventListener("input", renderAccounts);
    $("refresh-btn").addEventListener("click", () => {
        window.BankLayout.hideBanner(banner);
        loadAccounts();
    });

    await loadAccounts();
    $("loading").hidden = true;
    $("content").hidden = false;
})();
