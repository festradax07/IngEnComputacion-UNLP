"""Verifica por cálculo los resultados de la Práctica 1 de IPS.
Uso: python3 verificar.py   (necesita sympy y numpy)"""
from fractions import Fraction as F
import numpy as np
import sympy as sp

fallas = 0
def ok(nombre, cond):
    global fallas
    fallas += not cond
    print(("OK    " if cond else "FALLA ") + nombre)

# ---------- 1c: delta aproximada por un pulso angosto de área 1 ----------
eps = 1e-4
def integra(g, a, b, centro, ancho):
    """Integral orientada de a hasta b de g, que solo es no nula cerca de centro."""
    s = 1 if b >= a else -1
    lo, hi = max(min(a, b), centro - ancho), min(max(a, b), centro + ancho)
    if hi <= lo:
        return 0.0
    m = 20000
    x = lo + (np.arange(m) + .5) * (hi - lo) / m
    return s * float(np.mean(g(x)) * (hi - lo))
d = lambda x: (np.abs(x) < eps / 2) / eps
u = lambda x: (np.asarray(x) > 0).astype(float)
f = lambda x: np.exp(-x**2 / 50) + .3 * x
cerca = lambda p, q: abs(p - q) < 2e-3
ok("1c-i", all(cerca(integra(d, -50, t, 0, 1e-3), u(t)) for t in (-2, -.5, .5, 3)))
ok("1c-ii (incluye t<0)", all(cerca(integra(lambda x: d(x - 3), -2*t, 2*t, 3, 1e-3),
    u(2*t - 3) - u(-2*t - 3)) for t in (-4, -1.6, -1, 0, 1, 1.6, 4)))
ok("1c-iii", cerca(integra(lambda x: u(x/2 - 6) * d(x/3 - 5), 0, 50, 15, 1e-3), 3))
ok("1c-iv", all(cerca(integra(lambda x: f(a*t - 2 - x/3) * d((x - 5)/2), -99, a*t + b, 5, 1e-3),
    2*f(a*t - 11/3) * u(a*t + b - 5)) for a in (2, -1.5) for b in (0, 3) for t in (-4, -1, 2, 5)))

# ---------- 2: expresiones por tramos contra la definición ----------
h = lambda t: np.where((t >= -1) & (t < 1), t + 1, 0) + np.where((t >= 1) & (t < 3), 3 - t, 0)
t = np.linspace(-20, 10, 300007)
def tramos(*ps):
    return sum(np.where((t >= a) & (t < b), g(t), 0) for a, b, g in ps)
r3 = 3**.5
casos = {
 "2a": (h(t + 1), tramos((-2, 0, lambda t: t + 2), (0, 2, lambda t: 2 - t))),
 "2b": (h(2*t - 3), tramos((1, 2, lambda t: 2*t - 2), (2, 3, lambda t: 6 - 2*t))),
 "2c": (2*h(-(t + 10)/2), tramos((-16, -12, lambda t: t + 16), (-12, -8, lambda t: -t - 8))),
 "2d": (h(t/2) * (u(t + 2) - u(t - 2)), tramos((-2, 2, lambda t: t/2 + 1))),
 "2e": (h(t**2), tramos((-r3, -1, lambda t: 3 - t**2), (-1, 1, lambda t: 1 + t**2), (1, r3, lambda t: 3 - t**2))),
 "2f": ((h(t) - h(-t))/2, tramos((-3, -1, lambda t: -(3 + t)/2), (-1, 1, lambda t: t), (1, 3, lambda t: (3 - t)/2))),
 "2g": ((h(t) + h(-t))/2, tramos((-3, -1, lambda t: (3 + t)/2), (-1, 1, lambda t: 1 + 0*t), (1, 3, lambda t: (3 - t)/2))),
}
for k, (p, q) in casos.items():
    ok(k, np.max(np.abs(p - q)) < 1e-3)

