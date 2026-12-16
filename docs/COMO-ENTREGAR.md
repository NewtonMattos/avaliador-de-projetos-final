# Como publicar no GitHub e entregar

## 1. Testar antes de publicar

```bash
docker compose down -v          # apaga o banco antigo do Avaliador (se houver)
docker compose up -d --build
docker compose logs -f api      # espere "Started AvaliadorDeProjetosApplication"
```

Depois rode a coleção do Postman inteira (Run). Todos os testes devem passar.

> **Importante:** esta versão tem migrations novas (V1 a V5). Um banco criado pelas versões antigas do
> projeto vai dar erro de checksum do Flyway. Por isso o banco agora se chama `avaliador_projetos`
> e, no Docker, o volume também é novo (`dados-avaliador`). Se der erro de Flyway, rode `docker compose down -v`.

## 2. Criar o repositório público

1. Em github.com, clique em **New repository**.
2. Nome: `avaliador-de-projetos`. Marque **Public**. **Não** marque "Add a README" (o projeto já tem um).
3. Clique em **Create repository**.

## 3. Enviar o código (PowerShell, na pasta do projeto)

```bash
git init
git add .
git commit -m "API Avaliador de Projetos - entrega final Web II"
git branch -M main
git remote add origin https://github.com/NewtonMattos/avaliador-de-projetos.git
git push -u origin main
```

Confira no navegador se apareceram as pastas `src`, `postman`, `docs` e o `README.md`.

## 4. Vídeo

Siga o `ROTEIRO-DO-VIDEO.md`. Suba no Google Drive (ou YouTube como "Não listado") e deixe o link
com acesso para **qualquer pessoa com o link**. Cole o link do vídeo no topo do `README.md` e faça:

```bash
git add README.md
git commit -m "Link do vídeo"
git push
```

## 5. Enviar no Moodle (até 07/12, 12:00)

No campo da tarefa, envie os dois links:

```
Vídeo: <link do vídeo>
GitHub: https://github.com/NewtonMattos/avaliador-de-projetos
Coleção Postman: está no repositório, em postman/Avaliador-de-Projetos.postman_collection.json
```
