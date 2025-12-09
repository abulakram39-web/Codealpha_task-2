package Model;



import java.io.Serializable;
import java.time.LocalDateTime;

    public class Transaction implements Serializable {
        public enum Type { BUY, SELL }
        private final Type type;
        private final String symbol;
        private final int quantity;
        private final double pricePerShare;
        private final LocalDateTime timestamp;

        public Transaction(Type type, String symbol, int quantity, double pricePerShare) {
            this.type = type;
            this.symbol = symbol.toUpperCase();
            this.quantity = quantity;
            this.pricePerShare = pricePerShare;
            this.timestamp = LocalDateTime.now();
        }

        public Type getType() { return type; }
        public String getSymbol() { return symbol; }
        public int getQuantity() { return quantity; }
        public double getPricePerShare() { return pricePerShare; }
        public LocalDateTime getTimestamp() { return timestamp; }

        public double totalValue() {
            return quantity * pricePerShare;
        }

        @Override
        public String toString() {
            return String.format("[%s] %s %d @ ₹%.2f = ₹%.2f",
                    timestamp, type, quantity, pricePerShare, totalValue());
        }
    }

