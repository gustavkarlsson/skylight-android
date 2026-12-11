import math, random, pathlib, sys

OUT = pathlib.Path(sys.argv[1])
OUT.mkdir(parents=True, exist_ok=True)

# Theme (from SkylightTheme.kt)
BG = "#0E1513"; ON = "#DDE4E1"; ONV = "#BEC9C6"; PRIMARY = "#82D5C9"; TERT = "#FFB0CB"
SC = "#1A2120"; SCH = "#252B2A"; OUTLINE = "#899390"; OUTV = "#3F4947"

I_LIST = "M3 13h2v-2H3v2zm0 4h2v-2H3v2zm0-8h2V7H3v2zm4 4h14v-2H7v2zm0 4h14v-2H7v2zM7 7v2h14V7H7z"
I_SET = "M19.14,12.94c0.04-0.3,0.06-0.61,0.06-0.94c0-0.32-0.02-0.64-0.07-0.94l2.03-1.58c0.18-0.14,0.23-0.41,0.12-0.61l-1.92-3.32c-0.12-0.22-0.37-0.29-0.59-0.22l-2.39,0.96c-0.5-0.38-1.03-0.7-1.62-0.94L14.4,2.81c-0.04-0.24-0.24-0.41-0.48-0.41h-3.84c-0.24,0-0.43,0.17-0.47,0.41L9.25,5.35C8.66,5.59,8.12,5.92,7.63,6.29L5.24,5.33c-0.22-0.08-0.47,0-0.59,0.22L2.74,8.87C2.62,9.08,2.66,9.34,2.86,9.48l2.03,1.58C4.84,11.36,4.8,11.69,4.8,12s0.02,0.64,0.07,0.94l-2.03,1.58c-0.18,0.14-0.23,0.41-0.12,0.61l1.92,3.32c0.12,0.22,0.37,0.29,0.59,0.22l2.39-0.96c0.5,0.38,1.03,0.7,1.62,0.94l0.36,2.54c0.05,0.24,0.24,0.41,0.48,0.41h3.84c0.24,0,0.44-0.17,0.47-0.41l0.36-2.54c0.59-0.24,1.13-0.56,1.62-0.94l2.39,0.96c0.22,0.08,0.47,0,0.59-0.22l1.92-3.32c0.12-0.22,0.07-0.47-0.12-0.61L19.14,12.94z M12,15.6c-1.98,0-3.6-1.62-3.6-3.6s1.62-3.6,3.6-3.6s3.6,1.62,3.6,3.6S13.98,15.6,12,15.6z"
I_BELL = "M12 22c1.1 0 2-.9 2-2h-4c0 1.1.89 2 2 2zm6-6v-5c0-3.07-1.64-5.64-4.5-6.32V4c0-.83-.67-1.5-1.5-1.5s-1.5.67-1.5 1.5v.68C7.63 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2z"
I_BOLT = "M7 2v11h3v9l7-12h-4l4-8z"
I_MOON = "M12 3a9 9 0 1 0 9 9c0-.46-.04-.92-.1-1.36a5.389 5.389 0 0 1-4.4 2.26 5.403 5.403 0 0 1-3.14-9.8c-.44-.06-.9-.1-1.36-.1z"
I_CLOUD = "M19.35 10.04C18.67 6.59 15.64 4 12 4 9.11 4 6.6 5.64 5.35 8.04 2.34 8.36 0 10.91 0 14c0 3.31 2.69 6 6 6h13c2.76 0 5-2.24 5-5 0-2.64-2.05-4.78-4.65-4.96z"
I_GLOBE = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z"

# Factors, clockwise from top
F = [
    dict(t="Kp index", v="Kp 4", s=0.60, i=I_BOLT, d="Geomagnetic activity is moderate."),
    dict(t="Darkness", v="Night", s=0.95, i=I_MOON, d="The sun is well below the horizon."),
    dict(t="Weather", v="55 % clouds", s=0.45, i=I_CLOUD, d="Bad weather can block your view of the aurora. Clouds are expected to clear around midnight."),
    dict(t="Location", v="65° geomag.", s=0.85, i=I_GLOBE, d="You are inside the auroral oval."),
]
S = [f["s"] for f in F]
LATER = [[0.62, 0.95, 0.70, 0.85], [0.55, 1.0, 0.88, 0.85], [0.45, 1.0, 0.92, 0.85]]


