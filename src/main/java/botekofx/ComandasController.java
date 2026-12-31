package botekofx;

import atlantafx.base.theme.Styles;
import botekofx.db.dals.CadastroDAL;
import botekofx.db.dals.ComandaDAL;
import botekofx.db.dals.ProdutoDAL;
import botekofx.db.entidades.Cadastro;
import botekofx.db.entidades.Comanda;
import botekofx.db.entidades.Produto;
import botekofx.util.Aviso;
import botekofx.util.Mascara;
import botekofx.util.Texto;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.OptionalInt;

/** Comandas abertas na esquerda, cardapio no meio e a comanda escolhida na direita. */
public class ComandasController {
    @FXML
    private TextField tfNumero, tfDescricao, tfBusca;
    @FXML
    private Label lbErro, lbNumero, lbDescricao, lbConsumo, lbTotal, lbPorPessoa;
    @FXML
    private VBox abertas, painel;
    @FXML
    private FlowPane categorias, cardapio;
    @FXML
    private ListView<Comanda.Item> lvItens;
    @FXML
    private CheckBox ckServico;
    @FXML
    private Spinner<Integer> spPessoas;
    @FXML
    private ComboBox<Cadastro> cbPagamento;
    @FXML
    private Button btFechar;

    private final ComandaDAL dal = new ComandaDAL();
    private final ToggleGroup escolhidas = new ToggleGroup();
    private final ToggleGroup filtro = new ToggleGroup();
    private List<Produto> produtos;
    private Comanda atual;

