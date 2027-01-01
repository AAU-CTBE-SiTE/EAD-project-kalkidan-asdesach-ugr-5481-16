package et.edu.aau.hotel.ai;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
@Service
public class AiService {
    public record Reply(String answer, List<HotelTools.Card> cards, List<String> toolsUsed) { }
    public static class Unavailable extends RuntimeException {
        public Unavailable(Throwable cause) { super(cause); }
    }
    private final ChatClient chat;
    private final HotelClient hotel;
    private final BookingClient bookings;
    private final long timeoutSeconds;
    private final ExecutorService executor = io.micrometer.context.ContextExecutorService.wrap(Executors.newVirtualThreadPerTaskExecutor(),
            () -> io.micrometer.context.ContextSnapshotFactory.builder().build().captureAll());

    public AiService(ChatClient.Builder builder, HotelClient hotel, BookingClient bookings,
            @Value("${ai.timeout-seconds:150}") long timeoutSeconds) {
        this.chat = builder.build();
        this.hotel = hotel;
        this.bookings = bookings;
        this.timeoutSeconds = timeoutSeconds;
    }

    public Reply ask(String message, String authorization, Long userId) {
        HotelTools tools = new HotelTools(hotel, bookings, authorization, userId);
        String rules = "You are a hotel assistant. Today is " + LocalDate.now(ZoneId.of("Africa/Addis_Ababa"))
                + ". All prices are in Ethiopian Birr. Write them like 1500 ETB and never use a dollar sign. Always use the tools for rooms, prices, availability and bookings. "
                + "Never invent data. You can only read: you cannot book, change or cancel. Answer briefly.";
        Future<String> task = executor.submit(
                () -> chat.prompt().system(rules).user(message).tools(tools).call().content());
        try {
            String answer = task.get(timeoutSeconds, TimeUnit.SECONDS);
            String clean = answer == null ? "" : answer.replaceAll("(?s)<think>.*?</think>", "").trim();
            return new Reply(clean, List.copyOf(tools.cards), List.copyOf(tools.used));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new Unavailable(ex);
        } catch (ExecutionException | TimeoutException ex) {
            task.cancel(true);
            throw new Unavailable(ex);
        }
    }
}