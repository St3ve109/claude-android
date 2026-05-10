// app.jsx — Claude Android assistant (Gemini-style layout, Claude visual identity)

const { useState, useEffect, useRef } = React;

// ─── Top bar ───────────────────────────────────────────────────
function TopBar({ onMenu, title = 'Claude', subtitle = '2.5 Sonnet', onProfile = () => {} }) {
  return (
    <div className="topbar">
      <button className="icon-btn" onClick={onMenu} aria-label="Menu">
        <I.menu size={22} />
      </button>
      <div className="topbar-title">
        <span style={{ fontFamily: 'var(--font-serif)', fontSize: 18 }}>{title}</span>
        <span style={{ color: 'var(--muted)', fontSize: 13, fontWeight: 400 }}>· {subtitle}</span>
        <I.chevron size={14} color="var(--muted)" style={{ marginLeft: 2 }} />
      </div>
      <button className="icon-btn" onClick={onProfile} aria-label="Profile">
        <div style={{
          width: 28, height: 28, borderRadius: '50%',
          background: 'var(--accent)', color: '#fff',
          display: 'inline-flex', alignItems: 'center', justifyContent: 'center',
          fontFamily: 'var(--font-serif)', fontSize: 14, fontWeight: 400,
        }}>A</div>
      </button>
    </div>
  );
}

// ─── Bottom tab bar ────────────────────────────────────────────
function TabBar({ active, onChange }) {
  const tabs = [
    { id: 'home', label: 'Home', icon: I.home },
    { id: 'chat', label: 'Chat', icon: I.chat },
    { id: 'library', label: 'Library', icon: I.library },
    { id: 'profile', label: 'You', icon: I.user },
  ];
  return (
    <div className="tabbar">
      {tabs.map(t => {
        const Ic = t.icon;
        return (
          <button key={t.id} className={`tab ${active === t.id ? 'active' : ''}`} onClick={() => onChange(t.id)}>
            <span className="pill" />
            <Ic size={22} />
            <span className="label">{t.label}</span>
          </button>
        );
      })}
    </div>
  );
}

// ─── Home screen ───────────────────────────────────────────────
function HomeScreen({ onOpenChat }) {
  const suggestions = [
    { icon: 'edit',     swatch: 'sw-coral',  label: 'Help me write',   sub: 'Drafts, tone, edits' },
    { icon: 'sparkle',  swatch: 'sw-sage',   label: 'Brainstorm',      sub: 'Generate ideas' },
    { icon: 'book',     swatch: 'sw-sand',   label: 'Summarize',       sub: 'Articles, papers, PDFs' },
    { icon: 'grid',     swatch: 'sw-stone',  label: 'Code with me',    sub: 'Plan, debug, ship' },
  ];
  const recents = [
    { t: 'Refining the onboarding copy',     s: 'Three variants ready — which feels right?', time: '2m' },
    { t: 'Q3 roadmap synthesis',             s: 'Pulled themes from 14 customer interviews', time: '1h' },
    { t: 'CSS grid vs flex for this layout', s: 'Use grid — here\u2019s why with examples',     time: 'Yest' },
    { t: 'Translation: contract clause 4.2', s: 'Spanish draft + plain-language summary',    time: 'Mon' },
  ];
  return (
    <div className="screen-enter" style={{ paddingBottom: 8 }}>
      <div className="greeting">
        <h1>Good afternoon, <em>Avery</em></h1>
        <p>How can I help you think through something today?</p>
      </div>

      <div className="tools">
        <button className="tool tool-bg-code">
          <span className="tool-ic" style={{ background: 'rgba(255,255,255,0.08)', color: '#EFD9CD' }}>
            <I.grid size={18} />
          </span>
          <div>
            <div className="tool-name">Claude Code</div>
            <div className="tool-sub">Plan, refactor, ship — with full repo context.</div>
          </div>
        </button>
        <button className="tool tool-bg-design">
          <span className="tool-tag">New</span>
          <span className="tool-ic" style={{ background: 'var(--accent)', color: '#fff' }}>
            <I.sparkle size={18} />
          </span>
          <div>
            <div className="tool-name">Claude Design</div>
            <div className="tool-sub">Mocks, prototypes, slides — rendered live.</div>
          </div>
        </button>
        <button className="tool">
          <span className="tool-ic sw-sage"><I.book size={18} /></span>
          <div>
            <div className="tool-name">Research</div>
            <div className="tool-sub">Multi-source briefs with citations.</div>
          </div>
        </button>
        <button className="tool">
          <span className="tool-ic sw-sand"><I.image size={18} /></span>
          <div>
            <div className="tool-name">Vision</div>
            <div className="tool-sub">Read screenshots, PDFs, whiteboards.</div>
          </div>
        </button>
        <button className="tool">
          <span className="tool-ic sw-stone"><I.voice size={18} /></span>
          <div>
            <div className="tool-name">Voice</div>
            <div className="tool-sub">Hands-free conversations on the go.</div>
          </div>
        </button>
      </div>

      <div className="section-h" style={{ paddingTop: 14 }}>
        <span>Suggested</span>
      </div>

      <div className="suggestions">
        {suggestions.map((s, i) => {
          const Ic = I[s.icon];
          return (
            <button key={i} className="suggestion" onClick={onOpenChat}>
              <span className={`icon ${s.swatch}`}><Ic size={16} /></span>
              <div>
                <div className="label">{s.label}</div>
                <div className="sub">{s.sub}</div>
              </div>
            </button>
          );
        })}
      </div>

      <div className="section-h">
        <span>Recent</span>
        <button className="more">See all</button>
      </div>
      <div className="recents">
        {recents.map((r, i) => (
          <button key={i} className="recent" onClick={onOpenChat}>
            <span className="dot" />
            <div className="body">
              <div className="t">{r.t}</div>
              <div className="s">{r.s}</div>
            </div>
            <span className="time">{r.time}</span>
          </button>
        ))}
      </div>
    </div>
  );
}

