// frontend/script.js
// Self-contained: computes all counts client-side so it works without any backend or file upload.

// --- DOM Elements ---
const textInput = document.getElementById('text-input');

const statElements = {
  wordCount: document.getElementById('word-count'),
  charCount: document.getElementById('char-count'),
  spaceCount: document.getElementById('space-count'),
  pageCount: document.getElementById('page-count'),
  sentenceCount: document.getElementById('sentence-count'),
  paragraphCount: document.getElementById('paragraph-count'),
};

const sentenceCard = document.getElementById('sentence-card');
const paragraphCard = document.getElementById('paragraph-card');

// Make sure sentence/paragraph cards are visible (we compute them client-side now)
if (sentenceCard) sentenceCard.style.display = '';
if (paragraphCard) paragraphCard.style.display = '';

// --- Helpers ---
function safeParseIntFromText(txt) {
  // Extract digits from text and parse; fallback to 0
  const digits = String(txt).replace(/[^\d-]/g, '');
  const v = parseInt(digits, 10);
  return Number.isFinite(v) ? v : 0;
}

function animateCount(element, targetValue) {
  if (!element) return;
  const startValue = safeParseIntFromText(element.textContent) || 0;
  if (startValue === targetValue) {
    element.textContent = String(targetValue);
    return;
  }

  const duration = 300; // ms
  let startTime = null;

  const step = (currentTime) => {
    if (startTime === null) startTime = currentTime;
    const elapsed = currentTime - startTime;
    const progress = Math.min(elapsed / duration, 1);
    const current = Math.floor(progress * (targetValue - startValue) + startValue);
    element.textContent = String(current);
    if (progress < 1) {
      requestAnimationFrame(step);
    } else {
      element.textContent = String(targetValue);
    }
  };

  requestAnimationFrame(step);
}

// Word splitting helper
function countWords(text) {
  if (!text) return 0;
  const words = text.trim().split(/\s+/).filter(Boolean);
  return words.length;
}

// Sentence counting (client-side heuristic)
// Splits on ., ?, ! sequences and filters empty pieces.
function countSentences(text) {
  if (!text) return 0;
  const trimmed = text.trim();
  if (trimmed === '') return 0;
  const parts = trimmed.split(/[.?!]+/).map(s => s.trim()).filter(Boolean);
  return parts.length;
}

// Paragraph counting: split on blank lines (one-or-more blank lines).
// Fallback: count non-empty lines or treat entire text as 1 paragraph.
function countParagraphs(text) {
  if (!text) return 0;
  const trimmed = text.trim();
  if (trimmed === '') return 0;

  // Split on one or more blank lines (supports CRLF and LF)
  const blocks = text.split(/\r?\n\s*\r?\n+/).map(b => b.trim()).filter(Boolean);
  if (blocks.length > 0) return blocks.length;

  // fallback: count non-empty lines
  const lines = text.split(/\r?\n/).map(l => l.trim()).filter(Boolean);
  if (lines.length > 0) return lines.length;

  // final fallback: single paragraph
  return 1;
}

// Character count is simple: length of string
function countCharacters(text) {
  return text.length;
}

// Space count: count whitespace characters (spaces, tabs, newlines) — change to / /g if only real spaces wanted
function countSpaces(text) {
  const matches = text.match(/\s/g);
  return matches ? matches.length : 0;
}

function countPages(wordCount, wordsPerPage = 250) {
  return wordCount > 0 ? Math.ceil(wordCount / wordsPerPage) : 0;
}

// --- Main updater ---
function updateClientSideStats(text) {
  const wordCount = countWords(text);
  const charCount = countCharacters(text);
  const spaceCount = countSpaces(text);
  const pageCount = countPages(wordCount);
  const sentenceCount = countSentences(text);
  const paragraphCount = countParagraphs(text);

  animateCount(statElements.wordCount, wordCount);
  animateCount(statElements.charCount, charCount);
  animateCount(statElements.spaceCount, spaceCount);
  animateCount(statElements.pageCount, pageCount);
  animateCount(statElements.sentenceCount, sentenceCount);
  animateCount(statElements.paragraphCount, paragraphCount);
}

// --- Event listeners ---
textInput.addEventListener('input', (e) => {
  updateClientSideStats(e.target.value);
});

// Initialize on load (if textarea has pre-filled text)
document.addEventListener('DOMContentLoaded', () => {
  updateClientSideStats(textInput.value || '');
});
// Handle .txt file upload
const fileUpload = document.getElementById("file-upload");

fileUpload.addEventListener("change", (event) => {
    const file = event.target.files[0];
    if (file && file.name.endsWith(".txt")) {
        const reader = new FileReader();
        reader.onload = (e) => {
            textInput.value = e.target.result;
            // Trigger manual update immediately
            updateStats(); 
        };
        reader.readAsText(file);
    } else {
        alert("Please upload a valid .txt file");
    }
});
