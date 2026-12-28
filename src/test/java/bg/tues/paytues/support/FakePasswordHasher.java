package bg.tues.paytues.support;

import bg.tues.paytues.service.PasswordHasher;

/** Бърза замяна на BCrypt за тестовете. */
public class FakePasswordHasher implements PasswordHasher {

    @Override
    public String hash(String password) {
        return "hashed:" + password;
    }

    @Override
    public boolean matches(String password, String hash) {
        return hash.equals(hash(password));
    }
}
