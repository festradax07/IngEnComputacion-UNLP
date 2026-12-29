% Ejercicio 6c: señales del ejercicio 4 (sin el inciso j)
clear all; close all; clc;
t = 0:.001:80;  n = 0:80;  tc = 0:.001:8;
figure;
subplot(3,2,1); plot(t, -2*sin(-0.2*t+5*pi/3));   grid on; title('a) T = 10\pi');
subplot(3,2,2); stem(n, -2*sin(-0.2*n+5*pi/3));   grid on; title('b) aperiodica');
subplot(3,2,3); plot(tc, 0.5*cos(2*tc-pi/4).^2);  grid on; title('c) T = \pi/2');
subplot(3,2,4); plot(tc, 2*cos(2*pi*tc)+sin(10*tc)); grid on; title('f) aperiodica');
subplot(3,2,5); plot(tc, 2*cos(2*pi*tc).*sin(10*tc)); grid on; title('g) aperiodica');
subplot(3,2,6); plot(0:.001:4, cos(2*pi*(0:.001:4).^2)); grid on; title('i) aperiodica');
figure; stem(0:20, cos(2*pi*(0:20).^2)); grid on; title('h) constante: N = 1');
% complejas: la hélice muestra el giro
xd = exp(1j*(pi/2*tc-pi));  xe = exp(1j*(n/2-pi));
figure;
subplot(1,2,1); plot3(tc, real(xd), imag(xd)); grid on; title('d) T = 4');
subplot(1,2,2); plot3(n, real(xe), imag(xe), 'o-'); grid on; title('e) aperiodica');
