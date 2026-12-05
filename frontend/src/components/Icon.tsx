import type { ReactNode } from 'react';
export type IconName = 'search' | 'camera' | 'pin' | 'ambulance' | 'shield' | 'tag' | 'bolt' | 'users' | 'pill' | 'store' | 'file' | 'arrow' | 'chevron' | 'menu' | 'close' | 'bell' | 'upload' | 'download' | 'prescription-scan' | 'check' | 'user' | 'filter' | 'clock' | 'cart' | 'grid' | 'list' | 'truck' | 'coins' | 'navigate' | 'expand' | 'plus' | 'minus' | 'star' | 'building' | 'box' | 'card' | 'heart' | 'snow' | 'drop' | 'phone';
const paths: Record<IconName, ReactNode> = {
  search: <><circle cx="11" cy="11" r="7.5"/><path d="m16.5 16.5 4.5 4.5"/></>,
  camera: <><path d="M4 6h4l2-3h4l2 3h4a2 2 0 0 1 2 2v11a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2Z"/><circle cx="12" cy="13" r="4"/></>,
  pin: <><path d="M20 10c0 6-8 12-8 12S4 16 4 10a8 8 0 1 1 16 0Z"/><circle cx="12" cy="10" r="2.5"/></>,
  ambulance: <><path d="M2 6h12v13H2zM14 10h4l4 5v4h-8M7 9v6M4 12h6M18 10v5h4"/><circle cx="6" cy="19" r="2.5" fill="white"/><circle cx="18" cy="19" r="2.5" fill="white"/></>,
  shield: <><path d="m12 2 9 4v6c0 5-4 8-9 10-5-2-9-5-9-10V6z"/><path d="m8 12 3 3 5-6"/></>,
  tag: <><path d="M3 12 12 3h9v9l-9 9a1 1 0 0 1-1.4 0L3 13.4A1 1 0 0 1 3 12Z"/><circle cx="17" cy="7" r="1.2"/></>,
  bolt: <path d="m13 2-10 12h8l-1 8 11-13h-9l1-7Z"/>,
  users: <><circle cx="9" cy="8" r="3"/><path d="M2 20v-2a7 7 0 0 1 14 0v2H2Zm14-15a3 3 0 0 1 0 6m2 2a5 5 0 0 1 4 5v2h-3"/></>,
  pill: <><path d="M5 19a6 6 0 0 1 0-8l6-6a6 6 0 0 1 8 8l-6 6a6 6 0 0 1-8 0Z"/><path d="m8 8 8 8"/></>,
  store: <><path d="M4 10v11h16V10M2 9l3-6h14l3 6v2a3 3 0 0 1-5 2 3 3 0 0 1-5 0 3 3 0 0 1-5 0 3 3 0 0 1-5-2ZM9 21v-5h6v5"/></>,
  file: <><path d="M6 2h8l5 5v15H6zM14 2v6h5M9 12h6m-3-3v6M9 18h6"/></>,
  arrow: <path d="M4 12h15m-6-6 6 6-6 6"/>,
  chevron: <path d="m6 9 6 6 6-6"/>,
  menu: <path d="M3 6h18M3 12h18M3 18h18"/>,
  close: <path d="m6 6 12 12M18 6 6 18"/>,
  bell: <><path d="M18 8a6 6 0 0 0-12 0c0 8-3 8-3 10h18c0-2-3-2-3-10ZM10 21h4"/></>,
  upload: <><path d="M12 16V3M7 8l5-5 5 5M3 16v5h18v-5"/></>,
  download: <path d="M12 3v12m-5-5 5 5 5-5M3 16v5h18v-5"/>,
  'prescription-scan': <>
    <path d="M3 8V3h5m8 0h5v5M3 16v5h5m8 0h5v-5"/>
    <path d="M7 16V7h3a2.25 2.25 0 1 1 0 4.5H7m3.5 0L17 18m0-6.5L11 18"/>
    <path className="hero-rx-beam" d="M4 11h16"/>
  </>,
  check: <path d="m5 12 4 4L19 6"/>,
  user: <><circle cx="12" cy="8" r="4"/><path d="M4 22v-2a8 8 0 0 1 16 0v2"/></>,
  filter: <><path d="M3 4h18l-7 8v5l-4 3v-8zM16 19h5m-2.5-2.5v5"/></>,
  clock: <><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></>,
  cart: <><path d="M2 3h3l3 12h10l3-8H6"/><circle cx="9" cy="20" r="1"/><circle cx="18" cy="20" r="1"/></>,
  grid: <><rect x="4" y="4" width="6" height="6" rx="1"/><rect x="14" y="4" width="6" height="6" rx="1"/><rect x="4" y="14" width="6" height="6" rx="1"/><rect x="14" y="14" width="6" height="6" rx="1"/></>,
  list: <path d="M8 5h13M8 12h13M8 19h13M3 5h.01M3 12h.01M3 19h.01"/>,
  truck: <><path d="M2 5h13v13H2zM15 9h4l3 4v5h-7M2 9h6m-6 4h4"/><circle cx="6" cy="18" r="2" fill="white"/><circle cx="18" cy="18" r="2" fill="white"/></>,
  coins: <><ellipse cx="10" cy="5" rx="7" ry="3"/><path d="M3 5v5c0 4 14 4 14 0V5M3 10v5c0 4 14 4 14 0v-5M3 15v4c0 4 14 4 14 0v-4m3-7c3 1 3 4-1 5m2 1c1 2 0 3-2 4"/></>,
  navigate: <path d="m21 3-7 18-3-8-8-3 18-7Z"/>,
  expand: <path d="M8 3H3v5m13-5h5v5M3 16v5h5m13-5v5h-5"/>,
  plus: <path d="M12 5v14M5 12h14"/>,
  minus: <path d="M5 12h14"/>,
  star: <path fill="currentColor" d="m12 2 3 6.5 7 .9-5 5 1.2 7.1L12 18l-6.2 3.5L7 14.4l-5-5 7-.9z"/>,
  building: <path d="M3 22h18M5 22V5h14v17M9 9h.01m6 0h.01M9 13h.01m6 0h.01M10 22v-5h4v5"/>,
  box: <path d="m12 3 9 5v8l-9 5-9-5V8zM3 8l9 5 9-5m-9 5v8"/>,
  card: <><rect x="3" y="5" width="18" height="14" rx="2"/><path d="M3 10h18M7 15h3"/></>,
  heart: <><path d="M12 21 4 13C-2 7 6 1 12 7c6-6 14 0 8 6z"/><path d="M5 12h4l2-3 2 5 2-2h4"/></>,
  snow: <path d="M12 2v20M3 7l18 10M3 17 21 7M9 4l3 3 3-3M9 20l3-3 3 3M3 11l4-.5L6 6m12 12-1-4.5 4-.5M6 18l1-4.5-4-.5m18-2-4-.5L18 6"/>,
  drop: <path d="M12 2c3 5 7 9 7 13a7 7 0 0 1-14 0c0-4 4-8 7-13Z"/>,
  phone: <path d="M7 3H3c0 10 8 18 18 18v-4l-5-3-2 2c-3-1-5-3-6-6l2-2z"/>,
};
export default function Icon({ name, size = 24 }: { name: IconName; size?: number }) {
  return <svg aria-hidden="true" width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">{paths[name]}</svg>;
}
