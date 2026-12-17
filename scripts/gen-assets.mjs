/**
 * 生成系统演示用的本地 SVG 视觉素材（产品封面、轮播图、资讯配图、溯源图、头像等）。
 * 运行：node scripts/gen-assets.mjs
 * 输出：frontend/public/assets/**
 * 说明：所有素材均为本地静态 SVG，不依赖任何外网图片，离线环境也能正常展示。
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const assetRoot = path.join(root, 'frontend', 'public', 'assets');
const FONT = "'Microsoft YaHei','PingFang SC','Noto Sans SC','Helvetica Neue',Arial,sans-serif";

const esc = (s) => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
const write = (rel, svg) => {
  const file = path.join(assetRoot, rel);
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(file, svg.trim() + '\n', 'utf8');
};

function svgDoc(w, h, inner) {
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}" viewBox="0 0 ${w} ${h}" font-family="${FONT}">${inner}</svg>`;
}

function shadeGradient(y1, y2) {
  return `<linearGradient id="shade" x1="0" y1="${y1}" x2="0" y2="${y2}" gradientUnits="userSpaceOnUse"><stop offset="0" stop-color="#000" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity=".46"/></linearGradient>`;
}

/* ============================ 插画：主体图形 ============================ */
function motif(kind) {
  switch (kind) {
    case 'orange':
      return `
        <circle cx="-88" cy="30" r="96" fill="#FFB84D"/>
        <circle cx="70" cy="74" r="108" fill="#FF9A1F"/>
        <circle cx="62" cy="-58" r="82" fill="#FFC15E"/>
        <path d="M46 -124 C76 -166 126 -172 150 -140 C120 -112 78 -108 46 -124Z" fill="#2E8B57"/>
        <path d="M92 -150 C102 -186 126 -200 154 -200" stroke="#2E8B57" stroke-width="12" fill="none" stroke-linecap="round"/>
        <circle cx="-112" cy="-8" r="20" fill="#FFE5B4" opacity=".65"/>
        <circle cx="46" cy="42" r="18" fill="#FFE5B4" opacity=".55"/>
        <circle cx="85" cy="-80" r="15" fill="#FFE5B4" opacity=".55"/>
        <g fill="#D97706" opacity=".45"><circle cx="-58" cy="72" r="4"/><circle cx="-30" cy="94" r="3"/><circle cx="158" cy="122" r="4"/><circle cx="115" cy="152" r="3"/></g>`;
    case 'kiwi': {
      let seeds = '';
      for (let i = 0; i < 16; i++) {
        seeds += `<ellipse cx="0" cy="-48" rx="5" ry="11" fill="#2F3B1A" transform="rotate(${i * 22.5})"/>`;
      }
      return `
        <ellipse cx="-14" cy="30" rx="150" ry="122" fill="#A87445"/>
        <ellipse cx="-14" cy="30" rx="128" ry="104" fill="#C28A55"/>
        <circle cx="20" cy="22" r="122" fill="#8CA83D"/>
        <circle cx="20" cy="22" r="106" fill="#A9C95A"/>
        <circle cx="20" cy="22" r="78" fill="#CDE08E"/>
        <circle cx="20" cy="22" r="32" fill="#F4F7DC"/>
        <g transform="translate(20 22)">${seeds}</g>
        <path d="M-86 -102 C-50 -152 24 -156 62 -120 C24 -94 -38 -86 -86 -102Z" fill="#3F8F4F"/>`;
    }
    case 'plum': {
      let out = '';
      const balls = [[-70, 20, 78, '#8D5A9E'], [40, -42, 74, '#9BC15B'], [80, 58, 70, '#7A4A8F'], [-10, 86, 62, '#B3D16B'], [-2, 10, 66, '#6B3F7F']];
      for (const [x, y, r, c] of balls) out += `<circle cx="${x}" cy="${y}" r="${r}" fill="${c}"/>`;
      out += `<circle cx="-88" cy="-6" r="16" fill="#fff" opacity=".25"/><circle cx="28" cy="-62" r="12" fill="#fff" opacity=".22"/>
        <path d="M20 -106 C48 -150 100 -152 124 -122 C94 -98 52 -94 20 -106Z" fill="#2E7D4F"/>
        <path d="M-24 -16 C-4 -38 26 -42 44 -28" stroke="#7B4B8D" stroke-width="5" fill="none" opacity=".55"/>`;
      return out;
    }
    case 'strawberry': {
      let seeds = '';
      for (let i = 0; i < 14; i++) {
        const x = -74 + (i % 5) * 36 + (i > 9 ? 18 : 0);
        const y = -20 + Math.floor(i / 5) * 44;
        seeds += `<ellipse cx="${x}" cy="${y}" rx="4" ry="7" fill="#FFE08A" transform="rotate(20 ${x} ${y})"/>`;
      }
      return `
        <path d="M0 -96 C-118 -158 -192 -42 -120 38 C-70 98 -26 150 0 170 C26 150 70 98 120 38 C192 -42 118 -158 0 -96Z" fill="#E63E52"/>
        <path d="M-98 -6 C-134 34 -94 86 -60 104" stroke="#FF7A88" stroke-width="14" fill="none" opacity=".65" stroke-linecap="round"/>
        ${seeds}
        <g fill="#3E9B5F">
          <path d="M0 -92 C-40 -150 -96 -128 -86 -88 C-52 -84 -22 -84 0 -92Z"/>
          <path d="M0 -92 C40 -150 96 -128 86 -88 C52 -84 22 -84 0 -92Z"/>
          <path d="M0 -92 C-34 -130 -10 -164 8 -164 C18 -136 16 -108 0 -92Z"/>
          <path d="M-6 -96 C-4 -64 -4 -64 -6 -40" stroke="#2F7D4F" stroke-width="10" fill="none" stroke-linecap="round"/>
        </g>`;
    }
    case 'fish':
      return `
        <path d="M-120 0 C-60 -78 70 -82 130 -10 C90 62 -40 82 -120 0Z" fill="#E2F6FF"/>
        <path d="M-112 0 L-205 -74 L-185 0 L-205 74Z" fill="#9FDBEF"/>
        <path d="M-10 -58 Q40 -105 80 -88 Q50 -60 40 -49Z" fill="#8FD3E8"/>
        <circle cx="72" cy="-16" r="12" fill="#1F3B4D"/><circle cx="76" cy="-20" r="4" fill="#fff"/>
        <path d="M90 25 Q105 30 118 22" stroke="#7FB9CC" stroke-width="5" fill="none" stroke-linecap="round"/>
        <g stroke="#9DD4E6" stroke-width="5" fill="none" opacity=".8">
          <path d="M-40 -34 Q-15 0 -40 34"/><path d="M0 -46 Q28 0 0 46"/><path d="M40 -44 Q66 0 40 44"/>
        </g>
        <circle cx="182" cy="-104" r="14" fill="#fff" opacity=".5"/><circle cx="206" cy="-62" r="8" fill="#fff" opacity=".5"/>
        <circle cx="160" cy="-142" r="6" fill="#fff" opacity=".4"/>`;
    case 'shrimp':
      return `
        <path d="M-112 68 C-156 -36 -64 -126 52 -104 C144 -84 164 24 102 90 C60 136 -12 146 -74 116" stroke="#FF8A5C" stroke-width="46" fill="none" stroke-linecap="round"/>
        <path d="M-112 68 C-156 -36 -64 -126 52 -104 C144 -84 164 24 102 90 C60 136 -12 146 -74 116" stroke="#FF6B3D" stroke-width="24" fill="none" stroke-linecap="round" opacity=".65"/>
        <path d="M-96 30 L-128 12 M-96 -14 L-134 -36 M-62 -66 L-88 -100 M-8 -100 L-16 -142 M58 -100 L78 -138" stroke="#FFC29F" stroke-width="8" opacity=".65" stroke-linecap="round"/>
        <path d="M-84 112 C-36 146 34 146 78 118" stroke="#FFB08A" stroke-width="8" fill="none" opacity=".7" stroke-linecap="round"/>
        <circle cx="-114" cy="56" r="12" fill="#2D1B12"/><circle cx="-118" cy="52" r="4" fill="#fff"/>
        <path d="M-126 40 C-180 10 -186 -30 -160 -66 M-118 28 C-160 -10 -160 -52 -130 -80" stroke="#FFC29F" stroke-width="6" fill="none" stroke-linecap="round"/>
        <path d="M92 66 L142 96 L118 112 L154 140 L108 128 Z" fill="#FF9A6B"/>`;
    case 'silverfish': {
      const fish = (x, y, r, s) => `<g transform="translate(${x} ${y}) rotate(${r}) scale(${s})">
        <path d="M-50 0 C-25 -24 26 -24 46 0 C26 24 -25 24 -50 0Z" fill="#F4FCFF"/>
        <path d="M-46 0 L-76 -18 L-68 0 L-76 18Z" fill="#CFEFFA"/>
        <circle cx="28" cy="-4" r="3.5" fill="#2C5D70"/></g>`;
      return `<circle cx="0" cy="0" r="150" fill="#fff" opacity=".1"/>
        ${fish(-80, -66, -18, 1.3)}${fish(66, -90, 12, 1)}${fish(-30, 10, 8, 1.5)}${fish(80, 30, -22, 1.2)}${fish(-82, 86, -10, 1)}${fish(20, 112, -16, 1.15)}${fish(140, 108, 10, .8)}
        <g fill="#fff" opacity=".4"><circle cx="-140" cy="-120" r="8"/><circle cx="150" cy="-30" r="7"/><circle cx="150" cy="150" r="6"/></g>`;
    }
    case 'rice': {
      let stalks = '';
      for (const a of [-28, -14, 0, 14, 28]) {
        stalks += `<g transform="rotate(${a} 0 120)">`;
        stalks += `<path d="M0 120 C-10 50 8 -50 0 -170" stroke="#F2CF6B" stroke-width="8" fill="none" stroke-linecap="round"/>`;
        for (let i = 0; i < 9; i++) {
          const y = -150 + i * 22;
          const off = i % 2 === 0 ? -16 : 16;
          stalks += `<ellipse cx="${off}" cy="${y}" rx="10" ry="18" fill="${i % 2 === 0 ? '#FFE69A' : '#FFD766'}" transform="rotate(${i % 2 === 0 ? -24 : 24} ${off} ${y})"/>`;
        }
        stalks += `<path d="M0 60 C-40 20 -70 20 -92 34 C-56 54 -28 64 0 60Z" fill="#7FBF6A"/>`;
        stalks += '</g>';
      }
      return `<g>${stalks}</g><ellipse cx="0" cy="136" rx="150" ry="26" fill="#000" opacity=".12"/>`;
    }
    case 'tea':
      return `
        <g transform="rotate(-46)">
          <path d="M0 112 C-116 22 -92 -102 18 -132 C110 -62 82 52 0 112Z" fill="#2F7D4F"/>
          <path d="M0 112 C-4 32 4 -32 18 -132" stroke="#CFEAC2" stroke-width="6" fill="none"/>
          <path d="M4 42 L-42 -20 M8 -2 L44 -54 M12 -46 L40 -88" stroke="#CFEAC2" stroke-width="4" fill="none" opacity=".8"/>
        </g>
        <g transform="rotate(6) translate(20 6)">
          <path d="M0 112 C-116 22 -92 -102 18 -132 C110 -62 82 52 0 112Z" fill="#4FA564"/>
          <path d="M0 112 C-4 32 4 -32 18 -132" stroke="#DDF2CC" stroke-width="6" fill="none"/>
          <path d="M4 42 L-42 -20 M8 -2 L44 -54 M12 -46 L40 -88" stroke="#DDF2CC" stroke-width="4" fill="none" opacity=".8"/>
        </g>
        <g transform="rotate(56) translate(-14 40)">
          <path d="M0 112 C-116 22 -92 -102 18 -132 C110 -62 82 52 0 112Z" fill="#6FBB79"/>
          <path d="M0 112 C-4 32 4 -32 18 -132" stroke="#E3F5D6" stroke-width="6" fill="none"/>
          <path d="M4 42 L-42 -20 M8 -2 L44 -54 M12 -46 L40 -88" stroke="#E3F5D6" stroke-width="4" fill="none" opacity=".8"/>
        </g>`;
    case 'honey': {
      let comb = '';
      for (const [x, y] of [[-140, -90], [-96, -118], [-52, -90], [120, 90], [164, 62], [120, 34]]) {
        comb += `<path d="M${x} ${y - 26} l23 13 v26 l-23 13 l-23 -13 v-26Z" fill="none" stroke="#fff" stroke-width="5" opacity=".45"/>`;
      }
      return `${comb}
        <rect x="-86" y="-122" width="172" height="40" rx="14" fill="#B9772A"/>
        <rect x="-112" y="-96" width="212" height="218" rx="46" fill="#FFC24B"/>
        <rect x="-112" y="-96" width="212" height="218" rx="46" fill="none" stroke="#fff" stroke-width="6" opacity=".35"/>
        <rect x="-70" y="-26" width="132" height="112" rx="18" fill="#FFF6DE"/>
        <path d="M0 -10 l30 17 v34 l-30 17 l-30 -17 v-34Z" fill="#E9A52D" opacity=".9"/>
        <path d="M-12 8 l14 14 l22 -26" stroke="#fff" stroke-width="6" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
        <path d="M-42 -128 C-66 -160 -38 -188 -12 -204 C6 -180 20 -160 4 -132 C-12 -126 -26 -124 -42 -128Z" fill="#FFD76A"/>
        <circle cx="-132" cy="40" r="16" fill="#fff" opacity=".35"/><circle cx="128" cy="-52" r="10" fill="#fff" opacity=".3"/>`;
    }
    case 'mushroom': {
      const shroom = (x, y, s, cap) => `<g transform="translate(${x} ${y}) scale(${s})">
        <path d="M-24 -8 L-28 66 Q0 80 28 66 L24 -8Z" fill="#F2E2C4"/>
        <path d="M-86 -10 C-86 -102 86 -102 86 -10 Z" fill="${cap}"/>
        <ellipse cx="-30" cy="-42" rx="14" ry="17" fill="#F1D3A4" opacity=".9"/>
        <ellipse cx="22" cy="-58" rx="11" ry="13" fill="#F1D3A4" opacity=".8"/>
        <ellipse cx="38" cy="-24" rx="8" ry="10" fill="#F1D3A4" opacity=".8"/>
      </g>`;
      return `${shroom(-70, -20, 1.25, '#A66A3F')}${shroom(86, 10, 1.05, '#8E5731')}${shroom(2, 86, 1.35, '#B97945')}`;
    }
    case 'noodles': {
      let sw = '';
      for (let i = 0; i < 6; i++) {
        sw += `<path d="M${-118 + i * 12} 46 C${-80 + i * 14} 22 ${-124 + i * 22} 78 ${-70 + i * 14} 104 C${-20 + i * 14} 132 ${30 + i * 14} 96 ${96 + i * 10} 104" stroke="#FFF6CE" stroke-width="10" fill="none" stroke-linecap="round"/>`;
      }
      return `
        <ellipse cx="0" cy="10" rx="154" ry="42" fill="#FBF3E3"/>
        <path d="M-154 10 H154 C146 106 78 160 0 160 C-78 160 -146 106 -154 10Z" fill="#F1E5CC"/>
        <path d="M-138 40 C-80 78 80 78 138 40" stroke="#D8C5A3" stroke-width="14" fill="none" opacity=".55"/>
        ${sw}
        <path d="M-180 -140 L-20 -10 M-150 -164 L20 -20" stroke="#8A5A2B" stroke-width="9" stroke-linecap="round"/>`;
    }
    case 'peach':
      return `
        <circle cx="-56" cy="20" r="100" fill="#FFB199"/>
        <circle cx="64" cy="36" r="106" fill="#FF9E88"/>
        <circle cx="52" cy="20" r="88" fill="#FFD0B8" opacity=".55"/>
        <path d="M56 -70 C60 -2 60 66 64 140" stroke="#E96F5A" stroke-width="7" fill="none" opacity=".55"/>
        <path d="M52 -72 C82 -128 142 -134 170 -96 C136 -64 92 -58 52 -72Z" fill="#2E8B57"/>
        <path d="M96 -96 C108 -140 132 -154 158 -154" stroke="#2E8B57" stroke-width="11" fill="none" stroke-linecap="round"/>
        <ellipse cx="-94" cy="-22" rx="22" ry="16" fill="#fff" opacity=".35"/>`;
    case 'turtle':
      return `
        <ellipse cx="12" cy="24" rx="144" ry="112" fill="#1F6E5A"/>
        <ellipse cx="12" cy="6" rx="136" ry="106" fill="#3F9C78"/>
        <ellipse cx="12" cy="6" rx="108" ry="80" fill="#57B58C"/>
        <g stroke="#1F6E5A" stroke-width="6" fill="none" opacity=".7">
          <path d="M12 -70 l30 18 v36 l-30 18 l-30 -18 v-36Z" transform="translate(0 34)"/>
          <path d="M-80 -22 l26 15 v30 l-26 15 l-26 -15 v-30Z"/>
          <path d="M104 -22 l26 15 v30 l-26 15 l-26 -15 v-30Z"/>
        </g>
        <ellipse cx="158" cy="-58" rx="38" ry="32" fill="#77C9A3"/>
        <circle cx="170" cy="-64" r="7" fill="#123B31"/>
        <ellipse cx="-98" cy="-54" rx="28" ry="20" fill="#57B58C" transform="rotate(-30 -98 -54)"/>
        <ellipse cx="-92" cy="96" rx="30" ry="20" fill="#57B58C" transform="rotate(30 -92 96)"/>
        <ellipse cx="110" cy="104" rx="30" ry="20" fill="#57B58C" transform="rotate(-24 110 104)"/>
        <path d="M-120 36 L-176 64 L-122 68Z" fill="#57B58C"/>`;
    case 'cert':
      return `
        <path d="M0 -150 L124 -100 V10 C124 88 66 138 0 164 C-66 138 -124 88 -124 10 V-100Z" fill="#FFFFFF" opacity=".95"/>
        <path d="M0 -126 L100 -84 V8 C100 72 54 112 0 134 C-54 112 -100 72 -100 8 V-84Z" fill="#E5F4E9"/>
        <path d="M-44 6 L-8 44 L52 -28" stroke="#2E8B57" stroke-width="18" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
        <circle cx="96" cy="-110" r="26" fill="#FFD76A"/><circle cx="-102" cy="96" r="16" fill="#FFD76A" opacity=".8"/>`;
    case 'basket':
      return `
        <path d="M-150 -30 H150 L118 126 H-118Z" fill="#C08A4E"/>
        <g stroke="#A06931" stroke-width="7" opacity=".65"><path d="M-134 10 H134"/><path d="M-126 56 H126"/><path d="M-118 100 H118"/><path d="M-66 -30 L-52 126"/><path d="M0 -30 V126"/><path d="M66 -30 L52 126"/></g>
        <path d="M-152 -30 C-120 -150 -30 -150 0 -64 C30 -150 120 -150 152 -30Z" fill="none" stroke="#8E5731" stroke-width="22"/>
        <circle cx="-70" cy="-80" r="46" fill="#FFB347"/><circle cx="22" cy="-106" r="42" fill="#FFC15E"/><circle cx="92" cy="-70" r="38" fill="#E63E52"/>
        <path d="M8 -150 C24 -186 58 -194 80 -172 C56 -152 32 -146 8 -150Z" fill="#2E8B57"/>`;
    default:
      return '<circle cx="0" cy="0" r="120" fill="#fff" opacity=".25"/>';
  }
}

