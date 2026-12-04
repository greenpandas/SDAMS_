# Self Defence Academy Management System (SDAMS)

A beginner-friendly Java Swing desktop application for managing academy users, classes, bookings, simulated payments, ratings, equipment, facility issues, and attendance. Data is stored in UTF-8 pipe-delimited text files.

## Requirements

- Java Development Kit (JDK) 17 or newer
- No external libraries or database required

## Open in NetBeans

1. In NetBeans, choose **File → Open Project**.
2. Select the SDAMS project folder containing `pom.xml`.
3. If prompted, select a JDK 17 or newer for the project.
4. Choose **Run Project** to launch the application.

The project uses Maven only to describe and build the application; it adds no
runtime libraries. Keep `data/` in the project root so the application can
read and update its text files.

## Compile and run

Run these commands from the project root:

```sh
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out sdams.Main
```

The application creates `data/` and any missing data files on first launch.

## Demonstration accounts

| Role | Username | Password |
|---|---|---|
| Manager | `manager` | `Manager123` |
| Administrator | `admin` | `Admin123` |
| Instructor | `instructor` | `Instructor123` |
| Student | `student` | `Student123` |
| Facilities Officer | `facilities` | `Facilities123` |
| Attendance Officer | `attendance` | `Attendance123` |

These are sample coursework credentials, not secure production passwords.

## Project layout

```text
src/sdams/                 Application entry point
src/sdams/model/           User role hierarchy
src/sdams/repository/      Plain-text persistence
src/sdams/service/         Authentication and validation
src/sdams/view/            Swing login and role dashboards
src/sdams/util/            Swing styling and CSV export
data/                      Pipe-delimited UTF-8 records
screenshots/               Reserved for coursework evidence
documentation/             Reserved for coursework documentation
```

## Data files

The application reads and writes relative to the project directory in `data/`. The delimiter is `|`; entered text containing that delimiter is rejected. Keep backups of this folder before manually editing records. Invalid record lines are ignored safely when loading.

## Troubleshooting

- If `javac` is not found, install a JDK (17 or later) and ensure its `bin` directory is on `PATH`.
- Run the commands from the project root so the relative `data/` folder is found.
- If a text file was edited manually, check that its fields are pipe-delimited and contain the expected number of values.
- Close and reopen the application after restoring or replacing data files.

## Main class

`sdams.Main`
