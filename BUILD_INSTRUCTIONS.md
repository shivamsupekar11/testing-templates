# Build Instructions for Client Distribution Package

This document explains how to build the client distribution package that can be delivered to clients for running automation tests.

## Prerequisites

- **Maven 3.6+** installed and configured
- **Java 17+** JDK installed
- All project dependencies available (including `lib/framework-1.1.1-SNAPSHOT.jar`)

## Building the Client Package

1. **Clean and compile the project:**
```bash
mvn clean compile
```

2. **Compile test classes:**
```bash
mvn test-compile
```

3. **Package the client distribution:**
```bash
mvn clean package -DskipTests
```

This will create the client package in:
```
target/eros-automation-tests/
```

The package includes:
- All compiled test classes (as JAR)
- All dependencies in `lib/` directory
- `testng.xml` configuration file
- `config.properties` configuration file
- `run-tests.sh` (Mac/Linux execution script)
- `run-tests.bat` (Windows execution script)
- `CLIENT_README.md` (client documentation)

## Creating ZIP Distribution

After building, you can also create a ZIP archive:

```bash
mvn package
```

The assembly plugin will automatically create:
```
target/eros-automation-tests.zip
```

## Package Structure

The generated client package structure:

```
target/eros-automation-tests/
├── lib/
│   ├── [all dependency JARs]
│   ├── LogixTestNG-1.0-SNAPSHOT-tests.jar
│   └── framework-1.1.1-SNAPSHOT.jar
├── testng.xml
├── config.properties
├── run-tests.sh
├── run-tests.bat
└── CLIENT_README.md
```

## Delivering to Client

1. **Build the package:**
```bash
mvn clean package
```

2. **Locate the ZIP file:**
```
target/eros-automation-tests.zip
```

3. **Extract and verify contents:**
   - Unzip the package
   - Verify all JARs are in `lib/` directory
   - Verify `testng.xml` and `config.properties` are present
   - Verify execution scripts are present

4. **Send to client:**
   - Share the ZIP file or the extracted directory
   - Include instructions to read `CLIENT_README.md`

## Testing the Package Locally

Before delivering to client, test the package:

1. Extract or use the built package from `target/eros-automation-tests/`
2. Navigate to the directory
3. Run the appropriate script:
   - **Mac/Linux:** `./run-tests.sh`
   - **Windows:** `run-tests.bat`
4. Verify tests execute and reports are generated

## Troubleshooting Build Issues

### Framework JAR Not Found

Ensure `lib/framework-1.1.1-SNAPSHOT.jar` exists in the project root `lib/` directory.

### Test Classes Not Included

Verify that `mvn test-compile` completes successfully. Check `target/test-classes/` for compiled test classes.

### Assembly Plugin Errors

If assembly fails:
- Check `assembly.xml` syntax
- Verify all referenced files/directories exist
- Check Maven logs for specific errors

## Notes

- The client package does **NOT** include source code
- All test logic is compiled into JAR files
- Clients can modify `testng.xml` to enable/disable specific tests
- Clients can modify `config.properties` for configuration changes
