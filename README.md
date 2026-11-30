# allyas

A command aliasing tool using symlinks and S-expression configuration.

![image](./ally.png)

## SYNOPSIS

**ally** [*command*]

## DESCRIPTION

**ally** provides command aliasing through symlinks. Commands are defined in an S-expression configuration file and executed when the binary is invoked under different names.

The tool operates in three modes:

- **ally**: Display help
- **shim**: Create symlinks for all configured aliases  
- *alias*: Execute configured command (any other name)

## CONFIGURATION

Set the **ALLY_CONF** environment variable to specify the configuration file path.

Configuration uses S-expression syntax:

```lisp
(config
  (alias "ll" "ls -la")
  (alias "gs" "git status")
  (alias "gc" "git commit"))
```

## ENVIRONMENT

**ALLY_CONF**
: Path to configuration file (required)

**ALLY_SHIM_DIR**  
: Directory for symlink creation (required for automatic symlink creation)

**ALLY_VERBOSE**
: Enable verbose output when set to "true"

**SHELL**
: Shell to use for command execution (default: sh)

## USAGE

1. Create configuration file:
   ```bash
   export ALLY_CONF=/path/to/config.conf
   ```

2. Place executable in your `$PATH`:
   ```bash
   mv ally ~/bin/ # if you have ~/bin in your $PATH
   ```

3. Create symlinks:
   ```bash
   export ALLY_SHIM_DIR=/path/to/shims
   ally shim
   ```

4. Use aliases:
   ```bash
   ll /etc
   gs
   gc -m "commit message"
   ```

## EXIT STATUS

**0**: Success  
**1**: Configuration error or unknown command  
**127**: Command not found  

Other exit codes are propagated from executed commands.

## EXAMPLES

Configuration with arguments:
```lisp
(config
  (alias "build" "pnpm run build")
  (alias "docker-ps" "docker ps --format table"))
```

Execution passes additional arguments:
```bash
build         # Executes: pnpm run build
docker-ps -a  # Executes: docker ps --format table '-a'
```

## WORKS WELL WITH DIRENV(1)

It works well with [direnv](https://direnv.net).

Configure `.envrc` like this:

```sh
export ALLY_CONF=$(pwd)/.allyconf
export ALLY_SHIM_DIR=$(pwd)/.aliases
PATH=${PATH}:$ALLY_SHIM_DIR
```

Then prepare configuration file:
```lisp
(config
  ...)
```

Finally set symlink and it works well:

```sh
ally shim
```

## INSTALLATION

Download a prebuilt binary from the [Releases](https://github.com/windymelt/allyas/releases) page. Binaries are available for:

- `x86_64-linux`
- `aarch64-linux`
- `x86_64-macos`
- `aarch64-macos`

The Linux binaries are statically linked against musl and run on any distribution.

```sh
# Example: download the latest Linux x86_64 binary. The file keeps its release
# name (ally-<version>-x86_64-linux) so that it can be verified first.
url=$(curl -sL https://api.github.com/repos/windymelt/allyas/releases/latest \
  | grep -o 'https://[^"]*ally-[^"]*x86_64-linux')
curl -fLO "$url"
file=$(basename "$url")
```

Optionally [verify](#verifying-a-download) `"$file"` now, then install it as
`ally`:

```sh
chmod +x "$file"
mv "$file" ~/bin/ally # if you have ~/bin in your $PATH
```

### Verifying a download

Every release ships a `checksums.txt`, and each binary carries a
[build provenance attestation](https://docs.github.com/en/actions/security-for-github-actions/using-artifact-attestations/using-artifact-attestations-to-establish-provenance-for-builds)
tying it to the workflow run that produced it.

```sh
# Check the SHA-256 digest. Do this before renaming the file, since
# checksums.txt records the original ally-<version>-<target> names.
curl -sLO https://github.com/windymelt/allyas/releases/latest/download/checksums.txt
sha256sum --check --ignore-missing checksums.txt

# Confirm the binary came from this repository's release workflow
# ($file is the release file name from the download example above)
gh attestation verify "$file" --repo windymelt/allyas
```

## BUILDING

Requires [sbt](https://www.scala-sbt.org/) (2.x), JDK 17+, and Clang/LLVM
for Scala Native linking.

```bash
sbt test                 # Run tests
./build.sh               # Build native binary (produces ./ally)
./build-with-container.sh # Build a static musl binary in an Alpine container (Linux)
```

## RELEASING

Pushing a signed `v*` tag runs `.github/workflows/release.yml`. It runs the
CI checks, builds the binaries for all targets, and publishes them to a
GitHub Release with `checksums.txt` and build provenance attestations.

```sh
git tag -s v0.1.0 -m v0.1.0
git push origin v0.1.0
```
