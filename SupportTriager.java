import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class SupportTriager {

    // 1. Your API Keys
    private static final String GEMINI_API_KEY = "";
    private static final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.1-flash-lite:generateContent?key=" + GEMINI_API_KEY;

    private static final String RESEND_API_KEY = "";
    private static final String RESEND_URL = "https://api.resend.com/emails";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        HttpClient client = HttpClient.newHttpClient();

        System.out.println("=== customer support triager w/ email ===");

        while (true) {
            // Step 1: Get the customer's email
            System.out.print("Enter customer email (or 'exit'): ");
            String customerEmail = scanner.nextLine();
            if (customerEmail.equalsIgnoreCase("exit")) break;

            // Step 2: Get the customer's message
            System.out.print("Enter message: ");
            String userInput = scanner.nextLine();

            try {
                // --- AI CLASSIFICATION ---
                String prompt = "you are a customer support agent. categorize the following message " +
                        "into exactly one of these buckets: [Returns, Inventory, Complaint, Shipping and Delivery, Billing and Payment, Product Inquiry, Other]. " +
                        "only reply with the single word of the category.\\n\\n" +
                        "message: " + userInput;

                String geminiBody = "{ \"contents\": [{ \"parts\": [{\"text\": \"" + prompt + "\"}] }] }";

                HttpRequest geminiRequest = HttpRequest.newBuilder()
                        .uri(URI.create(GEMINI_URL))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(geminiBody))
                        .build();

                HttpResponse<String> geminiResponse = client.send(geminiRequest, HttpResponse.BodyHandlers.ofString());
                String category = "Other"; // Default fallback

                // Extract category
                if(geminiResponse.body().contains("\"text\": \"")) {
                    category = geminiResponse.body().split("\"text\": \"")[1].split("\"")[0].trim().toUpperCase();
                    category = category.replace("\\N", "").trim(); // clean up newlines
                    System.out.println("\n[AI] Category detected: " + category);
                }

                // --- EMAIL SENDING ---
                System.out.println("[SYSTEM] Sending confirmation email...");

                // Build the HTML email body.
                // Note: Resend requires testing emails to be sent FROM onboarding@resend.dev TO your registered email.
                String emailHtml = "<p>Hi there,</p><p>We received your message. Our team has categorized it under: <strong>" + category + "</strong>.</p><p>We will get back to you shortly.</p>";

                String emailJson = "{" +
                        "\"from\": \"onboarding@resend.dev\"," +
                        "\"to\": [\"" + customerEmail + "\"]," + // Use the email you registered Resend with for testing
                        "\"subject\": \"Support Ticket Received [" + category + "]\"," +
                        "\"html\": \"" + emailHtml + "\"" +
                        "}";

                HttpRequest emailRequest = HttpRequest.newBuilder()
                        .uri(URI.create(RESEND_URL))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + RESEND_API_KEY)
                        .POST(HttpRequest.BodyPublishers.ofString(emailJson))
                        .build();

                HttpResponse<String> emailResponse = client.send(emailRequest, HttpResponse.BodyHandlers.ofString());

                if (emailResponse.statusCode() == 200) {
                    System.out.println("[SYSTEM] Email sent successfully!\n");
                } else {
                    System.out.println("[SYSTEM] Failed to send email. Status: " + emailResponse.statusCode());
                    System.out.println(emailResponse.body() + "\n");
                }

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        scanner.close();
    }
}