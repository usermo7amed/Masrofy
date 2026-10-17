#!/usr/bin/env python3
from pathlib import Path
import re
import sys

root = Path(__file__).resolve().parents[1]
errors = []

build = (root / 'app' / 'build.gradle.kts').read_text(encoding='utf-8')
if 'androidx.room3:room3-runtime:3.0.1' not in build:
    errors.append('Room 3.0.1 runtime is not pinned')
if 'androidx.sqlite:sqlite-bundled:2.7.0' not in build:
    errors.append('Bundled SQLite 2.7.0 is not pinned')
if 'com.google.devtools.ksp' not in build:
    errors.append('KSP plugin is missing')
if 'androidx.room3' not in (root / 'build.gradle.kts').read_text(encoding='utf-8'):
    errors.append('Room 3 Gradle plugin is missing')

for path in root.glob('app/src/**/*.kt'):
    text = path.read_text(encoding='utf-8')
    if 'androidx.room.' in text:
        errors.append(f'Legacy Room 2 package found: {path}')
    if 'SupportSQLite' in text:
        errors.append(f'SupportSQLite API found: {path}')

migrator = (root / 'app/src/main/java/com/masrofy/app/data/migration/LegacyStateRoomMigrator.kt').read_text(encoding='utf-8')
for required in ['withWriteTransaction', 'sourceSha256', 'قاعدة البيانات ليست فارغة', 'verify(state)']:
    if required not in migrator:
        errors.append(f'Migration safety rule missing: {required}')

if errors:
    print('K2 structure audit: FAIL')
    for error in errors:
        print(f'- {error}')
    sys.exit(1)

print('K2 structure audit: PASS')
