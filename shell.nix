# Development shell for NixOS: `nix-shell` in the root of the repository, or `direnv allow` once.
#
# The drawing library of Compose (Skiko) is a prebuilt `.so` inside a jar.
# It expects these libraries in the system paths, where NixOS has none, hence LD_LIBRARY_PATH.
{ pkgs ? import <nixpkgs> { } }:

let
  skikoLibs = [
    pkgs.libGL
    pkgs.fontconfig
    pkgs.stdenv.cc.cc.lib # libstdc++
    (pkgs.libx11 or pkgs.xorg.libX11) # renamed in nixpkgs; the old name warns
  ];
in
pkgs.mkShell {
  packages = [
    pkgs.jdk25
    pkgs.just
    pkgs.jbang
  ];

  # Gradle takes this JDK instead of downloading one, which would not start on NixOS.
  JAVA_HOME = "${pkgs.jdk25}";

  LD_LIBRARY_PATH = pkgs.lib.makeLibraryPath skikoLibs;
}
