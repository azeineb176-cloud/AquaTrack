package tn.isim.aquatrack;

import android.content.Context;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.room.Room;

import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import tn.isim.aquatrack.data.dao.JourneeDao;
import tn.isim.aquatrack.data.dao.PriseDao;
import tn.isim.aquatrack.data.database.AquaDatabase;
import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.data.entity.Prise;
import tn.isim.aquatrack.data.model.JourneeAvecTotal;
import tn.isim.aquatrack.util.PreferencesUtilisateur;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class Sprint2Test {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private AquaDatabase database;
    private JourneeDao journeeDao;
    private PriseDao priseDao;
    private Context context;

    @Before
    public void initialiser() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();

        database = Room.inMemoryDatabaseBuilder(context, AquaDatabase.class)
                .allowMainThreadQueries()
                .build();

        journeeDao = database.journeeDao();
        priseDao = database.priseDao();
    }

    @After
    public void fermer() {
        if (database != null) {
            database.close();
        }
    }

    @SuppressWarnings("unchecked")
    private <T> T getValue(LiveData<T> liveData) throws InterruptedException {
        final Object[] data = new Object[1];
        final CountDownLatch latch = new CountDownLatch(1);
        Observer<T> observer = new Observer<T>() {
            @Override
            public void onChanged(T o) {
                data[0] = o;
                latch.countDown();
                liveData.removeObserver(this);
            }
        };
        liveData.observeForever(observer);
        latch.await(2, TimeUnit.SECONDS);
        return (T) data[0];
    }

    // 1. Insertion des prises
    @Test
    public void testInsertionPrise() throws InterruptedException {
        long idJournee = journeeDao.inserer(new Journee("2026-12-10", 2000));
        Prise prise = new Prise(idJournee, 250, System.currentTimeMillis());
        long idPrise = priseDao.inserer(prise);
        assertTrue(idPrise > 0);

        Prise recuperee = getValue(priseDao.getPriseParId(idPrise));
        assertNotNull(recuperee);
        assertEquals(250, recuperee.getQuantiteMl());
    }

    // 2. Modification des prises
    @Test
    public void testModificationPrise() throws InterruptedException {
        long idJournee = journeeDao.inserer(new Journee("2026-12-11", 2000));
        Prise prise = new Prise(idJournee, 200, System.currentTimeMillis());
        long idPrise = priseDao.inserer(prise);

        Prise recuperee = getValue(priseDao.getPriseParId(idPrise));
        assertNotNull(recuperee);
        recuperee.setQuantiteMl(350);
        assertEquals(1, priseDao.modifier(recuperee));

        Prise modifiee = getValue(priseDao.getPriseParId(idPrise));
        assertNotNull(modifiee);
        assertEquals(350, modifiee.getQuantiteMl());
    }

    // 3. Suppression des prises
    @Test
    public void testSuppressionPrise() throws InterruptedException {
        long idJournee = journeeDao.inserer(new Journee("2026-12-12", 2000));
        Prise prise = new Prise(idJournee, 300, System.currentTimeMillis());
        long idPrise = priseDao.inserer(prise);

        Prise recuperee = getValue(priseDao.getPriseParId(idPrise));
        assertNotNull(recuperee);
        assertEquals(1, priseDao.supprimer(recuperee));

        Prise supprimee = getValue(priseDao.getPriseParId(idPrise));
        assertNull(supprimee);
    }

    // 4. Calcul du total consommé
    @Test
    public void testCalculTotalConsomme() throws InterruptedException {
        long idJournee = journeeDao.inserer(new Journee("2026-12-13", 2000));
        priseDao.inserer(new Prise(idJournee, 250, System.currentTimeMillis()));
        priseDao.inserer(new Prise(idJournee, 500, System.currentTimeMillis()));

        Long total = getValue(priseDao.getTotalParJournee(idJournee));
        assertNotNull(total);
        assertEquals(750L, total.longValue());
    }

    // 5. Une journée sans prise
    @Test
    public void testJourneeSansPrise() throws InterruptedException {
        long idJournee = journeeDao.inserer(new Journee("2026-12-14", 2000));
        Long total = getValue(priseDao.getTotalParJournee(idJournee));
        assertNotNull(total);
        assertEquals(0L, total.longValue());
    }

    // 6. La relation entre Journee et Prise
    @Test
    public void testRelationJourneePrise() throws InterruptedException {
        long idJ1 = journeeDao.inserer(new Journee("2026-12-15", 2000));
        long idJ2 = journeeDao.inserer(new Journee("2026-12-16", 2000));

        priseDao.inserer(new Prise(idJ1, 250, System.currentTimeMillis()));
        priseDao.inserer(new Prise(idJ1, 300, System.currentTimeMillis()));
        priseDao.inserer(new Prise(idJ2, 400, System.currentTimeMillis()));

        List<Prise> prisesJ1 = getValue(priseDao.getPrisesParJournee(idJ1));
        assertNotNull(prisesJ1);
        assertEquals(2, prisesJ1.size());

        List<Prise> prisesJ2 = getValue(priseDao.getPrisesParJournee(idJ2));
        assertNotNull(prisesJ2);
        assertEquals(1, prisesJ2.size());
    }

    // 7. La suppression en cascade
    @Test
    public void testSuppressionEnCascade() throws InterruptedException {
        long idJournee = journeeDao.inserer(new Journee("2026-12-17", 2000));
        long idPrise = priseDao.inserer(new Prise(idJournee, 250, System.currentTimeMillis()));

        Journee journee = getValue(journeeDao.getJourneeParId(idJournee));
        assertNotNull(journee);
        journeeDao.supprimer(journee);

        Prise prise = getValue(priseDao.getPriseParId(idPrise));
        assertNull(prise);
    }

    // 8. Migration Room V1 vers V2 et conservation des anciennes données
    @Test
    public void testMigrationRoomV1V2() {
        String TEST_DB = "test_migration_v1_v2.db";
        context.deleteDatabase(TEST_DB);

        SupportSQLiteOpenHelper.Configuration config = SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(TEST_DB)
                .callback(new SupportSQLiteOpenHelper.Callback(1) {
                    @Override
                    public void onCreate(SupportSQLiteDatabase db) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS `journees` (`idJournee` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, `objectifMl` INTEGER NOT NULL)");
                        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_journees_date` ON `journees` (`date`)");
                    }

                    @Override
                    public void onUpgrade(SupportSQLiteDatabase db, int oldVersion, int newVersion) {
                    }
                })
                .build();

        SupportSQLiteOpenHelper helper = new FrameworkSQLiteOpenHelperFactory().create(config);
        SupportSQLiteDatabase db = helper.getWritableDatabase();

        db.execSQL("INSERT INTO journees (date, objectifMl) VALUES ('2026-12-01', 1800)");
        try {
            db.close();
        } catch (Exception ignored) {}

        AquaDatabase realDb = Room.databaseBuilder(context, AquaDatabase.class, TEST_DB)
                .addMigrations(AquaDatabase.MIGRATION_1_2)
                .allowMainThreadQueries()
                .build();

        Journee j = realDb.journeeDao().getJourneeParDate("2026-12-01");
        assertNotNull(j);
        assertEquals(1800, j.getObjectifMl());

        realDb.close();
        context.deleteDatabase(TEST_DB);
    }

    // 9. Résultats de l'historique avec totaux
    @Test
    public void testHistoriqueAvecTotaux() throws InterruptedException {
        long idJ = journeeDao.inserer(new Journee("2026-12-18", 2000));
        priseDao.inserer(new Prise(idJ, 500, System.currentTimeMillis()));
        priseDao.inserer(new Prise(idJ, 250, System.currentTimeMillis()));

        List<JourneeAvecTotal> histo = getValue(journeeDao.getHistoriqueAvecTotauxDesc());
        assertNotNull(histo);
        assertFalse(histo.isEmpty());
        JourneeAvecTotal item = histo.get(0);
        assertEquals(750L, item.totalMl);
    }

    // 10. Persistance des préférences
    @Test
    public void testPersistancePreferences() {
        PreferencesUtilisateur prefs = new PreferencesUtilisateur(context);
        prefs.setObjectifMl(2400);
        assertEquals(2400, prefs.getObjectifMl(2000));

        prefs.setTri(PreferencesUtilisateur.TRI_ANCIEN);
        assertEquals(PreferencesUtilisateur.TRI_ANCIEN, prefs.getTri());

        prefs.setLangue(PreferencesUtilisateur.LANGUE_EN);
        assertEquals(PreferencesUtilisateur.LANGUE_EN, prefs.getLangue());
    }

    // 11. Fonctionnement du tri
    @Test
    public void testFonctionnementTri() throws InterruptedException {
        journeeDao.inserer(new Journee("2026-12-01", 2000));
        journeeDao.inserer(new Journee("2026-12-20", 2000));

        List<JourneeAvecTotal> desc = getValue(journeeDao.getHistoriqueAvecTotauxDesc());
        assertNotNull(desc);
        assertTrue(desc.size() >= 2);
        assertEquals("2026-12-20", desc.get(0).date);

        List<JourneeAvecTotal> asc = getValue(journeeDao.getHistoriqueAvecTotauxAsc());
        assertNotNull(asc);
        assertTrue(asc.size() >= 2);
        assertEquals("2026-12-01", asc.get(0).date);
    }
}