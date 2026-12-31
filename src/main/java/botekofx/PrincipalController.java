package botekofx;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.layout.StackPane;

import java.util.List;

public class PrincipalController {
    private static final KeyCode[] ATALHOS = {KeyCode.F2, KeyCode.F3, KeyCode.F4, KeyCode.F5};
    private static final String[] TELAS = {"comandas-view.fxml", "caixa-view.fxml", "produtos-view.fxml", "cadastros-view.fxml"};

    @FXML
    private StackPane centro;
    @FXML
    private ToggleGroup menu;
    @FXML
    private ToggleButton btComandas, btCaixa, btProdutos, btCadastros;

    private List<ToggleButton> botoes;

    @FXML
    void initialize() {
        botoes = List.of(btComandas, btCaixa, btProdutos, btCadastros);
        centro.sceneProperty().addListener((obs, antes, scene) -> {
            for (int i = 0; scene != null && i < botoes.size(); i++)
                scene.getAccelerators().put(new KeyCodeCombination(ATALHOS[i]), botoes.get(i)::fire);
        });
        btComandas.fire();
    }

    @FXML
    void onMenu(ActionEvent event) {
        ToggleButton botao = (ToggleButton) event.getSource();
        menu.selectToggle(botao);
        centro.getChildren().setAll(BotekoFX.carregar(TELAS[botoes.indexOf(botao)], c -> { }));
    }
}
