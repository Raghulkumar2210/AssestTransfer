# Asset Transfer Request System

A professional Spring Boot web application for managing asset transfers between departments or users in a campus/office environment.

## Features

- **User Management**: Role-based access control (Employee, Manager, Admin)
- **Asset Management**: Complete asset lifecycle with status tracking
- **Transfer Workflow**: Request submission and approval process
- **Real-time Notifications**: In-app notification system with bell icon
- **Dashboard Analytics**: Charts and statistics for asset and transfer data
- **Search & Filter**: Advanced search capabilities across all modules
- **Professional UI**: Modern, responsive design with Bootstrap and custom CSS
- **Security**: BCrypt password encryption and Spring Security integration

## Tech Stack

- **Backend**: Spring Boot 3.5.6
- **Database**: MySQL 8.0+
- **ORM**: Spring Data JPA
- **Security**: Spring Security with BCrypt
- **Frontend**: Thymeleaf, Bootstrap 5, Chart.js
- **Build Tool**: Maven
- **Java Version**: 21

## Quick Start

### Prerequisites
- Java 21 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

### Setup Instructions

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd asset-transfer
   ```

2. **Create MySQL Database**
   ```sql
   CREATE DATABASE asset_transfer_db;
   ```

3. **Configure Database**
   Update `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/asset_transfer_db
   spring.datasource.username=root
   spring.datasource.password=your_password
   ```

4. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```

5. **Access the Application**
   Open browser and navigate to: `http://localhost:8080`

## Default Users

The application creates sample users on startup:

| Email | Password | Role |
|-------|----------|------|
| admin@company.com | admin123 | ADMIN |
| manager@company.com | manager123 | MANAGER |
| employee@company.com | employee123 | EMPLOYEE |

## API Endpoints

### Authentication
- `GET /login` - Login page
- `POST /login` - Authenticate user
- `GET /register` - Registration page
- `POST /register` - Register new user
- `POST /logout` - Logout user

### Web Pages
- `GET /dashboard` - Main dashboard with analytics
- `GET /users` - User management page
- `GET /assets` - Asset management page
- `GET /transfers` - Transfer request management page

### REST API
- `GET /api/users` - Get all users
- `POST /api/users` - Create new user
- `GET /api/assets` - Get all assets
- `POST /api/assets` - Create new asset
- `GET /api/transfer-requests` - Get all transfer requests
- `POST /api/transfer-requests` - Create transfer request
- `GET /api/notifications/unread` - Get unread notifications
- `POST /api/notifications/{id}/read` - Mark notification as read

## Key Features

### Role-Based Access Control
- **Employee**: Can create transfer requests and view own requests
- **Manager**: Can approve/reject requests + all employee permissions
- **Admin**: Full system access + all manager permissions

### Notification System
- Real-time in-app notifications
- Bell icon with unread count
- Automatic notifications for request status changes
- Mark as read functionality

### Dashboard Analytics
- Asset status distribution (pie chart)
- Transfer request trends (bar chart)
- Key metrics cards with hover effects
- Recent activity feed

### Search & Filter
- Asset search by name/type with status filtering
- User search by name with role filtering
- Transfer request filtering by status
- Real-time search results

### Professional UI
- Modern gradient design with CSS variables
- Responsive Bootstrap 5 layout
- Smooth animations and hover effects
- Professional color scheme and typography
- Mobile-friendly interface

## Security Features

- BCrypt password encryption
- Spring Security integration
- CSRF protection disabled for API endpoints
- Role-based route protection
- Input validation and sanitization
- Error handling with user-friendly messages

## Database Schema

### Users Table
- user_id (Primary Key)
- name, email, contact, password
- role (EMPLOYEE/MANAGER/ADMIN)
- join_date

### Assets Table
- asset_id (Primary Key)
- name, type, location
- current_owner_id (Foreign Key)
- status (AVAILABLE/IN_TRANSFER/UNDER_REPAIR)
- added_at

### Transfer Requests Table
- request_id (Primary Key)
- asset_id, requested_by, approved_by (Foreign Keys)
- from_location, to_location, remarks
- request_status (PENDING/APPROVED/REJECTED)
- requested_at, approved_at

### Notifications Table
- notification_id (Primary Key)
- user_id (Foreign Key)
- title, message, type
- is_read, created_at

## Development

### Project Structure
```
src/main/java/com/assettransfer/
├── config/          # Security and configuration
├── controller/      # REST and Web controllers
├── dto/            # Data Transfer Objects
├── model/          # JPA Entities
├── repository/     # Data repositories
├── service/        # Business logic
└── AssetTransferApplication.java

src/main/resources/
├── static/css/     # Custom CSS styles
├── templates/      # Thymeleaf HTML templates
└── application.properties
```

### Building for Production
```bash
mvn clean package
java -jar target/asset-transfer-0.0.1-SNAPSHOT.jar
```

## Troubleshooting

### Common Issues
1. **Database Connection**: Ensure MySQL is running and credentials are correct
2. **Port Conflict**: Change server.port in application.properties if 8080 is occupied
3. **Java Version**: Ensure Java 21+ is installed and JAVA_HOME is set correctly

### Logs
Application logs are available in the console output. Enable debug logging by adding:
```properties
logging.level.com.assettransfer=DEBUG
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is licensed under the MIT License.