<div align="center">
<p>
    <img width="128" src="nonliquid.ico" alt="nonLIQUID">
</p>

[Repository](https://github.com/archlinuxload/nonLIQUID) |
[Issues](https://github.com/archlinuxload/nonLIQUID/issues)
</div>

**nonLIQUID** is a fork of [LiquidBounce](https://github.com/CCBlueX/LiquidBounce) for Minecraft **1.21.11** (Fabric), trimmed and optimized.

## Credits

- **arch linux load** — fork, branding and direction
- **CCBlueX / LiquidBounce** — upstream client and base codebase ([GPL-3.0](https://github.com/CCBlueX/LiquidBounce))
- **OpenCode** — rename, icon integration and optimization work

## issues

Report bugs and missing features [here](https://github.com/archlinuxload/nonLIQUID/issues).

## License

This project is subject to the [GNU General Public License v3.0](https://www.gnu.org/licenses/gpl-3.0.en.html). This
does only apply for source code located directly in this clean repository. During the development and compilation
process, additional source code may be used to which we have obtained no rights. Such code is not covered by the GPL
license.

For those who are unfamiliar with the license, here is a summary of its main points. This is by no means legal advice
nor legally binding.

*Actions that you are allowed to do:*

- Use
- Share
- Modify

*If you do decide to use ANY code from the source:*

- **You must disclose the source code of your modified work and the source code you took from this project. This means
  you are not allowed to use code from this project (even partially) in a closed-source (or even obfuscated)
  application.**
- **Your modified application must also be licensed under the GPL**

## Setting up a Workspace

nonLIQUID uses Gradle; to make sure that it is installed properly, you can
check [Gradle's website](https://gradle.org/install/). It also requires [Node.js](https://nodejs.org) to be installed for
the [theme](src-theme).

1. Clone the repository using `git clone https://github.com/archlinuxload/nonLIQUID.git`.
2. CD into the local repository. (`cd nonLIQUID`)
3. Run `./gradlew genSources` for better development experience (Optional).
4. Open the folder as a Gradle project in your preferred IDE.
5. Run the client. (`./gradlew runClient`)

## Additional libraries

### Mixins

Mixins can be used to modify classes at runtime before they are loaded. nonLIQUID uses it to inject its code into the
Minecraft client. This way, none of Mojang's copyrighted code is shipped. If you want to learn more about it, check out
its [Documentation](https://docs.spongepowered.org/5.1.0/en/plugin/internals/mixins.html).

## Contributing

Contributions are welcome. Feel free to make changes to nonLIQUID's source code and submit a pull request.
