package botekofx;

import botekofx.db.dals.ComandaDAL;
import botekofx.db.entidades.Comanda;
import botekofx.util.Aviso;
import botekofx.util.Tabela;
import botekofx.util.Texto;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** O que entrou no dia escolhido, separado por forma de pagamento. */
public class CaixaController {
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private DatePicker dtDia;
    @FXML
    private HBox totais;
    @FXML
    private TableView<Comanda> tabela;
    @FXML
    private TableColumn<Comanda, String> coNumero, coDescricao, coHora, coItens, coPagamento, coTotal;
    @FXML
    private Button btReabrir;

    private final ComandaDAL dal = new ComandaDAL();

    @FXML
    void initialize() {
        Tabela.coluna(coNumero, c -> "" + c.numero());
        Tabela.coluna(coDescricao, c -> c.descricao() == null ? "" : c.descricao());
        Tabela.coluna(coHora, c -> c.fechamento().format(HORA));
        Tabela.coluna(coItens, c -> String.join(", ", c.itens().stream().map(i -> i.quantidade() + " " + i.produto()).toList()));
        Tabela.coluna(coPagamento, c -> c.pagamento().nome());
        Tabela.coluna(coTotal, c -> Texto.dinheiro(c.total(c.servico())));
        tabela.setPlaceholder(new Label("Nenhuma comanda fechada nesse dia"));
        btReabrir.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
        dtDia.valueProperty().addListener((obs, antes, dia) -> carregar());
        dtDia.setValue(LocalDate.now());
    }

    private void carregar() {
        List<Comanda> comandas = dal.fechadas(dtDia.getValue());
        tabela.getItems().setAll(comandas);
        totais.getChildren().clear();
        BigDecimal tudo = BigDecimal.ZERO;
        Map<String, BigDecimal> porPagamento = new TreeMap<>(Texto.ORDEM);
        for (Comanda c : comandas) {
            BigDecimal total = c.total(c.servico());
            tudo = tudo.add(total);
            porPagamento.merge(c.pagamento().nome(), total, BigDecimal::add);
        }
        totais.getChildren().add(total("Total do dia", tudo, "total"));
        porPagamento.forEach((nome, valor) -> totais.getChildren().add(total(nome, valor, "subtitulo")));
    }

    private VBox total(String nome, BigDecimal valor, String estilo) {
        Label numero = new Label(Texto.dinheiro(valor));
        numero.getStyleClass().add(estilo);
        VBox caixa = new VBox(new Label(nome), numero);
        caixa.setAlignment(javafx.geometry.Pos.BOTTOM_LEFT);
        return caixa;
    }

    @FXML
    void onReabrir() {
        Comanda c = tabela.getSelectionModel().getSelectedItem();
        if (!Aviso.confirmar("Reabrir a comanda " + c.numero() + "?", "Ela sai do caixa e volta para as comandas abertas.", "Reabrir"))
            return;
        if (!dal.reabrir(c))
            Aviso.mostrar("Não deu para reabrir", "Já existe outra comanda " + c.numero() + " aberta. Feche ela primeiro.");
        carregar();
    }
}
