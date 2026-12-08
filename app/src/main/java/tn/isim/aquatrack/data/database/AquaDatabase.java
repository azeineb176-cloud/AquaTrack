package tn.isim.aquatrack.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import tn.isim.aquatrack.data.dao.JourneeDao;
import tn.isim.aquatrack.data.dao.PriseDao;
import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.data.entity.Prise;

@Database(
        entities = {
                Journee.class,
                Prise.class
        },
        version = 2,
        exportSchema = false
)
public abstract class AquaDatabase extends RoomDatabase {

    // Instance unique de la base
    private static AquaDatabase INSTANCE;

    // Accès au DAO des journées
    public abstract JourneeDao journeeDao();

    // Accès au DAO des prises d'eau
    public abstract PriseDao priseDao();

    // Migration de la version 1 vers la version 2
    public static final Migration MIGRATION_1_2 =
            new Migration(1, 2) {

                @Override
                public void migrate(
                        @NonNull SupportSQLiteDatabase database) {

                    // Création de la table prises
                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `prises` (" +
                                    "`idPrise` INTEGER PRIMARY KEY " +
                                    "AUTOINCREMENT NOT NULL, " +
                                    "`idJournee` INTEGER NOT NULL, " +
                                    "`quantiteMl` INTEGER NOT NULL, " +
                                    "`heure` INTEGER NOT NULL, " +
                                    "FOREIGN KEY(`idJournee`) " +
                                    "REFERENCES `journees`(`idJournee`) " +
                                    "ON UPDATE NO ACTION ON DELETE CASCADE)"
                    );

                    // Création de l'index
                    database.execSQL(
                            "CREATE INDEX IF NOT EXISTS " +
                                    "`index_prises_idJournee` " +
                                    "ON `prises` (`idJournee`)"
                    );
                }
            };

    // Création ou récupération de la base
    public static synchronized AquaDatabase getInstance(
            Context context) {

        if (INSTANCE == null) {

            INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AquaDatabase.class,
                            "aquatrack_database"
                    )
                    .addMigrations(MIGRATION_1_2)
                    .build();
        }

        return INSTANCE;
    }
}