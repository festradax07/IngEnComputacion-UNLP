% Ejercicio 6a: señales del ejercicio 2
clear all; close all; clc;
u  = @(t) double(t >= 0);
t  = -18:.001:8;              % cubre también el inciso c), que vive en [-16,-8]
y  = {tri1(t+1), tri1(2*t-3), 2*tri1(-(t+10)/2), tri1(t/2).*(u(t+2)-u(t-2)), ...
      tri1(t.^2), (tri1(t)-tri1(-t))/2, (tri1(t)+tri1(-t))/2};
nom = {'a) h(t+1)','b) h(2t-3)','c) 2h(-(t+10)/2)','d) h(t/2)[u(t+2)-u(t-2)]', ...
       'e) h(t^2)','f) Impar\{h\}','g) Par\{h\}'};
lim = {[-4 4],[-1 5],[-18 -6],[-4 4],[-3 3],[-4 4],[-4 4]};
figure;
for i = 1:7
  subplot(4,2,i); plot(t, y{i}, 'linewidth', 1.5);
  xlim(lim{i}); grid on; title(nom{i}); xlabel('t');
end
