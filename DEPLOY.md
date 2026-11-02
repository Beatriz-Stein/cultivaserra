# Colocar o CultivaSerra na internet

O sistema tem três partes, e cada uma fica num serviço gratuito:

| Parte | Serviço | Para que serve |
|---|---|---|
| Banco de dados (MySQL) | [Aiven](https://aiven.io) | Guarda usuários, propriedades, análises e plantios |
| API (Java) | [Render](https://render.com) | Faz os cálculos e lê os laudos com a IA |
| Telas (React) | [Vercel](https://vercel.com) | É o endereço que as pessoas abrem no celular |

Faça na ordem abaixo: banco → API → telas. Leva cerca de 30 minutos.

---

## 1. Banco de dados no Aiven

1. Entre em <https://aiven.io> e crie a conta (dá para entrar com a conta do Google ou do GitHub).
2. Clique em **Create service** → **MySQL** → plano **Free** → escolha uma região → **Create service**.
3. Espere o status ficar **Running** (alguns minutos).
4. Na aba **Databases**, crie um banco com o nome exato **`cultivaserradb`**.
   (O nome precisa ser esse: uma das migrations usa esse nome.)
5. Na aba **Overview**, anote **Host**, **Port**, **User** e **Password**.
6. Monte o endereço do banco assim, trocando HOST e PORT:

   ```
   jdbc:mysql://HOST:PORT/cultivaserradb?sslMode=REQUIRED&serverTimezone=UTC
   ```

## 2. API no Render

1. Entre em <https://render.com> com a conta do **GitHub**.
2. Clique em **New** → **Blueprint** e escolha o repositório **cultivaserra**.
   O Render lê o arquivo `render.yaml` e já configura quase tudo.
3. Ele vai pedir quatro valores:
   - **DB_URL**: o endereço montado no passo 1.6
   - **DB_USERNAME**: o User do Aiven (normalmente `avnadmin`)
   - **DB_PASSWORD**: o Password do Aiven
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

## 4. Conta de demonstração (opcional)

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
