import math, pathlib, sys

here = pathlib.Path(__file__).parent
out = sys.argv[1]
src3 = (here / "gen3.py").read_text()
exec(src3[:src3.index("V = {")])
OUT = pathlib.Path(out); OUT.mkdir(parents=True, exist_ok=True)

cf = scol

def peek(cf):
    return f'''<div style="position:absolute;left:0;right:0;bottom:-24px;height:164px;background:{SC};border-radius:28px 28px 0 0;padding:10px 24px">
  <div style="width:32px;height:4px;border-radius:2px;background:{OUTLINE};margin:0 auto 14px"></div>
  <div style="display:flex;align-items:center;gap:10px">{icon(I_CLOUD, 22, cf(F[2]["s"]))}<span style="font-size:18px;flex:1">Weather</span><span style="font-size:12px;padding:4px 10px;border-radius:8px;background:#4A3F12;color:#FFE38A">Limiting factor</span></div>
  <div style="font-size:14px;color:{ONV};margin-top:10px;line-height:1.45">55 % clouds right now. Skies should clear around 00:30.</div></div>'''
STAR = "M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"
CLOSE = "M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"
PIN = "M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5a2.5 2.5 0 0 1 0-5 2.5 2.5 0 0 1 0 5z"

def chip_best():
    return f'''<div style="display:flex;align-items:center;gap:6px;padding:6px 12px 6px 8px;border-radius:8px;border:1px solid {OUTV};font-size:13px;color:{ON}">
      {icon(STAR, 16, TERT)}Best: Sun {clock(BEST):02d}:00</div>'''

def tb_glow_chip():
    xb = xs(BEST)
    return header(chip_best()) + f'''<svg width="412" height="62" style="display:block"><defs><linearGradient id="g">{gstops(cf)}</linearGradient>
      <linearGradient id="ga">{"".join(f'<stop offset="{t / (N - 1):.3f}" stop-color="{scol(SCORES[t])}" stop-opacity="{SCORES[t] ** 3:.2f}"/>' for t in range(N))}</linearGradient>{DEFS}
      <radialGradient id="sg"><stop offset="0" stop-color="{TERT}" stop-opacity=".6"/><stop offset="1" stop-color="{TERT}" stop-opacity="0"/></radialGradient></defs>
      <circle cx="{xb:.1f}" cy="10" r="11" fill="url(#sg)"/>{star(xb, 10, 14, TERT)}
      <rect x="{X0}" y="18" width="{W}" height="22" rx="11" fill="url(#ga)" filter="url(#blur)"/>
      <rect x="{X0}" y="25" width="{W}" height="8" rx="4" fill="url(#g)"/>
      {thumb_bar(xs(SEL), 14, 44)}{day_labels(60)}</svg>'''

def chart_sel(cx, cy, R, selected=None):
    o = [grid(cx, cy, R, 4, circles=False, dash='stroke-dasharray="2 4"'),
         f'<polygon points="{poly(cx, cy, R, S)}" fill="{PRIMARY}" fill-opacity=".18" stroke="{PRIMARY}" stroke-width="2" stroke-linejoin="round"/>']
    for i, f in enumerate(F):
        x, y = pt(cx, cy, R, i)
        c = cf(f["s"])
        if i == selected:
            o.append(f'<circle cx="{x:.1f}" cy="{y:.1f}" r="30" fill="url(#selg)"/>'
                     f'<g transform="translate({x - 20:.0f},{y - 20:.0f})"><circle cx="20" cy="20" r="20" fill="{c}"/>{icon(f["i"], 20, "#1A1A1A", 10, 10)}</g>')
        else:
            op = .5 if selected is not None else 1
            o.append(f'<g opacity="{op}"><circle cx="{x:.1f}" cy="{y:.1f}" r="26" fill="{c}" opacity="{0.25 * f["s"] ** 2:.2f}" filter="url(#bg)"/>'
                     f'<g transform="translate({x - 20:.0f},{y - 20:.0f})"><circle cx="20" cy="20" r="20" fill="{SCH}" stroke="{c}" stroke-width="2"/>{icon(f["i"], 20, c, 10, 10)}</g></g>')
        px, py = pt(cx, cy, R + 46, i)
        if i in (1, 3): px, py = x, y + 40
        w = 8 * len(f["v"]) + 20
        o.append(f'<rect x="{px - w / 2:.0f}" y="{py - 13:.0f}" width="{w}" height="26" rx="13" fill="{SC}"/><text x="{px:.0f}" y="{py + 5:.0f}" text-anchor="middle" font-size="13" fill="{ON}">{f["v"]}</text>')
    return (f'<defs><filter id="bg" filterUnits="userSpaceOnUse" x="0" y="0" width="412" height="400"><feGaussianBlur stdDeviation="6"/></filter>'
            f'<radialGradient id="selg"><stop offset="0" stop-color="{cf(F[selected]["s"]) if selected is not None else PRIMARY}" stop-opacity=".5"/><stop offset="1" stop-color="{cf(F[selected]["s"]) if selected is not None else PRIMARY}" stop-opacity="0"/></radialGradient></defs>' + "".join(o))

