package com.example.resourcebooking.config;

import com.example.resourcebooking.entity.Reservation;
import com.example.resourcebooking.entity.ReservationStatus;
import com.example.resourcebooking.entity.Resource;
import com.example.resourcebooking.entity.Role;
import com.example.resourcebooking.entity.User;
import com.example.resourcebooking.repository.ReservationRepository;
import com.example.resourcebooking.repository.ResourceRepository;
import com.example.resourcebooking.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final ResourceRepository resourceRepository;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           ResourceRepository resourceRepository,
                           ReservationRepository reservationRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.resourceRepository = resourceRepository;
        this.reservationRepository = reservationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Seed Users idempotently
        User adminUser = userRepository.findByUsername("admin").orElseGet(() -> {
            logger.info("Seeding admin user...");
            return userRepository.save(new User("admin", passwordEncoder.encode("Admin@123"), Role.ADMIN));
        });

        User standardUser = userRepository.findByUsername("user").orElseGet(() -> {
            logger.info("Seeding standard user...");
            return userRepository.save(new User("user", passwordEncoder.encode("User@123"), Role.USER));
        });

        // Seed Resources idempotently
        if (resourceRepository.count() == 0) {
            logger.info("Seeding sample resources...");
            List<Resource> sampleResources = List.of(
                    new Resource("Conference Room A", "Large conference room with 20 seats and AV equipment", "ROOM", true),
                    new Resource("Toyota Innova", "7-seater company vehicle for client transport", "VEHICLE", true),
                    new Resource("Projector", "4K Ultra HD portable projector", "EQUIPMENT", true),
                    new Resource("Laptop", "High-performance Developer Laptop 32GB RAM", "EQUIPMENT", true),
                    new Resource("Meeting Room B", "Small 6-seater meeting room with whiteboard", "ROOM", true)
            );
            resourceRepository.saveAll(sampleResources);
        }

        // Seed Initial Reservations idempotently
        if (reservationRepository.count() == 0) {
            logger.info("Seeding sample reservations...");
            Resource confRoom = resourceRepository.findAll().stream()
                    .filter(r -> "Conference Room A".equals(r.getName()))
                    .findFirst()
                    .orElse(null);

            if (confRoom != null) {
                Reservation sampleReservation = new Reservation(
                        standardUser,
                        confRoom,
                        new BigDecimal("1500.50"),
                        ReservationStatus.CONFIRMED,
                        LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0),
                        LocalDateTime.now().plusDays(1).withHour(12).withMinute(0).withSecond(0).withNano(0)
                );
                reservationRepository.save(sampleReservation);
            }
        }

        logger.info("Data initialization completed.");
    }
}
