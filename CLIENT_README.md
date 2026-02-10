# Eros Automation Test Suite - Client Package

This package contains the compiled test automation suite for the Eros website. The test suite can be executed directly without requiring access to source code.

## Prerequisites

- **Java 17 or higher** must be installed on your system
- **Chrome browser** (or other browsers as configured) must be installed
- **Web drivers** will be automatically managed by the test framework

### Verify Java Installation

**Windows:**
```cmd
java -version
```

**Mac/Linux:**
```bash
java -version
```

You should see output showing Java version 17 or higher.

## Package Contents

```
eros-automation-tests/
├── lib/                    # All required JAR files and dependencies
├── testng.xml             # Test suite configuration
├── config.properties      # Test configuration properties
├── run-tests.sh           # Execution script for Mac/Linux
├── run-tests.bat          # Execution script for Windows
└── CLIENT_README.md       # This file
```

## Running the Tests

### On Windows

1. Open Command Prompt or PowerShell
2. Navigate to the `eros-automation-tests` directory
3. Run:
```cmd
run-tests.bat
```

### On Mac/Linux

1. Open Terminal
2. Navigate to the `eros-automation-tests` directory
3. Make the script executable (first time only):
```bash
chmod +x run-tests.sh
```
4. Run:
```bash
./run-tests.sh
```

## Test Reports

After test execution, reports will be generated in the `reports/` directory:

- **HTML Report**: `reports/AutomationSuite_[timestamp]/TestReport.html`
- **Screenshots**: `reports/AutomationSuite_[timestamp]/screenshots-v3/`

Open the HTML report in a web browser to view detailed test results.

## Scheduling Tests

### Windows Task Scheduler

1. Open **Task Scheduler**
2. Click **Create Basic Task**
3. Name it "Eros Automation Tests"
4. Set trigger (daily, weekly, etc.)
5. Choose **Start a program**
6. Set:
   - **Program/script**: `cmd.exe`
   - **Add arguments**: `/c "cd /d C:\path\to\eros-automation-tests && run-tests.bat"`
   - **Start in**: `C:\path\to\eros-automation-tests`

### Mac/Linux Cron

1. Open crontab editor:
```bash
crontab -e
```

2. Add a line for daily execution at 2:00 AM:
```
0 2 * * * cd /path/to/eros-automation-tests && ./run-tests.sh >> /path/to/eros-automation-tests/test.log 2>&1
```

3. For other schedules, modify the cron expression:
   - Every hour: `0 * * * *`
   - Every 6 hours: `0 */6 * * *`
   - Every day at midnight: `0 0 * * *`
   - Every Monday at 9:00 AM: `0 9 * * 1`

### Using CI/CD Tools

#### Jenkins

1. Create a new **Freestyle project**
2. Add **Build step** → **Execute shell** (or **Execute Windows batch command**)
3. Add command:
   ```bash
   cd /path/to/eros-automation-tests && ./run-tests.sh
   ```
4. Configure **Build Triggers** (cron schedule, webhook, etc.)
5. Add **Post-build Actions** → **Publish HTML reports** (point to `reports/*/TestReport.html`)

#### Azure DevOps

1. Create a new **Pipeline**
2. Add **Command Line** task:
   ```yaml
   - task: CmdLine@2
     inputs:
       script: 'cd $(System.DefaultWorkingDirectory)/eros-automation-tests && ./run-tests.sh'
   ```
3. Configure schedule in **Triggers** → **Scheduled**

#### GitHub Actions

Create `.github/workflows/automation-tests.yml`:
```yaml
name: Eros Automation Tests

on:
  schedule:
    - cron: '0 2 * * *'  # Daily at 2 AM UTC
  workflow_dispatch:  # Manual trigger

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Run Tests
        run: |
          cd eros-automation-tests
          chmod +x run-tests.sh
          ./run-tests.sh
      - name: Upload Test Reports
        uses: actions/upload-artifact@v3
        if: always()
        with:
          name: test-reports
          path: eros-automation-tests/reports/
```

## Configuration

### Modifying Test Configuration

Edit `config.properties` to modify:
- Report theme
- Report title
- Screenshot folder name

### Modifying Test Suite

Edit `testng.xml` to:
- Enable/disable specific test cases
- Change test execution order
- Modify test parameters

**Note:** Changes to `testng.xml` will affect which tests run. Uncomment/comment `<include>` tags to control test execution.

## Troubleshooting

### Java Not Found Error

- Ensure Java 17+ is installed
- Verify Java is in your system PATH
- Restart terminal/command prompt after installing Java

### Browser Driver Issues

- The framework uses Selenium WebDriver Manager
- ChromeDriver will be downloaded automatically if needed
- Ensure Chrome browser is installed

### Permission Denied (Mac/Linux)

```bash
chmod +x run-tests.sh
```

### Tests Not Executing

- Verify `testng.xml` exists in the same directory
- Check that `lib/` directory contains all JAR files
- Ensure Java version is 17 or higher

### Reports Not Generated

- Check that the `reports/` directory has write permissions
- Verify test execution completed (check exit code)

## Support

For issues or questions, contact your automation team or refer to the test execution logs.

## License

Copyright (c) 2025 Logituit. All rights reserved.
This software is provided solely for the use of Logituit and its authorized clients.
