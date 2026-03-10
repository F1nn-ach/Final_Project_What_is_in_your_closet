# What is in your closet? - Final Project

A web application that recommends clothing color matches and styles, including auspicious colors based on Thai beliefs.

## Architecture & Tech Stack

This project is divided into three main components:
1. **Database (Docker)**: MySQL 8.0 running inside a Docker container.
2. **API Backend (Python/Flask)**: Handles AI-related and image-processing tasks such as background removal, color classification, and color matching.
3. **Core Application (Java/Spring Boot)**: The main backend and frontend rendering logic (JSP), connecting to the database and utilizing the Python AI API.

## Prerequisites

- **Docker & Docker Compose**: For running the MySQL database.
- **Python 3.8+**: For running the image-processing API backend.
- **Java 21 & Maven**: For building and running the Spring Boot application.
- **Git**: To clone and manage the code.

## Getting Started

Follow these steps to spin up the entire application locally.

### 1. Start the Database 🐳
The database must be started first so that Spring Boot can connect and initialize tables.

```bash
# Navigate to the docker directory
cd docker

# Start the MySQL container in detached mode
docker-compose up -d
```
*Note: The database runs on port `33071` (username: `root`, password: `1234`). The `init.sql` script will automatically populate essential reference data like clothing types, lucky colors, color categories, and color theories.*

### 2. Start the AI API Backend 🐍
The Python Flask API provides necessary utilities for background removal and processing. It runs on `http://localhost:5000`.

```bash
# Navigate to the API backend directory
cd api_backend

# (Optional but recommended) Create and activate a virtual environment
python -m venv venv
source venv/bin/activate  # On Windows, use: venv\Scripts\activate

# Install required dependencies (common libraries for these tasks)
pip install flask flask-cors Pillow numpy rembg opencv-python scikit-learn

# Run the Flask app
python app.py
```

### 3. Start the Spring Boot Application ☕
The main application connects to both the MySQL database and the AI API backend. It runs on `http://localhost:8081`.

```bash
# Navigate to the cloth directory (Spring Boot root)
cd cloth

# Run the Spring Boot application using Maven Wrapper
./mvnw spring-boot:run
# On Windows Command Prompt, use: mvnw.cmd spring-boot:run
```

## Accessing the Application
Once all services are up and running:
- **Main Web Interface**: Open your browser and go to `http://localhost:8081`
- **AI Backend Endpoints**: Available via `http://localhost:5000/cloth/...` (e.g., `/remove-background`, `/classify-color`, `/match-colors`)

## License and Acknowledgments
- Basic static client can also be accessed at the root of the Flask API (`http://localhost:5000/`) if needed for testing basic functionalities.
- Built for the Final Project.