    @FXML
    void initialize() {
        Mascara.numeros(tfNumero, 4);
        Mascara.limitar(tfDescricao, 60);
        cbPagamento.getItems().setAll(CadastroDAL.PAGAMENTO.listar());
        spPessoas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, 1));
        spPessoas.valueProperty().addListener((obs, antes, valor) -> somar());
        ckServico.selectedProperty().addListener((obs, antes, valor) -> somar());
        cbPagamento.valueProperty().addListener((obs, antes, valor) -> somar());
        lvItens.setCellFactory(lista -> new CelulaItem());
        lvItens.setPlaceholder(new Label("Toque no cardápio para lançar"));
        lbErro.managedProperty().bind(lbErro.textProperty().isNotEmpty());
        lbDescricao.managedProperty().bind(lbDescricao.textProperty().isNotEmpty());

        produtos = new ProdutoDAL().listar();
        montarCategorias();
        tfBusca.textProperty().addListener((obs, antes, busca) -> montarCardapio());
        filtro.selectedToggleProperty().addListener((obs, antes, agora) -> montarCardapio());
        montarCardapio();
        carregar(0);
    }

    /** Recarrega as comandas e deixa escolhida a do id, ou a primeira se ela nao existir mais. */
    private void carregar(int id) {
        List<Comanda> lista = dal.abertas();
        int anterior = atual == null ? 0 : atual.id();
        atual = lista.stream().filter(c -> c.id() == id).findFirst().orElse(lista.isEmpty() ? null : lista.getFirst());
        abertas.getChildren().clear();
        for (Comanda c : lista)
            abertas.getChildren().add(cartao(c));
        if (lista.isEmpty())
            abertas.getChildren().add(new Label("Nenhuma comanda aberta"));
        int livre = 1;
        for (Comanda c : lista) // ja vem em ordem de numero
            if (c.numero() == livre)
                livre++;
        tfNumero.setPromptText("" + livre);
        if (atual == null || atual.id() != anterior) {
            // outra comanda: nao pode herdar a conta da anterior
            spPessoas.getValueFactory().setValue(1);
            ckServico.setSelected(false);
            cbPagamento.setValue(null);
        }
        mostrar();
    }

    private ToggleButton cartao(Comanda c) {
        Label numero = new Label("" + c.numero()), descricao = new Label(c.descricao() == null ? "Sem nome" : c.descricao());
        Label tempo = new Label(tempo(c.abertura())), total = new Label(Texto.dinheiro(c.consumo()));
        numero.getStyleClass().add("numero");
        descricao.getStyleClass().add("forte");
        tempo.getStyleClass().add("fraco");
        total.getStyleClass().add("forte");
        VBox textos = new VBox(descricao, tempo);
        textos.setAlignment(Pos.CENTER_LEFT);
        textos.setMinWidth(0);
        HBox.setHgrow(textos, Priority.ALWAYS);
        total.setMinWidth(Region.USE_PREF_SIZE);
        numero.setMinWidth(46);
        HBox linha = new HBox(8, numero, textos, total);
        linha.setAlignment(Pos.CENTER_LEFT);
        ToggleButton botao = new ToggleButton();
        botao.setGraphic(linha);
        linha.prefWidthProperty().bind(botao.widthProperty().subtract(26));
        botao.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        botao.setMaxWidth(Double.MAX_VALUE);
        botao.setMinWidth(0);
        botao.setPrefWidth(10);
        botao.setAccessibleText("Comanda " + c.numero() + ", " + descricao.getText());
        botao.getStyleClass().add("comanda");
        botao.setToggleGroup(escolhidas);
        botao.setSelected(atual != null && c.id() == atual.id());
        botao.setOnAction(e -> carregar(c.id()));
        return botao;
    }

    static String tempo(LocalDateTime abertura) {
        long minutos = Math.max(0, Duration.between(abertura, LocalDateTime.now()).toMinutes());
        if (minutos < 60)
            return "há " + minutos + " min";
        if (minutos < 24 * 60)
            return "há " + minutos / 60 + " h" + (minutos % 60 == 0 ? "" : " " + minutos % 60 + " min");
        return "desde " + Texto.data(abertura.toLocalDate());
    }

    private void montarCategorias() {
        ToggleButton tudo = new ToggleButton("Tudo");
        tudo.setSelected(true);
        categorias.getChildren().add(tudo);
        produtos.stream().map(Produto::categoria).distinct().forEach(c -> {
            ToggleButton botao = new ToggleButton(c.nome());
            botao.setUserData(c);
            categorias.getChildren().add(botao);
        });
        categorias.getChildren().forEach(b -> {
            ToggleButton botao = (ToggleButton) b;
            botao.setToggleGroup(filtro);
            botao.getStyleClass().add("categoria");
            botao.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_RELEASED, e -> {
                if (botao.isSelected())
                    e.consume(); // clicar na categoria marcada nao desmarca
            });
        });
    }

    /** Largura para as colunas ocuparem a linha inteira, sem sobra na direita. */
    private double larguraProduto() {
        double largura = cardapio.getWidth(), vao = cardapio.getHgap();
        int colunas = Math.max(1, (int) ((largura + vao) / (142 + vao)));
        return Math.max(142, Math.floor((largura - vao * (colunas - 1)) / colunas));
    }

    private void montarCardapio() {
        Object categoria = filtro.getSelectedToggle() == null ? null : filtro.getSelectedToggle().getUserData();
        cardapio.getChildren().clear();
        for (Produto p : produtos)
            if ((categoria == null || p.categoria().equals(categoria)) && Texto.contem(p.nome(), tfBusca.getText()))
                cardapio.getChildren().add(botaoProduto(p));
        if (cardapio.getChildren().isEmpty())
            cardapio.getChildren().add(new Label("Nada com esse nome no cardápio"));
    }

    private Button botaoProduto(Produto p) {
        Label nome = new Label(p.nome()), preco = new Label(Texto.dinheiro(p.preco()));
        nome.setWrapText(true);
        nome.getStyleClass().add("forte");
        VBox caixa = new VBox(nome, new Region(), preco);
        caixa.setPrefHeight(68);
        VBox.setVgrow(caixa.getChildren().get(1), Priority.ALWAYS);
        Button botao = new Button();
        botao.setGraphic(caixa);
        botao.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        botao.setAccessibleText("Lançar " + p.nome() + ", " + preco.getText());
        botao.getStyleClass().add("produto");
        botao.setOnAction(e -> lancar(p, 1));
        botao.prefWidthProperty().bind(Bindings.createDoubleBinding(this::larguraProduto, cardapio.widthProperty()));
        caixa.prefWidthProperty().bind(botao.prefWidthProperty().subtract(24));
        botao.disableProperty().bind(painel.visibleProperty().not());
        return botao;
    }

    private void lancar(Produto p, int quanto) {
        dal.lancar(atual.id(), p, quanto);
        carregar(atual.id());
    }

    private void mostrar() {
        painel.setVisible(atual != null);
        if (atual == null)
            return;
        lbNumero.setText("" + atual.numero());
        lbDescricao.setText(atual.descricao() == null ? "" : atual.descricao());
        lvItens.getItems().setAll(atual.itens());
        somar();
    }

    private void somar() {
        if (atual == null)
            return;
        BigDecimal total = atual.total(ckServico.isSelected());
        int pessoas = spPessoas.getValue();
        lbConsumo.setText("Consumo " + Texto.dinheiro(atual.consumo()));
        lbTotal.setText(Texto.dinheiro(total));
        lbPorPessoa.setText(pessoas == 1 ? "" : Texto.dinheiro(Comanda.porPessoa(total, pessoas)) + " cada");
        btFechar.setDisable(atual.itens().isEmpty());
    }

    @FXML
    void onAbrir() {
        String texto = tfNumero.getText().isEmpty() ? tfNumero.getPromptText() : tfNumero.getText();
        int numero = Integer.parseInt(texto);
        OptionalInt id = numero == 0 ? OptionalInt.empty() : dal.abrir(numero, tfDescricao.getText().isBlank() ? null : tfDescricao.getText().strip());
        lbErro.setText(id.isPresent() ? "" : numero == 0 ? "O número começa em 1" : "A comanda " + numero + " já está aberta");
        if (id.isEmpty()) {
            tfNumero.requestFocus();
            return;
        }
        tfNumero.clear();
        tfDescricao.clear();
        carregar(id.getAsInt());
    }

    @FXML
    void onFechar() {
        cbPagamento.pseudoClassStateChanged(Styles.STATE_DANGER, cbPagamento.getValue() == null);
        if (cbPagamento.getValue() == null) {
            cbPagamento.requestFocus();
            cbPagamento.show();
            return;
        }
        dal.fechar(atual, ckServico.isSelected(), cbPagamento.getValue());
        carregar(0);
    }

    @FXML
    void onCancelar() {
        if (atual.itens().isEmpty() || Aviso.confirmar("Cancelar a comanda " + atual.numero() + "?",
                "Ela tem " + Texto.dinheiro(atual.consumo()) + " em consumo e vai ser apagada sem cobrar.", "Cancelar comanda")) {
            dal.apagar(atual.id());
            carregar(0);
        }
    }

    private class CelulaItem extends ListCell<Comanda.Item> {
        private final Label nome = new Label(), valor = new Label(), quantidade = new Label();
        private final Button menos = new Button("−"), mais = new Button("+");
        private final HBox linha = new HBox(8, menos, quantidade, mais, nome, valor);

        CelulaItem() {
            nome.setMinWidth(0);
            nome.setPrefWidth(0);
            nome.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(nome, Priority.ALWAYS);
            valor.setMinWidth(Region.USE_PREF_SIZE);
            quantidade.setMinWidth(26);
            quantidade.setAlignment(Pos.CENTER);
            quantidade.getStyleClass().add("forte");
            linha.setAlignment(Pos.CENTER_LEFT);
            for (Button botao : new Button[]{menos, mais})
                botao.getStyleClass().add("quantidade");
            menos.setOnAction(e -> lancar(getItem().produto(), -1));
            mais.setOnAction(e -> lancar(getItem().produto(), 1));
        }

        @Override
        protected void updateItem(Comanda.Item item, boolean vazio) {
            super.updateItem(item, vazio);
            setGraphic(vazio ? null : linha);
            if (vazio)
                return;
            nome.setText(item.produto().nome());
            quantidade.setText("" + item.quantidade());
            valor.setText(Texto.dinheiro(item.valor()));
            menos.setAccessibleText("Tirar um " + item.produto());
            mais.setAccessibleText("Mais um " + item.produto());
        }
    }
}
