package botekofx.db.dals;

import botekofx.db.entidades.Cadastro;
import botekofx.db.entidades.Comanda;
import botekofx.db.entidades.Produto;
import botekofx.db.util.Conexao;
import botekofx.db.util.SingletonDB;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class ComandaDAL {
    private final Conexao conexao = SingletonDB.getConexao();

    /** Vazio quando ja existe uma comanda aberta com esse numero. */
    public OptionalInt abrir(int numero, String descricao) {
        return conexao.transacao(() -> {
            if (numeroAberto(numero))
                return OptionalInt.empty();
            return OptionalInt.of(conexao.incluir("insert into comanda (com_numero, com_descr, com_abertura) values (?, ?, ?)",
                    numero, descricao, Timestamp.valueOf(LocalDateTime.now())));
        });
    }

    private boolean numeroAberto(int numero) {
        return !conexao.consultar("select 1 from comanda where com_numero = ? and com_fechamento is null", rs -> 1, numero).isEmpty();
    }

    /** Soma (ou tira) da quantidade. Quando chega a zero o item sai da comanda. */
    public void lancar(int comanda, Produto produto, int quanto) {
        conexao.transacao(() -> {
            if (conexao.consultar("select 1 from comanda where com_id = ? and com_fechamento is null", rs -> 1, comanda).isEmpty())
                return 0;
            List<Integer> atual = conexao.consultar("select it_quant from item where com_id = ? and prod_id = ?", rs -> rs.getInt(1), comanda, produto.id());
            int nova = (atual.isEmpty() ? 0 : atual.getFirst()) + quanto;
            if (nova <= 0)
                return conexao.manipular("delete from item where com_id = ? and prod_id = ?", comanda, produto.id());
            if (atual.isEmpty())
                return conexao.manipular("insert into item (com_id, prod_id, it_quant, it_preco) values (?, ?, ?, ?)", comanda, produto.id(), nova, produto.preco());
            return conexao.manipular("update item set it_quant = ? where com_id = ? and prod_id = ?", nova, comanda, produto.id());
        });
    }

    public void fechar(Comanda c, boolean servico, Cadastro pagamento) {
        conexao.manipular("update comanda set com_fechamento = ?, com_servico = ?, com_valor = ?, tpg_id = ? where com_id = ? and com_fechamento is null",
                Timestamp.valueOf(LocalDateTime.now()), servico, c.total(servico), pagamento.id(), c.id());
    }

    /** Falso quando o numero ja esta em uso por outra comanda aberta. */
    public boolean reabrir(Comanda c) {
        return conexao.transacao(() -> {
            if (numeroAberto(c.numero()))
                return false;
            conexao.manipular("update comanda set com_fechamento = null, com_servico = false, com_valor = null, tpg_id = null where com_id = ?", c.id());
            return true;
        });
    }

    public void apagar(int id) {
        conexao.manipular("delete from comanda where com_id = ?", id);
    }

    public List<Comanda> abertas() {
        return listar("where com_fechamento is null order by com_numero");
    }

    public List<Comanda> fechadas(LocalDate dia) {
        return listar("where com_fechamento >= ? and com_fechamento < ? order by com_fechamento desc",
                Timestamp.valueOf(dia.atStartOfDay()), Timestamp.valueOf(dia.plusDays(1).atStartOfDay()));
    }

    private List<Comanda> listar(String filtro, Object... parametros) {
        List<Comanda> comandas = conexao.consultar("select c.*, tpg_nome from comanda c left join tipo_pagamento t on t.tpg_id = c.tpg_id " + filtro,
                ComandaDAL::ler, parametros);
        if (comandas.isEmpty())
            return comandas;

        // busca os itens de todas de uma vez, em vez de uma consulta para cada comanda
        Map<Integer, Comanda> porId = new HashMap<>();
        comandas.forEach(c -> porId.put(c.id(), c));
        String marcas = String.join(",", Collections.nCopies(porId.size(), "?"));
        conexao.consultar("select com_id, it_quant, it_preco, " + ProdutoDAL.CAMPOS + " from " + ProdutoDAL.TABELAS
                        + " join item i on i.prod_id = p.prod_id where com_id in (" + marcas + ") order by lower(prod_nome), p.prod_id",
                rs -> porId.get(rs.getInt("com_id")).itens().add(new Comanda.Item(ProdutoDAL.ler(rs), rs.getInt("it_quant"), rs.getBigDecimal("it_preco"))),
                porId.keySet().toArray());
        return comandas;
    }

    private static Comanda ler(ResultSet rs) throws SQLException {
        Timestamp fechamento = rs.getTimestamp("com_fechamento");
        String pagamento = rs.getString("tpg_nome");
        return new Comanda(rs.getInt("com_id"), rs.getInt("com_numero"), rs.getString("com_descr"), rs.getTimestamp("com_abertura").toLocalDateTime(),
                fechamento == null ? null : fechamento.toLocalDateTime(), rs.getBoolean("com_servico"),
                pagamento == null ? null : new Cadastro(rs.getInt("tpg_id"), pagamento), new ArrayList<>());
    }
}
