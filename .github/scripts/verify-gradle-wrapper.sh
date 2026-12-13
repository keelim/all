#!/bin/sh
set -eu

root_wrapper=gradle/wrapper/gradle-wrapper.properties
build_logic_wrapper=build-logic/gradle/wrapper/gradle-wrapper.properties

property() {
  awk -v prefix="$1=" '
    index($0, prefix) == 1 { count++; value = substr($0, length(prefix) + 1) }
    END {
      if (count != 1 || value == "") exit 1
      print value
    }
  ' "$2"
}

for key in distributionUrl distributionSha256Sum; do
  for wrapper in "$root_wrapper" "$build_logic_wrapper"; do
    if ! value=$(property "$key" "$wrapper"); then
      printf 'Expected one non-empty %s in %s\n' "$key" "$wrapper" >&2
      exit 1
    fi
    if [ "$key" = distributionSha256Sum ] &&
      ! printf '%s\n' "$value" | grep -Eq '^[[:xdigit:]]{64}$'; then
      printf 'Invalid SHA-256 in %s\n' "$wrapper" >&2
      exit 1
    fi
    if [ "$wrapper" = "$root_wrapper" ]; then
      root_value=$value
    elif [ "$value" != "$root_value" ]; then
      printf '%s differs between %s and %s\n' "$key" "$root_wrapper" "$build_logic_wrapper" >&2
      exit 1
    fi
  done
done

printf '%s\n' 'Gradle Wrapper URLs and SHA-256 checksums agree.'
