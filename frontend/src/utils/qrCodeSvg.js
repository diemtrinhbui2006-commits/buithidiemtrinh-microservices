// Minimal ISO/IEC 18004 Byte-Mode QR Code SVG Data URL Generator (Zero Dependencies)
// Supports Versions 2-L (34 bytes), 4-L (78 bytes), 5-L (106 bytes) — ideal for guest QR URLs.

const GF_EXP = new Uint8Array(512);
const GF_LOG = new Uint8Array(256);
(() => {
  let x = 1;
  for (let i = 0; i < 255; i++) {
    GF_EXP[i] = x;
    GF_LOG[x] = i;
    x <<= 1;
    if (x & 0x100) x ^= 0x11d;
  }
  for (let i = 255; i < 512; i++) GF_EXP[i] = GF_EXP[i - 255];
})();

function gfMul(a, b) {
  if (a === 0 || b === 0) return 0;
  return GF_EXP[GF_LOG[a] + GF_LOG[b]];
}

function rsGenerator(degree) {
  let poly = [1];
  for (let i = 0; i < degree; i++) {
    const next = new Array(poly.length + 1).fill(0);
    const factor = GF_EXP[i];
    for (let j = 0; j < poly.length; j++) {
      next[j] ^= poly[j];
      next[j + 1] ^= gfMul(poly[j], factor);
    }
    poly = next;
  }
  return poly;
}

function rsRemainder(data, ecCount) {
  const gen = rsGenerator(ecCount);
  const res = new Uint8Array(data.length + ecCount);
  res.set(data);
  for (let i = 0; i < data.length; i++) {
    const factor = res[i];
    if (factor !== 0) {
      for (let j = 0; j < gen.length; j++) {
        res[i + j] ^= gfMul(gen[j], factor);
      }
    }
  }
  return Array.from(res.slice(data.length));
}

const VERSIONS = {
  2: { size: 25, dataBytes: 34, ecBytes: 10, align: [6, 18] },
  4: { size: 33, dataBytes: 80, ecBytes: 20, align: [6, 26] },
  5: { size: 37, dataBytes: 108, ecBytes: 26, align: [6, 30] },
};

function placeFinder(grid, reserved, r, c) {
  for (let dr = -1; dr <= 7; dr++) {
    for (let dc = -1; dc <= 7; dc++) {
      const rr = r + dr;
      const cc = c + dc;
      if (rr < 0 || cc < 0 || rr >= grid.length || cc >= grid.length) continue;
      reserved[rr][cc] = true;
      if (dr >= 0 && dr <= 6 && dc >= 0 && dc <= 6) {
        const isBorder = dr === 0 || dr === 6 || dc === 0 || dc === 6;
        const isInner = dr >= 2 && dr <= 4 && dc >= 2 && dc <= 4;
        grid[rr][cc] = isBorder || isInner ? 1 : 0;
      } else {
        grid[rr][cc] = 0;
      }
    }
  }
}

function placeAlignment(grid, reserved, r, c) {
  for (let dr = -2; dr <= 2; dr++) {
    for (let dc = -2; dc <= 2; dc++) {
      const rr = r + dr;
      const cc = c + dc;
      reserved[rr][cc] = true;
      grid[rr][cc] = Math.abs(dr) === 2 || Math.abs(dc) === 2 || (dr === 0 && dc === 0) ? 1 : 0;
    }
  }
}

function formatBits(mask) {
  // Error correction L = 01, mask = 0..7 => 5-bit value
  const data = (0b01 << 3) | mask;
  let bits = data << 10;
  const gen = 0x537;
  for (let i = 14; i >= 10; i--) {
    if ((bits >> i) & 1) bits ^= gen << (i - 10);
  }
  return ((data << 10) | bits) ^ 0x5412;
}

function applyFormat(grid, reserved, fmt) {
  const n = grid.length;
  const coords1 = [
    [8, 0], [8, 1], [8, 2], [8, 3], [8, 4], [8, 5], [8, 7], [8, 8],
    [7, 8], [5, 8], [4, 8], [3, 8], [2, 8], [1, 8], [0, 8],
  ];
  const coords2 = [
    [n - 1, 8], [n - 2, 8], [n - 3, 8], [n - 4, 8], [n - 5, 8], [n - 6, 8], [n - 7, 8],
    [8, n - 8], [8, n - 7], [8, n - 6], [8, n - 5], [8, n - 4], [8, n - 3], [8, n - 2], [8, n - 1],
  ];
  for (let i = 0; i < 15; i++) {
    const bit = (fmt >> (14 - i)) & 1;
    const [r1, c1] = coords1[i];
    const [r2, c2] = coords2[i];
    grid[r1][c1] = bit;
    reserved[r1][c1] = true;
    grid[r2][c2] = bit;
    reserved[r2][c2] = true;
  }
  grid[n - 8][8] = 1;
  reserved[n - 8][8] = true;
}

