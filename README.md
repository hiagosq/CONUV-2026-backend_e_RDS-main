# CONUV-2026 — Salgadaria

Repositório para armazenamento de projetos da Unidade Curricular Computação em Nuvem.

## O que o sistema faz
Cadastra **itens** (ingredientes), monta **receitas** (tabela Compõe) e calcula o custo de cada **salgado**:

- `item.preco_unitario` = preço da embalagem ÷ quantidade da embalagem
- `receita.custo_total` = soma de (quantidade usada × preço unitário)
- `salgado.custo_unitario` = custo total da receita ÷ rendimento
- `salgado.preco_venda` = custo unitário × (1 + margem de lucro ÷ 100)

## Testar no PC (sem AWS)
No VS Code: aba **Run and Debug** → "Salgadaria (teste local com H2)" → Play.
Abra http://localhost:8080

## Rodar na AWS (EC2 + RDS)
Siga o passo a passo da disciplina. Na EC2, edite `src/main/resources/application.properties`
(url, usuário e senha do RDS), depois:

    mvn clean package -DskipTests
    java -jar target/crud_produtos-0.0.1-SNAPSHOT.jar

Libere a porta 8080 no grupo de segurança "API" e abra `http://IP-PUBLICO-DA-EC2:8080`.
