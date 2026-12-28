package bg.tues.paytues;

import bg.tues.paytues.persistence.Database;
import bg.tues.paytues.persistence.JdbcAccountRepository;
import bg.tues.paytues.persistence.JdbcPaymentRequestRepository;
import bg.tues.paytues.persistence.JdbcTransactionRepository;
import bg.tues.paytues.persistence.JdbcUserRepository;
import bg.tues.paytues.repository.AccountRepository;
import bg.tues.paytues.repository.PaymentRequestRepository;
import bg.tues.paytues.repository.TransactionRepository;
import bg.tues.paytues.repository.UserRepository;
import bg.tues.paytues.security.BCryptPasswordHasher;
import bg.tues.paytues.service.AccountService;
import bg.tues.paytues.service.AdminGuard;
import bg.tues.paytues.service.AuthenticationService;
import bg.tues.paytues.service.ClientAdministrationService;
import bg.tues.paytues.service.ClientDirectory;
import bg.tues.paytues.service.ExternalTransferMethod;
import bg.tues.paytues.service.InternalTransferMethod;
import bg.tues.paytues.service.PasswordHasher;
import bg.tues.paytues.service.PaymentRequestService;
import bg.tues.paytues.service.RandomIbanGenerator;
import bg.tues.paytues.service.RegistrationService;
import bg.tues.paytues.service.TransferApprovalService;
import bg.tues.paytues.service.TransferService;
import bg.tues.paytues.web.AccountController;
import bg.tues.paytues.web.AdminController;
import bg.tues.paytues.web.AuthController;
import bg.tues.paytues.web.PaymentRequestController;
import bg.tues.paytues.web.TransferController;
import bg.tues.paytues.web.WebServer;
import com.zaxxer.hikari.HikariDataSource;

import java.time.Clock;
import java.util.List;

/** Входна точка: единственото място, където обектите се създават и свързват помежду си. */
public class App {

    private static final String BANK_CODE = "PTUE";

    public static void main(String[] args) {
        AppConfig config = AppConfig.from(System.getenv());
        Clock clock = Clock.systemUTC();

        // Данни
        Database database = new Database(dataSource(config));
        UserRepository users = new JdbcUserRepository(database);
        AccountRepository accounts = new JdbcAccountRepository(database);
        TransactionRepository transactions = new JdbcTransactionRepository(database);
        PaymentRequestRepository paymentRequests = new JdbcPaymentRequestRepository(database);

        // Бизнес логика
        PasswordHasher passwordHasher = new BCryptPasswordHasher();
        ClientDirectory clients = new ClientDirectory(users, accounts);
        AdminGuard adminGuard = new AdminGuard(users);
        RegistrationService registration = new RegistrationService(users, accounts, passwordHasher,
                new RandomIbanGenerator(BANK_CODE), database, config.startingBalance());
        AuthenticationService authentication = new AuthenticationService(users, passwordHasher);
        AccountService accountService = new AccountService(clients, transactions);
        TransferService transferService = new TransferService(clients, List.of(
                new InternalTransferMethod(accounts, transactions, clock, BANK_CODE),
                new ExternalTransferMethod(accounts, transactions, clock, BANK_CODE)), database);
        TransferApprovalService transferApproval =
                new TransferApprovalService(transactions, accounts, adminGuard, database, clock);
        PaymentRequestService paymentRequestService =
                new PaymentRequestService(paymentRequests, clients, transferService, database, clock);
        ClientAdministrationService clientAdministration =
                new ClientAdministrationService(users, clients, adminGuard);

        registration.ensureAdminExists(config.adminEmail(), config.adminPassword());

        // Уеб интерфейс
        new WebServer(authentication, List.of(
                new AuthController(registration, authentication),
                new AccountController(accountService, paymentRequestService),
                new TransferController(transferService),
                new PaymentRequestController(paymentRequestService),
                new AdminController(transferApproval, clientAdministration)
        )).start(config.port());
    }

    private static HikariDataSource dataSource(AppConfig config) {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(config.databaseUrl());
        dataSource.setUsername(config.databaseUser());
        dataSource.setPassword(config.databasePassword());
        return dataSource;
    }
}
