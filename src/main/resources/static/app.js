const BASE_PATH = "/file-policy";

const MAX_CUSTOM_COUNT = 200;
const MAX_EXTENSION_LENGTH = 20;
const INVALID_CHAR_MESSAGE = "영문, 숫자, .(점), -(하이픈), _(언더스코어)만 사용할 수 있습니다.";
const LEADING_DOT_MESSAGE = "맨 앞에 .(점)을 붙일 수 없습니다.";
const CONSECUTIVE_SEPARATOR_MESSAGE = "'.', '-', '_' 는 연속해서 사용할 수 없습니다.";
const TRAILING_SEPARATOR_MESSAGE = "마지막 글자를 '.', '-', '_' 로 끝낼 수 없습니다.";
const DEFAULT_GUIDE_MESSAGE = "영문, 숫자, '.', '-', '_' 만 입력 가능 · 구분자 연속/끝 불가 · 최대 20자";

const messageEl = document.getElementById("message");
const fixedList = document.getElementById("fixed-list");
const customList = document.getElementById("custom-list");
const customCount = document.getElementById("custom-count");
const customForm = document.getElementById("custom-form");
const customInput = document.getElementById("custom-input");
const customSubmit = document.getElementById("custom-submit");
const inputGuide = document.getElementById("input-guide");
const inputHint = document.getElementById("input-hint");

let knownExtensions = [];

function showInputError(message) {
  inputGuide.textContent = message;
  inputGuide.classList.add("is-alert");
  customInput.classList.add("is-invalid");
  customInput.classList.remove("is-duplicate");
}

function clearInputError() {
  inputGuide.textContent = DEFAULT_GUIDE_MESSAGE;
  inputGuide.classList.remove("is-alert");
  customInput.classList.remove("is-invalid");
}

function findKnownExtension(extension) {
  return knownExtensions.find((item) => item.extension === extension) || null;
}

function clearDuplicateHighlight() {
  document.querySelectorAll(".fixed-item.is-matched, .tag.is-matched").forEach((el) => {
    el.classList.remove("is-matched");
  });
}

function highlightExistingExtension(extension) {
  clearDuplicateHighlight();
  const matched = document.querySelector(`[data-extension="${extension}"]`);
  if (matched) {
    matched.classList.add("is-matched");
  }
}

function clearInputHint() {
  inputHint.textContent = "";
  inputHint.classList.remove("is-visible");
  customInput.classList.remove("is-duplicate");
  clearDuplicateHighlight();
}

function showDuplicateHint(existing) {
  const message = existing.type === "FIXED"
    ? `"${existing.extension}" 은(는) 고정 확장자로 이미 있습니다.`
    : `"${existing.extension}" 은(는) 이미 등록된 커스텀 확장자입니다.`;

  inputHint.textContent = message;
  inputHint.classList.add("is-visible");
  customInput.classList.add("is-duplicate");
  customInput.classList.remove("is-invalid");
  clearInputError();
  highlightExistingExtension(existing.extension);
}

function validateExtensionInput(raw, { requireValue = false } = {}) {
  const trimmed = (raw || "").trim();

  if (!trimmed) {
    return {
      ok: false,
      reason: "empty",
      message: requireValue ? "확장자를 입력해 주세요." : null,
    };
  }

  if (trimmed.startsWith(".")) {
    return { ok: false, reason: "leading-dot", message: LEADING_DOT_MESSAGE };
  }

  const extension = trimmed.toLowerCase();

  if (/[^a-z0-9._-]/.test(extension)) {
    return { ok: false, reason: "invalid-char", message: INVALID_CHAR_MESSAGE };
  }
  if (/[._-]{2,}/.test(extension)) {
    return { ok: false, reason: "consecutive-separator", message: CONSECUTIVE_SEPARATOR_MESSAGE };
  }
  if (/[._-]$/.test(extension)) {
    return { ok: false, reason: "trailing-separator", message: TRAILING_SEPARATOR_MESSAGE };
  }
  if (extension.length > MAX_EXTENSION_LENGTH) {
    return {
      ok: false,
      reason: "length",
      message: `확장자는 최대 ${MAX_EXTENSION_LENGTH}자까지 입력할 수 있습니다.`,
    };
  }
  if (!/^[a-z0-9]+([._-][a-z0-9]+)*$/.test(extension)) {
    return { ok: false, reason: "invalid-char", message: INVALID_CHAR_MESSAGE };
  }

  const customCountValue = knownExtensions.filter((item) => item.type === "CUSTOM").length;
  if (customCountValue >= MAX_CUSTOM_COUNT) {
    return {
      ok: false,
      reason: "max-custom",
      message: `커스텀 확장자는 최대 ${MAX_CUSTOM_COUNT}개까지 등록할 수 있습니다.`,
    };
  }

  const existing = findKnownExtension(extension);
  if (existing) {
    return { ok: false, reason: "duplicate", existing };
  }

  return { ok: true, extension };
}

