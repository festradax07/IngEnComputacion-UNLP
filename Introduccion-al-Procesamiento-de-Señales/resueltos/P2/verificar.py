"""Verifica por cálculo los resultados de la Práctica 2 de IPS.
Uso: python3 verificar.py   (necesita numpy)

Que una propiedad se cumpla en miles de pruebas NO la demuestra: para eso están las
demostraciones de la guía. Acá se controla que ninguna prueba las contradiga, y que cada
contraejemplo de la guía funcione de verdad."""
import numpy as np

rng = np.random.default_rng(2)
fallas = 0
def ok(nombre, cond):
    global fallas
    fallas += not cond
    print(("OK    " if cond else "FALLA ") + nombre)

# ================= Ejercicio 1: sistemas discretos =================
# Una señal es una función de n entero. Cada sistema recibe una señal y devuelve otra.
d = lambda k=0, h=1: (lambda n: h * (n == k))
suma = lambda *s: (lambda n: sum(q(n) for q in s))
esc = lambda c, s: (lambda n: c * s(n))
corr = lambda s, k: (lambda n: s(n - k))

def S3(b):
    def H(x):                       # recursión en reposo; las entradas arrancan después de -60
        memo = {}
        def y(n):
            v = 0
            for m in range(-60, n + 1):
                v = memo[m] = x(m) + b * v
            return v
        return y
    return H
def S1(x): return lambda n: x(n) + .5 * x(n - 1)
def S2(x): return lambda n: x(n) * .5 * x(n - 1)
def S4(x, n0=2): return lambda n: sum(x(k) for k in range(n - n0, n + n0 + 1))
def S5(x): return lambda n: n * x(n)
def S6(x): return lambda n: x(n * n)
def S7(x): return lambda n: x(-n)
def S8(x, c=3): return lambda n: max(-c, min(c, x(n)))
N = range(-12, 13)
ig = lambda f, g, R=N: all(abs(f(n) - g(n)) < 1e-9 for n in R)

xi, xii, xiii = d(0, 5), d(1, 3), suma(d(0), d(1, 2))
caj = lambda n: 1 * (abs(n) <= 2)       # cajón de 2*n0+1 muestras, con n0 = 2
u = lambda n: 1 * (n >= 0)
cero = lambda n: 0
tabla = {
 "S1": (S1, [suma(d(0, 5), d(1, 2.5)), suma(d(1, 3), d(2, 1.5)), suma(d(0), d(1, 2.5), d(2))]),
 "S2": (S2, [cero, cero, d(1)]),
 "S4": (S4, [esc(5, caj), esc(3, corr(caj, 1)), suma(caj, esc(2, corr(caj, 1)))]),
 "S5": (S5, [cero, d(1, 3), d(1, 2)]),
 "S6": (S6, [d(0, 5), suma(d(-1, 3), d(1, 3)), suma(d(-1, 2), d(0), d(1, 2))]),
 "S7": (S7, [d(0, 5), d(-1, 3), suma(d(0), d(-1, 2))]),
 "S8": (S8, [d(0, 3), d(1, 3), suma(d(0), d(1, 2))]),
}
for b in (.5, 2):
    p = lambda n, b=b: b ** n if n >= 0 else 0
    tabla[f"S3 b={b}"] = (S3(b), [esc(5, p), esc(3, corr(p, 1)), suma(p, esc(2, corr(p, 1)))])
for k, (H, sal) in tabla.items():
    ok(f"1a {k}", all(ig(H(x), y) for x, y in zip((xi, xii, xiii), sal)))

def azar(tope=6):
    v = rng.integers(-tope, tope + 1, 41)
    return lambda n: int(v[n + 20]) if abs(n) <= 20 else 0

def lineal(H):
    for _ in range(30):
        x, y, a, b = azar(), azar(), *map(int, rng.integers(-3, 4, 2))
        if not ig(H(suma(esc(a, x), esc(b, y))), suma(esc(a, H(x)), esc(b, H(y)))): return False
    return True
def invariante(H):
    return all(ig(H(corr(x, k)), corr(H(x), k)) for x in (azar() for _ in range(10)) for k in (-3, 1, 4))
def causal(H):      # cambiar el futuro de la entrada no puede cambiar el pasado de la salida
    for _ in range(10):
        x, z = azar(), azar()
        for n0 in range(-6, 7):
            w = lambda n: x(n) if n <= n0 else z(n)
            if abs(H(w)(n0) - H(x)(n0)) > 1e-9: return False
    return True
