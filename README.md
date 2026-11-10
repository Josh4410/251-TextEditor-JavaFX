
# Lightweight Text Editor with Syntax Highlighting

Built by Joshua Smith and Dinindu Jayasuriya as a pair project for 159.251 Software Engineering Design and Construction at Massey University. Graded 21.5 / 22.

Lightweight text editor built using **JavaFX** featuring **syntax highlighting**
for common source code files and basic support for opening/editing text documents<br>

- Create/edit **.txt** and many common source code formats
- Basic open support for **.rtf** and **.odt**
    - Note: graphics (e.g., embedded images) are **not** rendered

> **Note:** This README describes features and limitations; see the in-app documentation for full details.

## Features

- Syntax highlighting (for supported file types)
- Open / edit/ save text-based files
- Theme configurations via YAML (fonts/colours/caret/highlight)
- Automated build + testing via Maven
- Metrics reports generated into 'reports/' (via Maven CK plugin)

For full feature list and limitations, open the application and go to: <br>
**Help -> Help** 

---

## Getting started 

### Prerequisites
- **Java JDK 17+**
- **Maven**

### Build & Test

**Clone the repository**
``` bash
git clone https://github.com/Josh4410/251-TextEditor-JavaFX
cd 251-TextEditor-JavaFX
```
Building and testing:
``` bash
mvn clean verify
 ```
To run the application:
``` bash
mvn javafx:run
 ```

#### How to Load and Run Docker:
> Note: The Docker image is primarily intended for reproducible builds and CI-style environments.

The Dockerfile forces a Linux AMD64 image. When running Docker on **macOS ARM**, a 
platform mismatch warning is expected.

Build using Headless mode: 
```bash
docker build -t javafx-text-editor .
```
Run Container using:
```bash
docker run -it --rm javafx-text-editor
```
The container runs in **headless mode** and is **not intended for regular interactive GUI use**.

> Experimental: GUI forwarding may be possible with additional X11 / Wayland setup,
> but this is not officially supported or documented.


## Compatibility:
Designed and tested on:
- **Windows (x86-64)**
- macOS (ARM)

Notes:
- **Windows ARM:** requires an x86-64 JDK under emulation
- **macOS Intel (x86-64):** not tested (x86 profile exists but is unverified)
- **Linux ARM (aarch64):** not supported 

## Configuration:
Theme and editor settings are defined using YAML files located in:
`src/main/resources`

These files control:
- font family and size
- background and foreground colors
- syntax highlighting and caret colors

Multiple configuration files are included to support different themes.


## Metrics (Optional):

Static analysis metrics are generated via the Maven CK plugin.

Reports are written to:
`reports/`

These are automatically updated when running:
```bash
mvn clean verify 
```


## Known Issues:
- Rare UI issue: after opening a new window, a large gap may appear between the menu bar and the text area.

**Workaround:** close the affected window and open a new one. 



## License

This project is licensed under the **MIT License.** 
See the [LICENSE](LICENSE) file for details.