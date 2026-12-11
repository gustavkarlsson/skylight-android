import math, pathlib, sys

# Reuse the theme, icons and helpers from gen.py (everything before the variants)
src = pathlib.Path(__file__).with_name("gen.py").read_text()
sys.argv = [sys.argv[0], sys.argv[1]]
exec(src[:src.index("V = {}")])
OUT = pathlib.Path(sys.argv[1]); OUT.mkdir(parents=True, exist_ok=True)

AMBER = "#FFD54F"

# ---- Forecast: 48 hourly points from Fri 22:00 ----
N = 48
def clock(t): return (22 + t) % 24
def dark(t):
    c = clock(t)
    return 0.1 if 10 <= c <= 13 else 0.5 if c in (9, 14) else 1.0
def weather(t):
    if t <= 3: return 0.45 + 0.15 * t
    if t <= 14: return 0.9
    if t <= 30: return 0.3
    if t <= 38: return 0.3 + (t - 30) * 0.07
    return 0.85
def kp(t):
    if 2 <= t <= 7: return 0.75
    if t >= 44: return 0.92
    return 0.6
SCORES = [round(min(dark(t), weather(t), kp(t), 0.85), 3) for t in range(N)]
SCORES[0] = 0.45
BEST = max(range(N), key=lambda t: SCORES[t])
SEL = 1  # Today 23:00
DAYS = ["Fri", "Sat", "Sun"]

def tlabel(t):
    d = (22 + t) // 24
    return f'{["Today", "Tomorrow", "Sun"][d]} {clock(t):02d}:00'

def level(s):
    return ("High", "#69F0AE") if s >= 0.66 else ("Medium", AMBER) if s >= 0.33 else ("Low", "#FF8A80") if s >= 0.08 else ("None", "#6F7977")

X0, X1 = 24, 388
W = X1 - X0
def xs(t): return X0 + W * t / (N - 1)
MIDNIGHTS = [t for t in range(N) if clock(t) == 0]

def stops(alpha=1.0):
    return "".join(f'<stop offset="{t / (N - 1):.3f}" stop-color="{scol(SCORES[t])}" stop-opacity="{alpha}"/>' for t in range(N))

def day_labels(y, color=ONV):
    o = []
    for t in MIDNIGHTS:
        o.append(f'<line x1="{xs(t):.1f}" y1="{y - 14}" x2="{xs(t):.1f}" y2="{y - 10}" stroke="{OUTLINE}"/>'
                 f'<text x="{xs(t) + 3:.1f}" y="{y}" font-size="11" fill="{color}">{DAYS[(22 + t) // 24]}</text>')
    return "".join(o)

def header(right=None):
    lv, c = level(SCORES[SEL])
    r = right if right is not None else ""
    return f'''<div style="display:flex;align-items:center;justify-content:space-between;padding:0 8px 6px 8px">
      <div><span style="font-size:16px;font-weight:500">{tlabel(SEL)}</span></div>{r}</div>'''

def best_chip():
    return f'''<div style="display:flex;align-items:center;gap:6px;padding:6px 12px 6px 8px;border-radius:8px;border:1px solid {OUTV};font-size:13px;color:{ON}">
      <svg width="16" height="16" viewBox="0 0 24 24"><path fill="#69F0AE" d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"/></svg>Best: Sun {clock(BEST):02d}:00</div>'''

def thumb_bar(x, y1, y2, color=ON):
    return f'<rect x="{x - 2:.1f}" y="{y1}" width="4" height="{y2 - y1}" rx="2" fill="{color}"/>'

def star(x, y, size=14, color="#69F0AE"):
    return f'<svg x="{x - size / 2:.1f}" y="{y - size / 2:.1f}" width="{size}" height="{size}" viewBox="0 0 24 24"><path fill="{color}" d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"/></svg>'

# ---- Time bar variants ----
def tb1():  # Heat track
    xb, xsel = xs(BEST), xs(SEL)
    return header() + f'''<svg width="412" height="80" style="display:block"><defs><linearGradient id="g">{stops()}</linearGradient></defs>
      {star(xb, 10)}<text x="{xb:.0f}" y="28" text-anchor="middle" font-size="10" fill="#69F0AE">BEST</text>
      <rect x="{X0}" y="36" width="{W}" height="10" rx="5" fill="url(#g)"/>
      {thumb_bar(xsel, 26, 56)}{day_labels(74)}</svg>'''