/* ============================ 产品封面 ============================ */
function productCover(id, name, kind, c1, c2) {
  const fontSize = [...name].length > 6 ? 58 : 74;
  return svgDoc(800, 600, `
    <defs>
      <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="${c1}"/><stop offset="1" stop-color="${c2}"/></linearGradient>
      ${shadeGradient(300, 600)}
    </defs>
    <rect width="800" height="600" fill="url(#bg)"/>
    <circle cx="690" cy="70" r="190" fill="#fff" opacity=".08"/>
    <circle cx="80" cy="560" r="240" fill="#fff" opacity=".06"/>
    <path d="M0 470 Q190 360 410 456 T800 420 V600 H0Z" fill="#fff" opacity=".1"/>
    <path d="M0 520 Q220 420 470 510 T800 486 V600 H0Z" fill="#fff" opacity=".07"/>
    <g transform="translate(552 268) scale(1.22)">${motif(kind)}</g>
    <rect x="0" y="300" width="800" height="300" fill="url(#shade)"/>
    <rect x="48" y="44" rx="23" width="196" height="46" fill="#fff" opacity=".2"/>
    <text x="146" y="75" text-anchor="middle" font-size="23" fill="#fff" letter-spacing="2">汕尾特产 · 助农</text>
    <text x="52" y="508" font-size="${fontSize}" font-weight="800" fill="#fff" letter-spacing="2">${esc(name)}</text>
    <text x="55" y="554" font-size="26" fill="#fff" opacity=".92" letter-spacing="3">SHANWEI · 原产地直发</text>
  `);
}

