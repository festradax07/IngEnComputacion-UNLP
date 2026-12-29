% Ejercicio 6b: señales del ejercicio 3
clear all; close all; clc;
n = -10:10;
g = zeros(size(n));                    % inciso g): ceros en los impares
par = mod(n,2) == 0;
g(par) = pulso5(n(par)/2);             % y x[n/2] en los pares
y = {pulso5(n-1), pulso5(2*n), pulso5(n.^2), pulso5(-n-3), ...
     (pulso5(n)-pulso5(-n))/2, (pulso5(n)+pulso5(-n))/2, g};
nom = {'a) x[n-1]','b) x[2n]','c) x[n^2]','d) x[-n-3]','e) Impar\{x\}','f) Par\{x\}','g) y[n]'};
figure;
for i = 1:7
  subplot(4,2,i); stem(n, y{i}, 'filled');
  axis([-10 10 -0.7 1.2]); grid on; title(nom{i}); xlabel('n');
end