def tb2():  # Sparkline area
    H, top = 64, 18
    def yv(s): return top + H * (1 - s)
    pts = " ".join(f"{xs(t):.1f},{yv(s):.1f}" for t, s in enumerate(SCORES))
    xsel, xb = xs(SEL), xs(BEST)
    seps = "".join(f'<line x1="{xs(t):.1f}" y1="{top}" x2="{xs(t):.1f}" y2="{top + H}" stroke="{OUTV}" stroke-dasharray="2 3"/>' for t in MIDNIGHTS)
    return header(best_chip()) + f'''<svg width="412" height="118" style="display:block"><defs>
      <linearGradient id="g">{stops()}</linearGradient><linearGradient id="ga">{stops(0.35)}</linearGradient>
      <linearGradient id="fade" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#fff"/><stop offset="1" stop-color="#fff" stop-opacity=".15"/></linearGradient>
      <mask id="m"><rect width="412" height="118" fill="url(#fade)"/></mask></defs>
      {seps}
      <polygon points="{X0},{top + H} {pts} {X1},{top + H}" fill="url(#g)" mask="url(#m)" opacity=".45"/>
      <polyline points="{pts}" fill="none" stroke="url(#g)" stroke-width="2.5" stroke-linejoin="round"/>
      {star(xb, yv(SCORES[BEST]) - 12, 14)}
      <line x1="{xsel:.1f}" y1="{top - 6}" x2="{xsel:.1f}" y2="{top + H + 4}" stroke="{ON}" stroke-width="2"/>
      <circle cx="{xsel:.1f}" cy="{yv(SCORES[SEL]):.1f}" r="6" fill="{BG}" stroke="{ON}" stroke-width="2.5"/>
      {day_labels(top + H + 22)}</svg>'''

def tb3():  # Hour columns
    H, top = 60, 8
    cw = W / N
    cols = []
    for t, s in enumerate(SCORES):
        h = max(3, H * s)
        sel = t == SEL
        cols.append(f'<rect x="{X0 + t * cw + 0.75:.1f}" y="{top + H - h:.1f}" width="{cw - 1.5:.1f}" height="{h:.1f}" rx="1.5" fill="{scol(s)}" opacity="{1 if sel else .75}"/>')
    xsel = X0 + SEL * cw + cw / 2
    xb = X0 + BEST * cw + cw / 2
    return header(best_chip()) + f'''<svg width="412" height="104" style="display:block">
      <rect x="{xsel - cw / 2 - 2:.1f}" y="{top - 4}" width="{cw + 4:.1f}" height="{H + 8}" rx="4" fill="none" stroke="{ON}" stroke-width="1.5"/>
      {"".join(cols)}
      <path d="M{xsel - 6:.1f},{top + H + 16} l6,-7 l6,7z" fill="{ON}"/>
      {day_labels(top + H + 32)}</svg>'''

def tb4():  # Chance bands (discrete categories)
    segs, t0 = [], 0
    for t in range(1, N + 1):
        if t == N or level(SCORES[t])[0] != level(SCORES[t0])[0]:
            x1, x2 = xs(t0) - (W / (N - 1)) / 2, xs(t - 1) + (W / (N - 1)) / 2
            x1, x2 = max(x1, X0), min(x2, X1)
            segs.append(f'<rect x="{x1:.1f}" y="30" width="{x2 - x1:.1f}" height="20" fill="{level(SCORES[t0])[1]}"/>')
            t0 = t
    seps = "".join(f'<line x1="{xs(t):.1f}" y1="30" x2="{xs(t):.1f}" y2="50" stroke="{BG}" stroke-width="2"/>' for t in MIDNIGHTS)
    xsel = xs(SEL)
    legend = "".join(f'<span style="display:inline-flex;align-items:center;gap:4px;margin-right:12px"><span style="width:8px;height:8px;border-radius:4px;background:{c}"></span>{n}</span>'
                     for n, c in [("High", "#69F0AE"), ("Medium", AMBER), ("Low", "#FF8A80"), ("None", "#6F7977")])
    lv, c = level(SCORES[SEL])
    return header(best_chip()) + f'''<svg width="412" height="84" style="display:block"><defs><clipPath id="c"><rect x="{X0}" y="30" width="{W}" height="20" rx="10"/></clipPath></defs>
      <g clip-path="url(#c)">{"".join(segs)}{seps}</g>
      <rect x="{xsel - 26:.0f}" y="2" width="52" height="20" rx="10" fill="{c}"/><text x="{xsel:.0f}" y="16" text-anchor="middle" font-size="11" font-weight="600" fill="#1A1A1A">{lv}</text>
      <circle cx="{xsel:.1f}" cy="40" r="13" fill="none" stroke="{ON}" stroke-width="3"/>
      {day_labels(76)}</svg>
      <div style="font-size:11px;color:{ONV};padding:2px 24px">{legend}</div>'''