/* ============================ 通用主视觉（资讯/溯源/详情/评价） ============================ */
function feature({ w = 800, h = 450, title, label, kind, c1, c2, kicker = 'SHANWEI' }) {
  const fsTitle = [...title].length > 7 ? Math.round(h * 0.12) : Math.round(h * 0.15);
  return svgDoc(w, h, `
    <defs>
      <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="${c1}"/><stop offset="1" stop-color="${c2}"/></linearGradient>
      ${shadeGradient(h * 0.55, h)}
    </defs>
    <rect width="${w}" height="${h}" fill="url(#bg)"/>
    <circle cx="${w * 0.86}" cy="${h * 0.12}" r="${h * 0.34}" fill="#fff" opacity=".09"/>
    <circle cx="${w * 0.06}" cy="${h * 0.98}" r="${h * 0.42}" fill="#fff" opacity=".07"/>
    <path d="M0 ${h * 0.78} Q${w * 0.24} ${h * 0.62} ${w * 0.48} ${h * 0.76} T${w} ${h * 0.7} V${h} H0Z" fill="#fff" opacity=".1"/>
    <g transform="translate(${w * 0.72} ${h * 0.47}) scale(${h / 450})">${motif(kind)}</g>
    <rect x="0" y="${h * 0.5}" width="${w}" height="${h * 0.5}" fill="url(#shade)"/>
    <rect x="${w * 0.055}" y="${h * 0.075}" rx="${h * 0.055}" width="${Math.max(150, label.length * h * 0.068 + 46)}" height="${h * 0.105}" fill="#fff" opacity=".22"/>
    <text x="${w * 0.055 + Math.max(150, label.length * h * 0.068 + 46) / 2}" y="${h * 0.075 + h * 0.07}" text-anchor="middle" font-size="${h * 0.055}" fill="#fff" letter-spacing="2">${esc(label)}</text>
    <text x="${w * 0.052}" y="${h * 0.79}" font-size="${fsTitle}" font-weight="800" fill="#fff" letter-spacing="2">${esc(title)}</text>
    <text x="${w * 0.055}" y="${h * 0.9}" font-size="${h * 0.058}" fill="#fff" opacity=".86" letter-spacing="5">${kicker}</text>
  `);
}

