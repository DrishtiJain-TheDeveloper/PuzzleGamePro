// File: src/ImageUtils.java
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import javax.imageio.ImageIO;

public class ImageUtils {

    public static BufferedImage loadSelectedImage(String path) throws Exception {
        return ImageIO.read(new File("images/" + path));
    }

    public static ArrayList<PuzzlePiece> splitImage(BufferedImage image, int rows, int cols) {
        ArrayList<PuzzlePiece> pieces = new ArrayList<>();
        int pieceWidth = image.getWidth() / cols;
        int pieceHeight = image.getHeight() / rows;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                BufferedImage subImage = image.getSubimage(col * pieceWidth, row * pieceHeight, pieceWidth, pieceHeight);
                pieces.add(new PuzzlePiece(subImage, row, col));
            }
        }

        Collections.shuffle(pieces); // Initial shuffle
        return pieces;
    }

    public static String[] getImageListByDifficulty(String difficulty) {
        String folder = "";

        if (difficulty.contains("3x3")) folder = "easy";
        else if (difficulty.contains("4x4")) folder = "medium";
        else if (difficulty.contains("5x5")) folder = "hard";

        File dir = new File("images/" + folder);
        if (!dir.exists() || !dir.isDirectory()) return new String[] {};

        String[] images = dir.list((d, name) -> name.endsWith(".jpg") || name.endsWith(".png"));
        if (images == null) return new String[] {};

        // Return paths relative to "images/"
        for (int i = 0; i < images.length; i++) {
            images[i] = folder + "/" + images[i];
        }

        return images;
    }
}
