package pl.kurs.adrian;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class UserReportService {

    public UserReport getUserReport(Long userId) {

        String userUrl = "https://jsonplaceholder.typicode.com/users/" + userId;
        UserDto user = ApiClient.get(userUrl, UserDto.class);

        String todosUrl = "https://jsonplaceholder.typicode.com/todos?userId=" + userId;
        TodoDto[] todos = ApiClient.get(todosUrl, TodoDto[].class);

        List<TodoDto> pendingTodos = Arrays.stream(todos).filter(todo -> !todo.completed()).toList();

        String postsUrl = "https://jsonplaceholder.typicode.com/posts?userId=" + userId;
        PostDto[] posts = ApiClient.get(postsUrl, PostDto[].class);

        List<PostDto> latestPost = Arrays.stream(posts).sorted(Comparator.comparing(PostDto::id).reversed())
                .limit(3).toList();

        String latitude = user.address().geo().lat();
        String longitude = user.address().geo().lng();

        String weatherUrl = "https://api.open-meteo.com/v1/forecast"
                + "?latitude=" + latitude
                + "&longitude=" + longitude
                + "&current=temperature_2m,wind_speed_10m";

        WeatherDto weather = ApiClient.get(weatherUrl, WeatherDto.class);
        return new UserReport(user, pendingTodos, latestPost, weather);
    }

    public UserReport getUserReportAsync(Long userId) {

        String userUrl = "https://jsonplaceholder.typicode.com/users/" + userId;
        UserDto user = ApiClient.get(userUrl, UserDto.class);

        String todosUrl = "https://jsonplaceholder.typicode.com/todos?userId=" + userId;
        String postsUrl = "https://jsonplaceholder.typicode.com/posts?userId=" + userId;

        String latitude = user.address().geo().lat();
        String longitude = user.address().geo().lng();

        String weatherUrl = "https://api.open-meteo.com/v1/forecast"
                + "?latitude=" + latitude
                + "&longitude=" + longitude
                + "&current=temperature_2m,wind_speed_10m";

        java.util.concurrent.CompletableFuture<TodoDto[]> todosFuture = ApiClient.getAsync(todosUrl, TodoDto[].class)
                .exceptionally(ex -> new TodoDto[0]);

        java.util.concurrent.CompletableFuture<PostDto[]> postsFuture = ApiClient.getAsync(postsUrl, PostDto[].class)
                .exceptionally(ex -> new PostDto[0]);

        java.util.concurrent.CompletableFuture<WeatherDto> weatherFuture = ApiClient
                .getAsync(weatherUrl, WeatherDto.class).exceptionally(ex -> null);

        java.util.concurrent.CompletableFuture.allOf(todosFuture, postsFuture, weatherFuture).join();

        List<TodoDto> pendingTodos = Arrays.stream(todosFuture.join()).filter(todo -> !todo.completed()).toList();

        List<PostDto> latestPosts = Arrays.stream(postsFuture.join()).sorted(Comparator.comparing(PostDto::id)
                .reversed()).limit(3).toList();

        WeatherDto weather = weatherFuture.join();

        return new UserReport(user, pendingTodos, latestPosts, weather);
    }
}