def tb5():  # River: thickness and color both encode the score
    mid, maxh = 42, 30
    top = " ".join(f"{xs(t):.1f},{mid - (2 + maxh * s) / 2:.1f}" for t, s in enumerate(SCORES))
    bot = " ".join(f"{xs(t):.1f},{mid + (2 + maxh * s) / 2:.1f}" for t, s in reversed(list(enumerate(SCORES))))
    # Night/day backdrop
    bands = []
    for t in range(N):
        if dark(t) < 1:
            bands.append(f'<rect x="{xs(t) - W / (N - 1) / 2:.1f}" y="18" width="{W / (N - 1):.1f}" height="48" fill="#3A4A55" opacity="{0.5 if dark(t) < 0.5 else 0.25}"/>')
    xsel, xb = xs(SEL), xs(BEST)
    suns = "".join(star(0, 0, 0) for _ in [])
    sun_t = [t for t in range(N) if clock(t) == 12]
    sun_icons = "".join(f'<svg x="{xs(t) - 7:.1f}" y="0" width="14" height="14" viewBox="0 0 24 24"><path fill="{ONV}" d="M6.76 4.84l-1.8-1.79-1.41 1.41 1.79 1.79 1.42-1.41zM4 10.5H1v2h3v-2zm9-9.95h-2V3.5h2V.55zm7.45 3.91l-1.41-1.41-1.79 1.79 1.41 1.41 1.79-1.79zm-3.21 13.7l1.79 1.8 1.41-1.41-1.8-1.79-1.4 1.4zM20 10.5v2h3v-2h-3zm-8-5c-3.31 0-6 2.69-6 6s2.69 6 6 6 6-2.69 6-6-2.69-6-6-6zm-1 16.95h2V19.5h-2v2.95zm-7.45-3.91l1.41 1.41 1.79-1.8-1.41-1.41-1.79 1.8z"/></svg>' for t in sun_t)
    return header(best_chip()) + f'''<svg width="412" height="96" style="display:block"><defs><linearGradient id="g">{stops()}</linearGradient>
      <filter id="gl" x="-10%" y="-100%" width="120%" height="300%"><feGaussianBlur stdDeviation="5"/></filter></defs>
      <clipPath id="cl"><rect x="{X0}" y="18" width="{W}" height="48" rx="8"/></clipPath>
      <g clip-path="url(#cl)"><rect x="{X0}" y="18" width="{W}" height="48" fill="{SC}"/>{"".join(bands)}</g>{sun_icons}
      <polygon points="{top} {bot}" fill="url(#g)" filter="url(#gl)" opacity=".7"/>
      <polygon points="{top} {bot}" fill="url(#g)"/>
      {thumb_bar(xsel, 12, 72)}{day_labels(88)}</svg>'''

TB = {
    1: ("Heat track", "The slider track itself is a color gradient of the overall score per hour; a star marks the best time.", tb1),
    2: ("Sparkline", "A small score-over-time curve, colored by score, with the thumb as a line scrubbing along it. 'Best' chip jumps to the peak.", tb2),
    3: ("Hour columns", "One bar per hour; height and color show the score. Scrub to select a bar.", tb3),
    4: ("Chance bands", "Discrete None/Low/Medium/High bands, matching the headline wording; the thumb shows the level.", tb4),
    5: ("River", "A ribbon whose thickness and color both follow the score, over a night/day backdrop.", tb5),
}