/* ============================ 轮播大图 ============================ */
function banner({ id, lines, subtitle, kind, c1, c2, kicker, cta, extraKind }) {
  const W = 1600;
  const H = 560;
  const lineEls = lines.map((t, i) => `<text x="92" y="${208 + i * 106}" font-size="96" font-weight="800" fill="#fff" letter-spacing="4">${esc(t)}</text>`).join('');
  const extra = extraKind ? `<g transform="translate(1380 430) scale(1.15)">${motif(extraKind)}</g>` : '';
  return svgDoc(W, H, `
    <defs>
      <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="${c1}"/><stop offset="1" stop-color="${c2}"/></linearGradient>
      <radialGradient id="sun" cx=".5" cy=".5" r=".5"><stop offset="0" stop-color="#fff" stop-opacity=".55"/><stop offset="1" stop-color="#fff" stop-opacity="0"/></radialGradient>
    </defs>
    <rect width="${W}" height="${H}" fill="url(#bg)"/>
    <circle cx="1250" cy="160" r="330" fill="url(#sun)"/>
    <circle cx="1500" cy="60" r="200" fill="#fff" opacity=".06"/>
    <circle cx="80" cy="540" r="260" fill="#fff" opacity=".06"/>
    <path d="M0 400 Q300 270 620 388 T1260 372 T1600 330 V560 H0Z" fill="#fff" opacity=".1"/>
    <path d="M0 480 Q300 380 640 470 T1300 450 T1600 420 V560 H0Z" fill="#fff" opacity=".08"/>
    <g transform="translate(1180 280) scale(1.55)">${motif(kind)}</g>
    ${extra}
    <g transform="translate(92 62)"><rect width="330" height="48" rx="24" fill="#fff" opacity=".2"/><text x="165" y="32" text-anchor="middle" font-size="24" fill="#fff" letter-spacing="3">${esc(kicker)}</text></g>
    ${lineEls}
    <text x="96" y="${208 + lines.length * 106 - 34}" font-size="30" fill="#fff" opacity=".93" letter-spacing="1">${esc(subtitle)}</text>
    <g transform="translate(96 ${208 + lines.length * 106 + 6})"><rect width="262" height="64" rx="32" fill="#fff"/><text x="131" y="42" text-anchor="middle" font-size="27" font-weight="700" fill="${c2}" letter-spacing="2">${esc(cta)}</text></g>
    <text x="1524" y="536" text-anchor="end" font-size="20" fill="#fff" opacity=".66" letter-spacing="4">SHANWEI AGRICULTURE</text>
  `);
}

