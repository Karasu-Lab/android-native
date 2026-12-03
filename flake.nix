{
  description = "Karasu Lab Android app development environment";

  inputs.nixpkgs.url = "github:nixos/nixpkgs/nixpkgs-unstable";

  outputs =
    { nixpkgs, ... }:
    let
      systems = [
        "x86_64-linux"
        "aarch64-linux"
        "x86_64-darwin"
        "aarch64-darwin"
      ];
      forAllSystems =
        f:
        nixpkgs.lib.genAttrs systems (
          system:
          f (
            import nixpkgs {
              inherit system;
              config = {
                allowUnfree = true;
                android_sdk.accept_license = true;
              };
            }
          )
        );
    in
    {
      devShells = forAllSystems (
        pkgs:
        let
          isDarwin = pkgs.stdenv.hostPlatform.isDarwin;
          pinentry = if isDarwin then pkgs.pinentry_mac else pkgs.pinentry-gnome3;
          pinentryProgram = if isDarwin then "${pinentry}/Applications/pinentry-mac.app/Contents/MacOS/pinentry-mac" else "${pinentry}/bin/pinentry";
          androidComposition = pkgs.androidenv.composeAndroidPackages {
            platformVersions = [ "37.1" ];
            buildToolsVersions = [
              "36.0.0"
              "37.0.0"
            ];
          };
          androidSdk = "${androidComposition.androidsdk}/libexec/android-sdk";
        in
        {
          default = pkgs.mkShell {
            packages = [
              pkgs.gnupg
              pkgs.jdk21
              pkgs.nodejs
              pkgs.pnpm
              pinentry
              androidComposition.androidsdk
            ];
            env = {
              PINENTRY_PROGRAM = pinentryProgram;
              ANDROID_HOME = androidSdk;
              ANDROID_SDK_ROOT = androidSdk;
              JAVA_HOME = pkgs.jdk21.home;
              GRADLE_OPTS = "-Dorg.gradle.project.android.aapt2FromMavenOverride=${androidSdk}/build-tools/37.0.0/aapt2";
            };
          };
        }
      );
    };
}