# ---- Main screen (variant 10 base) ----
def chart(cx, cy, R, selected=None):
    o = [grid(cx, cy, R, 4, circles=False, dash='stroke-dasharray="2 4"'),
         f'<polygon points="{poly(cx, cy, R, S)}" fill="{PRIMARY}" fill-opacity=".22" stroke="{PRIMARY}" stroke-width="2" stroke-linejoin="round"/>']
    for i, f in enumerate(F):
        x, y = pt(cx, cy, R, i)
        c = scol(f["s"])
        if selected == i:
            o.append(f'<circle cx="{x:.1f}" cy="{y:.1f}" r="27" fill="{c}" opacity=".25"/>'
                     f'<g transform="translate({x - 20:.0f},{y - 20:.0f})"><circle cx="20" cy="20" r="20" fill="{c}"/>{icon(f["i"], 20, "#1A1A1A", 10, 10)}</g>')
        else:
            op = .45 if selected is not None else 1
            o.append(f'<g opacity="{op}" transform="translate({x - 20:.0f},{y - 20:.0f})"><circle cx="20" cy="20" r="20" fill="{SCH}" stroke="{c}" stroke-width="2"/>{icon(f["i"], 20, c, 10, 10)}</g>')
        px, py = pt(cx, cy, R + 46, i)
        if i in (1, 3): px, py = x, y + 40
        w = 8 * len(f["v"]) + 20
        o.append(f'<rect x="{px - w / 2:.0f}" y="{py - 13:.0f}" width="{w}" height="26" rx="13" fill="{SC}"/><text x="{px:.0f}" y="{py + 5:.0f}" text-anchor="middle" font-size="13" fill="{ON}">{f["v"]}</text>')
    return "".join(o)

PEEK = f'''<div style="position:absolute;left:0;right:0;bottom:-24px;height:164px;background:{SC};border-radius:28px 28px 0 0;padding:10px 24px">
  <div style="width:32px;height:4px;border-radius:2px;background:{OUTLINE};margin:0 auto 14px"></div>
  <div style="display:flex;align-items:center;gap:10px">{icon(I_CLOUD, 22, AMBER)}<span style="font-size:18px;flex:1">Weather</span><span style="font-size:12px;padding:4px 10px;border-radius:8px;background:#4A3F12;color:#FFE38A">Limiting factor</span></div>
  <div style="font-size:14px;color:{ONV};margin-top:10px;line-height:1.45">55 % clouds right now. Skies should clear around 00:30.</div></div>'''

def screen(timebar):
    return f'''
    <div style="text-align:center;margin-top:12px;font-size:28px">Medium chance</div>
    {bell("top:0px")}
    <svg width="412" height="400" style="display:block">{chart(206, 210, 118)}</svg>
    <div style="position:absolute;left:0;right:0;bottom:150px">{timebar}</div>
    {PEEK}'''

for n, (name, desc, fn) in TB.items():
    (OUT / f"t{n}.html").write_text(shell(name, screen(fn())))

# ---- Interaction states ----
def hourly_bars(vals, labels, color_fn, h=56):
    n = len(vals); w = 340 / n
    bars = "".join(f'<rect x="{i * w + 2:.1f}" y="{h - max(3, h * v):.1f}" width="{w - 4:.1f}" height="{max(3, h * v):.1f}" rx="2" fill="{color_fn(v)}"/>' for i, v in enumerate(vals))
    labs = "".join(f'<text x="{i * w + w / 2:.1f}" y="{h + 16}" text-anchor="middle" font-size="10" fill="{ONV}">{l}</text>' for i, l in enumerate(labels) if l)
    return f'<svg width="340" height="{h + 20}">{bars}{labs}</svg>'

def sheet(top, inner):
    return f'''<div style="position:absolute;left:0;right:0;top:{top}px;bottom:-24px;background:{SC};border-radius:28px 28px 0 0;padding:10px 24px;box-shadow:0 -8px 24px rgba(0,0,0,.4)">
      <div style="width:32px;height:4px;border-radius:2px;background:{OUTLINE};margin:0 auto 16px"></div>{inner}</div>'''

def section(t):
    return f'<div style="font-size:12px;letter-spacing:.8px;color:{PRIMARY};margin:18px 0 8px">{t}</div>'

