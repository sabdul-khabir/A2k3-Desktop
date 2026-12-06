# Algorithma Authoring System

You write pseudocode, then run it or step through it a line at a time while the
variables, arrays, stacks, queues, trees and graphs are drawn and animated
beside it. It was built as a CS 455 class project in 2002–2003 and ran as a
Java applet. Browsers can no longer run applets, so this branch runs it as a
desktop app.

## Run it

You need a JDK, version 17 or newer (for example [Temurin](https://adoptium.net)).
From the repository root:

```sh
java Build.java run
```

To build without running, use `java Build.java`. That writes `build/libs/algorithma.jar`, which
you can start with `java -jar build/libs/algorithma.jar`.

## Share it with people who don't have Java

```sh
java Build.java package
```

This creates `build/dist/Algorithma/`, a self-contained folder of about 70 MB
that includes its own Java runtime. Zip it up and send it. On Windows the
program is `Algorithma.exe`. Packages are built for the operating system you run
the command on.

To make an installer instead, add its type: `java Build.java package msi`
(or `exe`) on Windows, which also needs the [WiX Toolset](https://wixtoolset.org);
`dmg` or `pkg` on macOS; `deb` or `rpm` on Linux.

`java Build.java clean` deletes `build/`.

## Changes from the applet

- **Desktop window.** `AuthoringUI` is now a `JPanel` in a fixed-size
  window rather than an `Applet`. `Build.java` replaces the makefile, and the
  applet HTML pages and Java Plug-in converter settings are gone.
- **Future JDKs.** Code that newer JDKs remove or have deprecated is replaced:
  `new Integer(...)` became `Integer.valueOf(...)`, and the old
  `Class.newInstance()` and `Window.show()` calls are updated.
- **Thread safety.** The interpreter still runs on a worker thread, but the
  buttons and the line highlight are now updated on the Swing event thread.
- **Redrawing.** The canvas repaints itself after the window is covered,
  minimized or restored. The applet only redrew when it got focus back.
- **Break.** It now only pauses the run. It used to re-enable Start at once,
  which let a second run start while the first was still going. Step now
  disables Load during a run, as Start always did.
- **Tutorial.** The button says where the tutorial used to be. It was on
  a university server that no longer exists.

## Layout

- `src/AuthoringUI.java`: the main window and `main()`.
- `src/authsys/core/sys/`: lexer, interpreter, memory, animation, canvas layout, sample programs.
- `src/authsys/core/types/` and `handlers/`: the drawable data types (simple values,
  pointers, arrays, stacks, queues, binary trees, graphs) and their managers.
- `src/authsys/gui/`: the drawing canvas and the C++ code generator window.
