package frauas.swe_design.exercise4.model;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class Website {
	private String url;
	private String lastPageContent;
	
	private HttpClient client;

	public Website(String url) {
		this.url = url;
		this.client = HttpClient.newBuilder()
				.connectTimeout(Duration.ofSeconds(10))
				.build();
		this.lastPageContent = getCurrentContent();
		if (this.lastPageContent == null || this.lastPageContent.isEmpty()) {
	        throw new IllegalArgumentException("Error, Cannot access to Website: " + url);
	    }
	}
	
	public String getURL() {
		return this.url;
	}
	
	public boolean detectUpdate() {
		String currentContent = getCurrentContent();
		
		if(currentContent.isEmpty()) {
			System.err.println("Error, Website: " + getURL() + " , empty content!");
			return false;
		}
		if(!currentContent.equals(getLastContent())) {
			this.lastPageContent = currentContent;
			return true;
		}
		
		return false;
	}
	
	private String getLastContent() {
		return lastPageContent;
	}
	
	private String getCurrentContent() {
		try {
			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create(this.url))
					.GET()
					.build();
			
			HttpResponse<String> response = this.client.send(request, HttpResponse.BodyHandlers.ofString());
			return response.body();
			
		} catch (Exception e) {
			System.err.println("Cannot acces to Website: " + getURL());
			return "";
		}
	}
	
	public static void main(String[] args) {
		System.out.println("Website test starting...");
		Website testSite = new Website("https://www.instagram.com/kaandegirmerci/");
		System.out.println("Starting content of the website is cached");
		
		boolean isUpdated = testSite.detectUpdate();
		
		if(isUpdated) { System.out.println("Website updated!(" + testSite.getURL() + ")");}
		else System.out.println("Website is not updated!");
	}
}

