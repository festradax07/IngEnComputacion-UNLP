% Ejercicio 7a: convolución de un cajón con un triángulo
clear all; close all; clc;
N1 = -20; N2 = 20; n = [N1:N2];              % ii: probar otros valores (deben cubrir -9..9)
x = zeros(size(n)); x((n>=-5)&(n<=5)) = 1;
h = zeros(size(n)); h((n>=-9)&(n<=9)) = [[1:1:10] [9:-1:1]];
n2 = [2*n(1):2*n(end)];  y = conv(x,h);      % el eje de y arranca en la suma de los comienzos
figure;
subplot(3,1,1); stem(n,x,'filled');  title('x[n]'); grid on;
subplot(3,1,2); stem(n,h,'filled');  title('h[n]'); grid on;
subplot(3,1,3); stem(n2,y,'filled'); title('y[n]'); grid on;
s = n2(y ~= 0);
printf('soporte: %d a %d   maximo: %g   suma de y: %g   producto de sumas: %g\n', s(1), s(end), max(y), sum(y), sum(x)*sum(h));

% iii: desplazar x. Con K > 15 circshift da la vuelta y deja de ser un corrimiento
figure; i = 0;
for K = [5 10 18]
  i = i + 1;  yk = conv(circshift(x,[0,K]), h);
  subplot(3,1,i); stem(n2,yk,'filled'); title(sprintf('K = %d',K)); grid on;
  bien = all(abs(yk(K+1:end) - y(1:end-K)) < 1e-9);
  printf('K = %2d: es y corrida K lugares? %d\n', K, bien);
end
