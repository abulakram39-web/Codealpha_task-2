package App;



import Model.PortfolioSnapshot;
import Model.Transaction;
import Model.User;
import Service.Market;
import Service.Persistence;
import Service.TradeEngine;
import Model.Stock;

import java.util.Map;
import java.util.Scanner;

    public class Main {
        public static void main(String[] args) {
            Persistence.ensureDataDirExists();
            Scanner sc = new Scanner(System.in);
            System.out.println("=== Simple Stock Trading Platform ===");

            System.out.print("Enter username: ");
            String username = sc.nextLine().trim();
            User user = Persistence.loadUser(username);
            if (user == null) {
                System.out.print("No existing user. Enter initial deposit (e.g., 100000): ");
                double init = 100000.0;
                try {
                    init = Double.parseDouble(sc.nextLine().trim());
                } catch (Exception ignored) {}
                user = new User(username, init);
                user.getPortfolio().recordSnapshot(null); // initial snapshot (market unknown)
                System.out.println("Created user with ₹" + String.format("%.2f", init));
            } else {
                System.out.println("Loaded user: " + user);
            }

            Market market = new Market();
            // start market simulation every 5 seconds
            market.startSimulation(5);

            TradeEngine engine = new TradeEngine(market);

            boolean running = true;
            printHelp();
            while (running) {
                System.out.print("\nCommand> ");
                String cmd = sc.nextLine().trim();
                if (cmd.isEmpty()) continue;
                String[] parts = cmd.split("\\s+");
                String c = parts[0].toLowerCase();

                switch (c) {
                    case "help" -> printHelp();
                    case "market" -> displayMarket(engine);
                    case "buy" -> {
                        if (parts.length < 3) {
                            System.out.println("Usage: buy SYMBOL QTY");
                            break;
                        }
                        String sym = parts[1].toUpperCase();
                        int qty = Integer.parseInt(parts[2]);
                        boolean ok = engine.buy(user, sym, qty);
                        System.out.println(ok ? "Buy executed." : "Buy failed (insufficient funds or bad symbol).");
                    }
                    case "sell" -> {
                        if (parts.length < 3) {
                            System.out.println("Usage: sell SYMBOL QTY");
                            break;
                        }
                        String sym = parts[1].toUpperCase();
                        int qty = Integer.parseInt(parts[2]);
                        boolean ok = engine.sell(user, sym, qty);
                        System.out.println(ok ? "Sell executed." : "Sell failed (insufficient shares or bad symbol).");
                    }
                    case "portfolio" -> showPortfolio(user, engine);
                    case "history" -> showHistory(user);
                    case "deposit" -> {
                        if (parts.length < 2) {
                            System.out.println("Usage: deposit AMOUNT");
                            break;
                        }
                        double amt = Double.parseDouble(parts[1]);
                        user.getPortfolio().deposit(amt);
                        System.out.println("Deposited ₹" + amt);
                    }
                    case "save" -> {
                        Persistence.saveUser(user);
                        System.out.println("Saved user data.");
                    }
                    case "exit" -> {
                        System.out.println("Saving and exiting...");
                        Persistence.saveUser(user);
                        market.stopSimulation();
                        running = false;
                    }
                    default -> System.out.println("Unknown command. Type 'help' for commands.");
                }
            }

            sc.close();
        }

        private static void printHelp() {
            System.out.println("""
                Commands:
                  market                - show available market stocks and prices
                  buy SYMBOL QTY        - buy quantity of a stock
                  sell SYMBOL QTY       - sell quantity of a stock
                  portfolio             - show your cash, holdings and portfolio value
                  history               - transaction history and snapshots
                  deposit AMOUNT        - add cash to your account
                  save                  - save user data
                  help                  - show this help
                  exit                  - save and exit
                """);
        }

        private static void displayMarket(TradeEngine engine) {
            System.out.println("=== Market ===");
            for (Map.Entry<String, Model.Stock> e : engine.getMarketStocks().entrySet()) {
                System.out.println(e.getValue());
            }
        }

        private static void showPortfolio(User user, TradeEngine engine) {
            System.out.println("=== Portfolio for " + user.getUsername() + " ===");
            System.out.println("Cash balance: ₹" + String.format("%.2f", user.getPortfolio().getCashBalance()));
            System.out.println("Holdings:");
            if (user.getPortfolio().getHoldings().isEmpty()) {
                System.out.println("  (none)");
            } else {
                for (var e : user.getPortfolio().getHoldings().entrySet()) {
                    String sym = e.getKey();
                    int qty = e.getValue();
                    Model.Stock s = engine.getMarketStocks().get(sym);
                    double price = s != null ? s.getPrice() : 0.0;
                    System.out.println("  " + sym + " : " + qty + " shares @ ₹" + String.format("%.2f", price)
                            + " => ₹" + String.format("%.2f", qty * price));
                }
            }
            double total = engine.getPortfolioValue(user);
            System.out.println("Total portfolio value (cash + market): ₹" + String.format("%.2f", total));
        }

        private static void showHistory(User user) {
            System.out.println("=== Transactions ===");
            for (Transaction t : user.getPortfolio().getTransactions()) {
                System.out.println("  " + t);
            }
            System.out.println("=== Snapshots ===");
            for (PortfolioSnapshot s : user.getPortfolio().getSnapshots()) {
                System.out.println("  " + s);
            }
        }
    }