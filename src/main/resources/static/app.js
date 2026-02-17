const currencies = ["EUR", "USD", "GBP", "JPY", "CHF", "CAD", "AUD", "MXN"];
const baseToUsd = {
  EUR: 1.08,
  USD: 1.0,
  GBP: 1.27,
  JPY: 0.0067,
  CHF: 1.11,
  CAD: 0.74,
  AUD: 0.66,
  MXN: 0.058
};

const sourceCurrency = document.getElementById("sourceCurrency");
const targetCurrency = document.getElementById("targetCurrency");
const sourceAmount = document.getElementById("sourceAmount");
const exchangeRate = document.getElementById("exchangeRate");
const previewResult = document.getElementById("previewResult");
const output = document.getElementById("output");
const tokenInfo = document.getElementById("tokenInfo");
const rateSource = document.getElementById("rateSource");

let token = localStorage.getItem("jwtToken") || "";
setTokenInfo();

initCurrencySelects();
setEstimatedRate();

sourceCurrency.addEventListener("change", setEstimatedRate);
targetCurrency.addEventListener("change", setEstimatedRate);
sourceAmount.addEventListener("input", updatePreview);
exchangeRate.addEventListener("input", () => {
  rateSource.textContent = "Manual";
  updatePreview();
});

document.getElementById("registerBtn").addEventListener("click", register);
document.getElementById("loginBtn").addEventListener("click", login);
document.getElementById("logoutBtn").addEventListener("click", logout);
document.getElementById("saveConversionBtn").addEventListener("click", saveConversion);
document.getElementById("listConversionsBtn").addEventListener("click", listConversions);
document.getElementById("fetchRateBtn").addEventListener("click", fetchRealRate);

function initCurrencySelects() {
  for (const code of currencies) {
    sourceCurrency.add(new Option(code, code));
    targetCurrency.add(new Option(code, code));
  }
  sourceCurrency.value = "EUR";
  targetCurrency.value = "USD";
}

function inferRate(from, to) {
  if (!baseToUsd[from] || !baseToUsd[to]) return 1;
  return baseToUsd[from] / baseToUsd[to];
}

function setEstimatedRate() {
  const from = sourceCurrency.value;
  const to = targetCurrency.value;
  const rate = inferRate(from, to);
  exchangeRate.value = rate.toFixed(6);
  rateSource.textContent = "Estimación local";
  updatePreview();
}

function updatePreview() {
  const amount = Number(sourceAmount.value || 0);
  const rate = Number(exchangeRate.value || 0);
  const result = amount * rate;
  previewResult.textContent = Number.isFinite(result) ? result.toFixed(4) : "0.0000";
}

async function fetchRealRate() {
  const from = sourceCurrency.value;
  const to = targetCurrency.value;

  if (from === to) {
    exchangeRate.value = "1.000000";
    rateSource.textContent = "Misma moneda";
    updatePreview();
    return;
  }

  try {
    const res = await fetch(`https://api.exchangerate.host/latest?base=${from}&symbols=${to}`);
    const data = await res.json();
    const rate = data?.rates?.[to];

    if (!rate || !Number.isFinite(rate)) {
      throw new Error("No se pudo obtener tasa real");
    }

    exchangeRate.value = Number(rate).toFixed(6);
    rateSource.textContent = "API exchangerate.host";
    updatePreview();
    output.textContent = `Tasa actualizada: 1 ${from} = ${Number(rate).toFixed(6)} ${to}`;
  } catch {
    rateSource.textContent = "Estimación local (fallback)";
    setEstimatedRate();
    output.textContent = "No se pudo consultar API externa. Se usa tasa estimada local.";
  }
}

async function register() {
  const body = {
    name: document.getElementById("registerName").value,
    email: document.getElementById("registerEmail").value,
    password: document.getElementById("registerPassword").value
  };
  await send("/api/auth/register", { method: "POST", body: JSON.stringify(body) }, true);
}

async function login() {
  const body = {
    email: document.getElementById("loginEmail").value,
    password: document.getElementById("loginPassword").value
  };
  const data = await send("/api/auth/login", { method: "POST", body: JSON.stringify(body) }, true);
  if (data?.token) {
    token = data.token;
    localStorage.setItem("jwtToken", token);
    setTokenInfo();
  }
}

function logout() {
  token = "";
  localStorage.removeItem("jwtToken");
  setTokenInfo();
  output.textContent = "Sesión cerrada.";
}

async function saveConversion() {
  if (!token) {
    output.textContent = "Necesitas login para guardar conversiones (POST protegido).";
    return;
  }

  const body = {
    sourceCurrency: sourceCurrency.value,
    targetCurrency: targetCurrency.value,
    sourceAmount: Number(sourceAmount.value),
    exchangeRate: Number(exchangeRate.value)
  };

  await send(
    "/api/conversions",
    {
      method: "POST",
      headers: { Authorization: `Bearer ${token}` },
      body: JSON.stringify(body)
    },
    true
  );
}

async function listConversions() {
  await send("/api/conversions", { method: "GET" }, true);
}

async function send(url, options = {}, print = false) {
  const merged = {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {})
    }
  };

  const res = await fetch(url, merged);
  const text = await res.text();
  let data;

  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = text;
  }

  if (print) {
    output.textContent = `HTTP ${res.status}\n${JSON.stringify(data, null, 2)}`;
  }

  return data;
}

function setTokenInfo() {
  tokenInfo.textContent = token ? `${token.slice(0, 16)}...` : "No autenticado";
}
