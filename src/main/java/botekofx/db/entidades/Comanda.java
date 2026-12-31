package botekofx.db.entidades;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

public record Comanda(int id, int numero, String descricao, LocalDateTime abertura, LocalDateTime fechamento,
                      boolean servico, Cadastro pagamento, List<Item> itens) {
    private static final BigDecimal DEZ_POR_CENTO = new BigDecimal("0.10");

    /** O preco fica guardado no item: mudar o cardapio nao muda quem ja pediu. */
    public record Item(Produto produto, int quantidade, BigDecimal preco) {
        public BigDecimal valor() {
            return preco.multiply(BigDecimal.valueOf(quantidade));
        }
    }

    public BigDecimal consumo() {
        return itens.stream().map(Item::valor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal total(boolean comServico) {
        BigDecimal consumo = consumo();
        return comServico ? consumo.add(consumo.multiply(DEZ_POR_CENTO).setScale(2, RoundingMode.HALF_UP)) : consumo;
    }

    /** Quanto cada um paga, arredondado para cima para a soma nunca faltar. */
    public static BigDecimal porPessoa(BigDecimal total, int pessoas) {
        return total.divide(BigDecimal.valueOf(pessoas), 2, RoundingMode.CEILING);
    }
}
