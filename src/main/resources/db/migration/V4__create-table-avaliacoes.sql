-- =============================================================
-- V4 - Avaliacoes dos projetos
-- Cada avaliador (professor/admin) da notas de 0 a 10 em quatro
-- criterios; a nota final e a media dos quatro, calculada pela API.
-- Um avaliador so pode avaliar o mesmo projeto uma vez.
-- =============================================================
create table avaliacoes (
    id                  bigserial    primary key,
    uuid                uuid         not null unique default gen_random_uuid(),
    projeto_id          bigint       not null,
    avaliador_id        bigint       not null,
    nota_inovacao       numeric(4,2) not null check (nota_inovacao       between 0 and 10),
    nota_funcionalidade numeric(4,2) not null check (nota_funcionalidade between 0 and 10),
    nota_apresentacao   numeric(4,2) not null check (nota_apresentacao   between 0 and 10),
    nota_documentacao   numeric(4,2) not null check (nota_documentacao   between 0 and 10),
    nota_final          numeric(4,2) not null check (nota_final          between 0 and 10),
    comentario          varchar(1000),
    data_avaliacao      timestamp    not null default now(),

    constraint fk_avaliacao_projeto   foreign key (projeto_id)   references projetos (id),
    constraint fk_avaliacao_avaliador foreign key (avaliador_id) references usuarios (id),
    constraint uk_avaliacao_projeto_avaliador unique (projeto_id, avaliador_id)
);

create index idx_avaliacoes_projeto_id   on avaliacoes (projeto_id);
create index idx_avaliacoes_avaliador_id on avaliacoes (avaliador_id);

comment on table avaliacoes is 'Notas dadas pelos avaliadores aos projetos';
