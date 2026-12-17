import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

/** Console-based stock trading simulator. */
public class StockTradingPlatform {
    private static final Path SAVE_FILE = Path.of("portfolio_data.txt");
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Market market = new Market();
        Portfolio portfolio = new Portfolio();

        if (DataStore.load(portfolio, market, SAVE_FILE)) {
            System.out.println("Welcome back! Your saved portfolio was loaded.");
        } else {
            System.out.printf("Welcome! You start with %.2f in cash.%n", Portfolio.STARTING_CASH);
            portfolio.recordSnapshot(market);
        }

        boolean running = true;
        while (running) {
            printMenu(portfolio);
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> market.display();
                case 2 -> trade(market, portfolio, true);
                case 3 -> trade(market, portfolio, false);
                case 4 -> portfolio.display(market);
                case 5 -> showTransactions(portfolio);
                case 6 -> showPerformance(portfolio);
                case 7 -> advanceMarket(market, portfolio);
                case 8 -> {
                    save(portfolio, market);
                    running = false;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu(Portfolio p) {
        System.out.println("\n=== Stock Trading Platform (Day " + p.getDay() + ") ===");
        System.out.println("1. View market data");
        System.out.println("2. Buy stock");
        System.out.println("3. Sell stock");
        System.out.println("4. View portfolio");
        System.out.println("5. Transaction history");
        System.out.println("6. Portfolio performance over time");
        System.out.println("7. Advance to next day");
        System.out.println("8. Save and exit");
    }

    private static void trade(Market market, Portfolio portfolio, boolean buying) {
        market.display();
        System.out.print("Enter stock symbol: ");
        Stock stock = market.get(scanner.nextLine());
        if (stock == null) {
            System.out.println("Unknown symbol.");
            return;
        }
        int qty = readInt("Enter quantity: ");
        try {
            if (buying) {
                portfolio.buy(stock, qty);
                System.out.printf("Bought %d x %s at %.2f (total %.2f).%n",
                        qty, stock.getSymbol(), stock.getPrice(), qty * stock.getPrice());
            } else {
                portfolio.sell(stock, qty);
                System.out.printf("Sold %d x %s at %.2f (total %.2f).%n",
                        qty, stock.getSymbol(), stock.getPrice(), qty * stock.getPrice());
            }
            portfolio.recordSnapshot(market);
        } catch (IllegalArgumentException e) {
            System.out.println("Trade failed: " + e.getMessage());
        }
    }

    private static void showTransactions(Portfolio p) {
        System.out.println("\n--- Transaction History ---");
        if (p.getTransactions().isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.printf("%-5s %-6s %5s %10s %12s  %s%n", "Type", "Symbol", "Qty", "Price", "Total", "Time");
        for (Transaction t : p.getTransactions()) {
            System.out.printf("%-5s %-6s %5d %10.2f %12.2f  %s%n",
                    t.getType(), t.getSymbol(), t.getQuantity(), t.getPrice(), t.getTotal(),
                    t.getTime().toString().replace('T', ' '));
        }
    }

    private static void showPerformance(Portfolio p) {
        System.out.println("\n--- Portfolio Performance ---");
        double max = 0;
        for (Portfolio.Snapshot s : p.getHistory()) max = Math.max(max, s.value);
        for (Portfolio.Snapshot s : p.getHistory()) {
            int bars = max == 0 ? 0 : (int) Math.round(s.value / max * 30);
            System.out.printf("Day %-3d %11.2f  %s%n", s.day, s.value, "#".repeat(bars));
        }
        if (!p.getHistory().isEmpty()) {
            double last = p.getHistory().get(p.getHistory().size() - 1).value;
            System.out.printf("Net change since start: %.2f (%.2f%%)%n",
                    last - Portfolio.STARTING_CASH,
                    (last - Portfolio.STARTING_CASH) / Portfolio.STARTING_CASH * 100);
        }
    }

    private static void advanceMarket(Market market, Portfolio portfolio) {
        market.nextDay();
        portfolio.advanceDay();
        portfolio.recordSnapshot(market);
        System.out.println("Market moved to day " + portfolio.getDay() + ".");
        market.display();
    }

    private static void save(Portfolio portfolio, Market market) {
        try {
            DataStore.save(portfolio, market, SAVE_FILE);
            System.out.println("Portfolio saved to " + SAVE_FILE + ".");
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }
}
