% Ejercicio 6c y 6d: coeficientes de la SF y reconstruccion
clear all; close all; clc;
T = 8; dt = T/1000; t = -.5*T:dt:.5*T; q = caj(t/4);
Ks = [1 5 19 101];
for i = 1:length(Ks)
  K = Ks(i); ks = -K:K; c = zeros(1, 2*K+1); y = zeros(size(t));
  for k = ks
    c(K+1+k) = dt/T*sum(q.*exp(-1i*2*pi*k*t/T));
  end
  for k = ks
    y = y + exp(1i*2*pi*k*t/T)*c(K+1+k);
  end
  printf('K = %3d  maximo de la reconstruccion = %.3f\n', K, max(real(y)));
  figure(1); subplot(2,2,i); plot(t, q, 'k--', t, real(y), 'b'); grid on; title(sprintf('K = %d', K));
  if K == 19
    ca = .5*ones(size(ks)); m = ks ~= 0; ca(m) = .5*sin(pi*ks(m)/2)./(pi*ks(m)/2);
    figure(2); subplot(2,1,1); stem(ks, abs(c), 'filled'); hold on; plot(ks, abs(ca), 'ro'); grid on; title('modulo: numerico y analitico');
    subplot(2,1,2); stem(ks, angle(c).*(abs(c) > .005), 'filled'); grid on; title('fase');
    printf('diferencia maxima con la SF analitica = %.4f\n', max(abs(c - ca)));
  end
end
