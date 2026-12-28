import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

/**
 * 4) Calculadora: dos campos con two-way binding [(ngModel)] y cuatro botones con event binding.
 * ngModel es una directiva de FormsModule: sin importarlo, el template no compila.
 */
@Component({
  selector: 'app-calculadora',
  imports: [FormsModule],
  templateUrl: './calculadora.html',
  styleUrl: './calculadora.css',
})
export class Calculadora {
  operando1: number | null = null;
  operando2: number | null = null;
  resultado = '';

  calcular(operador: '+' | '-' | '*' | '/'): void {
    if (this.operando1 === null || this.operando2 === null) {
      this.resultado = 'Ingrese los dos operandos';
      return;
    }
    const a = this.operando1;
    const b = this.operando2;
    let r: number;
    switch (operador) {
      case '+': r = a + b; break;
      case '-': r = a - b; break;
      case '*': r = a * b; break;
      case '/':
        if (b === 0) {
          this.resultado = 'No se puede dividir por cero';
          return;
        }
        r = a / b;
        break;
    }
    this.resultado = `${a} ${operador} ${b} = ${r}`;
  }
}
