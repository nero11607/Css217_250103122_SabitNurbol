public class Task09 {
    interface AudioPlayer {
        void play(String fileName);
    }

    static class AdvancedCodecLibrary {
        public void decodeFlac(String path) {
            System.out.println("AdvancedCodecLibrary: decoding FLAC " + path);
        }

        public void decodeOgg(String path) {
            System.out.println("AdvancedCodecLibrary: decoding OGG " + path);
        }
    }

    static class MediaFormatAdapter implements AudioPlayer {
        private final AdvancedCodecLibrary codecLibrary = new AdvancedCodecLibrary();

        @Override
        public void play(String fileName) {
            String lower = fileName.toLowerCase();
            if (lower.endsWith(".mp3")) {
                System.out.println("Native MP3 playback: " + fileName);
            } else if (lower.endsWith(".flac")) {
                codecLibrary.decodeFlac(fileName);
            } else if (lower.endsWith(".ogg")) {
                codecLibrary.decodeOgg(fileName);
            } else {
                System.out.println("Unsupported format: " + fileName);
            }
        }
    }

    public static void main(String[] args) {
        AudioPlayer player = new MediaFormatAdapter();
        player.play("track01.mp3");
        player.play("symphony.flac");
        player.play("podcast.ogg");
    }
}
