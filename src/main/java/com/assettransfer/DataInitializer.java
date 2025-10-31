package com.assettransfer;

import com.assettransfer.model.Asset;
import com.assettransfer.model.User;
import com.assettransfer.repository.AssetRepository;
import com.assettransfer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final AssetRepository assetRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            // Create sample users with encoded passwords
            User admin = new User();
            admin.setName("Admin User");
            admin.setEmail("admin@company.com");
            admin.setContact("1234567890");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);

            User manager = new User();
            manager.setName("Manager User");
            manager.setEmail("manager@company.com");
            manager.setContact("1234567891");
            manager.setPassword(passwordEncoder.encode("manager123"));
            manager.setRole(User.Role.MANAGER);
            userRepository.save(manager);

            User employee = new User();
            employee.setName("Employee User");
            employee.setEmail("employee@company.com");
            employee.setContact("1234567892");
            employee.setPassword(passwordEncoder.encode("employee123"));
            employee.setRole(User.Role.EMPLOYEE);
            userRepository.save(employee);

            // Create sample assets
            Asset laptop = new Asset();
            laptop.setName("Dell Laptop");
            laptop.setType("Laptop");
            laptop.setCurrentOwner(employee);
            laptop.setLocation("IT Department");
            laptop.setStatus(Asset.Status.AVAILABLE);
            assetRepository.save(laptop);

            Asset projector = new Asset();
            projector.setName("Epson Projector");
            projector.setType("Projector");
            projector.setCurrentOwner(manager);
            projector.setLocation("Conference Room");
            projector.setStatus(Asset.Status.AVAILABLE);
            assetRepository.save(projector);

            Asset macbook = new Asset();
            macbook.setName("MacBook Pro");
            macbook.setType("Laptop");
            macbook.setCurrentOwner(admin);
            macbook.setLocation("Admin Office");
            macbook.setStatus(Asset.Status.AVAILABLE);
            assetRepository.save(macbook);

            Asset printer = new Asset();
            printer.setName("HP LaserJet Printer");
            printer.setType("Printer");
            printer.setLocation("Office Floor 2");
            printer.setStatus(Asset.Status.AVAILABLE);
            assetRepository.save(printer);

            Asset monitor = new Asset();
            monitor.setName("Samsung 27 Monitor");
            monitor.setType("Monitor");
            monitor.setCurrentOwner(employee);
            monitor.setLocation("IT Department");
            monitor.setStatus(Asset.Status.IN_TRANSFER);
            assetRepository.save(monitor);

            Asset chair = new Asset();
            chair.setName("Ergonomic Office Chair");
            chair.setType("Furniture");
            chair.setLocation("HR Department");
            chair.setStatus(Asset.Status.AVAILABLE);
            assetRepository.save(chair);

            Asset tablet = new Asset();
            tablet.setName("iPad Pro");
            tablet.setType("Tablet");
            tablet.setCurrentOwner(manager);
            tablet.setLocation("Marketing Department");
            tablet.setStatus(Asset.Status.UNDER_REPAIR);
            assetRepository.save(tablet);

            Asset camera = new Asset();
            camera.setName("Canon DSLR Camera");
            camera.setType("Camera");
            camera.setLocation("Media Room");
            camera.setStatus(Asset.Status.AVAILABLE);
            assetRepository.save(camera);
        }
        
        // Add more assets if count is low
        if (assetRepository.count() < 8) {
            User admin = userRepository.findByEmail("admin@company.com").orElse(null);
            User manager = userRepository.findByEmail("manager@company.com").orElse(null);
            User employee = userRepository.findByEmail("employee@company.com").orElse(null);
            
            if (admin != null && manager != null && employee != null) {
                Asset macbook = new Asset();
                macbook.setName("MacBook Pro");
                macbook.setType("Laptop");
                macbook.setCurrentOwner(admin);
                macbook.setLocation("Admin Office");
                macbook.setStatus(Asset.Status.AVAILABLE);
                assetRepository.save(macbook);

                Asset printer = new Asset();
                printer.setName("HP LaserJet Printer");
                printer.setType("Printer");
                printer.setLocation("Office Floor 2");
                printer.setStatus(Asset.Status.AVAILABLE);
                assetRepository.save(printer);

                Asset monitor = new Asset();
                monitor.setName("Samsung 27 Monitor");
                monitor.setType("Monitor");
                monitor.setCurrentOwner(employee);
                monitor.setLocation("IT Department");
                monitor.setStatus(Asset.Status.IN_TRANSFER);
                assetRepository.save(monitor);

                Asset chair = new Asset();
                chair.setName("Ergonomic Office Chair");
                chair.setType("Furniture");
                chair.setLocation("HR Department");
                chair.setStatus(Asset.Status.AVAILABLE);
                assetRepository.save(chair);

                Asset tablet = new Asset();
                tablet.setName("iPad Pro");
                tablet.setType("Tablet");
                tablet.setCurrentOwner(manager);
                tablet.setLocation("Marketing Department");
                tablet.setStatus(Asset.Status.UNDER_REPAIR);
                assetRepository.save(tablet);

                Asset camera = new Asset();
                camera.setName("Canon DSLR Camera");
                camera.setType("Camera");
                camera.setLocation("Media Room");
                camera.setStatus(Asset.Status.AVAILABLE);
                assetRepository.save(camera);
            }
        }
    }
}