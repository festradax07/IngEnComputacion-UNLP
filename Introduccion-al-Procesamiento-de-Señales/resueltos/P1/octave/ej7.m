% Ejercicio 7: señales pseudoaleatorias
clear all; close all; clc;
N = 1000;
x = rand(1,N);          y = 10*(rand(1,N)-0.5);    z = randn(1,N);
figure;
subplot(3,2,1); plot(x); title('uniforme en (0,1)');   subplot(3,2,2); hist(x);
subplot(3,2,3); plot(y); title('uniforme en (-5,5)');  subplot(3,2,4); hist(y);
subplot(3,2,5); plot(z); title('normal');              subplot(3,2,6); hist(z,20);
printf('media / varianza:  x %.3f / %.3f   y %.3f / %.3f   z %.3f / %.3f\n', ...
       mean(x), var(x), mean(y), var(y), mean(z), var(z));
figure; i = 0;
for M = [2 5 10 20]
  s = sum(rand(M,N)-0.5, 1);
  i = i + 1; subplot(2,2,i); hist(s,20); title(sprintf('suma de M = %d', M));
  printf('M = %2d: varianza %.3f (teorica M/12 = %.3f)   max |s| = %.2f (cota M/2 = %g)\n', ...
         M, var(s), M/12, max(abs(s)), M/2);
end