/* ============================ 头像 / 店铺 Logo ============================ */
function avatar(char, c1, c2) {
  return svgDoc(200, 200, `
    <defs><linearGradient id="bg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="${c1}"/><stop offset="1" stop-color="${c2}"/></linearGradient></defs>
    <circle cx="100" cy="100" r="100" fill="url(#bg)"/>
    <circle cx="100" cy="100" r="93" fill="none" stroke="#fff" stroke-width="4" opacity=".35"/>
    <circle cx="152" cy="52" r="34" fill="#fff" opacity=".13"/>
    <text x="100" y="128" text-anchor="middle" font-size="84" font-weight="700" fill="#fff">${esc(char)}</text>
  `);
}

function shopLogo(char, c1, c2) {
  return svgDoc(200, 200, `
    <defs><linearGradient id="bg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="${c1}"/><stop offset="1" stop-color="${c2}"/></linearGradient></defs>
    <rect width="200" height="200" rx="48" fill="url(#bg)"/>
    <circle cx="162" cy="38" r="44" fill="#fff" opacity=".13"/>
    <path d="M50 146 C70 118 90 118 100 132 C112 112 136 108 152 142" stroke="#fff" stroke-width="9" fill="none" opacity=".35" stroke-linecap="round"/>
    <text x="100" y="120" text-anchor="middle" font-size="88" font-weight="800" fill="#fff">${esc(char)}</text>
  `);
}

