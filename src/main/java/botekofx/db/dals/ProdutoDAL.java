package botekofx.db.dals;

import botekofx.db.entidades.Cadastro;
import botekofx.db.entidades.Produto;
import botekofx.db.util.Conexao;
import botekofx.db.util.SingletonDB;
import botekofx.util.Texto;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

public class ProdutoDAL {
    static final String CAMPOS = "p.prod_id, prod_nome, prod_preco, c.cat_id, cat_nome";
    static final String TABELAS = "produto p join categoria c on c.cat_id = p.cat_id";

    private final Conexao conexao = SingletonDB.getConexao();

    static Produto ler(ResultSet rs) throws SQLException {
        return new Produto(rs.getInt("prod_id"), rs.getString("prod_nome"), rs.getBigDecimal("prod_preco"),
                new Cadastro(rs.getInt("cat_id"), rs.getString("cat_nome")));
    }

    public List<Produto> listar() {
        List<Produto> lista = conexao.consultar("select " + CAMPOS + " from " + TABELAS + " where prod_ativo", ProdutoDAL::ler);
        lista.sort(Comparator.comparing((Produto p) -> p.categoria().nome(), Texto.ORDEM).thenComparing(Produto::nome, Texto.ORDEM));
        return lista;
    }

    public int gravar(Produto p) {
        return conexao.incluir("insert into produto (prod_nome, prod_preco, cat_id) values (?, ?, ?)", p.nome(), p.preco(), p.categoria().id());
    }

    public void alterar(Produto p) {
        conexao.manipular("update produto set prod_nome = ?, prod_preco = ?, cat_id = ? where prod_id = ?",
                p.nome(), p.preco(), p.categoria().id(), p.id());
    }

    /** Produto que ja foi pedido so sai do cardapio, porque as comandas antigas ainda apontam para ele. */
    public void apagar(Produto p) {
        conexao.transacao(() -> {
            boolean pedido = !conexao.consultar("select 1 from item where prod_id = ? limit 1", rs -> 1, p.id()).isEmpty();
            return conexao.manipular(pedido ? "update produto set prod_ativo = false where prod_id = ?"
                    : "delete from produto where prod_id = ?", p.id());
        });
    }
}
