// ===== SETTINGS: the only things you change to connect the backend =====
const USE_MOCK = true;                        // true = fake data, false = real backend
const BASE_URL = "http://localhost:8080/api"; // your backend address

// ---------- REAL backend (uses fetch) ----------
let token = null;

async function request(path, method = "GET", body) {
  const headers = { "Content-Type": "application/json" };
  if (token) headers.Authorization = "Bearer " + token;
  const res = await fetch(BASE_URL + path, { method, headers, body: body ? JSON.stringify(body) : undefined });
  if (!res.ok) throw new Error((await res.text()) || "Request failed");
  return res.json();
}

const realApi = {
  async login(username, password) {
    const data = await request("/auth/login", "POST", { username, password });
    token = data.token;
    return data;                                     // { token, username, role, accountNo }
  },
  getAccount:      ()            => request("/accounts/me"),                      // { accountNo, owner, balance }
  deposit:         (amount)      => request("/accounts/deposit", "POST", { amount }),
  withdraw:        (amount)      => request("/accounts/withdraw", "POST", { amount }),
  transfer:        (to, amount)  => request("/accounts/transfer", "POST", { toAccount: to, amount }),
  getTransactions: ()            => request("/transactions"),                     // [{ date, type, amount }]
  getAllAccounts:  ()            => request("/accounts")                          // [{ accountNo, owner, balance }]
};

// ---------- MOCK backend (fake data so the page works alone) ----------
const db = {
  users: [
    { username: "ammar", password: "1234",  role: "CUSTOMER", accountNo: "1001" },
    { username: "admin", password: "admin", role: "ADMIN",    accountNo: "1000" }
  ],
  accounts: { "1000": { owner: "admin", balance: 0 }, "1001": { owner: "ammar", balance: 500 }, "1002": { owner: "sara", balance: 1200 } },
  transactions: []
};
let me = null;
const fail = (msg) => Promise.reject(new Error(msg));
const ok = (v) => Promise.resolve(structuredClone(v));
const log = (acc, type, amount) => db.transactions.push({ acc, type, amount, date: new Date().toLocaleString() });

const mockApi = {
  login(u, p) {
    const user = db.users.find(x => x.username === u && x.password === p);
    if (!user) return fail("Wrong username or password");
    me = user;
    return ok({ token: "mock", username: u, role: user.role, accountNo: user.accountNo });
  },
  getAccount() { return ok({ accountNo: me.accountNo, owner: me.username, balance: db.accounts[me.accountNo].balance }); },
  deposit(n)   { db.accounts[me.accountNo].balance += n; log(me.accountNo, "DEPOSIT", n); return ok({}); },
  withdraw(n) {
    const a = db.accounts[me.accountNo];
    if (n > a.balance) return fail("Insufficient balance");
    a.balance -= n; log(me.accountNo, "WITHDRAW", n); return ok({});
  },
  transfer(to, n) {
    const a = db.accounts[me.accountNo], b = db.accounts[to];
    if (!b) return fail("Account does not exist");
    if (n > a.balance) return fail("Insufficient balance");
    a.balance -= n; b.balance += n;
    log(me.accountNo, "TRANSFER to " + to, n); log(to, "TRANSFER from " + me.accountNo, n);
    return ok({});
  },
  getTransactions() { return ok(db.transactions.filter(t => t.acc === me.accountNo).reverse()); },
  getAllAccounts()  { return ok(Object.entries(db.accounts).map(([accountNo, a]) => ({ accountNo, ...a }))); }
};

// app.js only ever uses "api", it doesn't care which one is behind it
const api = USE_MOCK ? mockApi : realApi;