// ─── Chat screen ───────────────────────────────────────────────
function ChatScreen({ onBack }) {
  const [streaming, setStreaming] = useState(false);
  const [text, setText] = useState('');
  const scrollRef = useRef(null);

  const messages = [
    { role: 'user', content: 'I\u2019m drafting a launch announcement for our new pricing. Can you help me strike the right tone — confident but not pushy?' },
    { role: 'assistant', content: (
      <>
        <p>Happy to. A confident-but-not-pushy launch tends to share <strong>three things</strong> in this order:</p>
        <ul>
          <li>What\u2019s changing, in one plain sentence.</li>
          <li>Why it\u2019s better for the reader (not for you).</li>
          <li>What they should do next, with a single clear action.</li>
        </ul>
        <p>Want me to draft an opener in your voice? If you paste a recent email or post, I can match the cadence.</p>
      </>
    )},
    { role: 'user', content: 'Yes — match this: "We shipped collections this morning. Small change, but it should make organizing your work feel a lot less fiddly."' },
  ];

  return (
    <div className="screen-enter" style={{ display: 'flex', flexDirection: 'column', height: '100%' }}>
      <div className="chat-header">
        <button className="icon-btn" onClick={onBack} aria-label="Back"><I.back size={22} /></button>
        <div className="title">Launch announcement copy</div>
        <button className="icon-btn" aria-label="More"><I.more size={22} /></button>
      </div>

      <div className="chat-scroll" ref={scrollRef}>
        {messages.map((m, i) => (
          <div key={i} className={`bubble ${m.role}`}>
            {m.role === 'assistant' && (
              <div className="avatar"><I.logo size={16} color="#fff" /></div>
            )}
            <div className="content">{m.content}</div>
          </div>
        ))}
        <div className="bubble assistant">
          <div className="avatar"><I.logo size={16} color="#fff" /></div>
          <div className="content">
            <p>Got it — that\u2019s a great voice to anchor on: <em>direct, low-key, reader-first</em>. Here\u2019s a draft in the same register:</p>
            <p><strong>New pricing, same idea.</strong><br/>
              We rebuilt how plans work this week. It\u2019s simpler — fewer tiers, clearer limits, and the things you actually use are now in every plan. Take a look when you have a minute.<span className="caret" /></p>
            <div className="actions">
              <button className="action-btn" aria-label="Copy"><I.copy size={16} /></button>
              <button className="action-btn" aria-label="Regenerate"><I.refresh size={16} /></button>
              <button className="action-btn" aria-label="Good"><I.thumbsup size={16} /></button>
              <button className="action-btn" aria-label="Bad"><I.thumbsdown size={16} /></button>
            </div>
          </div>
        </div>
      </div>

      <div className="composer-wrap">
        <div className="composer-chips">
          <button className="chip active"><I.sparkle size={14} /> Match my voice</button>
          <button className="chip"><I.book size={14} /> Use brand guide</button>
          <button className="chip"><I.attach size={14} /> Attach</button>
        </div>
        <div className="composer">
          <textarea
            placeholder="Reply to Claude…"
            value={text}
            onChange={e => setText(e.target.value)}
            rows={1}
          />
          <div className="composer-tools">
            <button className="icon-btn small" aria-label="Attach"><I.attach size={20} /></button>
            <button className="icon-btn small" aria-label="Image"><I.image size={20} /></button>
            <button className="icon-btn small" aria-label="Voice"><I.mic size={20} /></button>
            {(() => { const ArrowUp = I['arrow-up']; return (
              <button className={`send-btn ${text ? 'accent' : ''}`} disabled={!text} aria-label="Send">
                <ArrowUp size={20} color={text ? '#fff' : 'currentColor'} />
              </button>
            ); })()}
          </div>
        </div>
      </div>
    </div>
  );
}

// ─── Library screen ───────────────────────────────────────────────
function LibraryScreen() {
  const filters = ['All', 'Pinned', 'Writing', 'Code', 'Research', 'Personal'];
  const [active, setActive] = useState('All');
  const groups = [
    { h: 'Today', items: [
      { t: 'Refining the onboarding copy', s: 'Three variants ready', time: '2m' },
      { t: 'Q3 roadmap synthesis', s: '14 interviews · themes', time: '1h' },
    ]},
    { h: 'This week', items: [
      { t: 'CSS grid vs flex for this layout', s: 'Code · explanation', time: 'Yest' },
      { t: 'Translation: contract clause 4.2', s: 'Spanish + plain summary', time: 'Mon' },
      { t: 'Reading list for the design system rewrite', s: '8 articles, ranked', time: 'Mon' },
    ]},
    { h: 'Earlier', items: [
      { t: 'Investor update — March', s: 'Outline + first draft', time: 'Mar 28' },
      { t: 'Refactor: auth middleware', s: 'Plan + risk notes', time: 'Mar 22' },
    ]},
  ];
  return (
    <div className="screen-enter">
      <div className="search">
        <I.search size={18} color="var(--muted)" />
        <input placeholder="Search your conversations" />
      </div>
      <div className="filter-row">
        {filters.map(f => (
          <button key={f} className={`filter-chip ${active === f ? 'active' : ''}`} onClick={() => setActive(f)}>{f}</button>
        ))}
      </div>
      {groups.map((g, gi) => (
        <div key={gi} className="lib-group">
          <div className="lib-group-h">{g.h}</div>
          {g.items.map((r, i) => (
            <button key={i} className="recent">
              <span className="dot" />
              <div className="body">
                <div className="t">{r.t}</div>
                <div className="s">{r.s}</div>
              </div>
              <span className="time">{r.time}</span>
            </button>
          ))}
        </div>
      ))}
    </div>
  );
}

