# What is in your closet? - Final Project

A web application that recommends clothing color matches and styles, including auspicious colors based on Thai beliefs.

## Run everything with Docker

Install Docker with Docker Compose **v2.20.0 or newer**. You do not need Java, Maven, or Python installed on your machine.

Clone the project and enter its root directory:

```bash
git clone https://github.com/F1nn-ach/Final_Project_What_is_in_your_closet.git
cd Final_Project_What_is_in_your_closet
```

Build and start the entire application with one command:

```bash
docker compose up --build -d --wait --wait-timeout 300
```

This builds and starts all three services:

| Service | Responsibility | Local address |
| --- | --- | --- |
| `frontend` | Spring Boot / Java 21: JSP frontend and application APIs | http://localhost:8081 |
| `backend` | Flask / Python 3.11: background removal, color classification, color matching | http://localhost:5000 |
| `db` | MySQL 8.0: database `clothing_db` | `localhost:33071` |

When the command finishes successfully, open **http://localhost:8081**. Compose runs three containers together under the project name `closet`.

Spring Boot serves the JSP frontend and the application APIs. It is packaged as an executable WAR so JSP pages are included and work inside the container.

The first build takes longer because it downloads Java/Python dependencies and the U2Net background-removal model. The model is included in the backend image, so image uploads do not trigger a model download. Allocate enough Docker memory for the AI model (4 GB or more recommended).

You can also use the original directory:

```bash
cd docker
docker compose up --build -d --wait --wait-timeout 300
```

Both commands use the same Compose project, `closet`.

## First use

1. Open http://localhost:8081/user/register and create an account.
2. Sign in at http://localhost:8081/user/login.
3. Open the add-clothing page, upload an image, and wait for background removal and color analysis.
4. Select the clothing type and save the item to your closet.
5. Add more clothing items and use the matching page to find color combinations.

The seed script contains reference data only. Administrator accounts, astrologers, and daily lucky-color predictions must be added separately before those features have data to display.

## Database initialization and saved files

Startup happens automatically in this order:

1. MySQL and the Python API start; Compose waits for their health checks.
2. Spring Boot connects to `db:3306` and creates/updates tables using Hibernate.
3. Spring Boot executes `docker/init.sql` **after the tables exist**, before the application becomes ready.

The seed script supplies 4 clothing types, 11 lucky-color types, 3 color theories, and 47 color categories. It preserves existing rows and can run on every startup without duplicate primary-key errors. It does not create users, administrators, astrologers, or daily lucky-color predictions. Register a user through the website to start using your closet; prediction data must be entered separately.

MySQL data is stored in the `mysql_data` named volume. Processed clothing images are stored in `processed_images`. Both survive container restarts, rebuilds, and `docker compose down`.

The database uses username `root` and password `1234` for local development.

If you previously used the old database-only Compose setup, its database may be in an anonymous volume. This setup creates a new named volume; export/import your old database separately if you need those records.

## Useful commands

Run these from the project root (or the `docker` directory):

```bash
# Check service health
docker compose ps

# Follow startup/application logs
docker compose logs -f

# Stop containers while keeping database records and processed images
docker compose down

# Start again after changing code
docker compose up --build -d --wait --wait-timeout 300

# Open a database shell
docker compose exec db mysql -uroot -p clothing_db
```

Backend health is available at http://localhost:5000/health. The AI endpoints are `POST /cloth/remove-background`, `POST /cloth/classify-color`, and `POST /cloth/match-colors` on port 5000.

## Troubleshooting

- **A service fails to become healthy:** run `docker compose ps -a`, then inspect the affected service with `docker compose logs --tail=100 frontend`, `backend`, or `db`. Fix the reported issue and rerun the startup command.
- **A port is already allocated:** stop the program using host port `8081`, `5000`, or `33071` before starting this stack. This includes any Spring Boot, Flask, or database container you started manually.
- **The first build cannot download dependencies or the model:** check internet access and rerun `docker compose up --build -d --wait --wait-timeout 300`.
- **Clothing images do not load on another device:** configure `IMAGE_BASE_URL` as described below; `localhost` refers to the device opening the website.

`docker compose down` keeps saved data. Adding `--volumes` deletes this stack's database and processed-image volumes; avoid that option when you want to keep your closet.

## Access from another device

By default, browser image URLs use `http://localhost:5000/no_bg/`. If you open the website from another device, set `IMAGE_BASE_URL` to the Docker host's reachable address, including the trailing slash, before starting:

```bash
IMAGE_BASE_URL=http://192.168.1.10:5000/no_bg/ docker compose up --build -d --wait --wait-timeout 300
```

Open `http://192.168.1.10:8081` on that device. Spring Boot always calls Python internally through `http://backend:5000`; the public image URL is used by the browser.

## Optional: run application code without Docker

For development, you can run only MySQL in Docker:

```bash
docker compose up -d --wait db
```

In another terminal, start the Python API (Python 3.11):

```bash
cd api_backend
python -m venv venv
source venv/bin/activate
# Windows: venv\Scripts\activate
pip install -r requirements.txt
python app.py
```

Start Spring Boot with Java 21 in a separate terminal:

```bash
cd cloth
bash mvnw spring-boot:run
# Windows: mvnw.cmd spring-boot:run
```

After Spring Boot creates the tables, seed them from the project root:

```bash
docker compose exec -T db mysql --default-character-set=utf8mb4 -uroot -p1234 clothing_db < docker/init.sql
```

Automatic seeding is configured in Compose for the containerized frontend; this manual step is only needed when running Spring Boot outside Docker. In this mode, rembg downloads its model on the first background-removal request.

## Project structure

```text
compose.yaml                 # Root entry point for the complete Docker stack
docker/docker-compose.yaml   # Services, networking, health checks, and volumes
docker/init.sql              # Reference data, applied after table creation
cloth/                       # Spring Boot application, JSP views, and static assets
api_backend/                 # Flask API and image/color-processing modules
```

## License and Acknowledgments

- Built for the Final Project.
