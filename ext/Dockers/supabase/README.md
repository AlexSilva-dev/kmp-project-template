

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
---
Arquitetura de Serviços Supabase (Self-Hosted)

Este documento detalha os contêineres que compõem a stack Supabase, suas responsabilidades técnicas, interdependências e a viabilidade de remoção para um ambiente focado estritamente em Auth e Storage.
1. Serviços Essenciais (Núcleo)
    - Estes serviços formam a espinha dorsal e não devem ser removidos:
      - kong: Ponto único de entrada. Gerencia CORS e roteia requisições com base no path (/auth, /storage). Injeta headers de segurança entre os microsserviços. 
      - auth: Gerencia todo o ciclo de vida do usuário (sign-up, login, recovery, OAuth) e emissão de tokens JWT. 
      - rest: Embora seja uma API de dados, é crítico para o Storage. O serviço de Storage utiliza o rest internamente para validar se o usuário tem permissão (RLS) para acessar/gravar um arquivo. 
      - storage: O serviço alvo. Gerencia buckets, objetos e comunicação com o sistema de arquivos.
      - db: A fonte da verdade para dados de usuários, metadados de arquivos e configurações.

2. Serviços de Observabilidade (Remoção Segura)
   - Estes serviços consomem alta quantidade de memória e I/O de disco para ingestão de logs. 
     - Remover: analytics (Logflare) e vector. 
     - Impacto: A aba "Logs" no Dashboard ficará vazia. 
     - Alternativa: Utilize docker logs -f [container_id] para monitoramento.

3. Serviços de Funcionalidade Extra (Remoção Segura)
   - Serviços que adicionam features não utilizadas no escopo Auth+Storage. 
     - Remover: realtime (Sincronização via Websocket) e functions (Edge Functions). 
     - Impacto: Perda de subscrições em tempo real e execução de código serverless.

4. Serviços de Infraestrutura Opcionais
   - supavisor: Pooler de conexões. Pode ser removido em ambientes de baixa escala onde o controle de conexões é feito pela aplicação. 
     - studio & meta: Interface gráfica. Podem ser removidos para um ambiente "Headless" (apenas API). Mantenha se precisar de administração visual.

* A dependência do Studio com Analytics pode ser removida editando o depends_on no docker-compose.