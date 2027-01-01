"""Verifica por cálculo los resultados de la Práctica 4 de IPS.
Uso: python3 verificar.py   (necesita numpy)

Cada TF de la guía se compara con la integral de Fourier hecha por punto medio, y cada coeficiente de
la SF con su integral en un período. Las señales con deltas se comprueban reconstruyendo la señal."""
import numpy as np
pi, e, sinc = np.pi, np.exp, np.sinc          # np.sinc(x) = sen(pi x)/(pi x), igual que la cátedra
fallas = 0
def ok(nombre, a, b=True, tol=2e-4):
    global fallas
    bien = bool(np.max(np.abs(np.asarray(a) - np.asarray(b))) < tol)
    fallas += not bien
    print(("OK    " if bien else "FALLA ") + nombre)

U = lambda t: 1. * (t >= 0)
CAJ = lambda t: 1. * (np.abs(t) < .5)
TRI = lambda t: np.maximum(0, 1 - np.abs(t))
F = np.array([-2.3, -1, -.6, -.25, 0.01, .13, .5, .75, 1.2, 1.5, 3.1])
def TF(x, a, b, f=F, n=40000):                # integral de Fourier por punto medio en [a, b]
    d = (b - a) / n; t = a + d * (np.arange(n) + .5)
    return np.array([np.sum(x(t) * e(-2j * pi * g * t)) * d for g in np.atleast_1d(f)])
ITF = lambda X, a, b, t, n=40000: np.conj(TF(lambda f: np.conj(X(f)), a, b, t, n))

# ---------- 1 ----------
ok("1a  V = sinc^2", TF(TRI, -1, 1), sinc(F)**2)
ok("1a  V(0,5) = 4/pi^2; V(1) = V(3) = V(5) = 0", TF(TRI, -1, 1, [.5, 1, 3, 5]), [4 / pi**2, 0, 0, 0])
X = (1 - e(-1 - 2j * pi * F)) / (1 + 2j * pi * F); w = 2 * pi * F
ok("1b  X(f)", TF(lambda t: e(-t), 0, 1), X)
XP = (1 - e(-1) * (np.cos(w) - w * np.sin(w))) / (1 + w**2)
XN = 1j * (e(-1) * (np.sin(w) + w * np.cos(w)) - w) / (1 + w**2)
ok("1b  parte par", TF(lambda t: .5 * e(-abs(t)), -1, 1), XP)
ok("1b  parte impar", TF(lambda t: .5 * np.sign(t) * e(-abs(t)), -1, 1), XN)
ok("1b  por propiedades: Re X y j Im X", [X.real, 1j * X.imag], [XP, XN], 1e-9)
t = np.array([-1.3, -.4, .3, 1.7])            # escalón: antitransformar 1/(j2pi f) + delta/2
d = 1e-3; f = d * (np.arange(400000) + .5)    # valor principal: 2 * int_0^inf sen(2 pi f t)/(2 pi f) df
ok("1e  TF del escalón", [.5 + np.sum(np.sin(2 * pi * f * s) / (pi * f)) * d for s in t], U(t), 2e-3)
xf = lambda t: 2 * CAJ(t / 4 - .25) - CAJ(t - 1)
T = -2 + 1e-4 * (np.arange(60000) + .5)
ok("1f  X(0) = 7, x(0) = 2, energía = 13", [xf(T).sum() * 1e-4, xf(0), (xf(T)**2).sum() * 1e-4], [7, 2, 13], 1e-3)

# ---------- 2a ----------
ok("2a i", TF(lambda t: CAJ(t / 4 - 5), 18, 22), 4 * sinc(4 * F) * e(-40j * pi * F))
ok("2a ii", TF(lambda t: CAJ(t - 1) + TRI((t + 1) / 2), -3, 1.5), sinc(F) * e(-2j * pi * F) + 2 * sinc(2 * F)**2 * e(2j * pi * F))
ok("2a iii", TF(lambda t: e(-3 * t**2 + 2 * t), -8, 8), e(1 / 3) * (pi / 3)**.5 * e(-2j * pi * F / 3 - (pi * F)**2 / 3))
ok("2a iv, v  (antitransformar las deltas)", [e(-1j * pi * t), 1 + .5 * e(1j * pi * t) + .5 * e(-1j * pi * t)], [np.cos(pi * t) - 1j * np.sin(pi * t), 1 + np.cos(pi * t)], 1e-9)
S3 = lambda f: CAJ(f) * (.75 - f**2) + CAJ(abs(f) - 1) * (f**2 / 2 - 1.5 * abs(f) + 9 / 8)
ok("2a vi", ITF(S3, -1.5, 1.5, F), sinc(F)**3)
ok("2a vii: delta(5t-2) como cajón fino", TF(lambda t: 1e4 * CAJ(1e4 * (5 * t - 2)), .3999, .4001), e(-4j * pi * F / 5) / 5)
q8 = lambda t: np.where(abs(t) < .5, .75 - t**2, np.where(abs(t) < 1.5, .5 * (abs(t) - 1.5)**2, 0)) / 3   # tri*caj/3
ok("2a viii", TF(lambda t: q8(t - 2), .5, 3.5), sinc(F)**3 * e(-4j * pi * F) / 3)
ok("2a ix", TF(lambda t: np.sin(pi * t), -1, 1), 1j * (sinc(2 * F + 1) - sinc(2 * F - 1)))
ok("2a x", TF(lambda t: np.cos(pi * t), -1, 1), sinc(2 * F + 1) + sinc(2 * F - 1))
def s11(t):                                   # convolución hecha a mano: rampa exponencial en 3,5..4,5
    return np.where(t < 3.5, 0, np.where(t < 4.5, 1 - e(-(t - 3.5)), (1 - e(-1)) * e(-(t - 4.5))))
