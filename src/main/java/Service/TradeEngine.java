package Service;


import Model.Stock;
import Model.User;

import java.util.Map;

    public class TradeEngine {
        private final Market market;

        public TradeEngine(Market market) {
            this.market = market;
        }

        public boolean buy(User user, String symbol, int qty) {
            Stock s = market.getStock(symbol);
            if (s == null || qty <= 0) return false;
            double price = s.getPrice();
            boolean ok = user.getPortfolio().buy(s.getSymbol(), qty, price);
            if (ok) user.getPortfolio().recordSnapshot(market.getAllStocks());
            return ok;
        }

        public boolean sell(User user, String symbol, int qty) {
            Stock s = market.getStock(symbol);
            if (s == null || qty <= 0) return false;
            double price = s.getPrice();
            boolean ok = user.getPortfolio().sell(s.getSymbol(), qty, price);
            if (ok) user.getPortfolio().recordSnapshot(market.getAllStocks());
            return ok;
        }

        public double getPortfolioValue(User user) {
            return user.getPortfolio().computeTotalValue(market.getAllStocks());
        }

        public Map<String, Stock> getMarketStocks() {
            return market.getAllStocks();
        }
    }

