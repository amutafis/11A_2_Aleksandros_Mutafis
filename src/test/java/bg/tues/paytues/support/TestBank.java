package bg.tues.paytues.support;

import bg.tues.paytues.domain.Description;
import bg.tues.paytues.domain.Iban;
import bg.tues.paytues.domain.Money;
import bg.tues.paytues.domain.Transaction;
import bg.tues.paytues.domain.User;
import bg.tues.paytues.service.AccountService;
import bg.tues.paytues.service.AdminGuard;
import bg.tues.paytues.service.AuthenticationService;
import bg.tues.paytues.service.ClientAdministrationService;
import bg.tues.paytues.service.ClientDirectory;
import bg.tues.paytues.service.ExternalTransferMethod;
import bg.tues.paytues.service.InternalTransferMethod;
import bg.tues.paytues.service.PaymentRequestService;
import bg.tues.paytues.service.RandomIbanGenerator;
import bg.tues.paytues.service.RegistrationService;
import bg.tues.paytues.service.TransferApprovalService;
import bg.tues.paytues.service.TransferService;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

/** Цялата бизнес логика, свързана с хранилища в паметта. Всеки нов клиент започва със 100 EUR. */
public class TestBank {

    public static final Instant NOW = Instant.parse("2026-12-28T10:00:00Z");
    public static final String PASSWORD = "parola123";
    public static final Iban EXTERNAL_IBAN = new Iban("BG80BNBG96611020345678");

    private static final String BANK_CODE = "PTUE";
    private static final String ADMIN_EMAIL = "admin@paytues.bg";

    public final InMemoryUserRepository users = new InMemoryUserRepository();
    public final InMemoryAccountRepository accounts = new InMemoryAccountRepository();
    public final RegistrationService registration;
    public final AuthenticationService authentication;
    public final AccountService accountService;
    public final TransferService transfers;
    public final TransferApprovalService approvals;
    public final PaymentRequestService paymentRequests;
    public final ClientAdministrationService administration;

    public TestBank() {
        InMemoryTransactionRepository transactions = new InMemoryTransactionRepository();
        DirectUnitOfWork unitOfWork = new DirectUnitOfWork();
        FakePasswordHasher passwordHasher = new FakePasswordHasher();
        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
        ClientDirectory clients = new ClientDirectory(users, accounts);
        AdminGuard adminGuard = new AdminGuard(users);

        registration = new RegistrationService(users, accounts, passwordHasher,
                new RandomIbanGenerator(BANK_CODE), unitOfWork, Money.parse("100"));
        authentication = new AuthenticationService(users, passwordHasher);
        accountService = new AccountService(clients, transactions);
        transfers = new TransferService(clients, List.of(
                new InternalTransferMethod(accounts, transactions, clock, BANK_CODE),
                new ExternalTransferMethod(accounts, transactions, clock, BANK_CODE)), unitOfWork);
        approvals = new TransferApprovalService(transactions, accounts, adminGuard, unitOfWork, clock);
        paymentRequests = new PaymentRequestService(
                new InMemoryPaymentRequestRepository(), clients, transfers, unitOfWork, clock);
        administration = new ClientAdministrationService(users, clients, adminGuard);
    }

    public User newClient(String name) {
        return registration.registerClient(name, name.toLowerCase() + "@example.com", PASSWORD);
    }

    public User newAdmin() {
        registration.ensureAdminExists(ADMIN_EMAIL, PASSWORD);
        return users.findByEmail(ADMIN_EMAIL).orElseThrow();
    }

    public Transaction transfer(User from, User to, String amount) {
        return transfer(from, ibanOf(to), amount);
    }

    public Transaction transfer(User from, Iban to, String amount) {
        return transfers.transfer(from.id(), to, Money.parse(amount), new Description("тест"));
    }

    public Iban ibanOf(User client) {
        return accountService.accountOf(client.id()).iban();
    }

    public Money balanceOf(User client) {
        return accountService.accountOf(client.id()).balance();
    }
}
