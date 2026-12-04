public class Task15 {
    interface Graphic {
        void display();
        String getDimensions();
    }

    static class HighResImage implements Graphic {
        private final String fileName;
        private final String dimensions;

        public HighResImage(String fileName, String dimensions) {
            this.fileName = fileName;
            this.dimensions = dimensions;
            System.out.println("HighResImage: loading heavy image from disk -> " + fileName);
        }

        @Override
        public void display() {
            System.out.println("HighResImage: rendering " + fileName + " (" + dimensions + ")");
        }

        @Override
        public String getDimensions() {
            return dimensions;
        }
    }

    static class ImageProxy implements Graphic {
        private final String fileName;
        private final String cachedDimensions;
        private HighResImage realImage;

        public ImageProxy(String fileName, String cachedDimensions) {
            this.fileName = fileName;
            this.cachedDimensions = cachedDimensions;
        }

        @Override
        public void display() {
            if (realImage == null) {
                realImage = new HighResImage(fileName, cachedDimensions);
            }
            realImage.display();
        }

        @Override
        public String getDimensions() {
            return cachedDimensions;
        }
    }

    public static void main(String[] args) {
        Graphic photo = new ImageProxy("panorama_8k.png", "7680x4320");
        System.out.println("Metadata (no load yet): " + photo.getDimensions());
        photo.display();
        photo.display();
    }
}
