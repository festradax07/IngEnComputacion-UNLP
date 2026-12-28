package misservlets.practica2;

/** Escapa texto del usuario antes de escribirlo en HTML (evita XSS). */
public final class Html {
    private Html() { }

    public static String escapar(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
