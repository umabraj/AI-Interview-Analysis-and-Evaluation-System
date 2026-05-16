const fs = require("fs");
const path = require("path");

async function checkUrl(url) {
  try {
    const res = await fetch(url);
    const text = await res.text();
    return { ok: true, status: res.status, text: text.slice(0, 200) };
  } catch (error) {
    return { ok: false, error: error.message };
  }
}

function tail(file, maxChars = 1200) {
  const abs = path.resolve(file);
  if (!fs.existsSync(abs)) {
    return "[missing]";
  }
  const data = fs.readFileSync(abs, "utf8");
  return data.length <= maxChars ? data : data.slice(data.length - maxChars);
}

async function main() {
  const waitMs = Number(process.argv[2] || 0);
  if (waitMs > 0) {
    await new Promise((resolve) => setTimeout(resolve, waitMs));
  }

  const backend = await checkUrl("http://localhost:8080/api/health");
  const frontend = await checkUrl("http://localhost:5173");

  console.log("backend_health:", JSON.stringify(backend));
  console.log("frontend_health:", JSON.stringify(frontend));
  console.log("backend.log tail:\n" + tail("backend/backend.log"));
  console.log("backend.err.log tail:\n" + tail("backend/backend.err.log"));
  console.log("frontend.log tail:\n" + tail("frontend/frontend.log"));
  console.log("frontend.err.log tail:\n" + tail("frontend/frontend.err.log"));
}

main();
