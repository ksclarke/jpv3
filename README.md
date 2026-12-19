# jpv3 <br>[![IIIF Presentation 3.0](https://img.shields.io/badge/IIIF%20Presentation-3.0-brightgreen)](https://iiif.io/api/presentation/3.0/) [![Project Status: WIP – Initial development is in progress, but there has not yet been a stable, usable release suitable for the public.](https://www.repostatus.org/badges/latest/wip.svg)](https://www.repostatus.org/#wip) [![Build Status](https://img.shields.io/github/actions/workflow/status/ksclarke/jpv3/build.yml?branch=main&event=push&label=ci)](https://github.com/ksclarke/jpv3/actions/workflows/build.yml)

jpv3 is a command line tool for working with [IIIF Presentation 3](https://iiif.io/api/presentation/3.0/) manifests
and collection documents. It turns CSV files into manifests and collection documents, and can upload them to a IIIF
manifest server. It's built on the [jiiify-presentation](https://github.com/ksclarke/jiiify-presentation) library and
is distributed as a native executable for Linux, macOS, and Windows.

*Warning:* jpv3 is still in early development, and its options may change before it reaches version 1.0.0.

### Installing

Binaries for each release are attached to the project's [GitHub releases](https://github.com/ksclarke/jpv3/releases).

On macOS, jpv3 can also be installed with Homebrew:

    brew tap freelibrary/homebrew-tap
    brew install jpv3

### Using jpv3

To see the available options, run:

    jpv3 --help

For instructions on creating and uploading manifests, see [Using jpv3](docs/usage.md).

### Building the Project

Building jpv3 needs:

* JDK >= 25
* Maven >= 3.8.6
* [GraalVM](https://www.graalvm.org/) 25 or later, to build the native executable

To check the project out and build it, type:

    git clone https://github.com/ksclarke/jpv3.git
    cd jpv3
    mvn verify

To build the native executable, `target/jpv3`, use the `native` profile:

    mvn -Pnative verify

jpv3 depends on a snapshot of jiiify-presentation while both are being developed. To build against a local copy of
the library, run `mvn install` in your jiiify-presentation checkout first. To build against the latest published
snapshot instead, add the `snapshots` profile, e.g., `mvn -Psnapshots verify`.

_Note:_ If you build the project with one of the custom profiles defined in the POM, please remember to run `mvn clean`
before building again with a different profile (including the default profile).

### Contact

If you have questions or comments, please contact [Kevin S. Clarke](mailto:my.github@kevinclarke.info). Suggestions
and bug reports are welcome on the project's [issues page](https://github.com/ksclarke/jpv3/issues).
