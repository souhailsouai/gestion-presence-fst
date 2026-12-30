-- V60b — Un étudiant ajouté dans un groupe pendant le S2 entre aussi dans les groupes S2 (planning, PDF, appel).
create or replace function private.v60_student_group_sync() returns trigger
language plpgsql security definer set search_path to '' as $f$
declare v_name text; v_space uuid; v_base text; v_group int;
begin
  if current_date < date '2026-12-12' or new.deleted_at is not null then return null; end if;
  select c.name, c.space_id into v_name, v_space from public.classes c where c.id = new.class_id;
  v_base := substring(v_name from '^(.*)-G[0-9]+$'); v_group := substring(v_name from '-G([0-9]+)$')::int;
  if v_base is null or v_group not between 1 and 12 then return null; end if;
  if v_group > coalesce((private.v56_rotation(v_space, v_base)->>'groups')::int, 0) then return null; end if;
  -- Groupes S2 pas encore préparés pour cette classe : la préparation s'en chargera.
  if not exists (select 1 from public.v33_s2_group_members m where m.space_id = v_space and m.class_name = v_base) then return null; end if;
  insert into public.v33_s2_group_members(student_id, class_name, group_no, status, space_id, updated_by)
    values (new.id, v_base, v_group, 'actif', v_space, auth.uid())
  on conflict (student_id) do update set class_name = excluded.class_name, group_no = excluded.group_no, updated_at = now(), updated_by = excluded.updated_by
    where public.v33_s2_group_members.space_id = excluded.space_id
      and (public.v33_s2_group_members.class_name, public.v33_s2_group_members.group_no) is distinct from (excluded.class_name, excluded.group_no);
  return null;
end $f$;
drop trigger if exists v60_student_group_insert on public.students;
create trigger v60_student_group_insert after insert on public.students
  for each row execute function private.v60_student_group_sync();
