(async function () {
    "use strict";

    const $ = (id) => document.getElementById(id);

    const session = await window.BankLayout.init({
        activePage: "requests",
        allowedRoles: ["USER", "BANK_EMPLOYEE", "SYSTEM_ADMIN"]
    });
    if (!session) return;

    const isCustomer = session.role === "USER";
    const isEmployee = session.role === "BANK_EMPLOYEE";
    const banner = $("status-banner");
    const tbody = $("requests-tbody");
    const filterSelect = $("request-status-filter");

    let allRequests = [];

    if (isCustomer) {
        $("page-title").textContent = "My Bank Requests";
        $("page-subtitle").textContent = "Submit service requests and follow their status.";
        $("request-form").hidden = false;
    } else if (isEmployee) {
        $("page-title").textContent = "Customer Requests";
        $("page-subtitle").textContent = "Review and process pending customer requests.";
        $("col-user").hidden = false;
        $("col-actions").hidden = false;
    } else {
        $("page-title").textContent = "All Bank Requests";
        $("page-subtitle").textContent = "Read-only overview of all customer requests.";
        $("col-user").hidden = false;
    }

    async function handleDecision(req, approve) {
        const verb = approve ? "Approve" : "Reject";
        const ok = await window.BankLayout.confirmAction({
            title: verb + " Request #" + req.id + "?",
            message: verb + " " + String(req.requestType || "").replace(/_/g, " ")
                + (req.username ? " for " + req.username : "") + "?",
            confirmLabel: verb,
            danger: !approve
        });
        if (!ok) return;

        window.BankLayout.hideBanner(banner);
        try {
            const res = approve
                ? await window.BankApi.approveRequest(req.id)
                : await window.BankApi.rejectRequest(req.id);
            window.BankLayout.showBanner(banner, res.message || "Request updated.", "success");
            await loadRequests();
        } catch (err) {
            if (window.BankLayout.handleAuthError(err)) return;
            window.BankLayout.showBanner(banner, err.message || "Failed to update request.", "error");
        }
    }

    function render() {
        const filter = filterSelect.value;
        const filtered = allRequests.filter((r) => filter === "ALL" || String(r.requestStatus).toUpperCase() === filter);

        tbody.textContent = "";
        if (filtered.length === 0) {
            $("requests-table-wrap").hidden = true;
            $("requests-empty").hidden = false;
            return;
        }
        $("requests-empty").hidden = true;
        $("requests-table-wrap").hidden = false;

        filtered.forEach((req) => {
            const tr = document.createElement("tr");

            const tdId = document.createElement("td");
            const strong = document.createElement("strong");
            strong.textContent = "#" + req.id;
            tdId.appendChild(strong);
            tr.appendChild(tdId);

            if (!isCustomer) {
                const tdUser = document.createElement("td");
                tdUser.textContent = req.username || ("User #" + req.userId);
                tr.appendChild(tdUser);
            }

            const tdType = document.createElement("td");
            tdType.textContent = String(req.requestType || "").replace(/_/g, " ");
            tr.appendChild(tdType);

            const tdDesc = document.createElement("td");
            tdDesc.textContent = req.description || "—";
            tr.appendChild(tdDesc);

            const tdStatus = document.createElement("td");
            tdStatus.appendChild(window.BankLayout.createStatusBadge(req.requestStatus));
            tr.appendChild(tdStatus);

            const tdDate = document.createElement("td");
            tdDate.textContent = window.BankLayout.formatDate(req.createdAt);
            tr.appendChild(tdDate);

            if (isEmployee) {
                const tdActions = document.createElement("td");
                if (String(req.requestStatus).toUpperCase() === "PENDING") {
                    const wrap = document.createElement("div");
                    wrap.className = "table__actions";

                    const approveBtn = document.createElement("button");
                    approveBtn.type = "button";
                    approveBtn.className = "btn btn--primary btn--sm";
                    approveBtn.textContent = "Approve";
                    approveBtn.addEventListener("click", () => handleDecision(req, true));

                    const rejectBtn = document.createElement("button");
                    rejectBtn.type = "button";
                    rejectBtn.className = "btn btn--danger btn--sm";
                    rejectBtn.textContent = "Reject";
                    rejectBtn.addEventListener("click", () => handleDecision(req, false));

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

    async function loadRequests() {
        try {
            const data = await window.BankApi.getRequests();
            allRequests = Array.isArray(data.requests) ? data.requests : [];
            render();
        } catch (err) {
            if (window.BankLayout.handleAuthError(err)) return;
            window.BankLayout.showBanner(banner, err.message || "Failed to load requests.", "error");
        }
    }

    if (isCustomer) {
        $("request-form").addEventListener("submit", async (e) => {
            e.preventDefault();
            const requestType = $("request-type").value;
            const description = $("request-description").value.trim();
            if (!description) {
                window.BankLayout.showBanner(banner, "Enter a description for your request.", "error");
                return;
            }
            const btn = e.target.querySelector("button[type='submit']");
            btn.disabled = true;
            window.BankLayout.hideBanner(banner);
            try {
                const res = await window.BankApi.createRequest(requestType, description);
                e.target.reset();
                window.BankLayout.showBanner(banner, res.message || "Request submitted.", "success");
                await loadRequests();
            } catch (err) {
                if (window.BankLayout.handleAuthError(err)) return;
                window.BankLayout.showBanner(banner, err.message || "Failed to submit request.", "error");
            } finally {
                btn.disabled = false;
            }
        });
    }

    filterSelect.addEventListener("change", render);
    $("refresh-btn").addEventListener("click", () => {
        window.BankLayout.hideBanner(banner);
        loadRequests();
    });

    await loadRequests();
    $("loading").hidden = true;
    $("content").hidden = false;
})();