ok("2a xi", TF(s11, 3.5, 30, n=200000), sinc(F) * e(-8j * pi * F) / (1 + 2j * pi * F))
ok("2a xii izq.", TF(lambda t: CAJ(t / 4) + TRI(t + 1) + TRI(t - 1), -2, 2), 2 * sinc(F)**2 * np.cos(2 * pi * F) + 4 * sinc(4 * F))
Xs = lambda f: (e(-2j * pi * f) - sinc(f) * e(-1j * pi * f)) / (2 * (pi * f)**2)
ok("2a xii der.: su derivada es 2t en (0,1)", TF(lambda t: 2 * t, 0, 1), 2j * pi * F * Xs(F))

# ---------- 2b ----------
ds = lambda t: (np.cos(pi * t) - sinc(t)) / t
ok("2b i", ITF(lambda f: CAJ(2 * f) + 1j * f * CAJ(f), -.5, .5, F), sinc(F / 2) / 2 + ds(F) / (2 * pi))
ok("2b ii", TF(lambda t: .5 * e(1j * pi * t), -1, 1), sinc(2 * F - 1))
ok("2b iv", .5 * e(1j * pi / 3 + 8j * pi * F) + .5 * e(-1j * pi / 3 - 8j * pi * F), np.cos(8 * pi * F + pi / 3), 1e-9)
ok("2b v", ITF(lambda f: 1j * (TRI(f + 10) + TRI(f - 10)), -11, 11, F), 2j * sinc(F)**2 * np.cos(20 * pi * F))

# ---------- 3: salida de y' + 3y = x. Se comprueba la ecuación y el valor ----------
H = lambda f: 1 / (3 + 2j * pi * f)
def conv(x, t, L=12., n=120000):              # y(t) = int_0^L e^{-3s} x(t-s) ds
    s = L / n * (np.arange(n) + .5)
    return np.array([np.sum(e(-3 * s) * x(q - s)) * L / n for q in t])
t = np.array([-.3, -.1, .2, .45, .8, 1.9])
ok("3e  H(0), H(1), H(1,5)", [2, .5j, 0], [2 / 1, 2 * e(1j * pi / 2) / 4, 0], 1e-9)
ok("3g i", conv(lambda t: np.cos(2 * pi * t), t), np.cos(2 * pi * t - np.arctan(2 * pi / 3)) / (9 + 4 * pi**2)**.5)
ok("3g ii", conv(lambda t: np.cos(3 * pi * t) + np.sin(5 * pi * t), t), np.cos(3 * pi * t - np.arctan(pi)) / (3 * (1 + pi**2)**.5) + np.sin(5 * pi * t - np.arctan(5 * pi / 3)) / (9 + 25 * pi**2)**.5)
ok("3g iii", conv(lambda t: e(-2 * t) * U(t), t), (e(-2 * t) - e(-3 * t)) * U(t))
ok("3g iv", conv(lambda t: e(-3 * t) * U(t), t), t * e(-3 * t) * U(t))
ok("3g v", conv(CAJ, t), (1 - e(-3 * (t + .5))) / 3 * CAJ(t) + (1 - e(-3)) * e(-3 * (t - .5)) / 3 * U(t - .5))
k = np.arange(1, 4001); tt = np.array([.4, 1., 2.5])
serie = [1 / 9 + 2 * np.sum(np.cos(2 * pi * k * s / 3 - np.arctan(2 * pi * k / 9)) / (81 + 4 * pi**2 * k**2)**.5) for s in tt]
ok("3g vi = e^{-3t}/(1-e^{-9}) en (0,3)", serie, e(-3 * tt) / (1 - e(-9)))

# ---------- 4f ----------
n = np.arange(-7, 8)
SF = lambda p, T: TF(p, -T / 2, T / 2, n / T) / T
mod = lambda q, T: (lambda t: sum(q(t - k * T) for k in range(-2, 3)))
casos = {"i": (lambda t: e(-10j * pi * t), .2, 1. * (n == -1), 1), "ii": (lambda t: np.cos(pi * t + pi / 4), 2, e(1j * pi * n / 4) * (abs(n) == 1) / 2, .5),
  "iii": (mod(lambda t: CAJ(t / 4), 8), 8, .5 * sinc(n / 2), .5), "iv": (mod(lambda t: CAJ(t / 4 - 1), 8), 8, .5 * sinc(n / 2) * (-1.)**n, .5),
  "v": (mod(lambda t: CAJ(t / 4), 12), 12, sinc(n / 3) / 3, 1 / 3), "vi": (mod(lambda t: TRI(t / 4), 8), 8, .5 * sinc(n / 2)**2, 1 / 3)}