def icon(p, size=24, color=ON, x=None, y=None):
    pos = f'x="{x}" y="{y}" ' if x is not None else ""
    return f'<svg {pos}width="{size}" height="{size}" viewBox="0 0 24 24"><path fill="{color}" d="{p}"/></svg>'


def mix(a, b, t):
    a = [int(a[i:i + 2], 16) for i in (1, 3, 5)]; b = [int(b[i:i + 2], 16) for i in (1, 3, 5)]
    return "#" + "".join(f"{round(x + (y - x) * t):02x}" for x, y in zip(a, b))


def scol(s):
    return mix("#FF8A80", "#FFD54F", s / 0.5) if s < 0.5 else mix("#FFD54F", "#69F0AE", (s - 0.5) / 0.5)


def pt(cx, cy, r, i, rot=0, n=4):
    a = math.radians(-90 + 360 / n * i + rot)
    return cx + r * math.cos(a), cy + r * math.sin(a)


def poly(cx, cy, R, scores, rot=0):
    return " ".join(f"{x:.1f},{y:.1f}" for x, y in (pt(cx, cy, R * s, i, rot) for i, s in enumerate(scores)))


def grid(cx, cy, R, rings=4, rot=0, circles=False, color=OUTV, axes=True, dash=""):
    o = []
    for k in range(1, rings + 1):
        r = R * k / rings
        if circles:
            o.append(f'<circle cx="{cx}" cy="{cy}" r="{r:.1f}" fill="none" stroke="{color}" stroke-width="1" {dash}/>')
        else:
            o.append(f'<polygon points="{poly(cx, cy, r, [1] * 4, rot)}" fill="none" stroke="{color}" stroke-width="1" {dash}/>')
    if axes:
        for i in range(4):
            x, y = pt(cx, cy, R, i, rot)
            o.append(f'<line x1="{cx}" y1="{cy}" x2="{x:.1f}" y2="{y:.1f}" stroke="{color}" stroke-width="1"/>')
    return "".join(o)


def slider(label="Right now", frac=0.0, sub=None):
    s = f'<div style="text-align:center;font-size:16px;font-weight:500;color:{ON}">{label}</div>'
    if sub:
        s += f'<div style="text-align:center;font-size:12px;color:{ONV};margin-top:2px">{sub}</div>'
    s += f'''<div style="position:relative;height:44px;margin:0 16px">
      <div style="position:absolute;top:20px;left:0;right:0;height:4px;border-radius:2px;background:{OUTV}"></div>
      <div style="position:absolute;top:20px;left:0;width:{frac*100:.0f}%;height:4px;border-radius:2px;background:{PRIMARY}"></div>
      <div style="position:absolute;top:8px;left:calc({frac*100:.0f}% - 2px);width:4px;height:28px;border-radius:2px;background:{PRIMARY}"></div></div>'''
    return s


def bell(x=None):
    return f'<div style="position:absolute;right:16px;{x or "top:8px"};width:40px;height:40px;display:flex;align-items:center;justify-content:center">{icon(I_BELL, 24, PRIMARY)}</div>'


