package pl.kurs.adrian;

public class Main {

    public static void main(String[] args) {

        UserReportService service = new UserReportService();

        UserReport report = service.getUserReport(5L);

        System.out.println("RAPORT UŻYTKOWNIKA");
        System.out.println("------------------");

        System.out.println("Użytkownik: " + report.user().name());
        System.out.println("Email: " + report.user().email());
        System.out.println("Miasto: " + report.user().address().city());

        System.out.println("\nNiezakończone zadania:");
        report.pendingTodos().forEach(todo -> System.out.println("- " + todo.title()));

        System.out.println("\nTrzy najnowsze posty:");
        report.latestPosts().forEach(post -> System.out.println("- " + post.title()));

        System.out.println("\nAktualna pogoda:");
        System.out.println("Temperatura: " + report.weather().current().temperature() + " °C");
        System.out.println("Prędkość wiatru: " + report.weather().current().windSpeed() + " km/h");

        ApiClient.saveReport(report, 5L);
    }
}