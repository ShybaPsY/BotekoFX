package botekofx.db.entidades;

/** Categoria e forma de pagamento sao so um nome. */
public record Cadastro(int id, String nome) {
    @Override
    public String toString() {
        return nome;
    }
}
