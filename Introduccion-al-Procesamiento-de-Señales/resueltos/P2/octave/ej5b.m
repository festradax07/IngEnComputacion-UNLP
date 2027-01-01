% Ejercicio 5b: filtro de mediana (ejercicio 4). Necesita el paquete signal:
%   sudo apt install octave-signal   (una sola vez; en Windows: pkg install -forge signal)
clear all; close all; clc;
pkg load signal
N = 10;  n = -N:N;
delta = @(k) double(n == k);
x = {delta(0), 2*ones(size(n)), -delta(0)+delta(1)-delta(2)};
nom = {'4a: \delta[n]', '4a: constante', '4b'};
figure;
for i = 1:3
  y1 = medfilt1(x{i}, 3);                     % largo de ventana 2K+1, con K = 1
  y2 = medfilt1(x{i}, 5);                     % K = 2
  subplot(3,3,3*i-2); stem(n, x{i}, 'filled'); title(nom{i});
  subplot(3,3,3*i-1); stem(n, y1, 'filled');   title('K = 1');
  subplot(3,3,3*i);   stem(n, y2, 'filled');   title('K = 2');
  printf('%-14s K=1, no nulos en n = [%s] con valor [%s]   K=2: %d no nulos\n', nom{i}, ...
         num2str(n(y1~=0)), num2str(y1(y1~=0)), nnz(y2));
end
