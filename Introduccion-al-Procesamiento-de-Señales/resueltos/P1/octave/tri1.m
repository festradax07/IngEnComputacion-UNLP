function h = tri1(t)
  % TRI1 señal del ejercicio 2 de la Práctica 1
  h = (t+1).*(t >= -1 & t < 1) + (-t+3).*(t >= 1 & t < 3);
end
