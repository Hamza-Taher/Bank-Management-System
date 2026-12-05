(async function () {
    "use strict";

    const $ = (id) => document.getElementById(id);

    const session = await window.BankLayout.init({ activePage: "dashboard" });
    if (!session) return;

    const ROLES = {
        USER: {
            label: "Customer",
            summary: "Manage your personal accounts, wallet, loans, and banking requests.",
            services: [
                ["Accounts & Operations", "View your accounts, open a new account, deposit, withdraw, or transfer funds.", "/pages/accounts.html"],
                ["Digital Wallet", "Create a wallet and manage wallet deposits and withdrawals.", "/pages/wallet.html"],
                ["Loans", "Apply for a new loan and track your loan application status.", "/pages/loans.html"],
                ["Bank Requests", "Submit account or service requests and track their approval.", "/pages/requests.html"],
                ["Transaction History", "Review deposits, withdrawals, and transfers across your accounts.", "/pages/transactions.html"]
            ]
        },
        BANK_EMPLOYEE: {
            label: "Bank employee",
            summary: "Serve customers, review banking requests, and check customer accounts.",
            services: [
                ["Customer Requests", "Review pending requests and approve or reject them.", "/pages/requests.html"],
                ["Customer Directory", "View registered customer contact details.", "/pages/users.html"],
                ["Accounts Overview", "Browse customer accounts and balances.", "/pages/accounts.html"],
                ["Wallets Overview", "View customer wallets and statuses.", "/pages/wallet.html"],
                ["Transactions", "Inspect deposits, withdrawals, and transfers.", "/pages/transactions.html"]
            ]
        },
        BANK_MANAGER: {
            label: "Bank manager",
            summary: "Oversee lending decisions and review banking activity.",
            services: [
                ["Loan Applications", "Review pending loan applications and approve or reject them.", "/pages/loans.html"],
                ["Accounts Overview", "Monitor bank accounts and balances.", "/pages/accounts.html"],
                ["Transactions", "Review system-wide transaction activity.", "/pages/transactions.html"]
            ]
        },
        SYSTEM_ADMIN: {
            label: "System administrator",
            summary: "Administer user accounts, permissions, and monitor system activity.",
            services: [
                ["User Management", "View, create, and remove user accounts across all roles.", "/pages/users.html"],
                ["Transaction Log", "Audit all deposits, withdrawals, and transfers.", "/pages/transactions.html"],
                ["Accounts Overview", "View all bank accounts.", "/pages/accounts.html"],
                ["Loans Overview", "View all loan records.", "/pages/loans.html"],
                ["Requests Overview", "View all submitted bank requests.", "/pages/requests.html"],
                ["Wallets Overview", "View all customer wallets.", "/pages/wallet.html"]
            ]
        }
    };

    const role = ROLES[session.role] || {
        label: session.role,
        summary: "Bank Management System workspace.",
        services: []
    };

    $("welcome-name").textContent = session.username;
    $("role-summary").textContent = role.summary;
    $("detail-username").textContent = session.username;
    $("detail-role").textContent = role.label;

    const signedIn = new Date(session.signedInAt);
    const signedInEl = $("detail-signed-in");
    if (!Number.isNaN(signedIn.getTime())) {
        signedInEl.dateTime = signedIn.toISOString();
        signedInEl.textContent = signedIn.toLocaleString(undefined, {
            dateStyle: "medium",
            timeStyle: "short"
        });
    } else {
        signedInEl.textContent = "Unknown";
    }

    const idleMinutes = Math.round(window.BankSession.IDLE_MS / 60000);
    $("detail-idle").textContent = "After " + idleMinutes + " minutes of inactivity";

    const list = $("services-list");
    const template = $("service-template");
    if (role.services.length === 0) {
        $("services-empty").hidden = false;
    }
    role.services.forEach(([name, description, href]) => {
        const item = template.content.firstElementChild.cloneNode(true);
        const link = item.querySelector(".services__link");
        link.href = href;
        item.querySelector(".services__name").textContent = name;
        item.querySelector(".services__desc").textContent = description;
        list.appendChild(item);
    });

    $("loading").hidden = true;
    $("content").hidden = false;
})();
