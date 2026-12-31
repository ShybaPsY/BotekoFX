package botekofx.db.util;

import java.util.Map;

public class SingletonDB {
    private static Conexao conexao;

    private SingletonDB() {
    }

    /**
     * Sem configurar nada, usa um banco em arquivo na pasta dados.
     * Para usar o PostgreSQL: BOTEKO_URL=jdbc:postgresql://localhost/boteko_db, BOTEKO_USUARIO e BOTEKO_SENHA.
     */
    public static void conectar() {
        Map<String, String> ambiente = System.getenv();
        conectar(ambiente.getOrDefault("BOTEKO_URL", "jdbc:h2:file:./dados/boteko"),
                ambiente.getOrDefault("BOTEKO_USUARIO", "sa"), ambiente.getOrDefault("BOTEKO_SENHA", ""));
    }

    public static void conectar(String url, String usuario, String senha) {
        conexao = new Conexao(url, usuario, senha);
        conexao.executarArquivo("esquema.sql");
        boolean vazio = conexao.consultar("select count(*) from tipo_pagamento", rs -> rs.getInt(1)).getFirst() == 0;
        if (vazio)
            conexao.transacao(() -> {
                conexao.executarArquivo("exemplo.sql");
                return null;
            });
    }

    public static Conexao getConexao() {
        return conexao;
    }

    public static void fechar() {
        if (conexao != null)
            conexao.close();
        conexao = null;
    }
}
