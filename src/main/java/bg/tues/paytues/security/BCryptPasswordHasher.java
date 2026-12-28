package bg.tues.paytues.security;

import bg.tues.paytues.service.PasswordHasher;
import org.mindrot.jbcrypt.BCrypt;

/** Адаптира статичните методи на библиотеката jBCrypt към интерфейса {@link PasswordHasher}. */
public class BCryptPasswordHasher implements PasswordHasher {

    @Override
    public String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    @Override
    public boolean matches(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }
}
