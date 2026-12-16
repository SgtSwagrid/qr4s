import sbt._
import sbt.Keys._
import sbtunidoc.BaseUnidocPlugin.autoImport.*
import sbtunidoc.ScalaUnidocPlugin

// Every project is named after the library so as not to clash with the
// projects of a build that includes this one by reference.

val scala3 = "3.9.0"

ThisBuild / scalaVersion := scala3

ThisBuild / scalacOptions ++= Seq(
  "-explain",
  "-explain-types",
  "-explain-cyclic",
)

// The matrix's sources sit in their packages' directories rather than under a
// package prefix, as IntelliJ never gives one to the sources the JVM and JS
// share.
lazy val qr4s = projectMatrix
  .in(file("."))
  .settings(
    name := "qr4s",

    // A matrix resolves sources against the working directory, which is not
    // this build's base when another build includes it by reference.
    sourceDirectory := (ThisBuild / baseDirectory).value / "src",
    Dependencies.munit,
  )
  // ZXing is JVM only.
  .jvmPlatform(
    scalaVersions = Seq(scala3),
    axisValues = Nil,
    configure = _.settings(Dependencies.zxing),
  )
  .jsPlatform(scalaVersions = Seq(scala3))

// The Laminar component, for Scala.js alone, kept apart so that the core has
// no dependencies.
lazy val qr4sLaminar = project
  .in(file("laminar"))
  .enablePlugins(ScalaJSPlugin)
  .dependsOn(qr4s.js(scala3))
  .settings(
    name := "qr4s-laminar",
    Dependencies.laminar,
    Dependencies.munit,
  )

lazy val qr4sRoot = project
  .in(file("."))
  .enablePlugins(ScalaUnidocPlugin)
  .aggregate(qr4s.projectRefs *)
  .aggregate(qr4sLaminar)
  .settings(
    publish / skip := true,

    // The root shares the matrix's directory, so must not build its sources.
    Compile / unmanagedSourceDirectories   := Nil,
    Test / unmanagedSourceDirectories      := Nil,
    Compile / unmanagedResourceDirectories := Nil,
    Test / unmanagedResourceDirectories    := Nil,

    // The core's JS side would only document the same sources again.
    ScalaUnidoc / unidoc / unidocProjectFilter :=
      inProjects(qr4s.jvm(scala3), qr4sLaminar),
    ScalaUnidoc / unidoc / scalacOptions ++= Seq("-project", "qr4s"),
  )
