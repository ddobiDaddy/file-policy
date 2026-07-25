const BASE_PATH = "/file-policy";
const BYTES_PER_KB = 1024;
const BYTES_PER_MB = BYTES_PER_KB * 1024;

const dropzone = document.getElementById("dropzone");
const fileInput = document.getElementById("file-input");
const browseButton = document.getElementById("browse-button");
const selectedFile = document.getElementById("selected-file");
const selectedName = document.getElementById("selected-name");
const selectedMeta = document.getElementById("selected-meta");
const uploadButton = document.getElementById("upload-button");
const clearButton = document.getElementById("clear-button");
const resultEl = document.getElementById("result");
const downloadPanel = document.getElementById("download-panel");
const downloadName = document.getElementById("download-name");
const downloadLink = document.getElementById("download-link");

let currentFile = null;

function formatBytes(bytes) {
  if (bytes < BYTES_PER_KB) {
    return `${bytes} B`;
  }
  if (bytes < BYTES_PER_MB) {
    return `${(bytes / BYTES_PER_KB).toFixed(1)} KB`;
  }
  return `${(bytes / BYTES_PER_MB).toFixed(1)} MB`;
}

function showResult(message, type) {
  resultEl.className = `result is-visible is-${type}`;
  resultEl.textContent = message;
}

function clearResult() {
  resultEl.className = "result";
  resultEl.textContent = "";
}

function hideDownloadPanel() {
  downloadPanel.classList.remove("is-visible");
  downloadName.textContent = "";
  downloadLink.removeAttribute("href");
}

function showDownloadPanel(uploaded) {
  downloadName.textContent = uploaded.originalFilename;
  downloadLink.href = `${BASE_PATH}/uploads/${uploaded.id}/download`;
  downloadLink.setAttribute("download", uploaded.originalFilename);
  downloadPanel.classList.add("is-visible");
}

function setSelectedFile(file) {
  currentFile = file;

  if (!file) {
    selectedFile.classList.remove("is-visible");
    selectedName.textContent = "";
    selectedMeta.textContent = "";
    uploadButton.disabled = true;
    fileInput.value = "";
    return;
  }

  hideDownloadPanel();
  selectedFile.classList.add("is-visible");
  selectedName.textContent = file.name;
  selectedMeta.textContent = formatBytes(file.size);
  uploadButton.disabled = false;
  clearResult();
}

async function readErrorMessage(response) {
  try {
    const body = await response.json();
    return body.message || "업로드에 실패했습니다.";
  } catch (error) {
    return "업로드에 실패했습니다.";
  }
}

async function uploadFile() {
  if (!currentFile) {
    showResult("업로드할 파일을 선택해 주세요.", "error");
    return;
  }

  uploadButton.disabled = true;
  clearResult();
  hideDownloadPanel();

  const formData = new FormData();
  formData.append("file", currentFile);

  try {
    const response = await fetch(`${BASE_PATH}/uploads`, {
      method: "POST",
      body: formData,
    });

    if (!response.ok) {
      showResult(await readErrorMessage(response), "error");
      uploadButton.disabled = false;
      return;
    }

    const saved = await response.json();
    setSelectedFile(null);
    showResult(`업로드 성공: ${saved.originalFilename}`, "success");
    showDownloadPanel(saved);
  } catch (error) {
    showResult("업로드 중 오류가 발생했습니다.", "error");
    uploadButton.disabled = false;
  }
}

browseButton.addEventListener("click", (event) => {
  event.stopPropagation();
  fileInput.click();
});

dropzone.addEventListener("click", () => {
  fileInput.click();
});

dropzone.addEventListener("keydown", (event) => {
  if (event.key === "Enter" || event.key === " ") {
    event.preventDefault();
    fileInput.click();
  }
});

fileInput.addEventListener("change", () => {
  const file = fileInput.files && fileInput.files[0];
  setSelectedFile(file || null);
});

["dragenter", "dragover"].forEach((eventName) => {
  dropzone.addEventListener(eventName, (event) => {
    event.preventDefault();
    dropzone.classList.add("is-dragover");
  });
});

["dragleave", "drop"].forEach((eventName) => {
  dropzone.addEventListener(eventName, (event) => {
    event.preventDefault();
    dropzone.classList.remove("is-dragover");
  });
});

dropzone.addEventListener("drop", (event) => {
  const file = event.dataTransfer.files && event.dataTransfer.files[0];
  setSelectedFile(file || null);
});

uploadButton.addEventListener("click", () => {
  uploadFile();
});

clearButton.addEventListener("click", () => {
  setSelectedFile(null);
  clearResult();
  hideDownloadPanel();
});
