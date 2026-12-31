insert into categoria (cat_nome) values ('Cervejas'), ('Doses'), ('Porções'), ('Sem álcool');
insert into tipo_pagamento (tpg_nome) values ('Pix'), ('Dinheiro'), ('Cartão de débito'), ('Cartão de crédito');
insert into produto (prod_nome, prod_preco, cat_id) values
    ('Pilsen 600 ml', 13.00, 1), ('Chope claro', 9.50, 1), ('Chope escuro', 11.00, 1), ('Long neck', 10.00, 1),
    ('Cachaça da casa', 7.00, 2), ('Caipirinha', 18.00, 2), ('Conhaque', 9.00, 2),
    ('Batata frita', 28.00, 3), ('Calabresa acebolada', 36.00, 3), ('Torresmo', 25.00, 3), ('Bolinho de bacalhau', 42.00, 3), ('Mandioca frita', 24.00, 3),
    ('Refrigerante lata', 6.50, 4), ('Água com gás', 5.00, 4), ('Suco de laranja', 10.00, 4);
insert into comanda (com_numero, com_descr, com_abertura, com_fechamento, com_servico, com_valor, tpg_id) values
    (4, 'Aniversário da Lu', current_timestamp - interval '2' hour, null, false, null, null),
    (7, 'Balcão', current_timestamp - interval '40' minute, null, false, null, null),
    (12, 'Mesa da calçada', current_timestamp - interval '15' minute, null, false, null, null),
    (3, 'Turma do futebol', current_timestamp - interval '26' hour, current_timestamp - interval '24' hour, true, 158.40, 1);
insert into item (com_id, prod_id, it_quant, it_preco) values
    (1, 1, 6, 13.00), (1, 9, 1, 36.00), (1, 11, 1, 42.00), (1, 13, 3, 6.50),
    (2, 2, 2, 9.50), (2, 5, 1, 7.00),
    (3, 6, 2, 18.00), (3, 8, 1, 28.00),
    (4, 1, 8, 13.00), (4, 8, 1, 28.00), (4, 5, 1, 7.00), (4, 14, 1, 5.00);