export function generateQrMatrix(text) {
  const bytes = Array.from(new TextEncoder().encode(String(text || "")));
  const versionKey = bytes.length <= 32 ? 2 : bytes.length <= 78 ? 4 : 5;
  const spec = VERSIONS[versionKey];
  const payload = bytes.slice(0, spec.dataBytes - 2);

  const bits = [];
  const pushBits = (val, len) => {
    for (let i = len - 1; i >= 0; i--) bits.push((val >> i) & 1);
  };
  pushBits(0b0100, 4); // Byte mode
  pushBits(payload.length, 8);
  payload.forEach((b) => pushBits(b, 8));
  for (let i = 0; i < 4 && bits.length < spec.dataBytes * 8; i++) bits.push(0);
  while (bits.length % 8 !== 0) bits.push(0);

  const dataWords = [];
  for (let i = 0; i < bits.length; i += 8) {
    let w = 0;
    for (let b = 0; b < 8; b++) w = (w << 1) | bits[i + b];
    dataWords.push(w);
  }
  const padBytes = [0xec, 0x11];
  let padIdx = 0;
  while (dataWords.length < spec.dataBytes) {
    dataWords.push(padBytes[padIdx % 2]);
    padIdx++;
  }
  const ecWords = rsRemainder(dataWords, spec.ecBytes);
  const allBits = [];
  [...dataWords, ...ecWords].forEach((w) => {
    for (let b = 7; b >= 0; b--) allBits.push((w >> b) & 1);
  });
  for (let r = 0; r < 7; r++) allBits.push(0);

  const n = spec.size;
  const grid = Array.from({ length: n }, () => Array(n).fill(0));
  const reserved = Array.from({ length: n }, () => Array(n).fill(false));

  placeFinder(grid, reserved, 0, 0);
  placeFinder(grid, reserved, 0, n - 7);
  placeFinder(grid, reserved, n - 7, 0);

  for (let i = 8; i < n - 8; i++) {
    reserved[6][i] = true;
    grid[6][i] = i % 2 === 0 ? 1 : 0;
    reserved[i][6] = true;
    grid[i][6] = i % 2 === 0 ? 1 : 0;
  }

  for (const r of spec.align) {
    for (const c of spec.align) {
      if ((r === 6 && c === 6) || (r === 6 && c === n - 7) || (r === n - 7 && c === 6)) continue;
      placeAlignment(grid, reserved, r, c);
    }
  }

  // Reserve format areas before placing data bits
  applyFormat(grid, reserved, formatBits(0));

  let bitIdx = 0;
  let up = true;
  for (let col = n - 1; col > 0; col -= 2) {
    if (col === 6) col--;
    for (let step = 0; step < n; step++) {
      const row = up ? n - 1 - step : step;
      for (const c of [col, col - 1]) {
        if (!reserved[row][c]) {
          const raw = bitIdx < allBits.length ? allBits[bitIdx++] : 0;
          // Mask 0: (row + col) % 2 === 0
          grid[row][c] = (row + c) % 2 === 0 ? raw ^ 1 : raw;
        }
      }
    }
    up = !up;
  }
  return grid;
}

export function generateQrDataUrl(text, pixelSize = 220) {
  const matrix = generateQrMatrix(text);
  const quiet = 2;
  const dim = matrix.length + quiet * 2;
  const rects = [];
  for (let r = 0; r < matrix.length; r++) {
    for (let c = 0; c < matrix.length; c++) {
      if (matrix[r][c] === 1) {
        rects.push(`<rect x="${c + quiet}" y="${r + quiet}" width="1" height="1"/>`);
      }
    }
  }
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${dim} ${dim}" width="${pixelSize}" height="${pixelSize}" shape-rendering="crispEdges"><rect width="100%" height="100%" fill="#ffffff"/><g fill="#0f172a">${rects.join("")}</g></svg>`;
  return `data:image/svg+xml;utf8,${encodeURIComponent(svg)}`;
}