function refreshInputState() {
  const result = validateExtensionInput(customInput.value);
  customSubmit.disabled = !result.ok;

  if (!customInput.value.trim()) {
    clearInputError();
    clearInputHint();
    return result;
  }

  if (result.ok) {
    clearInputError();
    clearInputHint();
    return result;
  }

  if (result.reason === "duplicate") {
    showDuplicateHint(result.existing);
    return result;
  }

  clearInputHint();
  if (result.message) {
    showInputError(result.message);
  }
  return result;
}

function showMessage(text) {
  messageEl.hidden = false;
  messageEl.className = "message error";
  messageEl.textContent = text;
}

function clearMessage() {
  messageEl.hidden = true;
  messageEl.textContent = "";
}

async function readErrorMessage(response) {
  try {
    const body = await response.json();
    return body.message || "요청을 처리하지 못했습니다.";
  } catch (error) {
    return "요청을 처리하지 못했습니다.";
  }
}

async function loadExtensions() {
  const response = await fetch(`${BASE_PATH}/extensions`);
  if (!response.ok) {
    throw new Error("확장자 목록을 불러오지 못했습니다.");
  }

  knownExtensions = await response.json();
  renderFixed(knownExtensions.filter((item) => item.type === "FIXED"));
  renderCustom(knownExtensions.filter((item) => item.type === "CUSTOM"));
  refreshInputState();
}

function renderFixed(fixed) {
  fixedList.innerHTML = "";
  fixed.forEach((item) => {
    const label = document.createElement("label");
    label.className = "fixed-item";
    label.dataset.extension = item.extension;

    const checkbox = document.createElement("input");
    checkbox.type = "checkbox";
    checkbox.checked = item.blocked;
    checkbox.addEventListener("change", () => updateFixed(item.id, checkbox.checked, checkbox));

    const text = document.createElement("span");
    text.textContent = item.extension;

    label.append(checkbox, text);
    fixedList.appendChild(label);
  });
}

function renderCustom(custom) {
  customCount.textContent = `${custom.length} / ${MAX_CUSTOM_COUNT}`;
  customList.innerHTML = "";

  if (custom.length === 0) {
    const empty = document.createElement("p");
    empty.className = "empty";
    empty.textContent = "등록된 커스텀 확장자가 없습니다.";
    customList.appendChild(empty);
    return;
  }

  custom.forEach((item) => {
    const tag = document.createElement("span");
    tag.className = "tag";
    tag.dataset.extension = item.extension;

    const text = document.createElement("span");
    text.className = "tag-name";
    text.textContent = item.extension;

    const removeButton = document.createElement("button");
    removeButton.type = "button";
    removeButton.className = "tag-remove";
    removeButton.setAttribute("aria-label", `${item.extension} 삭제`);
    removeButton.textContent = "×";
    removeButton.addEventListener("click", () => deleteCustom(item.id));

    tag.append(text, removeButton);
    customList.appendChild(tag);
  });
}

async function updateFixed(id, blocked, checkbox) {
  clearMessage();
  try {
    const response = await fetch(`${BASE_PATH}/extensions/fixed/${id}`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ blocked }),
    });
    if (!response.ok) {
      checkbox.checked = !blocked;
      showMessage(await readErrorMessage(response));
    }
  } catch (error) {
    checkbox.checked = !blocked;
    showMessage("고정 확장자 변경에 실패했습니다.");
  }
}

async function addCustom(extension) {
  clearMessage();
  const response = await fetch(`${BASE_PATH}/extensions/custom`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ extension }),
  });

  if (!response.ok) {
    showInputError(await readErrorMessage(response));
    customSubmit.disabled = true;
    return;
  }

  customInput.value = "";
  clearInputError();
  clearInputHint();
  await loadExtensions();
}

async function deleteCustom(id) {
  clearMessage();
  const response = await fetch(`${BASE_PATH}/extensions/custom/${id}`, { method: "DELETE" });
  if (!response.ok) {
    showMessage(await readErrorMessage(response));
    return;
  }
  await loadExtensions();
}

customInput.addEventListener("input", refreshInputState);

customForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  clearMessage();

  const result = validateExtensionInput(customInput.value, { requireValue: true });
  if (!result.ok) {
    customSubmit.disabled = true;
    if (result.reason === "duplicate") {
      showDuplicateHint(result.existing);
      return;
    }
    clearInputHint();
    showInputError(result.message || INVALID_CHAR_MESSAGE);
    return;
  }

  try {
    await addCustom(result.extension);
  } catch (error) {
    showInputError("커스텀 확장자 추가에 실패했습니다.");
  }
});

customSubmit.disabled = true;

loadExtensions().catch((error) => {
  showMessage(error.message);
});
