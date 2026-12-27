-- V58 — Maintien en éveil : une lecture quotidienne (GitHub Actions) empêche la mise en pause
-- du projet gratuit après une semaine sans activité (vacances). Ne lit et ne renvoie aucune donnée.
create or replace function public.keepalive() returns text
language sql stable security invoker set search_path to '' as $$ select 'ok ' || to_char(now(), 'YYYY-MM-DD') $$;
revoke all on function public.keepalive() from public;
grant execute on function public.keepalive() to anon, authenticated;
