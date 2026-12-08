package tn.isim.aquatrack.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import tn.isim.aquatrack.data.dao.JourneeDao;
import tn.isim.aquatrack.data.entity.Journee;

@Database(
        entities = {Journee.class},
        version = 1,
        exportSchema = false
)
public abstract class AquaDatabase extends RoomDatabase {

    private static AquaDatabase INSTANCE;

    public abstract JourneeDao journeeDao();

    public static synchronized AquaDatabase getInstance(Context context) {

        if (INSTANCE == null) {

            INSTANCE = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AquaDatabase.class,
                    "aquatrack_database"
            ).build();
        }

        return INSTANCE;
    }
}