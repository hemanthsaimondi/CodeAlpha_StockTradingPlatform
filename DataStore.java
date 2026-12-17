import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Saves and loads the portfolio and market prices using a simple text file. */
public class DataStore {

    public static void save(Portfolio p, Market market, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("CASH," + p.getCash());
        lines.add("DAY," + p.getDay());
        for (Stock s : market.getAll()) {
            lines.add("PRICE," + s.getSymbol() + "," + s.getPrice());
        }
        for (Map.Entry<String, Integer> e : p.getHoldings().entrySet()) {
            lines.add("HOLD," + e.getKey() + "," + e.getValue() + "," + p.getCostBasis(e.getKey()));
        }
        for (Transaction t : p.getTransactions()) {
            lines.add("TX," + t.toCsv());
        }
        for (Portfolio.Snapshot s : p.getHistory()) {
            lines.add("SNAP," + s.day + "," + s.value);
        }
        Files.write(file, lines);
    }

    /** Returns true if a saved file was found and loaded. */
    public static boolean load(Portfolio p, Market market, Path file) {
        if (!Files.exists(file)) return false;
        try {
            for (String line : Files.readAllLines(file)) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",");
                switch (parts[0]) {
                    case "CASH" -> p.restoreCash(Double.parseDouble(parts[1]));
                    case "DAY" -> p.restoreDay(Integer.parseInt(parts[1]));
                    case "PRICE" -> {
                        Stock s = market.get(parts[1]);
                        if (s != null) s.setPrice(Double.parseDouble(parts[2]));
                    }
                    case "HOLD" -> p.restoreHolding(parts[1], Integer.parseInt(parts[2]),
                            Double.parseDouble(parts[3]));
                    case "TX" -> p.restoreTransaction(Transaction.fromCsv(
                            new String[]{parts[1], parts[2], parts[3], parts[4], parts[5]}));
                    case "SNAP" -> p.restoreSnapshot(new Portfolio.Snapshot(
                            Integer.parseInt(parts[1]), Double.parseDouble(parts[2])));
                    default -> { }
                }
            }
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not read saved data (" + e.getMessage() + "). Starting fresh.");
            return false;
        }
    }
}
