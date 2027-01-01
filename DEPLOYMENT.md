# Deployment

Needs: Docker Desktop, and Ollama with llama3.2:1b (or use the ollama profile).

1. Copy `.env.example` to `.env` and fill every value. JWT keys are a 2048-bit RSA pair: PKCS8 private and X509 public, Base64, one line each.
2. With Ollama on the host set `OLLAMA_URL=http://host.docker.internal:11434` and remove `COMPOSE_PROFILES`.
3. Run `docker compose up -d --build --wait`.
4. Open http://localhost:3000. Only the website and the Gateway publish ports.
5. Jaeger screen for a demo: `docker compose -f docker-compose.yml -f compose.observe.yml up -d --wait`, then http://localhost:16686.
6. Stop with `docker compose down`. Adding `-v` deletes all data.

Problems: `docker compose ps` and `docker compose logs <service>`.