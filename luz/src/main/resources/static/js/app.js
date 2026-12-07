const searchForm = document.querySelector("#search-form");
const serviceInput = document.querySelector("#service-number");
const searchStatus = document.querySelector("#search-status");
const clientResults = document.querySelector("#client-results");
const resultsCount = document.querySelector("#results-count");
const accountState = document.querySelector("#account-state");
const consumptionContent = document.querySelector("#consumption-content");
const consumptionView = document.querySelector("#consumption-view");
const paymentSection = document.querySelector("#payment-section");
const paymentForm = document.querySelector("#payment-form");
const cardInput = document.querySelector("#card-number");
const paymentError = document.querySelector("#payment-error");
const payButton = document.querySelector("#pay-button");
const payButtonLabel = document.querySelector("#pay-button-label");
const receiptView = document.querySelector("#receipt-view");

const currencyFormatter = new Intl.NumberFormat("es-MX", {
  style: "currency",
  currency: "MXN",
});
const numberFormatter = new Intl.NumberFormat("es-MX", {
  maximumFractionDigits: 3,
});

let searchTimer;
let searchSequence = 0;
let searchController;
let consumptionSequence = 0;
let consumptionController;
let selectedClient;
let currentConsumption;
let pendingIdempotencyKey;

function showSearchMessage(message, isError = false) {
  searchStatus.textContent = message;
  searchStatus.classList.toggle("error", isError);
}

function showResultsMessage(message, isError = false) {
  const paragraph = document.createElement("p");
  paragraph.className = `result-message${isError ? " error" : ""}`;
  paragraph.textContent = message;
  clientResults.replaceChildren(paragraph);
  resultsCount.textContent = "";
}

function clearAccount(message = "Elige una coincidencia para ver el detalle de la cuenta.") {
  consumptionSequence += 1;
  if (consumptionController) {
    consumptionController.abort();
    consumptionController = undefined;
  }
  selectedClient = undefined;
  currentConsumption = undefined;
  pendingIdempotencyKey = undefined;
  consumptionContent.hidden = true;
  accountState.hidden = false;
  accountState.classList.remove("error");
  accountState.querySelector("p").textContent = message;
  paymentError.hidden = true;
  cardInput.value = "";
  setPaymentBusy(false);
}

function apiErrorMessage(data, fallback) {
  if (typeof data?.mensaje === "string" && data.mensaje.trim()) {
    return data.mensaje;
  }
  if (typeof data?.message === "string" && data.message.trim()) {
    return data.message;
  }
  return fallback;
}

function maskServiceNumber(numeroServicio) {
  const value = String(numeroServicio ?? "");
  if (value.length <= 4) {
    return value;
  }
  return `${"•".repeat(value.length - 4)}${value.slice(-4)}`;
}

function formatCurrency(value) {
  const amount = Number(value);
  return Number.isFinite(amount) ? currencyFormatter.format(amount) : "No disponible";
}

function formatPeriod(start, end) {
  if (!start || !end) {
    return "No disponible";
  }
  return `${formatDate(start)} – ${formatDate(end)}`;
}

function formatDate(value) {
  const date = new Date(`${value}T00:00:00`);
  return Number.isNaN(date.getTime())
    ? String(value)
    : new Intl.DateTimeFormat("es-MX", { dateStyle: "medium" }).format(date);
}

function setAccountState(message, isError = false) {
  accountState.hidden = false;
  accountState.classList.toggle("error", isError);
  accountState.querySelector("p").textContent = message;
  consumptionContent.hidden = true;
}

function renderClients(clients) {
  const matches = Array.isArray(clients) ? clients.slice(0, 10) : [];
  resultsCount.textContent = matches.length ? `${matches.length} ${matches.length === 1 ? "resultado" : "resultados"}` : "";

  if (matches.length === 0) {
    showResultsMessage("No encontramos servicios con ese número.");
    return;
  }

  const buttons = matches.map((client) => {
    const button = document.createElement("button");
    button.className = "client-option";
    button.type = "button";
    button.setAttribute("aria-pressed", "false");

    const name = document.createElement("span");
    name.className = "client-name";
    name.textContent = client.nombre || "Cliente";

    const number = document.createElement("span");
    number.className = "client-number";
    number.textContent = maskServiceNumber(client.numeroServicio);

    button.append(name, number);
    button.addEventListener("click", () => selectClient(client, button));
    return button;
  });
  clientResults.replaceChildren(...buttons);
}