def shell(title, body, bg=BG, appbar_bg="transparent"):
    return f'''<!doctype html><html><head><meta charset="utf-8"><title>{title}</title><style>
*{{box-sizing:border-box;margin:0;padding:0}}
body{{width:412px;height:915px;background:{bg};color:{ON};font-family:Roboto,"Noto Sans","DejaVu Sans",sans-serif;overflow:hidden;position:relative}}
.status{{height:28px;display:flex;justify-content:space-between;align-items:center;padding:0 20px;font-size:14px;color:{ON};position:relative;z-index:5}}
.appbar{{height:64px;display:flex;align-items:center;padding:0 4px;gap:4px;position:relative;z-index:5;background:{appbar_bg}}}
.appbar .t{{flex:1;font-size:22px;padding-left:4px}}
.ib{{width:48px;height:48px;display:flex;align-items:center;justify-content:center}}
.content{{position:absolute;top:92px;left:0;right:0;bottom:24px}}
.gest{{position:absolute;bottom:8px;left:50%;width:108px;height:4px;margin-left:-54px;border-radius:2px;background:{ON};opacity:.6;z-index:6}}
.lbl{{font-size:12px;color:{ONV};letter-spacing:.4px}}
.val{{font-size:14px;color:{ON};font-weight:500}}
</style></head><body>
<div class="status"><span>22:41</span><span style="display:flex;gap:6px;align-items:center">
<svg width="16" height="16" viewBox="0 0 24 24"><path fill="{ON}" d="M1 9l2 2c4.97-4.97 13.03-4.97 18 0l2-2C16.93 2.93 7.08 2.93 1 9zm8 8l3 3 3-3c-1.65-1.66-4.34-1.66-6 0zm-4-4l2 2c2.76-2.76 7.24-2.76 10 0l2-2C15.14 9.14 8.87 9.14 5 13z"/></svg>
<svg width="16" height="16" viewBox="0 0 24 24"><path fill="{ON}" d="M15.67 4H14V2h-4v2H8.33C7.6 4 7 4.6 7 5.33v15.33C7 21.4 7.6 22 8.33 22h7.33c.74 0 1.34-.6 1.34-1.33V5.33C17 4.6 16.4 4 15.67 4z"/></svg></span></div>
<div class="appbar"><div class="ib">{icon(I_LIST)}</div><div class="t">Kiruna</div><div class="ib">{icon(I_SET)}</div></div>
<div class="content">{body}</div><div class="gest"></div></body></html>'''


V = {}

# 1 — Classic radar: diamond grid, labels at the tips, headline on top
def v1():
    cx, cy, R = 206, 290, 104
    lab = []
    anchors = [("middle", 0, -28), ("start", 12, -6), ("middle", 0, 26), ("end", -12, -6)]
    for i, f in enumerate(F):
        x, y = pt(cx, cy, R, i); a, dx, dy = anchors[i]
        lab.append(f'<text x="{x + dx:.0f}" y="{y + dy:.0f}" text-anchor="{a}" font-size="12" fill="{ONV}">{f["t"]}</text>'
                   f'<text x="{x + dx:.0f}" y="{y + dy + 17:.0f}" text-anchor="{a}" font-size="14" font-weight="500" fill="{ON}">{f["v"]}</text>')
    dots = "".join(f'<circle cx="{x:.1f}" cy="{y:.1f}" r="4" fill="{PRIMARY}"/>' for x, y in (pt(cx, cy, R * s, i) for i, s in enumerate(S)))
    return f'''
    <div style="text-align:center;margin-top:28px;font-size:28px">Medium chance</div>
    {bell("top:4px")}
    <svg width="412" height="560" style="display:block">{grid(cx, cy, R)}
      <polygon points="{poly(cx, cy, R, S)}" fill="{PRIMARY}" fill-opacity=".25" stroke="{PRIMARY}" stroke-width="2"/>{dots}{"".join(lab)}</svg>
    <div style="position:absolute;bottom:16px;left:16px;right:16px">{slider()}</div>'''
V[1] = ("Classic radar", "Diamond grid, labels and values at each tip, headline above.", v1)

# 2 — Aurora gradient fill with glow, chance in the middle
def v2():
    cx, cy, R = 206, 320, 125
    lab = []
    for i, f in enumerate(F):
        x, y = pt(cx, cy, R + 34, i)
        if i == 1: x = 396 - 40
        if i == 3: x = 16 + 40
        lab.append(f'<g transform="translate({x - 12:.0f},{y - 22:.0f})">{icon(f["i"], 24, ONV)}</g>'
                   f'<text x="{x:.0f}" y="{y + 18:.0f}" text-anchor="middle" font-size="13" fill="{ON}">{f["v"]}</text>')
    return f'''
    <svg width="412" height="600" style="display:block"><defs>
      <linearGradient id="au" x1="0" y1="1" x2="0.3" y2="0"><stop offset="0" stop-color="#69F0AE"/><stop offset=".55" stop-color="{PRIMARY}"/><stop offset="1" stop-color="{TERT}"/></linearGradient>
      <filter id="gl" x="-50%" y="-50%" width="200%" height="200%"><feGaussianBlur stdDeviation="14"/></filter></defs>
      {grid(cx, cy, R, 3, circles=True)}
      <polygon points="{poly(cx, cy, R, S)}" fill="url(#au)" opacity=".55" filter="url(#gl)"/>
      <polygon points="{poly(cx, cy, R, S)}" fill="url(#au)" fill-opacity=".35" stroke="url(#au)" stroke-width="2.5" stroke-linejoin="round"/>
      <text x="{cx}" y="{cy - 4}" text-anchor="middle" font-size="26" fill="{ON}">Medium</text>
      <text x="{cx}" y="{cy + 20}" text-anchor="middle" font-size="14" fill="{ONV}">chance</text>
      {"".join(lab)}</svg>
    {bell("top:4px")}
    <div style="position:absolute;bottom:16px;left:16px;right:16px">{slider()}</div>'''
