import edu.cuit.campus.commons.Utils.PasswordUtils;
import org.junit.jupiter.api.Test;

public class Hashtest {
    @Test void hash()
    {
        String hashed = PasswordUtils.hashPassword("myPassword");
        System.out.println(hashed);
        boolean isValid = PasswordUtils.checkPassword("myPassword", hashed);
        System.out.println(isValid);
    }
}
