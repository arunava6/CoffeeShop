# Coffee Shop Barista Dilemma - Project Instructions

## Prerequisites
- **Java 17+** and **Maven** for the Backend.
- **Node.js 18+** and **npm** for the Frontend.
- **MySQL Database** running on `localhost:3306`.

## Database Setup
1. Ensure MySQL is running.
2. Create a database named `coffeeshop_db` (or let the app create it).
3. Update specific credentials if needed in `backend/src/main/resources/application.properties`.
   Default: `username=root`, `password=root`.

## Running the Backend
1. Open a terminal in the `backend` folder.
2. Run the application:
   ```bash
   mvn spring-boot:run
   ```
   The backend will start on port `8080`.
   Default Admin User: `admin` / `admin123`.
   Default Baristas: `barista1`, `barista2`, `barista3` (password: `password`).

## Running the Frontend
1. Open a terminal in the `frontend` folder.
2. Install dependencies (already done):
   ```bash
   npm install
   ```
3. Start the development server:
   ```bash
   npm run dev
   ```
   The frontend will run on `http://localhost:5173`.

## Usage
1. **Admin/Manager**: Login as `admin` to view the **Operations Dashboard**.
   - Monitor the Queue (sorted by Priority).
   - View Barista status and workload.
   - Add new Baristas.
2. **Customer**: Register a new account (e.g., `alice`).
   - Browse the Menu.
   - Place Orders (supports multiple items).
   - Track order status in "My Orders".
   
## Features Implemented
- **Dynamic Priority Queue**: Scores based on Wait Time, Prep Time, and Urgency.
- **Smart Scheduling**: Assigns orders to Idle baristas based on workload balancing.
- **Emergency Handling**: Automatically prioritizes orders waiting > 8 minutes.
- **Real-time Updates**: Frontend polls for status updates.
- **Role-Based Security**: JWT Authentication for Customers, Baristas, and Admins.
