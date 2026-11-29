

import javax.swing.*;

import Calculator.launcher;

public class main {
    public static void main ( String [] args ){
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new launcher());
    }
}