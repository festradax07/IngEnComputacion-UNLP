function x = pulso5(n)
  % PULSO5 señal x[n] del ejercicio 3: vale 1 para n = 0,...,4 y 0 en el resto.
  % Solo está definida para n entero: si algún n no lo es, da error.
  if any(n ~= round(n))
    error('pulso5: n debe ser entero');
  end
  x = double(n >= 0 & n <= 4);
end
