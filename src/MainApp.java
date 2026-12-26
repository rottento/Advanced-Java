
import javax.swing.*;

public class MainApp extends JFrame {

    public MainApp() {

        setTitle("Library Management System");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel label = new JLabel("Welcome to Library Management System");
        label.setHorizontalAlignment(JLabel.CENTER);

        add(label);

        setVisible(true);
    }
}
