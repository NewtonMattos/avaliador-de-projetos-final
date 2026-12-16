-- =============================================================
-- V1 - Tabela de alunos (Aula 01)
-- O endereco e um @Embeddable dentro de Aluno, por isso fica
-- na mesma tabela. O uuid e o identificador publico; o id
-- sequencial e a chave primaria interna.
-- =============================================================
create table alunos (
    id          bigserial    primary key,
    uuid        uuid         not null unique default gen_random_uuid(),
    nome        varchar(100) not null,
    matricula   varchar(20)  not null unique,
    email       varchar(100) not null unique,

    -- endereco (embutido)
    logradouro  varchar(100),
    numero      varchar(20),
    complemento varchar(100),
    bairro      varchar(100),
    cep         varchar(9),
    cidade      varchar(100),
    uf          varchar(2)
);

comment on table alunos is 'Alunos que participam dos projetos';
