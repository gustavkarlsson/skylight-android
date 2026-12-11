import pathlib, sys, tempfile

# Round 6: pill text, sheet states (peek / half open with scrim / hidden), limiting marker, steppers.
here = pathlib.Path(__file__).parent
final_out = pathlib.Path(sys.argv[1])
src = (here / "gen5.py").read_text()
src = src.replace("{extra}{icon(CLOSE, 24, ONV)}</div>", "{extra}</div>")  # no close button: tap outside to dismiss
src = src.replace(
    'def sheet(inner, top_px=250):\n    return f\'\'\'<div style="position:absolute;left:0;right:0;top:{top_px}px;bottom:-24px;background:{SC};',
    'def sheet(inner, top_px=430):\n    return f\'\'\'<div style="position:fixed;inset:0;background:rgba(0,0,0,.45);z-index:7"></div>'
    '<div style="position:absolute;z-index:8;overflow:hidden;left:0;right:0;top:{top_px}px;bottom:-24px;background:{SC};')
sys.argv = [sys.argv[0], tempfile.mkdtemp()]
exec(src)
OUT = final_out; OUT.mkdir(parents=True, exist_ok=True)

# Pill text: "Kp" + formatted Kp, the weather formatter's words, darkness % and latitude as today
F[0]["v"] = "Kp 4"; F[1]["v"] = "100%"; F[2]["v"] = "Overcast"; F[3]["v"] = "65°"

CHEV_L = "M15.41 7.41L14 6l-6 6 6 6 1.41-1.41L10.83 12z"
CHEV_R = "M10 6L8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z"
MINUS = "M19 13H5v-2h14v2z"
PLUS = "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"

def round_btn(path, size=36, bg=SCH):
    return f'<div style="width:{size}px;height:{size}px;border-radius:{size // 2}px;background:{bg};display:flex;align-items:center;justify-content:center;flex:none">{icon(path, 20, ON)}</div>'

def track_svg(x0=X0, x1=X1, width=412):
    w = x1 - x0
    def x(t): return x0 + w * t / (N - 1)
    mids = "".join(f'<line x1="{x(t):.1f}" y1="46" x2="{x(t):.1f}" y2="50" stroke="{OUTLINE}"/><text x="{x(t) + 3:.1f}" y="60" font-size="11" fill="{ONV}">{DAYS[(22 + t) // 24]}</text>' for t in MIDNIGHTS)
    stops_ = "".join(f'<stop offset="{t / (N - 1):.3f}" stop-color="{scol(SCORES[t])}"/>' for t in range(N))
    glow = "".join(f'<stop offset="{t / (N - 1):.3f}" stop-color="{scol(SCORES[t])}" stop-opacity="{SCORES[t] ** 3:.2f}"/>' for t in range(N))
    xb, xsel = x(BEST), x(SEL)
    return f'''<svg width="{width}" height="62" style="display:block"><defs><linearGradient id="g">{stops_}</linearGradient><linearGradient id="ga">{glow}</linearGradient>
      <filter id="blur" filterUnits="userSpaceOnUse" x="0" y="-40" width="{width}" height="160"><feGaussianBlur stdDeviation="5"/></filter>
      <radialGradient id="sg"><stop offset="0" stop-color="{TERT}" stop-opacity=".6"/><stop offset="1" stop-color="{TERT}" stop-opacity="0"/></radialGradient></defs>
      <circle cx="{xb:.1f}" cy="10" r="11" fill="url(#sg)"/>{star(xb, 10, 14, TERT)}
      <rect x="{x0}" y="18" width="{w}" height="22" rx="11" fill="url(#ga)" filter="url(#blur)"/>
      <rect x="{x0}" y="25" width="{w}" height="8" rx="4" fill="url(#g)"/>
      {thumb_bar(xsel, 14, 44)}{mids}</svg>'''

def bar_a():  # Steppers around the time label
    lv = level(SCORES[SEL])[0]
    return f'''<div style="display:flex;align-items:center;justify-content:space-between;padding:0 12px 4px 4px">
      <div style="display:flex;align-items:center;gap:2px">
        <div style="width:40px;height:40px;display:flex;align-items:center;justify-content:center">{icon(CHEV_L, 24, ON)}</div>
        <span style="font-size:16px;font-weight:500;min-width:104px;text-align:center">{tlabel(SEL)}</span>
        <div style="width:40px;height:40px;display:flex;align-items:center;justify-content:center">{icon(CHEV_R, 24, ON)}</div></div>
      {chip_best()}</div>{track_svg()}'''

def bar_b():  # Steppers at the ends of the track
    return f'''<div style="display:flex;align-items:center;justify-content:space-between;padding:0 16px 4px 16px">
      <span style="font-size:16px;font-weight:500">{tlabel(SEL)}</span>{chip_best()}</div>
      <div style="display:flex;align-items:center;padding:0 8px;gap:0">
        <div style="margin-top:-14px">{round_btn(MINUS)}</div>
        <div style="flex:1">{track_svg(12, 304, 316)}</div>
        <div style="margin-top:-14px">{round_btn(PLUS)}</div></div>'''

def chart_marked(selected=None, mark=False):
    s = chart_sel(206, 210, 118, selected)
    if mark:  # an amber "Limiting" tag beside the weather badge
        x, y = pt(206, 210, 118, 2)
        s += (f'<rect x="{x + 26:.0f}" y="{y - 11:.0f}" width="64" height="22" rx="6" fill="#4A3F12"/>'
              f'<text x="{x + 58:.0f}" y="{y + 4:.0f}" text-anchor="middle" font-size="11" fill="#FFE38A">Limiting</text>')
    return s

def screen_top(headline="Medium chance", selected=None, mark=False):
    return f'''
    <div style="text-align:center;margin-top:12px;font-size:28px">{headline}</div>
    {bell("top:0px")}
    <svg width="412" height="400" style="display:block">{chart_marked(selected, mark)}</svg>'''

PEEK = peek(cf)
V = {}
V["s1"] = ("Peek, color only, steppers by label", screen_top() + f'<div style="position:absolute;left:0;right:0;bottom:164px">{bar_a()}</div>' + PEEK)
V["s2"] = ("Peek, Limiting tag, steppers at track ends", screen_top(mark=True) + f'<div style="position:absolute;left:0;right:0;bottom:164px">{bar_b()}</div>' + PEEK)
V["s3"] = ("Weather half open", screen_top(selected=2) + f'<div style="position:absolute;left:0;right:0;bottom:164px">{bar_a()}</div>' + weather)
V["s4"] = ("Kp half open", screen_top(selected=0) + f'<div style="position:absolute;left:0;right:0;bottom:164px">{bar_a()}</div>' + kpsheet)

# Nothing limiting: high chance at the best time, and no sheet at all
saved = [dict(f) for f in F], list(S), SEL
for f, s, v in zip(F, [0.92, 0.95, 0.85, 0.85], ["Kp 6", "100%", "Clear", "65°"]):
    f["s"], f["v"] = s, v
S[:] = [f["s"] for f in F]
SEL = BEST
V["s5"] = ("No limiting factor", screen_top("High chance") + f'<div style="position:absolute;left:0;right:0;bottom:24px">{bar_a()}</div>')

for k, (name, body) in V.items():
    (OUT / f"{k}.html").write_text(shell(name, body))
