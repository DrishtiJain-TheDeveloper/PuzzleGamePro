// ===== IMAGE MANIFEST =====
const IMAGES = {
  easy: [
    'images/easy/captain-america-jane-foster.png',
    'images/easy/easy.jpg',
    'images/easy/marvel.png',
    'images/easy/pokemon.png'
  ],
  medium: [
    'images/medium/medium.jpg',
    'images/medium/medium02.jpg'
  ],
  hard: [
    'images/hard/difficult.jpg',
    'images/hard/difficult2.jpg'
  ]
};

const GRID_SIZE = { easy: 3, medium: 4, hard: 5 };

// ===== STATE =====
let pieces = [];
let gridSize = 3;
let timerInterval = null;
let seconds = 0;
let moves = 0;
let gameWon = false;
let selectedIndex = null;
let dragSrcIndex = null;
let currentImageSrc = '';

// ===== DOM REFS =====
const board        = document.getElementById('board');
const timerDisplay = document.getElementById('timerDisplay');
const movesDisplay = document.getElementById('movesDisplay');
const progressFill = document.getElementById('progressFill');
const diffSelect   = document.getElementById('difficultySelect');
const imageSelect  = document.getElementById('imageSelect');
const previewModal = document.getElementById('previewModal');
const winModal     = document.getElementById('winModal');
const previewImg   = document.getElementById('previewImg');
const winStats     = document.getElementById('winStats');
const confettiBox  = document.getElementById('confetti');

// ===== INIT =====
populateImages();
diffSelect.addEventListener('change', populateImages);
document.getElementById('startBtn').addEventListener('click', startGame);
document.getElementById('themeBtn').addEventListener('click', () => document.body.classList.toggle('light'));
document.getElementById('menuBtn').addEventListener('click', goToMenu);
document.getElementById('previewBtn').addEventListener('click', showPreview);
document.getElementById('shuffleBtn').addEventListener('click', shufflePieces);
document.getElementById('resetBtn').addEventListener('click', startGame);
document.getElementById('closePreview').addEventListener('click', () => previewModal.classList.add('hidden'));
document.getElementById('playAgainBtn').addEventListener('click', () => { winModal.classList.add('hidden'); startGame(); });
document.getElementById('menuFromWin').addEventListener('click', () => { winModal.classList.add('hidden'); goToMenu(); });
previewModal.addEventListener('click', e => { if (e.target === previewModal) previewModal.classList.add('hidden'); });

function populateImages() {
  const diff = diffSelect.value;
  imageSelect.innerHTML = '';
  IMAGES[diff].forEach(src => {
    const opt = document.createElement('option');
    opt.value = src;
    opt.textContent = src.split('/').pop();
    imageSelect.appendChild(opt);
  });
}

// ===== NAVIGATION =====
function showScreen(id) {
  document.querySelectorAll('.screen').forEach(s => s.classList.remove('active'));
  document.getElementById(id).classList.add('active');
}

function goToMenu() {
  stopTimer();
  showScreen('landing');
}

// ===== GAME SETUP =====
function startGame() {
  gridSize = GRID_SIZE[diffSelect.value];
  currentImageSrc = imageSelect.value;
  gameWon = false;
  moves = 0;
  selectedIndex = null;
  updateMoves();
  showScreen('game');
  buildPieces();
}

function buildPieces() {
  const total = gridSize * gridSize;
  // Each piece knows its correct row/col in the grid
  const ordered = [];
  for (let i = 0; i < total; i++) {
    ordered.push({ id: i, row: Math.floor(i / gridSize), col: i % gridSize });
  }
  // Shuffle
  pieces = ordered.sort(() => Math.random() - 0.5);
  renderBoard();
  startTimer();
  updateProgress();
}

// ===== RENDER =====
// We use a single full image per piece, clipped via object-fit + object-position
// This avoids canvas/CORS entirely
function renderBoard() {
  board.innerHTML = '';
  board.style.gridTemplateColumns = `repeat(${gridSize}, 1fr)`;

  pieces.forEach((piece, idx) => {
    const cell = document.createElement('div');
    cell.className = 'piece' + (idx === piece.id ? ' correct' : '');
    cell.dataset.index = idx;

    // Full image, positioned to show only the correct slice
    const img = document.createElement('img');
    img.src = currentImageSrc;
    img.draggable = false;
    img.alt = '';
    // Scale the image to gridSize x gridSize and shift to show the right tile
    img.style.width  = (gridSize * 100) + '%';
    img.style.height = (gridSize * 100) + '%';
    img.style.marginLeft = -(piece.col * 100) + '%';
    img.style.marginTop  = -(piece.row * 100) + '%';
    img.style.display = 'block';
    img.style.pointerEvents = 'none';

    cell.appendChild(img);

    // Click to swap
    cell.addEventListener('click', () => handleClick(idx));

    // Drag & drop
    cell.setAttribute('draggable', true);
    cell.addEventListener('dragstart', e => {
      dragSrcIndex = idx;
      cell.classList.add('dragging');
      e.dataTransfer.effectAllowed = 'move';
    });
    cell.addEventListener('dragend', () => cell.classList.remove('dragging'));
    cell.addEventListener('dragover', e => { e.preventDefault(); cell.classList.add('drag-over'); });
    cell.addEventListener('dragleave', () => cell.classList.remove('drag-over'));
    cell.addEventListener('drop', e => {
      e.preventDefault();
      cell.classList.remove('drag-over');
      swapPieces(dragSrcIndex, idx);
    });

    // Touch
    cell.addEventListener('touchstart', onTouchStart, { passive: true });
    cell.addEventListener('touchend', onTouchEnd, { passive: true });

    board.appendChild(cell);
  });
}

