% Ejercicio 6a y 6b: TF del triangulo, analitica y por suma de Riemann
clear all; close all; clc;
df = 0.125; f = -2:df:2;
Xa = zeros(size(f)); z = (f == 0);              % sinc a mano, sin paquetes
Xa(~z) = 2*(sin(2*pi*f(~z))./(2*pi*f(~z))).^2; Xa(z) = 2;
dts = [0.5 0.4 0.2 0.02];
for i = 1:length(dts)
  dt = dts(i); t = -2:dt:2; x = tri(t/2); X = zeros(size(f));
  for k = 1:length(f)
    X(k) = sum(dt*x.*exp(-1i*2*pi*f(k)*t));
  end
  printf('dt = %.2f  error maximo = %.4f  X(2) = %.4f\n', dt, max(abs(X - Xa)), abs(X(end)));
  figure(1); subplot(2,2,i); plot(f, Xa, 'k--', f, abs(X), 'r.-'); grid on;
  title(sprintf('modulo, dt = %.2f', dt)); xlabel('f [Hz]');
  figure(2); subplot(2,2,i); stem(f, angle(X).*(abs(X) > 1e-6), 'filled'); ylim([-pi pi]); grid on;   % sin la fase de los ceros
  title(sprintf('fase, dt = %.2f', dt)); xlabel('f [Hz]');
end
