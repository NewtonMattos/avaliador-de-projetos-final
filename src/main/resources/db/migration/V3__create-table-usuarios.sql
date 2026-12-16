-- =============================================================
-- V3 - Usuarios da API (Aula 03 - Spring Security + JWT)
-- As senhas ficam criptografadas com BCrypt.
-- Perfis: ROLE_ADMIN, ROLE_PROFESSOR (avaliador) e ROLE_ALUNO.
-- =============================================================
create table usuarios (
    id        bigserial    primary key,
    nome      varchar(100) not null,
    login     varchar(100) not null unique,
    senha     varchar(100) not null,
    permissao varchar(20)  not null
        check (permissao in ('ROLE_ADMIN', 'ROLE_PROFESSOR', 'ROLE_ALUNO'))
);

-- Usuarios iniciais (senha de todos: 123456).
-- Sem o admin nao daria para fazer o primeiro login, porque o
-- cadastro de usuarios tambem exige token de ADMIN.
insert into usuarios (nome, login, senha, permissao) values
    ('Administrador',   'admin@teste',     '$2a$10$Hk6up9mnAvGOWsm1S8x2RepeLbmXbj5jnEXevrUVBvw2pCHKPSHAG', 'ROLE_ADMIN'),
    ('Prof. Avaliador', 'professor@teste', '$2a$10$uDOYU38PgkExaDYbWEqupehU8xBZoDBzyTdI9o4S6oj2Bh/scPiOu', 'ROLE_PROFESSOR'),
    ('Aluno Exemplo',   'aluno@teste',     '$2a$10$a.Qx21ouWvhAAcFYgbhZ3eLvdnwIhEFE1ydVQ8hUZMEzc1sU/2bgG', 'ROLE_ALUNO');
