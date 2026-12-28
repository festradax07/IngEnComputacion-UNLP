package misservlets;

/**
 * Utilidad (no es un servlet): escapa caracteres especiales antes de escribir en el HTML
 * datos que vienen del usuario. Sin esto, escribir <script> en el campo nombre se ejecutaría
 * en el navegador (XSS). No lo pide la práctica, pero es una buena costumbre.
 */
public final class Html {
    private Html() { }

    public static String escapar(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
