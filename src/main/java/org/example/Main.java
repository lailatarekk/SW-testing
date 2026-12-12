package org.example;
public class Main {
    public static void main(String[] args) {
        Account account = new Account(1000.0, "Verified");
        AccountService accountService = new AccountService(account);
        TransactionProcessor processor = new TransactionProcessor(accountService);
        ClientController controller = new ClientController(processor, accountService);

        System.out.println(controller.getDashboardInfo());

        System.out.println(controller.handleTransaction("deposit", "250"));
        System.out.println(controller.getDashboardInfo());

        System.out.println(controller.handleTransaction("withdraw", "200"));
        System.out.println(controller.getDashboardInfo());

        accountService.changeStatus("Suspended");
        System.out.println(controller.handleTransaction("withdraw", "50"));
        System.out.println(controller.getDashboardInfo());
    }
}
