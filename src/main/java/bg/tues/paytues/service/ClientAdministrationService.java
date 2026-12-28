package bg.tues.paytues.service;

import bg.tues.paytues.domain.User;
import bg.tues.paytues.repository.UserRepository;

import java.util.List;

/** Управление на клиентите от администратор. */
public class ClientAdministrationService {

    private final UserRepository users;
    private final ClientDirectory clients;
    private final AdminGuard adminGuard;

    public ClientAdministrationService(UserRepository users, ClientDirectory clients, AdminGuard adminGuard) {
        this.users = users;
        this.clients = clients;
        this.adminGuard = adminGuard;
    }

    public List<User> listClients(long adminId) {
        adminGuard.requireAdmin(adminId);
        return users.findClients();
    }

    /** Блокираният клиент не може да влиза и да нарежда плащания, но може да получава пари. */
    public void block(long adminId, long clientId) {
        setBlocked(adminId, clientId, true);
    }

    public void unblock(long adminId, long clientId) {
        setBlocked(adminId, clientId, false);
    }

    private void setBlocked(long adminId, long clientId, boolean blocked) {
        adminGuard.requireAdmin(adminId);
        users.update(clients.requireClient(clientId).withBlocked(blocked));
    }
}
