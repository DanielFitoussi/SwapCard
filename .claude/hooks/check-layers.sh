#!/usr/bin/env bash
# PostToolUse hook for Edit and Write (A7, docs/architecture.md): domain/ is pure Kotlin.
# The file is already written when this runs; exit 2 sends the message to Claude, which must fix it.
# No jq: Git Bash on Windows does not ship it.

input=$(cat)

file=$(printf '%s' "$input" |
    grep -o '"file_path"[[:space:]]*:[[:space:]]*"[^"]*"' |
    head -n 1 |
    sed 's/^"file_path"[[:space:]]*:[[:space:]]*"//; s/"$//' |
    tr '\\' '/' |
    tr -s '/')

case "$file" in
    */app/src/main/java/com/danielfitoussi/swapcard/domain/*.kt) ;;
    *) exit 0 ;;
esac
[ -f "$file" ] || exit 0

app='com\.danielfitoussi\.swapcard\.'
outside='^import[[:space:]]+(android\.|androidx\.|com\.google\.firebase\.|io\.ktor\.)'

wrong=$(
    {
        grep -E "$outside" "$file"
        grep -E "^import[[:space:]]+$app" "$file" | grep -vE "^import[[:space:]]+${app}domain\."
    } | tr -d '\r'
)

[ -z "$wrong" ] && exit 0

{
    echo "domain/ is pure Kotlin (A7, docs/architecture.md)."
    echo "These imports in ${file##*/} do not belong there:"
    echo "$wrong"
    echo "Remove them. Put the Android, Firebase, Room or Ktor code in data/, behind a domain/ interface."
} >&2
exit 2
