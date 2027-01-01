% Ejercicio 7b: respuestas de un sistema y efecto de cortar la entrada
clear all; close all; clc;
N1 = -60; N2 = 60; n = [N1:N2];
h = zeros(size(n)); h(n>0) = exp(-.2*n(n>0));
x1 = zeros(size(n)); x1((n>=0) & (n<=10)) = 1;
x2 = zeros(size(n)); x2((n>=0)) = 1;
x3 = zeros(size(n)); x3((n>=0)) = 1; x3((n>=20)) = 1.5;
y1 = conv(x1,h); y2 = conv(x2,h); y3 = conv(x3,h);
n2 = [2*n(1):2*n(end)];
ys = {y1, y2, y3};
figure;
for i = 1:3
  subplot(3,1,i); stem(n2, ys{i}, 'filled', 'markersize', 3); grid on; xlim([-10 120]);
  title(sprintf('y%d', i)); hold on; plot([N2 N2]+.5, ylim, 'r--');   % despues de la linea no vale
end
final = 1/(exp(.2)-1);                        % suma de toda h
printf('valor final teorico: %.4f\n', final);
for m = [50 60 61 62 70], printf('y2[%d] = %.4f\n', m, y2(n2==m)); end
