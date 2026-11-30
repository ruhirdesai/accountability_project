# Accountability Alarm App

A Java-based alarm application that helps college students stay accountable for waking up on time.

## The Problem

College students often struggle to wake up for classes and exams without relying on their parents. Sleeping through alarms or repeatedly snoozing them can cause students to miss important commitments.

## How It Works

The Accountability Alarm App allows users to create alarms and assign an accountability partner. When an alarm goes off, the user has 15 seconds to confirm they are awake. If they do not respond, the program prints a simulated SMS addressed to their accountability partner.

The program saves alarm outcomes and allows users to view their wake-up history.

![System Diagram](docs/system-diagram.png)



## MVP Scope

- Set an alarm with a date, time, and label.
- Enter an accountability partner's phone number.
- Play a sound when the alarm time is reached.
- Allow the user to confirm they are awake.
- Print a simulated SMS if the user does not respond within 15 seconds.
- Save and restore alarms locally.

The working MVP runs in the terminal. The computer must stay awake and the program must remain running.

## Roadmap

### Completed

- [x] Create and list alarms with a date, time, label, and partner phone number.
- [x] Save alarms locally and restore them when the app starts.
- [x] Play an alarm sound and allow 15 seconds to confirm.
- [x] Save confirmed and missed outcomes.
- [x] Print a simulated SMS for missed alarms.
- [x] Create an HTML/CSS interface mockup.
- [x] Allow different accountability partners for individual alarms.
- [x] Show a history of missed alarms and successful wake-ups (Schedule feature).

### Planned

- [ ] Add recurring alarms for weekly class schedules.
- [ ] Allow partners to confirm they checked on the user.
- [ ] Add reminders for regular tasks.
- [ ] Integrate a real SMS notification service.
- [ ] Connect the visual interface to the Java application.

## Tech Stack

- Java for the program's logic.
- HTML and CSS for the interface mockup.
- Classes and ArrayLists to manage alarms.
- LocalDateTime to manage alarm dates and times.
- Thread and synchronization to check scheduled alarms while accepting user input.
- javax.sound.sampled to play WAV audio.
- BufferedReader, FileReader, and PrintWriter for file storage and input.
- Git and GitHub for version control.

## Setup and Run

### Requirements

- Java Development Kit (JDK)
- Git
- A terminal

### Installation

Clone the repository:

```bash
git clone https://github.com/ruhirdesai/accountability_project.git
cd accountability_project
```

Compile the Java files:

```bash
javac -d build src/Alarm.java src/Main.java
```

Run the application:

```bash
java -cp build Main
```

The app includes its alarm sound at `sounds/alarm.wav`. Partner notifications are simulated in the terminal, so no SMS account or API key is required.

Keep the program running and the computer awake until the alarm goes off.

## How to Use

1. Choose `1` to create an alarm. Enter a label, a 10-digit partner phone number, and a future date and time in `YYYY-MM-DDTHH:MM` format. Phone numbers can be entered with or without dashes.
2. Choose `2` to list alarms.
3. When the alarm rings, type `awake` and press Enter within 15 seconds.
4. Choose `4` to view confirmed and missed alarms.
5. Choose `3` to exit the program.

Alarms are automatically saved in `data/alarms.txt` and restored when the application starts.

## Example Input and Output

### Creating an Alarm

The following is an example of creating an alarm. When testing, enter a future date and time.

```text
Accountability Alarm App
1. Create an alarm
2. List alarms
3. Exit
4. View wake-up history

Choose an option: 1
Enter alarm label: Math Exam
Enter partner phone number: 202-555-0100
Enter alarm date and time (YYYY-MM-DDTHH:MM): 2026-12-01T08:00
Alarm created: Math Exam
```

### Successful Confirmation

```text
Alarm triggered: Math Exam
Type awake and press Enter within 15 seconds.
awake
Confirmed: Math Exam
```

### Missed Alarm

```text
Alarm triggered: Morning Class
Type awake and press Enter within 15 seconds.
Time expired: Morning Class
Simulated SMS to 202-555-0100: The user did not confirm they were awake for Morning Class.
```

### Wake-Up History

```text
Choose an option: 4
2026-12-01T08:00 - Math Exam - Confirmed
2026-12-01T09:00 - Morning Class - Missed
```

## Schedule Feature: Wake-Up History

After completing the MVP, I added wake-up history as an additional feature from the Schedule quadrant of my Eisenhower Matrix.

Option 4 displays completed alarms with their scheduled times, labels, and confirmation outcomes. Pending alarms are excluded from the history. Completed alarm outcomes are saved locally and remain available after restarting the program.

This feature was developed on the `codex/wake-up-history` branch.

## Changes From the Original Design

- Used a background Java Thread instead of ScheduledExecutorService to check alarm times.
- Used Java file readers and writers to store alarm information locally.
- Replaced real SMS notifications with simulated terminal messages to avoid external API dependencies.
- Created a separate HTML/CSS mockup instead of connecting a graphical interface to the Java application.
- Added persistent wake-up history after completing the MVP.

## Project Structure

- `src/`: Java source code.
- `tests/`: Test files.
- `docs/`: Project planning documents and system diagram.
- `mockup/`: HTML/CSS interface preview.
- `sounds/alarm.wav`: Bundled alarm sound.
- `data/alarms.txt`: Local alarm storage created when the first alarm is saved. This file is excluded from Git to keep partner phone numbers private.

## Project Limitations

- The application must remain running for alarms to trigger.
- The computer must remain awake.
- Partner notifications are simulated rather than sent as actual text messages.
- The HTML/CSS mockup is not connected to the Java application.

## Project Status

The terminal MVP is implemented and has been tested from a fresh clone. The HTML/CSS mockup demonstrates how the application could look with a visual interface.

## Demo

[Watch the video walkthrough](https://youtu.be/6uAg6K8eI8M)