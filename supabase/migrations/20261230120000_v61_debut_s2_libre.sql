-- V61 — Date de début du S2 libre, et planning recalculé tout seul.
-- 1) Le S2 peut commencer à toute date après le S1 (dès le 12/12/2026) ; avant : jamais avant le 11/01/2027.
-- 2) Changer le début, la fin, la première séance d'une classe, son jour, etc. recalcule le planning (sauvegarde faite avant).
-- 3) Une séance dont l'appel est ouvert est conservée comme une séance verrouillée ; une séance placée avant le nouveau début est retirée.
alter table public.v33_s2_settings drop constraint if exists v33_s2_settings_start_date_check;
alter table public.v33_s2_settings add constraint v33_s2_settings_start_date_check check (start_date >= date '2026-12-12');
alter table public.v33_s2_sessions drop constraint if exists v33_s2_sessions_session_date_check;
alter table public.v33_s2_sessions add constraint v33_s2_sessions_session_date_check check (session_date >= date '2026-12-12');

create or replace function private.v61_session_kept(p_id uuid, p_locked boolean) returns boolean
language sql stable security definer set search_path to '' as $f$
  select coalesce(p_locked, false) or exists (select 1 from public.v33_s2_slots x where x.session_id = p_id and x.attendance_session_id is not null)
$f$;
revoke all on function private.v61_session_kept(uuid, boolean) from public, anon, authenticated;

do $do$
declare d text; n text;
begin
  -- Calcul : la date choisie n'est plus ramenée au 11/01 ; les séances d'avant le début ne comptent plus.
  d := pg_get_functiondef('public.v37_s2_compute_plan(date,uuid)'::regprocedure);
  n := replace(d, $a$greatest(coalesce(v_sd, date '2027-01-11'), date '2027-01-11')$a$, $a$coalesce(v_sd, date '2027-01-11')$a$);
  if n = d then raise exception 'V61 : début non trouvé'; end if; d := n;
  n := replace(d, '(s.locked or s.session_date < v_from)', '(private.v61_session_kept(s.id, s.locked) or (s.session_date < v_from and s.session_date >= v_start))');
  if n = d then raise exception 'V61 : séances conservées non trouvées'; end if;
  execute n;

  d := pg_get_functiondef('public.v33_s2_replace_plan(date,jsonb,text,uuid)'::regprocedure);
  n := replace(d, $a$if p_from is null or p_from < '2027-01-11' then p_from := '2027-01-11'; end if;$a$,
    $a$p_from := coalesce(p_from, (select st.start_date from public.v33_s2_settings st where st.space_id = p_space), date '2027-01-11');$a$);
  if n = d then raise exception 'V61 : replace_plan (date)'; end if; d := n;
  n := replace(d, 'where space_id = p_space and session_date >= p_from and not locked;',
    'where space_id = p_space and not private.v61_session_kept(id, locked)
     and (session_date >= p_from or session_date < (select st.start_date from public.v33_s2_settings st where st.space_id = p_space));');
  if n = d then raise exception 'V61 : replace_plan (suppression)'; end if;
  execute n;

  d := pg_get_functiondef('public.v37_s2_auto_replan(date,text,boolean,uuid)'::regprocedure);
  n := replace(d, $a$greatest(coalesce(p_from, date '2027-01-11'), current_date, date '2027-01-11')$a$,
    $a$greatest(coalesce(p_from, date '2027-01-11'), current_date, (select st.start_date from public.v33_s2_settings st where st.space_id = p_space))$a$);
  if n = d then raise exception 'V61 : auto_replan'; end if;
  execute n;
end $do$;

-- Recalcul lancé par la base : le site et l'application se comportent pareil.
create or replace function private.v61_replan(p_space uuid, p_reason text) returns void
language plpgsql security definer set search_path to '' as $f$
declare v_from date;
begin
  if not exists (select 1 from public.v33_s2_sessions where space_id = p_space) then return; end if;
  select start_date into v_from from public.v33_s2_settings where space_id = p_space;
  perform public.v37_s2_auto_replan(v_from, p_reason, false, p_space);
exception when others then
  insert into public.v33_s2_audit(space_id, action, detail) values (p_space, 'auto_replan_error', jsonb_build_object('from', v_from, 'error', sqlerrm));
end $f$;
create or replace function private.v61_settings_changed() returns trigger
language plpgsql security definer set search_path to '' as $f$
begin
  if (old.start_date, old.end_date, old.group_count, old.manip_count) is distinct from (new.start_date, new.end_date, new.group_count, new.manip_count)
     or exists (select 1 from public.v33_s2_sessions s where s.space_id = new.space_id and s.session_date < new.start_date and not private.v61_session_kept(s.id, s.locked)) then
    perform private.v61_replan(new.space_id, 'début ou paramètres du S2 modifiés');
  end if;
  return null;
end $f$;
create or replace function private.v61_slots_changed() returns trigger
language plpgsql security definer set search_path to '' as $f$
declare r record;
begin
  for r in select distinct n.space_id from new_rows n join old_rows o on o.space_id = n.space_id and o.class_name = n.class_name
            left join public.v33_s2_settings st on st.space_id = n.space_id
            where (n.first_date, n.weekday, n.active, n.pair_key, n.pair_order, n.mode, coalesce(n.group_count, st.group_count), n.session_count, coalesce(n.rotation, 'rotation'))
              is distinct from (o.first_date, o.weekday, o.active, o.pair_key, o.pair_order, o.mode, coalesce(o.group_count, st.group_count), o.session_count, coalesce(o.rotation, 'rotation'))
  loop perform private.v61_replan(r.space_id, 'créneaux modifiés'); end loop;
  return null;
end $f$;
revoke all on function private.v61_replan(uuid, text), private.v61_settings_changed(), private.v61_slots_changed() from public, anon, authenticated;
drop trigger if exists v61_settings_changed on public.v33_s2_settings;
create trigger v61_settings_changed after update on public.v33_s2_settings for each row execute function private.v61_settings_changed();
drop trigger if exists v61_slots_changed on public.v33_s2_class_slots;
create trigger v61_slots_changed after update on public.v33_s2_class_slots referencing old table as old_rows new table as new_rows for each statement execute function private.v61_slots_changed();
