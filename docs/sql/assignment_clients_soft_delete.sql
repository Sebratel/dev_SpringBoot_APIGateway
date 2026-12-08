-- =====================================================================================================
-- assignment_clients: soft delete (colunas deleted_at e deleted_by)
-- Banco: DB_Massives (MySQL/MariaDB do app Splitters, o mesmo de massiva_history)
--
-- O gateway nao executa mais DELETE nos bancos. "Remover afetados do protocolo" passa a preencher
-- deleted_at/deleted_by; a linha continua na tabela. O gateway filtra `deleted_at IS NULL` em todas as
-- consultas (entidade com @SQLRestriction + filtro explicito nas queries nativas).
--
-- ATENCAO - OUTROS LEITORES: a presenca de uma linha nesta tabela e o gatilho do aviso ao cliente, e
-- Matrix/Native e o app Splitters leem a tabela direto. Esses consumidores PRECISAM passar a filtrar
-- `deleted_at IS NULL` ANTES de o gateway novo entrar em producao; senao um cliente "removido" continua
-- sendo avisado. Alternativa que protege todos de uma vez: renomear a tabela e expor uma VIEW
-- assignment_clients com `WHERE deleted_at IS NULL` (decidir com o time do Splitters).
--
-- ORDEM DE DEPLOY: aplicar este SQL ANTES de subir o gateway (a entidade mapeia as colunas novas).
-- O gateway antigo ignora as colunas, mas continua usando DELETE fisico: pode rodar ate o novo subir.
-- NAO foi aplicado em nenhum ambiente. Testar primeiro em staging.
-- =====================================================================================================

-- 1) Conferir antes (esperado: nenhuma linha). Se ja existir, NAO rodar o ALTER.
SELECT COLUMN_NAME
  FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'assignment_clients'
   AND COLUMN_NAME IN ('deleted_at', 'deleted_by');

-- 2) Colunas de soft delete (aditivo; linhas existentes ficam com deleted_at NULL = ativas)
ALTER TABLE assignment_clients
  ADD COLUMN deleted_at DATETIME     NULL,
  ADD COLUMN deleted_by VARCHAR(255) NULL;

-- 3) Indice: as consultas passam a filtrar por protocolo + deleted_at
CREATE INDEX idx_assignment_clients_protocol_deleted ON assignment_clients (protocol_id, deleted_at);

-- 4) Conferir depois
SELECT COUNT(*) AS ativas FROM assignment_clients WHERE deleted_at IS NULL;   -- = total de antes
SHOW INDEX FROM assignment_clients;

-- =====================================================================================================
-- ROLLBACK (volte o gateway antes; linhas soft-deletadas voltariam a "existir" ao reverter - se for
-- reverter, apague-as antes com: DELETE FROM assignment_clients WHERE deleted_at IS NOT NULL;)
-- DROP INDEX idx_assignment_clients_protocol_deleted ON assignment_clients;
-- ALTER TABLE assignment_clients DROP COLUMN deleted_by, DROP COLUMN deleted_at;
-- =====================================================================================================
