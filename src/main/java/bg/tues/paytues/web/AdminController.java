package bg.tues.paytues.web;

import bg.tues.paytues.service.ClientAdministrationService;
import bg.tues.paytues.service.TransferApprovalService;
import io.javalin.http.Context;
import io.javalin.router.JavalinDefaultRouting;

import java.util.Map;

/** Страници на администратора: одобряване на външни преводи и блокиране на клиенти. */
public class AdminController implements Controller {

    private static final String TRANSFERS_PAGE = "/admin/transfers";
    private static final String CLIENTS_PAGE = "/admin/clients";

    private final TransferApprovalService transferApproval;
    private final ClientAdministrationService clientAdministration;

    public AdminController(TransferApprovalService transferApproval,
                           ClientAdministrationService clientAdministration) {
        this.transferApproval = transferApproval;
        this.clientAdministration = clientAdministration;
    }

    @Override
    public void registerRoutes(JavalinDefaultRouting routes) {
        routes.get(TRANSFERS_PAGE, this::showPendingTransfers, Access.ADMIN);
        routes.post(TRANSFERS_PAGE + "/{id}/approve", this::approve, Access.ADMIN);
        routes.post(TRANSFERS_PAGE + "/{id}/reject", this::reject, Access.ADMIN);
        routes.get(CLIENTS_PAGE, this::showClients, Access.ADMIN);
        routes.post(CLIENTS_PAGE + "/{id}/block", this::block, Access.ADMIN);
        routes.post(CLIENTS_PAGE + "/{id}/unblock", this::unblock, Access.ADMIN);
    }

    private void showPendingTransfers(Context ctx) {
        Pages.render(ctx, "admin-transfers", "Чакащи преводи", Map.of(
                "transfers", PendingTransferView.listOf(transferApproval.pendingTransfers(adminId(ctx)))));
    }

    private void approve(Context ctx) {
        Forms.submit(ctx, TRANSFERS_PAGE, "Преводът е одобрен.",
                () -> transferApproval.approve(adminId(ctx), Forms.idFromPath(ctx)));
    }

    private void reject(Context ctx) {
        Forms.submit(ctx, TRANSFERS_PAGE, "Преводът е отказан и сумата е върната.",
                () -> transferApproval.reject(adminId(ctx), Forms.idFromPath(ctx)));
    }

    private void showClients(Context ctx) {
        Pages.render(ctx, "admin-clients", "Клиенти", Map.of(
                "clients", clientAdministration.listClients(adminId(ctx))));
    }

    private void block(Context ctx) {
        Forms.submit(ctx, CLIENTS_PAGE, "Клиентът е блокиран.",
                () -> clientAdministration.block(adminId(ctx), Forms.idFromPath(ctx)));
    }

    private void unblock(Context ctx) {
        Forms.submit(ctx, CLIENTS_PAGE, "Клиентът е отблокиран.",
                () -> clientAdministration.unblock(adminId(ctx), Forms.idFromPath(ctx)));
    }

    private static long adminId(Context ctx) {
        return Session.currentUser(ctx).id();
    }
}
