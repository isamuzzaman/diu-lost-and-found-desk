package desk;

import java.io.IOException;
import java.nio.file.Path;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                String theme = UIManager.getCrossPlatformLookAndFeelClassName();
                UIManager.setLookAndFeel(theme);
                Path inventory = Path.of("data", "inventory.properties");
                var store = new ItemStore(inventory);
                new DeskFrame(store).setVisible(true);
            } catch (IOException | ReflectiveOperationException
                    | UnsupportedLookAndFeelException error) {
                JOptionPane.showMessageDialog(null, error.getMessage(),
                        "Could not open inventory",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
