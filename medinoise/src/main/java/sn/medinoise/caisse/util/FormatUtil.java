package sn.medinoise.caisse.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class FormatUtil {

    private static final NumberFormat FORMAT_FCFA = NumberFormat.getInstance(new Locale("fr", "SN"));

    private FormatUtil() {}

    public static String fcfa(BigDecimal montant) {
        if (montant == null) return "0 F";
        return FORMAT_FCFA.format(montant.longValue()) + " F";
    }

    public static String fcfa(long montant) {
        return FORMAT_FCFA.format(montant) + " F";
    }

    public static String fcfa(double montant) {
        return FORMAT_FCFA.format((long) montant) + " F";
    }

    public static BigDecimal parseFcfa(String s) {
        if (s == null || s.trim().isEmpty()) return BigDecimal.ZERO;
        String clean = s.replace("F", "").replace(" ", "")
                        .replace("\u00a0", "").replace(",", ".").trim();
        try { return new BigDecimal(clean); }
        catch (NumberFormatException e) { return BigDecimal.ZERO; }
    }
}
