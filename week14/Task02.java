public class Task02 {
    interface TextComponent {
        String render();
    }

    static class PlainText implements TextComponent {
        private final String content;

        public PlainText(String content) {
            this.content = content;
        }

        @Override
        public String render() {
            return content;
        }
    }

    static class BoldDecorator implements TextComponent {
        private final TextComponent wrapped;

        public BoldDecorator(TextComponent wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public String render() {
            return "<b>" + wrapped.render() + "</b>";
        }
    }

    static class ItalicDecorator implements TextComponent {
        private final TextComponent wrapped;

        public ItalicDecorator(TextComponent wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public String render() {
            return "<i>" + wrapped.render() + "</i>";
        }
    }

    static class UpperCaseDecorator implements TextComponent {
        private final TextComponent wrapped;

        public UpperCaseDecorator(TextComponent wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public String render() {
            return wrapped.render().toUpperCase();
        }
    }

    public static void main(String[] args) {
        TextComponent base = new PlainText("Design Patterns");
        TextComponent orderA = new BoldDecorator(new ItalicDecorator(new UpperCaseDecorator(base)));
        TextComponent orderB = new UpperCaseDecorator(new ItalicDecorator(new BoldDecorator(base)));
        System.out.println(orderA.render());
        System.out.println(orderB.render());
    }
}
