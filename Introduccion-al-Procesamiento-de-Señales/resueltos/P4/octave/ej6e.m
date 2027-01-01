% Ejercicio 6e: la senal periodica a traves de H(f)
clear all; close all; clc;
T = 8; dt = T/1000; t = -.5*T:dt:.5*T; q = caj(t/4);
H = @(f) (1i*2*pi*f)./((1i*2*pi*f).^2 + 2*1i*2*pi*f + 1);
figure; Ks = [1 5 19 101];
for i = 1:length(Ks)
  K = Ks(i); y = zeros(size(t));
  for k = -K:K
    c = dt/T*sum(q.*exp(-1i*2*pi*k*t/T));
    y = y + c*H(k/T)*exp(1i*2*pi*k*t/T);      % cada armonico, por su H
  end
  subplot(2,2,i); plot(t, q, 'k--', t, real(y), 'b'); grid on; title(sprintf('salida, K = %d', K));
  printf('K = %3d  maximo = %.4f  media = %.5f\n', K, max(real(y)), mean(real(y(1:end-1))));
end
