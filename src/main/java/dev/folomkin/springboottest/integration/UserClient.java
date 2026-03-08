package dev.folomkin.springboottest.integration;

import dev.folomkin.springboottest.model.dto.UserRequestDto;
import dev.folomkin.springboottest.model.dto.UserUpdateDto;
import dev.folomkin.springboottest.model.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class UserClient {

    private final RestClient restClient;

    public UserClient(@Value("${external.api.url}") String url) {
        this.restClient = RestClient.builder()
                .baseUrl(url)
                .build();
    }

    ///-> Получение пользователя по id
    public User getUser(Long id) {
        return restClient.get()
                .uri("/api/users/{id}", id)
                .retrieve()
                .body(User.class);
    }

    ///-> Получение всех пользователей (список)
    public List<User> getAllUsers() {
        return restClient.get()
                .uri("/api/users/getall")
                .retrieve()
                .body(new ParameterizedTypeReference<List<User>>() {});
    }


    ///-> Создание нового пользователя
    public User createUser(UserRequestDto userToCreate) {
        return restClient.post()
                .uri("/api/users/create")
                .contentType(MediaType.APPLICATION_JSON)
                .body(userToCreate)
                .retrieve()
                .body(User.class);
    }

    // 4. Обновить существующего пользователя
    public User updateUser(Long id, UserUpdateDto userToUpdate) {
        return restClient.put()
                .uri("/api/users/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(userToUpdate)
                .retrieve()
                .body(User.class);
    }

    // 5. Удалить пользователя
    public void deleteUser(Long id) {
        restClient.delete()
                .uri("/api/users/{id}", id)
                .retrieve()
                .toBodilessEntity();  // или .body(Void.class) — если нужен статус
    }


    // 6. Вариант удаления с проверкой статуса (если нужен)
    public boolean deleteUserWithStatus(Long id) {
        HttpStatusCode status = restClient.delete()
                .uri("/api/users/{id}", id)
                .retrieve()
                .toBodilessEntity()
                .getStatusCode();

        return status.is2xxSuccessful();
    }

    // 7. Пример поиска с параметрами (опционально)
    public List<User> searchUsers(String username, String email, int page, int size) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/users/search")
                        .queryParam("username", username)
                        .queryParam("email", email)
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<User>>() {});
    }
}