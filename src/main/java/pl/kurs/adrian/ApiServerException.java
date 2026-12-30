package pl.kurs.adrian;

public class ApiServerException extends RuntimeException {

    private final int statusCode;
    private final String responseBody;

    public ApiServerException(int statusCode, String responseBody) {
        super("Błąd serwera API: " + statusCode);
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
