package et.edu.aau.hotel.inventory;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
@ExtendWith(MockitoExtension.class)
class RoomServiceTest {
    @Mock RoomRepository rooms;
    @Mock RoomTypeRepository types;
    @InjectMocks RoomService service;
    private final Dtos.RoomRequest request = new Dtos.RoomRequest(9L, "101", 1, OperationalStatus.ACTIVE);
    @Test
    void duplicateRoomNumberIsRejected() {
        when(rooms.existsByRoomNumber("101")).thenReturn(true);
        assertThrows(Errors.Conflict.class, () -> service.create(request));
        verify(rooms, never()).save(any());
    }
    @Test
    void unknownRoomTypeIsRejected() {
        when(types.findById(9L)).thenReturn(Optional.empty());
        assertThrows(Errors.NotFound.class, () -> service.create(request));
    }
}