def top(selected=None):
    return f'''
    <div style="text-align:center;margin-top:12px;font-size:28px">Medium chance</div>
    {bell("top:0px")}
    <svg width="412" height="400" style="display:block">{chart_sel(206, 210, 118, selected)}</svg>'''

# ---- Main screen ----
main = top() + f'''<div style="position:absolute;left:0;right:0;bottom:164px">{tb_glow_chip()}</div>{peek(cf)}'''
(OUT / "m.html").write_text(shell("Main", main))

# ---- Factor sheets ----
def sheet(inner, top_px=250):
    return f'''<div style="position:absolute;left:0;right:0;top:{top_px}px;bottom:-24px;background:{SC};border-radius:28px 28px 0 0;padding:10px 24px;box-shadow:0 -8px 24px rgba(0,0,0,.45)">
      <div style="width:32px;height:4px;border-radius:2px;background:{OUTLINE};margin:0 auto 16px"></div>{inner}</div>'''

def title_row(ic, s, title, extra=""):
    return f'''<div style="display:flex;align-items:center;gap:10px">{icon(ic, 24, cf(s))}<span style="font-size:22px;flex:1">{title}</span>{extra}{icon(CLOSE, 24, ONV)}</div>'''

def value_row(big, small, color=PRIMARY):
    return f'<div style="display:flex;align-items:baseline;gap:10px;margin-top:12px"><span style="font-size:32px;color:{color}">{big}</span><span style="color:{ONV}">{small}</span></div>'

def section(t):
    return f'<div style="font-size:12px;letter-spacing:.8px;color:{PRIMARY};margin:18px 0 8px">{t}</div>'

def para(t, color=ONV):
    return f'<div style="font-size:14px;color:{color};line-height:1.5">{t}</div>'

def chip(text, ic=None):
    i = icon(ic, 14, "#9EF2E5") if ic else ""
    return f'<span style="display:inline-flex;align-items:center;gap:4px;font-size:12px;padding:4px 10px;border-radius:8px;background:#004D46;color:#9EF2E5">{i}{text}</span>'

LIMIT = '<span style="font-size:12px;padding:4px 10px;border-radius:8px;background:#4A3F12;color:#FFE38A">Limiting factor</span>'

# Weather: hourly forecast is the star of the show
clouds = [55, 48, 40, 28, 15, 10, 8, 8, 10, 12, 18, 25]
def weather_bars():
    w, h = 364 / 12, 64
    o = []
    for i, c in enumerate(clouds):
        v = 1 - c / 100
        bh = max(4, h * v)
        o.append(f'<rect x="{i * w + 2:.1f}" y="{h - bh:.1f}" width="{w - 4:.1f}" height="{bh:.1f}" rx="3" fill="{cf(v)}"/>')
        if i % 2 == 0:
            o.append(f'<text x="{i * w + w / 2:.1f}" y="{h + 16}" text-anchor="middle" font-size="10" fill="{ONV}">{(23 + i) % 24:02d}</text>')
    x = 1.5 * w + w / 2 + 6
    o.append(f'<line x1="{x:.0f}" y1="0" x2="{x:.0f}" y2="{h}" stroke="{TERT}" stroke-dasharray="2 3"/><text x="{x + 4:.0f}" y="10" font-size="10" fill="{TERT}">clears</text>')
    return f'<svg width="364" height="{h + 20}">{"".join(o)}</svg>'

weather = sheet(
    title_row(I_CLOUD, 0.45, "Weather", LIMIT + '<span style="width:4px"></span>')
    + value_row("55 %", "cloud cover · Today 23:00", cf(0.45))
    + para("This is what's holding tonight back. Skies should clear around <b style='color:#FFB0CB'>00:30</b>.", ON)
    + section("CLEAR SKY, NEXT 12 HOURS") + weather_bars()
    + section("WHAT IT MEANS")
    + para("Bad weather can block your view of the aurora. This value indicates the current weather conditions. Clear skies ensure good visibility of the aurora.")
)

