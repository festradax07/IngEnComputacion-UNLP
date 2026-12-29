#!/usr/bin/env bash
# Crea la estructura de una guía resuelta. No pisa archivos existentes.
# Uso (desde cualquier lugar del repo): nueva_guia.sh <carpeta de la materia> <P1|parcial-…> <SIGLA> <ciencias|informatica>
set -euo pipefail
[ $# -eq 4 ] || { sed -n 2,3p "$0"; exit 2; }
raiz=$(git rev-parse --show-toplevel); mat=${1%/}; id=$2; sigla=$3; area=$4
[ -d "$raiz/$mat" ] || { echo "No existe la carpeta: $raiz/$mat"; exit 1; }
case $area in ciencias|informatica) ;; *) echo "El área es ciencias o informatica"; exit 2;; esac
[[ $id != */* && $sigla != */* ]] || { echo "El identificador y la sigla no llevan /"; exit 2; }
d="$raiz/$mat/resueltos/$id"; tex="$d/$sigla-$id-resuelta.tex"
[ ! -e "$tex" ] || { echo "Ya existe: $tex"; exit 1; }
mkdir -p "$d"
pl=$(realpath --relative-to="$d" "$raiz/Plantilla-LaTeX")
cat > "$tex" <<T
\\documentclass[11pt]{article}
\\usepackage{$pl/resueltos}
\\usepackage{$pl/areas/$area}
\\encabezado{MATERIA}{$id resuelta}

\\begin{document}
\\begin{center}
  {\\LARGE\\bfseries\\textcolor{azul}{$id resuelta}}\\\\[4pt]
  {\\large TEMAS}\\\\[2pt]
  {\\small MATERIA, UNLP. AÑO DE LA GUÍA.}
\\end{center}

\\textbf{Cómo usar esta guía.} Intentá cada ejercicio con la práctica al lado. Si te trabás, leé solo su pista (sección~1). Recién después compará con la resolución (sección~2). Es material de estudio hecho por alumnos, no por la cátedra.

\\subsection*{Lo que hay que saber}

\\newpage
\\section{Pistas}
\\begin{description}[leftmargin=1.3cm,itemsep=5pt,style=nextline,font=\\normalfont\\bfseries\\color{azul}]
\\item[1a] PISTA
\\end{description}

\\newpage
\\section{Resoluciones paso a paso}

\\ejercicio{1}{TÍTULO}{temas}{1}
\\begin{enunciado}ENUNCIADO\\end{enunciado}
\\begin{idea}QUÉ ESTÁ PASANDO, EN PALABRAS.\\end{idea}
\\inciso{a}
\\begin{pasos}
\\item PASO Y PORQUÉ
\\end{pasos}

\\end{document}
T
[ -e "$d/verificar.py" ] || cat > "$d/verificar.py" <<'T'
"""Verifica los resultados de la guía por un camino distinto al de la resolución.
Uso: python3 verificar.py"""
fallas = 0


def ok(nombre, cond):
    global fallas
    fallas += not cond
    print(("OK    " if cond else "FALLA ") + nombre)


# ok("1a", calculado == esperado)

print("\nTodo verificado" if not fallas else f"\n{fallas} FALLAS")
raise SystemExit(bool(fallas))
T
r="$raiz/$mat/resueltos/README.md"
[ -e "$r" ] || printf '# %s: prácticas resueltas\n\n| Práctica | Temas | Guía | Interactivo |\n|---|---|---|---|\n\nEs material de estudio hecho por alumnos, no por la cátedra. Si encontrás un error, abrí un issue.\n' "$sigla" > "$r"
echo "Creado: ${tex#"$raiz"/}"
echo "Falta agregar la fila en: ${r#"$raiz"/}"
