import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/** Simulated stock market holding all available stocks. */
public class Market {
    private final Map<String, Stock> stocks = new LinkedHashMap<>();
    private final Random random = new Random();

    public Market() {
        add("AAPL", "Apple Inc.", 180.00);
        add("GOOG", "Alphabet Inc.", 140.00);
        add("MSFT", "Microsoft Corp.", 370.00);
        add("AMZN", "Amazon.com Inc.", 150.00);
        add("TSLA", "Tesla Inc.", 240.00);
        add("INFY", "Infosys Ltd.", 18.50);
    }

    private void add(String symbol, String name, double price) {
        stocks.put(symbol, new Stock(symbol, name, price));
    }

    public Stock get(String symbol) {
        return stocks.get(symbol.trim().toUpperCase());
    }

    public Collection<Stock> getAll() {
        return stocks.values();
    }

    /** Moves the market forward one day with random price changes. */
    public void nextDay() {
        for (Stock s : stocks.values()) {
            s.updatePrice(random);
        }
    }

    public void display() {
        System.out.println("\n--- Market Data ---");
        System.out.printf("%-6s %-18s %10s %10s%n", "Symbol", "Company", "Price", "Change");
        for (Stock s : stocks.values()) {
            System.out.printf("%-6s %-18s %10.2f %9.2f%%%n",
                    s.getSymbol(), s.getName(), s.getPrice(), s.getChangePercent());
        }
    }
}
