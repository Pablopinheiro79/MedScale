-- Se houver duplicatas, o PostgreSQL cancela a criação sem alterar os registros.
CREATE UNIQUE INDEX IF NOT EXISTS ux_medicos_crm
    ON public.medicos (upper(btrim(crm)));