// ─── Profile / Settings screen (comprehensive) ────────────────────
function ProfileScreen({ dark, setDark }) {
  const [notif, setNotif] = useState(true);
  const [memory, setMemory] = useState(true);
  const [training, setTraining] = useState(false);
  const [haptics, setHaptics] = useState(true);
  const [autoVoice, setAutoVoice] = useState(false);
  const [hey, setHey] = useState(true);

  const Section = ({ title, children }) => (
    <>
      <div className="lib-group-h" style={{ padding: '14px 24px 6px' }}>{title}</div>
      <div className="settings-list" style={{ marginTop: 0, marginBottom: 14 }}>{children}</div>
    </>
  );
  const Row = ({ icon, label, value, toggle, onToggle, danger }) => {
    const Ic = I[icon];
    return (
      <div className="setting-row">
        <span className="ic" style={danger ? { background: '#F4D9CD', color: '#8C2A12' } : {}}><Ic size={18} /></span>
        <span className="label" style={danger ? { color: '#8C2A12' } : {}}>{label}</span>
        {value && <span className="value">{value}</span>}
        {toggle !== undefined && <button className={`toggle ${toggle ? 'on' : ''}`} onClick={onToggle} />}
        {value !== undefined && toggle === undefined && <I.chevron size={16} color="var(--muted-2)" />}
        {value === undefined && toggle === undefined && <I.chevron size={16} color="var(--muted-2)" />}
      </div>
    );
  };

  return (
    <div className="screen-enter" style={{ paddingBottom: 24 }}>
      <div className="profile-card">
        <div className="avatar-lg">A</div>
        <div style={{ flex: 1, minWidth: 0 }}>
          <div className="name">Avery Chen</div>
          <div className="email">avery.chen@studio.co</div>
        </div>
        <button className="icon-btn"><I.chevron size={18} color="var(--muted)" /></button>
      </div>

      <div className="plan-card">
        <span className="pill-tag">Pro</span>
        <div className="pl-title">More from Claude</div>
        <div className="pl-sub">Higher limits, priority access, projects.</div>
        <button className="pl-cta">Manage plan <I.chevron size={14} /></button>
      </div>

      <Section title="Account">
        <Row icon="user"  label="Profile"        value="Avery Chen" />
        <Row icon="lock"  label="Sign in & security" />
        <Row icon="info"  label="Subscription"   value="Pro · monthly" />
        <Row icon="grid"  label="Workspaces"     value="2" />
      </Section>

      <Section title="Models & tools">
        <Row icon="sparkle" label="Default model"  value="Claude 2.5 Sonnet" />
        <Row icon="grid"    label="Claude Code"    value="Connected" />
        <Row icon="image"   label="Claude Design"  value="On" />
        <Row icon="book"    label="Research depth" value="Balanced" />
        <Row icon="attach"  label="Connected apps" value="Gmail, Drive, GitHub +3" />
      </Section>

      <Section title="Voice & Hey Claude">
        <Row icon="voice" label="Voice"             value="Aria" />
        <Row icon="mic"   label='"Hey Claude" wake' toggle={hey} onToggle={() => setHey(!hey)} />
        <Row icon="mic"   label="Auto-listen on open" toggle={autoVoice} onToggle={() => setAutoVoice(!autoVoice)} />
        <Row icon="voice" label="Speech rate"       value="Normal" />
        <Row icon="voice" label="Language"          value="English (US)" />
      </Section>

      <Section title="Personalization">
        <Row icon="sparkle" label="Memory"        toggle={memory} onToggle={() => setMemory(!memory)} />
        <Row icon="edit"    label="Custom instructions" value="Edit" />
        <Row icon="user"    label="Tone & style"      value="Friendly, concise" />
        <Row icon="pin"     label="Saved prompts"      value="12" />
      </Section>

      <Section title="Appearance">
        <Row icon="moon"  label="Theme"        value="System" />
        <Row icon="moon"  label="Dark mode"    toggle={dark}    onToggle={() => setDark(!dark)} />
        <Row icon="grid"  label="Text size"    value="Medium" />
        <Row icon="grid"  label="Density"      value="Comfortable" />
      </Section>

      <Section title="Notifications & sound">
        <Row icon="bell"  label="Push notifications" toggle={notif}   onToggle={() => setNotif(!notif)} />
        <Row icon="bell"  label="Reply ready"        value="Sound + vibrate" />
        <Row icon="bell"  label="Haptics"            toggle={haptics} onToggle={() => setHaptics(!haptics)} />
      </Section>

      <Section title="Privacy & data">
        <Row icon="lock"  label="Improve Claude with chats" toggle={training} onToggle={() => setTraining(!training)} />
        <Row icon="library" label="Chat history"  value="On · 30 days" />
        <Row icon="library" label="Export data" />
        <Row icon="lock"    label="App lock"       value="Off" />
        <Row icon="info"    label="Privacy policy" />
        <Row icon="close"   label="Delete account" danger />
      </Section>

      <Section title="About">
        <Row icon="info" label="Version"      value="2026.5.0" />
        <Row icon="info" label="What's new" />
        <Row icon="info" label="Help & support" />
        <Row icon="info" label="Acknowledgements" />
      </Section>
    </div>
  );
}

