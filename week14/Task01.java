public class Task01 {
    interface Beverage {
        String getDescription();
        double getCost();
    }

    static class HouseBlend implements Beverage {
        @Override
        public String getDescription() {
            return "House Blend Coffee";
        }

        @Override
        public double getCost() {
            return 2.50;
        }
    }

    static class DarkRoast implements Beverage {
        @Override
        public String getDescription() {
            return "Dark Roast Coffee";
        }

        @Override
        public double getCost() {
            return 2.95;
        }
    }

    static abstract class CondimentDecorator implements Beverage {
        protected final Beverage beverage;

        protected CondimentDecorator(Beverage beverage) {
            this.beverage = beverage;
        }
    }

    static class SteamedMilk extends CondimentDecorator {
        public SteamedMilk(Beverage beverage) {
            super(beverage);
        }

        @Override
        public String getDescription() {
            return beverage.getDescription() + ", Steamed Milk";
        }

        @Override
        public double getCost() {
            return beverage.getCost() + 0.45;
        }
    }

    static class CaramelDrizzle extends CondimentDecorator {
        public CaramelDrizzle(Beverage beverage) {
            super(beverage);
        }

        @Override
        public String getDescription() {
            return beverage.getDescription() + ", Caramel Drizzle";
        }

        @Override
        public double getCost() {
            return beverage.getCost() + 0.60;
        }
    }

    static class WhippedCream extends CondimentDecorator {
        public WhippedCream(Beverage beverage) {
            super(beverage);
        }

        @Override
        public String getDescription() {
            return beverage.getDescription() + ", Whipped Cream";
        }

        @Override
        public double getCost() {
            return beverage.getCost() + 0.55;
        }
    }

    public static void main(String[] args) {
        Beverage order1 = new WhippedCream(new CaramelDrizzle(new SteamedMilk(new DarkRoast())));
        System.out.printf("%s -> $%.2f%n", order1.getDescription(), order1.getCost());

        Beverage order2 = new SteamedMilk(new HouseBlend());
        System.out.printf("%s -> $%.2f%n", order2.getDescription(), order2.getCost());
    }
}
