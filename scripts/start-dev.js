const fs = require("fs");
const { spawn } = require("child_process");
const path = require("path");

function start(name, cwd, commandLine, outFile, errFile) {
  const outPath = path.resolve(outFile);
  const errPath = path.resolve(errFile);
  const out = fs.openSync(outPath, "a");
  const err = fs.openSync(errPath, "a");

  const child = spawn(commandLine, {
    cwd: path.resolve(cwd),
    detached: true,
    stdio: ["ignore", out, err],
    shell: "C:\\Windows\\System32\\cmd.exe",
  });

  child.unref();
  console.log(`${name} pid=${child.pid}`);
}

const mode = process.argv[2] || "all";

if (mode !== "frontend-only") {
  start(
    "backend",
    "backend",
    "mvn spring-boot:run",
    "backend/backend.log",
    "backend/backend.err.log"
  );
}

if (mode !== "backend-only") {
  start(
    "frontend",
    "frontend",
    "node node_modules/vite/bin/vite.js --host 0.0.0.0 --port 5173",
    "frontend/frontend.log",
    "frontend/frontend.err.log"
  );
}
