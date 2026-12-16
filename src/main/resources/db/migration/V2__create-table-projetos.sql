-- =============================================================
-- V2 - Tabela de projetos + vinculo aluno -> projeto (Aula 02)
-- Um projeto tem varios alunos; cada aluno esta em no maximo um
-- projeto (relacionamento N:1 a partir de Aluno).
-- =============================================================
create table projetos (
    id        bigserial    primary key,
    uuid      uuid         not null unique default gen_random_uuid(),
    nome      varchar(100) not null,
    descricao varchar(1000) not null,
    ano       integer      not null check (ano between 2000 and 2100),
    semestre  integer      not null check (semestre in (1, 2))
);

alter table alunos add column projeto_id bigint;
alter table alunos
    add constraint fk_aluno_projeto foreign key (projeto_id) references projetos (id);

-- indice na FK: acelera "listar alunos do projeto"
create index idx_alunos_projeto_id on alunos (projeto_id);
create index idx_projetos_ano_semestre on projetos (ano, semestre);

comment on table projetos is 'Projetos acadêmicos que serão avaliados';
