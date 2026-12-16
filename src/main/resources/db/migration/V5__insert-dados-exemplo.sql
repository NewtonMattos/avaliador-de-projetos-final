-- =============================================================
-- V5 - Dados de exemplo para a demonstracao (video / Postman)
-- =============================================================
insert into projetos (nome, descricao, ano, semestre) values
    ('Casa da Colina',   'Sistema de reservas para a pousada Casa da Colina',          2026, 2),
    ('Feira Digital SM', 'Marketplace para produtores da feira de Santa Maria',        2026, 2),
    ('UFSM Caronas',     'Aplicativo de caronas entre estudantes da UFSM',             2026, 1);

insert into alunos (nome, matricula, email, logradouro, numero, bairro, cep, cidade, uf, projeto_id) values
    ('Pietra Souza',   '2026001', 'pietra@ufsm.br',  'Av. Roraima', '1000', 'Camobi',  '97105-900', 'Santa Maria', 'RS', 1),
    ('Pierre Lima',    '2026002', 'pierre@ufsm.br',  'Rua Andradas', '45',  'Centro',  '97010-030', 'Santa Maria', 'RS', 1),
    ('Ana Costa',      '2026003', 'ana@ufsm.br',     'Rua Tuiuti',  '210',  'Centro',  '97015-660', 'Santa Maria', 'RS', 2),
    ('Bruno Martins',  '2026004', 'bruno@ufsm.br',   'Rua Venâncio Aires', '88', 'Centro', '97010-001', 'Santa Maria', 'RS', 3),
    ('Carla Rocha',    '2026005', 'carla@ufsm.br',   'Av. Medianeira', '1500', 'Medianeira', '97060-002', 'Santa Maria', 'RS', null);

-- avaliacoes ja feitas (avaliador 1 = admin, 2 = professor)
insert into avaliacoes (projeto_id, avaliador_id, nota_inovacao, nota_funcionalidade, nota_apresentacao, nota_documentacao, nota_final, comentario) values
    (1, 2, 9.00, 8.50, 9.50, 8.00, 8.75, 'Ótima apresentação; documentação pode melhorar.'),
    (1, 1, 8.00, 9.00, 8.00, 9.00, 8.50, 'Funcionalidades completas.'),
    (2, 2, 6.00, 7.00, 6.50, 6.00, 6.38, 'Ideia boa, mas o fluxo de pagamento está incompleto.');
