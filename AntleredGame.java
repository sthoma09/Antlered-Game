
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class AntleredGame {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame window = new JFrame("Antlered");

            GamePanel gamePanel = new GamePanel();

            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            window.setResizable(false);

            window.add(gamePanel);

            window.pack();

            window.setLocationRelativeTo(null);

            window.setVisible(true);

            gamePanel.requestFocusInWindow();

        });
    }
}