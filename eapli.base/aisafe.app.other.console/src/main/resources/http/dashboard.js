/**
 * dashboard.js — AiSafe Remote Access Dashboard (US091)
 *
 * Uses XMLHttpRequest (not fetch) as required by RCOMP specifications.
 * Uses setTimeout (not setInterval) so the next poll only starts after
 * the previous response has been received, preventing request pile-up.
 *
 * REST stateless contract:
 *   - The server stores no session state per browser.
 *   - The client tracks `nextLine` locally and sends it as ?sinceLine=N
 *     so the server returns only new lines on each AJAX call.
 */

"use strict";

// ── State tracked entirely on the client side ────────────────────────────────
var nextLine = 0;           // index of the first log line we haven't seen yet
var POLL_INTERVAL_MS = 5000; // 5 seconds between polls

// ── Colour-coding keywords ────────────────────────────────────────────────────
function classifyLine(line) {
    var upper = line.toUpperCase();
    if (upper.indexOf("LOGIN_SUCCESSFUL") !== -1) return "login";
    if (upper.indexOf("LOGOUT") !== -1)           return "logout";
    if (upper.indexOf("DISCONNECT") !== -1)        return "disconnect";
    return "";
}

// ── Helpers ───────────────────────────────────────────────────────────────────
function setText(id, text) {
    document.getElementById(id).textContent = text;
}

function now() {
    return new Date().toLocaleTimeString();
}

// ── Logs endpoint: GET /api/logs?sinceLine=N ──────────────────────────────────
function refreshLogs() {
    var req = new XMLHttpRequest();

    req.onload = function () {
        if (req.status === 200) {
            try {
                var lines = JSON.parse(req.responseText);
                if (lines.length > 0) {
                    appendLogLines(lines);
                    nextLine += lines.length;  // advance the client-side cursor
                }
                setText("logStatus", "Last updated: " + now());
                setText("logCount", nextLine + " lines");
            } catch (e) {
                setText("logStatus", "Parse error: " + e.message);
            }
        } else {
            setText("logStatus", "Server error: HTTP " + req.status);
        }
        // Schedule next poll only AFTER this response is processed
        setTimeout(refreshLogs, POLL_INTERVAL_MS);
    };

    req.ontimeout = function () {
        setText("logStatus", "Timeout — retrying…");
        setTimeout(refreshLogs, POLL_INTERVAL_MS);
    };

    req.onerror = function () {
        setText("logStatus", "Connection error — retrying…");
        setTimeout(refreshLogs, POLL_INTERVAL_MS);
    };

    // Stateless: server does not track what we've seen — we tell it via sinceLine
    req.open("GET", "/api/logs?sinceLine=" + nextLine);
    req.timeout = 4000;
    req.send();
}

function appendLogLines(lines) {
    var box = document.getElementById("logBox");

    // Remove the "Waiting…" placeholder on first real data
    var placeholder = box.querySelector(".empty-state");
    if (placeholder) box.removeChild(placeholder);

    for (var i = 0; i < lines.length; i++) {
        var div = document.createElement("div");
        div.className = "log-line " + classifyLine(lines[i]);
        div.textContent = lines[i];
        box.appendChild(div);
    }

    // Auto-scroll to bottom so newest entries are always visible
    box.scrollTop = box.scrollHeight;
}

// ── Active users endpoint: GET /api/active-users ─────────────────────────────
function refreshActiveUsers() {
    var req = new XMLHttpRequest();

    req.onload = function () {
        if (req.status === 200) {
            try {
                var sessions = JSON.parse(req.responseText);
                renderActiveTable(sessions);
                setText("activeCount", sessions.length);
                setText("activeStatus", "Last updated: " + now());
            } catch (e) {
                setText("activeStatus", "Parse error: " + e.message);
            }
        } else {
            setText("activeStatus", "Server error: HTTP " + req.status);
        }
        setTimeout(refreshActiveUsers, POLL_INTERVAL_MS);
    };

    req.ontimeout = function () {
        setText("activeStatus", "Timeout — retrying…");
        setTimeout(refreshActiveUsers, POLL_INTERVAL_MS);
    };

    req.onerror = function () {
        setText("activeStatus", "Connection error — retrying…");
        setTimeout(refreshActiveUsers, POLL_INTERVAL_MS);
    };

    req.open("GET", "/api/active-users");
    req.timeout = 4000;
    req.send();
}

function renderActiveTable(sessions) {
    var tbody = document.getElementById("activeTable");
    tbody.innerHTML = "";

    if (sessions.length === 0) {
        var tr = document.createElement("tr");
        tr.innerHTML = "<td colspan='2' class='empty-state'>No active sessions.</td>";
        tbody.appendChild(tr);
        return;
    }

    for (var i = 0; i < sessions.length; i++) {
        var tr = document.createElement("tr");
        var tdUser = document.createElement("td");
        var tdIp   = document.createElement("td");
        tdUser.textContent = sessions[i].username;
        tdIp.textContent   = sessions[i].ipPort;
        tr.appendChild(tdUser);
        tr.appendChild(tdIp);
        tbody.appendChild(tr);
    }
}

// ── Bootstrap: start both polling loops once the page loads ──────────────────
// The two loops run independently — a slow /api/logs response does not delay
// the /api/active-users update.
refreshLogs();
refreshActiveUsers();