V[2] = ("Aurora glow", "Gradient-filled polygon with a soft glow; chance level sits inside the shape.", v2)

# 3 — Literal four-point star with concave edges
def star_path(cx, cy, R, scores, inner=0.16, rot=0):
    d = []
    for i, s in enumerate(scores):
        x, y = pt(cx, cy, R * max(s, 0.25), i, rot)
        cxp, cyp = pt(cx, cy, R * inner, i + 0.5, rot)
        nx, ny = pt(cx, cy, R * max(scores[(i + 1) % 4], 0.25), (i + 1), rot)
        if i == 0: d.append(f"M{x:.1f},{y:.1f}")
        d.append(f"Q{cxp:.1f},{cyp:.1f} {nx:.1f},{ny:.1f}")
    return " ".join(d) + "Z"

def v3():
    cx, cy, R = 206, 300, 150
    ref = star_path(cx, cy, R, [1] * 4)
    lab = []
    pos = [(cx, cy - R - 18, "middle"), (cx + R - 6, cy + 46, "end"), (cx, cy + R + 30, "middle"), (cx - R + 6, cy + 46, "start")]
    for f, (x, y, a) in zip(F, pos):
        lab.append(f'<text x="{x}" y="{y}" text-anchor="{a}" font-size="12" fill="{ONV}">{f["t"].upper()}</text>'
                   f'<text x="{x}" y="{y + 18}" text-anchor="{a}" font-size="15" fill="{scol(f["s"])}">{f["v"]}</text>')
    return f'''
    <div style="text-align:center;margin-top:20px;font-size:30px;font-weight:300">Medium chance</div>
    <div style="text-align:center;font-size:14px;color:{ONV};margin-top:4px">Held back by the weather</div>
    {bell("top:4px")}
    <svg width="412" height="540" style="display:block"><defs>
      <radialGradient id="sg"><stop offset="0" stop-color="#fff"/><stop offset=".25" stop-color="{PRIMARY}"/><stop offset="1" stop-color="{PRIMARY}" stop-opacity=".15"/></radialGradient>
      <filter id="b"><feGaussianBlur stdDeviation="10"/></filter></defs>
      <path d="{ref}" fill="none" stroke="{OUTV}" stroke-width="1.5" stroke-dasharray="4 4"/>
      <path d="{star_path(cx, cy, R, S)}" fill="{PRIMARY}" opacity=".5" filter="url(#b)"/>
      <path d="{star_path(cx, cy, R, S)}" fill="url(#sg)" stroke="{PRIMARY}" stroke-width="1.5"/>
      {"".join(lab)}</svg>
    <div style="position:absolute;bottom:16px;left:16px;right:16px">{slider()}</div>'''
V[3] = ("Four-point star", "The diagram is an actual sparkle-shaped star: each point's length is a factor. A dashed outline shows a perfect night.", v3)