// ===== INTERACTION =====
function handleClick(idx) {
  if (gameWon) return;
  if (selectedIndex === null) {
    selectedIndex = idx;
    board.children[idx].classList.add('selected');
  } else {
    board.children[selectedIndex].classList.remove('selected');
    if (selectedIndex !== idx) swapPieces(selectedIndex, idx);
    selectedIndex = null;
  }
}

function swapPieces(a, b) {
  if (a === b || a == null || b == null) return;
  [pieces[a], pieces[b]] = [pieces[b], pieces[a]];
  moves++;
  updateMoves();
  playTick();
  renderBoard();
  updateProgress();
  checkWin();
}

function shufflePieces() {
  pieces.sort(() => Math.random() - 0.5);
  selectedIndex = null;
  moves = 0;
  updateMoves();
  renderBoard();
  updateProgress();
}

// ===== TOUCH =====
let touchSrcIndex = null;
function onTouchStart(e) {
  touchSrcIndex = parseInt(e.currentTarget.dataset.index);
}
function onTouchEnd(e) {
  const touch = e.changedTouches[0];
  const target = document.elementFromPoint(touch.clientX, touch.clientY)?.closest('.piece');
  if (target) {
    const targetIdx = parseInt(target.dataset.index);
    if (touchSrcIndex !== null && touchSrcIndex !== targetIdx) swapPieces(touchSrcIndex, targetIdx);
  }
  touchSrcIndex = null;
}

// ===== WIN CHECK =====
function checkWin() {
  if (pieces.every((p, i) => p.id === i) && !gameWon) {
    gameWon = true;
    stopTimer();
    setTimeout(showWin, 400);
  }
}

function showWin() {
  winStats.textContent = `Solved in ${seconds}s with ${moves} moves`;
  spawnConfetti();
  winModal.classList.remove('hidden');
  playWinSound();
}

// ===== PROGRESS =====
function updateProgress() {
  const correct = pieces.filter((p, i) => p.id === i).length;
  progressFill.style.width = (correct / pieces.length * 100) + '%';
}

// ===== TIMER =====
function startTimer() {
  stopTimer();
  seconds = 0;
  timerDisplay.textContent = '⏱ 0s';
  timerInterval = setInterval(() => {
    seconds++;
    timerDisplay.textContent = `⏱ ${seconds}s`;
  }, 1000);
}
function stopTimer() { clearInterval(timerInterval); timerInterval = null; }
function updateMoves() { movesDisplay.textContent = `🔢 ${moves} moves`; }

// ===== PREVIEW =====
function showPreview() {
  previewImg.src = currentImageSrc;
  previewModal.classList.remove('hidden');
}

// ===== CONFETTI =====
function spawnConfetti() {
  confettiBox.innerHTML = '';
  const colors = ['#a855f7','#ec4899','#f97316','#3b82f6','#10b981','#fbbf24'];
  for (let i = 0; i < 60; i++) {
    const el = document.createElement('div');
    el.className = 'confetti-piece';
    el.style.cssText = `
      left:${Math.random()*100}%;
      background:${colors[i % colors.length]};
      animation-duration:${1.5 + Math.random()*2}s;
      animation-delay:${Math.random()*0.8}s;
      width:${6 + Math.random()*8}px;
      height:${6 + Math.random()*8}px;
    `;
    confettiBox.appendChild(el);
  }
}

// ===== AUDIO =====
let audioCtx = null;
function getAudio() {
  if (!audioCtx) audioCtx = new AudioContext();
  return audioCtx;
}
// Unlock on first click
document.addEventListener('click', () => { try { getAudio().resume(); } catch(e){} }, { once: true });

function playTick() {
  try {
    const ctx = getAudio();
    const osc = ctx.createOscillator();
    const g = ctx.createGain();
    osc.connect(g); g.connect(ctx.destination);
    osc.frequency.value = 660; osc.type = 'sine';
    g.gain.setValueAtTime(0.2, ctx.currentTime);
    g.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + 0.1);
    osc.start(); osc.stop(ctx.currentTime + 0.1);
  } catch(e) {}
}

function playWinSound() {
  try {
    const ctx = getAudio();
    ctx.resume().then(() => {
      [523, 659, 784, 1047].forEach((freq, i) => {
        const osc = ctx.createOscillator();
        const g = ctx.createGain();
        osc.connect(g); g.connect(ctx.destination);
        osc.frequency.value = freq; osc.type = 'sine';
        const t = ctx.currentTime + i * 0.18;
        g.gain.setValueAtTime(0.4, t);
        g.gain.exponentialRampToValueAtTime(0.001, t + 0.5);
        osc.start(t); osc.stop(t + 0.5);
      });
    });
  } catch(e) {}
}
