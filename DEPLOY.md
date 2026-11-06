# Colocar o CultivaSerra na internet

O sistema tem três partes, e cada uma fica num serviço gratuito:

| Parte | Serviço | Para que serve |
|---|---|---|
| Banco de dados (PostgreSQL) | [Neon](https://neon.tech) | Guarda usuários, propriedades, análises e plantios |
| API (Java) | [Render](https://render.com) | Faz os cálculos e lê os laudos com a IA |
| Telas (React) | [Vercel](https://vercel.com) | É o endereço que as pessoas abrem no celular |

Faça na ordem abaixo: banco → API → telas. Leva cerca de 30 minutos.

---

## 1. Banco de dados no Neon

O Neon oferece PostgreSQL gratuito que não expira. (O PostgreSQL gratuito do Render é apagado depois
de 30 dias, por isso não usamos.)

1. Entre em <https://neon.tech> e crie a conta (dá para entrar com a conta do Google ou do GitHub).
2. Crie um projeto: nome **cultivaserra**, versão do PostgreSQL **16**, região **AWS US East (Ohio)**
   ou **US West (Oregon)**, que ficam perto do Render.
3. No painel do projeto, clique em **Connect**. Deixe **Connection pooling** **desligado**
   e copie a *connection string*. Ela tem este formato:

   ```
   postgresql://USUARIO:SENHA@HOST/neondb?sslmode=require&channel_binding=require
   ```

4. Separe as partes e monte o endereço do banco assim, trocando HOST:

   ```
   jdbc:postgresql://HOST/neondb?sslmode=require
   ```

   Exemplo: `jdbc:postgresql://ep-cool-sun-a1b2c3.us-east-2.aws.neon.tech/neondb?sslmode=require`

As tabelas e os dados iniciais são criados sozinhos pela API na primeira vez que ela sobe (Flyway).

## 2. API no Render

1. Entre em <https://render.com> com a conta do **GitHub**.
2. Clique em **New** → **Blueprint** e escolha o repositório **cultivaserra**.
   O Render lê o arquivo `render.yaml` e já configura quase tudo.
3. Ele vai pedir quatro valores:
   - **DB_URL**: o endereço montado no passo 1.4
   - **DB_USERNAME**: o USUARIO da connection string do Neon (normalmente `neondb_owner`)
   - **DB_PASSWORD**: a SENHA da connection string do Neon
   - **OPENAI_API_KEY**: uma chave **nova** da OpenAI (a antiga vazou e precisa ser revogada).
     No painel da OpenAI, defina também um limite de gasto mensal.
4. Clique em **Apply**. A primeira publicação demora uns 10 minutos.
5. Teste: abra `https://cultivaserra-api.onrender.com/actuator/health`. Deve aparecer `{"status":"UP"}`.

   Se o Render der outro endereço (por exemplo, `cultivaserra-api-x1y2.onrender.com`), troque o endereço
   no arquivo `cultivaserraapp/vercel.json`, faça commit e push.

## 3. Telas no Vercel

1. Entre em <https://vercel.com> com a conta do **GitHub**.
2. Clique em **Add New** → **Project** → importe o repositório **cultivaserra**.
3. Em **Root Directory**, escolha **`cultivaserraapp`**. O resto o Vercel detecta sozinho.
4. Clique em **Deploy**. Em 1 ou 2 minutos aparece o endereço do sistema, por exemplo
   `https://cultivaserra.vercel.app`. **Esse é o link para mandar às pessoas.**

## 4. E-mail do "Esqueci minha senha"

O link de troca de senha sai por e-mail pela **Brevo** (gratuita, 300 e-mails por dia). Ela envia por
HTTP, o que funciona mesmo em hospedagens que bloqueiam SMTP.

1. Crie uma conta em <https://www.brevo.com>.
2. Em **Senders, Domains & Dedicated IPs** → **Senders**, cadastre o e-mail que vai aparecer como remetente
   e confirme pelo link que a Brevo manda para ele.
3. Em **SMTP & API** → **API Keys**, gere uma chave.
4. No Render, em **Environment**, preencha:
   - **EMAIL_REMETENTE**: o e-mail confirmado no passo 2
   - **BREVO_API_KEY**: a chave do passo 3
   - **FRONTEND_URL**: já vem como `https://cultivaserra.vercel.app`; troque se o Vercel der outro endereço
5. Teste em "Esqueci minha senha" na tela de login.

Sem a Brevo, dá para usar SMTP (por exemplo, Gmail com "senha de app"): defina `SPRING_MAIL_HOST`,
`SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME` e `SPRING_MAIL_PASSWORD` no lugar da `BREVO_API_KEY`.
No computador (Docker), sem nenhum dos dois, o link aparece no log da API: `docker logs cultivaserra-api`.

## 5. Conta de demonstração (opcional)

Para criar o "Sítio Boa Vista" com talhões e análises no sistema publicado:

```
API_URL=https://cultivaserra-api.onrender.com/api node scripts/dados-demo.mjs
```

Login: `demo@cultivaserra.com` / `demo1234`.

---

## Depois de publicado

- **Atualizações:** a cada `git push` na branch `main`, o Render e o Vercel publicam a versão nova sozinhos.
- **A API "dorme":** no plano gratuito do Render, depois de 15 minutos sem uso, o primeiro acesso demora
  cerca de 1 minuto. Antes de um teste com usuários, abra o sistema uns minutos antes.
- **PDFs dos laudos:** os números lidos ficam salvos no banco, mas o arquivo PDF guardado na API é apagado
  quando o Render reinicia. Isso não afeta os resultados.
- **Custo da IA:** cada laudo lido gasta alguns centavos da conta da OpenAI.
