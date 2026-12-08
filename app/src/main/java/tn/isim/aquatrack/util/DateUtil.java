package tn.isim.aquatrack.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class DateUtil {

    private DateUtil() {
    }

    // Récupérer la date actuelle au format ISO
    public static String aujourdhui() {

        SimpleDateFormat format =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        return format.format(new Date());
    }
}