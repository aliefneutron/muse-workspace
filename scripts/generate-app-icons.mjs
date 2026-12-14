// Copyright 2026 Alief Neutron. Licensed under Apache-2.0.
// Preserve the user-supplied source; generate square icons without cropping wings.
import { copyFileSync } from 'node:fs';
import { spawnSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';
const root = fileURLToPath(new URL('../', import.meta.url));
const cli = fileURLToPath(new URL('../node_modules/@tauri-apps/cli/tauri.js', import.meta.url));
const result = spawnSync(process.execPath, [cli, 'icon', 'src-tauri/icons/icon.json', '--fit', 'contain'], {
  cwd: root, stdio: 'inherit',
});
if (result.status !== 0) throw Error('Icon generation failed');
copyFileSync(new URL('../src-tauri/icons/ios/AppIcon-512@2x.png', import.meta.url),
  new URL('../public/logos/app-logo.png', import.meta.url));
