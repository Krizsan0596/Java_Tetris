package hu.krizsan.tetris;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;

import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Displays a labeled preview of the next or held piece.
 * Allows the label color to indicate whether holding is available.
 */
public final class PiecePanel extends JPanel {
    /** Piece shown in the preview, or {@code null} to leave the preview empty. */
    private Piece piece;
    private final JLabel label;

    /**
     * Creates an empty piece preview with a centered title.
     * @param title text above the preview
     */
    public PiecePanel(String title) {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(160, 180));
        setBackground(Palette.BACKGROUND);
        label = new JLabel(title, JLabel.CENTER);
        label.setForeground(Palette.LABEL);
        add(label, BorderLayout.NORTH);
    }

    public void setLabelColor(Color color) {
        label.setForeground(color);
    }

    /**
     * Updates the displayed piece and requests a repaint.
     * @param piece piece to display, or {@code null} to clear the preview
     */
    public void setPiece(Piece piece) {
        this.piece = piece;
        repaint();
    }

    /**
     * Paints the preview piece if one is present.
     * @param g graphics context to draw into
     */
    @Override 
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (piece == null) {
            return;
        }

        g.setColor(piece.getColor());
        for (int[] offset : piece.getOffsets()) {
            g.fillRect(65 + offset[0] * 25, 75 + offset[1] * 25, 25, 25);
        }
    }
}
