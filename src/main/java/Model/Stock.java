package Model;


import java.io.Serializable;
import java.util.Objects;

    public class Stock implements Serializable {
        private final String symbol;
        private final String name;
        private double price;

        public Stock(String symbol, String name, double price) {
            this.symbol = symbol.toUpperCase();
            this.name = name;
            this.price = price;
        }

        public String getSymbol() { return symbol; }
        public String getName() { return name; }
        public synchronized double getPrice() { return price; }

        public synchronized void setPrice(double price) { this.price = price; }

        @Override
        public String toString() {
            return String.format("%s (%s) : ₹%.2f", name, symbol, price);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Stock)) return false;
            Stock stock = (Stock) o;
            return Objects.equals(symbol, stock.symbol);
        }

        @Override
        public int hashCode() {
            return Objects.hash(symbol);
        }
    }

