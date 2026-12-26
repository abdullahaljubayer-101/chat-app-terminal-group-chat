// Only for the live demo. Every visitor gets a private copy of the chat: the normal
// Java programs run here, and the web page shows them like terminals.

import { spawn } from "node:child_process";
import { readFile } from "node:fs/promises";
import { createServer } from "node:http";
import { extname, join, normalize } from "node:path";
import { WebSocketServer } from "ws";

// The first one is the server. One entry for every terminal on the page.
const PROGRAMS = ["Server", "Client", "Client", "Client"];

const JAVA_ARGS = ["-Xmx32m", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-cp", join(import.meta.dirname, "../out")];
const MAX_VISITORS = 4;
const MAX_LINE = 500;
const TYPES = { ".html": "text/html", ".css": "text/css", ".js": "text/javascript" };

const freePorts = Array.from({ length: MAX_VISITORS }, (_, i) => 5001 + i);

const server = createServer(async (request, response) => {
  const path = normalize(new URL(request.url, "http://localhost").pathname);

  try {
    const content = await readFile(join(import.meta.dirname, "public", path === "/" ? "index.html" : path));
    response.writeHead(200, { "Content-Type": TYPES[extname(path)] ?? "text/html" });
    response.end(content);
  } catch {
    response.writeHead(404).end("Not found");
  }
});

new WebSocketServer({ server, path: "/chat", maxPayload: 10_000 }).on("connection", (browser) => {
  const port = freePorts.shift();

  if (!port) {
    browser.close(4000, "busy");
    return;
  }

  const running = [];
  const send = (message) => browser.readyState === browser.OPEN && browser.send(JSON.stringify(message));

  function start(terminal) {
    const args = PROGRAMS[terminal] === "Server" ? ["Server", port] : ["Client", "localhost", port];
    const program = spawn("java", [...JAVA_ARGS, ...args], { env: { PATH: process.env.PATH, LANG: "C.UTF-8" } });
    running[terminal] = program;

    program.stdout.setEncoding("utf8").on("data", (text) => send({ terminal, text }));
    program.stderr.pipe(process.stderr);
    program.stdin.on("error", () => {}); // The program ended while the visitor was typing.
    program.on("close", () => {
      running[terminal] = null;
      send({ terminal, ended: true });
    });

    return program;
  }

  // The clients can only join once the server is ready, and it says so in its first line.
  start(0).stdout.once("data", () => {
    for (let i = 1; i < PROGRAMS.length; i++) start(i);
  });

  browser.on("message", (data) => {
    let message;

    try {
      message = JSON.parse(data);
    } catch {
      return;
    }

    const { terminal, line, start: wantsStart } = message ?? {};
    if (!Number.isInteger(terminal) || !PROGRAMS[terminal]) return;

    if (wantsStart && !running[terminal]) start(terminal);
    if (typeof line === "string") running[terminal]?.stdin.write(line.replace(/[\r\n]/g, " ").slice(0, MAX_LINE) + "\n");
  });

  browser.on("close", async () => {
    const programs = running.filter(Boolean);
    const ended = programs.map((program) => new Promise((resolve) => program.once("close", resolve)));
    programs.forEach((program) => program.kill("SIGKILL"));

    // The next visitor can only use the port once the old server is gone.
    await Promise.all(ended);
    freePorts.push(port);
  });
});

server.listen(process.env.PORT ?? 80);
process.on("SIGTERM", () => process.exit());
