#!/usr/bin/env bash
# Compila una guía, avisa problemas de maqueta y deja las páginas como imágenes para revisarlas.
# Uso: compilar.sh ruta/a/la-guia.tex
set -uo pipefail
[ $# -eq 1 ] && [ -f "$1" ] || { sed -n 2,3p "$0"; exit 2; }
export PATH="$HOME/.local/bin:$PATH"
command -v latexmk >/dev/null || { echo "Falta latexmk (viene con TeX Live). Instalación liviana, sin sudo: https://yihui.org/tinytex/"; exit 1; }
dir=$(cd "$(dirname "$1")" && pwd); nom=$(basename "$1" .tex)
out="${TMPDIR:-/tmp}/guias-$(id -u)/$(printf %s "$dir/$nom" | cksum | cut -d' ' -f1)"; mkdir -p "$out"
cd "$dir" || exit 1
if ! latexmk -pdf -interaction=nonstopmode -halt-on-error -outdir="$out" "$nom.tex" > "$out/salida.txt" 2>&1; then
  echo "No compila:"; grep -A5 -m3 '^!' "$out/$nom.log" || tail -15 "$out/salida.txt"
  f=$(grep -oP "File \`\K[^']+(?=' not found)" "$out/$nom.log" | head -1)
  [ -n "$f" ] && echo "Falta un paquete. Con TinyTeX: tlmgr search --global --file /$f"
  exit 1
fi
grep -E '^(Overfull|LaTeX Warning: (Reference|Citation))' "$out/$nom.log" | sort -u
grep -nE '\b(MATERIA|TEMAS|ENUNCIADO|PISTA|TÍTULO|PASO Y PORQUÉ)\b' "$nom.tex" | sed 's/^/Sin completar, línea /' | head
cp "$out/$nom.pdf" "$dir/$nom.pdf"
rm -f "$out"/pag-*.png; pdftoppm -r 70 -png "$out/$nom.pdf" "$out/pag"
echo "PDF: $dir/$nom.pdf ($(pdfinfo "$out/$nom.pdf" | awk '/^Pages/{print $2}') páginas)"
echo "Páginas para revisar: $out/pag-*.png"
