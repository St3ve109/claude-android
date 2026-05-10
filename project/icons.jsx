// Stroke-style icon set, 24x24, currentColor
const I = {};

const mk = (name, paths, opts = {}) => {
  const { fill = false, sw = 1.6 } = opts;
  I[name] = ({ size = 22, color = 'currentColor', style = {} }) => (
    <svg width={size} height={size} viewBox="0 0 24 24"
         fill={fill ? color : 'none'}
         stroke={fill ? 'none' : color}
         strokeWidth={sw}
         strokeLinecap="round" strokeLinejoin="round"
         style={style}>
      {paths}
    </svg>
  );
};

mk('menu', <>
  <path d="M4 7h16" />
  <path d="M4 12h16" />
  <path d="M4 17h10" />
</>);

mk('plus', <>
  <path d="M12 5v14" />
  <path d="M5 12h14" />
</>);

mk('close', <>
  <path d="M6 6l12 12" />
  <path d="M18 6l-12 12" />
</>);

mk('back', <>
  <path d="M15 6l-6 6 6 6" />
</>);

mk('search', <>
  <circle cx="11" cy="11" r="7" />
  <path d="M20 20l-3.5-3.5" />
</>);

mk('home', <>
  <path d="M4 11l8-7 8 7" />
  <path d="M5 10v9a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-9" />
</>);

mk('library', <>
  <path d="M4 5h6v14H4z" />
  <path d="M14 5h6v14h-6z" />
</>);

mk('user', <>
  <circle cx="12" cy="9" r="3.5" />
  <path d="M5 20c1.5-3.5 4-5 7-5s5.5 1.5 7 5" />
</>);

mk('mic', <>
  <rect x="9" y="3" width="6" height="12" rx="3" />
  <path d="M5 11a7 7 0 0 0 14 0" />
  <path d="M12 18v3" />
</>);

mk('send', <>
  <path d="M5 12l14-7-7 14-2-5-5-2z" />
</>);

mk('arrow-up', <>
  <path d="M12 19V5" />
  <path d="M6 11l6-6 6 6" />
</>);

mk('attach', <>
  <path d="M21 11l-9 9a5 5 0 0 1-7-7l9-9a3.5 3.5 0 0 1 5 5l-9 9a2 2 0 0 1-3-3l8-8" />
</>);

mk('image', <>
  <rect x="3" y="4" width="18" height="16" rx="2.5" />
  <circle cx="9" cy="10" r="1.6" />
  <path d="M4 18l5-5 4 4 3-3 4 4" />
</>);

mk('camera', <>
  <path d="M4 8h3l2-2h6l2 2h3a1 1 0 0 1 1 1v9a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V9a1 1 0 0 1 1-1z" />
  <circle cx="12" cy="13" r="3.5" />
</>);

mk('sparkle', <>
  <path d="M12 3l1.6 5.4L19 10l-5.4 1.6L12 17l-1.6-5.4L5 10l5.4-1.6z" />
  <path d="M19 17l.7 1.6L21 19l-1.3.4L19 21l-.7-1.6L17 19l1.3-.4z" />
</>);

mk('book', <>
  <path d="M4 5a2 2 0 0 1 2-2h13v16H6a2 2 0 0 0-2 2V5z" />
  <path d="M4 19a2 2 0 0 1 2-2h13" />
</>);

mk('edit', <>
  <path d="M4 20h4l11-11-4-4L4 16v4z" />
  <path d="M14 6l4 4" />
</>);

mk('more', <>
  <circle cx="6" cy="12" r="1.4" fill="currentColor" stroke="none" />
  <circle cx="12" cy="12" r="1.4" fill="currentColor" stroke="none" />
  <circle cx="18" cy="12" r="1.4" fill="currentColor" stroke="none" />
</>);

mk('copy', <>
  <rect x="8" y="8" width="12" height="12" rx="2" />
  <path d="M16 8V5a1 1 0 0 0-1-1H5a1 1 0 0 0-1 1v10a1 1 0 0 0 1 1h3" />
</>);

mk('thumbsup', <>
  <path d="M7 10v10H4V10z" />
  <path d="M7 10l4-7c1.5 0 2.5 1 2.5 2.5V10h5a2 2 0 0 1 2 2.4l-1.4 6A2 2 0 0 1 17 20H7" />
</>);

mk('thumbsdown', <>
  <path d="M7 14V4H4v10z" />
  <path d="M7 14l4 7c1.5 0 2.5-1 2.5-2.5V14h5a2 2 0 0 0 2-2.4l-1.4-6A2 2 0 0 0 17 4H7" />
</>);

mk('refresh', <>
  <path d="M4 12a8 8 0 0 1 14-5.3L20 9" />
  <path d="M20 4v5h-5" />
  <path d="M20 12a8 8 0 0 1-14 5.3L4 15" />
  <path d="M4 20v-5h5" />
</>);

mk('voice', <>
  <path d="M3 12h2" />
  <path d="M7 8v8" />
  <path d="M11 5v14" />
  <path d="M15 9v6" />
  <path d="M19 11v2" />
</>);

mk('moon', <>
  <path d="M21 13a8 8 0 1 1-10-10 7 7 0 0 0 10 10z" />
</>);

mk('bell', <>
  <path d="M6 16V11a6 6 0 0 1 12 0v5l1.5 2.5h-15z" />
  <path d="M10 20a2 2 0 0 0 4 0" />
</>);

mk('lock', <>
  <rect x="5" y="11" width="14" height="9" rx="2" />
  <path d="M8 11V8a4 4 0 0 1 8 0v3" />
</>);

mk('info', <>
  <circle cx="12" cy="12" r="9" />
  <path d="M12 11v5" />
  <circle cx="12" cy="8" r="0.8" fill="currentColor" stroke="none" />
</>);

mk('chevron', <>
  <path d="M9 6l6 6-6 6" />
</>);

mk('pin', <>
  <path d="M12 2l3 5h4l-5 4 2 7-7-4-4 2 2-7-3-3 5-1z" />
</>);

mk('chat', <>
  <path d="M4 17V6a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2h-9l-5 4z" />
</>);

mk('grid', <>
  <rect x="4" y="4" width="7" height="7" rx="1" />
  <rect x="13" y="4" width="7" height="7" rx="1" />
  <rect x="4" y="13" width="7" height="7" rx="1" />
  <rect x="13" y="13" width="7" height="7" rx="1" />
</>);

mk('logo', <>
  <path d="M12 3l3.5 6.5L22 11l-6.5 1.5L12 19l-3.5-6.5L2 11l6.5-1.5z" />
</>, { fill: true, sw: 0 });

window.I = I;
I.arrowup = I['arrow-up'];
