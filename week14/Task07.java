import java.util.List;

public class Task07 {
    interface CartCalculator {
        double calculateTotal(List<Double> items);
    }

    static class BaseCartCalculator implements CartCalculator {
        @Override
        public double calculateTotal(List<Double> items) {
            double sum = 0.0;
            for (double price : items) {
                sum += price;
            }
            return sum;
        }
    }

    static class PercentageCouponDecorator implements CartCalculator {
        private final CartCalculator wrapped;
        private final double percentOff;

        public PercentageCouponDecorator(CartCalculator wrapped, double percentOff) {
            this.wrapped = wrapped;
            this.percentOff = percentOff;
        }

        @Override
        public double calculateTotal(List<Double> items) {
            return wrapped.calculateTotal(items) * (1.0 - percentOff / 100.0);
        }
    }

    static class FlatVoucherDecorator implements CartCalculator {
        private final CartCalculator wrapped;
        private final double voucherAmount;

        public FlatVoucherDecorator(CartCalculator wrapped, double voucherAmount) {
            this.wrapped = wrapped;
            this.voucherAmount = voucherAmount;
        }

        @Override
        public double calculateTotal(List<Double> items) {
            return Math.max(0.0, wrapped.calculateTotal(items) - voucherAmount);
        }
    }

    static class FreeShippingThresholdDecorator implements CartCalculator {
        private final CartCalculator wrapped;
        private final double threshold;
        private final double shippingFee;

        public FreeShippingThresholdDecorator(CartCalculator wrapped, double threshold, double shippingFee) {
            this.wrapped = wrapped;
            this.threshold = threshold;
            this.shippingFee = shippingFee;
        }

        @Override
        public double calculateTotal(List<Double> items) {
            double postDiscountSubtotal = wrapped.calculateTotal(items);
            return postDiscountSubtotal >= threshold ? postDiscountSubtotal : postDiscountSubtotal + shippingFee;
        }
    }

    static class RegionalTaxDecorator implements CartCalculator {
        private final CartCalculator wrapped;
        private final double taxRate;

        public RegionalTaxDecorator(CartCalculator wrapped, double taxRate) {
            this.wrapped = wrapped;
            this.taxRate = taxRate;
        }

        @Override
        public double calculateTotal(List<Double> items) {
            return wrapped.calculateTotal(items) * (1.0 + taxRate);
        }
    }

    public static void main(String[] args) {
        List<Double> items = List.of(60.0, 50.0, 40.0);
        CartCalculator postDiscount = new FlatVoucherDecorator(
                new PercentageCouponDecorator(new BaseCartCalculator(), 10.0), 15.0);
        CartCalculator withShippingAndTax = new RegionalTaxDecorator(
                new FreeShippingThresholdDecorator(postDiscount, 100.0, 12.0), 0.12);
        System.out.printf("Post-discount subtotal: $%.2f%n", postDiscount.calculateTotal(items));
        System.out.printf("Final total (shipping + tax): $%.2f%n", withShippingAndTax.calculateTotal(items));
    }
}
