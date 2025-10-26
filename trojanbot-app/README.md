# TrojanBot++ — Complete Java Application

## Overview

TrojanBot++ adalah aplikasi autonomous trading LLM yang diimplementasikan dalam Java menggunakan Spring Boot. Aplikasi ini mencakup:

- **Prompt files** untuk berbagai mode operasi (autonomous, advisory, fallback, normalizer, contract_scanner, gatekeeper)
- **Java models** yang setara dengan Pydantic schemas menggunakan Jackson annotations
- **GrokClient** dengan HMAC verification dan retry mechanism
- **WebhookController** untuk menerima webhook dengan verifikasi HMAC dan enqueuing ke Redis Stream
- **Test data samples** untuk offline testing

## Struktur Proyek

```
trojanbot-app/
├─ src/main/java/com/trojanbot/
│  ├─ models/                   # Java model classes (equivalent to Pydantic)
│  ├─ ai/                      # GrokClient implementation
│  ├─ webhook/                 # WebhookController untuk receive webhooks
│  ├─ config/                  # Spring configuration
│  └─ TrojanbotApplication.java # Main application class
├─ src/main/resources/
│  └─ application.properties   # Spring Boot configuration
├─ prompts/                    # AI prompt templates
├─ test_data/                  # Sample JSONL files untuk testing
├─ scripts/                    # Build and test scripts
└─ pom.xml                     # Maven dependencies
```

## Fitur Utama

### 1. Models (Java Classes)
- Semua model menggunakan Jackson annotations untuk JSON serialization
- Validation menggunakan Bean Validation (JSR-303)
- Support untuk LocalDateTime dengan proper formatting

### 2. GrokClient (ai/GrokClient.java)
- HMAC signature verification untuk response security
- Retry mechanism dengan exponential backoff
- Configurable timeout dan max retries
- Constant-time string comparison untuk security

### 3. WebhookController (webhook/WebhookController.java)
- Menerima DEX events dan social messages
- HMAC signature verification untuk incoming requests
- Enqueue ke Redis Streams untuk background processing
- Health check endpoint

### 4. Configuration
- Environment-based configuration
- Redis connection setup
- RestTemplate dan ObjectMapper beans

## Requirements

- Java 11 atau higher
- Maven 3.6+
- Redis server
- Spring Boot 2.7.14

## Installation & Setup

### 1. Environment Variables

```bash
export REDIS_URL=redis://localhost:6379/0
export WEBHOOK_SECRET=your-webhook-secret
export GROK_URL=http://your-grok-api-endpoint
export GROK_KEY=your-grok-api-key
export GROK_SIGNING_SECRET=your-grok-signing-secret
```

### 2. Build Application

```bash
# Navigate to project directory
cd trojanbot-app

# Build with Maven
./scripts/build.sh
# atau
mvn clean package -DskipTests
```

### 3. Run Application

```bash
java -jar target/trojanbot-app-0.0.1-SNAPSHOT.jar
```

Application akan berjalan di port 9000.

## API Endpoints

### Webhook Endpoints

```bash
POST /webhooks/dex/token_new
POST /webhooks/social/message
GET /webhooks/health
```

### Example Webhook Request

```bash
curl -X POST http://localhost:9000/webhooks/dex/token_new \
  -H "Content-Type: application/json" \
  -H "X-Hub-Signature: sha256=computed_hmac_signature" \
  -d '{"token_address":"So1anaABC123","chain":"solana","pair":"TKN/USDC",...}'
```

## Testing

### 1. Test Webhooks

```bash
# Install Python dependencies untuk test script
pip install requests

# Run webhook test
cd trojanbot-app
python scripts/test_webhooks.py
```

### 2. Manual Testing

Load sample data dari `test_data/*.jsonl` files dan send ke webhook endpoints dengan proper HMAC signatures.

## Configuration Files

### application.properties
```properties
server.port=9000
spring.redis.host=localhost
spring.redis.port=6379
grok.base-url=${GROK_URL:http://localhost:8080}
webhook.secret=${WEBHOOK_SECRET:changeme}
```

## Prompts

Semua prompt templates tersimpan di `prompts/` directory:

- `autonomous.txt` - Autonomous trading decisions
- `advisory.txt` - Advisory analysis mode
- `fallback.txt` - Fallback agent behavior
- `normalizer.txt` - Data normalization rules
- `contract_scanner.txt` - Contract analysis
- `gatekeeper.txt` - Order validation

## Architecture

1. **Webhook Receiver** menerima events dari external sources
2. **HMAC Verification** untuk security
3. **Redis Streams** untuk reliable message queuing
4. **GrokClient** untuk AI model interactions
5. **Background Workers** (terpisah) membaca dari Redis dan process events

## Security Features

- HMAC-SHA256 signature verification
- Constant-time string comparison
- Environment-based secrets management
- Request timeout dan rate limiting

## Development Notes

- Aplikasi ini menggunakan Java 11 dan Spring Boot best practices
- Jackson untuk JSON processing dengan proper LocalDateTime handling
- Redis Streams untuk reliable message queuing
- Comprehensive error handling dan logging
- Production-ready configuration management

## Next Steps

Untuk production deployment:
1. Setup Redis cluster untuk high availability
2. Implement background workers untuk processing Redis streams
3. Add monitoring dan alerting
4. Setup proper secret management (HashiCorp Vault, AWS Secrets Manager, etc.)
5. Add comprehensive unit dan integration tests
