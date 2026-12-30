-- V60 — Groupes S2 cohérents entre le planning, les listes et l'appel.
-- 1) À la première ouverture d'un appel S2 d'une classe, TOUS ses groupes S2 rejoignent leur liste (avant : seulement le
--    groupe ouvert, donc des étudiants d'un autre groupe restaient sur la feuille).
-- 2) Changer un étudiant de groupe (fiche, page Étudiants) met aussi à jour son groupe S2.
create or replace function public.v44_s2_start_slot(p_slot_id uuid)
 returns uuid language plpgsql security definer set search_path to '' as $function$
declare
  v_slot public.v33_s2_slots%rowtype; v_ses public.v33_s2_sessions%rowtype;
  v_teacher uuid; r record; v_name text; v_class uuid; v_module text; v_session uuid;
begin
  if auth.uid() is null or not private.mutation_allowed() then raise exception 'Connexion requise'; end if;
  select * into v_slot from public.v33_s2_slots where id = p_slot_id for update;
  if not found then raise exception 'Case du planning introuvable'; end if;
  select * into v_ses from public.v33_s2_sessions where id = v_slot.session_id;
  if v_slot.teacher_id is distinct from auth.uid() and not private.can_do(v_slot.space_id, 'attendance.any') then
    raise exception 'Cette case n''est pas attribuée à votre compte';
  end if;
  if v_slot.attendance_session_id is not null and exists (select 1 from public.sessions s where s.id = v_slot.attendance_session_id and s.deleted_at is null) then
    return v_slot.attendance_session_id;
  end if;
  v_teacher := coalesce(v_slot.teacher_id, auth.uid());
  v_name := v_ses.class_name || '-G' || v_slot.group_no;
  select c.id into v_class from public.classes c where c.name = v_name and c.space_id = v_slot.space_id and c.deleted_at is null limit 1;
  if v_class is null then
    select c.module into v_module from public.classes c where c.space_id = v_slot.space_id and c.deleted_at is null
      and (c.name = v_ses.class_name or c.name like v_ses.class_name || '-G%') limit 1;
    insert into public.classes(teacher_id, name, module, space_id, group_number, updated_by)
      values (v_teacher, v_name, coalesce(v_module, 'TP Physique S2'), v_slot.space_id, v_slot.group_no, auth.uid())
      returning id into v_class;
  end if;
  for r in select st.id, m.group_no, c.id as cls
      from public.v33_s2_group_members m
      join public.students st on st.id = m.student_id and st.deleted_at is null
      join public.classes c on c.space_id = m.space_id and c.name = m.class_name || '-G' || m.group_no and c.deleted_at is null
     where m.space_id = v_slot.space_id and m.class_name = v_ses.class_name and m.status = 'actif' and st.class_id is distinct from c.id
     order by st.id
  loop
    if v_slot.space_id = private.default_space() then
      perform pg_advisory_xact_lock(hashtextextended('v16-student-membership|'||r.id::text,0));
      if exists (select 1 from public.v16_student_group_memberships where student_id = r.id and effective_from = v_ses.session_date) then
        update public.v16_student_group_memberships set class_id = r.cls, group_no = r.group_no, active = true, changed_by = auth.uid(), updated_at = now()
         where student_id = r.id and effective_from = v_ses.session_date;
      else
        update public.v16_student_group_memberships set effective_to = v_ses.session_date, active = false, changed_by = auth.uid(), updated_at = now()
         where student_id = r.id and effective_from < v_ses.session_date and (effective_to is null or effective_to > v_ses.session_date);
        insert into public.v16_student_group_memberships(student_id, class_id, group_no, effective_from, effective_to, active, changed_by)
          values (r.id, r.cls, r.group_no, v_ses.session_date,
                  (select min(effective_from) from public.v16_student_group_memberships where student_id = r.id and effective_from > v_ses.session_date), true, auth.uid());
      end if;
    end if;
    update public.students set class_id = r.cls, updated_at = now(), updated_by = auth.uid() where id = r.id;
  end loop;
  select s.id into v_session from public.sessions s where s.class_id = v_class and s.session_date = v_ses.session_date and s.deleted_at is null limit 1;
  if v_session is null then
    insert into public.sessions(teacher_id, class_id, session_date, start_time, end_time, updated_by)
      values (v_teacher, v_class, v_ses.session_date, v_ses.start_time, v_ses.end_time, auth.uid())
      returning id into v_session;
  end if;
  update public.v33_s2_slots set attendance_session_id = v_session where id = v_slot.id;
  insert into public.v33_s2_audit(space_id, action, detail)
    values (v_slot.space_id, 'start_attendance', jsonb_build_object('slot', v_slot.id, 'session', v_session, 'class', v_name, 'date', v_ses.session_date));
  return v_session;
end $function$;

create or replace function private.v60_student_group_sync() returns trigger
language plpgsql security definer set search_path to '' as $f$
declare v_name text; v_space uuid; v_base text; v_group int;
begin
  if current_date < date '2026-12-12' then return null; end if;
  select c.name, c.space_id into v_name, v_space from public.classes c where c.id = new.class_id;
  v_base := substring(v_name from '^(.*)-G[0-9]+$'); v_group := substring(v_name from '-G([0-9]+)$')::int;
  if v_base is null or v_group not between 1 and 12 then return null; end if;
  if v_group > coalesce((private.v56_rotation(v_space, v_base)->>'groups')::int, 0) then return null; end if;
  update public.v33_s2_group_members m set class_name = v_base, group_no = v_group, updated_at = now(), updated_by = auth.uid()
   where m.student_id = new.id and m.space_id = v_space and (m.class_name, m.group_no) is distinct from (v_base, v_group);
  return null;
end $f$;
revoke all on function private.v60_student_group_sync() from public, anon, authenticated;
drop trigger if exists v60_student_group_sync on public.students;
create trigger v60_student_group_sync after update of class_id on public.students
  for each row when (old.class_id is distinct from new.class_id) execute function private.v60_student_group_sync();