def con_memoria(H):  # cambiar todo menos el instante n0
    for _ in range(10):
        x, z = azar(), azar()
        for n0 in range(-6, 7):
            w = lambda n: x(n) if n == n0 else z(n)
            if abs(H(w)(n0) - H(x)(n0)) > 1e-9: return True
    return False
#            lineal invar  causal memoria   (la estabilidad va aparte)
esperado = {"S1": (S1, 1, 1, 1, 1), "S2": (S2, 0, 1, 1, 1), "S3": (S3(.5), 1, 1, 1, 1), "S4": (S4, 1, 1, 0, 1),
            "S5": (S5, 1, 0, 1, 0), "S6": (S6, 1, 0, 0, 1), "S7": (S7, 1, 0, 0, 1), "S8": (S8, 0, 1, 1, 0)}
for k, (H, *e) in esperado.items():
    ok(f"1b-c {k} lineal/invariante/causal/memoria", [lineal(H), invariante(H), causal(H), con_memoria(H)] == [bool(v) for v in e])

# contraejemplos citados en la guía
ok("1c S2: dos entradas con salida nula cuya suma no da nula", ig(S2(d(0)), cero) and ig(S2(d(1, 2)), cero) and not ig(S2(xiii), cero))
ok("1c S5: corrimiento", ig(S5(d(0)), cero) and not ig(S5(d(1)), cero))
ok("1c S6: delta en 2 da cero, en 1 da dos deltas", ig(S6(d(2)), cero) and ig(S6(d(1)), suma(d(1), d(-1))))
ok("1c S8: homogeneidad", S8(d(0))(0) * 5 == 5 and S8(xi)(0) == 3)
cota = lambda H, R=range(-15, 16): max(abs(H(x)(n)) for x in (azar(4) for _ in range(30)) for n in R)
ok("1c cotas con |x|<=4", cota(S1) <= 6 and cota(S2) <= 8 and cota(S4) <= 20 and cota(S6) <= 4 and cota(S7) <= 4 and cota(S8) <= 3 and cota(S3(.5)) <= 8)
ok("1c cotas alcanzables", S1(lambda n: 4)(0) == 6 and S2(lambda n: 4)(0) == 8 and S4(lambda n: 4)(0) == 20)
ok("1c S3 inestable: b=1 con escalón, b=-1 con (-1)^n u[n]",
   S3(1)(u)(30) == 31 and abs(S3(-1)(lambda n: (-1) ** n * u(n))(30)) == 31)

# ================= Ejercicio 2: sistemas continuos =================
h = 1e-3
t = np.arange(-8, 8, h) + h / 2
I = lambda v: np.cumsum(v) * h                     # integral desde la izquierda de la grilla
en = lambda v, s: np.interp(s, t, v, left=0)        # v evaluada en otros instantes
C = {"S1": lambda x: 2 * x(t) + 3 * x(t - 1) ** 2, "S2": lambda x: np.cos(t) * x(t), "S3": lambda x: 2 * x(t) + 1,
     "S4": lambda x: I(t ** 3 * x(t)), "S5": lambda x: I(x(t)), "S6": lambda x: en(I(x(t)), t / 2), "S7": lambda x: abs(x(t))}
def sen():      # suma de pulsos suaves, nula fuera de (-3, 3)
    c = rng.uniform(-2, 2, 5)
    return lambda s: sum(q * np.exp(-8 * (s - m) ** 2) for q, m in zip(c, (-2, -1, 0, 1, 2))) * (abs(s) < 3)
dist = lambda p, q: np.max(abs(p - q)[abs(t) < 5])
def clas(H):
    x, z = sen(), sen()
    li = dist(H(lambda s: 2 * x(s) - 3 * z(s)), 2 * H(x) - 3 * H(z)) < 5e-2
    y = H(x)
    inv = dist(H(lambda s: x(s - 1)), en(y, t - 1)) < 5e-2
    cau, mem = True, False
    for t0 in (-1.5, -.5, .5, 1.5):
        i = np.argmin(abs(t - t0))
        cau &= abs(H(lambda s: np.where(s <= t0 + h, x(s), z(s)))[i] - y[i]) < 2e-2
        mem |= abs(H(lambda s: np.where(abs(s - t0) < 2 * h, x(s), z(s)))[i] - y[i]) > 2e-2
    return [bool(li), bool(inv), bool(cau), bool(mem)]
