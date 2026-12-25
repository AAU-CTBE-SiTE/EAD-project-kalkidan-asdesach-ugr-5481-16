package et.edu.aau.hotel.booking;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;
@Component
@RefreshScope
public class BookingRules {
    @Value("${booking.max-nights:14}")
    private int maxNights;
    public int maxNights() { return maxNights; }
}