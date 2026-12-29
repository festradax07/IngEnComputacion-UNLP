function y = sistemas(k, x, n, p)
  % SISTEMAS salida de los sistemas S1 a S5 del ejercicio 1 de la Práctica 2.
  %   y = sistemas(k, x, n, p):  k = número de sistema, x = entrada, n = instantes,
  %   p = parámetro (a en S1 y S2, b en S3, n0 en S4; S5 no usa).
  % Fuera del vector se supone x = 0, así que conviene dejar ceros a los costados.
  ant = [0 x(1:end-1)];                        % x[n-1]
  switch k
    case 1, y = x + p*ant;
    case 2, y = x .* (p*ant);
    case 3                                     % realimentación: en orden y desde el reposo
      y = zeros(size(x));  y(1) = x(1);
      for i = 2:length(x)
        y(i) = x(i) + p*y(i-1);
      end
    case 4, y = conv(x, ones(1,2*p+1), 'same');
    case 5, y = n .* x;                        % el instante, no la posición
    otherwise, error('sistemas: k debe ir de 1 a 5');
  end
end
