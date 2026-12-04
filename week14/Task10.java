public class Task10 {
    interface PaymentGateway {
        String charge(String accountId, int amountCents);
        boolean refund(String transactionId);
    }

    static class StripeSdk {
        public String createCharge(String customer, double dollars) {
            if (dollars <= 0) {
                throw new IllegalArgumentException("Invalid dollar amount");
            }
            return "ch_stripe_" + customer + "_" + String.format("%.2f", dollars);
        }

        public int issueRefund(String chargeId) {
            return chargeId.startsWith("ch_stripe_") ? 200 : 404;
        }
    }

    static class PayPalLegacyApi {
        public String submitPayment(String user, String amountStr) {
            if (user == null || user.isBlank()) {
                throw new IllegalStateException("Missing PayPal user");
            }
            return "PP-" + user + "-" + amountStr;
        }

        public String reverseTransaction(String ref) {
            return ref.startsWith("PP-") ? "OK" : "ERR";
        }
    }

    static class StripeSdkAdapter implements PaymentGateway {
        private final StripeSdk sdk = new StripeSdk();

        @Override
        public String charge(String accountId, int amountCents) {
            try {
                return sdk.createCharge(accountId, amountCents / 100.0);
            } catch (RuntimeException ex) {
                throw new IllegalStateException("Stripe charge failed: " + ex.getMessage(), ex);
            }
        }

        @Override
        public boolean refund(String transactionId) {
            return sdk.issueRefund(transactionId) == 200;
        }
    }

    static class PayPalLegacyAdapter implements PaymentGateway {
        private final PayPalLegacyApi api = new PayPalLegacyApi();

        @Override
        public String charge(String accountId, int amountCents) {
            try {
                return api.submitPayment(accountId, String.format("%.2f", amountCents / 100.0));
            } catch (RuntimeException ex) {
                throw new IllegalStateException("PayPal charge failed: " + ex.getMessage(), ex);
            }
        }

        @Override
        public boolean refund(String transactionId) {
            return "OK".equals(api.reverseTransaction(transactionId));
        }
    }

    public static void main(String[] args) {
        PaymentGateway stripe = new StripeSdkAdapter();
        String tx1 = stripe.charge("acct_1", 1999);
        System.out.println("Stripe tx=" + tx1 + " refund=" + stripe.refund(tx1));

        PaymentGateway paypal = new PayPalLegacyAdapter();
        String tx2 = paypal.charge("user_9", 4550);
        System.out.println("PayPal tx=" + tx2 + " refund=" + paypal.refund(tx2));
    }
}