/* ============================ 生成：产品封面 ============================ */
const products = [
  [1, '汕尾脐橙', 'orange', '#FFB347', '#E9621A'],
  [2, '赤石红心猕猴桃', 'kiwi', '#A7D06E', '#4A943F'],
  [3, '高山脆李', 'plum', '#B3CC6E', '#4F7D3A'],
  [4, '汕尾草莓', 'strawberry', '#FF9AA8', '#D63A54'],
  [5, '生态沃柑', 'orange', '#FFD166', '#EC8B16'],
  [6, '公平水库大鱼', 'fish', '#58BFD0', '#0E6C86'],
  [7, '稻花鲤鱼', 'fish', '#69C6A8', '#16705E'],
  [8, '汕尾生态小龙虾', 'shrimp', '#FF9B6E', '#C9422E'],
  [9, '红草银鱼干', 'silverfish', '#7FC8E0', '#2A6D92'],
  [10, '水库大头鱼头', 'fish', '#5CB3CB', '#185E7A'],
  [11, '汕尾生态香米', 'rice', '#D9A441', '#7C521F'],
  [12, '高山云雾绿茶', 'tea', '#7BC47F', '#1F6B48'],
  [13, '老农土蜂蜜', 'honey', '#FFC24B', '#B36B0B'],
  [14, '椴木干香菇', 'mushroom', '#BFA07A', '#6B4E31'],
  [15, '农家红薯粉', 'noodles', '#E3AC72', '#8C5A2B'],
  [16, '新米尝鲜装', 'rice', '#D9A441', '#7C521F'],
  [17, '高山黄桃', 'peach', '#FFB39B', '#E96A5C'],
  [18, '水库生态甲鱼', 'turtle', '#66BFA5', '#1E6E6A'],
];
for (const [id, name, kind, c1, c2] of products) {
  write(`products/p${String(id).padStart(2, '0')}.svg`, productCover(id, name, kind, c1, c2));
}

