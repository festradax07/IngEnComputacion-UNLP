% Ejercicio 7c: comprobar la deconvolución del 4d
clear all; clc;
x = [1 2];      nx = 1;                       % x[1]=1, x[2]=2
h = [1 2 1];    nh = 1;                       % h[1]=1, h[2]=2, h[3]=1
y = conv(x,h);  ny = nx + nh;                 % el primer instante es la suma
printf('y = %s, desde n = %d\n', mat2str(y), ny);
printf('h recuperada = %s, desde n = %d\n', mat2str(deconv([1 4 5 2], x)), ny - nx);
