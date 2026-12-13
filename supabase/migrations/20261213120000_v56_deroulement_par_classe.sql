-- V56 — Déroulement des TP réglable par l'administrateur de chaque espace, classe par classe.
--   * Manipulations : jusqu'à 20 (M1…M20), chacune peut appartenir à une série
--     (ex. « Mécanique des fluides », « Électromagnétisme »).
--   * Classe : nombre de groupes (1–12), nombre de séances par étudiant, modèle de déroulement,
--     date de la première séance, et grille modifiable case par case (séance × groupe → manipulation).
--   * Modèles : « rotation » (comme avant), « alternance » (les séries alternent à chaque séance),
--     « blocs » (toutes les manipulations d'une série, puis la série suivante).
-- Sans réglage nouveau, le planning calculé est identique à celui d'avant (vérifié sur tous les espaces).
-- Aucune donnée existante n'est modifiée ; sauvegarde des deux tables touchées par les nouvelles colonnes.

create table if not exists backup_20261122_enseignants_s1.v33_s2_class_slots_v56 as table public.v33_s2_class_slots;
create table if not exists backup_20261122_enseignants_s1.v33_s2_manipulations_v56 as table public.v33_s2_manipulations;

alter table public.v33_s2_manipulations drop constraint if exists v33_s2_manipulations_code_check;
alter table public.v33_s2_manipulations add constraint v33_s2_manipulations_code_check check (code ~ '^M([1-9]|1[0-9]|20)$');
alter table public.v33_s2_manipulations add column if not exists series text check (series is null or length(series) <= 60);
comment on column public.v33_s2_manipulations.series is 'Série de la manipulation (ex. Mécanique des fluides). Utilisée par les modèles « alternance » et « blocs ».';

alter table public.v33_s2_settings drop constraint if exists v33_s2_settings_manip_count_check;
alter table public.v33_s2_settings add constraint v33_s2_settings_manip_count_check check (manip_count between 1 and 20);

alter table public.v33_s2_class_slots drop constraint if exists v33_s2_class_slots_group_count_check;
alter table public.v33_s2_class_slots add constraint v33_s2_class_slots_group_count_check check (group_count is null or group_count between 1 and 12);
alter table public.v33_s2_class_slots
  add column if not exists session_count smallint check (session_count is null or session_count between 1 and 30),
  add column if not exists rotation text not null default 'rotation' check (rotation in ('rotation', 'alternance', 'blocs')),
  add column if not exists first_date date,
  add column if not exists grid jsonb not null default '{}'::jsonb check (jsonb_typeof(grid) = 'object');
comment on column public.v33_s2_class_slots.session_count is 'Séances par étudiant. NULL = autant que de manipulations (comme avant).';
comment on column public.v33_s2_class_slots.rotation is 'Modèle de déroulement : rotation, alternance (séries alternées à chaque séance) ou blocs (série par série).';
comment on column public.v33_s2_class_slots.first_date is 'Première séance possible de la classe. NULL = début du S2 de l''espace.';
comment on column public.v33_s2_class_slots.grid is 'Cases modifiées à la main : {"séance": {"groupe": "Mx"}}.';

-- Ordre naturel d'un code M1…M20.
create or replace function private.v56_manip_no(p_code text) returns int
language sql immutable set search_path to '' as $f$ select nullif(substring(p_code from 2), '')::int $f$;

-- Grille de déroulement d'une classe : {groups, sessions, model, series, auto, grid, warnings}.
-- grid[séance][groupe] = code de manipulation (après les cases modifiées à la main).
create or replace function private.v56_rotation(p_space uuid, p_class text)
returns jsonb language plpgsql stable security definer set search_path to '' as $f$
declare
  cs record; v_gc int; v_mc int; g_count int; n int; k_legacy int; model text;
  codes text[]; sers text[]; series text[]; s_codes jsonb := '{}'::jsonb; ns int; cohort int; per int;
  t int; g int; c int; p int; s int; j int; m int; step int; blk int; code text;
  auto jsonb := '[]'::jsonb; grid jsonb := '[]'::jsonb; row_a jsonb; row_g jsonb; warn jsonb := '[]'::jsonb; ov text;
begin
  select * into cs from public.v33_s2_class_slots x where x.space_id = p_space and x.class_name = p_class;
  if not found then return null; end if;
  select group_count, manip_count into v_gc, v_mc from public.v33_s2_settings where space_id = p_space;
  v_gc := coalesce(v_gc, 5); v_mc := coalesce(v_mc, 5);
  select coalesce(array_agg(m.code order by private.v56_manip_no(m.code)), '{}'),
         coalesce(array_agg(coalesce(nullif(btrim(m.series), ''), '') order by private.v56_manip_no(m.code)), '{}')
    into codes, sers from public.v33_s2_manipulations m where m.space_id = p_space and m.active;
  model := coalesce(cs.rotation, 'rotation');
  g_count := coalesce(cs.group_count, v_gc);
  k_legacy := coalesce(cs.group_count, v_mc);

  if model = 'rotation' or array_length(codes, 1) is null then
    -- Comme avant : M1…Mk (k = groupes de la classe, sinon manipulations de l'espace), décalage d'une case par séance.
    n := coalesce(cs.session_count, k_legacy);
    if cs.session_count is null then
      codes := array(select 'M' || i from generate_series(1, k_legacy) i);
    elsif array_length(codes, 1) is null then
      codes := array(select 'M' || i from generate_series(1, n) i);
    elsif array_length(codes, 1) > n then
      codes := codes[1:n];
    end if;
    m := array_length(codes, 1);
    for t in 0..n - 1 loop
      row_a := '[]'::jsonb;
      for g in 1..g_count loop row_a := row_a || to_jsonb(codes[((g - 1) + t) % m + 1]); end loop;
      auto := auto || jsonb_build_array(row_a);
    end loop;
    if g_count > m then warn := warn || to_jsonb(p_class || ' : plus de groupes (' || g_count || ') que de manipulations (' || m || ') — deux groupes auront la même manipulation.'); end if;
    series := array[''];
  else
    select array_agg(x.ser order by x.first) into series from
      (select sers[i] ser, min(i) first from generate_subscripts(sers, 1) i group by sers[i]) x;
    ns := array_length(series, 1);
    for s in 1..ns loop
      s_codes := s_codes || jsonb_build_object(s::text, (select jsonb_agg(codes[i] order by i) from generate_subscripts(codes, 1) i where sers[i] = series[s]));
    end loop;
    n := coalesce(cs.session_count, array_length(codes, 1));
    per := greatest(ceil(g_count::numeric / ns)::int, 1);          -- groupes par série à chaque séance
    blk := (select max(jsonb_array_length(v)) from jsonb_each(s_codes) e(k, v));
    if g_count % ns <> 0 then warn := warn || to_jsonb(p_class || ' : ' || g_count || ' groupes ne se partagent pas également entre ' || ns || ' séries.'); end if;
    for t in 0..n - 1 loop
      row_a := '[]'::jsonb;
      for g in 1..g_count loop
        c := least((g - 1) / per, ns - 1); p := (g - 1) % per;
        if model = 'alternance' then s := (c + t) % ns; j := t / ns;
        else s := (c + t / blk) % ns; j := t % blk; end if;
        m := jsonb_array_length(s_codes->(s + 1)::text);
        step := greatest(m / per, 1);
        row_a := row_a || (s_codes->(s + 1)::text->((p * step + j) % m));
      end loop;
      auto := auto || jsonb_build_array(row_a);
    end loop;
    if exists (select 1 from jsonb_each(s_codes) e(k, v) where jsonb_array_length(v) < per) then
      warn := warn || to_jsonb(p_class || ' : une série a moins de manipulations que de groupes à la fois.');
    end if;
  end if;

  -- Cases modifiées à la main.
  for t in 0..n - 1 loop
    row_a := auto->t; row_g := '[]'::jsonb;
    for g in 1..g_count loop
      ov := cs.grid->(t + 1)::text->>g::text;
      row_g := row_g || to_jsonb(coalesce(nullif(ov, ''), row_a->>(g - 1)));
    end loop;
    grid := grid || jsonb_build_array(row_g);
  end loop;
  return jsonb_build_object('class', p_class, 'groups', g_count, 'sessions', n, 'model', model,
    'series', to_jsonb(series), 'auto', auto, 'grid', grid, 'warnings', warn);
end $f$;

-- Lecture pour le site et l'application (aperçu de la grille).
create or replace function public.v56_s2_rotations(p_space uuid)
returns jsonb language plpgsql stable security definer set search_path to '' as $f$
begin
  if not private.can_read_space(p_space) then raise exception 'Espace non autorisé'; end if;
  return coalesce((select jsonb_object_agg(cs.class_name, private.v56_rotation(p_space, cs.class_name))
                   from public.v33_s2_class_slots cs where cs.space_id = p_space), '{}'::jsonb);
end $f$;
revoke all on function public.v56_s2_rotations(uuid) from public, anon;
grant execute on function public.v56_s2_rotations(uuid) to authenticated;
revoke all on function private.v56_rotation(uuid, text), private.v56_manip_no(text) from public, anon;

-- Planning automatique : séances et manipulations d'après la grille de chaque classe ;
-- une classe ne commence pas avant sa première séance.
create or replace function public.v37_s2_compute_plan(p_from date, p_space uuid default '00000000-0000-4000-8000-000000000001'::uuid)
 returns jsonb
 language plpgsql
 stable security definer
 set search_path to ''
as $function$
declare
  v_sd date; v_start date; v_from date; v_end date; v_ed date;
  pk record; cls text[]; n int; v_weekday int; v_mode text;
  done jsonb; need jsonb; firsts jsonb; rot jsonb := '{}'::jsonb; taken date[]; last_cls text; turn int; d date; pick int; i int; c text; occ int;
  sessions jsonb := '[]'::jsonb; warnings jsonb := '[]'::jsonb; slots jsonb; g int; v_code text; v_teacher uuid; v_room text;
  all_done boolean; r jsonb;
begin
  if not private.can_read_space(p_space) then raise exception 'Espace non autorisé'; end if;
  select start_date, end_date into v_sd, v_ed from public.v33_s2_settings where space_id = p_space;
  v_start := greatest(coalesce(v_sd, date '2027-01-11'), date '2027-01-11');
  v_from := greatest(coalesce(p_from, v_start), v_start);
  v_end := coalesce(v_ed, v_start + 210);
  for pk in
    select pair_key, array_agg(class_name order by pair_order, class_name) as names,
           min(weekday) as wd, max(weekday) as wd2, (array_agg(mode order by pair_order, class_name))[1] as mode
    from public.v33_s2_class_slots where active and space_id = p_space group by pair_key order by pair_key
  loop
    cls := pk.names; n := array_length(cls, 1); v_weekday := pk.wd; v_mode := coalesce(pk.mode, 'alternance');
    if pk.wd <> pk.wd2 then warnings := warnings || to_jsonb('Paire « ' || pk.pair_key || ' » : les classes n''ont pas le même jour.'); end if;
    done := '{}'::jsonb; need := '{}'::jsonb; firsts := '{}'::jsonb;
    foreach c in array cls loop
      r := private.v56_rotation(p_space, c);
      rot := rot || jsonb_build_object(c, r);
      warnings := warnings || coalesce(r->'warnings', '[]'::jsonb);
      done := done || jsonb_build_object(c, (select count(*) from public.v33_s2_sessions s where s.space_id = p_space and s.class_name = c and (s.locked or s.session_date < v_from)));
      need := need || jsonb_build_object(c, jsonb_build_array((r->>'groups')::int, (r->>'sessions')::int));
      firsts := firsts || jsonb_build_object(c, (select coalesce(cs.first_date, date '2000-01-01') from public.v33_s2_class_slots cs where cs.space_id = p_space and cs.class_name = c));
    end loop;
    select coalesce(array_agg(s.session_date), '{}') into taken from public.v33_s2_sessions s
      where s.space_id = p_space and s.class_name = any(cls) and (s.locked or s.session_date < v_from);
    select s.class_name into last_cls from public.v33_s2_sessions s
      where s.space_id = p_space and s.class_name = any(cls) and (s.locked or s.session_date < v_from) and s.session_date < v_from
      order by s.session_date desc, s.class_name desc limit 1;
    turn := case when last_cls is null then 0 else array_position(cls, last_cls) % n end;
    d := v_from; while extract(isodow from d)::int <> v_weekday loop d := d + 1; end loop;
    while d <= v_end loop
      all_done := true;
      foreach c in array cls loop if (done->>c)::int < (need->c->>1)::int then all_done := false; end if; end loop;
      exit when all_done;
      if not exists (select 1 from public.v33_s2_excluded_dates x where x.space_id = p_space and x.validated and d between x.starts_on and x.ends_on)
         and not (d = any(taken)) then
        pick := null;
        if v_mode = 'bloc' then
          for i in 1..n loop
            if (done->>cls[i])::int < (need->cls[i]->>1)::int and d >= (firsts->>cls[i])::date then pick := i; exit; end if;
          end loop;
        else
          for i in 0..n-1 loop
            if (done->>cls[((turn + i) % n) + 1])::int < (need->cls[((turn + i) % n) + 1]->>1)::int
               and d >= (firsts->>cls[((turn + i) % n) + 1])::date then
              pick := ((turn + i) % n) + 1; turn := (turn + i + 1) % n; exit;
            end if;
          end loop;
        end if;
        if pick is not null then
          occ := (done->>cls[pick])::int + 1; done := done || jsonb_build_object(cls[pick], occ);
          slots := '[]'::jsonb;
          for g in 1..(need->cls[pick]->>0)::int loop
            v_code := rot->cls[pick]->'grid'->(occ - 1)->>(g - 1);
            v_teacher := null; v_room := null;
            select s.teacher_id, s.room into v_teacher, v_room from public.v33_s2_stations s
              where s.space_id = p_space and s.manipulation_code = v_code and s.weekday = v_weekday;
            if coalesce(v_room, '') = '' then select m.room into v_room from public.v33_s2_manipulations m where m.space_id = p_space and m.code = v_code; end if;
            slots := slots || jsonb_build_object('group_no', g, 'manipulation_code', v_code, 'teacher_id', v_teacher, 'room', coalesce(v_room, ''));
          end loop;
          sessions := sessions || jsonb_build_object(
            'class_name', cls[pick], 'session_date', d,
            'start_time', (select to_char(cs.start_time, 'HH24:MI') from public.v33_s2_class_slots cs where cs.space_id = p_space and cs.class_name = cls[pick]),
            'end_time', (select to_char(cs.end_time, 'HH24:MI') from public.v33_s2_class_slots cs where cs.space_id = p_space and cs.class_name = cls[pick]),
            'occurrence', occ, 'slots', slots);
        end if;
      end if;
      d := d + 7;
    end loop;
    foreach c in array cls loop
      if (done->>c)::int < (need->c->>1)::int then
        warnings := warnings || to_jsonb(c || ' : seulement ' || (done->>c) || ' séance(s) sur ' || (need->c->>1) || ' avant le ' || to_char(v_end, 'DD/MM/YYYY') || '.');
      end if;
    end loop;
  end loop;
  return jsonb_build_object('from', v_from, 'sessions',
    coalesce((select jsonb_agg(e order by e->>'session_date', e->>'class_name') from jsonb_array_elements(sessions) e), '[]'::jsonb),
    'warnings', warnings);
end $function$;