# ---------- 3: secuencias (exacto) ----------
x = lambda n: F(int(0 <= n <= 4))
R = range(-30, 31)
sop = lambda g: {n: g(n) for n in R if g(n) != 0}
uno = lambda ns, v=F(1): {n: v for n in ns}
m = F(1, 2)
ok("3a", sop(lambda n: x(n - 1)) == uno(range(1, 6)))
ok("3b", sop(lambda n: x(2*n)) == uno((0, 1, 2)))
ok("3c", sop(lambda n: x(n*n)) == uno(range(-2, 3)))
ok("3d", sop(lambda n: x(-n - 3)) == uno(range(-7, -2)))
ok("3e", sop(lambda n: (x(n) - x(-n))/2) == {**uno(range(1, 5), m), **uno(range(-4, 0), -m)})
ok("3f", sop(lambda n: (x(n) + x(-n))/2) == {0: F(1), **uno(range(1, 5), m), **uno(range(-4, 0), m)})
ok("3g", sop(lambda n: x(n//2) if n % 2 == 0 else F(0)) == uno((0, 2, 4, 6, 8)))

# ---------- 4: períodos ----------
s = sp.symbols("s", real=True)
ok("4a T=10pi", sp.simplify(sp.sin(-(s + 10*sp.pi)/5) - sp.sin(-s/5)) == 0)
ok("4c = (1+sen 4t)/4", all(abs(float((sp.cos(2*s - sp.pi/4)**2/2 - (1 + sp.sin(4*s))/4).subs(s, v))) < 1e-12 for v in (.1, .7, 2.3)))
ok("4d T=4", sp.simplify(sp.exp(sp.I*sp.pi*4/2)) == 1)
ok("4g producto a suma", all(abs(2*np.cos(2*np.pi*v)*np.sin(10*v) - np.sin((10+2*np.pi)*v) - np.sin((10-2*np.pi)*v)) < 1e-12 for v in (.1, .7, 2.3)))
# con pi aproximado, f = Omega/(2 pi) es racional y N es su denominador
for pi_ap, Nb, Ne in ((F("3.14"), 157, 314), (F("3.1416"), 3927, 7854)):
    ok(f"4b/4e con pi={float(pi_ap)}: N={Nb}, {Ne}",
       (F(1, 5)/(2*pi_ap)).denominator == Nb and (F(1, 2)/(2*pi_ap)).denominator == Ne)

# ---------- 5: energía, potencia, valor medio ----------
T, A, w, ph = sp.symbols("T A w phi", positive=True)
k = sp.symbols("k", integer=True, nonnegative=True)
ok("5c-i", sp.integrate(1, (s, 0, T))/(2*T) == sp.Rational(1, 2))
per = 2*sp.pi/w
ok("5c-ii P", sp.simplify(sp.integrate((A*sp.sin(w*s + ph))**2, (s, 0, per))/per - A**2/2) == 0)
ok("5c-ii media", sp.simplify(sp.integrate(A*sp.sin(w*s + ph), (s, 0, per))) == 0)
ok("5c-iii media", sp.simplify(sp.integrate(2*sp.exp(6*sp.I*sp.pi*s), (s, 0, sp.Rational(1, 3)))) == 0)
ok("5c-iv E=4/3, suma=2", sp.summation(sp.Rational(1, 4)**k, (k, 0, sp.oo)) == sp.Rational(4, 3)
   and sp.summation(sp.Rational(1, 2)**k, (k, 0, sp.oo)) == 2)
N = 3*10**5; n = np.arange(-N, N + 1); v = 3.0*(n % 3 == 0)
ok("5c-v P=3, media=1", abs(np.mean(v**2) - 3) < 1e-4 and abs(np.mean(v) - 1) < 1e-4)
ok("5d E=24", sp.integrate((3*s)**2, (s, 0, 2)) == 24)
ok("5d E_P=E_N=12", sp.integrate((3*s/2)**2, (s, -2, 2)) == 12)
rng = np.random.default_rng(1); z = rng.normal(size=1001) + 1j*rng.normal(size=1001) + 2 - 1j
P = lambda q: np.mean(np.abs(q)**2); zp, zn = (z + z[::-1])/2, (z - z[::-1])/2
ok("5e/5f con señal compleja", abs(P(z) - P(zp) - P(zn)) < 1e-9 and abs(z.mean() - zp.mean()) < 1e-9)
ok("5g con señal compleja", abs(P(z) - P(z - z.mean()) - abs(z.mean())**2) < 1e-9)

print("\nTodo verificado" if not fallas else f"\n{fallas} FALLAS")
raise SystemExit(bool(fallas))
