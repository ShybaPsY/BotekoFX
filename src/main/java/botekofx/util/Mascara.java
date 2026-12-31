package botekofx.util;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

public final class Mascara {
    private Mascara() {
    }

    public static void limitar(TextField campo, int maximo) {
        campo.setTextFormatter(new TextFormatter<>(m -> m.getControlNewText().length() <= maximo ? m : null));
    }

    public static void numeros(TextField campo, int maximo) {
        campo.setTextFormatter(new TextFormatter<>(m -> m.getControlNewText().matches("\\d{0," + maximo + "}") ? m : null));
    }
}