clouds = [55, 48, 40, 28, 15, 10, 8, 8, 10, 12, 18, 25]
hrs = ["23", "", "01", "", "03", "", "05", "", "07", "", "09", ""]
e1 = f'''{icon_row} ''' if False else ""
e1_inner = f'''
  <div style="display:flex;align-items:center;gap:10px">{icon(I_CLOUD, 24, AMBER)}<span style="font-size:22px;flex:1">Weather conditions</span><span style="font-size:12px;padding:4px 10px;border-radius:8px;background:#4A3F12;color:#FFE38A">Limiting factor</span></div>
  <div style="display:flex;align-items:baseline;gap:10px;margin-top:12px"><span style="font-size:32px;color:{AMBER}">55 %</span><span style="color:{ONV}">cloud cover · Today 23:00</span></div>
  <div style="font-size:14px;color:{ON};margin-top:6px">This is what's holding tonight back. Skies should clear around <b>00:30</b>.</div>
  {section("CLOUD COVER, NEXT 12 HOURS")}{hourly_bars([1 - c / 100 for c in clouds], hrs, scol)}
  {section("WHAT IT MEANS")}
  <div style="font-size:14px;color:{ONV};line-height:1.5">Bad weather can block your view of the aurora. This value indicates the current weather conditions. Clear skies ensure good visibility of the aurora.</div>
  <div style="display:flex;gap:8px;margin-top:16px">
    <div style="flex:1;background:{SCH};border-radius:12px;padding:10px 12px"><div class="lbl">Perfect</div><div style="color:#69F0AE">Clear sky</div></div>
    <div style="flex:1;background:{SCH};border-radius:12px;padding:10px 12px"><div class="lbl">Blocked</div><div style="color:#FF8A80">Overcast</div></div></div>'''
E1 = f'''
    <div style="text-align:center;margin-top:12px;font-size:28px">Medium chance</div>
    {bell("top:0px")}
    <svg width="412" height="400" style="display:block">{chart(206, 210, 118, selected=2)}</svg>
    {sheet(250, e1_inner)}'''

kp_scale = "".join(f'<div style="flex:1;height:10px;background:{scol(min(1, k / 7))};{"border-radius:5px 0 0 5px;" if k == 0 else "border-radius:0 5px 5px 0;" if k == 9 else ""}"></div>' for k in range(10))
kp_ticks = "".join(f'<span style="flex:1;text-align:center;{"color:" + ON + ";font-weight:600" if k == 4 else ""}">{k}</span>' for k in range(10))
e2_inner = f'''
  <div style="display:flex;align-items:center;gap:10px">{icon(I_BOLT, 24, scol(0.6))}<span style="font-size:22px;flex:1">Kp index</span>
    <svg width="24" height="24" viewBox="0 0 24 24"><path fill="{ONV}" d="M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"/></svg></div>
  <div style="display:flex;align-items:baseline;gap:10px;margin-top:12px"><span style="font-size:32px;color:{scol(0.6)}">Kp 4</span><span style="color:{ONV}">moderate activity</span></div>
  <div style="position:relative;margin-top:16px"><div style="display:flex;gap:2px">{kp_scale}</div>
    <div style="position:absolute;top:-5px;left:calc(45% - 2px);width:4px;height:20px;border-radius:2px;background:{ON}"></div></div>
  <div style="display:flex;font-size:11px;color:{ONV};margin-top:6px">{kp_ticks}</div>
  <div style="font-size:14px;color:{ON};margin-top:10px">At your latitude, Kp 3 or more is usually enough.</div>
  {section("WHAT IT MEANS")}
  <div style="font-size:14px;color:{ONV};line-height:1.5">The basic cause of the aurora involves the interaction of the solar wind with the Earth's magnetosphere. This can be represented as a value on the Kp index scale, ranging from 0 to 9. A higher value means higher chance to see the aurora.</div>
  {section("FORECAST")}
  <div style="font-size:14px;color:{ON}">Rising to <span style="color:#69F0AE">Kp 6</span> on Sunday evening.</div>'''
E2 = f'''
    <div style="text-align:center;margin-top:12px;font-size:28px">Medium chance</div>
    {bell("top:0px")}
    <svg width="412" height="400" style="display:block">{chart(206, 210, 118, selected=0)}</svg>
    {sheet(250, e2_inner)}'''

(OUT / "e1.html").write_text(shell("Limiting factor expanded", E1))
(OUT / "e2.html").write_text(shell("Factor tapped", E2))
