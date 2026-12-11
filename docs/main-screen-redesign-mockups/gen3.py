import pathlib, sys

# Reuse theme, helpers and forecast data from gen2.py (everything before its time bar variants)
here = pathlib.Path(__file__).parent
out = sys.argv[1]
src = (here / "gen2.py").read_text()
src = src.replace('pathlib.Path(__file__).with_name("gen.py")', f'(pathlib.Path({str(here)!r}) / "gen.py")')
exec(src[:src.index("# ---- Time bar variants ----")])
OUT = pathlib.Path(out); OUT.mkdir(parents=True, exist_ok=True)

DIM = "#1C302D"
BRIGHT = "#E6FFFA"

def teal(s):  # dim -> primary -> near white
    s = s ** 1.8
    return mix(DIM, PRIMARY, s / 0.75) if s < 0.75 else mix(PRIMARY, BRIGHT, (s - 0.75) / 0.25)

def blue(s):  # deep blue -> primary -> near white
    s = s ** 1.8
    return mix("#1D2D52", "#4A8FB8", s / 0.4) if s < 0.4 else mix("#4A8FB8", PRIMARY, (s - 0.4) / 0.4) if s < 0.8 else mix(PRIMARY, BRIGHT, (s - 0.8) / 0.2)

def gstops(cf):
    return "".join(f'<stop offset="{t / (N - 1):.3f}" stop-color="{cf(SCORES[t])}"/>' for t in range(N))

def chart(cx, cy, R, cf):
    o = [grid(cx, cy, R, 4, circles=False, dash='stroke-dasharray="2 4"'),
         f'<polygon points="{poly(cx, cy, R, S)}" fill="{PRIMARY}" fill-opacity=".18" stroke="{PRIMARY}" stroke-width="2" stroke-linejoin="round"/>']
    for i, f in enumerate(F):
        x, y = pt(cx, cy, R, i)
        c = cf(f["s"])
        glow = f'<circle cx="{x:.1f}" cy="{y:.1f}" r="26" fill="{c}" opacity="{0.25 * f["s"] ** 2:.2f}" filter="url(#bg)"/>'
        o.append(glow + f'<g transform="translate({x - 20:.0f},{y - 20:.0f})"><circle cx="20" cy="20" r="20" fill="{SCH}" stroke="{c}" stroke-width="2"/>{icon(f["i"], 20, c, 10, 10)}</g>')
        px, py = pt(cx, cy, R + 46, i)
        if i in (1, 3): px, py = x, y + 40
        w = 8 * len(f["v"]) + 20
        o.append(f'<rect x="{px - w / 2:.0f}" y="{py - 13:.0f}" width="{w}" height="26" rx="13" fill="{SC}"/><text x="{px:.0f}" y="{py + 5:.0f}" text-anchor="middle" font-size="13" fill="{ON}">{f["v"]}</text>')
    return '<defs><filter id="bg" filterUnits="userSpaceOnUse" x="0" y="0" width="412" height="400"><feGaussianBlur stdDeviation="6"/></filter></defs>' + "".join(o)

def peek(cf):
    c = cf(F[2]["s"])
    return f'''<div style="position:absolute;left:0;right:0;bottom:-24px;height:164px;background:{SC};border-radius:28px 28px 0 0;padding:10px 24px">
  <div style="width:32px;height:4px;border-radius:2px;background:{OUTLINE};margin:0 auto 14px"></div>
  <div style="display:flex;align-items:center;gap:10px">{icon(I_CLOUD, 22, c)}<span style="font-size:18px;flex:1">Weather</span><span style="font-size:12px;padding:4px 10px;border-radius:8px;background:#004D46;color:#9EF2E5">Limiting factor</span></div>
  <div style="font-size:14px;color:{ONV};margin-top:10px;line-height:1.45">55 % clouds right now. Skies should clear around 00:30.</div></div>'''

