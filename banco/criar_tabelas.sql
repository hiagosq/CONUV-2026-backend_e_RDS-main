-- =====================================================================
-- OPCIONAL. O sistema já cria estas tabelas sozinho ao iniciar
-- (spring.jpa.hibernate.ddl-auto=update). Use este script só se quiser
-- criar/olhar as tabelas manualmente no MySQL Workbench.
-- Estrutura baseada no diagrama: Itens, Receita, Compõe e Salgado.
-- =====================================================================

CREATE TABLE IF NOT EXISTS itens (
  id_item              INT AUTO_INCREMENT PRIMARY KEY,
  nome_item            VARCHAR(120)   NOT NULL,
  unidade_medida       VARCHAR(10)    NOT NULL,            -- g, ml ou un
  quantidade_embalagem DECIMAL(12,3)  NOT NULL,
  preco_embalagem      DECIMAL(10,2)  NOT NULL,
  preco_unitario       DECIMAL(14,6)  NOT NULL DEFAULT 0   -- = preco_embalagem / quantidade_embalagem
);

CREATE TABLE IF NOT EXISTS receita (
  id_receita   INT AUTO_INCREMENT PRIMARY KEY,
  nome_receita VARCHAR(120)  NOT NULL,
  rendimento   INT           NOT NULL,                     -- quantos salgados a receita rende
  custo_total  DECIMAL(12,2) NOT NULL DEFAULT 0            -- = soma(quantidade_usada x preco_unitario)
);

CREATE TABLE IF NOT EXISTS compoe (
  id_item         INT           NOT NULL,
  id_receita      INT           NOT NULL,
  quantidade_usada DECIMAL(14,3) NOT NULL,
  PRIMARY KEY (id_item, id_receita),
  FOREIGN KEY (id_item)    REFERENCES itens(id_item),
  FOREIGN KEY (id_receita) REFERENCES receita(id_receita)
);

CREATE TABLE IF NOT EXISTS salgado (
  id_salgado     INT AUTO_INCREMENT PRIMARY KEY,
  nome_salgado   VARCHAR(120)  NOT NULL,
  margem_lucro   DECIMAL(8,2)  NOT NULL,                   -- em %
  custo_unitario DECIMAL(12,4) NOT NULL DEFAULT 0,         -- = custo_total / rendimento
  preco_venda    DECIMAL(10,2) NOT NULL DEFAULT 0,         -- = custo_unitario x (1 + margem_lucro/100)
  id_receita     INT           NOT NULL,
  FOREIGN KEY (id_receita) REFERENCES receita(id_receita)
);

-- ---------------------------------------------------------------------
-- DADOS DE EXEMPLO (opcional) - coxinha com receita de 30 unidades
-- ---------------------------------------------------------------------
-- INSERT INTO itens (nome_item, unidade_medida, quantidade_embalagem, preco_embalagem, preco_unitario) VALUES
--  ('Farinha de trigo','g', 5000, 22.00, 0.004400),
--  ('Frango desfiado', 'g', 1000, 28.00, 0.028000),
--  ('Óleo',            'ml', 900,  7.50, 0.008333),
--  ('Ovo',             'un',  30, 18.00, 0.600000),
--  ('Leite',           'ml',1000,  5.50, 0.005500);
-- INSERT INTO receita (nome_receita, rendimento, custo_total) VALUES ('Massa de coxinha', 30, 35.75);
-- INSERT INTO compoe (id_item, id_receita, quantidade_usada) VALUES
--  (1,1,1000),(2,1,800),(3,1,600),(4,1,2),(5,1,500);
-- INSERT INTO salgado (nome_salgado, margem_lucro, custo_unitario, preco_venda, id_receita)
--  VALUES ('Coxinha', 100, 1.1917, 2.38, 1);

-- =====================================================================
-- OPCIONAL: colunas de LUZ, ÁGUA e FUNCIONÁRIO na tabela receita.
-- O sistema já adiciona estas colunas sozinho ao iniciar (ddl-auto=update).
-- Rode isto só se você gerencia as tabelas à mão no MySQL Workbench.
-- =====================================================================
-- ALTER TABLE receita
--   ADD COLUMN tempo_receita_min        DECIMAL(10,2),
--   ADD COLUMN tempo_preparo_min        DECIMAL(10,2),
--   ADD COLUMN potencia_aparelho_w      DECIMAL(10,2),
--   ADD COLUMN tempo_uso_aparelho_min   DECIMAL(10,2),
--   ADD COLUMN tarifa_kwh               DECIMAL(10,4),
--   ADD COLUMN quantidade_agua_litros   DECIMAL(12,3),
--   ADD COLUMN tempo_limpeza_min        DECIMAL(10,2),
--   ADD COLUMN tarifa_agua_m3           DECIMAL(10,4),
--   ADD COLUMN valor_hora_mao_de_obra   DECIMAL(10,2);
