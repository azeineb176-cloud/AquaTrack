package tn.isim.aquatrack.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class PreferencesUtilisateur {

    private static final String NOM_PREFERENCES =
            "aquatrack_preferences";

    private static final String CLE_OBJECTIF =
            "objectif_ml";

    private static final String CLE_LANGUE =
            "langue";

    private static final String CLE_TRI =
            "tri_journees";

    public static final String TRI_RECENT = "recent";
    public static final String TRI_ANCIEN = "ancien";

    public static final String LANGUE_FR = "fr";
    public static final String LANGUE_EN = "en";

    private final SharedPreferences preferences;

    public PreferencesUtilisateur(Context context) {

        preferences = context.getApplicationContext()
                .getSharedPreferences(
                        NOM_PREFERENCES,
                        Context.MODE_PRIVATE
                );
    }

    // Vérifier si un objectif est déjà sauvegardé
    public boolean contientObjectif() {

        return preferences.contains(CLE_OBJECTIF);
    }

    // Récupérer l'objectif quotidien
    public int getObjectifMl(int valeurParDefaut) {

        return preferences.getInt(
                CLE_OBJECTIF,
                valeurParDefaut
        );
    }

    // Sauvegarder l'objectif quotidien
    public void setObjectifMl(int objectifMl) {

        preferences.edit()
                .putInt(CLE_OBJECTIF, objectifMl)
                .apply();
    }

    // Récupérer la langue
    public String getLangue() {

        return preferences.getString(
                CLE_LANGUE,
                LANGUE_FR
        );
    }

    // Sauvegarder la langue
    public void setLangue(String langue) {

        preferences.edit()
                .putString(CLE_LANGUE, langue)
                .apply();

        appliquerLangue();
    }

    // Appliquer la langue enregistrée au niveau de l'application
    public void appliquerLangue() {

        String langue = getLangue();

        LocaleListCompat appLocales =
                LocaleListCompat.forLanguageTags(langue);

        AppCompatDelegate.setApplicationLocales(appLocales);
    }

    // Récupérer l'ordre de tri
    public String getTri() {

        return preferences.getString(
                CLE_TRI,
                TRI_RECENT
        );
    }

    // Sauvegarder l'ordre de tri
    public void setTri(String tri) {

        preferences.edit()
                .putString(CLE_TRI, tri)
                .apply();
    }
}