import java.util.Random;

/** A tradable stock with a current and previous price. */
public class Stock {
    private final String symbol;
    private final String name;
    private double price;
    private double previousPrice;

    public Stock(String symbol, String name, double price) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
        this.previousPrice = price;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getPrice() { return price; }

    /** Sets the price directly (used when loading saved data). */
    public void setPrice(double newPrice) {
        this.price = newPrice;
        this.previousPrice = newPrice;
    }

    /** Simulates a random price move of up to +/-5%. */
    public void updatePrice(Random random) {
        previousPrice = price;
        double change = (random.nextDouble() * 0.10) - 0.05;
        price = Math.max(1.0, Math.round(price * (1 + change) * 100.0) / 100.0);
    }

    public double getChangePercent() {
        return previousPrice == 0 ? 0 : (price - previousPrice) / previousPrice * 100;
    }
}
