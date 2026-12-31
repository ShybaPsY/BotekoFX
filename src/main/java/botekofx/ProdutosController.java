package botekofx;

import atlantafx.base.theme.Styles;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import botekofx.db.dals.CadastroDAL;
import botekofx.db.dals.ProdutoDAL;
import botekofx.db.entidades.Cadastro;
import botekofx.db.entidades.Produto;
import botekofx.util.Aviso;
import botekofx.util.Mascara;
import botekofx.util.Tabela;
import botekofx.util.Texto;

import java.math.BigDecimal;
import java.util.*;

public class ProdutosController {
    @FXML
    private TextField tfBusca, tfNome, tfPreco;
    @FXML
    private ComboBox<Cadastro> cbCategoria;
    @FXML
    private TableView<Produto> tabela;
    @FXML
    private TableColumn<Produto, String> coNome, coCategoria, coPreco;
    @FXML
    private Label lbTitulo, lbErro;
    @FXML
    private Button btSalvar, btApagar, btNovo;

    private final ProdutoDAL dal = new ProdutoDAL();
    private final ObservableList<Produto> produtos = FXCollections.observableArrayList();
    private Produto atual;

    @FXML
    void initialize() {
        Mascara.limitar(tfNome, 40);
        cbCategoria.getItems().setAll(CadastroDAL.CATEGORIA.listar());
        Tabela.coluna(coNome, Produto::nome);
        Tabela.coluna(coCategoria, p -> p.categoria().nome());
        Tabela.coluna(coPreco, p -> Texto.dinheiro(p.preco()));
        FilteredList<Produto> filtrados = new FilteredList<>(produtos);
        tfBusca.textProperty().addListener((obs, antes, busca) -> filtrados.setPredicate(p -> Texto.contem(p + " " + p.categoria(), busca)));
        tabela.setItems(filtrados);
        tabela.setPlaceholder(new Label("Nenhum produto"));
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antes, p) -> editar(p));
        produtos.setAll(dal.listar());
        editar(null);
    }

    private void editar(Produto p) {
        atual = p;
        lbTitulo.setText(p == null ? "Novo produto" : "Alterar produto");
        btSalvar.setText(p == null ? "Incluir" : "Salvar");
        btApagar.setVisible(p != null);
        btNovo.setVisible(p != null);
        tfNome.setText(p == null ? "" : p.nome());
        tfPreco.setText(p == null ? "" : p.preco().toPlainString().replace('.', ','));
        cbCategoria.setValue(p == null ? null : p.categoria());
        marcar(Map.of());
    }

    @FXML
    void onNovo() {
        tabela.getSelectionModel().clearSelection();
        tfNome.requestFocus();
    }

    @FXML
    void onSalvar() {
        Map<Control, String> erros = new LinkedHashMap<>();
        Optional<BigDecimal> preco = Texto.lerDinheiro(tfPreco.getText());
        if (tfNome.getText().isBlank())
            erros.put(tfNome, "nome");
        if (cbCategoria.getValue() == null)
            erros.put(cbCategoria, "categoria");
        if (preco.isEmpty())
            erros.put(tfPreco, "preço (como 8,50)");
        marcar(erros);
        if (!erros.isEmpty()) {
            erros.keySet().iterator().next().requestFocus();
            return;
        }
        Produto p = new Produto(atual == null ? 0 : atual.id(), tfNome.getText().strip(), preco.get(), cbCategoria.getValue());
        int id = p.id();
        if (atual == null)
            id = dal.gravar(p);
        else
            dal.alterar(p);
        recarregar(atual == null ? 0 : id);
    }

    @FXML
    void onApagar() {
        if (Aviso.confirmar("Apagar " + atual + "?", "Ele sai do cardápio. As comandas que já têm esse produto não mudam.", "Apagar")) {
            dal.apagar(atual);
            recarregar(0);
        }
    }

    private void recarregar(int selecionar) {
        produtos.setAll(dal.listar());
        tabela.getSelectionModel().clearSelection();
        tabela.getItems().stream().filter(p -> p.id() == selecionar).findFirst().ifPresent(tabela.getSelectionModel()::select);
        editar(tabela.getSelectionModel().getSelectedItem());
    }

    private void marcar(Map<Control, String> erros) {
        for (Control campo : List.of(tfNome, cbCategoria, tfPreco))
            campo.pseudoClassStateChanged(Styles.STATE_DANGER, erros.containsKey(campo));
        lbErro.setText(erros.isEmpty() ? "" : "Falta preencher: " + String.join(", ", erros.values()));
    }
}
