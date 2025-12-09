package Service;





import Model.Stock;

import java.util.*;
import java.util.concurrent.*;

    public class Market {
        private final Map<String, Stock> stocks = new ConcurrentHashMap<>();
        private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        private final Random rnd = new Random();

        public Market() {
            // seed some stocks
            addStock(new Stock("RELIANCE", "Reliance Industries", 2600.00));
            addStock(new Stock("TCS", "Tata Consultancy Services", 3450.00));
            addStock(new Stock("INFY", "Infosys", 1500.00));
            addStock(new Stock("HDFC", "HDFC Bank", 1500.00));
            addStock(new Stock("ITC", "ITC Ltd", 450.00));
        }

        public void addStock(Stock s) {
            stocks.put(s.getSymbol(), s);
        }

        public Map<String, Stock> getAllStocks() {
            return Collections.unmodifiableMap(stocks);
        }

        public Stock getStock(String symbol) {
            if (symbol == null) return null;
            return stocks.get(symbol.toUpperCase());
        }

        public void startSimulation(long periodSec) {
            scheduler.scheduleAtFixedRate(this::simulateTick, 1, periodSec, TimeUnit.SECONDS);
        }

        public void stopSimulation() {
            scheduler.shutdownNow();
        }

        private void simulateTick() {
            for (Stock s : stocks.values()) {
                double curr = s.getPrice();
                // Random walk: up/down up to ±2%
                double pct = (rnd.nextDouble() * 4.0) - 2.0;
                double next = curr * (1.0 + pct / 100.0);
                if (next < 1.0) next = 1.0;
                s.setPrice(Math.round(next * 100.0) / 100.0);
            }
        }
    }



