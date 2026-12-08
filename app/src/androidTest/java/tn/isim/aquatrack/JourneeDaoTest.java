package tn.isim.aquatrack;

import android.content.Context;

import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import tn.isim.aquatrack.data.dao.JourneeDao;
import tn.isim.aquatrack.data.database.AquaDatabase;
import tn.isim.aquatrack.data.entity.Journee;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class JourneeDaoTest {

    private AquaDatabase database;
    private JourneeDao dao;

    // Création d'une base temporaire avant chaque test
    @Before
    public void initialiser() {

        Context context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        database = Room.inMemoryDatabaseBuilder(
                context,
                AquaDatabase.class
        ).build();

        dao = database.journeeDao();
    }

    // Fermeture de la base après chaque test
    @After
    public void fermer() {

        if (database != null) {
            database.close();
        }
    }

    // TEST 1 : insertion et lecture
    @Test
    public void testInsertionEtLecture() {

        Journee journee =
                new Journee("2026-12-01", 2000);

        long id = dao.inserer(journee);

        assertTrue(id > 0);

        Journee resultat =
                dao.getJourneeParDate("2026-12-01");

        assertNotNull(resultat);
        assertEquals(id, resultat.getIdJournee());
        assertEquals(2000, resultat.getObjectifMl());
    }

    // TEST 2 : modification de l'objectif
    @Test
    public void testModification() {

        dao.inserer(
                new Journee("2026-12-02", 2000)
        );

        Journee journee =
                dao.getJourneeParDate("2026-12-02");

        assertNotNull(journee);

        journee.setObjectifMl(2500);

        assertEquals(1, dao.modifier(journee));

        Journee resultat =
                dao.getJourneeParDate("2026-12-02");

        assertNotNull(resultat);
        assertEquals(2500, resultat.getObjectifMl());
    }

    // TEST 3 : suppression d'une journée
    @Test
    public void testSuppression() {

        dao.inserer(
                new Journee("2026-12-03", 1800)
        );

        Journee journee =
                dao.getJourneeParDate("2026-12-03");

        assertNotNull(journee);

        assertEquals(1, dao.supprimer(journee));

        assertNull(
                dao.getJourneeParDate("2026-12-03")
        );
    }

    // TEST 4 : empêcher les doublons
    @Test
    public void testDoublon() {

        dao.inserer(
                new Journee("2026-12-04", 2000)
        );

        long resultat = dao.inserer(
                new Journee("2026-12-04", 3000)
        );

        assertEquals(-1L, resultat);

        Journee journee =
                dao.getJourneeParDate("2026-12-04");

        assertNotNull(journee);
        assertEquals(2000, journee.getObjectifMl());
    }

    // TEST 5 : conserver le dernier objectif
    @Test
    public void testConservationObjectif() {

        dao.inserer(
                new Journee("2026-12-05", 1500)
        );

        dao.assurerJournee("2026-12-06", 2000);

        Journee nouvelle =
                dao.getJourneeParDate("2026-12-06");

        assertNotNull(nouvelle);
        assertEquals(1500, nouvelle.getObjectifMl());
    }
}