# Kp: a scale plus a multi-day forecast in 3-hour blocks
kp_fc = [4, 4, 4, 3, 3, 2, 2, 3, 3, 3, 3, 3, 4, 5, 6, 6, 5]
def kp_scale():
    segs = "".join(f'<rect x="{k * 36.4 + 1:.1f}" y="14" width="34.4" height="10" rx="2" fill="{cf(min(1, k / 7))}"/>' for k in range(10))
    ticks = "".join(f'<text x="{k * 36.4 + 18.2:.1f}" y="40" text-anchor="middle" font-size="11" fill="{ON if k == 4 else ONV}" font-weight="{600 if k == 4 else 400}">{k}</text>' for k in range(10))
    x3 = 3 * 36.4
    return (f'<svg width="364" height="46"><line x1="{x3:.1f}" y1="2" x2="{x3:.1f}" y2="28" stroke="{ON}" stroke-dasharray="2 2"/>'
            f'<text x="{x3 + 4:.1f}" y="9" font-size="10" fill="{ON}">enough here</text>{segs}'
            f'<rect x="{4 * 36.4 + 16.2:.1f}" y="8" width="4" height="22" rx="2" fill="{ON}"/>{ticks}</svg>')

def kp_forecast():
    w, h = 364 / len(kp_fc), 56
    o = []
    for i, k in enumerate(kp_fc):
        bh = h * k / 9
        o.append(f'<rect x="{i * w + 1.5:.1f}" y="{h - bh:.1f}" width="{w - 3:.1f}" height="{bh:.1f}" rx="2" fill="{cf(min(1, k / 7))}"/>')
    y3 = h - h * 3 / 9
    o.append(f'<line x1="0" y1="{y3:.1f}" x2="364" y2="{y3:.1f}" stroke="{ON}" stroke-opacity=".5" stroke-dasharray="2 3"/>')
    for i, d in [(1, "Sat"), (9, "Sun")]:
        o.append(f'<text x="{i * w + 2:.1f}" y="{h + 16}" font-size="10" fill="{ONV}">{d}</text>')
    return f'<svg width="364" height="{h + 20}">{"".join(o)}</svg>'

kpsheet = sheet(
    title_row(I_BOLT, 0.6, "Kp index")
    + value_row("Kp 4", "moderate activity", cf(0.6))
    + f'<div style="margin-top:12px">{kp_scale()}</div>'
    + para("At your latitude, Kp 3 or more is usually enough.", ON)
    + section("FORECAST, 3-HOUR BLOCKS") + kp_forecast()
    + para("Rising to <b style='color:#FFB0CB'>Kp 6</b> on Sunday evening.", ON)
    + section("WHAT IT MEANS")
    + para("The solar wind hitting the Earth's magnetosphere causes the aurora. The Kp index measures this from 0 to 9. A higher value means a higher chance to see the aurora.")
)

# Darkness: the sun's path over the next 24 h, with twilight bands
def elev(c): return -22.5 + 22 * math.cos(2 * math.pi * (c - 12) / 24)
def sun_chart():
    w, h = 364, 96
    def y(e): return 16 + (h - 16) * (-e) / 50
    bands = "".join(f'<rect x="0" y="{y(a):.1f}" width="{w}" height="{y(b) - y(a):.1f}" fill="{PRIMARY}" opacity="{op}"/>'
                    for a, b, op in [(0, -6, .02), (-6, -12, .05), (-12, -18, .1), (-18, -50, .16)])
    labels = "".join(f'<text x="4" y="{y(e) - 3:.1f}" font-size="9" fill="{ONV}">{t}</text>' for e, t in [(0, "horizon"), (-12, "dark enough")])
    pts = " ".join(f"{w * k / 96:.1f},{y(elev((22 + k / 4) % 24)):.1f}" for k in range(97))
    x_now = 0
    hours = "".join(f'<text x="{w * hh / 24:.1f}" y="{h + 16}" text-anchor="middle" font-size="10" fill="{ONV}">{(22 + hh) % 24:02d}</text>' for hh in (2, 6, 10, 14, 18))
    return (f'<svg width="{w}" height="{h + 20}">{bands}<line x1="0" y1="{y(0):.1f}" x2="{w}" y2="{y(0):.1f}" stroke="{OUTLINE}"/>'
            f'<line x1="0" y1="{y(-12):.1f}" x2="{w}" y2="{y(-12):.1f}" stroke="{OUTLINE}" stroke-dasharray="2 3"/>{labels}'
            f'<polyline points="{pts}" fill="none" stroke="{ON}" stroke-width="2"/>'
            f'<circle cx="{x_now + 3}" cy="{y(elev(22)):.1f}" r="5" fill="{TERT}" stroke="{BG}" stroke-width="2"/>{hours}</svg>')

