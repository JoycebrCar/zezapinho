# 🚀 Zezapinho - WhatsApp Chatbot

Chatbot inteligente para WhatsApp usando a API oficial do WhatsApp Business.

## 📋 Pré-requisitos

- Java 17+
- Maven 3.8+
- Conta no Meta/Facebook com acesso à API do WhatsApp Business
- Número de telefone comercial do WhatsApp
- Token de acesso da API

## 🛠️ Instalação

### 1. Clonar o repositório

```bash
git clone https://github.com/JoycebrCar/zezapinho.git
cd zezapinho
```

### 2. Configurar variáveis de ambiente

Copie o arquivo `.env.example` para `.env`:

```bash
cp .env.example .env
```

Preencha as variáveis com seus dados:

```env
WHATSAPP_PHONE_NUMBER_ID=seu_phone_number_id
WHATSAPP_BUSINESS_ACCOUNT_ID=seu_business_account_id
WHATSAPP_API_TOKEN=seu_token_api
WHATSAPP_WEBHOOK_VERIFY_TOKEN=seu_webhook_verify_token
```

### 3. Compilar o projeto

```bash
mvn clean install
```

### 4. Executar a aplicação

```bash
mvn spring-boot:run
```

Ou:

```bash
java -jar target/whatsapp-chatbot-1.0.0.jar
```

A aplicação estará disponível em: `http://localhost:8080`

## 🔧 Configuração do Webhook

1. Acesse o [Meta App Dashboard](https://developers.facebook.com/apps)
2. Vá para **Configurações** > **Webhooks**
3. Configure:
   - **URL do Callback:** `https://seu-dominio.com/webhook`
   - **Token de Verificação:** O mesmo valor de `WHATSAPP_WEBHOOK_VERIFY_TOKEN`
4. Inscreva-se nos eventos:
   - `messages`
   - `message_status`

## 📨 Endpoints

### GET /health
Verifica o status da aplicação

**Response:**
```json
{
  "status": "UP",
  "application": "Zezapinho",
  "version": "1.0.0",
  "timestamp": "2024-01-15T10:30:00"
}
```

### GET /webhook
Validação do webhook pelo WhatsApp

**Query Parameters:**
- `hub.mode` - Modo (subscribe)
- `hub.challenge` - Challenge token
- `hub.verify_token` - Token de verificação

### POST /webhook
Recebe mensagens do WhatsApp

**Request Body:**
```json
{
  "object": "whatsapp_business_account",
  "entry": [
    {
      "id": "xxx",
      "changes": [
        {
          "value": {
            "messaging_product": "whatsapp",
            "messages": [
              {
                "from": "5585987654321",
                "id": "xxx",
                "text": {
                  "body": "Olá!"
                },
                "timestamp": "1234567890"
              }
            ],
            "phone_number_id": "xxx"
          },
          "field": "messages"
        }
      ]
    }
  ]
}
```

## 💬 Respostas Automáticas

O chatbot reconhece as seguintes palavras-chave:

| Palavra-chave | Resposta |
|---|---|
| oi, olá | Saudação de boas-vindas |
| ajuda | Exibe opções disponíveis |
| suporte | Transfere para atendente |
| obrigado | Agradecimento |
| Outras | Repete a mensagem e sugere AJUDA |

## 🔌 Hospedagem na Nuvem

### Render (Recomendado - Gratuito)

1. Faça push no GitHub
2. Acesse [render.com](https://render.com)
3. Crie novo Web Service
4. Conecte seu repositório GitHub
5. Configure:
   - **Build:** `mvn clean install`
   - **Start:** `java -jar target/whatsapp-chatbot-1.0.0.jar`
6. Adicione variáveis de ambiente na seção **Environment**

### Heroku (Pago)

```bash
heroku login
heroku create seu-app-name
git push heroku main
heroku config:set WHATSAPP_PHONE_NUMBER_ID=xxx
# Repita para todas as variáveis
```

### AWS (Pago)

Use Elastic Beanstalk ou EC2 com Spring Boot.

## 📝 Personalizar Respostas

Edite o método `generateAutoResponse()` em `src/main/java/com/zezapinho/service/WhatsAppService.java`:

```java
private String generateAutoResponse(String receivedMessage) {
    String lowerMessage = receivedMessage.toLowerCase().trim();
    
    if (lowerMessage.contains("sua-palavra-chave")) {
        return "Sua resposta aqui";
    }
    // ... mais respostas
}
```

## 🐛 Troubleshooting

### Webhook não valida
- Verifique se o token está correto em `.env`
- Certifique-se de que a URL é acessível publicamente
- Verifique os logs: `tail -f logs/application.log`

### Mensagens não chegam
- Confirme que o `PHONE_NUMBER_ID` está correto
- Verifique se o token da API está válido
- Teste manualmente com:
  ```bash
  curl -X POST https://graph.instagram.com/v18.0/{PHONE_ID}/messages \
    -H 'Authorization: Bearer {TOKEN}' \
    -H 'Content-Type: application/json' \
    -d '{"messaging_product":"whatsapp","to":"5585987654321","type":"text","text":{"body":"Teste"}}'
  ```

## 📚 Documentação

- [Meta WhatsApp Business API](https://developers.facebook.com/docs/whatsapp/cloud-api)
- [Spring Boot](https://spring.io/projects/spring-boot)
- [Maven](https://maven.apache.org/)

## 📄 Licença

Este projeto está sob a licença MIT.

## 👨‍💻 Autor

Criado por Joyce Braga (@JoycebrCar)

## 🤝 Contribuindo

Sugestões e melhorias são bem-vindas! Abra uma issue ou faça um pull request.

---

**Desenvolvido com ❤️ para tornar o atendimento no WhatsApp mais fácil!**
