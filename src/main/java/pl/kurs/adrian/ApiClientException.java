package pl.kurs.adrian;

public class ApiClientException extends RuntimeException {

    private final int statusCode;
    private final String responseBody;

    public ApiClientException(int statusCode, String responseBody) {
        super("Błąd klienta API: " + statusCode);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getResponseBody() {
        return responseBody;
    }
}
