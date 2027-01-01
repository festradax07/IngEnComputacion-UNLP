"""Verifica por cálculo los resultados de la Práctica 3 de IPS.
Uso: python3 verificar.py   (necesita numpy)

Cada resultado de la guía (una fórmula) se compara con una convolución hecha a fuerza bruta:
suma directa en discreto, integral numérica en continuo."""
import numpy as np

fallas = 0
def ok(nombre, cond):
    global fallas
    fallas += not cond
    print(("OK    " if cond else "FALLA ") + nombre)

# ---------- discreto: señales como funciones de n, suma directa ----------
M = 60
def conv(x, h, n):                      # suma sobre k, sin usar np.convolve
    return sum(x(k) * h(n - k) for k in range(-M, M + 1))
d = lambda k=0: (lambda n: 1. * (n == k))
u = lambda n: 1. * (n >= 0)
caj = lambda L: (lambda n: 1. * (abs(n) <= L // 2))
tri = lambda L: (lambda n: max(0, L - abs(n)) * 1.)
ig = lambda f, g, R=range(-12, 13): all(abs(f(n) - g(n)) < 1e-9 * (1 + abs(g(n))) for n in R)

# ---------- continuo: integral por punto medio ----------
def convc(x, h, t, a=-12., b=12., dx=1e-3):
    s = np.arange(a + dx / 2, b, dx)
    return float(np.sum(x(s) * h(t - s)) * dx)
U = lambda t: 1. * (t >= 0)
CAJ = lambda t: 1. * (np.abs(t) < .5)
TRI = lambda t: np.maximum(0, 1 - np.abs(t))
T = np.arange(-3, 6.01, .37)
igc = lambda x, h, y, R=T, tol=4e-3: all(abs(convc(x, h, t) - y(t)) < tol for t in R)

# ================= Ejercicio 1 =================
h1 = lambda n: .5 * d()(n) + .25 * d(1)(n)
ok("1a  h de S1 reproduce y1", ig(lambda n: conv(lambda k: 2 * d()(k), h1, n), lambda n: d()(n) + .5 * d(1)(n)))
x2 = lambda n: d()(n) + d(1)(n) + .5 * d(2)(n)
x3 = lambda n: d(-1)(n) + d()(n)
ok("1a  y2 = 1/2, 3/4, 1/2, 1/8", [conv(x2, h1, n) for n in range(-1, 5)] == [0, .5, .75, .5, .125, 0])
ok("1a  y3 = 1/2, 3/4, 1/4 desde n=-1", [conv(x3, h1, n) for n in range(-2, 3)] == [0, .5, .75, .25, 0])
h2 = lambda t: 2.4 * np.exp(-2 * np.clip(t, 0, None)) * U(t)
y1 = lambda t: 3 * (1 - np.exp(-2 * np.clip(t, 0, None))) * U(t)
ok("1c  h de S2 = 2,4 e^{-2t}u(t) reproduce y1", igc(lambda t: 2.5 * U(t), h2, y1))
ok("1b  y2 = 0,6 y1(t) + 0,2 y1(t-2,5)", igc(lambda t: 1.5 * U(t) + .5 * U(t - 2.5), h2, lambda t: .6 * y1(t) + .2 * y1(t - 2.5)))
ok("1b  y3 = 0,6 y1(t) - 0,6 y1(t-3)", igc(lambda t: 1.5 * (U(t) - U(t - 3)), h2, lambda t: .6 * (y1(t) - y1(t - 3))))
ok("1d  y4 = (1,2 t - 0,6 + 0,6 e^{-2t})u(t)", igc(lambda t: t * U(t), h2, lambda t: (1.2 * t - .6 + .6 * np.exp(-2 * np.clip(t, 0, None))) * U(t), tol=.02))

# ================= Ejercicio 2e =================
def hb(n, k):
    if k == 0: return 1. * (-1 <= n <= 0)
    return (1 / k) * (k - 1 <= n <= k + 3)
y = [sum(hb(n, k) for k in range(3)) for n in range(-2, 7)]
ok("2e  0, 1, 2, 3/2, 3/2, 3/2, 3/2, 1/2, 0", y == [0, 1, 2, 1.5, 1.5, 1.5, 1.5, .5, 0])

# ================= Ejercicio 3 =================
trap = lambda t: np.where(abs(t) < .5, 1, np.clip(1.5 - abs(t), 0, None))
par = lambda t: (t + 1.5)**2 * CAJ(t + 1) + (1.5 - 2 * t**2) * CAJ(t) + (t - 1.5)**2 * CAJ(t - 1)
ok("3b ii  triángulo centrado en 1", igc(CAJ, lambda t: CAJ(t - 1), lambda t: TRI(t - 1)))
ok("3b iii trapecio", igc(CAJ, lambda t: CAJ(t / 2), trap))
ok("3b iv  la misma señal, como suma de triángulos", all(abs(TRI(t + .5) + TRI(t - .5) - trap(t)) < 1e-12 for t in T))
ok("3b v   parábolas", igc(lambda t: 2 * TRI(t + 1), lambda t: CAJ(t - 1), par))
acum = lambda t: convc(lambda s: 2 * TRI(s + .5) - 2 * TRI(s - .5), U, t)
ok("3b vii la integral de vi es v", all(abs(acum(t) - par(t)) < 4e-3 for t in T))
E = lambda a: (lambda t: np.exp(-a * np.clip(t, 0, None)) * U(t))
ok("3b viii alfa=1, beta=3", igc(E(1), E(3), lambda t: (np.exp(-t) - np.exp(-3 * t)) / 2 * U(t)))
ok("3b viii alfa=beta=2", igc(E(2), E(2), lambda t: t * np.exp(-2 * t) * U(t)))
S = np.arange(-4, 4, 1e-3) + 5e-4
ok("3d  áreas: iii = 2, v = 2, vi = 0", all(abs(np.sum(f(S)) * 1e-3 - a) < 1e-3 for f, a in
   [(trap, 2), (par, 2), (lambda t: 2 * TRI(t + .5) - 2 * TRI(t - .5), 0)]))

# ================= Ejercicio 4 =================
R = range(-8, 9)
ok("4a i   8/7 (4^n - 8·0,5^n) u[n-2]", ig(lambda n: conv(lambda k: .5**k * u(k) if k >= 0 else 0, lambda k: 4.**k * u(k - 2) if k >= 2 else 0, n),
   lambda n: 8 / 7 * (4.**n - 8 * .5**n) * u(n - 2), R))
ok("4a ii  a^{-(n+2)} u[-n-2]", ig(lambda n: conv(d(-2), lambda k: .6**-k * u(-k), n), lambda n: .6**-(n + 2) * u(-n - 2), R))
ok("4a iii 5", ig(lambda n: conv(lambda k: 1., caj(5), n), lambda n: 5.))
ok("4a iv  (n+4)(n-3)/2 entre -3 y 2", ig(lambda n: conv(u, lambda k: k * caj(7)(k), n), lambda n: (n + 4) * (n - 3) / 2 * (-3 <= n < 3)))
ok("4a v   triángulo de 3 en n=1", ig(lambda n: conv(caj(3), lambda k: caj(3)(k - 1), n), lambda n: tri(3)(n - 1)))
hd = lambda n: d(1)(n) + 2 * d(2)(n) + d(3)(n)
ok("4d  h = 1, 2, 1 reproduce y = 1, 4, 5, 2", [conv(lambda k: d(1)(k) + 2 * d(2)(k), hd, n) for n in range(0, 8)] == [0, 0, 1, 4, 5, 2, 0, 0])

# ================= Ejercicio 5 =================
pm = lambda x, N, n: sum(x(n - m) for m in range(-N, N + 1)) / (2 * N + 1)
ok("5c  sale A para N = 1..6", all(abs(pm(lambda n: 1.7 + np.sin(2 * np.pi * n / (2 * N + 1)), N, n) - 1.7) < 1e-12 for N in range(1, 7) for n in range(-9, 10)))
D = lambda K, L: np.sin(np.pi * L / K) / (L * np.sin(np.pi / K))
ok("5d  A + D sen(2πn/K), con N = 2", all(abs(pm(lambda n: 1 + np.sin(2 * np.pi * n / K), 2, n) - 1 - D(K, 5) * np.sin(2 * np.pi * n / K)) < 1e-12
   for K in range(2, 30) for n in range(-9, 10)))
ok("5d  D(3) = D(4) = -0,2; D(6) = 0,2; D(7) = 0,36", np.allclose([D(3, 5), D(4, 5), D(6, 5), D(7, 5)], [-.2, -.2, .2, .36], atol=1e-3))

# ================= Ejercicio 6: las dos realizaciones, con registros =================
def ec(a, b, x):                        # la ecuación en diferencias, tal cual
    y = []
    for n in range(len(x)):
        s = sum(bj * x[n - j] for j, bj in enumerate(b) if n >= j) - sum(ai * y[n - i] for i, ai in enumerate(a) if i and n >= i)
        y.append(s / a[0])
    return y
def df2(a, b, x):                       # forma directa II: un solo juego de registros
    p = max(len(a), len(b)) - 1; r = [0.] * p; y = []
    a, b = a + [0] * (p + 1 - len(a)), b + [0] * (p + 1 - len(b))
    for xn in x:
        v = (xn - sum(a[i + 1] * r[i] for i in range(p))) / a[0]
        y.append(b[0] * v + sum(b[i + 1] * r[i] for i in range(p))); r = [v] + r[:-1]
    return y, p
x = list(np.random.default_rng(3).integers(-5, 6, 25).astype(float)); imp = [1.] + [0.] * 11
for nom, a, b, p in [("S1", [2, 1, 0, -4], [1, 0, 0, 0, 0, 3], 5), ("S2", [1], [1, -1, 2, 0, -3], 4)]:
    y, r = df2(a, b, x)
    ok(f"6   {nom}: las formas I y II dan la misma salida, con {p} retardos la II", np.allclose(y, ec(a, b, x)) and r == p)
ok("6   S1: h = 1/2, -1/4, 1/8, 15/16, -31/32, ...", np.allclose(ec([2, 1, 0, -4], [1, 0, 0, 0, 0, 3], imp)[:5], [.5, -.25, .125, 15 / 16, -31 / 32]))
ok("6   S2: h = 1, -1, 2, 0, -3 y después 0", ec([1], [1, -1, 2, 0, -3], imp)[:8] == [1, -1, 2, 0, -3, 0, 0, 0])
ra = np.abs(np.roots([2, 1, 0, -4])).max()
ok(f"6   S1 no es estable: un modo crece como {ra:.2f}^n", ra > 1)
ok("6   S4: h = (e^t - e^{-2t})/3 cumple h''+h'-2h = 0, h(0)=0, h'(0)=1",
   all(abs((np.exp(t) - 4 * np.exp(-2 * t) + np.exp(t) + 2 * np.exp(-2 * t) - 2 * np.exp(t) + 2 * np.exp(-2 * t)) / 3) < 1e-12 for t in (0, .5, 2)))

# ================= Ejercicio 7 (lo que hacen los scripts de Octave) =================
def sec(N1, N2, K=0):
    n = np.arange(N1, N2 + 1); x = 1. * (abs(n) <= 5); h = np.clip(10 - abs(n), 0, None) * 1.
    return np.arange(2 * N1, 2 * N2 + 1), np.convolve(np.roll(x, K), h)
n2, y = sec(-20, 20); z = n2[y != 0]
ok("7a  soporte de -14 a 14, máximo 80, suma 1100", (z[0], z[-1], y.max(), y.sum()) == (-14, 14, 80, 1100))
ok("7a iii K = 5 corre la salida 5 lugares", np.array_equal(sec(-20, 20, 5)[1][5:], y[:-5]))
z = n2[sec(-20, 20, 18)[1] != 0]
ok("7a iii K = 18 da la vuelta: aparece salida a la izquierda", z[0] < -14)
n = np.arange(-60, 61); h = np.where(n > 0, np.exp(-.2 * n), 0); n2 = np.arange(-120, 121)
y2 = np.convolve(1. * (n >= 0), h); inf = 1 / (np.exp(.2) - 1)
ver = np.where(n2 >= 1, inf * (1 - np.exp(-.2 * np.clip(n2, 0, None))), 0)
bien = np.abs(y2 - ver) < 1e-4
ok("7b  régimen de y2 = 4,52; de y3 = 6,77", abs(inf - 4.5167) < 1e-4 and abs(np.convolve(np.where(n >= 20, 1.5, 1. * (n >= 0)), h)[n2 == 60][0] - 1.5 * inf) < 3e-3)
ok("7b  y2 es correcta hasta 61 y se cae desde 62 (h[0] = 0)", bien[n2 <= 61].all() and y2[n2 == 62][0] < 3.8)
ok("7b  después de 61, y2 es la cola del pulso de 61 muestras", abs(y2[n2 == 70][0] - sum(np.exp(-.2 * k) for k in range(10, 61))) < 1e-9)
raise SystemExit(print("\nTodo coincide." if not fallas else f"\n{fallas} no coinciden.") or fallas > 0)
