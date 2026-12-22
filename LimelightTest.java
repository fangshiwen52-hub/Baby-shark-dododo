import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class LimelightTest {

    public static void main(String[] args) throws Exception {

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("http://172.28.0.1:5807/results"))
            .timeout(Duration.ofSeconds(3))
            .GET()
            .build();

        for (int i = 0; i < 20; i++) {

            HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
            );

            printResults(response.body());

            Thread.sleep(500);
        }
    }

    public static void printResults(String json) {

        Matcher target = Pattern.compile(
            "\"Fiducial\"\\s*:\\s*\\[\\s*\\{([^{}]*)\\}"
        ).matcher(json);

        if (!target.find()) {
            System.out.println("Target Detected: false");
            System.out.println("No AprilTag detected.");
            System.out.println("--------------------");
            return;
        }

        String data = target.group(1);

        double id = getNumber(data, "fID");
        double tx = getNumber(data, "tx");
        double ty = getNumber(data, "ty");

        System.out.println("Target Detected: true");
        System.out.printf("AprilTag ID: %.0f%n", id);
        System.out.printf("TX: %.2f deg%n", tx);
        System.out.printf("TY: %.2f deg%n", ty);

        Matcher pose = Pattern.compile(
            "\"t6t_cs\"\\s*:\\s*\\[([^\\]]+)\\]"
        ).matcher(data);

        if (pose.find()) {
            String[] values = pose.group(1).split(",");

            if (values.length >= 3) {
                double x = Double.parseDouble(values[0]);
                double y = Double.parseDouble(values[1]);
                double z = Double.parseDouble(values[2]);

                double distance = Math.sqrt(
                    x * x + y * y + z * z
                );

                System.out.printf(
                    "Distance: %.2f m%n", distance
                );
            }
        }

        System.out.println("--------------------");
    }

    public static double getNumber(String json, String key) {

        Matcher matcher = Pattern.compile(
            "\"" + key + "\"\\s*:\\s*" +
            "(-?\\d+(?:\\.\\d+)?(?:[eE][+-]?\\d+)?)"
        ).matcher(json);

        if (matcher.find()) {
            return Double.parseDouble(matcher.group(1));
        }

        return Double.NaN;
    }
}