async function searchClients(numeroServicio, sequence) {
  searchController = new AbortController();
  try {
    const response = await fetch(
      `/api/clientes?numeroServicio=${encodeURIComponent(numeroServicio)}`,
      { signal: searchController.signal, cache: "no-store" },
    );
    if (!response.ok) {
      const data = await response.json().catch(() => undefined);
      throw new Error(apiErrorMessage(data, "No fue posible buscar el servicio. Intenta de nuevo."));
    }

    const clients = await response.json();
    if (sequence !== searchSequence) {
      return;
    }
    renderClients(clients);
    showSearchMessage("");
  } catch (error) {
    if (error.name === "AbortError" || sequence !== searchSequence) {
      return;
    }
    showResultsMessage(error.message || "No fue posible buscar el servicio. Intenta de nuevo.", true);
    showSearchMessage("No se pudo completar la búsqueda.", true);
  } finally {
    if (sequence === searchSequence) {
      searchController = undefined;
    }
  }
}

function handleServiceInput() {
  window.clearTimeout(searchTimer);
  searchSequence += 1;
  if (searchController) {
    searchController.abort();
    searchController = undefined;
  }

  const rawValue = serviceInput.value;
  const numeroServicio = rawValue.replace(/\s+/g, "");
  if (numeroServicio !== rawValue) {
    serviceInput.value = numeroServicio;
  }

  clearAccount();
  clientResults.replaceChildren();
  resultsCount.textContent = "";
  serviceInput.removeAttribute("aria-invalid");

  if (!numeroServicio) {
    showResultsMessage("Las coincidencias aparecerán aquí.");
    showSearchMessage("");
    return;
  }

  if (!/^\d+$/.test(numeroServicio)) {
    serviceInput.setAttribute("aria-invalid", "true");
    showResultsMessage("Usa solo dígitos para buscar el servicio.", true);
    showSearchMessage("El número de servicio solo debe contener dígitos.", true);
    return;
  }

  showResultsMessage("Buscando coincidencias…");
  showSearchMessage("Buscando…");
  const sequence = searchSequence;
  searchTimer = window.setTimeout(() => searchClients(numeroServicio, sequence), 280);
}

async function selectClient(client, selectedButton) {
  selectedClient = client;
  currentConsumption = undefined;
  pendingIdempotencyKey = undefined;
  consumptionSequence += 1;
  const sequence = consumptionSequence;

  if (consumptionController) {
    consumptionController.abort();
  }
  consumptionController = new AbortController();
  for (const button of clientResults.querySelectorAll(".client-option")) {
    button.setAttribute("aria-pressed", String(button === selectedButton));
  }

  cardInput.value = "";
  paymentError.hidden = true;
  accountState.hidden = false;
  accountState.classList.remove("error");
  accountState.querySelector("p").textContent = "Consultando consumo y saldo…";
  consumptionContent.hidden = true;

  try {
    const response = await fetch(
      `/api/clientes/${encodeURIComponent(client.id)}/consumo-vigente`,
      { signal: consumptionController.signal, cache: "no-store" },
    );
    if (!response.ok) {
      const data = await response.json().catch(() => undefined);
      if (sequence !== consumptionSequence) {
        return;
      }
      if (response.status === 404) {
        setAccountState("Este cliente no tiene un consumo o adeudo vigente para consultar.");
        return;
      }
      setAccountState(apiErrorMessage(data, "No fue posible consultar el consumo. Intenta de nuevo."), true);
      return;
    }

    const consumption = await response.json();
    if (sequence !== consumptionSequence) {
      return;
    }
    currentConsumption = consumption;
    showConsumption(client, consumption);
  } catch (error) {
    if (error.name === "AbortError" || sequence !== consumptionSequence) {
      return;
    }
    setAccountState("No fue posible consultar el consumo. Revisa tu conexión e inténtalo de nuevo.", true);
  } finally {
    if (sequence === consumptionSequence) {
      consumptionController = undefined;
    }
  }
}

