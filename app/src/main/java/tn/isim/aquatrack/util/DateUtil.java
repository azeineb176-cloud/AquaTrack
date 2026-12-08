package tn.isim.aquatrack.util;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class DateUtil {

    private DateUtil() {
    }

    // Date actuelle au format ISO
    public static String aujourdhui() {

        SimpleDateFormat format =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        return format.format(new Date());
    }

    // Transformer une date ISO en date lisible
    public static String formaterDate(String dateIso) {

        SimpleDateFormat formatIso =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        formatIso.setLenient(false);

        try {

            Date date = formatIso.parse(dateIso);

            if (date != null) {

                return DateFormat
                        .getDateInstance(DateFormat.LONG)
                        .format(date);
            }

        } catch (ParseException e) {

            return dateIso;
        }

        return dateIso;
    }
}