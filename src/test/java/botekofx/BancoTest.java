package botekofx;

import botekofx.db.dals.*;
import botekofx.db.entidades.*;
import botekofx.db.util.*;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

class BancoTest {
    ProdutoDAL produtos;
    ComandaDAL comandas;

    @BeforeEach
    void conectar() {
        // com BOTEKO_URL no ambiente os mesmos testes rodam no PostgreSQL
        if (System.getenv("BOTEKO_URL") == null)
            SingletonDB.conectar("jdbc:h2:mem:", "sa", "");
        else
            SingletonDB.conectar();
        produtos = new ProdutoDAL();
        comandas = new ComandaDAL();
    }

    @AfterEach
    void limpar() {
        for (String tabela : new String[]{"item", "comanda", "produto", "categoria", "tipo_pagamento"})
            SingletonDB.getConexao().manipular("drop table " + tabela);
        SingletonDB.fechar();
    }

    Comanda aberta(int id) {
        return comandas.abertas().stream().filter(c -> c.id() == id).findFirst().orElse(null);
    }

    Cadastro pix() {
        return CadastroDAL.PAGAMENTO.listar().getLast();
    }

    @Test
    void osDadosDeExemploFecham() {
        assertEquals(List.of(4, 7, 12), comandas.abertas().stream().map(Comanda::numero).toList());
        BigDecimal gravado = SingletonDB.getConexao().consultar("select com_valor from comanda where com_fechamento is not null", rs -> rs.getBigDecimal(1)).getFirst();
        LocalDate dia = LocalDateTime.now().minusHours(24).toLocalDate();
        assertEquals(gravado, comandas.fechadas(dia).getFirst().total(true));
    }

    @Test
    void naoAbreDuasComMesmoNumero() {
        assertEquals(OptionalInt.empty(), comandas.abrir(7, null));
        int id = comandas.abrir(8, "D'Ávila").orElseThrow();
        assertEquals("D'Ávila", aberta(id).descricao());
        assertEquals(BigDecimal.ZERO, aberta(id).consumo());
    }

    @Test
    void lancaSomaETira() {
        int id = comandas.abrir(1, null).orElseThrow();
        Produto a = produtos.listar().get(0), b = produtos.listar().get(1);
        comandas.lancar(id, a, 1);
        comandas.lancar(id, a, 1);
        comandas.lancar(id, b, 1);
        assertEquals(a.preco().multiply(BigDecimal.TWO).add(b.preco()), aberta(id).consumo());
        comandas.lancar(id, b, -1);
        comandas.lancar(id, b, -1);
        assertEquals(1, aberta(id).itens().size());
        assertEquals(2, aberta(id).itens().getFirst().quantidade());
    }

    @Test
    void precoNovoNaoMudaQuemJaPediu() {
        int id = comandas.abrir(1, null).orElseThrow();
        Produto p = produtos.listar().getFirst();
        comandas.lancar(id, p, 2);
        produtos.alterar(new Produto(p.id(), "Outro nome", new BigDecimal("99.00"), p.categoria()));
        assertEquals(p.preco().multiply(BigDecimal.TWO), aberta(id).consumo());
    }

    @Test
    void fechaEReabre() {
        int id = comandas.abrir(1, null).orElseThrow();
        Produto p = produtos.listar().getFirst();
        comandas.lancar(id, p, 3);
        comandas.fechar(aberta(id), true, pix());
        assertNull(aberta(id));
        Comanda fechada = comandas.fechadas(LocalDate.now()).getFirst();
        assertEquals(id, fechada.id());
        assertTrue(fechada.servico());
        assertEquals(pix(), fechada.pagamento());

        comandas.lancar(id, p, 5); // comanda fechada nao aceita mais nada
        assertEquals(3, comandas.fechadas(LocalDate.now()).getFirst().itens().getFirst().quantidade());

        int outra = comandas.abrir(1, null).orElseThrow();
        assertFalse(comandas.reabrir(fechada));
        comandas.apagar(outra);
        assertTrue(comandas.reabrir(fechada));
        assertEquals(3, aberta(id).itens().getFirst().quantidade());
        assertNull(aberta(id).pagamento());
        assertFalse(aberta(id).servico());
    }

    @Test
    void produtoPedidoSaiDoCardapioMasFicaNaComanda() {
        int id = comandas.abrir(1, null).orElseThrow();
        Produto p = produtos.listar().getFirst();
        comandas.lancar(id, p, 1);
        produtos.apagar(p);
        assertFalse(produtos.listar().contains(p));
        assertEquals(p, aberta(id).itens().getFirst().produto());
    }

    @Test
    void contaDividida() {
        assertEquals(new BigDecimal("33.34"), Comanda.porPessoa(new BigDecimal("100.00"), 3));
        assertEquals(new BigDecimal("25.00"), Comanda.porPessoa(new BigDecimal("100.00"), 4));
        Produto p = new Produto(1, "x", new BigDecimal("9.55"), pix());
        Comanda c = new Comanda(1, 1, null, LocalDateTime.now(), null, false, null, List.of(new Comanda.Item(p, 1, p.preco())));
        assertEquals(new BigDecimal("10.51"), c.total(true));
        assertEquals(new BigDecimal("9.55"), c.total(false));
    }

    @Test
    void cadastroEmUsoNaoSome() {
        Cadastro nova = CadastroDAL.CATEGORIA.gravar("Água");
        assertEquals(nova, CadastroDAL.CATEGORIA.listar().getFirst());
        assertTrue(assertThrows(ErroBanco.class, () -> CadastroDAL.CATEGORIA.gravar("Água")).repetido());
        CadastroDAL.CATEGORIA.apagar(nova);
        assertTrue(assertThrows(ErroBanco.class, () -> CadastroDAL.CATEGORIA.apagar(produtos.listar().getFirst().categoria())).emUso());
        assertTrue(assertThrows(ErroBanco.class, () -> CadastroDAL.PAGAMENTO.apagar(pix())).emUso());
    }
}
