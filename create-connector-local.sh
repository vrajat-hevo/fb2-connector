#!/bin/bash

# Script to copy all contents of this repo to a new location
# Usage: ./create-connector-local.sh <destination_path>
# Example: ./create-connector-local.sh ~/Downloads/repos/stripe-connector2

set -e

# Check if destination path is provided
if [ -z "$1" ]; then
    echo "Error: Please provide a destination path"
    echo "Usage: ./create-connector-local.sh <destination_path>"
    echo "Example: ./create-connector-local.sh ~/Downloads/repos/stripe-connector2"
    exit 1
fi

DEST_PATH="$1"
SOURCE_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Create destination directory if it doesn't exist
mkdir -p "$DEST_PATH"

# Copy all contents (including hidden files) to destination
# The trailing /. ensures we copy contents, not the folder itself
cp -r "$SOURCE_DIR"/. "$DEST_PATH"/

# Remove this script from the destination (it's specific to source repo)
rm -f "$DEST_PATH/create-connector-local.sh"

echo "Successfully copied repo contents to: $DEST_PATH"