# 4 — Radar + 2x2 factor tiles
def v4():
    cx, cy, R = 206, 150, 110
    tiles = "".join(f'''<div style="background:{SC};border-radius:16px;padding:12px 14px">
      <div style="display:flex;align-items:center;gap:8px">{icon(f["i"], 18, ONV)}<span class="lbl">{f["t"]}</span></div>
      <div style="font-size:18px;margin:6px 0 8px">{f["v"]}</div>
      <div style="height:4px;border-radius:2px;background:{OUTV}"><div style="height:4px;border-radius:2px;width:{f["s"] * 100:.0f}%;background:{scol(f["s"])}"></div></div></div>''' for f in F)
    ic = "".join(f'<g transform="translate({x - 10:.0f},{y - 10:.0f})">{icon(f["i"], 20, ONV)}</g>' for f, (x, y) in zip(F, (pt(cx, cy, R + 22, i) for i in range(4))))
    return f'''
    <div style="text-align:center;margin-top:12px;font-size:26px">Medium chance</div>
    {bell("top:0px")}
    <svg width="412" height="300" style="display:block">{grid(cx, cy, R, 4)}
      <polygon points="{poly(cx, cy, R, S)}" fill="{PRIMARY}" fill-opacity=".3" stroke="{PRIMARY}" stroke-width="2" stroke-linejoin="round"/>{ic}</svg>
    <div style="display:grid;grid-template-columns:1fr 1fr;gap:12px;padding:0 16px">{tiles}</div>
    <div style="position:absolute;bottom:16px;left:16px;right:16px">{slider()}</div>'''
V[4] = ("Radar + tiles", "Smaller chart with icons on the axes; a 2×2 grid of tiles keeps the exact values and bars.", v4)

# 5 — Minimal neon outline, editorial headline
def v5():
    cx, cy, R = 206, 300, 140
    rot = 45
    dots, lab = [], []
    for i, f in enumerate(F):
        x, y = pt(cx, cy, R * f["s"], i, rot)
        dots.append(f'<circle cx="{x:.1f}" cy="{y:.1f}" r="9" fill="{PRIMARY}" opacity=".25"/><circle cx="{x:.1f}" cy="{y:.1f}" r="4" fill="#E8FFFB"/>')
        lx, ly = pt(cx, cy, R + 26, i, rot)
        a = "start" if lx > cx else "end"
        lab.append(f'<text x="{lx:.0f}" y="{ly:.0f}" text-anchor="{a}" font-size="11" letter-spacing="1.5" fill="{ONV}">{f["t"].upper()}</text>'
                   f'<text x="{lx:.0f}" y="{ly + 18:.0f}" text-anchor="{a}" font-size="15" fill="{ON}">{f["v"]}</text>')
    return f'''
    <div style="padding:16px 24px 0">
      <div style="font-size:14px;color:{PRIMARY};letter-spacing:1px">RIGHT NOW</div>
      <div style="font-size:44px;line-height:1.1;font-weight:300;margin-top:4px">Medium<br>chance</div>
      <div style="font-size:14px;color:{ONV};margin-top:8px">Clouds are the weak spot tonight.</div></div>
    {bell("top:12px")}
    <svg width="412" height="470" style="display:block;position:absolute;top:150px"><defs><filter id="n"><feGaussianBlur stdDeviation="4"/></filter></defs>
      <polygon points="{poly(cx, cy, R, [1] * 4, rot)}" fill="none" stroke="{OUTLINE}" stroke-opacity=".5" stroke-dasharray="3 6"/>
      {"".join(f'<line x1="{cx}" y1="{cy}" x2="{x:.0f}" y2="{y:.0f}" stroke="{OUTV}"/>' for x, y in (pt(cx, cy, R, i, rot) for i in range(4)))}
      <polygon points="{poly(cx, cy, R, S, rot)}" fill="none" stroke="{PRIMARY}" stroke-width="5" filter="url(#n)"/>
      <polygon points="{poly(cx, cy, R, S, rot)}" fill="none" stroke="#C9FFF6" stroke-width="1.5"/>{"".join(dots)}{"".join(lab)}</svg>
    <div style="position:absolute;bottom:16px;left:16px;right:16px">{slider()}</div>'''
V[5] = ("Neon minimal", "Outline-only neon shape rotated 45° (an X), dashed 'perfect' square, big editorial headline.", v5)

