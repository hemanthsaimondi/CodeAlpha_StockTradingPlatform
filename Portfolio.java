import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

/** A user's cash, holdings, transaction history and value history. */
public class Portfolio {
    public static final double STARTING_CASH = 10000.00;

    /** Portfolio value recorded at a given market day. */
    public static class Snapshot {
        public final int day;
        public final double value;
        public Snapshot(int day, double value) {
            this.day = day;
            this.value = value;
        }
    }

    private double cash = STARTING_CASH;
    private int day = 0;
    private final Map<String, Integer> holdings = new LinkedHashMap<>();
    private final Map<String, Double> costBasis = new LinkedHashMap<>();
    private final List<Transaction> transactions = new ArrayList<>();
    private final List<Snapshot> history = new ArrayList<>();

    public double getCash() { return cash; }
    public int getDay() { return day; }
    public Map<String, Integer> getHoldings() { return holdings; }
    public List<Transaction> getTransactions() { return transactions; }
    public List<Snapshot> getHistory() { return history; }

    public double getCostBasis(String symbol) {
        return costBasis.getOrDefault(symbol, 0.0);
    }

    public void buy(Stock stock, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        double cost = stock.getPrice() * quantity;
        if (cost > cash) {
            throw new IllegalArgumentException(
                    String.format("Insufficient funds. Need %.2f but have %.2f.", cost, cash));
        }
        cash -= cost;
        holdings.merge(stock.getSymbol(), quantity, Integer::sum);
        costBasis.merge(stock.getSymbol(), cost, Double::sum);
        transactions.add(new Transaction(Transaction.Type.BUY, stock.getSymbol(),
                quantity, stock.getPrice(), LocalDateTime.now().withNano(0)));
    }

    public void sell(Stock stock, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        int owned = holdings.getOrDefault(stock.getSymbol(), 0);
        if (quantity > owned) {
            throw new IllegalArgumentException("You only own " + owned + " shares of " + stock.getSymbol() + ".");
        }
        double avgCost = costBasis.get(stock.getSymbol()) / owned;
        double remainingShares = owned - quantity;
        cash += stock.getPrice() * quantity;
        if (remainingShares == 0) {
            holdings.remove(stock.getSymbol());
            costBasis.remove(stock.getSymbol());
        } else {
            holdings.put(stock.getSymbol(), (int) remainingShares);
            costBasis.put(stock.getSymbol(), avgCost * remainingShares);
        }
        transactions.add(new Transaction(Transaction.Type.SELL, stock.getSymbol(),
                quantity, stock.getPrice(), LocalDateTime.now().withNano(0)));
    }

    public double getHoldingsValue(Market market) {
        double total = 0;
        for (Map.Entry<String, Integer> e : holdings.entrySet()) {
            total += market.get(e.getKey()).getPrice() * e.getValue();
        }
        return total;
    }

    public double getTotalValue(Market market) {
        return cash + getHoldingsValue(market);
    }

    public void advanceDay() {
        day++;
    }

    public void recordSnapshot(Market market) {
        Snapshot snap = new Snapshot(day, getTotalValue(market));
        // Keep one entry per day: the latest value for that day replaces the earlier one.
        if (!history.isEmpty() && history.get(history.size() - 1).day == day) {
            history.set(history.size() - 1, snap);
        } else {
            history.add(snap);
        }
    }

    public void display(Market market) {
        System.out.println("\n--- Your Portfolio ---");
        if (holdings.isEmpty()) {
            System.out.println("No stocks owned yet.");
        } else {
            System.out.printf("%-6s %5s %10s %10s %11s %11s %8s%n",
                    "Symbol", "Qty", "Avg Cost", "Price", "Value", "P/L", "P/L %");
            for (Map.Entry<String, Integer> e : holdings.entrySet()) {
                String sym = e.getKey();
                int qty = e.getValue();
                double price = market.get(sym).getPrice();
                double value = price * qty;
                double basis = costBasis.get(sym);
                double pl = value - basis;
                System.out.printf("%-6s %5d %10.2f %10.2f %11.2f %11.2f %7.2f%%%n",
                        sym, qty, basis / qty, price, value, pl, basis == 0 ? 0 : pl / basis * 100);
            }
        }
        double total = getTotalValue(market);
        System.out.printf("%nCash:            %12.2f%n", cash);
        System.out.printf("Holdings value:  %12.2f%n", getHoldingsValue(market));
        System.out.printf("Total value:     %12.2f%n", total);
        System.out.printf("Overall return:  %11.2f%%%n", (total - STARTING_CASH) / STARTING_CASH * 100);
    }

    // ----- Used when loading saved data -----
    public void restoreCash(double c) { cash = c; }
    public void restoreDay(int d) { day = d; }
    public void restoreHolding(String sym, int qty, double basis) {
        holdings.put(sym, qty);
        costBasis.put(sym, basis);
    }
    public void restoreTransaction(Transaction t) { transactions.add(t); }
    public void restoreSnapshot(Snapshot s) { history.add(s); }
}
