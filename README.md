# springboot-test

## Testcontainers

Для запуска интеграционных тестов с Testcontainers используйте Maven-профиль `testcontainers`:

```bash
./mvnw -Ptestcontainers -Dtest=OrderServiceTestcontainersTest test
```

Профиль выставляет:

- `DOCKER_HOST=unix:///Users/dmitriyfolomkin/.docker/run/docker.sock`
- `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock`

Если тест все равно падает с `Status 400`, проверьте Docker Engine:

```bash
docker version
docker info
docker context ls
docker context show
```

Ожидается, что в `docker version` заполнен блок `Server`.
