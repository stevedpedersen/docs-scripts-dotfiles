#!/usr/bin/env bash

# ./rename_pkg.sh org.apache.camel org.myorg.myproj ./src --dry-run
# ./rename_pkg.sh org.apache.camel org.myorg.myproj ./src


set -Eeuo pipefail

if [[ $# -lt 2 ]]; then
  echo "Usage: $0 <from.package> <to.package> [rootdir] [--dry-run]"
  exit 1
fi

FROM="$1"       # e.g. org.apache.camel
TO="$2"         # e.g. org.myorg.myproj
ROOT="${3:-.}"  # default current dir
DRYRUN=0

[[ "${*: -1}" == "--dry-run" ]] && DRYRUN=1

FROM_PATH="${FROM//./\/}"
TO_PATH="${TO//./\/}"

echo "Replacing package prefix:"
echo "  FROM: $FROM ($FROM_PATH)"
echo "    TO: $TO ($TO_PATH)"
echo " ROOT : $ROOT"
[[ $DRYRUN -eq 1 ]] && echo "[Dry-run only]"

# 1. Move directories
find "$ROOT" -type d -path "*/$FROM_PATH" | while read -r SRC; do
  DEST="${SRC/$FROM_PATH/$TO_PATH}"
  echo "Dir: $SRC -> $DEST"
  if [[ $DRYRUN -eq 0 ]]; then
    mkdir -p "$(dirname "$DEST")"
    mv "$SRC" "$DEST"
  fi
done

# 2. Update package/import lines in Java files
find "$ROOT" -type f -name "*.java" | while read -r FILE; do
  if grep -Eq "^(package|import) $FROM(\.|;)" "$FILE"; then
    echo "Update: $FILE"
    if [[ $DRYRUN -eq 0 ]]; then
      sed -i "s#^\(package\|import\) $FROM#\1 $TO#g" "$FILE"
    fi
  fi
done

echo "Done."
