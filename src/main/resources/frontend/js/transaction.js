(async function () {
    "use strict";

    const $ = (id) => document.getElementById(id);

    const session = await window.BankLayout.init({ activePage: "transactions" });
    if (!session) return;

    const isCustomer = session.role === "USER";
    const banner = $("status-banner");
    const tbody = $("tx-tbody");
    const typeFilter = $("tx-type-filter");
    const searchInput = $("tx-search");

    let allTransactions = [];

    if (isCustomer) {
        $("page-title").textContent = "My Transactions";
        $("page-subtitle").textContent = "Recent deposits, withdrawals, and transfers on your accounts.";
    } else {
        $("page-title").textContent = "System Transactions";
        $("page-subtitle").textContent = "Audit log of all bank account transactions.";
    }

    function render() {
        const type = typeFilter.value;
        const query = searchInput.value.trim().toLowerCase();

        const filtered = allTransactions.filter((tx) => {
            if (type !== "ALL" && String(tx.transactionType).toUpperCase() !== type) {
                return false;
            }
            if (!query) return true;
            const fromMatch = String(tx.fromAccountNumber || "").toLowerCase().includes(query);
            const toMatch = String(tx.toAccountNumber || "").toLowerCase().includes(query);
            return fromMatch || toMatch;
        });

        tbody.textContent = "";
        if (filtered.length === 0) {
            $("tx-table-wrap").hidden = true;
            $("tx-empty").hidden = false;
            return;
        }
        $("tx-empty").hidden = true;
        $("tx-table-wrap").hidden = false;

        filtered.forEach((tx) => {
            const tr = document.createElement("tr");

            const tdId = document.createElement("td");
            const strong = document.createElement("strong");
            strong.textContent = "#" + tx.id;
            tdId.appendChild(strong);
            tr.appendChild(tdId);

            const tdType = document.createElement("td");
            tdType.appendChild(window.BankLayout.createStatusBadge(tx.transactionType));
            tr.appendChild(tdType);

            const tdFrom = document.createElement("td");
            tdFrom.textContent = tx.fromAccountNumber || "—";
            tr.appendChild(tdFrom);

            const tdTo = document.createElement("td");
            tdTo.textContent = tx.toAccountNumber || "—";
            tr.appendChild(tdTo);

            const tdAmt = document.createElement("td");
            tdAmt.className = "table__num";
            tdAmt.textContent = window.BankLayout.formatMoney(tx.amount);
            tr.appendChild(tdAmt);

            const tdDate = document.createElement("td");
            tdDate.textContent = window.BankLayout.formatDate(tx.createdAt);
            tr.appendChild(tdDate);

            tbody.appendChild(tr);
        });
    }

    async function loadTransactions() {
        try {
            const data = await window.BankApi.getTransactions();
            allTransactions = Array.isArray(data.transactions) ? data.transactions : [];
            render();
        } catch (err) {
            if (window.BankLayout.handleAuthError(err)) return;
            window.BankLayout.showBanner(banner, err.message || "Failed to load transactions.", "error");
        }
    }

    typeFilter.addEventListener("change", render);
    searchInput.addEventListener("input", render);
    $("refresh-btn").addEventListener("click", () => {
        window.BankLayout.hideBanner(banner);
        loadTransactions();
    });

    await loadTransactions();
    $("loading").hidden = true;
    $("content").hidden = false;
})();