/* ============================ 生成：轮播图 ============================ */
write('banners/banner-1.svg', banner({
  id: 1, lines: ['汕尾好物', '从田间到餐桌'], subtitle: '甄选汕尾地区特色农产品，每一份都有源头可溯', kind: 'basket', c1: '#3E8E5E', c2: '#1F5E3F', kicker: 'SHANWEI · 乡村振兴', cta: '探索好物 →', extraKind: 'orange',
}));
write('banners/banner-2.svg', banner({
  id: 2, lines: ['赤石脐橙', '甜到心里'], subtitle: '北纬 22.8° 的阳光，现摘现发，甜度 14°+', kind: 'orange', c1: '#FFA63D', c2: '#D95414', kicker: '当季上新 · 现摘现发', cta: '立即选购 →',
}));
write('banners/banner-3.svg', banner({
  id: 3, lines: ['红草开渔', '鲜味直达'], subtitle: '活水慢养，现捕现发，把汕尾的鲜送到家', kind: 'fish', c1: '#45B3C5', c2: '#0B5F7B', kicker: '公平水库 · 生态养殖', cta: '去尝鲜 →', extraKind: 'shrimp',
}));

/* ============================ 生成：资讯配图 ============================ */
const news = [
  [1, '脐橙采摘节', '助农新闻', 'orange', '#FFB347', '#E9621A'],
  [2, '云端集市上线', '助农新闻', 'basket', '#7BC47F', '#236B46'],
  [3, '生态鱼共富路', '助农新闻', 'fish', '#58BFD0', '#0E6C86'],
  [4, '挑脐橙三步法', '农业科普', 'orange', '#FFC15E', '#EA7A1F'],
  [5, '云雾茶的旅程', '农业科普', 'tea', '#84C98A', '#1F6B48'],
  [6, '稻花鱼生态种养', '农业科普', 'rice', '#D9A441', '#6B4A1F'],
];
for (const [id, title, label, kind, c1, c2] of news) {
  write(`news/news-${id}.svg`, feature({ w: 800, h: 450, title, label, kind, c1, c2, kicker: 'SHANWEI · 资讯' }));
}

/* ============================ 生成：溯源与详情配图 ============================ */
write('trace/trace-orchard.svg', feature({ title: '果园实拍 · 自然成熟', label: '溯源档案', kind: 'orange', c1: '#FFB347', c2: '#D75B16', kicker: 'ORCHARD · 田间到餐桌' }));
write('trace/trace-water.svg', feature({ title: '活水养殖 · 水质监测', label: '溯源档案', kind: 'fish', c1: '#58BFD0', c2: '#0E6C86', kicker: 'WATER · 公平水库' }));
write('trace/trace-field.svg', feature({ title: '梯田农事 · 全程记录', label: '溯源档案', kind: 'rice', c1: '#D9A441', c2: '#6B4A1F', kicker: 'FIELD · 生态种养' }));
write('trace/trace-tea.svg', feature({ title: '高山云雾 · 明前嫩芽', label: '溯源档案', kind: 'tea', c1: '#7BC47F', c2: '#1F6B48', kicker: 'TEA · 手工炒制' }));
write('trace/trace-honey.svg', feature({ title: '深山蜜源 · 自然成熟', label: '溯源档案', kind: 'honey', c1: '#FFC24B', c2: '#A8620A', kicker: 'HONEY · 一年两取' }));
write('trace/trace-test.svg', feature({ title: '质量检测 · 农残快检', label: '溯源档案', kind: 'cert', c1: '#6FC48A', c2: '#1F6B48', kicker: 'QUALITY · 批批检测' }));

