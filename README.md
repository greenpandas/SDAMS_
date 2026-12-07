# Self Defence Academy Management System (SDAMS)

SDAMS is a Java desktop application for a Level 2 object-oriented development
assignment. It models the day-to-day work of a self-defence academy using Java
Swing and UTF-8, pipe-delimited text files. It has six role-specific dashboards
and is intended for coursework demonstrations, not production use.

## Features by role

| Role | Current features |
|---|---|
| Manager | Manage administrator accounts; view staff and payment reports; export visible report rows to CSV. |
| Administrator | Manage instructor, facilities officer, attendance officer and student accounts; view payment records. |
| Instructor | Manage own class schedule, report facility issues, view issue updates and received ratings. |
| Student | Book, reschedule or cancel classes; record simulated payments; rate an instructor after eligible attendance; view own records. |
| Facilities Officer | Manage equipment inventory, identify low stock, export the stock report, and update recorded facility issue status and remarks. |
| Attendance Officer | Record or correct attendance for registered students; search and export records in the Attendance Attendance tab. |

Each role has a dashboard overview with centered, vertically arranged summary bars.
Tables have fixed column order and widths
that adapt to their contents and available space; use the horizontal scrollbar
when a table is wider than its window. Hover over a cell to see its full value
if it is clipped. When a form has invalid input or a save fails, its values
remain available so they can be corrected or retried.

## Coursework concepts and workflows

- **OOP:** `User` is an abstract superclass with six role subclasses.
  Role-specific methods are overridden and authentication returns a `User`
  reference. Models also represent associations between bookings, classes,
  students, instructors, payments, ratings and attendance.
- **Class workflow:** an instructor schedules a class; a student books and pays;
  the administrator and manager can view the payment; an attendance officer
  records attendance; an eligible student can then rate the instructor.
- **Facility workflow:** an instructor reports an issue; a facilities officer
  updates its status and remarks; the instructor can view those updates.

## Requirements

- Java Development Kit (JDK) 17 or newer
- No external libraries or database required
- Apache Ant for command-line builds (NetBeans supplies its own Ant support)

## Open in NetBeans

1. In NetBeans, choose **File → Open Project**.
2. Select the SDAMS project folder containing `build.xml`.
3. If prompted, select a JDK 17 or newer for the project.
4. Choose **Run Project** to launch the application.

The project uses NetBeans' Java with Ant project format and adds no runtime
libraries. Keep `data/` in the project root so the application can read and
update its text files.

## Compile and run

Run these commands from the project root:

```sh
ant clean jar
java -jar dist/SDAMS.jar
```

The application creates `data/` and any missing data files on first launch.

## Demonstration accounts

| Role | Username | Password |
|---|---|---|
| Manager | `manager` | `1` |
| Administrator | `admin` | `2` |
| Instructor | `instructor` | `3` |
| Student | `student` | `4` |
| Facilities Officer | `facilities` | `5` |
| Attendance Officer | `attendance` | `6` |

These are sample coursework credentials, not secure production passwords.
Successful login shows the username, user ID and role before opening the dashboard.
After logout is confirmed, a message identifies the role being logged out.

## Project layout

For a detailed file-by-file and workflow explanation, see
[`documentation/CODE_ANALYSIS.md`](documentation/CODE_ANALYSIS.md).

```text
src/sdams/                 Application entry point
src/sdams/model/           Role hierarchy and academy models
src/sdams/repository/      Plain-text persistence
src/sdams/service/         Authentication and validation
src/sdams/view/            Swing login and role dashboards
src/sdams/util/            Swing styling and CSV export
data/                      Pipe-delimited UTF-8 records
screenshots/               Reserved for coursework evidence
documentation/             Reserved for coursework documentation
test/                      Focused UI layout and workflow checks
```

## Data files

The application reads and writes `data/` relative to its working directory:

| File | Records |
|---|---|
| `users.txt` | Login accounts and roles |
| `classes.txt`, `bookings.txt` | Classes and student bookings |
| `payments.txt`, `ratings.txt` | Simulated payments and instructor ratings |
| `equipment.txt`, `facility_issues.txt` | Inventory and reported problems |
| `attendance.txt` | Attendance linked to bookings |

Records use one line each, with `|` between fields. The application rejects
entered delimiters and line breaks and ignores lines with the wrong number of
fields when reading. **Back up `data/` before manual edits:** malformed lines
are not preserved when that file is subsequently updated. Missing files are
created automatically; if there are no readable users, sample records are
inserted into empty collections.

The bundled `data/` files include additional linked examples across all roles,
including completed and scheduled classes, bookings, payments, attendance,
ratings, equipment and facility issues. Existing installations retain their
own data and do not automatically receive the additional bundled records.

## Current limitations

- Passwords are stored in plain text and may appear in account tables. Use only
  demonstration data; this application is not suitable for real credentials.
- Payments are simulated. There is no payment gateway, automatic refund or
  financial reconciliation. A booking with a payment record cannot be
  rescheduled.
- Reports use a general text search rather than all of the rubric's dedicated
  role, status, month, year and date filters. Revenue totals count payment
  records; bookings without a payment record are not included as pending.
- File access is designed for a local coursework demonstration; simultaneous
  application instances do not coordinate writes. There is no database,
  networking, automated backup, email, SMS or PDF export.
- Sample classes have fixed dates. Create future classes when demonstrating
  bookings, and record attendance on or after the class date.

## Troubleshooting

- If `javac` is not found, install a JDK (17 or later) and ensure its `bin` directory is on `PATH`.
- Run the commands from the project root so the relative `data/` folder is found.
- If a text file was edited manually, check that its fields are pipe-delimited and contain the expected number of values.
- Close and reopen the application after restoring or replacing data files.

## Main class

`sdams.Main`
