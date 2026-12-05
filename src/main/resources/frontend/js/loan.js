(async function () {
    "use strict";

    const $ = (id) => document.getElementById(id);

    const session = await window.BankLayout.init({
        activePage: "loans",
        allowedRoles: ["USER", "BANK_MANAGER", "SYSTEM_ADMIN"]
    });
    if (!session) return;

    const isCustomer = session.role === "USER";
    const isManager = session.role === "BANK_MANAGER";
    const banner = $("status-banner");
    const tbody = $("loans-tbody");
    const filterSelect = $("loan-status-filter");

    let allLoans = [];

    if (isCustomer) {
        $("page-title").textContent = "My Loans";
        $("page-subtitle").textContent = "Apply for a loan and track approval status.";
        $("loan-request-form").hidden = false;
    } else if (isManager) {
        $("page-title").textContent = "Loan Approvals";
        $("page-subtitle").textContent = "Review pending customer loan applications.";
        $("col-borrower").hidden = false;
        $("col-actions").hidden = false;
    } else {
        $("page-title").textContent = "All Loans";
        $("page-subtitle").textContent = "Read-only overview of all bank loans.";
        $("col-borrower").hidden = false;
    }

    async function handleLoanDecision(loan, approve) {
        const verb = approve ? "Approve" : "Reject";
        const ok = await window.BankLayout.confirmAction({
            title: verb + " Loan #" + loan.id + "?",
            message: verb + " loan request for " + window.BankLayout.formatMoney(loan.amount)
                + " (" + loan.repaymentMonths + " months)"
                + (loan.borrowerUsername ? " from " + loan.borrowerUsername : "") + "?",
            confirmLabel: verb,
            danger: !approve
        });
        if (!ok) return;

        window.BankLayout.hideBanner(banner);
        try {
            const res = approve
                ? await window.BankApi.approveLoan(loan.id)
                : await window.BankApi.rejectLoan(loan.id);
            window.BankLayout.showBanner(banner, res.message || "Loan updated.", "success");
            await loadLoans();
        } catch (err) {
            if (window.BankLayout.handleAuthError(err)) return;
            window.BankLayout.showBanner(banner, err.message || "Failed to update loan.", "error");
        }
    }

    function render() {
        const filter = filterSelect.value;
        const filtered = allLoans.filter((l) => filter === "ALL" || String(l.loanStatus).toUpperCase() === filter);

        tbody.textContent = "";
        if (filtered.length === 0) {
            $("loans-table-wrap").hidden = true;
            $("loans-empty").hidden = false;
            return;
        }
        $("loans-empty").hidden = true;
        $("loans-table-wrap").hidden = false;

        filtered.forEach((loan) => {
            const tr = document.createElement("tr");

            const tdId = document.createElement("td");
            const strong = document.createElement("strong");
            strong.textContent = "#" + loan.id;
            tdId.appendChild(strong);
            tr.appendChild(tdId);

            if (!isCustomer) {
                const tdBorrower = document.createElement("td");
                tdBorrower.textContent = loan.borrowerUsername || ("User #" + loan.borrowerId);
                tr.appendChild(tdBorrower);
            }

            const tdAmt = document.createElement("td");
            tdAmt.className = "table__num";
            tdAmt.textContent = window.BankLayout.formatMoney(loan.amount);
            tr.appendChild(tdAmt);

            const tdMonths = document.createElement("td");
            tdMonths.className = "table__num";
            tdMonths.textContent = String(loan.repaymentMonths);
            tr.appendChild(tdMonths);

            const tdStatus = document.createElement("td");
            tdStatus.appendChild(window.BankLayout.createStatusBadge(loan.loanStatus));
            tr.appendChild(tdStatus);

            const tdDate = document.createElement("td");
            tdDate.textContent = loan.createdDate || "—";
            tr.appendChild(tdDate);

            if (isManager) {
                const tdActions = document.createElement("td");
                if (String(loan.loanStatus).toUpperCase() === "PENDING") {
                    const wrap = document.createElement("div");
                    wrap.className = "table__actions";

                    const approveBtn = document.createElement("button");
                    approveBtn.type = "button";
                    approveBtn.className = "btn btn--primary btn--sm";
                    approveBtn.textContent = "Approve";
                    approveBtn.addEventListener("click", () => handleLoanDecision(loan, true));

                    const rejectBtn = document.createElement("button");
                    rejectBtn.type = "button";
                    rejectBtn.className = "btn btn--danger btn--sm";
                    rejectBtn.textContent = "Reject";
                    rejectBtn.addEventListener("click", () => handleLoanDecision(loan, false));

                    wrap.appendChild(approveBtn);
                    wrap.appendChild(rejectBtn);
                    tdActions.appendChild(wrap);
                } else {
                    tdActions.textContent = "—";
                }
                tr.appendChild(tdActions);
            }

            tbody.appendChild(tr);
        });
    }

    async function loadLoans() {
        try {
            const data = await window.BankApi.getLoans();
            allLoans = Array.isArray(data.loans) ? data.loans : [];
            render();
        } catch (err) {
            if (window.BankLayout.handleAuthError(err)) return;
            window.BankLayout.showBanner(banner, err.message || "Failed to load loans.", "error");
        }
    }

    if (isCustomer) {
        $("loan-request-form").addEventListener("submit", async (e) => {
            e.preventDefault();
            const amount = Number($("loan-amount").value);
            const months = Number($("loan-months").value);
            if (!Number.isFinite(amount) || amount <= 0) {
                window.BankLayout.showBanner(banner, "Enter a loan amount greater than zero.", "error");
                return;
            }
            if (!Number.isInteger(months) || months < 1 || months > 360) {
                window.BankLayout.showBanner(banner, "Repayment term must be between 1 and 360 months.", "error");
                return;
            }

            const ok = await window.BankLayout.confirmAction({
                title: "Submit loan application?",
                message: "Apply for a " + window.BankLayout.formatMoney(amount) + " loan over " + months + " months?",
                confirmLabel: "Submit request",
                danger: false
            });
            if (!ok) return;

            const btn = e.target.querySelector("button[type='submit']");
            btn.disabled = true;
            window.BankLayout.hideBanner(banner);
            try {
                const res = await window.BankApi.requestLoan(amount, months);
                e.target.reset();
                window.BankLayout.showBanner(banner, res.message || "Loan request submitted.", "success");
                await loadLoans();
            } catch (err) {
                if (window.BankLayout.handleAuthError(err)) return;
                window.BankLayout.showBanner(banner, err.message || "Failed to submit loan request.", "error");
            } finally {
                btn.disabled = false;
            }
        });
    }

    filterSelect.addEventListener("change", render);
    $("refresh-btn").addEventListener("click", () => {
        window.BankLayout.hideBanner(banner);
        loadLoans();
    });

    await loadLoans();
    $("loading").hidden = true;
    $("content").hidden = false;
})();