darksheet = sheet(
    title_row(I_MOON, 0.95, "Outdoor darkness")
    + value_row("Night", "sun 42° below the horizon", cf(0.95))
    + para("Dark enough until <b>07:50</b>, and again from <b>16:10</b>. It's polar night: the sun won't rise tomorrow.", ON)
    + section("SUN POSITION, NEXT 24 HOURS") + sun_chart()
    + section("WHAT IT MEANS")
    + para("The aurora is only visible in the dark, so the position of the sun matters. This shows how dark it is where you are, based on the sun's position.")
)

# Location: static, so no forecast. A polar map and a latitude scale instead
def polar_map():
    cx, cy, R = 70, 70, 66
    def r(lat): return (90 - lat) * R / 30
    a = math.radians(125)
    ux, uy = cx + r(65.2) * math.cos(a), cy + r(65.2) * math.sin(a)
    return f'''<svg width="140" height="140"><defs><radialGradient id="ov" cx="50%" cy="50%" r="50%">
      <stop offset="{r(73) / r(61):.2f}" stop-color="{PRIMARY}" stop-opacity="0"/><stop offset="{r(67) / r(61):.2f}" stop-color="{PRIMARY}" stop-opacity=".55"/><stop offset="1" stop-color="{PRIMARY}" stop-opacity="0"/></radialGradient></defs>
      <circle cx="{cx}" cy="{cy}" r="{R}" fill="{SCH}"/>
      <circle cx="{cx}" cy="{cy}" r="{r(61):.1f}" fill="url(#ov)"/>
      {"".join(f'<circle cx="{cx}" cy="{cy}" r="{r(l):.1f}" fill="none" stroke="{OUTV}" stroke-dasharray="2 3"/>' for l in (80, 70))}
      <circle cx="{cx}" cy="{cy}" r="2" fill="{ONV}"/>
      <circle cx="{ux:.1f}" cy="{uy:.1f}" r="7" fill="{TERT}" opacity=".35"/><circle cx="{ux:.1f}" cy="{uy:.1f}" r="4" fill="{TERT}"/>
      <text x="{ux + 8:.1f}" y="{uy + 4:.1f}" font-size="11" fill="{ON}">You</text></svg>'''

def lat_scale():
    w = 364
    def x(l): return (l - 50) / 30 * w
    st = "".join(f'<stop offset="{(l - 50) / 30:.3f}" stop-color="{cf(max(0, 1 - abs(l - 67) / 12))}"/>' for l in range(50, 81))
    ticks = "".join(f'<text x="{x(l):.1f}" y="40" text-anchor="middle" font-size="10" fill="{ONV}">{l}°</text>' for l in (55, 60, 67, 75))
    return (f'<svg width="{w}" height="46"><defs><linearGradient id="lat">{st}</linearGradient></defs>'
            f'<rect x="0" y="14" width="{w}" height="10" rx="5" fill="url(#lat)"/>'
            f'<text x="{x(67):.1f}" y="9" text-anchor="middle" font-size="10" fill="{ON}">best</text>'
            f'<rect x="{x(65.2) - 2:.1f}" y="8" width="4" height="22" rx="2" fill="{ON}"/>{ticks}</svg>')

locsheet = sheet(
    title_row(I_GLOBE, 0.85, "Geomagnetic location")
    + value_row("65°", "geomagnetic latitude", cf(0.85))
    + f'''<div style="display:flex;gap:16px;align-items:center;margin-top:12px">{polar_map()}
      <div style="flex:1">{para("You're near the auroral oval, where the aurora shows up most often.", ON)}
      <div style="margin-top:10px">{chip("Only changes if you move", PIN)}</div></div></div>'''
    + f'<div style="margin-top:12px">{lat_scale()}</div>'
    + section("WHAT IT MEANS")
    + para("The aurora is only visible close to the geomagnetic poles, near the magnetic north and south poles. The best latitude for aurora sightings is around 67° and −67°.")
)

for name, idx, body in [("weather", 2, weather), ("kp", 0, kpsheet), ("darkness", 1, darksheet), ("location", 3, locsheet)]:
    (OUT / f"f_{name}.html").write_text(shell(name, top(idx) + body))