# 6 — Polar rose (wedges)
def v6():
    cx, cy, R = 206, 300, 125
    wedges, lab = [], []
    for i, f in enumerate(F):
        r = R * f["s"]
        x1, y1 = pt(cx, cy, r, i - 0.5 + 0.03); x2, y2 = pt(cx, cy, r, i + 0.5 - 0.03)
        c = scol(f["s"])
        wedges.append(f'<path d="M{cx},{cy} L{x1:.1f},{y1:.1f} A{r:.1f},{r:.1f} 0 0 1 {x2:.1f},{y2:.1f} Z" fill="{c}" fill-opacity=".8"/>')
        lx, ly = pt(cx, cy, R + 30, i)
        if i == 1: lx = 396 - 40
        if i == 3: lx = 16 + 40
        lab.append(f'<g transform="translate({lx - 12:.0f},{ly - 24:.0f})">{icon(f["i"], 24, c)}</g>'
                   f'<text x="{lx:.0f}" y="{ly + 16:.0f}" text-anchor="middle" font-size="13" fill="{ON}">{f["v"]}</text>')
    return f'''
    <div style="text-align:center;margin-top:20px;font-size:28px">Medium chance</div>
    {bell("top:4px")}
    <svg width="412" height="540" style="display:block">{grid(cx, cy, R, 4, circles=True, axes=False)}
      {"".join(wedges)}<circle cx="{cx}" cy="{cy}" r="30" fill="{BG}"/><text x="{cx}" y="{cy + 6}" text-anchor="middle" font-size="16" fill="{ON}">45%</text>{"".join(lab)}</svg>
    <div style="position:absolute;bottom:16px;left:16px;right:16px">{slider()}</div>'''
V[6] = ("Polar rose", "Four wedges instead of a polygon; each wedge's radius and color show its score. Overall % in the hub.", v6)

# 7 — Forecast ghosts + hour chips
def v7():
    cx, cy, R = 206, 220, 104
    ghosts = "".join(f'<polygon points="{poly(cx, cy, R, s)}" fill="none" stroke="{TERT}" stroke-opacity="{0.95 - 0.25 * k:.2f}" stroke-width="1.5" stroke-dasharray="5 4"/>' for k, s in enumerate(LATER))
    lab = []
    for i, f in enumerate(F):
        x, y = pt(cx, cy, R + 22, i)
        a = ["middle", "start", "middle", "end"][i]
        dy = [-8, 4, 18, 4][i]
        x, y = pt(cx, cy, R + 12, i)
        lab.append(f'<text x="{x:.0f}" y="{y + dy:.0f}" text-anchor="{a}" font-size="13" fill="{ONV}">{f["t"]}</text>')
    chips = "".join(f'<div style="padding:6px 12px;border-radius:8px;font-size:14px;{"background:#005049;color:#9EF2E5" if k == 0 else f"border:1px solid {OUTV};color:{ONV}"}">{t}</div>' for k, t in enumerate(["Now", "23:00", "00:00", "01:00", "02:00"]))
    return f'''
    <div style="text-align:center;margin-top:20px;font-size:28px">Medium chance</div>
    <div style="text-align:center;font-size:14px;color:{TERT};margin-top:4px">Improving to High after midnight</div>
    {bell("top:4px")}
    <svg width="412" height="480" style="display:block">{grid(cx, cy, R)}{ghosts}
      <polygon points="{poly(cx, cy, R, S)}" fill="{PRIMARY}" fill-opacity=".3" stroke="{PRIMARY}" stroke-width="2.5"/>{"".join(lab)}
      <g transform="translate(110,440)"><line x1="0" y1="0" x2="20" y2="0" stroke="{PRIMARY}" stroke-width="3"/><text x="28" y="4" font-size="12" fill="{ONV}">Now</text>
      <line x1="80" y1="0" x2="100" y2="0" stroke="{TERT}" stroke-width="2" stroke-dasharray="5 4"/><text x="108" y="4" font-size="12" fill="{ONV}">Next hours</text></g></svg>
    <div style="position:absolute;bottom:20px;left:16px;right:16px;display:flex;gap:8px;justify-content:center">{chips}</div>'''
V[7] = ("Forecast ghosts", "Upcoming hours drawn as fading dashed outlines behind 'now'; hour chips replace the slider.", v7)