def best_marker(cf, y=12, glow=False):
    xb = xs(BEST)
    c = cf(1.0)
    g = f'<radialGradient id="sg"><stop offset="0" stop-color="{PRIMARY}" stop-opacity=".6"/><stop offset="1" stop-color="{PRIMARY}" stop-opacity="0"/></radialGradient><circle cx="{xb:.1f}" cy="{y}" r="11" fill="url(#sg)"/>' if glow else ""
    return g + star(xb, y, 14, c) + f'<text x="{xb:.0f}" y="{y + 18}" text-anchor="middle" font-size="10" letter-spacing=".5" fill="{c}">BEST</text>'

DEFS = '<filter id="blur" filterUnits="userSpaceOnUse" x="0" y="-40" width="412" height="160"><feGaussianBlur stdDeviation="5"/></filter>'

def tb_flat(cf):
    return header() + f'''<svg width="412" height="80" style="display:block"><defs><linearGradient id="g">{gstops(cf)}</linearGradient>{DEFS}</defs>
      {best_marker(cf)}
      <rect x="{X0}" y="36" width="{W}" height="10" rx="5" fill="url(#g)"/>
      {thumb_bar(xs(SEL), 26, 56)}{day_labels(74)}</svg>'''

def tb_glow(cf):
    return header() + f'''<svg width="412" height="80" style="display:block"><defs><linearGradient id="g">{gstops(cf)}</linearGradient>
      <linearGradient id="ga">{"".join(f'<stop offset="{t / (N - 1):.3f}" stop-color="{PRIMARY}" stop-opacity="{SCORES[t] ** 3:.2f}"/>' for t in range(N))}</linearGradient>{DEFS}</defs>
      {best_marker(cf, glow=True)}
      <rect x="{X0}" y="30" width="{W}" height="22" rx="11" fill="url(#ga)" filter="url(#blur)"/>
      <rect x="{X0}" y="37" width="{W}" height="8" rx="4" fill="url(#g)"/>
      {thumb_bar(xs(SEL), 26, 56)}{day_labels(74)}</svg>'''

def tb_thick(cf):
    xb, xsel = xs(BEST), xs(SEL)
    return f'''<div style="display:flex;align-items:center;justify-content:space-between;padding:0 8px 4px 8px">
      <span style="font-size:16px;font-weight:500">{tlabel(SEL)}</span>
      <span style="display:flex;align-items:center;gap:4px;font-size:14px;font-weight:500;color:{PRIMARY};padding:6px 4px">{star(0, 0, 0)}<svg width="16" height="16" viewBox="0 0 24 24"><path fill="{PRIMARY}" d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"/></svg>Jump to best</span></div>
      <svg width="412" height="66" style="display:block"><defs><linearGradient id="g">{gstops(cf)}</linearGradient></defs>
      <rect x="{X0}" y="14" width="{W}" height="20" rx="10" fill="url(#g)"/>
      {star(xb, 24, 12, "#0E1513")}
      <rect x="{xsel - 4:.1f}" y="6" width="8" height="36" rx="4" fill="{ON}" stroke="{BG}" stroke-width="2"/>
      {day_labels(58)}</svg>'''

V = {
    1: ("Teal, flat", "Variant 1 as is, with dim teal to bright near-white instead of red to green. Factor icons use the same scale.", tb_flat, teal),
    2: ("Teal, glow", "The bright stretches glow like aurora. Dim hours fade into the background.", tb_glow, teal),
    3: ("Teal, thick", "A thicker 20dp track with the best star inside it, and a 'Jump to best' text button instead of the label above.", tb_thick, teal),
    4: ("Blue to teal", "Starts in a deep night blue and brightens through the primary teal to near-white.", tb_glow, blue),
}

for n, (name, desc, tb, cf) in V.items():
    body = f'''
    <div style="text-align:center;margin-top:12px;font-size:28px">Medium chance</div>
    {bell("top:0px")}
    <svg width="412" height="400" style="display:block">{chart(206, 210, 118, cf)}</svg>
    <div style="position:absolute;left:0;right:0;bottom:164px">{tb(cf)}</div>
    {peek(cf)}'''
    (OUT / f"b{n}.html").write_text(shell(name, body))
