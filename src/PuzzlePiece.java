
// src/PuzzlePiece.java
import java.awt.image.BufferedImage;

public class PuzzlePiece {
    BufferedImage image;
    int correctRow;
    int correctCol;

    public PuzzlePiece(BufferedImage image, int row, int col) {
        this.image = image;
        this.correctRow = row;
        this.correctCol = col;
    }
}