for i, (p, T, c, P) in casos.items():
    s = -T / 2 + T / 40000 * (np.arange(40000) + .5)
    ok(f"4f {i}: coeficientes y potencia", np.append(SF(p, T), np.mean(abs(p(s))**2)), np.append(c, P))
N = np.arange(-20000, 20001)
ok("4f: sum |c|^2 = P en iii, v y vi", [np.sum(c**2) for c in (.5 * sinc(N / 2), sinc(N / 3) / 3, .5 * sinc(N / 2)**2)], [.5, 1 / 3, 1 / 3])

# ---------- 5 ----------
h = lambda t: CAJ(2.5 * (t - .2)); H5 = lambda f: .4 * sinc(.4 * f) * e(-.4j * pi * f)
ok("5b  H(f)", TF(h, 0, .4), H5(F)); ok("5b  H(2,5) = 0", H5(2.5), 0)
ok("5b ii amplitud 0,3027", abs(H5(1)), .30273)
def conv5(x, t, m=8000): s = .4 / m * (np.arange(m) + .5); return np.array([np.sum(x(q - s)) * .4 / m for q in t])
ok("5b ii", conv5(lambda t: np.cos(2 * pi * t) + np.cos(5 * pi * t), t), .30273 * np.cos(2 * pi * (t - .2)))
x2 = mod(lambda t: CAJ(2.5 * t), .8)
ok("5b iii", SF(x2, .8), .5 * sinc(n / 2))
ok("5b iv SF", .5 * sinc(n / 2) * H5(1.25 * n), .2 * sinc(n / 2)**2 * e(-1j * pi * n / 2), 1e-9)
ok("5b iv en el tiempo: triángulos", conv5(x2, t), mod(lambda t: .4 * TRI((t - .2) / .4), .8)(t), 1e-3)
ok("5c", TF(lambda t: np.cos(pi * t) * np.cos(2 * pi * t), -1, 1, n / 2) / 2, .25 * ((abs(n) == 1) | (abs(n) == 3)))
ok("5d", TF(lambda t: np.cos(2 * pi * t)**2, -.25, .25, 2 * n) * 2, .5 * (n == 0) + .25 * (abs(n) == 1))

# ---------- 6: lo mismo que hacen los scripts de Octave ----------
def riemann(dt, f): t = np.arange(-round(2 / dt), round(2 / dt) + 1) * dt; return np.array([np.sum(dt * TRI(t / 2) * e(-2j * pi * g * t)) for g in f])
f = np.arange(-16, 17) * .125; Xa = 2 * sinc(2 * f)**2
for dt in (.5, .4, .2, .02): print(f"      6b dt = {dt}: error máximo {abs(riemann(dt, f) - Xa).max():.4f}")
ok("6b  dt = 0,5 repite el espectro cada 2 Hz: en f = 2 da 2", riemann(.5, [2.])[0], 2)
ok("6b  = suma de copias corridas 1/dt", riemann(.5, F), sum(2 * sinc(2 * (F - 2 * k))**2 for k in range(-3000, 3001)))
T = 8; t = np.arange(-500, 501) * T / 1000
def cK(K): ks = np.arange(-K, K + 1); return ks, np.array([T / 1000 / T * np.sum(CAJ(t / 4) * e(-2j * pi * k * t / T)) for k in ks])
def sint(ks, c): return sum(c[i] * e(2j * pi * k * t / T) for i, k in enumerate(ks)).real
ks, c = cK(19); ok("6c  coeficientes numéricos", c, .5 * sinc(ks / 2), 2e-3)
for K in (1, 5, 19, 101):
    ka = np.arange(-K, K + 1); print(f"      6d K = {K}: máximo {sint(ka, .5 * sinc(ka / 2)).max():.3f}")
H6 = lambda f: 2j * pi * f / (2j * pi * f + 1)**2; s = lambda t: t * e(-t) * U(t)
y = sum(s(t + 2 + 8 * k) - s(t - 2 + 8 * k) for k in range(8))
for K in (1, 5, 19):
    ka = np.arange(-K, K + 1); print(f"      6e K = {K}: error máximo {abs(sint(ka, .5 * sinc(ka / 2) * H6(ka / 8)) - y).max():.4f}")
ka = np.arange(-400, 401); ok("6e  salida exacta: t e^{-t} en cada salto", sint(ka, .5 * sinc(ka / 2) * H6(ka / 8)), y, 2e-3)
print("      6e máximo de la salida", round(y.max(), 4), "| |H| máximo", abs(H6(1 / (2 * pi))))
print("\nTodo coincide." if not fallas else f"\n{fallas} no coinciden.")
