% Ejercicio 5a: sistemas S1 a S5 del ejercicio 1
clear all; close all; clc;
N = 10;  n = -N:N;
delta = @(k) double(n == k);  u = @(k) double(n >= k);  caj = @(k) double(abs(n-k) <= 2);
par = [0.5 0.5 0.5 2 0];               % a, a, b, n0 y sin uso
ent = {5*delta(0), 3*delta(1), delta(0)+2*delta(1)};
b = par(3);  g = @(k) b.^(n-k).*u(k);  % exponencial de S3
teo = { 5*delta(0)+2.5*delta(1), 3*delta(1)+1.5*delta(2), delta(0)+2.5*delta(1)+delta(2);
        0*n, 0*n, delta(1);
        5*g(0), 3*g(1), g(0)+2*g(1);
        5*caj(0), 3*caj(1), caj(0)+2*caj(1);
        0*n, 3*delta(1), 2*delta(1) };

figure;
for k = 1:5
  for i = 1:3
    y = sistemas(k, ent{i}, n, par(k));
    subplot(5,3,3*(k-1)+i); stem(n, y, 'filled'); xlim([-5 8]); grid on;
    title(sprintf('S%d, entrada %d', k, i));
    printf('S%d entrada %d: error maximo contra la formula = %.1e\n', k, i, max(abs(y - teo{k,i})));
  end
end

% Pruebas con señales al azar. Que den "coincide" no demuestra la propiedad;
% que den "distinto" sí demuestra que no se cumple.
rand('seed', 1);  dentro = abs(n) <= 4;       % ceros a los costados para poder correr
x1 = round(10*rand(size(n))-5).*dentro;  x2 = round(10*rand(size(n))-5).*dentro;
res = {'distinto','coincide'};
for k = 1:5
  H = @(x) sistemas(k, x, n, par(k));
  lin = max(abs(H(2*x1-3*x2) - (2*H(x1)-3*H(x2)))) < 1e-9;
  y = H(x1);                                  % correr 3 lugares a la derecha
  inv = max(abs(H([0 0 0 x1(1:end-3)]) - [0 0 0 y(1:end-3)])) < 1e-9;
  printf('S%d  linealidad: %s   invarianza: %s\n', k, res{lin+1}, res{inv+1});
end
