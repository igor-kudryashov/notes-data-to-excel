#!/bin/bash

# ==============================================================================
# Launcher for export2excel-0.0.1-SNAPSHOT.jar on Linux and macOS
# ==============================================================================

# --- 1. Save original environment variables ---
OLD_PATH="$PATH"
OLD_LD_LIBRARY_PATH="$LD_LIBRARY_PATH"
OLD_DYLD_LIBRARY_PATH="$DYLD_LIBRARY_PATH"
OLD_NOTES_EXEC_DIR="$Notes_ExecDirectory"

# --- 2. Locate Notes installation ---
NOTES_HOME=""

# Common Linux installation paths
LINUX_PATHS=(
    "/opt/ibm/notes"
    "/opt/ibm/lotus"
    "/opt/hcl/notes"
    "/opt/hcl/domino"
)

# Common macOS installation paths
MAC_PATHS=(
    "/Applications/HCL Notes.app"
    "/Applications/IBM Notes.app"
    "/Applications/Notes.app"
)

if [[ "$OSTYPE" == "darwin"* ]]; then
    # macOS
    for path in "${MAC_PATHS[@]}"; do
        if [ -d "$path" ]; then
            NOTES_HOME="$path"
            break
        fi
    done
else
    # Linux
    for path in "${LINUX_PATHS[@]}"; do
        if [ -d "$path" ]; then
            NOTES_HOME="$path"
            break
        fi
    done
fi

if [ -z "$NOTES_HOME" ]; then
    echo "Error: IBM/HCL Notes installation was not found." >&2
    echo "Please install Notes or set NOTES_HOME manually." >&2
    exit 1
fi

echo "Found Notes installation: $NOTES_HOME"

# --- 3. Set Notes and Java paths depending on OS ---
if [[ "$OSTYPE" == "darwin"* ]]; then
    # macOS
    NOTES_BIN_DIR="$NOTES_HOME/Contents/MacOS"

    if [ -x "$NOTES_HOME/Contents/jre/bin/java" ]; then
        JAVA_EXEC="$NOTES_HOME/Contents/jre/bin/java"
    elif [ -x "$NOTES_HOME/Contents/MacOS/jvm/bin/java" ]; then
        JAVA_EXEC="$NOTES_HOME/Contents/MacOS/jvm/bin/java"
    else
        JAVA_EXEC="java"
        echo "Warning: Bundled Java was not found. Using system Java." >&2
    fi

    export DYLD_LIBRARY_PATH="$NOTES_BIN_DIR:$DYLD_LIBRARY_PATH"
    export LD_LIBRARY_PATH="$NOTES_BIN_DIR:$LD_LIBRARY_PATH"
    export Notes_ExecDirectory="$NOTES_BIN_DIR"
else
    # Linux
    NOTES_BIN_DIR="$NOTES_HOME"

    if [ -x "$NOTES_HOME/jvm/bin/java" ]; then
        JAVA_EXEC="$NOTES_HOME/jvm/bin/java"
    elif [ -x "$NOTES_HOME/framework/rcp/eclipse/plugins/com.ibm.rcp.j2se.linux.x86_1.5.0.SR4-200707311521/jre/bin/java" ]; then
        JAVA_EXEC="$NOTES_HOME/framework/rcp/eclipse/plugins/com.ibm.rcp.j2se.linux.x86_1.5.0.SR4-200707311521/jre/bin/java"
    else
        JAVA_EXEC="java"
        echo "Warning: Bundled Java was not found. Using system Java." >&2
    fi

    export LD_LIBRARY_PATH="$NOTES_BIN_DIR:$LD_LIBRARY_PATH"
    export Notes_ExecDirectory="$NOTES_BIN_DIR"
fi

export PATH="$NOTES_BIN_DIR:$PATH"

# --- 4. Run the Java application ---
echo "Starting export2excel..."
"$JAVA_EXEC" -Xms128m -Xmx512m \
    -Djava.library.path="$NOTES_BIN_DIR" \
    -jar export2excel-0.0.1-SNAPSHOT.jar \
    -config "$1" "$2"

JAVA_EXIT_CODE=$?

# --- 5. Restore original environment variables ---
export PATH="$OLD_PATH"
export LD_LIBRARY_PATH="$OLD_LD_LIBRARY_PATH"
export DYLD_LIBRARY_PATH="$OLD_DYLD_LIBRARY_PATH"
export Notes_ExecDirectory="$OLD_NOTES_EXEC_DIR"

exit $JAVA_EXIT_CODE