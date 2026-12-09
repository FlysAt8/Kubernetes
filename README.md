# Kubernetes Deployment

В папке k8s находятся Kubernetes-манифесты для развёртывания приложения, состоящего из двух микросервисов.

## Архитектура

- **user-service** — регистрация, авторизация, пользователи и роли.
- **content-service** — сообщения, подписки и лента.
- **PostgreSQL** — хранение данных двух сервисов в отдельных базах: `user_db` и `content_db`.

## Файлы

| Файл | Назначение |
|---|---|
| `user-service.yaml` | Deployment и Service для user-service |
| `content-service.yaml` | Deployment и Service для content-service |
| `postgres.yaml` | StatefulSet и Service для PostgreSQL |
| `postgres-pvc.yaml` | Постоянное хранилище PostgreSQL |
| `init-databases.sql` | Создание базы данных content_db |
| `ingress.yaml` | Внешняя маршрутизация запросов к микросервисам |
| `network-policy.yaml` | Правила сетевого доступа между компонентами |
| `istio-network-policy.yaml` | Разрешение соединения микросервисов с Istiod |
| `istio-peer-authentication.yaml` | Настройка режима mTLS |
| `istio-destination-rule.yaml` | Настройка исходящего mTLS к user-service |
| `istio-authorization-policy.yaml` | Правила доступа Istio |
| `istio-virtual-service.yaml` | Маршрутизация запросов через Istio |
