/* =============================================================================
   AUREVITA BRAIN — BACKUP / RESTORE (bônus disciplina de banco 5.3)
   Banco: aurevita_brain
   Como usar: descomente APENAS o bloco que for executar no SSMS.
   ============================================================================= */

USE master;
GO

/* -----------------------------------------------------------------------------
   1) BACKUP COMPLETO (.bak)
   Crie a pasta C:\SQLBackup\ antes de executar.
   ----------------------------------------------------------------------------- */
/*
BACKUP DATABASE aurevita_brain
TO DISK = N'C:\SQLBackup\aurevita_brain_FULL.bak'
WITH FORMAT, COMPRESSION, CHECKSUM, STATS = 10,
     NAME = N'aurevita_brain - Full Backup';
GO
*/

/* -----------------------------------------------------------------------------
   2) VERIFICAR INTEGRIDADE DO BACKUP
   ----------------------------------------------------------------------------- */
/*
RESTORE VERIFYONLY
FROM DISK = N'C:\SQLBackup\aurevita_brain_FULL.bak';
GO
*/

/* -----------------------------------------------------------------------------
   3) RESTORE — mesma máquina (pare a API Java antes)
   ----------------------------------------------------------------------------- */
/*
ALTER DATABASE aurevita_brain SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
GO

RESTORE DATABASE aurevita_brain
FROM DISK = N'C:\SQLBackup\aurevita_brain_FULL.bak'
WITH REPLACE, STATS = 10;
GO

ALTER DATABASE aurevita_brain SET MULTI_USER;
GO
*/

/* -----------------------------------------------------------------------------
   4) DEMONSTRAÇÃO (alterar → restore → conferir)
   ----------------------------------------------------------------------------- */
/*
USE aurevita_brain;
UPDATE products SET title = 'TESTE BACKUP' WHERE id = 1;
SELECT id, title FROM products WHERE id = 1;
-- execute backup (bloco 1), depois restore (bloco 3), depois:
SELECT id, title FROM products WHERE id = 1;
GO
*/
