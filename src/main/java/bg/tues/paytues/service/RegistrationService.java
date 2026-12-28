package bg.tues.paytues.service;

import bg.tues.paytues.domain.Account;
import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.domain.Money;
import bg.tues.paytues.domain.User;
import bg.tues.paytues.repository.AccountRepository;
import bg.tues.paytues.repository.UnitOfWork;
import bg.tues.paytues.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/** Създава нови профили. Всеки нов клиент получава и сметка с IBAN. */
public class RegistrationService {

    private static final Pattern EMAIL_FORMAT = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final int MAX_EMAIL_LENGTH = 255;
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MIN_PASSWORD_LENGTH = 8;
    /** BCrypt взема предвид само първите 72 байта от паролата. */
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepository users;
    private final AccountRepository accounts;
    private final PasswordHasher passwordHasher;
    private final IbanGenerator ibanGenerator;
    private final UnitOfWork unitOfWork;
    private final Money startingBalance;

    public RegistrationService(UserRepository users, AccountRepository accounts, PasswordHasher passwordHasher,
                               IbanGenerator ibanGenerator, UnitOfWork unitOfWork, Money startingBalance) {
        this.users = users;
        this.accounts = accounts;
        this.passwordHasher = passwordHasher;
        this.ibanGenerator = ibanGenerator;
        this.unitOfWork = unitOfWork;
        this.startingBalance = startingBalance;
    }

    public User registerClient(String fullName, String email, String password) {
        String name = validName(fullName);
        String normalizedEmail = validEmail(email);
        requireValidPassword(password);

        return unitOfWork.execute(() -> {
            if (users.findByEmail(normalizedEmail).isPresent()) {
                throw new BusinessRuleException("Вече има профил с този имейл.");
            }
            User client = users.add(User.newClient(normalizedEmail, passwordHasher.hash(password), name));
            accounts.add(new Account(null, client.id(), ibanGenerator.next(), startingBalance));
            return client;
        });
    }

    /** Създава администратора при първото пускане на приложението. */
    public void ensureAdminExists(String email, String password) {
        String normalizedEmail = validEmail(email);
        requireValidPassword(password);
        if (users.findByEmail(normalizedEmail).isEmpty()) {
            users.add(User.newAdmin(normalizedEmail, passwordHasher.hash(password), "Администратор"));
        }
    }

    private static String validName(String fullName) {
        String name = fullName.strip();
        if (name.isEmpty() || name.length() > MAX_NAME_LENGTH) {
            throw new BusinessRuleException("Името трябва да е между 1 и " + MAX_NAME_LENGTH + " знака.");
        }
        return name;
    }

    private static String validEmail(String email) {
        String normalized = Emails.normalize(email);
        if (normalized.length() > MAX_EMAIL_LENGTH || !EMAIL_FORMAT.matcher(normalized).matches()) {
            throw new BusinessRuleException("Невалиден имейл.");
        }
        return normalized;
    }

    private static void requireValidPassword(String password) {
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new BusinessRuleException("Паролата трябва да е поне " + MIN_PASSWORD_LENGTH + " знака.");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new BusinessRuleException("Паролата е твърде дълга.");
        }
    }
}
