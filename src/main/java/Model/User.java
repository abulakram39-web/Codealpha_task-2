package Model;



import java.io.Serializable;

    public class User implements Serializable {
        private final String username;
        private final Portfolio portfolio;

        public User(String username, double initialCash) {
            this.username = username;
            this.portfolio = new Portfolio(initialCash);
        }

        public String getUsername() { return username; }
        public Portfolio getPortfolio() { return portfolio; }

        @Override
        public String toString() {
            return "User{" + username + ", cash=₹" + String.format("%.2f", portfolio.getCashBalance()) + "}";
        }
    }


