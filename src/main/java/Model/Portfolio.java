package Model;



import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;

    public class Portfolio implements Serializable {
        private double cashBalance;
        private final Map<String, Integer> holdings; // symbol -> shares
        private final List<Transaction> transactions;
        private final List<PortfolioSnapshot> snapshots;

        public Portfolio(double initialCash) {
            this.cashBalance = initialCash;
            this.holdings = new HashMap<>();
            this.transactions = new ArrayList<>();
            this.snapshots = new ArrayList<>();
        }

        public synchronized double getCashBalance() { return cashBalance; }

        public synchronized Map<String, Integer> getHoldings() {
            return Collections.unmodifiableMap(holdings);
        }

        public synchronized List<Transaction> getTransactions() {
            return Collections.unmodifiableList(transactions);
        }

        public synchronized List<PortfolioSnapshot> getSnapshots() {
            return Collections.unmodifiableList(snapshots);
        }

        public synchronized void deposit(double amount) {
            if (amount <= 0) throw new IllegalArgumentException("Amount must be > 0");
            cashBalance += amount;
        }

        public synchronized boolean buy(String symbol, int qty, double pricePerShare) {
            if (qty <= 0) return false;
            double total = qty * pricePerShare;
            if (total > cashBalance) return false;
            cashBalance -= total;
            holdings.put(symbol, holdings.getOrDefault(symbol, 0) + qty);
            Transaction t = new Transaction(Transaction.Type.BUY, symbol, qty, pricePerShare);
            transactions.add(t);
            recordSnapshot(pricePerShare, null);
            return true;
        }

        public synchronized boolean sell(String symbol, int qty, double pricePerShare) {
            if (qty <= 0) return false;
            int current = holdings.getOrDefault(symbol, 0);
            if (qty > current) return false;
            double total = qty * pricePerShare;
            cashBalance += total;
            if (qty == current) holdings.remove(symbol);
            else holdings.put(symbol, current - qty);
            Transaction t = new Transaction(Transaction.Type.SELL, symbol, qty, pricePerShare);
            transactions.add(t);
            recordSnapshot(pricePerShare, null);
            return true;
        }

        public synchronized double computeTotalValue(Map<String, Stock> marketStocks) {
            double value = cashBalance;
            for (Map.Entry<String, Integer> e : holdings.entrySet()) {
                Stock s = marketStocks.get(e.getKey());
                double p = (s != null) ? s.getPrice() : 0.0;
                value += e.getValue() * p;
            }
            return value;
        }

        public synchronized void recordSnapshot(double lastTradePriceIgnored, Map<String, Stock> marketStocks) {
            // We create a snapshot using provided marketStocks; if null then it uses holdings only (cash)
            LocalDateTime now = LocalDateTime.now();
            double total = cashBalance;
            Map<String, Integer> currentHoldings = new HashMap<>(holdings);
            if (marketStocks != null) {
                for (Map.Entry<String, Integer> e : holdings.entrySet()) {
                    Stock s = marketStocks.get(e.getKey());
                    if (s != null) total += e.getValue() * s.getPrice();
                }
            }
            PortfolioSnapshot snap = new PortfolioSnapshot(now, total, currentHoldings);
            snapshots.add(snap);
        }

        // convenience method used by trades that have access to market
        public synchronized void recordSnapshot(Map<String, Stock> marketStocks) {
            recordSnapshot(0.0, marketStocks);
        }
    }
