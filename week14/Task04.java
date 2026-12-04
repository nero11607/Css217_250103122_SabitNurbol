public class Task04 {
    interface Notifier {
        void send(String alertMessage);
    }

    static class InAppNotifier implements Notifier {
        @Override
        public void send(String alertMessage) {
            System.out.println("[In-App] " + alertMessage);
        }
    }

    static class EmailNotifierDecorator implements Notifier {
        private final Notifier wrapped;

        public EmailNotifierDecorator(Notifier wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public void send(String alertMessage) {
            wrapped.send(alertMessage);
            System.out.println("[Email] " + alertMessage);
        }
    }

    static class SmsNotifierDecorator implements Notifier {
        private final Notifier wrapped;

        public SmsNotifierDecorator(Notifier wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public void send(String alertMessage) {
            wrapped.send(alertMessage);
            System.out.println("[SMS] " + alertMessage);
        }
    }

    static class SlackWebhookDecorator implements Notifier {
        private final Notifier wrapped;

        public SlackWebhookDecorator(Notifier wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public void send(String alertMessage) {
            wrapped.send(alertMessage);
            System.out.println("[Slack] " + alertMessage);
        }
    }

    public static void main(String[] args) {
        Notifier mediumAlert = new EmailNotifierDecorator(new InAppNotifier());
        mediumAlert.send("High CPU usage on node-2");

        Notifier criticalAlert = new SlackWebhookDecorator(new SmsNotifierDecorator(new EmailNotifierDecorator(new InAppNotifier())));
        criticalAlert.send("Primary database unreachable");
    }
}
