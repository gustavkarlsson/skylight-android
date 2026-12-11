import pathlib, sys, tempfile

# Round 7: standard (non-modal) sheet without a scrim; the peeking factor's badge gets a thicker ring.
here = pathlib.Path(__file__).parent
out7_dir = pathlib.Path(sys.argv[1])
src = (here / "gen6.py").read_text()
src = src.replace("'<div style=\"position:fixed;inset:0;background:rgba(0,0,0,.45);z-index:7\"></div>'", "''")
src = src.replace('for k, (name, body) in V.items():', 'for k, (name, body) in []:')
sys.argv = [sys.argv[0], tempfile.mkdtemp()]
exec(src)
OUT = out7_dir; OUT.mkdir(parents=True, exist_ok=True)

# Undo the high-chance data from the last gen6 screen
for f, (s, v) in zip(F, [(0.60, "Kp 4"), (0.95, "100%"), (0.45, "Overcast"), (0.85, "65°")]):
    f["s"], f["v"] = s, v
S[:] = [f["s"] for f in F]
SEL = 1

def chart_peek(i):
    x, y = pt(206, 210, 118, i)
    c = cf(F[i]["s"])
    return chart_sel(206, 210, 118) + f'<circle cx="{x:.1f}" cy="{y:.1f}" r="21" fill="none" stroke="{c}" stroke-width="4.5"/>'

def top_peek(i):
    return f'''
    <div style="text-align:center;margin-top:12px;font-size:28px">Medium chance</div>
    {bell("top:0px")}
    <svg width="412" height="400" style="display:block">{chart_peek(i)}</svg>'''

V = {
    "p1": ("Peek, thick ring", top_peek(2) + f'<div style="position:absolute;left:0;right:0;bottom:164px">{bar_a()}</div>' + PEEK),
    "p2": ("Half open, no scrim", screen_top(selected=2) + f'<div style="position:absolute;left:0;right:0;bottom:164px">{bar_a()}</div>' + weather),
}
for k, (name, body) in V.items():
    (OUT / f"{k}.html").write_text(shell(name, body))