# 8 — Full-bleed night sky, glass card
def v8():
    rnd = random.Random(4)
    stars = "".join(f'<circle cx="{rnd.uniform(0, 412):.0f}" cy="{rnd.uniform(0, 915):.0f}" r="{rnd.choice([.5, .7, .9, 1.2]):.1f}" fill="#fff" opacity="{rnd.uniform(.3, .9):.2f}"/>' for _ in range(160))
    cx, cy, R = 206, 330, 104
    lab = []
    for i, f in enumerate(F):
        x, y = pt(cx, cy, R + 18, i)
        a = ["middle", "start", "middle", "end"][i]; dy = [-10, 4, 20, 4][i]
        lab.append(f'<text x="{x:.0f}" y="{y + dy:.0f}" text-anchor="{a}" font-size="13" fill="#fff" fill-opacity=".85">{f["t"]} · {f["v"]}</text>' if i in (0, 2) else
                   f'<text x="{x:.0f}" y="{y + dy - 8:.0f}" text-anchor="{a}" font-size="13" fill="#fff" fill-opacity=".85">{f["t"]}</text><text x="{x:.0f}" y="{y + dy + 8:.0f}" text-anchor="{a}" font-size="13" fill="#fff" fill-opacity=".6">{f["v"]}</text>')
    sky = f'''<svg width="412" height="915" style="position:absolute;top:0;left:0"><defs>
      <linearGradient id="sky" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#050B14"/><stop offset=".7" stop-color="#0B1A22"/><stop offset="1" stop-color="#0E1513"/></linearGradient>
      <linearGradient id="au" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="#69F0AE" stop-opacity="0"/><stop offset=".4" stop-color="#69F0AE"/><stop offset=".75" stop-color="{PRIMARY}"/><stop offset="1" stop-color="{TERT}" stop-opacity="0"/></linearGradient>
      <filter id="bl"><feGaussianBlur stdDeviation="28"/></filter></defs>
      <rect width="412" height="915" fill="url(#sky)"/>{stars}
      <path d="M-40,250 C80,120 200,260 300,150 S460,120 460,120 L460,190 C360,210 300,300 190,280 S40,240 -40,330Z" fill="url(#au)" opacity=".35" filter="url(#bl)"/>
      <path d="M0,915 L0,800 L60,760 L110,790 L170,740 L230,785 L290,750 L350,795 L412,770 L412,915Z" fill="#060A0C"/></svg>'''
    body = f'''
    <svg width="412" height="560" style="display:block;position:absolute;top:-40px"><defs>
      <linearGradient id="fl" x1="0" y1="1" x2="0" y2="0"><stop offset="0" stop-color="#69F0AE" stop-opacity=".5"/><stop offset="1" stop-color="{TERT}" stop-opacity=".4"/></linearGradient></defs>
      {grid(cx, cy, R, 4, circles=True, color="#ffffff22")}
      <polygon points="{poly(cx, cy, R, S)}" fill="url(#fl)" stroke="#fff" stroke-opacity=".9" stroke-width="1.5"/>{"".join(lab)}</svg>
    <div style="position:absolute;left:16px;right:16px;bottom:24px;padding:20px 16px 8px;border-radius:28px;background:rgba(20,30,30,.55);backdrop-filter:blur(16px);border:1px solid rgba(255,255,255,.08)">
      <div style="display:flex;align-items:center;justify-content:space-between;padding:0 8px"><div><div style="font-size:26px">Medium chance</div><div style="font-size:13px;color:{ONV}">Weather is holding it back</div></div>{icon(I_BELL, 24, PRIMARY)}</div>
      <div style="margin-top:12px">{slider()}</div></div>'''
    return sky + body
V[8] = ("Night sky", "Full-bleed starry sky with an aurora haze; white radar over it and a frosted card at the bottom.", v8)

