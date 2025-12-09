package Model;



import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

    public class PortfolioSnapshot implements Serializable {
        private final LocalDateTime time;
        private final double totalValue;
        private final Map<String, Integer> holdings;

        public PortfolioSnapshot(LocalDateTime time, double totalValue, Map<String, Integer> holdings) {
            this.time = time;
            this.totalValue = totalValue;
            this.holdings = Map.copyOf(holdings);
        }

        public LocalDateTime getTime() { return time; }
        public double getTotalValue() { return totalValue; }
        public Map<String, Integer> getHoldings() { return holdings; }

        @Override
        public String toString() {
            return String.format("%s -> Portfolio value: ₹%.2f, holdings: %s", time, totalValue, holdings);
        }
    }
