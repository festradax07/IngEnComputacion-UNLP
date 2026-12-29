% Ejercicio 6d: aproximación numérica de 5c-ii y 5c-iv
clear all; clc;
% ii) x(t) = A sen(2 pi f0 t + phi). Se integra sobre un período (suma de Riemann).
A = 3; f0 = 5; phi = 0.7;              % valores de prueba
dt = 1e-5; T = 1/f0; t = 0:dt:T-dt;
x = A*sin(2*pi*f0*t+phi);
Px = sum(abs(x).^2)*dt/T;
mx = sum(x)*dt/T;
printf('ii)  Px = %.6f (exacto A^2/2 = %.6f)   media = %.2e (exacto 0)\n', Px, A^2/2, mx);
for K = [10 100 1000]                  % la energía crece sin límite con K períodos
  printf('     energia en %4d periodos = %g\n', K, K*T*Px);
end
% iv) x[n] = (1/2)^n u[n]. Con -N..N finito: Ex converge; Px y la media tienden a 0.
for N = [5 50 500]
  n = -N:N;  x = zeros(size(n));  x(n>=0) = 0.5.^n(n>=0);
  printf('iv)  N = %3d: Ex = %.6f (exacto 4/3)   Px = %.6f   media = %.6f\n', ...
         N, sum(abs(x).^2), mean(abs(x).^2), mean(x));
end