// ─── Voice mode (full-screen orb) ─────────────────────────────────
function VoiceScreen({ onBack }) {
  return (
    <div className="screen-enter" style={{ flex: 1, display: 'flex', flexDirection: 'column', position: 'relative', height: '100%' }}>
      <div className="topbar">
        <button className="icon-btn" onClick={onBack}><I.back size={22} /></button>
        <div className="topbar-title"><span style={{ fontFamily: 'var(--font-serif)', fontSize: 18 }}>Voice</span></div>
        <button className="icon-btn"><I.more size={22} /></button>
      </div>
      <div style={{ flex: 1, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', padding: 24, gap: 24 }}>
        <div style={{
          width: 220, height: 220, borderRadius: '50%',
          background: 'radial-gradient(circle at 30% 30%, #EFD9CD 0%, #C96442 55%, #6B2D17 100%)',
          boxShadow: '0 30px 80px rgba(201,100,66,0.45), inset 0 -20px 40px rgba(107,45,23,0.4), inset 0 20px 40px rgba(255,255,255,0.25)',
          animation: 'voiceOrb 3.4s ease-in-out infinite',
        }} />
        <style>{`@keyframes voiceOrb {
          0%,100% { transform: scale(1); }
          50% { transform: scale(1.04); }
        }`}</style>
        <div style={{ fontFamily: 'var(--font-serif)', fontSize: 26, color: 'var(--ink)', textAlign: 'center', maxWidth: 280, lineHeight: 1.25 }}>
          "Read me the gist of the Q3 board memo."
        </div>
        <div style={{ fontSize: 13, color: 'var(--muted)' }}>Speaking · Aria</div>
      </div>
      <div style={{ padding: '0 24px 28px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <button className="hc-action" style={{ background: 'var(--bg-2)', color: 'var(--ink)', border: '1px solid var(--line)' }}>
          <I.edit size={20} />
        </button>
        <button className="hc-action primary" style={{ position: 'relative' }}>
          <I.mic size={28} color="#fff" />
        </button>
        <button className="hc-action" style={{ background: 'var(--bg-2)', color: 'var(--ink)', border: '1px solid var(--line)' }} onClick={onBack}>
          <I.close size={20} />
        </button>
      </div>
    </div>
  );
}

// ─── Claude Design (artifact preview) ─────────────────────────────
function DesignScreen({ onBack }) {
  return (
    <div className="screen-enter" style={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
      <div className="chat-header">
        <button className="icon-btn" onClick={onBack}><I.back size={22} /></button>
        <div className="title">Pricing page mock</div>
        <button className="icon-btn"><I.more size={22} /></button>
      </div>
      <div style={{ padding: '8px 16px', display: 'flex', gap: 6 }}>
        <button className="filter-chip active">Preview</button>
        <button className="filter-chip">Code</button>
        <button className="filter-chip">Versions</button>
      </div>
      <div style={{ flex: 1, padding: 16, background: 'var(--bg-2)', overflow: 'auto' }} className="scroll">
        <div style={{ background: '#FBF8F2', borderRadius: 14, padding: 20, color: '#1F1D1A', boxShadow: 'var(--shadow-md)' }}>
          <div style={{ fontFamily: 'Instrument Serif, serif', fontSize: 26, lineHeight: 1.05, marginBottom: 6 }}>Pricing, simplified.</div>
          <div style={{ fontSize: 12, color: '#8A857C', marginBottom: 14 }}>Three plans. Same core. Pick what fits.</div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: 8 }}>
            {[
              { n: 'Starter', p: '$0',  c: '#ECE6DA' },
              { n: 'Pro',     p: '$18', c: '#EFD9CD' },
              { n: 'Team',    p: '$48', c: '#DCE2D2' },
            ].map((x,i) => (
              <div key={i} style={{ background: x.c, borderRadius: 10, padding: 10 }}>
                <div style={{ fontSize: 11, fontWeight: 600 }}>{x.n}</div>
                <div style={{ fontFamily: 'Instrument Serif, serif', fontSize: 22 }}>{x.p}</div>
                <div style={{ fontSize: 9, color: '#6B665D' }}>per month</div>
              </div>
            ))}
          </div>
          <div style={{ marginTop: 14, height: 8, background: '#ECE6DA', borderRadius: 4 }} />
          <div style={{ marginTop: 6, height: 8, width: '70%', background: '#ECE6DA', borderRadius: 4 }} />
        </div>
        <div style={{ marginTop: 14, fontSize: 12.5, color: 'var(--muted)', textAlign: 'center' }}>
          Generated with Claude Design · v3 · 2s ago
        </div>
      </div>
      <div className="composer-wrap">
        <div className="composer">
          <textarea placeholder="Ask Claude to refine…" rows={1} />
          <button className="send-btn accent"><I.arrowup size={20} color="#fff" /></button>
        </div>
      </div>
    </div>
  );
}

// ─── Claude Code (live build preview) ─────────────────────────────
function CodeScreen({ onBack }) {
  const lines = [
    { c: '// app/api/checkout/route.ts', m: 'comment' },
    { c: 'export async function POST(req: Request) {' },
    { c: '  const { items } = await req.json();' },
    { c: '  const total = items.reduce((s, i) =>' },
    { c: '    s + i.price * i.qty, 0);' },
    { c: '  return Response.json({ total });' },
    { c: '}' },
  ];
  return (
    <div className="screen-enter" style={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
      <div className="chat-header">
        <button className="icon-btn" onClick={onBack}><I.back size={22} /></button>
        <div className="title">checkout/route.ts</div>
        <button className="icon-btn"><I.more size={22} /></button>
      </div>
      <div style={{ padding: '8px 16px', display: 'flex', gap: 6 }}>
        <button className="filter-chip active">Diff</button>
        <button className="filter-chip">Files (3)</button>
        <button className="filter-chip">Run</button>
      </div>
      <div style={{ flex: 1, padding: 16, background: '#1F1D1A', overflow: 'auto', fontFamily: 'var(--font-mono)', fontSize: 12.5, lineHeight: 1.6, color: '#F4EFE6' }} className="scroll">
        {lines.map((l, i) => (
          <div key={i} style={{ display: 'flex', gap: 12 }}>
            <span style={{ color: 'rgba(244,239,230,0.35)', width: 18, textAlign: 'right', flexShrink: 0 }}>{i+1}</span>
            <span style={{ color: l.m === 'comment' ? '#9A948A' : '#F4EFE6' }}>{l.c}</span>
          </div>
        ))}
        <div style={{ marginTop: 16, padding: 12, background: 'rgba(201,100,66,0.18)', borderRadius: 10, color: '#EFD9CD', fontFamily: 'var(--font-sans)', fontSize: 12 }}>
          <strong>Claude:</strong> Added the checkout endpoint. Want me to wire the cart store next?
        </div>
      </div>
      <div className="composer-wrap">
        <div className="composer">
          <textarea placeholder="Ask Claude Code…" rows={1} />
          <button className="send-btn accent"><I.arrowup size={20} color="#fff" /></button>
        </div>
      </div>
    </div>
  );
}

// ─── Projects screen ──────────────────────────────────────────────
function ProjectsScreen() {
  const projects = [
    { n: 'Studio website rewrite', s: '12 chats · 3 files',  c: '#EFD9CD', i: 'sparkle' },
    { n: 'Q3 board prep',          s: '4 chats · 2 docs',    c: '#DCE2D2', i: 'book' },
    { n: 'Bedtime stories',        s: '8 chats',             c: '#E8DDC9', i: 'edit' },
    { n: 'Auth refactor',          s: '6 chats · 18 files',  c: '#DDD7CC', i: 'grid' },
  ];
  return (
    <div className="screen-enter" style={{ paddingBottom: 16 }}>
      <div style={{ padding: '8px 24px 14px' }}>
        <div style={{ fontFamily: 'var(--font-serif)', fontSize: 30, lineHeight: 1.05, color: 'var(--ink)' }}>Projects</div>
        <div style={{ color: 'var(--muted)', fontSize: 14, marginTop: 4 }}>Group chats, files, and instructions by topic.</div>
      </div>
      <button className="recent" style={{ margin: '0 12px 12px', padding: '14px', background: 'var(--accent-soft)' }}>
        <I.plus size={18} color="var(--accent-ink)" />
        <div className="body"><div className="t" style={{ color: 'var(--accent-ink)' }}>New project</div></div>
      </button>
      <div className="recents" style={{ padding: '0 12px' }}>
        {projects.map((p, i) => {
          const Ic = I[p.i];
          return (
            <button key={i} className="recent" style={{ padding: 14 }}>
              <div style={{ width: 40, height: 40, borderRadius: 10, background: p.c, display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0 }}>
                <Ic size={18} color="#1F1D1A" />
              </div>
              <div className="body" style={{ marginLeft: 4 }}>
                <div className="t">{p.n}</div>
                <div className="s">{p.s}</div>
              </div>
              <I.chevron size={16} color="var(--muted-2)" />
            </button>
          );
        })}
      </div>
    </div>
  );
}

// ─── Drawer (chat history) ───────────────────────────────────────
function Drawer({ onClose, onPick }) {
  const items = [
    { t: 'Launch announcement copy', s: 'Just now', pinned: true },
    { t: 'Q3 roadmap synthesis', s: '1h ago' },
    { t: 'CSS grid vs flex', s: 'Yesterday' },
    { t: 'Translation: clause 4.2', s: 'Mon' },
    { t: 'Reading list — DS rewrite', s: 'Mon' },
    { t: 'Investor update — March', s: 'Mar 28' },
  ];
  return (
    <>
      <div className="drawer-backdrop" onClick={onClose} />
      <div className="drawer">
        <div className="topbar" style={{ paddingLeft: 8 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <div style={{
              width: 30, height: 30, borderRadius: 8,
              background: 'var(--accent)', color: '#fff',
              display: 'inline-flex', alignItems: 'center', justifyContent: 'center',
            }}><I.logo size={16} color="#fff" /></div>
            <div style={{ fontFamily: 'var(--font-serif)', fontSize: 20 }}>Claude</div>
          </div>
          <button className="icon-btn" onClick={onClose}><I.close size={22} /></button>
        </div>

        <div style={{ padding: '6px 12px 12px' }}>
          <button className="recent" style={{
            background: 'var(--accent-soft)', color: 'var(--accent-ink)', justifyContent: 'flex-start', gap: 10,
          }}>
            <I.plus size={18} />
            <div className="body" style={{ color: 'var(--accent-ink)' }}>
              <div className="t" style={{ color: 'var(--accent-ink)' }}>New conversation</div>
            </div>
          </button>
        </div>

        <div className="search" style={{ marginTop: 0 }}>
          <I.search size={18} color="var(--muted)" />
          <input placeholder="Search" />
        </div>

        <div style={{ flex: 1, overflowY: 'auto', padding: '0 12px 12px' }} className="scroll">
          <div className="lib-group-h">Pinned</div>
          {items.filter(i => i.pinned).map((r, i) => (
            <button key={i} className="recent" onClick={onPick}>
              <I.pin size={14} color="var(--accent)" />
              <div className="body"><div className="t">{r.t}</div><div className="s">{r.s}</div></div>
            </button>
          ))}
          <div className="lib-group-h" style={{ marginTop: 8 }}>Recent</div>
          {items.filter(i => !i.pinned).map((r, i) => (
            <button key={i} className="recent" onClick={onPick}>
              <span className="dot" style={{ opacity: 0.4 }} />
              <div className="body"><div className="t">{r.t}</div><div className="s">{r.s}</div></div>
            </button>
          ))}
        </div>

        <div style={{ borderTop: '1px solid var(--line)', padding: 12, display: 'flex', alignItems: 'center', gap: 12 }}>
          <div className="avatar-lg" style={{ width: 36, height: 36, fontSize: 15 }}>A</div>
          <div style={{ flex: 1 }}>
            <div style={{ fontSize: 14, fontWeight: 500 }}>Avery Chen</div>
            <div style={{ fontSize: 12, color: 'var(--muted)' }}>Pro plan</div>
          </div>
          <button className="icon-btn"><I.more size={20} /></button>
        </div>
      </div>
    </>
  );
}

// ─── Home-screen widget (Android launcher widget mock) ───────────
function WidgetMock({ size = 'med' }) {
  const W = size === 'lg' ? 320 : size === 'sm' ? 160 : 320;
  const H = size === 'lg' ? 220 : size === 'sm' ? 160 : 140;
  return (
    <div style={{
      width: W, height: H,
      background: 'linear-gradient(135deg, #FBF8F2 0%, #EFD9CD 100%)',
      borderRadius: 28, padding: 18,
      boxShadow: '0 12px 40px rgba(0,0,0,0.25)',
      display: 'flex', flexDirection: 'column', justifyContent: 'space-between',
      position: 'relative', overflow: 'hidden',
    }}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
          <div style={{ width: 26, height: 26, borderRadius: 8, background: '#C96442', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
            <I.logo size={14} color="#fff" />
          </div>
          <div style={{ fontFamily: 'Instrument Serif, serif', fontSize: 18, color: '#1F1D1A' }}>Claude</div>
        </div>
        <I.sparkle size={14} color="#C96442" />
      </div>

      {size !== 'sm' && (
        <div style={{ fontFamily: 'Instrument Serif, serif', fontSize: size === 'lg' ? 24 : 20, color: '#1F1D1A', lineHeight: 1.15, fontStyle: 'italic' }}>
          {size === 'lg' ? '"Summarize the Q3 memo and pull out three risks."' : 'Ask anything.'}
        </div>
      )}

      <div style={{ display: 'flex', gap: 6 }}>
        <button style={{ flex: 1, padding: '8px 10px', background: '#1F1D1A', color: '#FBF8F2', borderRadius: 100, fontSize: 11, fontWeight: 500, border: 'none', display: 'inline-flex', alignItems: 'center', gap: 5, justifyContent: 'center' }}>
          <I.edit size={12} color="#FBF8F2" /> Ask
        </button>
        <button style={{ width: 34, height: 34, background: '#C96442', borderRadius: '50%', border: 'none', display: 'inline-flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0 }}>
          <I.mic size={14} color="#fff" />
        </button>
        {size === 'lg' && (
          <button style={{ width: 34, height: 34, background: 'rgba(31,29,26,0.08)', borderRadius: '50%', border: 'none', display: 'inline-flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0 }}>
            <I.image size={14} color="#1F1D1A" />
          </button>
        )}
      </div>
    </div>
  );
}

// ─── Android home screen showing the widget on a wallpaper ───────
function HomeWidgetScreen() {
  return (
    <div style={{
      height: '100%', width: '100%',
      background: 'linear-gradient(160deg, #2A1F18 0%, #4A2E22 50%, #6B3A28 100%)',
      padding: 18,
      display: 'flex', flexDirection: 'column', gap: 14,
    }}>
      {/* date */}
      <div style={{ color: '#fff', textAlign: 'center', marginTop: 12 }}>
        <div style={{ fontFamily: 'Instrument Serif, serif', fontSize: 56, lineHeight: 1, fontWeight: 300 }}>9:41</div>
        <div style={{ fontSize: 13, opacity: 0.85, marginTop: 4 }}>Saturday, May 9</div>
      </div>
      <div style={{ flex: 1 }} />
      {/* widget */}
      <div style={{ display: 'flex', justifyContent: 'center' }}>
        <WidgetMock size="med" />
      </div>
      {/* dock */}
      <div style={{
        background: 'rgba(255,255,255,0.12)', backdropFilter: 'blur(20px)',
        borderRadius: 24, padding: 10, display: 'flex', justifyContent: 'space-around',
        marginTop: 8,
      }}>
        {['#C96442', '#3B6B98', '#5A7A4F', '#C9A442'].map((c, i) => (
          <div key={i} style={{ width: 44, height: 44, borderRadius: 12, background: c }} />
        ))}
      </div>
    </div>
  );
}

// ─── Galaxy Watch ─────────────────────────────────────────────────
function GalaxyWatch({ state = 'idle' }) {
  const D = 240;
  return (
    <div style={{
      width: D, height: D, borderRadius: '50%',
      background: '#000', position: 'relative',
      border: '12px solid #1a1815',
      boxShadow: '0 30px 60px rgba(0,0,0,0.4), inset 0 0 0 1px rgba(255,255,255,0.05)',
    }}>
      {/* side buttons */}
      <div style={{ position: 'absolute', right: -16, top: 60, width: 6, height: 24, background: '#1a1815', borderRadius: 2 }} />
      <div style={{ position: 'absolute', right: -16, top: 156, width: 6, height: 24, background: '#1a1815', borderRadius: 2 }} />
      <div style={{
        position: 'absolute', inset: 0, borderRadius: '50%',
        overflow: 'hidden', display: 'flex', flexDirection: 'column',
        background: state === 'wake'
          ? 'radial-gradient(circle at 50% 100%, #6B2D17 0%, #1F0E08 70%)'
          : '#0A0907',
      }}>
        {state === 'idle' && <WatchHomeFace />}
        {state === 'reply' && <WatchReply />}
        {state === 'wake' && <WatchWake />}
      </div>
    </div>
  );
}

function WatchHomeFace() {
  return (
    <div style={{ flex: 1, padding: 28, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', gap: 8, color: '#F4EFE6' }}>
      <div style={{ fontSize: 11, opacity: 0.7, letterSpacing: 0.5 }}>SAT · MAY 9</div>
      <div style={{ fontFamily: 'Instrument Serif, serif', fontSize: 42, lineHeight: 1, fontWeight: 300 }}>9:41</div>
      <div style={{ marginTop: 6, padding: '6px 12px', background: 'rgba(201,100,66,0.18)', border: '1px solid rgba(201,100,66,0.4)', borderRadius: 100, fontSize: 10, color: '#EFD9CD', display: 'inline-flex', alignItems: 'center', gap: 5 }}>
        <span style={{ width: 5, height: 5, background: '#C96442', borderRadius: '50%' }} /> Claude · 2 replies
      </div>
      <div style={{ marginTop: 4, display: 'flex', gap: 6 }}>
        {['mic','sparkle','book'].map((n,i) => {
          const Ic = I[n];
          return (
            <div key={i} style={{ width: 28, height: 28, borderRadius: '50%', background: i === 0 ? '#C96442' : 'rgba(255,255,255,0.08)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
              <Ic size={13} color={i === 0 ? '#fff' : '#EFD9CD'} />
            </div>
          );
        })}
      </div>
    </div>
  );
}

function WatchReply() {
  return (
    <div style={{ flex: 1, padding: 22, display: 'flex', flexDirection: 'column', gap: 6, color: '#F4EFE6' }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
        <div style={{ width: 16, height: 16, borderRadius: '50%', background: '#C96442', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
          <I.logo size={9} color="#fff" />
        </div>
        <div style={{ fontSize: 10, opacity: 0.7 }}>Claude · now</div>
      </div>
      <div style={{ fontSize: 12, lineHeight: 1.35, marginTop: 2 }}>
        Tomorrow at 2 works for both. Want me to send a hold?
      </div>
      <div style={{ marginTop: 'auto', display: 'flex', gap: 4 }}>
        <button style={{ flex: 1, padding: '6px 8px', background: '#C96442', borderRadius: 100, color: '#fff', fontSize: 10, border: 'none', fontWeight: 500 }}>Send</button>
        <button style={{ width: 28, height: 28, borderRadius: '50%', background: 'rgba(255,255,255,0.08)', border: 'none', display: 'inline-flex', alignItems: 'center', justifyContent: 'center' }}>
          <I.mic size={12} color="#EFD9CD" />
        </button>
      </div>
    </div>
  );
}

function WatchWake() {
  return (
    <div style={{ flex: 1, padding: 22, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', gap: 10, color: '#fff' }}>
      <div style={{ fontSize: 9, letterSpacing: 1, opacity: 0.7 }}>LISTENING</div>
      <div style={{ display: 'flex', gap: 3, alignItems: 'center', height: 26 }}>
        {[10,16,22,18,12].map((h,i) => (
          <div key={i} style={{ width: 3, height: h, borderRadius: 2, background: 'linear-gradient(180deg,#EFD9CD,#C96442)', animation: `hc-bar 0.9s ease-in-out infinite ${i*0.07}s` }} />
        ))}
      </div>
      <div style={{ fontFamily: 'Instrument Serif, serif', fontSize: 13, textAlign: 'center', lineHeight: 1.3, padding: '0 6px' }}>
        "Set a reminder for the meeting."
      </div>
    </div>
  );
}

// ─── App shell (one phone) ────────────────────────────────────────
function PhoneApp({ initialTab = 'home', initialDark = false, label }) {
  const [tab, setTab] = useState(initialTab);
  const [drawer, setDrawer] = useState(false);
  const [dark, setDark] = useState(initialDark);

  const screens = {
    home:     <HomeScreen onOpenChat={() => setTab('chat')} />,
    chat:     <ChatScreen onBack={() => setTab('home')} />,
    library:  <LibraryScreen />,
    projects: <ProjectsScreen />,
    profile:  <ProfileScreen dark={dark} setDark={setDark} />,
    voice:    <VoiceScreen onBack={() => setTab('home')} />,
    design:   <DesignScreen onBack={() => setTab('chat')} />,
    code:     <CodeScreen onBack={() => setTab('chat')} />,
  };
  const titles = { home: 'Claude', chat: 'Claude', library: 'Library', projects: 'Projects', profile: 'You', voice: 'Voice', design: 'Design', code: 'Code' };
  const hideTopBar = ['chat', 'voice', 'design', 'code'].includes(tab);
  const hideTabBar = ['voice', 'design', 'code'].includes(tab);

  return (
    <div className="app" data-theme={dark ? 'dark' : 'light'} data-screen-label={label}>
      {!hideTopBar && <TopBar onMenu={() => setDrawer(true)} title={titles[tab]} />}
      <div style={{ flex: 1, overflowY: 'auto', position: 'relative' }} className="scroll">
        {screens[tab]}
      </div>
      {!hideTabBar && <TabBar active={tab} onChange={setTab} />}
      {drawer && <Drawer onClose={() => setDrawer(false)} onPick={() => { setDrawer(false); setTab('chat'); }} />}
    </div>
  );
}

// ─── Hey Claude wake overlay (Gemini-style) ──────────────────────
function HeyClaudeOverlay({ onClose, transcript, hints }) {
  return (
    <>
      {/* Edge lighting — rotating gradient ring with masked center */}
      <div className="hc-edge" aria-hidden="true">
        <div className="hc-mask" />
      </div>
      {/* Tinted overlay + popup content */}
      <div className="hc-root" onClick={onClose}>
        <div className="hc-caption">
          <span className="hc-cap-dot" />
          Listening
        </div>
        <div className="hc-content" onClick={e => e.stopPropagation()}>
          <div className="hc-transcript">
            {transcript ? (
              <>
                {transcript}
                <span className="pending"> …</span>
              </>
            ) : (
              <span style={{ opacity: 0.85 }}>Hi Avery — what can I help with?</span>
            )}
          </div>

          <div className="hc-viz" aria-hidden="true">
            <span /><span /><span /><span /><span /><span /><span /><span /><span /><span />
          </div>

          {hints && hints.length > 0 && (
            <div className="hc-hint-row">
              {hints.map((h, i) => (
                <button key={i} className="hc-hint">{h}</button>
              ))}
            </div>
          )}

          <div className="hc-actions">
            <button className="hc-action" aria-label="Keyboard">
              <I.edit size={20} color="#fff" />
            </button>
            <button className="hc-action primary" aria-label="Listening">
              <I.mic size={28} color="#fff" />
            </button>
            <button className="hc-action" aria-label="Close" onClick={onClose}>
              <I.close size={20} color="#fff" />
            </button>
          </div>
        </div>
      </div>
    </>
  );
}

// ─── Phone with Android frame ────────────────────────────────────
function Phone({ initialTab, initialDark, label, hey = false, transcript = '', hints, showTrigger = false }) {
  const W = 380, H = 800;
  const [wake, setWake] = useState(hey);
  const [tx, setTx] = useState(transcript);

  // simulate transcript typing once activated
  useEffect(() => {
    if (!wake) { setTx(transcript); return; }
    if (!transcript) return;
    let i = 0;
    setTx('');
    const id = setInterval(() => {
      i++;
      setTx(transcript.slice(0, i));
      if (i >= transcript.length) clearInterval(id);
    }, 38);
    return () => clearInterval(id);
  }, [wake, transcript]);

  return (
    <div data-theme={initialDark ? 'dark' : 'light'} style={{
      width: W, height: H, borderRadius: 44,
      background: initialDark ? '#0E0C09' : '#FBF8F2',
      border: '10px solid #1a1815',
      boxShadow: '0 30px 80px rgba(0,0,0,0.35), inset 0 0 0 1px rgba(255,255,255,0.04)',
      overflow: 'hidden', display: 'flex', flexDirection: 'column',
      position: 'relative',
    }}>
      {/* status bar */}
      <div style={{
        height: 36, flexShrink: 0,
        background: initialDark ? '#16140F' : '#F4EFE6',
        display: 'flex', alignItems: 'center', justifyContent: 'space-between',
        padding: '0 20px',
        fontSize: 13, fontWeight: 500,
        color: initialDark ? '#F1ECE2' : '#1F1D1A',
        position: 'relative',
      }}>
        <span style={{ fontVariantNumeric: 'tabular-nums' }}>9:41</span>
        <div style={{
          position: 'absolute', left: '50%', top: 8, transform: 'translateX(-50%)',
          width: 22, height: 22, borderRadius: '50%', background: '#0a0908',
        }} />
        <div style={{ display: 'flex', gap: 5, alignItems: 'center' }}>
          <svg width="14" height="10" viewBox="0 0 14 10" fill="currentColor"><path d="M0 8h2v2H0zm4-2h2v4H4zm4-3h2v7H8zm4-3h2v10h-2z"/></svg>
          <svg width="14" height="10" viewBox="0 0 14 10" fill="currentColor"><path d="M7 0a7 7 0 0 1 5 2.1L7 7 2 2.1A7 7 0 0 1 7 0zm0 5l3-3a4.3 4.3 0 0 0-6 0l3 3z"/></svg>
          <svg width="22" height="11" viewBox="0 0 22 11" fill="none" stroke="currentColor" strokeWidth="1.2"><rect x="0.5" y="0.5" width="18" height="10" rx="2.5"/><rect x="2" y="2" width="14" height="7" rx="1.2" fill="currentColor"/><rect x="20" y="3.5" width="1.5" height="4" rx="0.5" fill="currentColor"/></svg>
        </div>
      </div>
      <div style={{ flex: 1, overflow: 'hidden', position: 'relative' }}>
        <PhoneApp initialTab={initialTab} initialDark={initialDark} label={label} />
      </div>
      {wake && (
        <div style={{ position: 'absolute', inset: 0, zIndex: 200, pointerEvents: 'auto', borderRadius: 34, overflow: 'hidden' }}>
          <HeyClaudeOverlay onClose={() => setWake(false)} transcript={tx} hints={hints} />
        </div>
      )}
      {/* gesture bar */}
      <div style={{ height: 18, flexShrink: 0, background: initialDark ? '#16140F' : '#F4EFE6', display: 'flex', alignItems: 'flex-end', justifyContent: 'center', paddingBottom: 4 }}>
        <div style={{ width: 110, height: 4, borderRadius: 2, background: initialDark ? '#F1ECE2' : '#1F1D1A', opacity: 0.7 }} />
      </div>
      {showTrigger && !wake && (
        <button className="hc-trigger" onClick={() => setWake(true)}>
          <span className="dot" />
          Try "Hey Claude"
        </button>
      )}
    </div>
  );
}

// ─── Canvas of all screens ─────────────────────────────────────────
function Canvas() {
  const screens = [
    { t: 'Home',          tab: 'home',     dark: false, showTrigger: true },
    { t: 'Chat',          tab: 'chat',     dark: false, showTrigger: true },
    { t: 'Library',       tab: 'library',  dark: false },
    { t: 'Projects',      tab: 'projects', dark: false },
    { t: 'Settings',      tab: 'profile',  dark: false },
    { t: 'Voice mode',    tab: 'voice',    dark: false },
    { t: 'Claude Design', tab: 'design',   dark: false },
    { t: 'Claude Code',   tab: 'code',     dark: false },
    { t: 'Hey Claude',    tab: 'home',     dark: false, hey: true,
      transcript: 'Draft a short reply to Maya about Friday',
      hints: ['Use my friendly tone', 'Suggest two times', 'Keep it under 4 lines'] },
    { t: 'Wake · Listening', tab: 'home',  dark: true, hey: true,
      transcript: '',
      hints: ['What\u2019s on my calendar?', 'Summarize the doc', 'Read my last message'] },
    { t: 'Home · Dark',   tab: 'home',     dark: true  },
    { t: 'Settings · Dark', tab: 'profile', dark: true },
  ];
  return (
    <div className="cx-grid">
      <div style={{ maxWidth: 1320, margin: '0 auto' }}>
        <div style={{ color: '#E8E2D2', fontFamily: 'Instrument Serif, serif', fontSize: 56, lineHeight: 1, letterSpacing: '-0.01em', marginBottom: 6 }}>
          Claude — Android
        </div>
        <div style={{ color: '#9A948A', fontFamily: 'Geist, system-ui, sans-serif', fontSize: 15, marginBottom: 36, maxWidth: 640 }}>
          AI assistant — Gemini-style information architecture, Claude visual identity.
          The "Hey Claude" wake popup adds animated edge lighting around the phone, a live transcript, and three contextual follow-ups.
          Tap <span style={{ background: '#1a1815', color: '#F4EFE6', padding: '2px 8px', borderRadius: 100, fontSize: 12, fontWeight: 500 }}>Try "Hey Claude"</span> on any frame below.
        </div>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 48, justifyItems: 'center' }}>
          {screens.map((s, i) => (
            <div key={i} style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 14 }}>
              <Phone
                initialTab={s.tab}
                initialDark={s.dark}
                hey={s.hey}
                transcript={s.transcript}
                hints={s.hints}
                showTrigger={s.showTrigger}
                label={`${String(i+1).padStart(2,'0')} ${s.t}`}
              />
              <div style={{ color: '#C7C0AF', fontFamily: 'Geist, system-ui, sans-serif', fontSize: 13, letterSpacing: '0.04em', textTransform: 'uppercase' }}>{s.t}</div>
            </div>
          ))}
        </div>

        {/* Widget + Galaxy watch row */}
        <div style={{ marginTop: 80, color: '#E8E2D2', fontFamily: 'Instrument Serif, serif', fontSize: 36, letterSpacing: '-0.01em' }}>
          Surfaces
        </div>
        <div style={{ color: '#9A948A', fontFamily: 'Geist, system-ui, sans-serif', fontSize: 14, marginBottom: 28 }}>
          Home-screen widget and Galaxy Watch companion.
        </div>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 48, justifyItems: 'center', alignItems: 'end' }}>
          {/* Widget on launcher */}
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 14 }}>
            <div style={{
              width: 320, height: 680, borderRadius: 40,
              background: '#1a1815', border: '8px solid #1a1815',
              boxShadow: '0 30px 80px rgba(0,0,0,0.35)', overflow: 'hidden',
            }}>
              <HomeWidgetScreen />
            </div>
            <div style={{ color: '#C7C0AF', fontFamily: 'Geist', fontSize: 13, letterSpacing: '0.04em', textTransform: 'uppercase' }}>Launcher widget</div>
          </div>
          {/* Standalone widget sizes */}
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 14 }}>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 18, alignItems: 'center' }}>
              <WidgetMock size="lg" />
              <WidgetMock size="med" />
            </div>
            <div style={{ color: '#C7C0AF', fontFamily: 'Geist', fontSize: 13, letterSpacing: '0.04em', textTransform: 'uppercase' }}>Widget · 4×2 / 4×3</div>
          </div>
          {/* Galaxy Watches */}
          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 14 }}>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 24, alignItems: 'center' }}>
              <GalaxyWatch state="idle" />
              <GalaxyWatch state="reply" />
              <GalaxyWatch state="wake" />
            </div>
            <div style={{ color: '#C7C0AF', fontFamily: 'Geist', fontSize: 13, letterSpacing: '0.04em', textTransform: 'uppercase' }}>Galaxy Watch</div>
          </div>
        </div>
      </div>
    </div>
  );
}

Object.assign(window, { Canvas, Phone, PhoneApp, HomeScreen, ChatScreen, LibraryScreen, ProfileScreen, ProjectsScreen, VoiceScreen, DesignScreen, CodeScreen, WidgetMock, HomeWidgetScreen, GalaxyWatch });

if (document.getElementById('root') && !window.__SKIP_DEFAULT_RENDER) {
  ReactDOM.createRoot(document.getElementById('root')).render(<Canvas />);
}
