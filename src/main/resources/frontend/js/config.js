/*
 * Frontend configuration.
 *
 * apiBaseUrl: where the backend API lives. Leave it empty ("") to use the
 * same origin that serves these pages (the Java server on port 8080).
 * The backend does not answer CORS preflight requests, so pointing this to
 * a different origin will not work without backend changes.
 *
 * Never put credentials, tokens or other secrets in this file: everything
 * here is downloaded by the browser.
 */
window.BANK_CONFIG = Object.freeze({
    apiBaseUrl: "",
    requestTimeoutMs: 15000,
    sessionIdleMinutes: 15
});
