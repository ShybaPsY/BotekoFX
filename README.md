# BotekoFX

Controle de comandas para um bar. As comandas abertas, o cardápio e a conta ficam na mesma tela: escolhe a comanda, toca no produto e ele já entra na conta.

![Comandas abertas](imagens/comandas.png)

![Caixa do dia](imagens/caixa.png)

## Rodar

Precisa do Java 21:

```
./mvnw javafx:run
```

O banco fica num arquivo em `dados/` e já vem com um cardápio e comandas de exemplo.

Para usar o PostgreSQL, crie um banco vazio e informe as variáveis antes de rodar. As tabelas são criadas sozinhas.

```
BOTEKO_URL=jdbc:postgresql://localhost/boteko_db BOTEKO_USUARIO=postgres BOTEKO_SENHA=... ./mvnw javafx:run
```

Os testes rodam com `./mvnw test`.

## O que tem

- **Comandas:** abrir por número, com mesa ou nome, lançar e tirar itens, 10% do garçom, dividir a conta e fechar com a forma de pagamento.
- **Caixa:** o que entrou no dia, separado por forma de pagamento, com opção de reabrir uma comanda fechada por engano.
- **Cardápio e cadastros:** produtos, categorias e formas de pagamento.

O preço fica guardado em cada item. Se o cardápio mudar, quem já pediu paga o valor antigo. Na conta dividida, o valor de cada um é arredondado para cima, para a soma nunca faltar.

## Atalhos

`F2` comandas, `F3` caixa, `F4` cardápio, `F5` cadastros.

## Organização

| Pasta | Conteúdo |
|---|---|
| `db/util` | conexão, transação e criação das tabelas |
| `db/dals` | comandos de cada tabela |
| `db/entidades` | comanda, produto e cadastros |
| `util` | textos, máscaras e avisos |

Feito com JavaFX 21 e H2 ou PostgreSQL. Começou como trabalho da faculdade e foi refeito do zero.
