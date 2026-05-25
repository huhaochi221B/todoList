// Minimal PNG icon generator - creates simple colored placeholder icons
// Usage: node scripts/generate-icons.js
const fs = require('fs')
const path = require('path')
const zlib = require('zlib')

const ICONS_DIR = path.join(__dirname, '..', 'static', 'icons')
const SIZE = 32

const COLORS = {
  inactive: { r: 139, g: 115, b: 85 },  // #8B7355
  active:   { r: 178, g: 42,  b: 42 }   // #B22A2A
}

// 4-bit grayscale: 0-15 mapped to 0-255
// We'll create simple letter-shaped icons using pixel data

function createSolidPNG(color, alpha) {
  // Raw pixel data: RGBA, row by row
  const rawData = Buffer.alloc((SIZE * 4 + 1) * SIZE) // +1 for filter byte per row
  for (let y = 0; y < SIZE; y++) {
    rawData[y * (SIZE * 4 + 1)] = 0 // filter: none
    for (let x = 0; x < SIZE; x++) {
      const offset = y * (SIZE * 4 + 1) + 1 + x * 4
      rawData[offset]     = color.r
      rawData[offset + 1] = color.g
      rawData[offset + 2] = color.b
      rawData[offset + 3] = alpha
    }
  }
  return buildPNG(rawData)
}

function createCircleIcon(color) {
  const cx = SIZE / 2, cy = SIZE / 2, r = SIZE / 2 - 4, r2 = r * r
  const rawData = Buffer.alloc((SIZE * 4 + 1) * SIZE)
  for (let y = 0; y < SIZE; y++) {
    rawData[y * (SIZE * 4 + 1)] = 0 // filter: none
    for (let x = 0; x < SIZE; x++) {
      const offset = y * (SIZE * 4 + 1) + 1 + x * 4
      const dx = x - cx, dy = y - cy
      const dist2 = dx * dx + dy * dy
      if (dist2 <= r2) {
        // Edge anti-aliasing
        const dist = Math.sqrt(dist2)
        let alpha = 255
        if (dist > r - 1.5) {
          alpha = Math.max(0, Math.round(255 * (r - dist + 0.5)))
        }
        rawData[offset]     = color.r
        rawData[offset + 1] = color.g
        rawData[offset + 2] = color.b
        rawData[offset + 3] = alpha
      } else {
        rawData[offset]     = 0
        rawData[offset + 1] = 0
        rawData[offset + 2] = 0
        rawData[offset + 3] = 0
      }
    }
  }
  return buildPNG(rawData)
}

function buildPNG(rawData) {
  const deflated = zlib.deflateSync(rawData)

  function crc32(buf) {
    let c = 0xFFFFFFFF
    const table = new Int32Array(256)
    for (let n = 0; n < 256; n++) {
      let cc = n
      for (let k = 0; k < 8; k++) cc = (cc & 1) ? (0xEDB88320 ^ (cc >>> 1)) : (cc >>> 1)
      table[n] = cc
    }
    for (let i = 0; i < buf.length; i++) c = table[(c ^ buf[i]) & 0xFF] ^ (c >>> 8)
    return (c ^ 0xFFFFFFFF) >>> 0
  }

  function chunk(type, data) {
    const typeAndData = Buffer.concat([Buffer.from(type, 'ascii'), data])
    const len = Buffer.alloc(4)
    len.writeUInt32BE(data.length, 0)
    const crcBuf = Buffer.alloc(4)
    crcBuf.writeUInt32BE(crc32(typeAndData), 0)
    return Buffer.concat([len, typeAndData, crcBuf])
  }

  // IHDR
  const ihdr = Buffer.alloc(13)
  ihdr.writeUInt32BE(SIZE, 0)  // width
  ihdr.writeUInt32BE(SIZE, 4)  // height
  ihdr[8] = 8                    // bit depth
  ihdr[9] = 6                    // color type: RGBA
  ihdr[10] = 0                   // compression
  ihdr[11] = 0                   // filter
  ihdr[12] = 0                   // interlace

  const signature = Buffer.from([137, 80, 78, 71, 13, 10, 26, 10])
  return Buffer.concat([
    signature,
    chunk('IHDR', ihdr),
    chunk('IDAT', deflated),
    chunk('IEND', Buffer.alloc(0))
  ])
}

// Generate icons for each tab
const tabs = ['task', 'plan', 'reminder', 'profile']

if (!fs.existsSync(ICONS_DIR)) {
  fs.mkdirSync(ICONS_DIR, { recursive: true })
}

for (const tab of tabs) {
  const inactive = createCircleIcon(COLORS.inactive)
  const active   = createCircleIcon(COLORS.active)
  fs.writeFileSync(path.join(ICONS_DIR, `tab-${tab}.png`), inactive)
  fs.writeFileSync(path.join(ICONS_DIR, `tab-${tab}-active.png`), active)
  console.log(`Created tab-${tab}.png and tab-${tab}-active.png`)
}

console.log('Done! Generated 8 placeholder tab bar icons.')
