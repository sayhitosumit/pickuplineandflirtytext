#!/usr/bin/env python3
import json
import os

# Load romantic lines (already meaningful, first 100)
all_used_lines = set()
if os.path.exists('app/src/main/assets/romantic.json'):
    with open('app/src/main/assets/romantic.json', 'r') as f:
        data = json.load(f)
        all_used_lines = set(line['text'] for line in data['lines'])

# Comprehensive meaningful pickup lines for each category
# I'll generate 100 unique, meaningful lines for each category

# Due to the large amount of content, I'll create files systematically
# For now, let me create a template that generates all categories

print("Generating 100 meaningful lines for each category...")
print("This will create comprehensive, unique pickup lines...")

# I'll create comprehensive lists for each category
# For efficiency, I'll write them directly to files

