package com.example.hotelbooking.api;

import com.example.hotelbooking.domain.Hotel;
import com.example.hotelbooking.domain.Room;
import com.example.hotelbooking.domain.RoomType;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.HotelRepository;
import com.example.hotelbooking.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class BookingControllerIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("hotel_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.sql.init.mode", () -> "never");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        roomRepository.deleteAll();
        hotelRepository.deleteAll();

        Hotel hotel = new Hotel();
        hotel.setId(1L);
        hotel.setName("Ocean View");
        hotel.setCity("Goa");
        hotel.setAddress("Beach Road");
        hotel = hotelRepository.save(hotel);

        Room room = new Room();
        room.setId(101L);
        room.setHotel(hotel);
        room.setRoomNumber("G101");
        room.setRoomType(RoomType.STANDARD);
        room.setCapacity(2);
        room.setNightlyRate(new BigDecimal("3500.00"));
        room.setActive(true);
        roomRepository.save(room);
    }

    @Test
    void shouldCreateBooking() throws Exception {
        String json = """
            {
              "roomId": 101,
              "guestName": "Kiddo",
              "guestEmail": "kiddo@example.com",
              "checkIn": "2026-04-10",
              "checkOut": "2026-04-12",
              "guests": 2
            }
            """;

        mockMvc.perform(post("/api/bookings")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.guestEmail").value("kiddo@example.com"));
    }

    @Test
    void shouldReturnConflictForDoubleBooking() throws Exception {
        String json = """
            {
              "roomId": 101,
              "guestName": "Kiddo",
              "guestEmail": "kiddo@example.com",
              "checkIn": "2026-04-10",
              "checkOut": "2026-04-12",
              "guests": 2
            }
            """;

        mockMvc.perform(post("/api/bookings")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/bookings")
                        .contentType("application/json")
                        .content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldGetAvailableRooms() throws Exception {
        mockMvc.perform(get("/api/hotels/1/rooms/available")
                        .param("checkIn", "2026-04-10")
                        .param("checkOut", "2026-04-12")
                        .param("guests", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roomId").value(101));
    }
}