#             lineal invar causal memoria
esp2 = {"S1": (0, 1, 1, 1), "S2": (1, 0, 1, 0), "S3": (0, 1, 1, 0), "S4": (1, 0, 1, 1), "S5": (1, 1, 1, 1), "S6": (1, 0, 0, 1), "S7": (0, 1, 1, 0)}
for k, e in esp2.items():
    ok(f"2a {k} lineal/invariante/causal/memoria", clas(C[k]) == [bool(v) for v in e])
esc_c = lambda s: 1. * (s >= 0)
cerca0 = lambda m: m & (abs(t) < 3)     # la suma de Riemann pierde precisión lejos del origen
ok("2a S4 y S5 inestables: con escalón dan t^4/4 y t",
   np.allclose(C["S4"](esc_c)[cerca0(t > 0)], t[cerca0(t > 0)] ** 4 / 4, atol=3e-2) and np.allclose(C["S5"](esc_c)[t > 0], t[t > 0], atol=1e-2))
ok("2a S6 inestable: con escalón da t/2", np.allclose(C["S6"](esc_c)[t > 0], t[t > 0] / 2, atol=1e-2))
p01 = lambda k: (lambda s: 1. * ((s >= k) & (s < k + 1)))
ok("2a S4 variante: el mismo pulso da 1/4 o 15/4", np.allclose([C["S4"](p01(0))[-1], C["S4"](p01(1))[-1]], [1 / 4, 15 / 4], atol=1e-2))
ok("2a S1: con x=1 da 5, con x=2 da 16", np.allclose([C["S1"](lambda s: 0 * s + v)[0] for v in (1, 2)], [5, 16]))
atras = lambda x: -(I((t ** 3 * x(t))[::-1])[::-1])                    # S4 con y(+inf) = 0
c4 = clas(atras)
ok("2b S3 con b=0 es lineal y el resto no cambia", clas(lambda x: 2 * x(t)) == [True, True, True, False])
ok("2b S4 con y(+inf)=0: lineal, variante, no causal, con memoria", c4 == [True, False, False, True])
ok("2b S4 con y(+inf)=0: con u(-t) da t^4/4 para t<0", np.allclose(atras(lambda s: 1. * (s < 0))[cerca0(t < 0)], t[cerca0(t < 0)] ** 4 / 4, atol=3e-2))

# ================= Ejercicio 3: cascadas =================
comp = lambda A, B: (lambda x: B(A(x)))
cubo = lambda x: (lambda n: x(n) ** 3)
raiz = lambda x: (lambda n: float(np.cbrt(x(n))))
ok("3b cubo y raíz cúbica: no lineales, la cascada sí", not lineal(cubo) and not lineal(raiz) and lineal(comp(cubo, raiz)))
ok("3e reflejar dos veces: variantes, la cascada no", not invariante(S7) and invariante(comp(S7, S7)))
ok("3a, c, d, f: ninguna combinación del ej. 1 las contradice",
   all(lineal(comp(A, B)) for A in (S1, S5, S7) for B in (S4, S6, S7)) and all(invariante(comp(A, B)) for A in (S1, S2, S8) for B in (S4, S2, S8))
   and all(causal(comp(A, B)) for A in (S1, S5, S8) for B in (S2, S5, S1)))

# ================= Ejercicio 4: filtro de mediana =================
def med(K): return lambda x: (lambda n: sorted(x(k) for k in range(n - K, n + K + 1))[K])
x4 = suma(d(0, -1), d(1), d(2, -1))
ok("4a delta -> 0 y constante -> constante", ig(med(1)(d(0)), cero) and ig(med(1)(lambda n: 7), lambda n: 7))
ok("4b", ig(med(1)(x4), d(1, -1)))
ok("4c no aditivo: cada delta sola da 0", all(ig(med(1)(q), cero) for q in (d(0, -1), d(1), d(2, -1))))
ok("4c sí es homogéneo", all(ig(med(K)(esc(c, x)), esc(c, med(K)(x))) for K in (1, 2) for c in (-2, 0, 3) for x in [azar()]))
ok("4c invariante, no causal", invariante(med(1)) and not causal(med(1)))
ok("5b con K=2 la señal de 4b también da 0", ig(med(2)(x4), cero))

print("\nTodo verificado" if not fallas else f"\n{fallas} fallas")
raise SystemExit(bool(fallas))
