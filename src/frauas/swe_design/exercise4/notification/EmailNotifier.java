package frauas.swe_design.exercise4.notification;

import frauas.swe_design.exercise4.model.User;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class EmailNotifier implements Notifier {
	private static final String SCRIPT_URL = System.getenv("GOOGLE_SCRIPT_URL");
	private HttpClient client;
	
	public EmailNotifier() {
		client = HttpClient.newBuilder()
				.connectTimeout(Duration.ofSeconds(10))
				.followRedirects(HttpClient.Redirect.NORMAL) 
				.build();
	}
	
	@Override
	public void notify(User user, String message) {
		System.out.println("Triggering Google Script for:" + user.getEmail());
		
		try {
			String encodedEmail = URLEncoder.encode(user.getEmail(), StandardCharsets.UTF_8);
            String encodedMessage = URLEncoder.encode(message, StandardCharsets.UTF_8);
            String finalUrl = SCRIPT_URL + "?email=" + encodedEmail + "&body=" + encodedMessage;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(finalUrl))
                    .GET() 
                    .build();
            
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Google Script Response:" + response.body());
            
		} catch (Exception e) {
			System.err.println("Error sending email: " + e.getMessage());
		}
	}
}
