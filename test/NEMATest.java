import nema.Nema;
import org.junit.Test;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;

/**
 * @author EMAM
 * @version 1.0.0
 */
public class NEMATest {

    public NEMATest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {
    }

    @After
    public void tearDown() {
    }

    // TODO add test methods here.
    // The methods must be annotated with annotation @Test. For example:
    //
    @Test
    public void testEncyreption() {
        String k1 = Nema.generateFunctionsKey();
        String k2 = Nema.generateKey();
        Nema nema = new Nema(k1, k2);
        String message = "The methods must be annotated with annotation @Test. For example:";
        String encryptMessage = nema.encrypt(message);
        String decryptMessage = nema.decrypt(encryptMessage);
        Assert.assertEquals(message, decryptMessage);
    }

}
