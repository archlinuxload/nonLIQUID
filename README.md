<div align="center">
<p>
    <img width="128" src="icon.png" alt="nonLIQUID Launcher">
</p>

# nonLIQUID Launcher

A custom Minecraft launcher fork for **nonLIQUID**.

[Repository](https://github.com/archlinuxload/nonLIQUID) |
[Issues](https://github.com/archlinuxload/nonLIQUID/issues)
</div>

## Credits

- **arch linux load** — fork, branding and direction
- **CCBlueX / LiquidBounce** — upstream launcher ([LiquidLauncher](https://github.com/CCBlueX/LiquidLauncher)) and client base (GPL-3.0)
- **OpenCode** — rebrand, icon integration and build work

## Installation

Download the Windows installer (`.exe`) or Linux/macOS build from [releases](https://github.com/archlinuxload/nonLIQUID/releases).

## Screenshots

<table>
  <tr>
    <td><img src="gh_assets/screenshot-1.png" alt="Login screen"></td>
    <td><img src="gh_assets/screenshot-2.png" alt="Home screen"></td>
  </tr>
  <tr>
    <td><img src="gh_assets/screenshot-3.png" alt="Build and mod selection"></td>
    <td><img src="gh_assets/screenshot-4.png" alt="Settings"></td>
  </tr>
  <tr>
    <td><img src="gh_assets/screenshot-5.png" alt="Client log"></td>
  </tr>
</table>

## Issues

Report bugs and missing features [here](https://github.com/archlinuxload/nonLIQUID/issues).

## License

This project is subject to the [GNU General Public License v3.0](LICENSE). This does only apply for source code located directly in this clean repository. During the development and compilation process, additional source code may be used to which we have obtained no rights. Such code is not covered by the GPL license.

You are allowed to use, share and modify this project entirely or partially for free. If you use ANY code from the source, you must disclose the source code of your modified work and license it under the GPL.

## Icons

We use [Clarity Line Icons](https://www.svgrepo.com/collection/clarity-line-icons/) for this project.

## Compile it yourself!

nonLIQUID Launcher uses Tauri and Rust; install [Rust](https://www.rust-lang.org/learn/get-started), Node.js and [bun](https://bun.sh).

```sh
git clone https://github.com/archlinuxload/nonLIQUID
cd nonLIQUID/ui
bun install && bun run build
bun run launcher dev    # start the launcher
bun run launcher build  # or build an installer
```
