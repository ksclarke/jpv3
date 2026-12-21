# jpv3 <br>[![IIIF Presentation 3.0](https://img.shields.io/badge/IIIF%20Presentation-3.0-brightgreen)](https://iiif.io/api/presentation/3.0/) [![Project Status: WIP – Initial development is in progress, but there has not yet been a stable, usable release suitable for the public.](https://www.repostatus.org/badges/latest/wip.svg)](https://www.repostatus.org/#wip) [![Build Status](https://img.shields.io/github/actions/workflow/status/ksclarke/jpv3/build.yml?branch=main&event=push&label=ci)](https://github.com/ksclarke/jpv3/actions/workflows/build.yml)

jpv3 is a command line tool for working with [IIIF Presentation 3](https://iiif.io/api/presentation/3.0/) manifests
and collection documents. It turns CSV files into manifests and collection documents, and can upload them to a IIIF
manifest server. It's built on the [jiiify-presentation](https://github.com/ksclarke/jiiify-presentation) library and
is distributed as a native executable for Linux (x64 and arm64), macOS (Apple Silicon), and Windows (x64).

*Warning:* jpv3 is still in early development, and its options may change before it reaches version 1.0.0.

### Installing

Binaries for each release are attached to the project's [GitHub releases](https://github.com/ksclarke/jpv3/releases).

On Apple Silicon Macs and on Linux, jpv3 can also be installed with Homebrew:

    brew tap freelibrary/homebrew-tap
    brew install jpv3

### Using jpv3

To see the available options, run:

    jpv3 --help

For instructions on creating and uploading manifests, see [Using jpv3](docs/usage.md).

### Building the Project

Building jpv3 needs:

* [GraalVM](https://www.graalvm.org/) 25 or later (needed for the native executable)
* Maven >= 3.9.0

During the WIP stage, jpv3 also depends on a development version of
[jiiify-presentation](https://github.com/ksclarke/jiiify-presentation), which has to be installed in your local Maven
repository first. To check it out and install it, type:

    git clone https://github.com/ksclarke/jiiify-presentation.git
    cd jiiify-presentation
    git checkout jackson-rewrite
    mvn install -DskipUTs=true -DskipITs=true
    cd ..

When the `jackson-rewrite` branch changes, run `git pull` and the same `mvn install` command in that checkout again.

Then, to check out jpv3, build it, and run its tests, type:

    git clone https://github.com/ksclarke/jpv3.git
    cd jpv3
    mvn verify

Some integration tests talk to a live IIIF server and are skipped unless the `JPV3_USERNAME` and `JPV3_PASSWORD`
environment variables are set (see [Using jpv3](docs/usage.md)). You can also supply them on the command line:

    mvn verify -Djpv3.username=YOUR_USERNAME -Djpv3.password=YOUR_PASSWORD

To build the native executable, `target/jpv3`, use the `native` profile:

    mvn -Pnative verify

The project's `.mvn/jvm.config` hides the native build plugin's log output, which includes harmless warnings about Maven
toolchains. When troubleshooting the native build, that output (including which GraalVM reachability metadata each
dependency gets) can be turned back on for a single run:

    mvn -Pnative verify -Dorg.slf4j.simpleLogger.log.org.graalvm.buildtools.maven.NativeCompileNoForkMojo=info

_Note:_ If you build the project with one of the custom profiles defined in the POM, please remember to run `mvn clean`
before building again with a different profile (including the default profile).

### Contact

If you have questions or comments, please contact [Kevin S. Clarke](mailto:my.github@kevinclarke.info). Suggestions
and bug reports are welcome on the project's [issues page](https://github.com/ksclarke/jpv3/issues).
