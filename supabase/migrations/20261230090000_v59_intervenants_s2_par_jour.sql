-- V59 — Intervenants du S2 par jour, même quand leur manipulation n'est pas encore donnée.
create table if not exists public.v33_s2_day_teachers (
  space_id uuid not null references public.spaces(id) on delete cascade,
  weekday integer not null check (weekday between 1 and 6),
  teacher_id uuid not null references public.profiles(id) on delete cascade,
  updated_at timestamptz not null default now(),
  primary key (space_id, weekday, teacher_id)
);
comment on table public.v33_s2_day_teachers is 'Intervenants du S2 par jour et par espace. La manipulation (facultative) est dans v33_s2_stations.';
create index if not exists v33_s2_day_teachers_teacher_idx on public.v33_s2_day_teachers(teacher_id);
alter table public.v33_s2_day_teachers enable row level security;
revoke all on public.v33_s2_day_teachers from anon, public;
revoke truncate, references, trigger on public.v33_s2_day_teachers from authenticated;
grant select, insert, update, delete on public.v33_s2_day_teachers to authenticated;
drop policy if exists v33_s2_day_teachers_read on public.v33_s2_day_teachers;
create policy v33_s2_day_teachers_read on public.v33_s2_day_teachers for select to authenticated using (private.can_view_space(space_id));
drop policy if exists v33_s2_day_teachers_insert on public.v33_s2_day_teachers;
create policy v33_s2_day_teachers_insert on public.v33_s2_day_teachers for insert to authenticated with check (private.can_do_any(space_id, '{planning.stations}'::text[]));
drop policy if exists v33_s2_day_teachers_update on public.v33_s2_day_teachers;
create policy v33_s2_day_teachers_update on public.v33_s2_day_teachers for update to authenticated using (private.can_do_any(space_id, '{planning.stations}'::text[])) with check (private.can_do_any(space_id, '{planning.stations}'::text[]));
drop policy if exists v33_s2_day_teachers_delete on public.v33_s2_day_teachers;
create policy v33_s2_day_teachers_delete on public.v33_s2_day_teachers for delete to authenticated using (private.can_do_any(space_id, '{planning.stations}'::text[]));

-- Un enseignant qui reçoit une manipulation un jour donné est aussi intervenant de ce jour ;
-- un intervenant retiré d'un jour n'y garde pas de manipulation.
create or replace function private.v59_station_to_day() returns trigger
language plpgsql security definer set search_path to '' as $f$
begin
  if new.teacher_id is not null then
    insert into public.v33_s2_day_teachers(space_id, weekday, teacher_id) values (new.space_id, new.weekday, new.teacher_id) on conflict do nothing;
  end if;
  return null;
end $f$;
create or replace function private.v59_day_to_station() returns trigger
language plpgsql security definer set search_path to '' as $f$
begin
  update public.v33_s2_stations set teacher_id = null, updated_at = now()
   where space_id = old.space_id and weekday = old.weekday and teacher_id = old.teacher_id;
  return null;
end $f$;
revoke all on function private.v59_station_to_day(), private.v59_day_to_station() from public, anon, authenticated;
drop trigger if exists v59_station_to_day on public.v33_s2_stations;
create trigger v59_station_to_day after insert or update of teacher_id on public.v33_s2_stations for each row execute function private.v59_station_to_day();
drop trigger if exists v59_day_to_station on public.v33_s2_day_teachers;
create trigger v59_day_to_station after delete on public.v33_s2_day_teachers for each row execute function private.v59_day_to_station();
