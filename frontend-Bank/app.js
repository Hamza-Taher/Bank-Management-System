const $ = (id) => document.getElementById(id);
const money = (n) => Number(n).toFixed(2) + " EGP";
let currentUser = null;

// ----- small helpers -----
function notify(text, isError = false) {
  const box = $("message");
  box.textContent = text;
  box.className = isError ? "bad" : "";
  box.hidden = false;
  setTimeout(() => (box.hidden = true), 3000);
}

function showView(name) {
  document.querySelectorAll(".view").forEach(v => (v.hidden = v.id !== name));
  if (name === "dashboard") loadDashboard();
  if (name === "transactions") loadTransactions();
  if (name === "accounts") loadAccounts();
}

// ----- loaders: ask the API, then fill the page -----
async function loadDashboard() {
  const acc = await api.getAccount();
  $("accNo").textContent = acc.accountNo;
  $("balance").textContent = money(acc.balance);
}

async function loadTransactions() {
  const list = await api.getTransactions();
  $("txBody").innerHTML = list.length
    ? list.map(t => `<tr><td>${t.date}</td><td>${t.type}</td><td>${money(t.amount)}</td></tr>`).join("")
    : "<tr><td colspan='3'>No transactions yet</td></tr>";
}

async function loadAccounts() {
  const list = await api.getAllAccounts();
  $("accBody").innerHTML = list.map(a => `<tr><td>${a.accountNo}</td><td>${a.owner}</td><td>${money(a.balance)}</td></tr>`).join("");
}

// ----- login / logout -----
$("loginForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    currentUser = await api.login($("username").value, $("password").value);
    $("loginError").textContent = "";
    $("loginPage").hidden = true;
    $("appPage").hidden = false;
    $("navAccounts").hidden = currentUser.role !== "ADMIN";   // only admins see this tab
    showView("dashboard");
  } catch (err) {
    $("loginError").textContent = err.message;
  }
});

$("logoutBtn").addEventListener("click", () => location.reload());

// ----- navigation -----
document.querySelectorAll("nav [data-view]").forEach(btn =>
  btn.addEventListener("click", () => showView(btn.dataset.view))
);

// ----- deposit / withdraw / transfer forms -----
document.querySelectorAll("form[data-action]").forEach(form =>
  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const action = form.dataset.action;
    const amount = Number(form.amount.value);
    try {
      if (action === "transfer") await api.transfer(form.to.value.trim(), amount);
      else await api[action](amount);
      notify("Done ✔");
      form.reset();
      loadDashboard();
    } catch (err) {
      notify(err.message, true);
    }
  })
);
