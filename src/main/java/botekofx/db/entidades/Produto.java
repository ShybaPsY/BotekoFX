package botekofx.db.entidades;

import java.math.BigDecimal;

public record Produto(int id, String nome, BigDecimal preco, Cadastro categoria) {
    @Override
    public String toString() {
        return nome;
    }
}