function showConsumption(client, consumption) {
  accountState.hidden = true;
  consumptionContent.hidden = false;
  consumptionView.hidden = false;
  receiptView.hidden = true;
  document.querySelector("#customer-name").textContent = client.nombre || "Cliente";
  document.querySelector("#detail-service-number").textContent = maskServiceNumber(client.numeroServicio);
  document.querySelector("#detail-period").textContent = formatPeriod(consumption.periodoInicio, consumption.periodoFin);
  document.querySelector("#detail-kwh").textContent = `${numberFormatter.format(Number(consumption.kwh))} kWh`;
  document.querySelector("#detail-original").textContent = formatCurrency(consumption.importeOriginal);
  document.querySelector("#detail-balance").textContent = formatCurrency(consumption.saldoPendiente);

  const status = String(consumption.estado ?? "DESCONOCIDO").toUpperCase();
  const statusBadge = document.querySelector("#account-state-badge");
  statusBadge.textContent = status === "PENDIENTE" ? "PENDIENTE" : status;
  statusBadge.classList.toggle("paid", status !== "PENDIENTE");

  const balance = Number(consumption.saldoPendiente);
  const isPayable = status === "PENDIENTE" && Number.isFinite(balance) && balance > 0;
  paymentSection.hidden = !isPayable;
  if (!isPayable) {
    accountState.hidden = false;
    accountState.classList.remove("error");
    accountState.querySelector("p").textContent = status === "LIQUIDADO"
      ? "Este adeudo ya está liquidado. No necesitas realizar otro pago."
      : "Este adeudo no tiene un saldo pendiente disponible para pagar.";
  }
}

function setPaymentError(message) {
  paymentError.textContent = message;
  paymentError.hidden = false;
  cardInput.setAttribute("aria-invalid", "true");
}

function setPaymentBusy(isBusy) {
  payButton.disabled = isBusy;
  payButtonLabel.textContent = isBusy ? "Procesando…" : "Pagar";
}

function renderReceipt(receipt) {
  consumptionView.hidden = true;
  receiptView.hidden = false;
  paymentSection.hidden = true;
  document.querySelector("#receipt-folio").textContent = receipt.folio;
  document.querySelector("#receipt-debt").textContent = receipt.adeudoId;
  document.querySelector("#receipt-card").textContent = `•••• ${receipt.tarjetaUltimos4}`;
  document.querySelector("#receipt-amount").textContent = formatCurrency(receipt.importe);
  document.querySelector("#receipt-status").textContent = receipt.estado;
}

function isValidReceipt(receipt) {
  return receipt
    && typeof receipt.folio === "string"
    && receipt.folio.trim().length > 0
    && receipt.adeudoId !== null
    && receipt.adeudoId !== undefined
    && typeof receipt.tarjetaUltimos4 === "string"
    && /^\d{4}$/.test(receipt.tarjetaUltimos4)
    && Number.isFinite(Number(receipt.importe))
    && typeof receipt.estado === "string"
    && receipt.estado.trim().length > 0;
}

async function submitPayment(event) {
  event.preventDefault();
  paymentError.hidden = true;
  cardInput.removeAttribute("aria-invalid");

  if (!currentConsumption || !selectedClient) {
    setPaymentError("Selecciona un servicio con saldo pendiente antes de pagar.");
    return;
  }

  const numeroTarjeta = cardInput.value.trim();
  if (!/^\d+$/.test(numeroTarjeta)) {
    setPaymentError("Ingresa un número de tarjeta válido usando solo dígitos.");
    cardInput.focus();
    return;
  }

  if (!pendingIdempotencyKey) {
    pendingIdempotencyKey = crypto.randomUUID();
  }
  setPaymentBusy(true);

  try {
    const response = await fetch("/api/pagos", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        adeudoId: currentConsumption.adeudoId,
        numeroTarjeta,
        importe: Number(currentConsumption.saldoPendiente),
        idempotencyKey: pendingIdempotencyKey,
      }),
    });

    const data = await response.json().catch(() => undefined);
    if (response.status === 200 || response.status === 201) {
      if (!isValidReceipt(data)) {
        setPaymentError("El pago pudo haberse registrado, pero no recibimos un recibo válido. Reintenta con la misma operación para verificarlo.");
        return;
      }
      renderReceipt(data);
      cardInput.value = "";
      pendingIdempotencyKey = undefined;
      return;
    }

    if (response.status === 400) {
      setPaymentError(apiErrorMessage(data, "No se pudo validar la tarjeta o los datos del pago. Revisa la información e inténtalo de nuevo."));
    } else if (response.status === 409) {
      setPaymentError(apiErrorMessage(data, "Este adeudo ya fue pagado o existe un conflicto con el intento. Actualiza el servicio antes de continuar."));
    } else {
      setPaymentError(apiErrorMessage(data, "No fue posible completar el pago. Inténtalo de nuevo."));
    }
  } catch {
    setPaymentError("No fue posible conectar con el servicio de pago. Puedes reintentar; conservaremos la clave de esta operación.");
  } finally {
    setPaymentBusy(false);
  }
}

searchForm.addEventListener("submit", (event) => event.preventDefault());
serviceInput.addEventListener("input", handleServiceInput);
paymentForm.addEventListener("submit", submitPayment);
