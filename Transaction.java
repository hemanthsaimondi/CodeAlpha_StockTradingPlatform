import java.time.LocalDateTime;

/** A single buy or sell record. */
public class Transaction {
    public enum Type { BUY, SELL }

    private final Type type;
    private final String symbol;
    private final int quantity;
    private final double price;
    private final LocalDateTime time;

    public Transaction(Type type, String symbol, int quantity, double price, LocalDateTime time) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.time = time;
    }

    public Type getType() { return type; }
    public String getSymbol() { return symbol; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public LocalDateTime getTime() { return time; }
    public double getTotal() { return price * quantity; }

    public String toCsv() {
        return type + "," + symbol + "," + quantity + "," + price + "," + time;
    }

    public static Transaction fromCsv(String[] p) {
        return new Transaction(Type.valueOf(p[0]), p[1], Integer.parseInt(p[2]),
                Double.parseDouble(p[3]), LocalDateTime.parse(p[4]));
    }
}
