package com.pgfinder.config;

import com.pgfinder.model.PGProperty;
import com.pgfinder.model.Role;
import com.pgfinder.model.User;
import com.pgfinder.repository.PGPropertyRepository;
import com.pgfinder.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataLoader {

    @Bean
    public CommandLineRunner loadSampleData(
            UserRepository userRepository,
            PGPropertyRepository pgPropertyRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            // Create a default owner if not exists
            if (userRepository.findByEmail("owner@example.com").isEmpty()) {
                User owner = new User();
                owner.setName("Sample Owner");
                owner.setEmail("owner@example.com");
                owner.setPassword(passwordEncoder.encode("password123"));
                owner.setRole(Role.ROLE_OWNER);
                userRepository.save(owner);
                System.out.println("[DataLoader] Created sample owner user");
            }

            // Get the owner
            User owner = userRepository.findByEmail("owner@example.com").orElseThrow();

            // Create sample PGs (always reload for development)
            pgPropertyRepository.deleteAll(); // Clear existing data
            System.out.println("[DataLoader] Cleared existing PG data");
                String[][] pgData = {
                    {"Nest Hostel - Koramangala", "Koramangala, Bangalore", "12.9352", "77.6245", "9876543210", "nest@example.com", "8000"},
                    {"The Travelers Hostel", "5th Block, Koramangala", "12.9345", "77.6250", "9876543211", "travelers@example.com", "7500"},
                    {"Home Sweet Home PG", "Indiranagar, Bangalore", "12.9716", "77.6412", "9876543212", "homesweethome@example.com", "9000"},
                    {"Blue Paradise Guest House", "Whitefield, Bangalore", "12.9698", "77.7499", "9876543213", "blueparadise@example.com", "8500"},
                    {"Cozy Corner Hostel", "Madiwala, Bangalore", "12.9352", "77.6245", "9876543214", "cozycorner@example.com", "7800"},
                    {"Green Valley PG", "Marathahalli, Bangalore", "13.0012", "77.6900", "9876543215", "greenvalley@example.com", "8200"},
                    {"Comfort Inn Hostel", "JP Nagar, Bangalore", "12.9352", "77.5945", "9876543216", "comfortinn@example.com", "7500"},
                    {"Royal Heritage PG", "Chemleys Point, Bangalore", "12.9590", "77.5700", "9876543217", "royalheritage@example.com", "9500"},
                    {"Silver Spring Guest House", "Begur, Bangalore", "12.8989", "77.6245", "9876543218", "silverspring@example.com", "8000"},
                    {"Sunshine Hostel", "Electronics City, Bangalore", "12.8353", "77.6753", "9876543219", "sunshine@example.com", "7200"},
                    {"Peace Valley PG", "Ramamurthy Nagar, Bangalore", "13.0098", "77.6343", "9876543220", "peacevalley@example.com", "8100"},
                    {"Harmony Hostel", "Jarihanal, Bangalore", "13.0212", "77.7060", "9876543221", "harmony@example.com", "7900"},
                    {"Campus Hub Hostel", "Yeshwanthpur, Bangalore", "13.0340", "77.5700", "9876543222", "campushub@example.com", "7800"},
                    {"Gold Guest House", "Vijayanagar, Bangalore", "12.9761", "77.5749", "9876543223", "goldguest@example.com", "8700"},
                    {"Sweet Dreams PG", "Malleswaram, Bangalore", "13.0010", "77.5745", "9876543224", "sweetdreams@example.com", "9200"},
                    {"Urban Stay Hostel", "Frazer Town, Bangalore", "13.0011", "77.6100", "9876543225", "urbanstay@example.com", "8400"},
                    {"Mountain View PG", "Yelahanka, Bangalore", "13.1169", "77.6024", "9876543226", "mountainview@example.com", "8300"},
                    {"Ocean Breeze Hostel", "Sarjapur, Bangalore", "12.8267", "77.6700", "9876543227", "oceanbreeze@example.com", "7600"},
                    {"Star Comfort Guest House", "Tumkur Road, Bangalore", "13.1239", "77.5500", "9876543228", "starcomfort@example.com", "8000"},
                    {"Paradise Inn PG", "Banasawadi, Bangalore", "13.0448", "77.6200", "9876543229", "paradiseinn@example.com", "8600"},
                    // Coimbatore PGs (near user's location: 10.937143, 76.95584)
                    {"Coimbatore Comfort PG", "RS Puram, Coimbatore", "10.9500", "76.9558", "9876543230", "coimbatorecomfort@example.com", "6500"},
                    {"Gandhipuram Guest House", "Gandhipuram, Coimbatore", "10.9200", "76.9600", "9876543231", "gandhipuram@example.com", "7000"},
                    {"Peelamedu Hostel", "Peelamedu, Coimbatore", "10.9300", "76.9700", "9876543232", "peelamedu@example.com", "6800"},
                    {"Saibaba Colony PG", "Saibaba Colony, Coimbatore", "10.9400", "76.9500", "9876543233", "saibabacolony@example.com", "7200"},
                    {"Singanallur Hostel", "Singanallur, Coimbatore", "10.9600", "76.9800", "9876543234", "singanallur@example.com", "6900"}
                };

                for (String[] data : pgData) {
                    PGProperty pg = new PGProperty();
                    pg.setName(data[0]);
                    pg.setAddress(data[1]);
                    pg.setLatitude(Double.parseDouble(data[2]));
                    pg.setLongitude(Double.parseDouble(data[3]));
                    pg.setPhone(data[4]);
                    pg.setEmail(data[5]);
                    pg.setPrice(Double.parseDouble(data[6]));
                    pg.setContactNumber(data[4]);
                    pg.setOwner(owner);
                    pgPropertyRepository.save(pg);
                }

                System.out.println("[DataLoader] Loaded " + pgData.length + " sample PGs");
        };
    }
}
