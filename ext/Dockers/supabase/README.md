

## Essencial:

### Roles and Entitlements
Este código é um script PL/pgSQL (Procedural Language/PostgreSQL) projetado para automatizar a atribuição de uma função ("role") e entitlements padrão aos usuários assim que eles são criados no banco de dados.

``` sql
-- 1. Cria a função que será executada
create or replace function public.handle_new_user_roles()
returns trigger
language plpgsql
security definer -- Permite que a função rode com permissões de superusuário
set search_path = public -- Boas práticas de segurança
as $$
begin
-- Atualiza o usuário recém-criado
update auth.users
set raw_app_meta_data =
-- Pega o metadado atual (ou cria um vazio se for nulo) e adiciona/sobrescreve a chave 'roles'
coalesce(new.raw_app_meta_data, '{}'::jsonb) || '{"roles": ["USER"], "entitlements": ["HAS_FEATURE_BASIC"]}'::jsonb
where id = new.id;

return new;
end;
$$;

-- 2. Cria o gatilho (Trigger) na tabela auth.users
-- Se o trigger já existir, remova-o antes
drop trigger if exists on_auth_user_created_roles on auth.users;

create trigger on_auth_user_created_roles
after insert on auth.users
for each row execute procedure public.handle_new_user_roles();

```