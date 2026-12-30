package pl.kurs.adrian;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ApiClient {

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static <T> T get(String url, Class<T> type) {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url))
                .header("Accept", "application/json").GET().build();

        try {
            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();
            String responseBody = response.body();

            if (statusCode >= 400 && statusCode < 500) {
                throw new ApiClientException(statusCode, responseBody);
            }

            if (statusCode >= 500 && statusCode < 600) {
                throw new ApiServerException(statusCode, responseBody);
            }

            if (statusCode < 200 || statusCode >= 300) {
                throw new RuntimeException("Nieoczekiwany kod HTTP: " + statusCode);
            }

            return OBJECT_MAPPER.readValue(responseBody, type);

        } catch (IOException e) {
            throw new RuntimeException("Błąd odczytu odpowiedzi API", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Zapytanie API zostało przewane", e);
        }
    }

    public static <T> java.util.concurrent.CompletableFuture<T> getAsync(String url, Class<T> type) {

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url))
                .header("Accept", "application/json").GET().build();

        return HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(response -> {

            int statusCode = response.statusCode();
            String responseBody = response.body();

            if (statusCode >= 400 && statusCode < 500) {
                throw new ApiClientException(statusCode, responseBody);
            }

            if (statusCode >= 500 && statusCode < 600) {
                throw new ApiServerException(statusCode, responseBody);
            }

            if (statusCode < 200 || statusCode >= 300) {
                throw new RuntimeException("Nieoczekiwany kod HTTP: " + statusCode);
            }

            try {
                return OBJECT_MAPPER.readValue(responseBody, type);
            } catch (IOException e) {
                throw new RuntimeException("Błąd odczytu odpowiedzi API", e);
            }
        });
    }

    public static <T> T getWithRetry(String url, Class<T> type, int maxAttempts) {

        if (maxAttempts <= 0) {
            throw new IllegalArgumentException("Liczba prób musi być większa od zera");
        }

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return get(url, type);

            } catch (ApiServerException e) {

                if (attempt == maxAttempts) {
                    throw e;
                }

                try {
                    Thread.sleep(100L * (1L << (attempt - 1)));
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Ponawianie zapytania zostało przerwane",
                            interruptedException);
                }
            }
        }

        throw new RuntimeException("Nie udało się pobrać danych");
    }

    public static void saveReport(UserReport report, Long userId) {
        try {
            OBJECT_MAPPER.writeValue(new File("report-" + userId + ".json"), report);

            System.out.println("Raport został zapisany do pliku report-" + userId + ".json");

        } catch (IOException e) {
            throw new RuntimeException("Nie udało się zapisać raportu", e);
        }
    }
}