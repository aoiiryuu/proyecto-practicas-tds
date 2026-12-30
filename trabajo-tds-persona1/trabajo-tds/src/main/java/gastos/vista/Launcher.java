package gastos.vista;

import java.util.Arrays;

public class Launcher {
    public static void main(String[] args) {
        if (Arrays.asList(args).contains("--cli")) {
            Cli.main(args);
        } else {
            App.main(args);
        }
    }
}
