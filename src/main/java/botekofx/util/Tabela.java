package botekofx.util;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;

import java.util.function.Function;

public final class Tabela {
    private Tabela() {
    }

    public static <T> void coluna(TableColumn<T, String> coluna, Function<T, String> texto) {
        coluna.setCellValueFactory(linha -> new SimpleStringProperty(texto.apply(linha.getValue())));
        coluna.setSortable(false);
        coluna.setReorderable(false);
    }
}
