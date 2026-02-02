package logiclink.simulator;

import logiclink.simulator.ui.MainUI;
import java.io.PrintStream;
import java.io.OutputStream;

public class Launcher {
    public static void main(String[] args) {
        System.setErr(new PrintStream(new OutputStream() {
            @Override public void write(int b) {}
        }));
        MainUI.main(args);
    }
}