write('products/detail-fruit.svg', feature({ title: '清晨现摘 · 果园直发', label: '汕尾好物', kind: 'orange', c1: '#FFB347', c2: '#D75B16', kicker: 'FRESH FRUIT · 鲜果' }));
write('products/detail-water.svg', feature({ title: '活水现捕 · 冰鲜直达', label: '汕尾好物', kind: 'fish', c1: '#58BFD0', c2: '#0E6C86', kicker: 'FRESH WATER · 水产' }));
write('products/detail-tea.svg', feature({ title: '明前嫩芽 · 手工炒制', label: '汕尾好物', kind: 'tea', c1: '#7BC47F', c2: '#1F6B48', kicker: 'MOUNTAIN TEA · 好茶' }));
write('products/detail-field.svg', feature({ title: '梯田农事 · 生态种养', label: '汕尾好物', kind: 'rice', c1: '#D9A441', c2: '#6B4A1F', kicker: 'ECO FARMING · 农事' }));
write('products/detail-farm.svg', feature({ title: '农家手作 · 古法慢酿', label: '汕尾好物', kind: 'honey', c1: '#FFC24B', c2: '#A8620A', kicker: 'HANDMADE · 手作' }));

/* ============================ 生成：评价配图 ============================ */
write('reviews/review-1.svg', feature({ w: 640, h: 420, title: '橙香满屋', label: '买家实拍', kind: 'orange', c1: '#FFB347', c2: '#D75B16', kicker: 'REAL SHOT' }));
write('reviews/review-2.svg', feature({ w: 640, h: 420, title: '红心爆汁', label: '买家实拍', kind: 'kiwi', c1: '#A7D06E', c2: '#4A943F', kicker: 'REAL SHOT' }));
write('reviews/review-3.svg', feature({ w: 640, h: 420, title: '椴木香菇', label: '买家实拍', kind: 'mushroom', c1: '#BFA07A', c2: '#6B4E31', kicker: 'REAL SHOT' }));
write('reviews/review-4.svg', feature({ w: 640, h: 420, title: '鲜活小龙虾', label: '买家实拍', kind: 'shrimp', c1: '#FF9B6E', c2: '#C9422E', kicker: 'REAL SHOT' }));

/* ============================ 生成：头像与店铺 Logo ============================ */
write('avatars/avatar-admin.svg', avatar('管', '#5B9BD5', '#2B5F8E'));
write('avatars/avatar-farmer-1.svg', avatar('陈', '#7DBF6B', '#3A7D44'));
write('avatars/avatar-farmer-2.svg', avatar('林', '#F5A65B', '#D96B1F'));
write('avatars/avatar-farmer-3.svg', avatar('周', '#5BB7C9', '#1F6E86'));
write('avatars/avatar-user-1.svg', avatar('池', '#F29B8E', '#C85A4E'));
write('avatars/avatar-user-2.svg', avatar('满', '#B49ADB', '#7458A8'));
write('avatars/avatar-user-3.svg', avatar('王', '#87C6A3', '#2F7D5B'));
write('avatars/avatar-user-4.svg', avatar('李', '#E3B56B', '#A06B22'));
write('avatars/avatar-default.svg', avatar('客', '#A8C6A0', '#5B8E6B'));
write('shops/shop-1.svg', shopLogo('山', '#7DBF6B', '#2F6B3F'));
write('shops/shop-2.svg', shopLogo('果', '#F5A65B', '#C85E1A'));
write('shops/shop-3.svg', shopLogo('渔', '#5BB7C9', '#175C73'));

/* ============================ 生成：favicon ============================ */
write('../favicon.svg', svgDoc(64, 64, `
  <rect width="64" height="64" rx="16" fill="#2F7D4F"/>
  <path d="M16 42 C16 24 30 14 48 14 C48 34 36 46 20 46Z" fill="#FFF4D6"/>
  <path d="M16 46 C24 38 34 30 46 18" stroke="#2F7D4F" stroke-width="3" fill="none" stroke-linecap="round"/>
  <path d="M20 48 C28 40 36 34 46 30" stroke="#FFD166" stroke-width="4" fill="none" stroke-linecap="round"/>
`));

console.log('Assets generated at', assetRoot);