# 9 — Overall score ring around the radar + expanded detail
def v9():
    cx, cy, R = 206, 210, 115
    Ring = R + 28
    total = 0.45
    circ = 2 * math.pi * Ring
    lab = []
    for i, f in enumerate(F):
        x, y = pt(cx, cy, R * 0.98, i)
        lab.append(f'<g transform="translate({x - 9:.0f},{y - 9:.0f})"><circle cx="9" cy="9" r="15" fill="{SCH}" stroke="{"#FFD54F" if i == 2 else "none"}" stroke-width="2"/>{icon(f["i"], 18, ON, 0, 0)}</g>')
    return f'''
    {bell("top:4px")}
    <svg width="412" height="420" style="display:block">{grid(cx, cy, R, 3, circles=True, axes=True)}
      <circle cx="{cx}" cy="{cy}" r="{Ring}" fill="none" stroke="{OUTV}" stroke-width="6"/>
      <circle cx="{cx}" cy="{cy}" r="{Ring}" fill="none" stroke="#FFD54F" stroke-width="6" stroke-linecap="round" stroke-dasharray="{circ * total:.1f} {circ:.1f}" transform="rotate(-90 {cx} {cy})"/>
      <polygon points="{poly(cx, cy, R, S)}" fill="{PRIMARY}" fill-opacity=".28" stroke="{PRIMARY}" stroke-width="2"/>{"".join(lab)}
      <text x="{cx}" y="{cy + Ring + 46}" text-anchor="middle" font-size="26" fill="{ON}">Medium chance</text></svg>
    <div style="margin:4px 16px 0;background:{SC};border-radius:16px;padding:16px">
      <div style="display:flex;align-items:center;gap:10px">{icon(I_CLOUD, 20, "#FFD54F")}<span style="font-size:16px;flex:1">Weather</span><span style="color:#FFD54F;font-size:16px">55 % clouds</span></div>
      <div style="font-size:14px;color:{ONV};margin-top:8px;line-height:1.4">{F[2]["d"]}</div></div>
    <div style="position:absolute;bottom:16px;left:16px;right:16px">{slider()}</div>'''
V[9] = ("Score ring", "Outer ring shows the overall chance; tap an axis icon to expand that factor's details below (weather selected).", v9)

# 10 — Icon badges at tips + peeking bottom sheet
def v10():
    cx, cy, R = 206, 250, 130
    badges = []
    for i, f in enumerate(F):
        x, y = pt(cx, cy, R, i)
        c = scol(f["s"])
        badges.append(f'<g transform="translate({x - 20:.0f},{y - 20:.0f})"><circle cx="20" cy="20" r="20" fill="{SCH}" stroke="{c}" stroke-width="2"/>{icon(f["i"], 20, c, 10, 10)}</g>')
        px, py = pt(cx, cy, R + 46, i)
        w = 8 * len(f["v"]) + 20
        if i in (1, 3): px, py = x, y + 40
        badges.append(f'<rect x="{px - w / 2:.0f}" y="{py - 13:.0f}" width="{w}" height="26" rx="13" fill="{SC}"/><text x="{px:.0f}" y="{py + 5:.0f}" text-anchor="middle" font-size="13" fill="{ON}">{f["v"]}</text>')
    return f'''
    <div style="text-align:center;margin-top:16px;font-size:28px">Medium chance</div>
    {bell("top:0px")}
    <svg width="412" height="470" style="display:block">{grid(cx, cy, R, 4, circles=False, dash='stroke-dasharray="2 4"')}
      <polygon points="{poly(cx, cy, R, S)}" fill="{PRIMARY}" fill-opacity=".22" stroke="{PRIMARY}" stroke-width="2" stroke-linejoin="round"/>{"".join(badges)}</svg>
    <div style="position:absolute;left:16px;right:16px;bottom:190px">{slider("Today 23:00", 0.15)}</div>
    <div style="position:absolute;left:0;right:0;bottom:-24px;height:190px;background:{SC};border-radius:28px 28px 0 0;padding:10px 24px">
      <div style="width:32px;height:4px;border-radius:2px;background:{OUTLINE};margin:0 auto 14px"></div>
      <div style="display:flex;align-items:center;gap:10px">{icon(I_CLOUD, 22, "#FFD54F")}<span style="font-size:18px;flex:1">Weather</span><span style="font-size:12px;padding:4px 10px;border-radius:8px;background:#4A3F12;color:#FFE38A">Limiting factor</span></div>
      <div style="font-size:14px;color:{ONV};margin-top:10px;line-height:1.45">{F[2]["d"]}</div></div>'''
V[10] = ("Badges + sheet", "Icon badges colored by score at each tip, value pills outside; a bottom sheet peeks with the limiting factor.", v10)

for n, (name, desc, fn) in V.items():
    (OUT / f"v{n:02d}.html").write_text(shell(name, fn(), bg=BG))
(OUT / "meta.txt").write_text("\n".join(f"{n}\t{a}\t{b}" for n, (a, b, _) in V.items()))
