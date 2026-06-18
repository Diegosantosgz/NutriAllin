create table if not exists public.copias_nutriallin (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    email text,
    nombre_usuario text,
    nombre_archivo text not null,
    contenido_base64 text not null,
    fecha_subida timestamp without time zone default now(),
    creado_en timestamp without time zone default now(),

    constraint copias_nutriallin_user_id_unico unique (user_id)
);

alter table public.copias_nutriallin
add column if not exists user_id uuid references auth.users(id) on delete cascade;

alter table public.copias_nutriallin
add column if not exists email text;

alter table public.copias_nutriallin
add column if not exists nombre_usuario text;

do $$
begin
    if exists (
        select 1
        from information_schema.columns
        where table_schema = 'public'
        and table_name = 'copias_nutriallin'
        and column_name = 'usuario'
    ) then
        alter table public.copias_nutriallin alter column usuario drop not null;
    end if;
end $$;

create unique index if not exists copias_nutriallin_user_id_unico_idx
on public.copias_nutriallin (user_id);

alter table public.copias_nutriallin
enable row level security;

grant usage on schema public to authenticated;
grant select, insert, update, delete on public.copias_nutriallin to authenticated;
grant usage, select on all sequences in schema public to authenticated;

drop policy if exists "Usuarios pueden leer su copia" on public.copias_nutriallin;
create policy "Usuarios pueden leer su copia"
on public.copias_nutriallin
for select
to authenticated
using ((select auth.uid()) = user_id);

drop policy if exists "Usuarios pueden crear su copia" on public.copias_nutriallin;
create policy "Usuarios pueden crear su copia"
on public.copias_nutriallin
for insert
to authenticated
with check ((select auth.uid()) = user_id);

drop policy if exists "Usuarios pueden actualizar su copia" on public.copias_nutriallin;
create policy "Usuarios pueden actualizar su copia"
on public.copias_nutriallin
for update
to authenticated
using ((select auth.uid()) = user_id)
with check ((select auth.uid()) = user_id);

drop policy if exists "Usuarios pueden borrar su copia" on public.copias_nutriallin;
create policy "Usuarios pueden borrar su copia"
on public.copias_nutriallin
for delete
to authenticated
using ((select auth.uid()) = user_id);
