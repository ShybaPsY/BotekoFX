package botekofx;

import javafx.fxml.FXML;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import botekofx.db.dals.CadastroDAL;

public class CadastrosController {
    @FXML
    private HBox colunas;

    @FXML
    void initialize() {
        for (CadastroDAL dal : CadastroDAL.values()) {
            PainelCadastro painel = new PainelCadastro(dal);
            HBox.setHgrow(painel, Priority.ALWAYS);
            colunas.getChildren().add(painel);
        }
    }
}
