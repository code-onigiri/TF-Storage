{
  description = "TF-Storage";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
    flake-utils.url = "github:numtide/flake-utils";
  };

  outputs = { self, nixpkgs, flake-utils }:
    flake-utils.lib.eachDefaultSystem (system:
      let
        pkgs = import nixpkgs {
          inherit system;
          config.allowUnfree = true;
        };

        # Graphics libraries needed by LWJGL/GLFW for Minecraft client
        graphicsLibs = with pkgs; [
          libglvnd          # libGL.so, libGLX.so, libEGL.so (dispatch layer)
          mesa              # libGLX_mesa.so (actual OpenGL implementation)
          glfw3-minecraft   # Minecraft-specific GLFW build
          vulkan-loader     # Vulkan support
        ];

        # X11/Wayland libraries needed by GLFW
        windowLibs = with pkgs; [
          libxcursor
          libxrandr
          libxi
          libxext
          libxxf86vm
          libxrender
          libxtst
          libxinerama
          libxkbcommon
          wayland
        ];

        # Audio libraries needed by OpenAL (Minecraft sound)
        audioLibs = with pkgs; [
          openal
          libpulseaudio
          alsa-lib
        ];

        # System libraries needed by LWJGL/Gradle
        systemLibs = with pkgs; [
          udev              # OSHI system telemetry used by Gradle
          stdenv.cc.cc.lib  # libstdc++ for LWJGL native code
        ];

        allNativeLibs = graphicsLibs ++ windowLibs ++ audioLibs ++ systemLibs;

        libPath = pkgs.lib.makeLibraryPath allNativeLibs;

        # Hardware driver path (nvidia/mesa GPU drivers)
        driverPath = "${pkgs.addDriverRunpath.driverLink}/lib";
      in
      {
        devShells.default = pkgs.mkShell {
          buildInputs = with pkgs; [
            # Java 21 (Gradle toolchain will use this)
            jdk21

            # Build tools
            gradle

            # GL debug tools
            mesa-demos
          ] ++ allNativeLibs;

          shellHook = ''
            export LD_LIBRARY_PATH="${driverPath}:${libPath}''${LD_LIBRARY_PATH:+:$LD_LIBRARY_PATH}"
            export JAVA_HOME="${pkgs.jdk21}"

            echo "TF-Storage dev shell loaded"
            echo "  Java: $(java -version 2>&1 | head -1)"
            echo "  GPU drivers: ${driverPath}"
            echo ""
            echo "Commands:"
            echo "  ./gradlew build       - Build mod"
            echo "  ./gradlew runClient   - Run Minecraft client"
            echo "  ./gradlew runServer   - Run Minecraft server"
            echo "  ./gradlew runData     - Run data generators"
            echo "  glxinfo | grep 'OpenGL version'            - Verify GPU access"
          '';
        };
      }
    );
}
